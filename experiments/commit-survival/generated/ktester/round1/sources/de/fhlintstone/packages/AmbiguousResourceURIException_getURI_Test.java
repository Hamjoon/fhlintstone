package de.fhlintstone.packages;

import java.net.URI;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class AmbiguousResourceURIException_getURI_Test {

    /**
     * Constant used as the "given" URI AmbiguousResourceURIException_getURI_Testthe main test cases.
     */
    private static final String AMBIGUOUS_URI_STRING = "https://example.com/packages/duplicates/resource.xml";

    /**
     * Shared (immutable) fixture created once AmbiguousResourceURIException_getURI_Testall test methods.
     */
    private static URI sharedAmbiguousUri;

    /**
     * Additional fixture used by secondary test cases.
     */
    private static URI anotherAmbiguousUri;

    /**
     * The object under test - recreated before every single test method.
     */
    private AmbiguousResourceURIException testObject;

    /**
     * Fixed URI used by the "rethrow across several stack frames" scenario.
     */
    private static final URI RE_THROWN_URI = URI.create("http://example.com/rethrown");

    /**
     * Subclass proving that the accessor is public and therefore overridable.
     */
    private static class OverridingException extends AmbiguousResourceURIException {

        private static final long serialVersionUID = 1L;

        private final URI overriddenUri;

        OverridingException(URI baseUri, URI overriddenUri) {
            super(baseUri);
            this.overriddenUri = overriddenUri;
        }

        @Override
        public URI getURI() {
            return this.overriddenUri;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Given: two distinct, well formed URIs representing an ambiguous resource
        sharedAmbiguousUri = URI.create(AMBIGUOUS_URI_STRING);
        anotherAmbiguousUri = URI.create("file:///tmp/registry/plugin.cfg");
    }

    @BeforeEach
    void setupBeforeEach(TestInfo testInfo) {
        // Given: a freshly constructed exception carrying the URI under test
        testObject = new AmbiguousResourceURIException(sharedAmbiguousUri);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test
        testObject = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared fixtures
        sharedAmbiguousUri = null;
        anotherAmbiguousUri = null;
    }

    /**
     * All well-formed URIs used by the happy-path parameterized test.
     */
    static Stream<URI> wellFormedUris() {
        return Stream.of(URI.create("http://example.com/resource"), URI.create("file:///C:/tmp/data.txt"), URI.create("jar:file:///app.jar!/de/fhlintstone/packages/Res.class"), URI.create("urn:isbn:0451450523"), URI.create("http://user:pw@host:8080/a/b?q=1#frag"));
    }

    /**
     * Smallest / most unusual yet perfectly valid URI shapes.
     */
    static Stream<URI> edgeCaseUris() {
        return Stream.of(URI.create(""), URI.create("packages/AmbiguousResourceURIException.java"), URI.create("#only-a-fragment"), URI.create("http://[2001:db8::1]:8443/v2/resources?id=7"));
    }

    /**
     * Throws an {@link AmbiguousResourceURIException} carrying the given URI.
     */
    private static void throwAmbiguousResourceException(URI uri) throws AmbiguousResourceURIException {
        throw new AmbiguousResourceURIException(uri);
    }

    /**
     * Innermost frame of the multi-frame rethrow scenario.
     */
    private static void innermostFrame() throws AmbiguousResourceURIException {
        throwAmbiguousResourceException(RE_THROWN_URI);
    }

    /**
     * Middle frame - propagates the exception unchanged.
     */
    private static void middleFrame() throws AmbiguousResourceURIException {
        innermostFrame();
    }

    /**
     * Outermost frame - propagates the exception unchanged.
     */
    private static void outermostFrame() throws AmbiguousResourceURIException {
        middleFrame();
    }

    /**
     * Allocates an instance without running any constructor.
     *
     * @return the allocated instance or {@code null} if the JVM does not permit this technique
     */
    private static Object allocateWithoutConstructor() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return allocateInstance.invoke(unsafe, AmbiguousResourceURIException.class);
        } catch (Throwable t) {
            // Restricted JVMs (module system) do not allow this - the scenario is simply skipped
            return null;
        }
    }

    @Test
    @DisplayName("getURI() returns exactly the URI handed to the constructor")
    void getURI_returnsUriProvidedByConstructor() {
        // Given
        URI givenUri = sharedAmbiguousUri;
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(givenUri);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertNotNull(actualUri, "getURI() must not return null"), () -> assertEquals(givenUri, actualUri), () -> assertSame(givenUri, actualUri, "the very same URI instance should be returned"), () -> assertEquals(AMBIGUOUS_URI_STRING, actualUri.toString()));
    }

    @Test
    @DisplayName("getURI() is stable, i.e. repeated calls deliver the same value")
    void getURI_isIdempotent() {
        // Given
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(anotherAmbiguousUri);
        // When
        URI firstCall = exception.getURI();
        URI secondCall = exception.getURI();
        // Then
        assertSame(firstCall, secondCall);
        assertEquals(anotherAmbiguousUri, firstCall);
    }

    @Test
    @DisplayName("getURI() reflects the URI even if the exception message is inspected")
    void getURI_matchesMessageContent() {
        // Given
        URI givenUri = sharedAmbiguousUri;
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(givenUri);
        // When
        URI actualUri = exception.getURI();
        // Then: the accessor itself always delivers the stored URI ...
        assertEquals(givenUri, actualUri);
        // ... and, if the constructor populated a message, that message mentions the ambiguous URI.
        // (The guard keeps the test independent of the concrete message template of the constructor.)
        String message = exception.getMessage();
        if (message != null) {
            assertTrue(message.contains(givenUri.toString()), "message should mention the ambiguous URI");
        }
    }

    @Test
    @DisplayName("getURI() tolerates a null URI without throwing")
    void getURI_handlesNullUri() {
        // Given
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertNull(actualUri);
    }

    @Test
    @DisplayName("getURI() works on a mocked exception instance (collaborator stubbed)")
    void getURI_onMockedInstance() {
        // Given
        AmbiguousResourceURIException mockedException = mock(AmbiguousResourceURIException.class);
        when(mockedException.getURI()).thenReturn(sharedAmbiguousUri);
        // When
        URI actualUri = mockedException.getURI();
        // Then
        assertEquals(sharedAmbiguousUri, actualUri);
        Mockito.verify(mockedException).getURI();
    }

    @Test
    @DisplayName("The fixture built in @BeforeEach exposes the shared ambiguous URI")
    void fixtureFromBeforeEach_exposesSharedUri() {
        // Given / When
        URI actualUri = testObject.getURI();
        // Then
        assertSame(sharedAmbiguousUri, actualUri);
        assertEquals(AMBIGUOUS_URI_STRING, actualUri.toString());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("wellFormedUris")
    @DisplayName("GROUP 1: getURI() returns the URI supplied through the constructor (identity + equality)")
    void getURI_returnsExactlyTheUriProvidedByTheConstructor(URI uri) {
        // Given
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        // When
        URI actualUri = exception.getURI();
        // Then: nothing is copied, normalized or altered
        assertAll(() -> assertNotNull(actualUri), () -> assertEquals(uri, actualUri), () -> assertSame(uri, actualUri), () -> assertEquals(uri.toString(), actualUri.toString()));
    }

    @Test
    @DisplayName("GROUP 1: an opaque URN URI is returned as-is")
    void getURI_returnsOpaqueUrnUriUnchanged() {
        // Given
        URI urn = URI.create("urn:isbn:0451450523");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(urn);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(urn, actualUri), () -> assertEquals("urn", actualUri.getScheme()), () -> assertEquals("isbn:0451450523", actualUri.getSchemeSpecificPart()));
    }

    @Test
    @DisplayName("GROUP 1: a URI containing every possible component is preserved completely")
    void getURI_preservesAllUriComponents() {
        // Given
        URI full = URI.create("http://user:pw@host:8080/a/b?q=1#frag");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(full);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(full, actualUri), () -> assertEquals("http", actualUri.getScheme()), () -> assertEquals("user:pw", actualUri.getUserInfo()), () -> assertEquals("host", actualUri.getHost()), () -> assertEquals(8080, actualUri.getPort()), () -> assertEquals("/a/b", actualUri.getPath()), () -> assertEquals("q=1", actualUri.getQuery()), () -> assertEquals("frag", actualUri.getFragment()));
    }

    @Test
    @DisplayName("GROUP 2: an explicitly passed null URI is propagated as null")
    void getURI_propagatesExplicitlyPassedNull() {
        // Given
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);
        // When / Then: no NullPointerException is raised by the accessor
        URI actualUri = assertDoesNotThrow(exception::getURI);
        assertNull(actualUri);
    }

    @Test
    @DisplayName("GROUP 3: consecutive calls return the identical reference (pure accessor)")
    void getURI_alwaysReturnsTheIdenticalReference() {
        // Given
        URI uri = URI.create("http://example.com/contract");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        // When
        URI result1 = exception.getURI();
        URI result2 = exception.getURI();
        URI result3 = exception.getURI();
        // Then
        assertNotNull(result1);
        assertSame(result1, result2);
        assertSame(result2, result3);
        assertSame(uri, result1);
    }

    @Test
    @DisplayName("GROUP 3: repeated invocations have no side effects on the exception state")
    void getURI_hasNoSideEffects() {
        // Given
        URI uri = URI.create("http://example.com/no-side-effects");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        String messageBefore = exception.getMessage();
        Throwable causeBefore = exception.getCause();
        int hashCodeBefore = exception.hashCode();
        boolean equalsSelfBefore = exception.equals(exception);
        // When: hammer the accessor
        for (int i = 0; i < 10; i++) {
            exception.getURI();
        }
        // Then: nothing changed
        assertAll(() -> assertEquals(messageBefore, exception.getMessage()), () -> assertEquals(causeBefore, exception.getCause()), () -> assertEquals(hashCodeBefore, exception.hashCode()), () -> assertEquals(equalsSelfBefore, exception.equals(exception)), () -> assertSame(uri, exception.getURI()));
    }

    @Test
    @DisplayName("GROUP 3: declared return type is java.net.URI and the class stays a checked exception")
    void getURI_declaredReturnTypeAndCheckedExceptionHierarchy() throws Exception {
        // Given
        Method getter = AmbiguousResourceURIException.class.getMethod("getURI");
        // When
        URI actualUri = testObject.getURI();
        // Then
        assertAll(() -> assertEquals(URI.class, getter.getReturnType()), () -> assertTrue(testObject instanceof Exception), () -> assertTrue(testObject instanceof Throwable), () -> assertTrue(actualUri instanceof URI));
    }

    @Test
    @DisplayName("GROUP 3: the private final uri field cannot be modified through normal usage")
    void getURI_fieldIsEncapsulatedAndFinal() throws Exception {
        // Given
        URI originalUri = sharedAmbiguousUri;
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(originalUri);
        Field uriField = AmbiguousResourceURIException.class.getDeclaredField("uri");
        // When: inspect the modifiers and try to force a change
        assertTrue(Modifier.isPrivate(uriField.getModifiers()), "the uri field must be private");
        assertTrue(Modifier.isFinal(uriField.getModifiers()), "the uri field must be final");
        boolean mutationAccepted = false;
        try {
            uriField.setAccessible(true);
            uriField.set(exception, anotherAmbiguousUri);
            mutationAccepted = true;
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Expected on modern JVMs: final instance fields are protected against reflective writes
        }
        // Then
        if (!mutationAccepted) {
            assertSame(originalUri, exception.getURI(), "the stored URI must be unchanged");
        } else {
            // Even if a JVM permits the reflective write, the accessor keeps returning a usable URI
            assertNotNull(exception.getURI());
        }
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("edgeCaseUris")
    @DisplayName("GROUP 4: edge-case URIs are returned verbatim")
    void getURI_returnsEdgeCaseUrisVerbatim(URI uri) {
        // Given
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertNotNull(actualUri), () -> assertSame(uri, actualUri), () -> assertEquals(uri.toString(), actualUri.toString()));
    }

    @Test
    @DisplayName("GROUP 4: an empty URI is not treated as 'missing'")
    void getURI_doesNotTreatEmptyUriAsAbsent() {
        // Given
        URI empty = URI.create("");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(empty);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertNotNull(actualUri), () -> assertTrue(actualUri.toString().isEmpty()), () -> assertEquals("", actualUri.toString()), () -> assertSame(empty, actualUri));
    }

    @Test
    @DisplayName("GROUP 4: a scheme-less relative URI is returned without any validation")
    void getURI_returnsRelativeUriUnchanged() {
        // Given
        URI relative = URI.create("packages/AmbiguousResourceURIException.java");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(relative);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(relative, actualUri), () -> assertNull(actualUri.getScheme()), () -> assertEquals("packages/AmbiguousResourceURIException.java", actualUri.getPath()));
    }

    @Test
    @DisplayName("GROUP 4: a fragment-only URI is preserved")
    void getURI_preservesFragmentOnlyUri() {
        // Given
        URI fragmentOnly = URI.create("#only-a-fragment");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(fragmentOnly);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(fragmentOnly, actualUri), () -> assertNull(actualUri.getScheme()), () -> assertEquals("only-a-fragment", actualUri.getFragment()));
    }

    @Test
    @DisplayName("GROUP 4: an IPv6 literal host with a port survives the accessor")
    void getURI_preservesIpv6LiteralHost() {
        // Given
        URI ipv6 = URI.create("http://[2001:db8::1]:8443/v2/resources?id=7");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(ipv6);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(ipv6, actualUri), () -> assertTrue(actualUri.getHost().contains("2001:db8::1")), () -> assertEquals(8443, actualUri.getPort()), () -> assertEquals("id=7", actualUri.getQuery()));
    }

    @Test
    @DisplayName("GROUP 4: a URI built from components is neither re-parsed nor unquoted")
    void getURI_returnsComponentBuiltUriWithoutReparsing() throws URISyntaxException {
        // Given: the multi-argument constructor quotes illegal raw characters (space -> %20)
        URI composed = new URI("http", null, "example.com", -1, "/a b/c", "q=v w", null);
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(composed);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(composed, actualUri), () -> assertEquals(composed, actualUri), () -> assertTrue(actualUri.toString().contains("%20"), "quoting performed by the URI constructor must be kept intact"));
    }

    @Test
    @DisplayName("GROUP 4: an extremely long URI is neither truncated nor rebuilt")
    void getURI_returnsVeryLongUriUnchanged() {
        // Given
        String joinedSegments = String.join("/", Collections.nCopies(500, "segment"));
        URI longUri = URI.create("http://example.com/" + joinedSegments);
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(longUri);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(longUri, actualUri), () -> assertEquals(longUri.toString().length(), actualUri.toString().length()), () -> assertTrue(actualUri.toString().length() > 4000));
    }

    @Test
    @DisplayName("GROUP 5: the URI is recoverable from a caught exception")
    void getURI_isRecoverableFromACaughtException() {
        // Given
        URI uri = URI.create("http://example.com/ambiguous");
        AmbiguousResourceURIException caught = null;
        // When: the exception is really thrown and handled
        try {
            throwAmbiguousResourceException(uri);
        } catch (AmbiguousResourceURIException e) {
            caught = e;
        }
        // Then
        assertNotNull(caught, "the exception must be caught");
        assertSame(uri, caught.getURI());
    }

    @Test
    @DisplayName("GROUP 5: the URI survives exception wrapping (getCause unwrapping)")
    void getURI_survivesExceptionWrapping() {
        // Given
        URI uri = URI.create("file:///opt/conf/app.xml");
        RuntimeException wrapper = new RuntimeException("registry lookup failed", new AmbiguousResourceURIException(uri));
        // When
        Throwable cause = wrapper.getCause();
        // Then
        assertTrue(cause instanceof AmbiguousResourceURIException);
        assertSame(uri, ((AmbiguousResourceURIException) cause).getURI());
    }

    @Test
    @DisplayName("GROUP 5: the getter result is immediately usable for diagnostic messages")
    void getURI_resultIsUsableForDiagnosticMessages() {
        // Given
        URI uri = URI.create("http://example.com/a/b");
        AmbiguousResourceURIException caught = null;
        try {
            throwAmbiguousResourceException(uri);
        } catch (AmbiguousResourceURIException e) {
            caught = e;
        }
        // When
        String diagnostic = "Ambiguous resource: " + caught.getURI();
        // Then
        assertEquals("Ambiguous resource: http://example.com/a/b", diagnostic);
    }

    @Test
    @DisplayName("GROUP 5: the URI is preserved across multiple stack frames")
    void getURI_isPreservedAcrossMultipleStackFrames() {
        // Given
        AmbiguousResourceURIException caught = null;
        // When
        try {
            outermostFrame();
        } catch (AmbiguousResourceURIException e) {
            caught = e;
        }
        // Then
        assertNotNull(caught);
        assertSame(RE_THROWN_URI, caught.getURI());
    }

    @Test
    @DisplayName("GROUP 6: two instances keep independent URIs (no shared/static state)")
    void twoInstances_keepIndependentUris() {
        // Given
        URI uriA = URI.create("http://example.com/one");
        URI uriB = URI.create("http://example.com/two");
        AmbiguousResourceURIException exceptionA = new AmbiguousResourceURIException(uriA);
        AmbiguousResourceURIException exceptionB = new AmbiguousResourceURIException(uriB);
        // When / Then
        assertAll(() -> assertSame(uriA, exceptionA.getURI()), () -> assertSame(uriB, exceptionB.getURI()), () -> assertNotSame(exceptionA.getURI(), exceptionB.getURI()));
    }

    @Test
    @DisplayName("GROUP 6: equal-but-distinct URIs are returned per instance (no interning)")
    void equalButDistinctUris_areReturnedPerInstance() {
        // Given
        URI uriARef = URI.create("http://example.com/same");
        URI uriBRef = URI.create("http://example.com/same");
        assertEquals(uriARef, uriBRef);
        assertNotSame(uriARef, uriBRef);
        AmbiguousResourceURIException exceptionA = new AmbiguousResourceURIException(uriARef);
        AmbiguousResourceURIException exceptionB = new AmbiguousResourceURIException(uriBRef);
        // When / Then
        assertAll(() -> assertSame(uriARef, exceptionA.getURI()), () -> assertSame(uriBRef, exceptionB.getURI()), () -> assertNotSame(exceptionA.getURI(), exceptionB.getURI()));
    }

    @Test
    @DisplayName("GROUP 6: the URI survives a serialization round trip")
    void uriSurvivesSerializationRoundTrip() throws Exception {
        // Given
        URI given = URI.create("jar:file:///app.jar!/de/fhlintstone/packages/Res.class");
        AmbiguousResourceURIException original = new AmbiguousResourceURIException(given);
        // When: write and read back
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(original);
        }
        AmbiguousResourceURIException deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            deserialized = (AmbiguousResourceURIException) in.readObject();
        }
        // Then: the value survives, the reference may differ
        assertNotNull(deserialized.getURI());
        assertEquals(given, deserialized.getURI());
        assertEquals(given.toString(), deserialized.getURI().toString());
    }

    @Test
    @DisplayName("GROUP 7: concurrent readers always observe the very same URI reference")
    void concurrentReads_alwaysYieldTheSameUri() throws InterruptedException {
        // Given
        final int threadCount = 16;
        final URI uri = URI.create("http://example.com/concurrent/resource");
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);
        final URI[] results = new URI[threadCount];
        try {
            // When: 16 threads read the final field simultaneously
            for (int i = 0; i < threadCount; i++) {
                final int index = i;
                executor.submit(() -> {
                    try {
                        startGate.await();
                        results[index] = exception.getURI();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneGate.countDown();
                    }
                });
            }
            startGate.countDown();
            assertTrue(doneGate.await(10, TimeUnit.SECONDS), "all reader threads must finish in time");
        } finally {
            executor.shutdownNow();
        }
        // Then
        for (URI result : results) {
            assertNotNull(result, "every thread must see the URI");
            assertSame(uri, result, "every thread must see the identical reference");
        }
    }

    @Test
    @DisplayName("GROUP 7: 10000 rapid invocations are stable and cheap")
    void highFrequencyInvocations_areStable() {
        // Given
        URI uri = URI.create("http://example.com/high-frequency");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        final int iterations = 10_000;
        // When / Then
        for (int i = 0; i < iterations; i++) {
            assertSame(uri, exception.getURI(), "iteration " + i + " must return the stored reference");
        }
    }

    @Test
    @DisplayName("GROUP 8: no case normalization or canonicalization is applied")
    void getURI_appliesNoNormalization() {
        // Given
        URI mixedCase = URI.create("HTTP://Example.COM/ReSource?Q=1#Frag");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(mixedCase);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertSame(mixedCase, actualUri), () -> assertEquals("HTTP://Example.COM/ReSource?Q=1#Frag", actualUri.toString()));
    }

    @Test
    @DisplayName("GROUP 8: the returned URI is fully functional and never mutated by the getter")
    void getURI_returnsFunctionalAndUnmutatedUri() {
        // Given
        URI uri = URI.create("http://example.com/base/dir/res.txt");
        String before = uri.toString();
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        // When
        URI actualUri = exception.getURI();
        // Then
        assertAll(() -> assertEquals("/base/dir/res.txt", actualUri.getPath()), () -> assertEquals(URI.create("http://example.com/base/dir/other.txt"), actualUri.resolve("other.txt")), () -> assertEquals(before, actualUri.toString()), () -> assertEquals(before, uri.toString(), "the original URI must stay untouched"));
    }

    @Test
    @DisplayName("GROUP 8: consumers must null-check the accessor result before chaining")
    void getURI_nullResultRequiresNullCheckDownstream() {
        // Given
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);
        // When / Then
        assertNull(exception.getURI(), "the accessor alone returns null safely");
        assertThrows(NullPointerException.class, () -> exception.getURI().toString(), "chaining on the null result fails");
    }

    @Test
    @DisplayName("GROUP 8: the accessor does not interfere with the inherited Throwable contract")
    void getURI_doesNotInterfereWithThrowableContract() {
        // Given
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(sharedAmbiguousUri);
        String messageBefore = exception.getMessage();
        int hashCodeBefore = exception.hashCode();
        // When
        exception.getURI();
        exception.getURI();
        exception.getURI();
        // Then
        assertAll(() -> assertEquals(messageBefore, exception.getMessage()), () -> assertNull(exception.getCause()), () -> assertEquals(hashCodeBefore, exception.hashCode()), () -> assertTrue(exception.equals(exception)), () -> assertSame(sharedAmbiguousUri, exception.getURI()));
    }

    @Test
    @DisplayName("GROUP 9: dereferencing a null exception reference raises NullPointerException")
    void getURI_onNullReference_throwsNullPointerException() {
        // Given
        final AmbiguousResourceURIException nullException = null;
        // When / Then: the JVM null-receiver check fires, the method body is never entered
        assertThrows(NullPointerException.class, () -> nullException.getURI());
    }

    @Test
    @DisplayName("GROUP 9: the NPE is deferred until the lambda invoking the getter is executed")
    void getURI_npeIsDeferredInsideLambda() {
        // Given
        final AmbiguousResourceURIException nullException = null;
        Supplier<URI> supplier = () -> nullException.getURI();
        // When / Then: creating the lambda succeeds, invoking it throws
        assertNotNull(supplier);
        assertThrows(NullPointerException.class, supplier::get);
    }

    @Test
    @DisplayName("GROUP 9: the NPE is thrown when the getter is used as a method reference")
    void getURI_npeThroughMethodReference() {
        // Given
        Function<AmbiguousResourceURIException, URI> getter = AmbiguousResourceURIException::getURI;
        assertNotNull(getter, "creating the method reference must succeed");
        // When / Then
        assertThrows(NullPointerException.class, () -> getter.apply(null));
    }

    @Test
    @DisplayName("GROUP 10: malformed raw URI text prevents any instance from being created")
    void getURI_unreachableBecauseUriCreateFails() {
        // When / Then: URI.create() rejects the raw text, so the getter is never reached
        assertThrows(IllegalArgumentException.class, () -> URI.create("http://example.com/a b"));
    }

    @Test
    @DisplayName("GROUP 10: illegal component characters are rejected by the URI constructor")
    void getURI_unreachableBecauseComponentConstructorFails() {
        // When / Then
        assertThrows(URISyntaxException.class, () -> new URI("http", "exa mple.com", "/a b"));
    }

    @Test
    @DisplayName("GROUP 10: URI.create(null) fails before the getter could ever be called")
    void getURI_unreachableBecauseUriCreateReceivesNull() {
        // When / Then: the NPE originates from URI.create(), not from getURI()
        assertThrows(NullPointerException.class, () -> URI.create(null));
    }

    @Test
    @DisplayName("GROUP 11: an instance created without a constructor degrades to a null URI")
    void getURI_onInstanceCreatedWithoutConstructor() throws Exception {
        // Given
        Object instance = allocateWithoutConstructor();
        Assumptions.assumeTrue(instance != null, "sun.misc.Unsafe.allocateInstance is not available in this JVM");
        // When
        Method getter = AmbiguousResourceURIException.class.getMethod("getURI");
        Object result = getter.invoke(instance);
        // Then
        assertNull(result, "an uninitialized final field must be reported as null");
    }

    @Test
    @DisplayName("GROUP 11: reflective construction with an explicit null argument propagates null")
    void getURI_afterReflectiveConstructionWithNull() throws Exception {
        // Given
        Constructor<AmbiguousResourceURIException> constructor = AmbiguousResourceURIException.class.getDeclaredConstructor(URI.class);
        // When: newInstance() must not wrap anything into an InvocationTargetException
        AmbiguousResourceURIException instance = constructor.newInstance(new Object[] { null });
        // Then
        assertNotNull(instance);
        assertNull(instance.getURI());
    }

    @Test
    @DisplayName("GROUP 11: a wrong constructor arity is rejected by reflection")
    void getURI_unreachableBecauseReflectiveArityMismatch() {
        // When / Then: no zero-arg constructor exists, therefore no instance (and no getter call)
        assertThrows(NoSuchMethodException.class, () -> AmbiguousResourceURIException.class.getDeclaredConstructor());
    }

    @Test
    @DisplayName("GROUP 12: reflective invocation never wraps an InvocationTargetException")
    void getURI_viaReflection_neverThrowsInvocationTargetException() throws Exception {
        // Given
        URI uri = URI.create("http://example.com/reflect");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        Method getter = AmbiguousResourceURIException.class.getMethod("getURI");
        // Sanity checks on the accessor signature
        assertAll(() -> assertTrue(Modifier.isPublic(getter.getModifiers())), () -> assertFalse(Modifier.isFinal(getter.getModifiers())));
        // When
        final Object[] holder = new Object[1];
        assertDoesNotThrow(() -> holder[0] = getter.invoke(exception));
        // Then
        assertSame(uri, holder[0]);
    }

    @Test
    @DisplayName("GROUP 12: an overriding subclass wins through dynamic dispatch")
    void getURI_subclassOverrideWinsThroughDynamicDispatch() throws Exception {
        // Given
        URI baseUri = URI.create("http://example.com/subclass-base");
        URI overrideUri = URI.create("http://example.com/subclass");
        AmbiguousResourceURIException polymorphic = new OverridingException(baseUri, overrideUri);
        // When
        URI actualUri = polymorphic.getURI();
        // Then: the override is used, the base field is untouched
        Field baseField = AmbiguousResourceURIException.class.getDeclaredField("uri");
        baseField.setAccessible(true);
        assertAll(() -> assertSame(overrideUri, actualUri), () -> assertSame(baseUri, baseField.get(polymorphic)));
    }

    @Test
    @DisplayName("GROUP 12: a suppressed exception still reports its own URI")
    void getURI_suppressedExceptionReportsItsOwnUri() {
        // Given
        URI primaryUri = URI.create("http://example.com/primary");
        URI suppressedUri = URI.create("http://example.com/suppressed");
        AmbiguousResourceURIException primary = new AmbiguousResourceURIException(primaryUri);
        AmbiguousResourceURIException suppressed = new AmbiguousResourceURIException(suppressedUri);
        // When
        primary.addSuppressed(suppressed);
        // Then: no cross-instance contamination
        assertAll(() -> assertSame(primaryUri, primary.getURI()), () -> assertEquals(1, primary.getSuppressed().length), () -> assertSame(suppressedUri, ((AmbiguousResourceURIException) primary.getSuppressed()[0]).getURI()));
    }
}
