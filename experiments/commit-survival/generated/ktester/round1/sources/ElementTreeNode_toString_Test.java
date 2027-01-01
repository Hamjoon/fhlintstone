package de.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_toString_Test {

    private static final String LOCAL_NAME = "localName";

    private static final String SLICE_NAME = "sliceName";

    /**
     * Shared dependency created once for the whole test class.
     */
    private static IElementDefinitionAccessor sharedSnapshotElement;

    /**
     * Dependency recreated before every single test.
     */
    @Mock
    private IElementDefinitionAccessor snapshotElement;

    /**
     * Subjects under test.
     */
    private ElementTreeNode nodeWithoutSlice;

    private ElementTreeNode nodeWithSlice;

    private ElementTreeNode nodeWithSharedSnapshotElement;

    /**
     * Prefix produced by the outermost concatenation of the focal method.
     */
    private static final String PREFIX = "ElementTreeNode [snapshotElement=";

    /**
     * Strategy deciding how a stand-in snapshot element renders itself.
     */
    @FunctionalInterface
    private interface AccessorRenderer {

        String render();
    }

    /**
     * Instrumented slice payload counting the number of renderings.
     */
    private static final class CountingSlicePayload {

        private final String representation;

        private final AtomicInteger invocations = new AtomicInteger();

        private CountingSlicePayload(final String representation) {
            this.representation = representation;
        }

        static CountingSlicePayload of(final String representation) {
            return new CountingSlicePayload(representation);
        }

        @Override
        public String toString() {
            invocations.incrementAndGet();
            return representation;
        }

        int invocations() {
            return invocations.get();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The snapshot element is the only external dependency of ElementTreeNode.
        sharedSnapshotElement = mock(IElementDefinitionAccessor.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        nodeWithoutSlice = ElementTreeNode.builder().withSnapshotElement(snapshotElement).withLocalName(LOCAL_NAME).build();
        nodeWithSlice = ElementTreeNode.builder().withSnapshotElement(snapshotElement).withLocalName(LOCAL_NAME).withSliceName(Optional.of(SLICE_NAME)).build();
        nodeWithSharedSnapshotElement = ElementTreeNode.builder().withSnapshotElement(sharedSnapshotElement).withLocalName(LOCAL_NAME).withSliceName(Optional.of(SLICE_NAME)).build();
    }

    @AfterEach
    void teardownAfterEach() {
        nodeWithoutSlice = null;
        nodeWithSlice = null;
        nodeWithSharedSnapshotElement = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedSnapshotElement = null;
    }

    static Stream<Arguments> fullyPopulatedNodes() {
        return Stream.of(Arguments.of("non-null snapshot element, local name and slice name", "SnapshotAccessor#1", "value", Optional.of("slice1"), true, "ElementTreeNode [snapshotElement=SnapshotAccessor#1, localName=value, " + "sliceName=Optional[slice1]]"), Arguments.of("@Builder.Default keeps Optional.empty() when no slice name is supplied", "SnapshotAccessor#2", "extension", Optional.empty(), false, "ElementTreeNode [snapshotElement=SnapshotAccessor#2, localName=extension, " + "sliceName=Optional.empty]"), Arguments.of("empty strings are neither skipped nor trimmed", "SnapshotAccessor#3", "", Optional.of(""), true, "ElementTreeNode [snapshotElement=SnapshotAccessor#3, localName=, " + "sliceName=Optional[]]"));
    }

    static Stream<Arguments> nodesWithMissingFieldValues() {
        return Stream.of(Arguments.of("null snapshotElement renders as the literal text 'null'", null, "value", Optional.<String>empty(), "ElementTreeNode [snapshotElement=null, localName=value, sliceName=Optional.empty]"), Arguments.of("null localName renders as the literal 'null' while other fields stay intact", "SnapshotAccessor#4", null, Optional.of("sliceA"), "ElementTreeNode [snapshotElement=SnapshotAccessor#4, localName=null, " + "sliceName=Optional[sliceA]]"));
    }

    /**
     * Builds a representative subject under test.
     */
    private static ElementTreeNode representativeNode(final String accessorLabel, final String localName, final Optional<String> sliceName) {
        return ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> accessorLabel)).withLocalName(localName).withSliceName(sliceName).build();
    }

    /**
     * Creates a stand-in for {@link IElementDefinitionAccessor} whose {@code toString()} behaviour is
     * fully controlled by the caller. A JDK dynamic proxy is used because Mockito explicitly refuses
     * to stub {@code toString()}.
     */
    private static IElementDefinitionAccessor stubbedAccessor(final AccessorRenderer renderer) {
        return (IElementDefinitionAccessor) Proxy.newProxyInstance(IElementDefinitionAccessor.class.getClassLoader(), new Class<?>[] { IElementDefinitionAccessor.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "toString":
                    return renderer.render();
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == (args == null || args.length == 0 ? null : args[0]);
                default:
                    return null;
            }
        });
    }

    /**
     * Slice payload rendering a fixed representation (may be {@code null}).
     */
    private static Object slicePayloadRendering(final String representation) {
        return new Object() {

            @Override
            public String toString() {
                return representation;
            }
        };
    }

    /**
     * Slice payload whose rendering fails with the supplied runtime failure.
     */
    private static Object slicePayloadFailingWith(final RuntimeException failure) {
        return new Object() {

            @Override
            public String toString() {
                throw failure;
            }
        };
    }

    /**
     * Slice payload whose rendering fails with the supplied error.
     */
    private static Object slicePayloadFailingWithError(final Error error) {
        return new Object() {

            @Override
            public String toString() {
                throw error;
            }
        };
    }

    /**
     * Executes the focal method and fails the test if any exception escapes.
     */
    private static String assertDoesNotThrowInternal(final ElementTreeNode node) {
        return assertDoesNotThrowSupplier(node);
    }

    private static String assertDoesNotThrowSupplier(final ElementTreeNode node) {
        try {
            return node.toString();
        } catch (RuntimeException e) {
            throw new AssertionError("toString() must be null-safe", e);
        }
    }

    /**
     * Forces the private {@code sliceName} field to the given value (see javadoc of the caller).
     */
    private static void forceSliceName(final ElementTreeNode node, final Optional<String> value) {
        try {
            final Field field = ElementTreeNode.class.getDeclaredField("sliceName");
            field.setAccessible(true);
            field.set(node, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to prepare the test fixture", e);
        }
    }

    /**
     * Counts non-overlapping occurrences of {@code needle} in {@code haystack}.
     */
    private static int countOccurrences(final String haystack, final String needle) {
        int count = 0;
        int index = haystack.indexOf(needle);
        while (index >= 0) {
            count++;
            index = haystack.indexOf(needle, index + needle.length());
        }
        return count;
    }

    /**
     * Repeats a character without relying on {@code String#repeat}.
     */
    private static String repeat(final char character, final int times) {
        final StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Builds {@code depth} nested renderings ending with the literal 'leaf'.
     */
    private static String nestedRendering(final int depth) {
        return depth <= 0 ? "leaf" : PREFIX + nestedRendering(depth - 1);
    }

    @Test
    void test_ToString_ContainsAllComponents() {
        final var result = nodeWithoutSlice.toString();
        assertNotNull(result);
        assertTrue(result.startsWith("ElementTreeNode ["), result);
        assertTrue(result.contains("snapshotElement=" + snapshotElement), result);
        assertTrue(result.contains("localName=" + LOCAL_NAME), result);
        assertTrue(result.contains("sliceName=" + Optional.empty()), result);
        assertTrue(result.endsWith("]"), result);
    }

    @Test
    void test_ToString_WithDefaultSliceName() {
        final var expected = "ElementTreeNode [snapshotElement=" + snapshotElement + ", localName=" + LOCAL_NAME + ", sliceName=" + Optional.empty() + "]";
        assertEquals(Optional.empty(), nodeWithoutSlice.getSliceName());
        assertEquals(expected, nodeWithoutSlice.toString());
    }

    @Test
    void test_ToString_WithPresentSliceName() {
        final var expected = "ElementTreeNode [snapshotElement=" + snapshotElement + ", localName=" + LOCAL_NAME + ", sliceName=" + Optional.of(SLICE_NAME) + "]";
        assertEquals(Optional.of(SLICE_NAME), nodeWithSlice.getSliceName());
        assertEquals(expected, nodeWithSlice.toString());
    }

    @Test
    void test_ToString_UsesGivenSnapshotElement() {
        final var expected = "ElementTreeNode [snapshotElement=" + sharedSnapshotElement + ", localName=" + LOCAL_NAME + ", sliceName=" + Optional.of(SLICE_NAME) + "]";
        assertSame(sharedSnapshotElement, nodeWithSharedSnapshotElement.getSnapshotElement());
        assertEquals(LOCAL_NAME, nodeWithSharedSnapshotElement.getLocalName());
        assertEquals(expected, nodeWithSharedSnapshotElement.toString());
    }

    @Test
    void test_ToString_WithUnsetComponents() {
        final var node = ElementTreeNode.builder().build();
        final var expected = "ElementTreeNode [snapshotElement=null, localName=null, sliceName=" + Optional.empty() + "]";
        assertEquals(expected, node.toString());
    }

    @Test
    void test_ToString_IsStableAcrossInvocations() {
        final var first = nodeWithSlice.toString();
        final var second = nodeWithSlice.toString();
        assertEquals(first, second);
        assertEquals(nodeWithSlice.toString(), first);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fullyPopulatedNodes")
    @DisplayName("toString() renders a fully populated node verbatim")
    void test_ToString_FullyPopulatedNode(final String scenario, final String accessorLabel, final String localName, final Optional<String> sliceName, final boolean applySliceName, final String expected) {
        var builder = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> accessorLabel)).withLocalName(localName);
        if (applySliceName) {
            builder = builder.withSliceName(sliceName);
        }
        final var node = builder.build();
        assertEquals(expected, node.toString(), scenario);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nodesWithMissingFieldValues")
    @DisplayName("toString() is null-safe for missing field references")
    void test_ToString_NullFieldValues(final String scenario, final String accessorLabel, final String localName, final Optional<String> sliceName, final String expected) {
        var builder = ElementTreeNode.builder().withLocalName(localName);
        if (accessorLabel != null) {
            builder = builder.withSnapshotElement(stubbedAccessor(() -> accessorLabel));
        }
        final var node = builder.withSliceName(sliceName).build();
        // The concatenation chain must never dereference a null field reference.
        final var rendered = assertDoesNotThrowInternal(node);
        assertEquals(expected, rendered, scenario);
    }

    @Test
    @DisplayName("toString() renders an explicitly nulled sliceName field as 'null'")
    void test_ToString_ExplicitlyNulledSliceNameField_RendersLiteralNull() {
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#5")).withLocalName("value").build();
        // The Lombok builder cannot distinguish "not supplied" from "explicitly supplied as null"
        // for @Builder.Default fields, hence the null branch of the concatenation chain is prepared
        // reflectively to keep this test deterministic.
        forceSliceName(node, null);
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#5, localName=value, " + "sliceName=null]", node.toString());
    }

    @Test
    @DisplayName("toString() is null-safe when every field is null")
    void test_ToString_AllFieldsNull_RendersWellFormedString() {
        final var node = ElementTreeNode.builder().build();
        forceSliceName(node, null);
        assertEquals("ElementTreeNode [snapshotElement=null, localName=null, sliceName=null]", node.toString());
    }

    @Test
    @DisplayName("toString() starts with the class prefix and ends with a closing bracket")
    void test_ToString_HasExpectedPrefixAndSuffix() {
        final var node = representativeNode("SnapshotAccessor#1", "value", Optional.of("slice1"));
        final var rendered = node.toString();
        assertTrue(rendered.startsWith(PREFIX), rendered);
        assertTrue(rendered.endsWith("]"), rendered);
    }

    @Test
    @DisplayName("toString() emits exactly one labelled segment per field")
    void test_ToString_EveryFieldContributesExactlyOneLabelledSegment() {
        final var node = representativeNode("SnapshotAccessor#1", "value", Optional.of("slice1"));
        final var rendered = node.toString();
        assertTrue(rendered.contains(", localName="), rendered);
        assertTrue(rendered.contains(", sliceName="), rendered);
        assertTrue(rendered.contains("SnapshotAccessor#1"), rendered);
        assertTrue(rendered.contains("value"), rendered);
        assertTrue(rendered.contains("slice1"), rendered);
        assertEquals(1, countOccurrences(rendered, "snapshotElement="), rendered);
        assertEquals(1, countOccurrences(rendered, "localName="), rendered);
        assertEquals(1, countOccurrences(rendered, "sliceName="), rendered);
    }

    @Test
    @DisplayName("toString() is deterministic and side-effect free for a fixed object state")
    void test_ToString_IsDeterministicForAFixedState() {
        final var node = representativeNode("SnapshotAccessor#1", "value", Optional.of("slice1"));
        // Covered additionally by test_ToString_IsStableAcrossInvocations() above.
        assertEquals(node.toString(), node.toString());
        assertEquals(node.toString(), node.toString());
    }

    @Test
    @DisplayName("toString() does not mutate the immutable state of the node")
    void test_ToString_DoesNotMutateInternalState() {
        final var node = representativeNode("SnapshotAccessor#1", "value", Optional.of("slice1"));
        final var elementBefore = node.getSnapshotElement();
        final var localNameBefore = node.getLocalName();
        final var sliceNameBefore = node.getSliceName();
        node.toString();
        assertSame(elementBefore, node.getSnapshotElement());
        assertEquals(localNameBefore, node.getLocalName());
        assertEquals(sliceNameBefore, node.getSliceName());
    }

    @Test
    @DisplayName("structurally equal nodes render identical strings")
    void test_ToString_StructurallyEqualNodes_RenderIdenticalStrings() {
        final var accessor = stubbedAccessor(() -> "SnapshotAccessor#equal");
        final var nodeA = ElementTreeNode.builder().withSnapshotElement(accessor).withLocalName("value").withSliceName(Optional.of("s")).build();
        final var nodeB = ElementTreeNode.builder().withSnapshotElement(accessor).withLocalName("value").withSliceName(Optional.of("s")).build();
        assertTrue(nodeA.equals(nodeB));
        assertEquals(nodeA.toString(), nodeB.toString());
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#equal, localName=value, " + "sliceName=Optional[s]]", nodeA.toString());
    }

    @Test
    @DisplayName("nodes differing only in localName render different strings")
    void test_ToString_NodesDifferingOnlyInLocalName_RenderDifferentStrings() {
        final var accessor = stubbedAccessor(() -> "SnapshotAccessor#diff");
        final var nodeA = ElementTreeNode.builder().withSnapshotElement(accessor).withLocalName("value").build();
        final var nodeB = ElementTreeNode.builder().withSnapshotElement(accessor).withLocalName("other").build();
        assertNotEquals(nodeA.toString(), nodeB.toString());
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#diff, localName=value, " + "sliceName=Optional.empty]", nodeA.toString());
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#diff, localName=other, " + "sliceName=Optional.empty]", nodeB.toString());
    }

    @Test
    @DisplayName("toString() emits field values verbatim (quotes, slashes, ampersands, spaces)")
    void test_ToString_RendersSpecialCharactersVerbatim() {
        final var localName = "element/name with spaces \"quotes\" & 'apostrophes'";
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#6")).withLocalName(localName).withSliceName(Optional.of("my slice")).build();
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#6, localName=" + localName + ", sliceName=Optional[my slice]]", node.toString());
    }

    @Test
    @DisplayName("toString() performs no escaping of control characters, unicode or emoji")
    void test_ToString_RendersControlCharactersAndUnicodeVerbatim() {
        final var localName = "value\nwith-newline\tand-tab";
        final var slice = "sl\u00eece_\u00e9\u4e2d\ud83d\ude00";
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#7")).withLocalName(localName).withSliceName(Optional.of(slice)).build();
        final var rendered = node.toString();
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#7, localName=" + localName + ", sliceName=Optional[" + slice + "]]", rendered);
        assertTrue(rendered.contains("\n"), "the raw newline must not be escaped");
        assertTrue(rendered.contains("\t"), "the raw tab must not be escaped");
        assertTrue(rendered.contains(slice), "unicode/emoji content must be preserved");
    }

    @Test
    @DisplayName("toString() does not mask delimiter sequences contained in field values")
    void test_ToString_DelimiterSequencesInsideFieldValuesAreAppendedRaw() {
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#8")).withLocalName("a, sliceName=fake]").withSliceName(Optional.of("]")).build();
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#8, localName=a, " + "sliceName=fake], sliceName=Optional[]]]", node.toString());
    }

    @Test
    @DisplayName("toString() never truncates very long field values")
    void test_ToString_DoesNotTruncateVeryLongFieldValues() {
        final var accessorValue = repeat('y', 10_000);
        final var localName = repeat('x', 10_000);
        final var sliceValue = repeat('z', 10_000);
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> accessorValue)).withLocalName(localName).withSliceName(Optional.of(sliceValue)).build();
        final var rendered = node.toString();
        assertEquals(PREFIX + accessorValue + ", localName=" + localName + ", sliceName=Optional[" + sliceValue + "]]", rendered);
        assertTrue(rendered.length() >= 30_000, "length was " + rendered.length());
        assertTrue(rendered.contains(localName));
    }

    @Test
    @DisplayName("toString() propagates an IllegalStateException from the snapshot element unchanged")
    void test_ToString_PropagatesIllegalStateExceptionFromSnapshotElement() {
        final var failure = new IllegalStateException("accessor broken");
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            throw failure;
        })).withLocalName("value").withSliceName(Optional.of("slice1")).build();
        final var thrown = assertThrows(IllegalStateException.class, node::toString);
        assertSame(failure, thrown);
        assertEquals("accessor broken", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() preserves the identity of a NullPointerException raised by the snapshot element")
    void test_ToString_PropagatesNullPointerExceptionIdentity() {
        final var failure = new NullPointerException();
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            throw failure;
        })).withLocalName("value").build();
        // Distinguishes "delegate throws NPE" from "field reference is null" (which renders 'null').
        assertSame(failure, assertThrows(NullPointerException.class, node::toString));
    }

    @Test
    @DisplayName("toString() propagates an Error raised by the snapshot element")
    void test_ToString_PropagatesAssertionErrorFromSnapshotElement() {
        final var error = new AssertionError("fatal accessor state");
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            throw error;
        })).withLocalName("value").withSliceName(Optional.of("slice1")).build();
        assertSame(error, assertThrows(AssertionError.class, node::toString));
    }

    @Test
    @DisplayName("toString() renders a null toString() of the snapshot element as the literal 'null'")
    void test_ToString_RendersNullToStringOfSnapshotElementAsLiteralNull() {
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> null)).withLocalName("value").build();
        assertEquals("ElementTreeNode [snapshotElement=null, localName=value, " + "sliceName=Optional.empty]", node.toString());
    }

    @Test
    @DisplayName("toString() caches nothing: a transient collaborator failure affects only one invocation")
    void test_ToString_TransientSnapshotFailureDoesNotPoisonTheInstance() {
        final var invocations = new AtomicInteger();
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            if (invocations.incrementAndGet() == 1) {
                throw new IllegalStateException("transient");
            }
            return "SnapshotAccessor#9";
        })).withLocalName("value").withSliceName(Optional.of("slice1")).build();
        assertThrows(IllegalStateException.class, node::toString);
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#9, localName=value, " + "sliceName=Optional[slice1]]", node.toString());
    }

    @Test
    @DisplayName("toString() propagates a failure raised by the slice payload")
    void test_ToString_PropagatesIllegalArgumentFromSlicePayload() {
        final var failure = new IllegalArgumentException("bad slice");
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#10")).withLocalName("value").withSliceName(sliceBox(slicePayloadFailingWith(failure))).build();
        final var thrown = assertThrows(IllegalArgumentException.class, node::toString);
        assertSame(failure, thrown);
        assertEquals("bad slice", thrown.getMessage());
    }

    @Test
    @DisplayName("toString() renders a slice payload with a null toString() as 'Optional[null]'")
    void test_ToString_RendersSlicePayloadWithNullToStringAsOptionalNull() {
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#11")).withLocalName("value").withSliceName(sliceBox(slicePayloadRendering(null))).build();
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#11, localName=value, " + "sliceName=Optional[null]]", node.toString());
    }

    @Test
    @DisplayName("toString() evaluates left-to-right: the first failing operand aborts the rendering")
    void test_ToString_FirstFailingOperandAbortsEvaluation() {
        final var payload = CountingSlicePayload.of("slicePayload");
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            throw new IllegalStateException("first");
        })).withLocalName("value").withSliceName(sliceBox(payload)).build();
        final var thrown = assertThrows(IllegalStateException.class, node::toString);
        assertEquals("first", thrown.getMessage());
        assertEquals(0, payload.invocations(), "the slice payload must never be rendered");
    }

    @Test
    @DisplayName("toString() yields no partial representation when a single operand fails")
    void test_ToString_SingleFailingOperandInvalidatesWholeRendering() {
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            throw new IllegalStateException("only snapshot fails");
        })).withLocalName("value").withSliceName(Optional.empty()).build();
        assertThrows(IllegalStateException.class, node::toString);
    }

    @Test
    @DisplayName("toString() propagates an Error raised by the slice payload")
    void test_ToString_PropagatesAssertionErrorFromSlicePayload() {
        final var error = new AssertionError("slice fatal");
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#12")).withLocalName("value").withSliceName(sliceBox(slicePayloadFailingWithError(error))).build();
        assertSame(error, assertThrows(AssertionError.class, node::toString));
    }

    @Test
    @DisplayName("toString() short-circuits: a failing first operand prevents any further rendering")
    void test_ToString_ShortCircuitsWhenFirstOperandFails() {
        final var payload = CountingSlicePayload.of("slicePayload");
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            throw new IllegalStateException("abort");
        })).withLocalName("value").withSliceName(sliceBox(payload)).build();
        assertThrows(IllegalStateException.class, node::toString);
        assertEquals(0, payload.invocations());
    }

    @Test
    @DisplayName("toString() invokes each delegate exactly once per rendering")
    void test_ToString_InvokesEachDelegateExactlyOnce() {
        final var accessorCalls = new AtomicInteger();
        final var payload = CountingSlicePayload.of("slicePayload");
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            accessorCalls.incrementAndGet();
            return "SnapshotAccessor#13";
        })).withLocalName("value").withSliceName(sliceBox(payload)).build();
        final var rendered = node.toString();
        assertEquals(1, accessorCalls.get());
        assertEquals(1, payload.invocations());
        assertEquals("ElementTreeNode [snapshotElement=SnapshotAccessor#13, localName=value, " + "sliceName=Optional[slicePayload]]", rendered);
    }

    @Test
    @DisplayName("toString() recomputes the representation on every call (no memoization)")
    void test_ToString_RecomputesRepresentationOnEveryCall() {
        final var accessorCalls = new AtomicInteger();
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> {
            accessorCalls.incrementAndGet();
            return "SnapshotAccessor#14";
        })).withLocalName("value").withSliceName(Optional.of("slice1")).build();
        node.toString();
        node.toString();
        assertEquals(2, accessorCalls.get());
    }

    @Test
    @DisplayName("a 'present but empty' slice is rejected by Optional.of(...) before toString() is reachable")
    void test_Build_PresentButEmptySliceThrowsBeforeToStringIsReachable() {
        final var accessor = stubbedAccessor(() -> "SnapshotAccessor#14");
        assertThrows(NullPointerException.class, () -> ElementTreeNode.builder().withSnapshotElement(accessor).withLocalName("value").withSliceName(Optional.<String>of(null)).build());
    }

    @Test
    @DisplayName("an unset snapshotElement combined with the @Builder.Default sliceName renders safely")
    void test_Build_UnsetSnapshotElement_AppliesBuilderDefaultSliceName() {
        final var node = ElementTreeNode.builder().withLocalName("value").build();
        assertEquals(Optional.empty(), node.getSliceName());
        assertEquals("ElementTreeNode [snapshotElement=null, localName=value, " + "sliceName=Optional.empty]", node.toString());
    }

    @Test
    @DisplayName("the rendered string is bound to the built instance, not to later builder mutations")
    void test_BuilderReuse_BindsRenderedStateToBuiltInstances() {
        final var accessor = stubbedAccessor(() -> "SnapshotAccessor#builder");
        var builder = ElementTreeNode.builder().withSnapshotElement(accessor);
        final var node1 = builder.withLocalName("first").build();
        final var node2 = builder.withLocalName("second").build();
        assertTrue(node1.toString().contains("localName=first"), node1.toString());
        assertTrue(node2.toString().contains("localName=second"), node2.toString());
        assertNotEquals(node1.toString(), node2.toString());
    }

    @Test
    @DisplayName("a self-referential snapshot element causes unbounded recursion (StackOverflowError)")
    void test_ToString_SelfReferentialDelegateOverflowsTheStack() throws InterruptedException {
        final AtomicReference<ElementTreeNode> owner = new AtomicReference<>();
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(owner::toString)).withLocalName("value").withSliceName(Optional.of("slice1")).build();
        owner.set(node);
        // Executed on a dedicated thread so that the StackOverflowError cannot destabilise the
        // reporting of the test framework itself.
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final Thread renderer = new Thread(() -> {
            try {
                node.toString();
            } catch (Throwable thrown) {
                failure.set(thrown);
            }
        }, "self-referential-toString");
        renderer.start();
        renderer.join(TimeUnit.SECONDS.toMillis(30));
        assertTrue(failure.get() instanceof StackOverflowError, "expected a StackOverflowError but got: " + failure.get());
    }

    @Test
    @DisplayName("a bounded nested rendering is echoed verbatim without any cycle detection")
    void test_ToString_EchoesBoundedNestedRenderingVerbatim() {
        final var depth = 100;
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> nestedRendering(depth))).withLocalName("value").withSliceName(Optional.of("slice1")).build();
        final var rendered = node.toString();
        assertEquals(PREFIX + nestedRendering(depth) + ", localName=value, sliceName=Optional[slice1]]", rendered);
        // one prefix of the node itself plus 'depth' nested prefixes
        assertEquals(depth + 1, countOccurrences(rendered, PREFIX));
    }

    @Test
    @DisplayName("8000 concurrent invocations on a shared node all return the identical string")
    void test_ToString_IsSafeUnderConcurrentAccessOnASharedNode() throws Exception {
        final var node = ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#15")).withLocalName("value").withSliceName(Optional.of("slice1")).build();
        final var expected = "ElementTreeNode [snapshotElement=SnapshotAccessor#15, localName=value, " + "sliceName=Optional[slice1]]";
        final var threads = 8;
        final var iterations = 1000;
        final var results = new ConcurrentLinkedQueue<String>();
        final var failures = new ConcurrentLinkedQueue<Throwable>();
        final var startLine = new CountDownLatch(1);
        final var executor = Executors.newFixedThreadPool(threads);
        final List<Future<?>> futures = new ArrayList<>(threads);
        for (int i = 0; i < threads; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startLine.await();
                    for (int j = 0; j < iterations; j++) {
                        results.add(node.toString());
                    }
                } catch (Throwable failure) {
                    failures.add(failure);
                }
            }));
        }
        startLine.countDown();
        for (final Future<?> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        executor.shutdownNow();
        assertTrue(failures.isEmpty(), "unexpected failures: " + failures);
        assertEquals(threads * iterations, results.size());
        assertTrue(results.stream().allMatch(expected::equals), "results were not uniform");
    }

    @Test
    @DisplayName("rendering is purely instance-local: 100 nodes rendered concurrently show no cross-talk")
    void test_ToString_IsInstanceLocalUnderConcurrentAccess() throws Exception {
        final var nodeCount = 100;
        final var expectedByLocalName = new HashMap<String, String>();
        final List<ElementTreeNode> nodes = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            final int index = i;
            final var localName = "node-" + index;
            nodes.add(ElementTreeNode.builder().withSnapshotElement(stubbedAccessor(() -> "SnapshotAccessor#" + index)).withLocalName(localName).withSliceName(Optional.of("slice-" + index)).build());
            expectedByLocalName.put(localName, "ElementTreeNode [snapshotElement=SnapshotAccessor#" + index + ", localName=" + localName + ", sliceName=Optional[slice-" + index + "]]");
        }
        final var renderedByLocalName = new ConcurrentHashMap<String, String>();
        final var failures = new ConcurrentLinkedQueue<Throwable>();
        final var startLine = new CountDownLatch(1);
        final var executor = Executors.newFixedThreadPool(nodeCount);
        final List<Future<?>> futures = new ArrayList<>(nodeCount);
        for (final ElementTreeNode node : nodes) {
            futures.add(executor.submit(() -> {
                try {
                    startLine.await();
                    renderedByLocalName.put(node.getLocalName(), node.toString());
                } catch (Throwable failure) {
                    failures.add(failure);
                }
            }));
        }
        startLine.countDown();
        for (final Future<?> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        executor.shutdownNow();
        assertTrue(failures.isEmpty(), "unexpected failures: " + failures);
        assertEquals(expectedByLocalName, renderedByLocalName);
    }

    /**
     * Boxes an arbitrary payload into an {@code Optional<String>} shaped container so that
     * non-string slice payloads can still be fed into the builder without breaking type inference.
     */
    @SuppressWarnings("unchecked")
    private static Optional<String> sliceBox(final Object payload) {
        return (Optional<String>) (Optional<?>) Optional.of(payload);
    }
}
