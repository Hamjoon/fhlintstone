/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.fhir.elements;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Answers;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.mockito.stubbing.Answer;
import com.google.common.collect.ImmutableList;
import org.mockito.invocation.InvocationOnMock;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ElementTree_toString_Test {

    /**
     * Shared (release independent) structure definition mock, created once for all tests.
     */
    private static IStructureDefinitionAccessor sharedStructureDefinition;

    /**
     * The structure definition handed to the tree under test.
     */
    @Mock
    IStructureDefinitionAccessor structureDefinition;

    /**
     * A second structure definition used for the two argument constructor.
     */
    @Mock
    IStructureDefinitionAccessor baseStructureDefinition;

    /**
     * Mocked root node of the element tree.
     */
    @Mock
    IElementTreeNode rootNode;

    /**
     * Mocked child node, only used to prove that children do not influence the string representation.
     */
    private IElementTreeNode childNode;

    /**
     * The object under test.
     */
    private ElementTree elementTree;

    /**
     * Invocation handler emulating the semantics of {@link Object}.
     */
    private static final class PlainObjectSemanticsHandler implements InvocationHandler {

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) {
            final String name = method.getName();
            if ("toString".equals(name) && method.getParameterCount() == 0) {
                return identityRepresentation(proxy);
            }
            if ("hashCode".equals(name) && method.getParameterCount() == 0) {
                return System.identityHashCode(proxy);
            }
            if ("equals".equals(name) && method.getParameterCount() == 1) {
                return proxy == args[0];
            }
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create the resources that are identical for every single test case once.
        sharedStructureDefinition = mock(IStructureDefinitionAccessor.class, "shared structure definition");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked root node with a single child node (children are irrelevant for toString())
        final var childElement = mock(IElementDefinitionAccessor.class, "child element");
        final var child = mock(IElementTreeNode.class, "child node");
        when(child.getId()).thenReturn("root.child");
        when(child.getSnapshotElement()).thenReturn(childElement);
        when(childElement.getId()).thenReturn(Optional.of("root.child"));
        this.childNode = child;
        when(this.rootNode.getId()).thenReturn("root");
        when(this.rootNode.getChildren()).thenReturn(ImmutableList.of(this.childNode));
        // Given: an element tree that has been populated with a root node
        this.elementTree = new ElementTree(this.structureDefinition);
        this.elementTree.setRootNode(this.rootNode);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references held by the test instance
        this.elementTree = null;
        this.childNode = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Drop the shared resources
        sharedStructureDefinition = null;
    }

    /**
     * Supplies the failure paths of the delegated string rendering.
     */
    static Stream<Arguments> failingCollaborators() {
        final IllegalStateException accessorFailure = new IllegalStateException("accessor-boom");
        final RuntimeException nodeFailure = new RuntimeException("node-boom");
        final AssertionError errorFailure = new AssertionError("node-error");
        return Stream.of(Arguments.of("structure definition throws IllegalStateException", "structureDefinition", accessorFailure), Arguments.of("root node throws RuntimeException", "rootNode", nodeFailure), Arguments.of("root node throws Error", "rootNode", errorFailure));
    }

    /**
     * Supplies the NPE failure paths, including the evaluation order of the concatenation operands.
     */
    static Stream<Arguments> nullPointerFailures() {
        final NullPointerException accessorBoom = new NullPointerException("accessor-boom");
        final NullPointerException nodeBoom = new NullPointerException("node-boom");
        final NullPointerException firstBoom = new NullPointerException("first");
        final NullPointerException secondBoom = new NullPointerException("second");
        return Stream.of(Arguments.of("structure definition raises NPE", accessorBoom, null, accessorBoom), Arguments.of("root node raises NPE", null, nodeBoom, nodeBoom), Arguments.of("both raise NPE - left operand is evaluated first", firstBoom, secondBoom, firstBoom));
    }

    /**
     * Creates a structure definition collaborator whose {@code toString()} renders the given text
     * (which may be {@code null}); every other method returns the Mockito default value.
     */
    private static IStructureDefinitionAccessor structureDefinitionRendering(final String renderedText) {
        return mock(IStructureDefinitionAccessor.class, renderingAnswer(renderedText));
    }

    /**
     * Creates a root node collaborator whose {@code toString()} renders the given text (which may be
     * {@code null}); every other method returns the Mockito default value.
     */
    private static IElementTreeNode rootNodeRendering(final String renderedText) {
        return mock(IElementTreeNode.class, renderingAnswer(renderedText));
    }

    /**
     * An answer that renders {@code renderedText} for {@code toString()} and defaults elsewhere.
     */
    private static Answer<Object> renderingAnswer(final String renderedText) {
        return invocation -> isToStringCall(invocation) ? renderedText : Answers.RETURNS_DEFAULTS.answer(invocation);
    }

    /**
     * An answer that records the invoked method names and renders {@code renderedText} for toString().
     */
    private static Answer<Object> recordingAnswer(final List<String> recordedCalls, final String renderedText) {
        return invocation -> {
            recordedCalls.add(invocation.getMethod().getName());
            return isToStringCall(invocation) ? renderedText : Answers.RETURNS_DEFAULTS.answer(invocation);
        };
    }

    /**
     * An answer that lets {@code toString()} fail with the given throwable.
     */
    private static Answer<Object> throwingAnswer(final Throwable failure) {
        return invocation -> {
            if (isToStringCall(invocation)) {
                throw failure;
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        };
    }

    /**
     * Detects calls of {@link Object#toString()} on a mock.
     */
//     private static boolean isToStringCall(final Invocation invocation) {
//         final Method method = invocation.getMethod();
//         return "toString".equals(method.getName()) && method.getDeclaringClass() == Object.class && method.getParameterCount() == 0;
//     }

    /**
     * Detaches the (final) structure definition reference from the tree under test so that the
     * {@code null} rendering branch can be verified. Reflection is used because the field is final and
     * no public API allows clearing it.
     */
    private static void detachStructureDefinition(final ElementTree tree) {
        try {
            final Field field = ElementTree.class.getDeclaredField("structureDefinition");
            field.setAccessible(true);
            field.set(tree, null);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to detach the structure definition of the tree", e);
        }
    }

    /**
     * Renders an object exactly like {@code java.lang.Object#toString()} would.
     */
    private static String identityRepresentation(final Object target) {
        return target.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(target));
    }

    @Test
    void test_ToString_ShouldContainStructureDefinitionAndRootNode() {
        // When
        final String result = this.elementTree.toString();
        // Then
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=" + this.structureDefinition + ", rootNode=" + this.rootNode + "]");
    }

    @Test
    void test_ToString_ShouldBeStableAcrossInvocations() {
        // When
        final String first = this.elementTree.toString();
        final String second = this.elementTree.toString();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(this.elementTree.getStructureDefinition()).isSameAs(this.structureDefinition);
        assertThat(this.elementTree.getRootNode()).isSameAs(this.rootNode);
    }

    @Test
    void test_ToString_ShouldRenderNullRootNode() {
        // Given: a freshly created tree without any root node
        final var tree = new ElementTree(sharedStructureDefinition);
        // When
        final String result = tree.toString();
        // Then
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=" + sharedStructureDefinition + ", rootNode=null]");
    }

    @Test
    void test_ToString_ShouldIgnoreBaseStructureDefinition() {
        // Given: a tree that also carries a base structure definition
        final var tree = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        tree.setRootNode(this.rootNode);
        // When
        final String result = tree.toString();
        // Then: only the primary structure definition and the root node are rendered
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=" + this.structureDefinition + ", rootNode=" + this.rootNode + "]");
        assertThat(result).doesNotContain(String.valueOf(this.baseStructureDefinition));
    }

    @Test
    void test_ToString_ShouldReflectChangedRootNode() {
        // Given / When: the root node is replaced after construction
        final var otherRoot = mock(IElementTreeNode.class, "other root node");
        when(otherRoot.getId()).thenReturn("other.root");
        this.elementTree.setRootNode(otherRoot);
        // Then
        assertThat(this.elementTree.toString()).isEqualTo("ElementTree [structureDefinitionAccessor=" + this.structureDefinition + ", rootNode=" + otherRoot + "]");
    }

    @Test
    void test_ToString_ShouldDeriveDynamicPartsFromCollaboratorRepresentations() {
        // Given: collaborators that render distinctive marker strings (proving nothing is hard coded)
        final var structure = structureDefinitionRendering("MockStructureDefinition");
        final var root = rootNodeRendering("MockRootNode");
        final var tree = new ElementTree(structure);
        tree.setRootNode(root);
        // When
        final String result = tree.toString();
        // Then: the skeleton is emitted and both dynamic parts stem from the collaborators themselves
        assertThat(result).startsWith("ElementTree [structureDefinitionAccessor=");
        assertThat(result).endsWith("]");
        assertThat(result).contains(", rootNode=");
        assertThat(result).contains(structure.toString());
        assertThat(result).contains(root.toString());
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=MockStructureDefinition, rootNode=MockRootNode]");
    }

    @ParameterizedTest(name = "nullStructureDefinition={0}, nullRootNode={1}")
    @CsvSource({ "false,true", "true,false", "true,true" })
    void test_ToString_ShouldRenderNullCollaboratorsGracefully(final boolean nullStructureDefinition, final boolean nullRootNode) {
        // Given: a freshly created tree, optionally detached from its structure definition
        final var tree = new ElementTree(sharedStructureDefinition);
        if (nullStructureDefinition) {
            detachStructureDefinition(tree);
        }
        if (!nullRootNode) {
            tree.setRootNode(this.rootNode);
        }
        // When
        final String result = tree.toString();
        // Then: a null reference is rendered as the literal 'null' - no NullPointerException is thrown
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=" + (nullStructureDefinition ? "null" : sharedStructureDefinition) + ", rootNode=" + (nullRootNode ? "null" : this.rootNode) + "]");
    }

    @Test
    void test_ToString_ShouldOnlyRequestTheStringRepresentationFromItsCollaborators() {
        // Given: mocks that record every intercepted call
        final List<String> structureCalls = new ArrayList<>();
        final List<String> nodeCalls = new ArrayList<>();
        final var structure = mock(IStructureDefinitionAccessor.class, recordingAnswer(structureCalls, "MockStructureDefinition"));
        final var root = mock(IElementTreeNode.class, recordingAnswer(nodeCalls, "MockRootNode"));
        final var tree = new ElementTree(structure);
        tree.setRootNode(root);
        // Reset the recordings so that only the interactions triggered by toString() are inspected
        structureCalls.clear();
        nodeCalls.clear();
        // When
        final String result = tree.toString();
        // Then: toString() is the only external call performed and it hits both collaborators
        assertThat(result).isNotNull();
        assertThat(structureCalls).containsExactly("toString");
        assertThat(nodeCalls).containsExactly("toString");
    }

    @ParameterizedTest(name = "structureDefinition renders null={0}, rootNode renders null={1}")
    @CsvSource({ "false,true", "true,false", "true,true" })
    void test_ToString_ShouldRenderCollaboratorsWhoseToStringReturnsNull(final boolean nullStructureText, final boolean nullNodeText) {
        // Given: hand written fakes whose toString() explicitly returns null (a plain mock cannot do this)
        final var structure = structureDefinitionRendering(nullStructureText ? null : "MockStructureDefinition");
        final var root = rootNodeRendering(nullNodeText ? null : "MockRootNode");
        final var tree = new ElementTree(structure);
        tree.setRootNode(root);
        // When
        final String result = tree.toString();
        // Then: Java's string concatenation converts a null toString() result into the literal 'null'
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=" + (nullStructureText ? "null" : "MockStructureDefinition") + ", rootNode=" + (nullNodeText ? "null" : "MockRootNode") + "]");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("failingCollaborators")
    void test_ToString_ShouldPropagateCollaboratorFailuresUnchanged(final String description, final String failingCollaborator, final Throwable failure) {
        // Given: exactly one collaborator fails while rendering its string representation
        final var structure = "structureDefinition".equals(failingCollaborator) ? mock(IStructureDefinitionAccessor.class, throwingAnswer(failure)) : structureDefinitionRendering("MockStructureDefinition");
        final var root = "rootNode".equals(failingCollaborator) ? mock(IElementTreeNode.class, throwingAnswer(failure)) : rootNodeRendering("MockRootNode");
        final var tree = new ElementTree(structure);
        tree.setRootNode(root);
        // When / Then: the failure reaches the caller untouched - neither swallowed nor wrapped
        final Throwable thrown = assertThrows(Throwable.class, tree::toString);
        assertThat(thrown).isSameAs(failure);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullPointerFailures")
    void test_ToString_ShouldPropagateNullPointerExceptionsUnchanged(final String description, final NullPointerException structureFailure, final NullPointerException nodeFailure, final NullPointerException expectedFailure) {
        // Given
        final var structure = structureFailure == null ? structureDefinitionRendering("MockStructureDefinition") : mock(IStructureDefinitionAccessor.class, throwingAnswer(structureFailure));
        final var root = nodeFailure == null ? rootNodeRendering("MockRootNode") : mock(IElementTreeNode.class, throwingAnswer(nodeFailure));
        final var tree = new ElementTree(structure);
        tree.setRootNode(root);
        // When / Then: the NPE is not converted into the literal 'null' and no partial string is returned
        final NullPointerException thrown = assertThrows(NullPointerException.class, tree::toString);
        assertThat(thrown).isSameAs(expectedFailure);
    }

    @Test
    void test_ToString_ShouldPinHandWrittenBracketFormatAndExactLength() {
        // Given: collaborators with distinctive, bracket free payloads
        final String structureText = "STRUCTURE-PAYLOAD";
        final String nodeText = "NODE-PAYLOAD";
        final var tree = new ElementTree(structureDefinitionRendering(structureText));
        tree.setRootNode(rootNodeRendering(nodeText));
        // When
        final String result = tree.toString();
        // Then: the manual bracket style is used, not a Lombok generated parenthesised form
        assertThat(result).startsWith("ElementTree [structureDefinitionAccessor=");
        assertThat(result).doesNotStartWith("ElementTree(structureDefinition=");
        assertThat(result).doesNotContain("(structureDefinition=");
        // Then: exact structural layout - precisely one closing bracket and no padding whatsoever
        final String expected = "ElementTree [structureDefinitionAccessor=" + structureText + ", rootNode=" + nodeText + "]";
        assertThat(result).hasSize(expected.length());
        assertThat(result).isEqualTo(expected);
        assertThat(result.charAt(result.length() - 1)).isEqualTo(']');
        assertThat(result.chars().filter(character -> character == ']').count()).isEqualTo(1L);
        assertThat(result).isEqualTo(result.trim());
    }

    @Test
    void test_ToString_ShouldDelegateToTheRuntimeTypesOfPlainCollaborators() {
        // Given: minimal, non-Mockito implementations relying on java.lang.Object#toString()
        final IStructureDefinitionAccessor accessor = plainCollaborator(IStructureDefinitionAccessor.class);
        final IElementTreeNode node = plainCollaborator(IElementTreeNode.class);
        final var tree = new ElementTree(accessor);
        tree.setRootNode(node);
        // When
        final String result = tree.toString();
        // Then: identity hash representations of the runtime classes are embedded
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=" + identityRepresentation(accessor) + ", rootNode=" + identityRepresentation(node) + "]");
        assertThat(result).contains(accessor.getClass().getName());
        assertThat(result).contains(node.getClass().getName());
        assertThat(result).doesNotContain("Mock");
        // Then: the identity based rendering stays stable for unchanged instances
        assertThat(tree.toString()).isEqualTo(result);
    }

    @Test
    void test_ToString_ShouldInsertCollaboratorTextsVerbatimWithoutEscaping() {
        // Given: payloads that themselves contain the delimiters used by the wrapper
        final var structure = structureDefinitionRendering("weird[structureDefinitionAccessor=],value=");
        final var root = rootNodeRendering("],[nested=true]");
        final var tree = new ElementTree(structure);
        tree.setRootNode(root);
        // When
        final String result = tree.toString();
        // Then: nothing is escaped, replaced or sanitized (the output is not guaranteed to be parseable)
        assertThat(result).contains("[", "]", ",", "=");
        assertThat(result).isEqualTo("ElementTree [structureDefinitionAccessor=" + "weird[structureDefinitionAccessor=],value=, rootNode=],[nested=true]]");
    }

    @Test
    void test_ToString_ShouldRenderEmptyAndMultiLineCollaboratorTextsWithoutNormalization() {
        // Given / When: the root node renders as the empty string
        final var treeWithEmptyNode = new ElementTree(structureDefinitionRendering("MockStructureDefinition"));
        treeWithEmptyNode.setRootNode(rootNodeRendering(""));
        // Then: no placeholder or quoting is added
        assertThat(treeWithEmptyNode.toString()).isEqualTo("ElementTree [structureDefinitionAccessor=MockStructureDefinition, rootNode=]");
        // Given / When: multi line content with newlines and tabs
        final String multiLineStructure = "line1\n\tline2\r\n line3 ";
        final String multiLineNode = "\n\tindented\n";
        final var tree = new ElementTree(structureDefinitionRendering(multiLineStructure));
        tree.setRootNode(rootNodeRendering(multiLineNode));
        // Then: whitespace and newlines are preserved byte for byte
        assertThat(tree.toString()).isEqualTo("ElementTree [structureDefinitionAccessor=" + multiLineStructure + ", rootNode=" + multiLineNode + "]");
    }

    @Test
    void test_ToString_ShouldNotTruncateOversizedCollaboratorTexts() {
        // Given: a multi-megabyte payload rendered by the structure definition
        // 2 MiB
        final int payloadSize = 2 * 1024 * 1024;
        final char[] fill = new char[payloadSize];
        Arrays.fill(fill, 'x');
        final String structureText = new String(fill);
        final String nodeText = "node";
        final var tree = new ElementTree(structureDefinitionRendering(structureText));
        tree.setRootNode(rootNodeRendering(nodeText));
        // When
        final String result = tree.toString();
        // Then: no truncation, ellipsis or length limit is applied
        final int expectedLength = "ElementTree [structureDefinitionAccessor=".length() + structureText.length() + ", rootNode=".length() + nodeText.length() + 1;
        assertThat(result).hasSize(expectedLength);
        assertThat(result).startsWith("ElementTree [structureDefinitionAccessor=xxxx");
        assertThat(result).endsWith(", rootNode=node]");
    }

    @Test
    void test_ToString_ShouldReflectEveryRootNodeAssignment() {
        // Given
        final var tree = new ElementTree(structureDefinitionRendering("MockStructureDefinition"));
        final var nodeA = rootNodeRendering("NodeA");
        final var nodeB = rootNodeRendering("NodeB");
        // When / Then: the representation always mirrors the currently assigned node (never cached)
        assertThat(tree.toString()).contains("rootNode=null");
        tree.setRootNode(nodeA);
        assertThat(tree.toString()).contains("rootNode=NodeA");
        tree.setRootNode(nodeB);
        assertThat(tree.toString()).contains("rootNode=NodeB");
    }

    @Test
    void test_ToString_ShouldSupportResettingTheRootNodeBackToNull() {
        // Given
        final var tree = new ElementTree(structureDefinitionRendering("MockStructureDefinition"));
        tree.setRootNode(rootNodeRendering("MockRootNode"));
        // When: the node is assigned and afterwards removed again
        tree.setRootNode(null);
        // Then: the field legally returns to the unset state and toString() degrades gracefully
        assertThat(tree.toString()).isEqualTo("ElementTree [structureDefinitionAccessor=MockStructureDefinition, rootNode=null]");
    }

    @Test
    void test_ToString_ShouldBeUnaffectedByReadOnlyTraversalOperations() {
        // Given
        final var tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(this.rootNode);
        final String before = tree.toString();
        // When: read-only traversal APIs are exercised between two serializations.
        // The traversal behaviour itself is out of scope here, therefore any implementation
        // specific failure is tolerated - the assertion below is what matters.
        try {
            tree.getNode("root");
        } catch (final RuntimeException ignored) {
            // lookup behaviour is not part of this test
        }
        try {
            tree.iterator().hasNext();
        } catch (final RuntimeException ignored) {
            // iteration behaviour is not part of this test
        }
        try {
            tree.visitAllNodes(node -> {
                // no-op visitor
            });
        } catch (final RuntimeException ignored) {
            // visiting behaviour is not part of this test
        }
        // Then: traversal has no observable effect on the serialized state
        assertThat(tree.toString()).isEqualTo(before);
    }

    /**
     * Creates a lightweight, non-Mockito implementation of the given interface whose {@code toString()},
     * {@code hashCode()} and {@code equals()} behave exactly like {@link Object} does. This keeps the
     * "plain collaborator" scenario free of any mocking framework while avoiding the implementation of
     * every abstract method of the interface.
     */
    @SuppressWarnings("unchecked")
    private static <T> T plainCollaborator(final Class<T> type) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, new PlainObjectSemanticsHandler());
    }
}