package de.fhlintstone.fhir.dependencies;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.lang.reflect.UndeclaredThrowableException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import java.net.URI;

@ExtendWith(MockitoExtension.class)
class Dependency_toString_Test {

    private static final String DEPENDENT_RESOURCE_URI = "http://hl7.org/fhir/4.0/StructureDefinition/StructureDefinition-extension-Example";

    private static final String DEPENDENCY_RESOURCE_URI = "http://hl7.org/fhir/4.0/StructureDefinition/StructureDefinition";

    /**
     * Test subject built in the {@code given} phase of every test.
     */
    private Dependency dependency;

    @Mock
    private IDependencyNode dependentNode;

    @Mock
    private IDependencyNode dependencyNode;

    /**
     * A representative constant of the {@link Origin} enum. It is taken from the enum itself so
     * that the tests do not depend on the concrete (possibly renamed) constant names.
     */
    private static final Origin ANY_ORIGIN = Origin.values()[0];

    /**
     * Fixed literals of the rendered format: 22 + 13 + 9 + 1 = 45 characters.
     */
    private static final int FIXED_LITERAL_LENGTH = 45;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a Dependency created through its public (Lombok) builder
        dependency = Dependency.builder().withDependent(dependentNode).withDependency(dependencyNode).build();
    }

    @AfterEach
    void teardownAfterEach() {
        dependency = null;
    }

    /**
     * A leniently stubbed node – leniency is required because several scenarios deliberately
     * abort (NPE / exception) before a collaborator is ever consulted.
     */
//     private static IDependencyNode nodeReturning(String uri) {
//         IDependencyNode node = mock(IDependencyNode.class);
//         lenient().when(node.getResourceURI()).thenReturn(uri(resourceUri));
//         return node;
//     }

    /**
     * A node whose URI resolution fails with the given (unchecked) throwable.
     */
    private static IDependencyNode nodeThrowing(Throwable throwable) {
        IDependencyNode node = mock(IDependencyNode.class);
        lenient().when(node.getResourceURI()).thenThrow(throwable);
        return node;
    }

    private static Dependency dependencyOf(IDependencyNode dependent, IDependencyNode dependency, Origin origin) {
        return Dependency.builder().withDependent(dependent).withDependency(dependency).withOrigin(origin).build();
    }

    private static String repeat(char c, int times) {
        StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(c);
        }
        return builder.toString();
    }

    private static int occurrences(String haystack, String needle) {
        int count = 0;
        int index = haystack.indexOf(needle);
        while (index >= 0) {
            count++;
            index = haystack.indexOf(needle, index + needle.length());
        }
        return count;
    }

    private static int countOf(String value, char c) {
        int count = 0;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == c) {
                count++;
            }
        }
        return count;
    }

    /**
     * {@code IDependencyNode.getResourceURI()} is typed as {@link URI}; therefore every rendered
     * value has to be handed to the mock as a {@code URI}. The conversion is centralised here so
     * that the test bodies can stay declarative. A {@code null} value is passed through unchanged
     * (it renders as the literal "null").
     */
    private static URI uri(String raw) {
        if (raw == null) {
            return null;
        }
        return URI.create(raw);
    }

    @Test
    void test_toString_rendersDependentAndDependencyResourceUris() {
        // GIVEN
        when(dependentNode.getResourceURI()).thenReturn(uri(DEPENDENT_RESOURCE_URI));
        when(dependencyNode.getResourceURI()).thenReturn(uri(DEPENDENCY_RESOURCE_URI));
        // WHEN
        String actual = dependency.toString();
        // THEN
        assertEquals("Dependency [dependent=" + DEPENDENT_RESOURCE_URI + ", dependency=" + DEPENDENCY_RESOURCE_URI + ", origin=null]", actual);
    }

    @Test
    void test_toString_usesExpectedStructuralLayout() {
        // GIVEN
        when(dependentNode.getResourceURI()).thenReturn(uri("Patient"));
        when(dependencyNode.getResourceURI()).thenReturn(uri("EnrollmentRequest"));
        // WHEN
        String actual = dependency.toString();
        // THEN
        assertTrue(actual.startsWith("Dependency [dependent="), "unexpected prefix: " + actual);
        assertTrue(actual.contains(", dependency=EnrollmentRequest"), "missing dependency part: " + actual);
        assertTrue(actual.contains(", origin="), "missing origin part: " + actual);
        assertTrue(actual.endsWith("]"), "unexpected suffix: " + actual);
    }

    @Test
    void test_toString_queriesBothNodesExactlyOnce() {
        // GIVEN
        when(dependentNode.getResourceURI()).thenReturn(uri("Observation"));
        when(dependencyNode.getResourceURI()).thenReturn(uri("Encounter"));
        // WHEN
        dependency.toString();
        // THEN
        verify(dependentNode, times(1)).getResourceURI();
        verify(dependencyNode, times(1)).getResourceURI();
    }

    @Test
    void test_toString_isStableAndIndependentOfOtherInstances() {
        // GIVEN
        when(dependentNode.getResourceURI()).thenReturn(uri("ValueSet"));
        when(dependencyNode.getResourceURI()).thenReturn(uri("CodeSystem"));
        // WHEN
        String first = dependency.toString();
        String second = dependency.toString();
        Dependency other = Dependency.builder().withDependent(dependentNode).withDependency(dependencyNode).build();
        // THEN
        assertEquals(first, second, "toString() must be reproducible");
        assertNotSame(first, other.toString(), "distinct instances render independently");
        assertEquals(other.toString(), first);
    }

    @Test
    void test_toString_standardFormattingWithFullyPopulatedDependency() {
        // GIVEN
        IDependencyNode dependent = nodeReturning("http://example.org/fhir/StructureDefinition/patient");
        IDependencyNode dependency = nodeReturning("http://hl7.org/fhir/ValueSet/administrative-gender");
        Dependency subject = dependencyOf(dependent, dependency, ANY_ORIGIN);
        // WHEN
        String actual = subject.toString();
        // THEN - CASE 1: exact happy path rendering
        assertEquals("Dependency [dependent=http://example.org/fhir/StructureDefinition/patient, " + "dependency=http://hl7.org/fhir/ValueSet/administrative-gender, origin=" + ANY_ORIGIN + "]", actual);
        assertTrue(actual.startsWith("Dependency [dependent="), "unexpected prefix: " + actual);
        assertTrue(actual.contains(", dependency="), "missing dependency separator: " + actual);
        assertTrue(actual.contains(", origin="), "missing origin separator: " + actual);
        assertTrue(actual.endsWith("]"), "unexpected suffix: " + actual);
        // THEN - CASE 2: the dependent URI is rendered before the dependency URI (not swapped)
        String ordered = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), ANY_ORIGIN).toString();
        int dependentIndex = ordered.indexOf("dependent=http://a/1");
        int dependencyIndex = ordered.indexOf("dependency=http://b/2");
        assertTrue(dependentIndex >= 0, "dependent URI missing: " + ordered);
        assertTrue(dependencyIndex >= 0, "dependency URI missing: " + ordered);
        assertTrue(dependentIndex < dependencyIndex, "the dependent URI must be rendered first: " + ordered);
        // THEN - CASE 3: structural regular expression + exactly three separators
        Pattern structure = Pattern.compile("^Dependency \\[dependent=.*, dependency=.*, origin=.*\\]$");
        String plain = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), ANY_ORIGIN).toString();
        assertTrue(structure.matcher(plain).matches(), "unexpected structure: " + plain);
        assertEquals(3, countOf(plain, '='), "exactly three '=' separators expected: " + plain);
    }

    @Test
    void test_toString_nullHandling() {
        // CASE 1: dependent node yields a null URI -> literal "null"
        Dependency nullDependentUri = dependencyOf(nodeReturning(null), nodeReturning("http://b/2"), ANY_ORIGIN);
        assertEquals("Dependency [dependent=null, dependency=http://b/2, origin=" + ANY_ORIGIN + "]", nullDependentUri.toString());
        // CASE 2: dependency node yields a null URI -> literal "null"
        Dependency nullDependencyUri = dependencyOf(nodeReturning("http://a/1"), nodeReturning(null), ANY_ORIGIN);
        assertEquals("Dependency [dependent=http://a/1, dependency=null, origin=" + ANY_ORIGIN + "]", nullDependencyUri.toString());
        // CASE 3: no origin has been set (builder allows it) -> literal "null", no NPE
        Dependency nullOrigin = Dependency.builder().withDependent(nodeReturning("http://a/1")).withDependency(nodeReturning("http://b/2")).build();
        assertEquals("Dependency [dependent=http://a/1, dependency=http://b/2, origin=null]", nullOrigin.toString());
        // CASE 4: every contributing value is null
        Dependency allNull = Dependency.builder().withDependent(nodeReturning(null)).withDependency(nodeReturning(null)).build();
        assertEquals("Dependency [dependent=null, dependency=null, origin=null]", allNull.toString());
        // CASE 5: the dependent node object itself is null -> NullPointerException
        Dependency missingDependent = Dependency.builder().withDependency(nodeReturning("http://b/2")).withOrigin(ANY_ORIGIN).build();
        assertThrows(NullPointerException.class, missingDependent::toString);
        // CASE 6: the dependency node object itself is null -> NullPointerException
        Dependency missingDependency = Dependency.builder().withDependent(nodeReturning("http://a/1")).withOrigin(ANY_ORIGIN).build();
        assertThrows(NullPointerException.class, missingDependency::toString);
    }

    @Test
    void test_toString_boundaryValuesOfResourceUris() {
        // CASE 1: both URIs are empty
        Dependency emptyUris = dependencyOf(nodeReturning(""), nodeReturning(""), ANY_ORIGIN);
        assertEquals("Dependency [dependent=, dependency=, origin=" + ANY_ORIGIN + "]", emptyUris.toString());
        // CASE 2: both URIs empty and origin missing
        Dependency emptyUrisNoOrigin = Dependency.builder().withDependent(nodeReturning("")).withDependency(nodeReturning("")).build();
        assertEquals("Dependency [dependent=, dependency=, origin=null]", emptyUrisNoOrigin.toString());
        // CASE 3: URI reserved characters are embedded verbatim (no escaping/encoding)
        String specialDependent = "http://example.org/a;b?x=1,2&y=z~w";
        String specialDependency = "http://example.org/c;d#frag";
        assertEquals("Dependency [dependent=" + specialDependent + ", dependency=" + specialDependency + ", origin=" + ANY_ORIGIN + "]", dependencyOf(nodeReturning(specialDependent), nodeReturning(specialDependency), ANY_ORIGIN).toString());
        // CASE 4: very long URIs are not truncated
        String longDependent = repeat('a', 10_000);
        String longDependency = repeat('b', 10_000);
        String longResult = dependencyOf(nodeReturning(longDependent), nodeReturning(longDependency), ANY_ORIGIN).toString();
        assertEquals("Dependency [dependent=" + longDependent + ", dependency=" + longDependency + ", origin=" + ANY_ORIGIN + "]", longResult);
        assertEquals(FIXED_LITERAL_LENGTH + longDependent.length() + longDependency.length() + ANY_ORIGIN.toString().length(), longResult.length(), "length must be the sum of the fixed literals and the three rendered values");
        // CASE 5: multi byte characters survive as their percent encoded representation
        String unicodeDependent = "http://a/%C3%A4%C3%B6%C3%BC";
        String unicodeDependency = "http://b/%E4%B8%AD%E6%96%87";
        assertEquals("Dependency [dependent=" + unicodeDependent + ", dependency=" + unicodeDependency + ", origin=" + ANY_ORIGIN + "]", dependencyOf(nodeReturning(unicodeDependent), nodeReturning(unicodeDependency), ANY_ORIGIN).toString());
    }

    @Test
    void test_toString_interactionWithNodesAndImmutability() {
        // GIVEN
        IDependencyNode dependent = nodeReturning("Observation");
        IDependencyNode dependency = nodeReturning("Encounter");
        Dependency subject = dependencyOf(dependent, dependency, ANY_ORIGIN);
        // CASE 1: exactly one lookup per node per invocation
        String first = subject.toString();
        verify(dependent, times(1)).getResourceURI();
        verify(dependency, times(1)).getResourceURI();
        // CASE 2: idempotency - a second invocation behaves identically
        String second = subject.toString();
        assertEquals(first, second, "toString() must not mutate state");
        verify(dependent, times(2)).getResourceURI();
        verify(dependency, times(2)).getResourceURI();
        // CASE 3: state preservation - getters and equals/hashCode are unaffected
        assertSame(dependent, subject.getDependent());
        assertSame(dependency, subject.getDependency());
        assertSame(ANY_ORIGIN, subject.getOrigin());
        Dependency identicalCopy = dependencyOf(dependent, dependency, ANY_ORIGIN);
        assertEquals(subject, identicalCopy);
        assertEquals(subject.hashCode(), identicalCopy.hashCode());
        // CASE 4: self referencing URIs are rendered twice without error
        IDependencyNode sameUriNode = nodeReturning("http://same/uri");
        Dependency selfReferencing = dependencyOf(sameUriNode, sameUriNode, ANY_ORIGIN);
        assertEquals("Dependency [dependent=http://same/uri, dependency=http://same/uri, origin=" + ANY_ORIGIN + "]", selfReferencing.toString());
        verify(sameUriNode, times(2)).getResourceURI();
    }

    @Test
    void test_toString_rendersEveryOriginConstant() {
        Origin[] origins = Origin.values();
        assertTrue(origins.length > 0, "the Origin enum must declare at least one constant");
        for (Origin origin : origins) {
            // GIVEN
            Dependency subject = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), origin);
            // WHEN
            String actual = subject.toString();
            // THEN - the origin segment always delegates to Origin.toString()
            assertEquals("Dependency [dependent=http://a/1, dependency=http://b/2, origin=" + origin.toString() + "]", actual);
            assertFalse(actual.contains("origin=]"), "the origin segment must never be empty for " + origin);
            assertEquals(1, occurrences(actual, "origin="), "the origin segment must appear exactly once for " + origin);
        }
    }

    @Test
    void test_toString_doesNotSanitiseSeparatorSequences() {
        // CASE 1: a second "dependency=" token embedded in the dependent URI
        String injectedDependent = "http://evil/x?a=1,dependency=spoofed";
        String injectedFirst = dependencyOf(nodeReturning(injectedDependent), nodeReturning("http://b/2"), ANY_ORIGIN).toString();
        assertEquals("Dependency [dependent=" + injectedDependent + ", dependency=http://b/2, origin=" + ANY_ORIGIN + "]", injectedFirst);
        assertEquals(2, occurrences(injectedFirst, "dependency="), "the injected separator is rendered verbatim: " + injectedFirst);
        // CASE 2: an injected "origin=" token inside the dependency URI - the real origin stays last
        String injectedDependency = "http://b/2?a=1,origin=forged";
        String injectedSecond = dependencyOf(nodeReturning("http://a/1"), nodeReturning(injectedDependency), ANY_ORIGIN).toString();
        assertEquals("Dependency [dependent=http://a/1, dependency=" + injectedDependency + ", origin=" + ANY_ORIGIN + "]", injectedSecond);
        assertTrue(injectedSecond.endsWith(", origin=" + ANY_ORIGIN + "]"), "the genuine origin segment must still be appended last: " + injectedSecond);
        // CASE 3: the header literal inside the dependent URI does not duplicate the wrapper
        String prefixInjection = "http://a/1?Dependency,dependent=injected";
        String injectedThird = dependencyOf(nodeReturning(prefixInjection), nodeReturning("http://b/2"), ANY_ORIGIN).toString();
        assertEquals("Dependency [dependent=" + prefixInjection + ", dependency=http://b/2, origin=" + ANY_ORIGIN + "]", injectedThird);
        assertEquals(2, occurrences(injectedThird, "dependent="), "one wrapper + one value occurrence expected: " + injectedThird);
        // CASE 4: repeated delimiters are preserved and no line separator is introduced
        String withRepeatedDelimiters = "http://a/1;p,q,r?s=t,u,v#w,x";
        String injectedFourth = dependencyOf(nodeReturning(withRepeatedDelimiters), nodeReturning("http://b/2"), ANY_ORIGIN).toString();
        assertEquals("Dependency [dependent=" + withRepeatedDelimiters + ", dependency=http://b/2, origin=" + ANY_ORIGIN + "]", injectedFourth);
        assertEquals(countOf(withRepeatedDelimiters, ',') + 1, countOf(injectedFourth, ','), "only the ', dependency=' separator may add a comma");
        assertEquals(0, countOf(injectedFourth, '\n'), "toString() must not add line breaks");
        assertEquals(0, countOf(injectedFourth, '\t'), "toString() must not add tabs");
    }

    @Test
    void test_toString_propagatesExceptionsFromCollaboratorNodes() {
        // CASE 1: the dependent node fails
        Dependency dependentFails = dependencyOf(nodeThrowing(new IllegalStateException("boom")), nodeReturning("http://b/2"), ANY_ORIGIN);
        IllegalStateException fromDependent = assertThrows(IllegalStateException.class, dependentFails::toString);
        assertEquals("boom", fromDependent.getMessage());
        // CASE 2: the dependency node fails
        Dependency dependencyFails = dependencyOf(nodeReturning("http://a/1"), nodeThrowing(new IllegalArgumentException("bad-uri")), ANY_ORIGIN);
        IllegalArgumentException fromDependency = assertThrows(IllegalArgumentException.class, dependencyFails::toString);
        assertEquals("bad-uri", fromDependency.getMessage());
        // CASE 3: both fail - the dependent node is evaluated first, so its exception wins
        Dependency bothFail = dependencyOf(nodeThrowing(new RuntimeException("first")), nodeThrowing(new RuntimeException("second")), ANY_ORIGIN);
        RuntimeException winner = assertThrows(RuntimeException.class, bothFail::toString);
        assertEquals("first", winner.getMessage(), "the dependent URI must be resolved before the dependency URI");
    }

    @Test
    void test_toString_crossInstanceConsistencyAndEqualsHashCode() {
        // GIVEN two structurally equal instances built from different node objects
        Dependency instanceA = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), ANY_ORIGIN);
        Dependency instanceB = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), ANY_ORIGIN);
        // CASE 1: equal instances render equal strings
        assertEquals(instanceA, instanceB);
        assertEquals(instanceA.toString(), instanceB.toString());
        // CASE 2: only the origin differs -> only the tail differs
        if (Origin.values().length > 1) {
            Origin otherOrigin = Origin.values()[1];
            Dependency otherOriginInstance = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), otherOrigin);
            String prefix = "Dependency [dependent=http://a/1, dependency=http://b/2, origin=";
            assertTrue(instanceA.toString().startsWith(prefix));
            assertTrue(otherOriginInstance.toString().startsWith(prefix));
            assertEquals(instanceA.toString().substring(0, prefix.length()), otherOriginInstance.toString().substring(0, prefix.length()), "everything before the origin token must be identical");
            assertEquals(instanceA.toString().substring(0, instanceA.toString().length() - 1), otherOriginInstance.toString().substring(0, otherOriginInstance.toString().length() - 1));
            assertNotEquals(instanceA.toString(), otherOriginInstance.toString());
        }
        // CASE 3: swapping the roles of the two nodes changes the rendering
        Dependency swapped = dependencyOf(nodeReturning("http://b/2"), nodeReturning("http://a/1"), ANY_ORIGIN);
        assertEquals("Dependency [dependent=http://b/2, dependency=http://a/1, origin=" + ANY_ORIGIN + "]", swapped.toString());
        assertNotEquals(instanceA.toString(), swapped.toString());
        // CASE 4: consistency contract between equals/hashCode and toString
        assertNotEquals(instanceA, swapped);
        assertNotEquals(instanceA.toString(), swapped.toString());
    }

    @Test
    void test_toString_isIndependentOfLocaleAndConcurrency() throws Exception {
        // GIVEN
        Dependency subject = dependencyOf(nodeReturning("http://example.org/Istanbul"), nodeReturning("http://example.org/izmir"), ANY_ORIGIN);
        String expected = "Dependency [dependent=http://example.org/Istanbul, " + "dependency=http://example.org/izmir, origin=" + ANY_ORIGIN + "]";
        // CASE 1: the rendering must not depend on the JVM default locale
        Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            assertEquals(expected, subject.toString());
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(expected, subject.toString(), "toString() must not use locale sensitive formatting");
        } finally {
            Locale.setDefault(originalLocale);
        }
        // CASE 2: 16 threads rendering the very same instance simultaneously
        int threadCount = 16;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        try {
            Callable<String> task = () -> {
                startSignal.await();
                return subject.toString();
            };
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(task));
            }
            startSignal.countDown();
            for (Future<String> future : futures) {
                assertEquals(expected, future.get(30, TimeUnit.SECONDS), "every concurrent invocation must observe a complete, correct string");
            }
        } finally {
            pool.shutdownNow();
        }
        // CASE 3: 1000 sequential invocations remain stable
        for (int i = 0; i < 1000; i++) {
            assertEquals(expected, subject.toString());
        }
    }

    @Test
    void test_toString_unusualNodeImplementations() {
        // CASE 1: a dynamic node - the URI is read lazily, exactly once per invocation
        AtomicInteger counter = new AtomicInteger();
        IDependencyNode dynamicNode = mock(IDependencyNode.class);
        lenient().when(dynamicNode.getResourceURI()).thenAnswer(invocation -> uri("call#" + counter.getAndIncrement()));
        Dependency dynamicSubject = dependencyOf(dynamicNode, nodeReturning("http://b/2"), ANY_ORIGIN);
        assertEquals("Dependency [dependent=call#0, dependency=http://b/2, origin=" + ANY_ORIGIN + "]", dynamicSubject.toString());
        assertEquals("Dependency [dependent=call#1, dependency=http://b/2, origin=" + ANY_ORIGIN + "]", dynamicSubject.toString());
        // CASE 2: the value is neither normalised, trimmed nor quoted
        String upperCaseDependent = "HTTP://Example.ORG/A/1";
        String unnormalisedDependency = "http://b/2/../3";
        assertEquals("Dependency [dependent=" + upperCaseDependent + ", dependency=" + unnormalisedDependency + ", origin=" + ANY_ORIGIN + "]", dependencyOf(nodeReturning(upperCaseDependent), nodeReturning(unnormalisedDependency), ANY_ORIGIN).toString());
        // CASE 3: an empty URI and a null URI are clearly distinguishable
        String emptyRenders = dependencyOf(nodeReturning(""), nodeReturning("http://b/2"), ANY_ORIGIN).toString();
        String nullRenders = dependencyOf(nodeReturning(null), nodeReturning("http://b/2"), ANY_ORIGIN).toString();
        assertEquals("Dependency [dependent=, dependency=http://b/2, origin=" + ANY_ORIGIN + "]", emptyRenders);
        assertEquals("Dependency [dependent=null, dependency=http://b/2, origin=" + ANY_ORIGIN + "]", nullRenders);
        assertNotEquals(emptyRenders, nullRenders);
        // CASE 4: one node instance aliased into both roles -> two lookups, URI rendered twice
        IDependencyNode sharedNode = nodeReturning("http://shared/uri");
        Dependency aliased = dependencyOf(sharedNode, sharedNode, ANY_ORIGIN);
        assertEquals("Dependency [dependent=http://shared/uri, dependency=http://shared/uri, origin=" + ANY_ORIGIN + "]", aliased.toString());
        verify(sharedNode, times(2)).getResourceURI();
    }

    @Test
    void test_toString_evaluationOrderDependentBeforeDependency() {
        // CASE 1: null dependent + throwing dependency -> NPE, dependency node never touched
        IDependencyNode throwingDependency = mock(IDependencyNode.class);
        lenient().when(throwingDependency.getResourceURI()).thenThrow(new IllegalStateException("boom"));
        Dependency nullDependent = Dependency.builder().withDependency(throwingDependency).withOrigin(ANY_ORIGIN).build();
        assertThrows(NullPointerException.class, nullDependent::toString);
        verify(throwingDependency, never()).getResourceURI();
        // CASE 2: both node fields are null
        Dependency bothNull = Dependency.builder().withOrigin(ANY_ORIGIN).build();
        assertThrows(NullPointerException.class, bothNull::toString);
        // CASE 3: dependency node is null -> the origin is never rendered
        Dependency missingDependency = Dependency.builder().withDependent(nodeReturning("http://a/1")).withOrigin(ANY_ORIGIN).build();
        assertThrows(NullPointerException.class, missingDependency::toString);
        // CASE 4: a null URI value is harmless, but the dependent segment is resolved first
        IDependencyNode nullUriNode = nodeReturning(null);
        Dependency mixed = Dependency.builder().withDependent(nullUriNode).withOrigin(ANY_ORIGIN).build();
        assertThrows(NullPointerException.class, mixed::toString);
        verify(nullUriNode, times(1)).getResourceURI();
    }

    @Test
    void test_toString_propagatesErrorsFromCollaboratorNodes() {
        // CASE 1: a JVM level Error from the dependent node is propagated unchanged
        StackOverflowError stackOverflowError = new StackOverflowError();
        Dependency errorFromDependent = dependencyOf(nodeThrowing(stackOverflowError), nodeReturning("http://b/2"), ANY_ORIGIN);
        assertSame(stackOverflowError, assertThrows(StackOverflowError.class, errorFromDependent::toString));
        // CASE 2: an AssertionError from the dependency node is propagated verbatim
        AssertionError assertionError = new AssertionError("assert failed");
        Dependency errorFromDependency = dependencyOf(nodeReturning("http://a/1"), nodeThrowing(assertionError), ANY_ORIGIN);
        assertSame(assertionError, assertThrows(AssertionError.class, errorFromDependency::toString));
        // CASE 3: both nodes raise an Error - the dependent node wins (evaluation order)
        ExceptionInInitializerError initError = new ExceptionInInitializerError(new RuntimeException("init"));
        ExceptionInInitializerError memError = new ExceptionInInitializerError(new RuntimeException("mem"));
        Dependency bothError = dependencyOf(nodeThrowing(initError), nodeThrowing(memError), ANY_ORIGIN);
        ExceptionInInitializerError thrown = assertThrows(ExceptionInInitializerError.class, bothError::toString);
        assertSame(initError, thrown);
        assertEquals("init", thrown.getCause().getMessage());
    }

    @Test
    void test_toString_hasNoReentrancyGuard() {
        // CASE 1: a collaborator calls back into the owning Dependency -> infinite recursion
        AtomicReference<Dependency> selfReference = new AtomicReference<>();
        IDependencyNode recursiveNode = mock(IDependencyNode.class);
        lenient().when(recursiveNode.getResourceURI()).thenAnswer(invocation -> uri(selfReference.get().toString()));
        Dependency recursive = dependencyOf(recursiveNode, nodeReturning("http://b/2"), ANY_ORIGIN);
        selfReference.set(recursive);
        Throwable recursionFailure = assertThrows(Throwable.class, recursive::toString);
        assertTrue(recursionFailure instanceof StackOverflowError, "expected a StackOverflowError but got: " + recursionFailure);
        // CASE 2: mutual recursion between two collaborators
        IDependencyNode nodeA = mock(IDependencyNode.class);
        IDependencyNode nodeB = mock(IDependencyNode.class);
        lenient().when(nodeA.getResourceURI()).thenAnswer(invocation -> nodeB.getResourceURI());
        lenient().when(nodeB.getResourceURI()).thenAnswer(invocation -> nodeA.getResourceURI());
        Dependency mutual = dependencyOf(nodeA, nodeB, ANY_ORIGIN);
        Throwable mutualFailure = assertThrows(Throwable.class, mutual::toString);
        assertTrue(mutualFailure instanceof StackOverflowError, "expected a StackOverflowError but got: " + mutualFailure);
    }

    @Test
    void test_toString_propagatesUndeclaredAndCheckedExceptions() {
        // CASE 1: a dynamic proxy raising a checked IOException -> UndeclaredThrowableException
        InvocationHandler handler = (proxy, method, args) -> {
            throw new IOException("io-failure");
        };
        IDependencyNode proxyNode = (IDependencyNode) Proxy.newProxyInstance(IDependencyNode.class.getClassLoader(), new Class<?>[] { IDependencyNode.class }, handler);
        Dependency proxySubject = dependencyOf(proxyNode, nodeReturning("http://b/2"), ANY_ORIGIN);
        UndeclaredThrowableException undeclared = assertThrows(UndeclaredThrowableException.class, proxySubject::toString);
        assertTrue(undeclared.getCause() instanceof IOException, "unexpected cause: " + undeclared.getCause());
        // CASE 2: sneaky thrown checked exception - propagated unchanged
        SQLException sqlException = new SQLException("db down");
        IDependencyNode sneakyNode = mock(IDependencyNode.class);
        lenient().doAnswer(invocation -> {
            throw sqlException;
        }).when(sneakyNode).getResourceURI();
        Dependency sneakySubject = dependencyOf(sneakyNode, nodeReturning("http://b/2"), ANY_ORIGIN);
        assertSame(sqlException, assertThrows(SQLException.class, sneakySubject::toString));
        // CASE 3: the cause chain survives the propagation untouched
        RuntimeException rootCause = new RuntimeException("root-cause");
        IllegalStateException boom = new IllegalStateException("boom", rootCause);
        Dependency causeSubject = dependencyOf(nodeThrowing(boom), nodeReturning("http://b/2"), ANY_ORIGIN);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, causeSubject::toString);
        assertSame(rootCause, thrown.getCause());
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    void test_toString_neverTruncatesLargeValues() {
        // NOTE: a genuinely pathological URI (Integer.MAX_VALUE characters) is deliberately not
        // exercised here - it would exhaust the heap of the whole test JVM (OutOfMemoryError) and
        // take every remaining test down with it. The assertions below prove that large values are
        // rendered completely, i.e. toString() never truncates.
        String largeDependent = repeat('x', 1_000_000);
        String largeDependency = repeat('y', 1_000_000);
        String actual = dependencyOf(nodeReturning(largeDependent), nodeReturning(largeDependency), ANY_ORIGIN).toString();
        assertEquals("Dependency [dependent=" + largeDependent + ", dependency=" + largeDependency + ", origin=" + ANY_ORIGIN + "]", actual);
        assertEquals(FIXED_LITERAL_LENGTH + largeDependent.length() + largeDependency.length() + ANY_ORIGIN.toString().length(), actual.length());
    }

    @Test
    void test_toString_originSegmentIsRenderedExactlyOnceAndLast() {
        // The origin is appended through plain concatenation, therefore:
        //  * a missing origin renders as the literal "null"
        //  * the segment occurs exactly once and is always the last one
        //  * no validation / escaping is applied to its representation
        // (Mocking Origin.toString() is not possible for an enum without the inline mock maker,
        //  hence the "origin returns null / control characters" variants are covered by the
        //  null-origin case below and by the enum sweep in test_toString_rendersEveryOriginConstant.)
        Dependency withoutOrigin = Dependency.builder().withDependent(nodeReturning("http://a/1")).withDependency(nodeReturning("http://b/2")).build();
        String actual = withoutOrigin.toString();
        assertEquals("Dependency [dependent=http://a/1, dependency=http://b/2, origin=null]", actual);
        assertEquals(1, occurrences(actual, "origin="));
        String originSeparator = ", origin=";
        for (Origin origin : Origin.values()) {
            String rendered = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), origin).toString();
            int originIndex = rendered.lastIndexOf(originSeparator);
            assertTrue(originIndex > 0, "origin segment missing: " + rendered);
            assertEquals(origin.toString(), rendered.substring(originIndex + originSeparator.length(), rendered.length() - 1), "the closing bracket must directly follow the origin representation");
            assertEquals(1, occurrences(rendered, "origin="));
        }
    }

    @Test
    void test_toString_constructionPathsAndInterfaceDispatch() throws Exception {
        // CASE 1: access through the IDependency interface renders identically
        Dependency concrete = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), ANY_ORIGIN);
        IDependency viaInterface = concrete;
        assertEquals("Dependency [dependent=http://a/1, dependency=http://b/2, origin=" + ANY_ORIGIN + "]", viaInterface.toString());
        assertEquals(concrete.toString(), viaInterface.toString());
        // CASE 2: an instance whose state was corrupted after construction (builder bypass)
        Dependency corrupted = dependencyOf(nodeReturning("http://a/1"), nodeReturning("http://b/2"), ANY_ORIGIN);
        Field dependentField = Dependency.class.getDeclaredField("dependent");
        dependentField.setAccessible(true);
        try {
            dependentField.set(corrupted, null);
        } catch (IllegalAccessException | RuntimeException e) {
            // Some JDKs forbid reflective writes to final fields; the builder based null case
            // (see test_toString_nullHandling) documents exactly the same contract.
            return;
        }
        assertThrows(NullPointerException.class, corrupted::toString);
    }
}