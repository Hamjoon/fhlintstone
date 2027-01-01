package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.TypeName;
import static org.mockito.Mockito.mock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import com.palantir.javapoet.TypeVariableName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;

@ExtendWith(MockitoExtension.class)
class DependencyNode_toString_Test {

    private static final String RESOURCE_URI_VALUE = "http://hl7.org/fhir/StructureDefinition/Patient";

    /**
     * Fixture values used by the given phase.
     */
    private static URI resourceUri;

    private static TypeName frameworkType;

    /**
     * System under test instances (created per test case).
     */
    private DependencyNode dependencyNodeWithoutFrameworkType;

    private DependencyNode dependencyNodeWithFrameworkType;

    /**
     * Literal fragments emitted by {@link DependencyNode#toString()}.
     */
    private static final String PREFIX = "DependencyNode [resourceURI=";

    private static final String FRAMEWORK_TYPE_FRAGMENT = ", frameworkType";

    private static final String CLOSING_BRACKET = "]";

    @BeforeAll
    static void setupBeforeAll() {
        // Immutable, shared fixtures - created once for all test cases.
        resourceUri = URI.create(RESOURCE_URI_VALUE);
        frameworkType = TypeName.get(String.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a dependency node without an explicit framework type
        dependencyNodeWithoutFrameworkType = DependencyNode.builder().withResourceURI(resourceUri).build();
        // Given: a dependency node with an explicit framework type
        dependencyNodeWithFrameworkType = DependencyNode.builder().withResourceURI(resourceUri).withFrameworkType(Optional.of(frameworkType)).build();
    }

    @AfterEach
    void teardownAfterEach() {
        dependencyNodeWithoutFrameworkType = null;
        dependencyNodeWithFrameworkType = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        resourceUri = null;
        frameworkType = null;
    }

    /**
     * Builds a node relying on the {@code @Builder.Default} {@code Optional.empty()}.
     */
    private static DependencyNode nodeWithoutFrameworkType(final URI uri) {
        return DependencyNode.builder().withResourceURI(uri).build();
    }

    /**
     * Builds a node with an explicitly supplied framework type.
     */
    private static DependencyNode nodeWithFrameworkType(final URI uri, final TypeName type) {
        return DependencyNode.builder().withResourceURI(uri).withFrameworkType(Optional.of(type)).build();
    }

    /**
     * A heterogeneous collection of nodes used by the structural invariant tests.
     */
    private static List<DependencyNode> sampleNodes() {
        return Arrays.asList(nodeWithoutFrameworkType(URI.create(RESOURCE_URI_VALUE)), nodeWithoutFrameworkType(URI.create("")), nodeWithoutFrameworkType(null), nodeWithoutFrameworkType(URI.create("urn:oid:1.2.3.4.5")), nodeWithFrameworkType(URI.create(RESOURCE_URI_VALUE), TypeName.get(String.class)), nodeWithFrameworkType(URI.create("urn:oid:1.2.3.4.5"), TypeName.INT));
    }

    private static int countOccurrences(final String haystack, final String needle) {
        int count = 0;
        int index = haystack.indexOf(needle);
        while (index >= 0) {
            count++;
            index = haystack.indexOf(needle, index + needle.length());
        }
        return count;
    }

    private static String repeat(final char character, final int times) {
        StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Creates a Mockito mock of {@link URI} whose {@code toString()} fails with the supplied throwable,
     * while every other method behaves like a regular Mockito mock (default answers).
     */
    private static URI uriMockFailingOnToString(final Throwable failure) {
        return mock(URI.class, invocation -> {
            if ("toString".equals(invocation.getMethod().getName())) {
                if (failure instanceof Error) {
                    throw (Error) failure;
                }
                if (failure instanceof RuntimeException) {
                    throw (RuntimeException) failure;
                }
                throw new IllegalStateException(failure);
            }
            return defaultValueFor(invocation.getMethod().getReturnType());
        });
    }

    /**
     * Mirrors Mockito's default answer for primitive return types.
     */
    private static Object defaultValueFor(final Class<?> returnType) {
        if (!returnType.isPrimitive()) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0f;
        }
        if (returnType == double.class) {
            return 0d;
        }
        if (returnType == char.class) {
            return (char) 0;
        }
        return null;
    }

    static Stream<URI> urisWithoutFrameworkType() {
        return Stream.<URI>of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), URI.create("urn:oid:1.2.3.4.5"), null);
    }

    static Stream<Arguments> frameworkTypeVariations() {
        return Stream.of(Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), TypeName.get(String.class)), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), TypeName.INT), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Bundle"), TypeName.get(List.class)), Arguments.of(null, TypeName.get(Object.class)));
    }

    static Stream<URI> complexResourceUris() {
        return Stream.<URI>of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient" + "?url=http%3A%2F%2Fexample.com&pretty=true#local"), URI.create("https://user@example.com:8080/fhir/StructureDefinition/Observation"), URI.create("http://[::1]:8080/fhir/Patient"), URI.create(""), URI.create("relative/path/patient.xml"), URI.create("mailto:contact@example.com"), URI.create("file:///C:/fhir/patient.json"));
    }

    static Stream<Arguments> typeNameRepresentations() {
        return Stream.of(Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), TypeName.VOID), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), TypeName.BOOLEAN), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), TypeName.LONG), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), TypeName.DOUBLE), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), TypeName.CHAR), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Bundle"), TypeName.get(String[].class)), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Bundle"), ParameterizedTypeName.get(ClassName.get(Map.class), ClassName.get(String.class), ClassName.get(Integer.class))), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Bundle"), ParameterizedTypeName.get(ClassName.get(List.class), ParameterizedTypeName.get(ClassName.get(Set.class), ClassName.get(String.class)))), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/StructureDefinition"), TypeName.get(Map.Entry.class)), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Element"), TypeVariableName.get("T")), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient?_format=json"), TypeName.get(LocalDate.class)));
    }

    /**
     * Creates a Mockito mock of {@link URI} whose {@code toString()} counts its invocations and then
     * fails with the supplied throwable.
     */
    private static URI uriMockCountingAndFailingOnToString(final AtomicInteger renderings, final Throwable failure) {
        return mock(URI.class, invocation -> {
            if ("toString".equals(invocation.getMethod().getName())) {
                renderings.incrementAndGet();
                if (failure instanceof Error) {
                    throw (Error) failure;
                }
                if (failure instanceof RuntimeException) {
                    throw (RuntimeException) failure;
                }
                throw new IllegalStateException(failure);
            }
            return defaultValueFor(invocation.getMethod().getReturnType());
        });
    }

    @Test
    @DisplayName("toString should contain the resource URI when no framework type is present")
    void toStringShouldContainResourceUriWhenFrameworkTypeIsAbsent() {
        // When
        String actual = dependencyNodeWithoutFrameworkType.toString();
        // Then
        assertNotNull(actual, "toString() must never return null");
        assertEquals("DependencyNode [resourceURI=" + resourceUri + "]", actual);
        assertTrue(actual.startsWith("DependencyNode [resourceURI="), "The representation must start with the resource URI prefix");
        assertTrue(actual.endsWith("]"), "The representation must be closed by a bracket");
        assertFalse(actual.contains("frameworkType"), "No framework type information must be rendered when it is absent");
    }

    @Test
    @DisplayName("toString should contain both resource URI and framework type when a framework type is present")
    void toStringShouldContainResourceUriAndFrameworkTypeWhenFrameworkTypeIsPresent() {
        // When
        String actual = dependencyNodeWithFrameworkType.toString();
        // Then
        assertNotNull(actual, "toString() must never return null");
        assertEquals("DependencyNode [resourceURI=" + resourceUri + ", frameworkType" + frameworkType + "]", actual);
        assertTrue(actual.contains("resourceURI=" + resourceUri), "The representation must contain the resource URI");
        assertTrue(actual.contains(", frameworkType" + frameworkType), "The representation must contain the framework type");
    }

    @Test
    @DisplayName("toString should render a null resource URI without raising an exception")
    void toStringShouldHandleNullResourceUri() {
        // Given
        DependencyNode nodeWithNullUri = DependencyNode.builder().withResourceURI(null).build();
        // When
        String actual = nodeWithNullUri.toString();
        // Then
        assertNotNull(actual, "toString() must never return null");
        assertEquals("DependencyNode [resourceURI=null]", actual);
    }

    @Test
    @DisplayName("toString should be stable and independent from further invocations")
    void toStringShouldBeStableAcrossMultipleInvocations() {
        // Given
        String expectedWithoutFrameworkType = dependencyNodeWithoutFrameworkType.toString();
        String expectedWithFrameworkType = dependencyNodeWithFrameworkType.toString();
        // When
        String actualWithoutFrameworkType = dependencyNodeWithoutFrameworkType.toString();
        String actualWithFrameworkType = dependencyNodeWithFrameworkType.toString();
        // Then
        assertEquals(expectedWithoutFrameworkType, actualWithoutFrameworkType);
        assertEquals(expectedWithFrameworkType, actualWithFrameworkType);
        assertNotEquals(actualWithoutFrameworkType, actualWithFrameworkType, "A node with a framework type must differ from a node without one");
    }

    @ParameterizedTest(name = "[{index}] resourceURI={0}")
    @MethodSource("urisWithoutFrameworkType")
    @DisplayName("toString renders only the resource URI when the framework type is absent")
    void toStringShouldRenderOnlyResourceUriWhenFrameworkTypeIsAbsent(final URI uri) {
        // Given: the builder default (Optional.empty()) makes frameworkType.isPresent() false
        DependencyNode node = nodeWithoutFrameworkType(uri);
        // When
        String actual = node.toString();
        // Then: the else-branch of the conditional is taken
        assertEquals("DependencyNode [resourceURI=" + uri + "]", actual);
        assertFalse(actual.contains("frameworkType"), "The label must be omitted entirely");
    }

    @Test
    @DisplayName("toString treats an explicitly supplied Optional.empty() like the builder default")
    void toStringShouldTreatExplicitlyEmptyOptionalLikeBuilderDefault() {
        // Given
        URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        DependencyNode node = DependencyNode.builder().withResourceURI(uri).withFrameworkType(Optional.empty()).build();
        // When
        String actual = node.toString();
        // Then
        assertEquals("DependencyNode [resourceURI=http://hl7.org/fhir/StructureDefinition/Observation]", actual);
    }

    @ParameterizedTest(name = "[{index}] resourceURI={0}, frameworkType={1}")
    @MethodSource("frameworkTypeVariations")
    @DisplayName("toString renders resource URI and framework type when a type is present")
    void toStringShouldRenderResourceUriAndFrameworkTypeWhenPresent(final URI uri, final TypeName type) {
        // Given
        DependencyNode node = nodeWithFrameworkType(uri, type);
        // When
        String actual = node.toString();
        // Then: the if-branch appends ", frameworkType" directly followed by the TypeName's text
        assertEquals("DependencyNode [resourceURI=" + uri + ", frameworkType" + type + "]", actual);
        assertTrue(actual.contains(FRAMEWORK_TYPE_FRAGMENT + type), "The type name must follow the ', frameworkType' fragment verbatim");
        assertTrue(actual.endsWith(CLOSING_BRACKET));
    }

    @ParameterizedTest(name = "[{index}] resourceURI={0}")
    @MethodSource("complexResourceUris")
    @DisplayName("toString echoes the textual form of complex URIs verbatim (else-branch)")
    void toStringShouldEchoComplexUriTextualFormsVerbatim(final URI uri) {
        // Given
        DependencyNode node = nodeWithoutFrameworkType(uri);
        // When
        String actual = node.toString();
        // Then: no re-encoding, no stripping of reserved characters (?, &, %, #, [, ], :)
        assertEquals(PREFIX + uri + CLOSING_BRACKET, actual);
        assertEquals(uri.toString(), actual.substring(PREFIX.length(), actual.length() - 1));
    }

    @Test
    @DisplayName("toString renders a 5000 character URI without truncation")
    void toStringShouldRenderVeryLongResourceUriWithoutTruncation() {
        // Given: a URI whose textual form is exactly 5000 characters long
        URI hugeUri = URI.create("http://hl7.org/" + repeat('a', 5000 - "http://hl7.org/".length()));
        assertEquals(5000, hugeUri.toString().length(), "Fixture sanity check");
        // When
        String actual = nodeWithoutFrameworkType(hugeUri).toString();
        // Then: prefix (28) + URI (5000) + closing bracket (1) = 5029 characters
        assertEquals("DependencyNode [resourceURI=" + hugeUri + "]", actual);
        assertEquals(29 + 5000, actual.length(), "No truncation, ellipsis or line breaks may be inserted");
    }

    @ParameterizedTest(name = "[{index}] resourceURI={0}, frameworkType={1}")
    @MethodSource("typeNameRepresentations")
    @DisplayName("toString appends any TypeName representation verbatim (if-branch)")
    void toStringShouldAppendAnyTypeNameRepresentationVerbatim(final URI uri, final TypeName type) {
        // Given
        DependencyNode node = nodeWithFrameworkType(uri, type);
        // When
        String actual = node.toString();
        // Then: primitives ('void', 'boolean', ...), arrays ('[]'), generics ('<...>') and nested
        // classes ('java.util.Map.Entry') are all appended unchanged before the closing bracket
        assertEquals(PREFIX + uri + FRAMEWORK_TYPE_FRAGMENT + type + CLOSING_BRACKET, actual);
        assertTrue(actual.endsWith(type + CLOSING_BRACKET), "The type representation must terminate directly with the closing bracket");
    }

    @Test
    @DisplayName("toString is idempotent and leaves the immutable state untouched (no framework type)")
    void toStringShouldBeIdempotentAndNotMutateStateWithoutFrameworkType() {
        // Given
        DependencyNode node = nodeWithoutFrameworkType(URI.create(RESOURCE_URI_VALUE));
        URI uriBefore = node.getResourceURI();
        Optional<TypeName> typeBefore = node.getFrameworkType();
        // When
        String first = node.toString();
        String second = node.toString();
        // Then
        assertEquals(first, second, "Repeated rendering must be deterministic");
        assertSame(uriBefore, node.getResourceURI(), "The resource URI must not be altered");
        assertEquals(typeBefore, node.getFrameworkType(), "The framework type Optional must not be altered");
        assertEquals(Optional.empty(), node.getFrameworkType(), "The builder default must stay empty");
    }

    @Test
    @DisplayName("toString branch selection depends solely on the presence of the framework type")
    void toStringBranchSelectionDependsOnlyOnFrameworkTypePresence() {
        // Given: two nodes differing only by their framework type
        URI uri = URI.create(RESOURCE_URI_VALUE);
        String withoutType = nodeWithoutFrameworkType(uri).toString();
        String withType = nodeWithFrameworkType(uri, TypeName.get(String.class)).toString();
        // Then
        assertFalse(withoutType.contains("frameworkType"), "The else-branch omits the label completely");
        assertTrue(withType.contains(FRAMEWORK_TYPE_FRAGMENT), "The if-branch renders the label");
        assertNotEquals(withoutType, withType, "The two branches must produce different renderings");
    }

    @Test
    @DisplayName("toString output is consistent with the @EqualsAndHashCode contract")
    void toStringShouldBeConsistentWithEqualsAndHashCodeContract() {
        // Given: two equivalent nodes
        URI uri = URI.create(RESOURCE_URI_VALUE);
        DependencyNode first = nodeWithFrameworkType(uri, TypeName.get(String.class));
        DependencyNode second = nodeWithFrameworkType(uri, TypeName.get(String.class));
        // When / Then
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.toString(), second.toString(), "Equivalent nodes must render identically");
    }

    @Test
    @DisplayName("toString documents the behaviour when the frameworkType field is forced to null")
    void toStringShouldDocumentBehaviourWhenFrameworkTypeFieldIsNull() {
        // Given: an explicitly supplied null bypasses the @Builder.Default value
        URI uri = URI.create(RESOURCE_URI_VALUE);
        DependencyNode node = DependencyNode.builder().withResourceURI(uri).withFrameworkType(null).build();
        Optional<TypeName> storedFrameworkType = node.getFrameworkType();
        // When / Then: depending on the Lombok version the explicit null either survives (making
        // this.frameworkType.isPresent() dereference null -> NPE) or is replaced by the default.
        if (storedFrameworkType == null) {
            NullPointerException thrown = assertThrows(NullPointerException.class, node::toString, "A null frameworkType field must surface as a NullPointerException");
            assertNotNull(thrown);
        } else {
            assertEquals("DependencyNode [resourceURI=" + uri + "]", node.toString(), "The builder default empty Optional must be restored");
        }
    }

    @Test
    @DisplayName("toString always uses the constant prefix and the closing bracket")
    void toStringShouldAlwaysUseTheConstantPrefixAndSuffix() {
        for (DependencyNode node : sampleNodes()) {
            String actual = node.toString();
            assertNotNull(actual);
            assertTrue(actual.startsWith(PREFIX), "Every rendering must start with '" + PREFIX + "' but was: " + actual);
            assertTrue(actual.endsWith(CLOSING_BRACKET), "Every rendering must end with ']' but was: " + actual);
        }
    }

    @Test
    @DisplayName("toString overrides the inherited java.lang.Object implementation")
    void toStringShouldOverrideTheInheritedObjectImplementation() {
        // Given: a node whose URI contains no '@' character
        DependencyNode node = nodeWithoutFrameworkType(URI.create(RESOURCE_URI_VALUE));
        // When
        String actual = node.toString();
        // Then: neither the default 'fqcn@hashcode' pattern nor a bare '@' may show up
        assertFalse(actual.contains("@"), "The default Object rendering must not be used: " + actual);
        assertNotEquals(node.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(node)), actual);
    }

    @Test
    @DisplayName("toString unwraps the Optional instead of rendering it")
    void toStringShouldUnwrapTheOptionalInsteadOfRenderingIt() {
        // When
        String actual = dependencyNodeWithFrameworkType.toString();
        // Then
        assertFalse(actual.contains("Optional["), "The Optional must not be concatenated as such");
        assertFalse(actual.contains("Optional.empty"), "The Optional must not be concatenated as such");
        assertTrue(actual.endsWith(frameworkType + CLOSING_BRACKET), "Only the unwrapped TypeName value may be printed");
    }

    @Test
    @DisplayName("toString produces clean single line output with exactly one field label")
    void toStringShouldProduceCleanSingleLineOutputWithASingleFieldLabel() {
        for (DependencyNode node : sampleNodes()) {
            String actual = node.toString();
            assertEquals(1, countOccurrences(actual, "resourceURI="), "Exactly one 'resourceURI=' label must be rendered but was: " + actual);
            assertEquals(actual.trim(), actual, "No leading/trailing whitespace is allowed");
            assertFalse(actual.contains("\n"), "The output must be a single line");
            assertFalse(actual.contains("\r"), "The output must be a single line");
        }
    }

    @Test
    @DisplayName("toString matches the concatenation length formula of both branches")
    void toStringShouldMatchTheConcatenationLengthFormula() {
        // Given
        URI uri = URI.create(RESOURCE_URI_VALUE);
        TypeName type = TypeName.get(String.class);
        // When
        String absent = nodeWithoutFrameworkType(uri).toString();
        String present = nodeWithFrameworkType(uri, type).toString();
        // Then: prefix + URI + ']' resp. prefix + URI + ", frameworkType" + type + ']'
        assertEquals(PREFIX.length() + uri.toString().length() + CLOSING_BRACKET.length(), absent.length(), "Unexpected length for the else-branch");
        assertEquals(PREFIX.length() + uri.toString().length() + FRAMEWORK_TYPE_FRAGMENT.length() + type.toString().length() + CLOSING_BRACKET.length(), present.length(), "Unexpected length for the if-branch");
    }

    @Test
    @DisplayName("toString omits the frameworkType label completely when no type is present")
    void toStringShouldOmitTheFrameworkTypeLabelCompletelyWhenAbsent() {
        // Given
        URI uri = URI.create(RESOURCE_URI_VALUE);
        // When
        String absent = nodeWithoutFrameworkType(uri).toString();
        String present = nodeWithFrameworkType(uri, TypeName.get(String.class)).toString();
        // Then: not even an empty 'frameworkType=' placeholder is rendered
        assertFalse(absent.contains("frameworkType"));
        assertFalse(absent.contains("frameworkType="));
        assertEquals(1, countOccurrences(present, FRAMEWORK_TYPE_FRAGMENT));
    }

    @Test
    @DisplayName("toString reflects different framework types in pairwise distinct results")
    void toStringShouldReflectDifferentFrameworkTypesInPairwiseDistinctResults() {
        // Given
        URI uri = URI.create(RESOURCE_URI_VALUE);
        List<TypeName> types = Arrays.asList(TypeName.INT, TypeName.LONG, TypeName.DOUBLE, TypeName.get(String.class), TypeName.get(Object.class));
        // When
        Set<String> renderings = new HashSet<>();
        for (TypeName type : types) {
            renderings.add(nodeWithFrameworkType(uri, type).toString());
        }
        // Then: the type genuinely participates in the output
        assertEquals(types.size(), renderings.size(), "Each framework type must yield its own rendering");
    }

    @Test
    @DisplayName("toString returns byte identical results under concurrent invocation")
    void toStringShouldReturnIdenticalResultsUnderConcurrentInvocation() throws Exception {
        // Given
        final DependencyNode node = nodeWithFrameworkType(URI.create(RESOURCE_URI_VALUE), TypeName.get(String.class));
        final String expected = node.toString();
        ExecutorService executor = Executors.newFixedThreadPool(4);
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < 16; i++) {
                futures.add(executor.submit(node::toString));
            }
            // When / Then
            for (Future<String> future : futures) {
                assertEquals(expected, future.get(), "Concurrent rendering must be stable");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("toString keeps the immutable state untouched (framework type present)")
    void toStringShouldKeepImmutableStateUntouchedWhenFrameworkTypeIsPresent() {
        // Given
        DependencyNode node = nodeWithFrameworkType(URI.create(RESOURCE_URI_VALUE), TypeName.get(String.class));
        URI uriBefore = node.getResourceURI();
        Optional<TypeName> typeBefore = node.getFrameworkType();
        String first = node.toString();
        // When
        String second = node.toString();
        // Then
        assertEquals(first, second);
        assertSame(uriBefore, node.getResourceURI());
        assertEquals(typeBefore, node.getFrameworkType());
        assertTrue(typeBefore.isPresent());
    }

    @Test
    @DisplayName("toString performs no normalization or canonicalization of the resource URI")
    void toStringShouldNotNormalizeTheResourceUri() {
        // Given: two URIs that differ only by their encoding
        URI percentEncoded = URI.create("http://example.com/a%20b");
        URI plusEncoded = URI.create("http://example.com/a+b");
        // When
        String first = nodeWithoutFrameworkType(percentEncoded).toString();
        String second = nodeWithoutFrameworkType(plusEncoded).toString();
        // Then
        assertEquals("DependencyNode [resourceURI=http://example.com/a%20b]", first);
        assertEquals("DependencyNode [resourceURI=http://example.com/a+b]", second);
        assertNotEquals(first, second, "The raw URI text must be echoed back without normalization");
    }

    @Test
    @DisplayName("toString propagates an IllegalStateException raised while rendering the resource URI")
    void toStringShouldPropagateIllegalStateExceptionFromResourceUriRendering() {
        // Given: a misbehaving (mocked) URI whose textual representation cannot be determined
        URI brokenUri = uriMockFailingOnToString(new IllegalStateException("bad uri"));
        DependencyNode node = nodeWithoutFrameworkType(brokenUri);
        // When / Then: the exception escapes untouched - no partial string is ever returned
        IllegalStateException thrown = assertThrows(IllegalStateException.class, node::toString);
        assertEquals("bad uri", thrown.getMessage(), "The exception must not be wrapped or suppressed");
    }

    @Test
    @DisplayName("toString propagates a NullPointerException raised by the resource URI rendering")
    void toStringShouldPropagateNullPointerRaisedByResourceUriRendering() {
        // Given: a misbehaving (mocked) URI stub failing with an NPE while a framework type is present
        URI explodingUri = uriMockFailingOnToString(new NullPointerException("uri exploded"));
        DependencyNode node = DependencyNode.builder().withResourceURI(explodingUri).withFrameworkType(Optional.of(TypeName.get(String.class))).build();
        // When
        NullPointerException thrown = assertThrows(NullPointerException.class, node::toString);
        // Then: the NPE originates from the URI stub, not from DependencyNode.toString()
        assertEquals("uri exploded", thrown.getMessage());
        assertTrue(Stream.of(thrown.getStackTrace()).noneMatch(frame -> DependencyNode.class.getName().equals(frame.getClassName())), "The originating stack frame must be the URI stub");
    }

    @Test
    @DisplayName("toString evaluates the resource URI fragment before the framework type")
    void toStringShouldEvaluateTheResourceUriFragmentBeforeTheFrameworkType() {
        // Given: a URI stub failing with an IllegalArgumentException, plus a perfectly valid type
        AtomicInteger uriRenderings = new AtomicInteger();
        URI failingUri = uriMockCountingAndFailingOnToString(uriRenderings, new IllegalArgumentException("uri boom"));
        DependencyNode node = DependencyNode.builder().withResourceURI(failingUri).withFrameworkType(Optional.of(TypeName.get(String.class))).build();
        // When
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, node::toString);
        // Then: left-to-right evaluation - the URI fragment fails first and aborts the chain
        assertEquals("uri boom", thrown.getMessage());
        assertEquals(1, uriRenderings.get(), "The resource URI is rendered exactly once before the failure");
    }

    @Test
    @DisplayName("toString propagates an AssertionError raised by the resource URI rendering")
    void toStringShouldPropagateAssertionErrorFromResourceUriRendering() {
        // Given
        URI brokenUri = uriMockFailingOnToString(new AssertionError("invariant violated"));
        DependencyNode node = nodeWithoutFrameworkType(brokenUri);
        // When / Then: Errors must not be swallowed nor converted into a fallback string
        AssertionError thrown = assertThrows(AssertionError.class, node::toString);
        assertEquals("invariant violated", thrown.getMessage());
    }
}
