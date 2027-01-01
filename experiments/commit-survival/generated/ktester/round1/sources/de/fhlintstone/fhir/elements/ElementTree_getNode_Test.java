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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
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
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ElementTree_getNode_Test {

    /**
     * The structure definition the tree is built upon.
     */
    private static IStructureDefinitionAccessor sharedStructureDefinition;

    /**
     * Mock of the structure definition handed to the {@link ElementTree} constructor.
     */
    @Mock
    IStructureDefinitionAccessor accessor;

    /**
     * The object under test.
     */
    private ElementTree tree;

    /**
     * Message of the domain exception thrown for elements outside of the tree.
     */
    private static final String NOT_PART_OF_THE_TREE = "Element is not part of the element tree";

    /**
     * Initial capacity of a {@link HashMap} holding a single entry (used for bucket calculations).
     */
    private static final int INITIAL_TABLE_CAPACITY = 16;

    /**
     * Customises {@code equals()} / {@code hashCode()} of a dynamically created accessor so that the
     * behaviour of the {@link HashMap} based index can be probed independently from Mockito mocks
     * (whose equals()/hashCode() cannot be stubbed).
     */
    @FunctionalInterface
    private interface KeyContract {

        /**
         * @return the hash code reported to the index.
         */
        int hashCodeOf();

        /**
         * @return the result of {@code equals(other)}; may throw.
         */
        boolean equalsTo(Object other);
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A release-independent structure definition is only needed for reference purposes here,
        // all actual behaviour is driven by the mocked accessors created per test case.
        sharedStructureDefinition = mock(IStructureDefinitionAccessor.class, "shared structure definition");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Every test gets a fresh tree so that the lazily (and memoized) node indexes are rebuilt.
        this.tree = new ElementTree(this.accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        this.tree = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedStructureDefinition = null;
    }

//     private ElementNodePair mockNode(final String id) {
//         final var element = mock(IElementDefinitionAccessor.class, "element " + id);
//         when(element.getId()).thenReturn(Optional.of(id));
//         final var node = mock(IElementTreeNode.class, "node " + id);
//         when(node.getId()).thenReturn(id);
//         when(node.getSnapshotElement()).thenReturn(element);
//         when(node.getDifferentialElement()).thenReturn(Optional.empty());
//         when(node.getChildren()).thenReturn(ImmutableList.of());
//         when(node.getSlices()).thenReturn(ImmutableList.of());
//         return new ElementNodePair(element, node);
//     }

    /**
     * Leniently stubbed node/element pair - every stubbing is optional for a single test case.
     */
//     private static ElementNodePair lenientNode(final String id) {
//         final var element = mock(IElementDefinitionAccessor.class, "element " + id);
//         lenient().when(element.getId()).thenReturn(Optional.of(id));
//         return nodeWithSnapshot(id, element);
//     }

    /**
     * Node whose snapshot element is the given (possibly {@code null} or custom) accessor.
     */
//     private static ElementNodePair nodeWithSnapshot(final String id, final IElementDefinitionAccessor snapshotElement) {
//         final var node = mock(IElementTreeNode.class, "node " + id);
//         lenient().when(node.getId()).thenReturn(id);
//         lenient().when(node.getSnapshotElement()).thenReturn(snapshotElement);
//         lenient().when(node.getDifferentialElement()).thenReturn(Optional.empty());
//         lenient().when(node.getChildren()).thenReturn(ImmutableList.of());
//         lenient().when(node.getSlices()).thenReturn(ImmutableList.of());
//         return new ElementNodePair(snapshotElement, node);
//     }

    /**
     * An accessor which is definitely not part of any tree under test.
     */
    private static IElementDefinitionAccessor foreignElement(final String id) {
        final var element = mock(IElementDefinitionAccessor.class, "foreign element " + id);
        lenient().when(element.getId()).thenReturn(Optional.of(id));
        return element;
    }

    /**
     * Makes the given node a child of its parent (drives the traversal used by the index).
     */
    private static void addChild(final IElementTreeNode parent, final IElementTreeNode... children) {
        when(parent.getChildren()).thenReturn(ImmutableList.copyOf(children));
    }

    /**
     * Accessor with value semantics: equals()/hashCode() are derived from the element id.
     */
    private static IElementDefinitionAccessor valueAccessor(final String id) {
        return proxyAccessor(id, new KeyContract() {

            @Override
            public int hashCodeOf() {
                return id.hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                return sameElementId(other, id);
            }
        });
    }

    /**
     * Creates an accessor proxy with a freely chosen hash code / equality behaviour.
     */
    private static IElementDefinitionAccessor proxyAccessor(final String id, final KeyContract contract) {
        return (IElementDefinitionAccessor) Proxy.newProxyInstance(IElementDefinitionAccessor.class.getClassLoader(), new Class<?>[] { IElementDefinitionAccessor.class }, (proxy, method, args) -> switch(method.getName()) {
            case "getId" ->
                Optional.ofNullable(id);
            case "hashCode" ->
                contract.hashCodeOf();
            case "equals" ->
                contract.equalsTo(args == null || args.length == 0 ? null : args[0]);
            case "toString" ->
                "accessor '" + id + "'";
            default ->
                defaultValue(method.getReturnType());
        });
    }

    /**
     * Compares the element ids of two accessors (defensively handling unstubbed mocks).
     */
    private static boolean sameElementId(final Object other, final String id) {
        if (!(other instanceof IElementDefinitionAccessor)) {
            return false;
        }
        final Optional<String> otherId = ((IElementDefinitionAccessor) other).getId();
        return otherId != null && otherId.filter(candidate -> candidate.equals(id)).isPresent();
    }

    /**
     * Finds an element id whose hash code lands in a different {@link HashMap} bucket (initial
     * capacity 16, i.e. a single entry table) than the hash code of {@code indexedId}. This makes the
     * "lookup short-circuits on the hash code" scenario deterministic.
     */
    private static String idWithDifferentBucket(final String indexedId) {
        final var indexedBucket = bucketOf(indexedId.hashCode());
        for (var suffix = 0; ; suffix++) {
            final var candidate = indexedId + "#" + suffix;
            if (bucketOf(candidate.hashCode()) != indexedBucket) {
                return candidate;
            }
        }
    }

    /**
     * Replicates {@code HashMap#hash(int)} masked with the initial table capacity.
     */
    private static int bucketOf(final int hashCode) {
        final var hashed = hashCode.hashCode();
        return (hashed ^ (hashed >>> 16)) & (INITIAL_TABLE_CAPACITY - 1);
    }

    /**
     * Neutral return value for unhandled proxy methods.
     */
    private static Object defaultValue(final Class<?> returnType) {
        if (!returnType.isPrimitive()) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == char.class) {
            return Character.valueOf('\0');
        }
        if (returnType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == int.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_ReturnsRootNode() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        assertThat(this.tree.getNode(root.element())).isSameAs(root.node());
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_ReturnsChildNodes() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child21 = mockNode("root.child2.child21");
        final var child22 = mockNode("root.child2.child22");
        final var child3 = mockNode("root.child3");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node(), child3.node()));
        when(child2.node().getChildren()).thenReturn(ImmutableList.of(child21.node(), child22.node()));
        this.tree.setRootNode(root.node());
        assertThat(this.tree.getNode(child1.element())).isSameAs(child1.node());
        assertThat(this.tree.getNode(child2.element())).isSameAs(child2.node());
        assertThat(this.tree.getNode(child21.element())).isSameAs(child21.node());
        assertThat(this.tree.getNode(child22.element())).isSameAs(child22.node());
        assertThat(this.tree.getNode(child3.element())).isSameAs(child3.node());
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_ReturnsNodeForDifferentialElement() {
        final var root = mockNode("root");
        final var differentialElement = mock(IElementDefinitionAccessor.class, "differential element root");
        when(differentialElement.getId()).thenReturn(Optional.of("root"));
        when(root.node().getDifferentialElement()).thenReturn(Optional.of(differentialElement));
        this.tree.setRootNode(root.node());
        assertThat(this.tree.getNode(differentialElement)).isSameAs(root.node());
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_MustThrowException_ForForeignElement() {
        final var root = mockNode("root");
        final var foreignElement = mock(IElementDefinitionAccessor.class, "foreign element");
        when(foreignElement.getId()).thenReturn(Optional.of("something.else"));
        this.tree.setRootNode(root.node());
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(foreignElement)).withMessageContaining("Element is not part of the element tree");
    }

    /**
     * The requested element is the snapshot element of the only node of the tree.
     * Covers {@code index.containsKey(element) == true} for a snapshot indexed entry.
     */
    @Test
    void test_GetNode_ReturnsNodeIndexedByItsSnapshotElement() {
        final var pair = lenientNode("Patient/id");
        this.tree.setRootNode(pair.node());
        final var result = this.tree.getNode(pair.element());
        assertThat(result).isNotNull().isSameAs(pair.node());
    }

    /**
     * The element is only reachable through the differential entry inserted by the index supplier
     * ({@code if (differentialElement.isPresent())}).
     */
    @Test
    void test_GetNode_ReturnsNodeIndexedByItsDifferentialElement() {
        final var differential = mock(IElementDefinitionAccessor.class, "differential element Patient/telecom");
        lenient().when(differential.getId()).thenReturn(Optional.of("Patient/telecom"));
        final var pair = lenientNode("Patient/telecom");
        lenient().when(pair.node().getDifferentialElement()).thenReturn(Optional.of(differential));
        this.tree.setRootNode(pair.node());
        assertThat(this.tree.getNode(differential)).isSameAs(pair.node());
    }

    /**
     * Many elements are indexed - the lookup must resolve to exactly the requested node and never
     * to a sibling or parent node.
     */
    @Test
    void test_GetNode_ResolvesCorrectNodeAmongManyIndexedElements() {
        final var patient = lenientNode("Patient");
        final var id = lenientNode("Patient/id");
        final var name = lenientNode("Patient/name");
        final var family = lenientNode("Patient/name/family");
        addChild(patient.node(), id.node(), name.node());
        addChild(name.node(), family.node());
        this.tree.setRootNode(patient.node());
        assertThat(this.tree.getNode(family.element())).isSameAs(family.node()).isNotSameAs(patient.node()).isNotSameAs(id.node()).isNotSameAs(name.node());
    }

    /**
     * Two nodes are keyed by the very same differential accessor instance.
     * Documents {@link HashMap} overwrite semantics (last insertion wins) - still the true branch.
     */
    @Test
    void test_GetNode_ReturnsOneNodeWhenDifferentialKeysCollide() {
        final var shared = mock(IElementDefinitionAccessor.class, "shared differential element");
        lenient().when(shared.getId()).thenReturn(Optional.of("Patient/shared"));
        final var first = nodeWithSnapshot("first", shared);
        final var second = lenientNode("second");
        lenient().when(second.node().getDifferentialElement()).thenReturn(Optional.of(shared));
        addChild(first.node(), second.node());
        this.tree.setRootNode(first.node());
        // Which of the two nodes wins depends on the traversal order of visitAllNodes.
        assertThat(this.tree.getNode(shared)).isIn(first.node(), second.node());
    }

    /**
     * A freshly mocked accessor that is not part of the tree triggers the {@code else} branch.
     */
    @Test
    void test_GetNode_ThrowsIllegalArgumentException_ForElementOutsideTheTree() {
        final var pair = lenientNode("Patient/id");
        final var foreign = foreignElement("Observation/id");
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(foreign)).withMessage(NOT_PART_OF_THE_TREE);
    }

    /**
     * Boundary case: {@code null} cannot be a key of the (non-empty) index, therefore the exception
     * branch is taken - a {@link NullPointerException} must not leak to the caller.
     */
    @Test
    void test_GetNode_ThrowsIllegalArgumentException_ForNullElement() {
        final var pair = lenientNode("Patient/id");
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode((IElementDefinitionAccessor) null)).withMessage(NOT_PART_OF_THE_TREE);
    }

    /**
     * An accessor for the same path but with a different (identity based) equality contract, i.e.
     * belonging to another structure definition, is rejected.
     */
    @Test
    void test_GetNode_ThrowsIllegalArgumentException_ForForeignEqualityContract() {
        final var pair = lenientNode("Patient/id");
        final var foreign = proxyAccessor("Patient/id", new KeyContract() {

            @Override
            public int hashCodeOf() {
                return "another structure definition".hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                return false;
            }
        });
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(foreign)).withMessage(NOT_PART_OF_THE_TREE);
    }

    /**
     * Two consecutive lookups return the exact same instance, proving the supplier is memoized.
     */
    @Test
    void test_GetNode_RepeatedLookupsReturnTheSameNodeInstance() {
        final var pair = lenientNode("Patient/id");
        this.tree.setRootNode(pair.node());
        final var first = this.tree.getNode(pair.element());
        final var second = this.tree.getNode(pair.element());
        assertThat(first).isSameAs(second).isSameAs(pair.node());
    }

    /**
     * The (expensive) node traversal behind the index is evaluated exactly once for many lookups.
     */
    @Test
    void test_GetNode_MaterialisesTheIndexOnlyOnce() {
        final var pair = lenientNode("Patient/id");
        this.tree.setRootNode(pair.node());
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
        verify(pair.node(), times(1)).getSnapshotElement();
        verify(pair.node(), times(1)).getDifferentialElement();
    }

    /**
     * Exhaustive round trip: every snapshot and every present differential accessor of the tree
     * resolves to its node, everything else throws.
     */
    @Test
    void test_GetNode_ResolvesExactlyTheIndexedElementsOfAllNodes() {
        final var root = lenientNode("Patient");
        final var id = lenientNode("Patient/id");
        final var name = lenientNode("Patient/name");
        final var nameDifferential = mock(IElementDefinitionAccessor.class, "differential element Patient/name");
        lenient().when(nameDifferential.getId()).thenReturn(Optional.of("Patient/name"));
        lenient().when(name.node().getDifferentialElement()).thenReturn(Optional.of(nameDifferential));
        addChild(root.node(), id.node(), name.node());
        this.tree.setRootNode(root.node());
        final List<IElementDefinitionAccessor> indexed = List.of(root.element(), id.element(), name.element(), nameDifferential);
        final List<IElementTreeNode> expected = List.of(root.node(), id.node(), name.node(), name.node());
        for (var position = 0; position < indexed.size(); position++) {
            assertThat(this.tree.getNode(indexed.get(position))).isSameAs(expected.get(position));
        }
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(foreignElement("Patient/deceased"))).withMessage(NOT_PART_OF_THE_TREE);
    }

    /**
     * A different instance that is value-equal (and hash-equal) to the indexed accessor IS resolved,
     * because {@link HashMap} uses {@code equals()}/{@code hashCode()} rather than identity.
     */
    @Test
    void test_GetNode_ResolvesValueEqualButNonIdenticalAccessor() {
        final var pair = nodeWithSnapshot("Patient/id", valueAccessor("Patient/id"));
        this.tree.setRootNode(pair.node());
        // Materialise the index while the queried copy is not involved yet.
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
        final var equalCopy = valueAccessor("Patient/id");
        assertThat(this.tree.getNode(equalCopy)).isSameAs(pair.node());
    }

    /**
     * Forced hash collision with {@code equals() == false}: the bucket is resolved via equals(),
     * therefore the exception branch is taken instead of returning a wrong node.
     */
    @Test
    void test_GetNode_ThrowsForHashCollidingAccessorWithFailingEquals() {
        final var pair = nodeWithSnapshot("Patient/id", valueAccessor("Patient/id"));
        this.tree.setRootNode(pair.node());
        final var colliding = proxyAccessor("Patient/id", new KeyContract() {

            @Override
            public int hashCodeOf() {
                return "Patient/id".hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                return false;
            }
        });
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(colliding)).withMessage(NOT_PART_OF_THE_TREE);
    }

    /**
     * A transparent decorator forwarding {@code equals()}/{@code hashCode()} to the wrapped accessor
     * resolves correctly - getNode only depends on the equality contract.
     */
    @Test
    void test_GetNode_ResolvesDecoratorForwardingTheEqualityContract() {
        final var wrapped = valueAccessor("Patient/id");
        final var pair = nodeWithSnapshot("Patient/id", wrapped);
        this.tree.setRootNode(pair.node());
        final var decorator = proxyAccessor("Patient/id", new KeyContract() {

            @Override
            public int hashCodeOf() {
                return wrapped.hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                return wrapped.equals(other);
            }
        });
        assertThat(this.tree.getNode(decorator)).isSameAs(pair.node());
    }

    /**
     * A snapshot entry of one node is overwritten by the differential entry of another node.
     */
    @Test
    void test_GetNode_SnapshotEntryCanBeOverwrittenByADifferentialEntry() {
        final var shared = valueAccessor("Patient/shared");
        final var first = nodeWithSnapshot("first", shared);
        final var second = lenientNode("second");
        lenient().when(second.node().getDifferentialElement()).thenReturn(Optional.of(shared));
        addChild(first.node(), second.node());
        this.tree.setRootNode(first.node());
        assertThat(this.tree.getNode(shared)).isIn(first.node(), second.node());
    }

    /**
     * Snapshot and differential element of one node are the same instance - the duplicated put is
     * idempotent and causes no error.
     */
    @Test
    void test_GetNode_ToleratesSnapshotEqualToDifferential() {
        final var shared = valueAccessor("Patient/id");
        final var pair = nodeWithSnapshot("Patient/id", shared);
        lenient().when(pair.node().getDifferentialElement()).thenReturn(Optional.of(shared));
        this.tree.setRootNode(pair.node());
        assertThat(this.tree.getNode(shared)).isSameAs(pair.node());
    }

    /**
     * Three nodes share the same snapshot accessor instance - the last visited node wins and the
     * other nodes become unreachable through that key.
     */
    @Test
    void test_GetNode_ReturnsOneNodeForDuplicatedSnapshotKeys() {
        final var shared = valueAccessor("Patient/id");
        final var root = nodeWithSnapshot("root", shared);
        final var first = nodeWithSnapshot("first", shared);
        final var second = nodeWithSnapshot("second", shared);
        addChild(root.node(), first.node(), second.node());
        this.tree.setRootNode(root.node());
        assertThat(this.tree.getNode(shared)).isIn(root.node(), first.node(), second.node());
    }

    /**
     * A failure while reading the differential element propagates unchanged out of getNode (it is
     * neither converted into an IllegalArgumentException nor swallowed).
     */
    @Test
    void test_GetNode_PropagatesRuntimeExceptionRaisedDuringIndexConstruction() {
        final var pair = lenientNode("Patient/id");
        lenient().when(pair.node().getDifferentialElement()).thenThrow(new RuntimeException("differential failure"));
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> this.tree.getNode(pair.element())).withMessage("differential failure");
    }

    /**
     * Guava's memoize does not cache failures: after repairing the node the very same lookup succeeds.
     */
    @Test
    void test_GetNode_RetriesIndexConstructionAfterAFailure() {
        final var pair = lenientNode("Patient/id");
        lenient().when(pair.node().getDifferentialElement()).thenThrow(new RuntimeException("differential failure")).thenReturn(Optional.empty());
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> this.tree.getNode(pair.element())).withMessage("differential failure");
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
    }

    /**
     * Contrast to the "null element always throws" case: if a node reports a {@code null} snapshot
     * element, {@link HashMap} happily stores {@code null} as key and the null lookup resolves.
     */
    @Test
    void test_GetNode_ResolvesNullKeyIfANodeReportsANullSnapshotElement() {
        final var pair = nodeWithSnapshot("root", null);
        this.tree.setRootNode(pair.node());
        assertThat(this.tree.getNode((IElementDefinitionAccessor) null)).isSameAs(pair.node());
    }

    /**
     * Scale/boundary check: a deep tree of 500 nodes is indexed completely and the deepest leaf
     * element resolves without problems.
     */
    @Test
    void test_GetNode_ResolvesDeepestElementOfALargeTree() {
        final var depth = 500;
        final var nodes = new ArrayList<ElementNodePair>(depth);
        for (var level = 0; level < depth; level++) {
            nodes.add(lenientNode("Patient/level" + level));
        }
        for (var level = 0; level + 1 < depth; level++) {
            addChild(nodes.get(level).node(), nodes.get(level + 1).node());
        }
        this.tree.setRootNode(nodes.get(0).node());
        assertThat(this.tree.getNode(nodes.get(0).element())).isSameAs(nodes.get(0).node());
        assertThat(this.tree.getNode(nodes.get(depth - 1).element())).isSameAs(nodes.get(depth - 1).node());
    }

    /**
     * A node violating the Optional contract (returning {@code null}) makes the index builder throw
     * a {@link NullPointerException} which is surfaced instead of "element not part of the tree".
     */
    @Test
    void test_GetNode_PropagatesNullPointerExceptionForContractViolatingNode() {
        final var pair = lenientNode("Patient/id");
        final Optional<IElementDefinitionAccessor> brokenDifferential = null;
        lenient().when(pair.node().getDifferentialElement()).thenReturn(brokenDifferential);
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.tree.getNode(pair.element()));
    }

    /**
     * Failure while reading the snapshot element ({@code result.put(node.getSnapshotElement(), node)})
     * propagates out of the first getNode call.
     */
    @Test
    void test_GetNode_PropagatesIllegalStateExceptionRaisedBySnapshotElement() {
        final var node = mock(IElementTreeNode.class, "node with broken snapshot element");
        lenient().when(node.getId()).thenReturn("Patient/id");
        lenient().when(node.getSnapshotElement()).thenThrow(new IllegalStateException("snapshot failure"));
        lenient().when(node.getDifferentialElement()).thenReturn(Optional.empty());
        lenient().when(node.getChildren()).thenReturn(ImmutableList.of());
        lenient().when(node.getSlices()).thenReturn(ImmutableList.of());
        this.tree.setRootNode(node);
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.tree.getNode(foreignElement("Patient/other"))).withMessage("snapshot failure");
    }

    /**
     * A broken key implementation (hashCode throws) already fails during index population.
     */
    @Test
    void test_GetNode_PropagatesRuntimeExceptionFromBrokenIndexKey() {
        final var brokenKey = proxyAccessor("Patient/id", new KeyContract() {

            @Override
            public int hashCodeOf() {
                throw new RuntimeException("key failure");
            }

            @Override
            public boolean equalsTo(final Object other) {
                return false;
            }
        });
        final var pair = nodeWithSnapshot("Patient/id", brokenKey);
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> this.tree.getNode(foreignElement("Patient/other"))).withMessage("key failure");
    }

    /**
     * An {@link AssertionError} (a java.lang.Error) raised during index construction is neither
     * caught nor wrapped - and the failed build leaves no poisoned state behind.
     */
    @Test
    void test_GetNode_PropagatesErrorRaisedDuringIndexConstructionAndRecovers() {
        final var pair = lenientNode("Patient/id");
        final var failing = new AtomicBoolean(true);
        lenient().when(pair.node().getSnapshotElement()).thenAnswer(invocation -> {
            if (failing.get()) {
                throw new AssertionError("visitor error");
            }
            return pair.element();
        });
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> this.tree.getNode(foreignElement("Patient/other"))).withMessage("visitor error");
        // Recovery: the Error was not cached, the repaired node yields a working index.
        failing.set(false);
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
    }

    /**
     * 16 threads race for the very first (lazy) index construction - all of them receive the very
     * same node instance and no thread observes a partially built index.
     */
    @Test
    void test_GetNode_ConcurrentFirstLookupsShareOneNodeInstance() throws Exception {
        final var pair = lenientNode("Patient/id");
        this.tree.setRootNode(pair.node());
        final int threads = 16;
        final var start = new CountDownLatch(1);
        final var executor = Executors.newFixedThreadPool(threads);
        try {
            final var futures = new ArrayList<Future<IElementTreeNode>>(threads);
            for (var index = 0; index < threads; index++) {
                final Callable<IElementTreeNode> task = () -> {
                    start.await();
                    return this.tree.getNode(pair.element());
                };
                futures.add(executor.submit(task));
            }
            start.countDown();
            for (final var future : futures) {
                assertThat(future.get(30, TimeUnit.SECONDS)).isSameAs(pair.node());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Concurrent mixture of known and unknown accessors: known ones always return their node,
     * unknown ones always throw - the read-only index usage is race free.
     */
    @Test
    void test_GetNode_ConcurrentMixedKnownAndUnknownAccessors() throws Exception {
        final var root = lenientNode("Patient");
        final var id = lenientNode("Patient/id");
        final var foreign = foreignElement("Patient/unknown");
        addChild(root.node(), id.node());
        this.tree.setRootNode(root.node());
        final int threads = 8;
        final var start = new CountDownLatch(1);
        final var executor = Executors.newFixedThreadPool(threads);
        try {
            final var futures = new ArrayList<Future<Object>>(threads);
            for (var index = 0; index < threads; index++) {
                final var expectKnownNode = index % 2 == 0;
                final Callable<Object> task = () -> {
                    start.await();
                    try {
                        if (expectKnownNode) {
                            return this.tree.getNode(id.element());
                        }
                        return this.tree.getNode(foreign);
                    } catch (final IllegalArgumentException exception) {
                        return exception.getMessage();
                    }
                };
                futures.add(executor.submit(task));
            }
            start.countDown();
            for (var index = 0; index < futures.size(); index++) {
                final var result = futures.get(index).get(30, TimeUnit.SECONDS);
                if (index % 2 == 0) {
                    assertThat(result).isSameAs(id.node());
                } else {
                    assertThat(result).isEqualTo(NOT_PART_OF_THE_TREE);
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Repeated failed lookups keep the tree usable - the exception path leaves the memoized index
     * intact and repeatable.
     */
    @Test
    void test_GetNode_RepeatedFailuresKeepTheIndexUsable() {
        final var pair = lenientNode("Patient/id");
        final var foreign = foreignElement("Patient/unknown");
        this.tree.setRootNode(pair.node());
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(foreign)).withMessage(NOT_PART_OF_THE_TREE);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(foreign)).withMessage(NOT_PART_OF_THE_TREE);
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
    }

    /**
     * Order independence: consecutive lookups of sibling elements always return their own node.
     */
    @Test
    void test_GetNode_LookupsAreOrderIndependent() {
        final var root = lenientNode("Patient");
        final var id = lenientNode("Patient/id");
        final var name = lenientNode("Patient/name");
        addChild(root.node(), id.node(), name.node());
        this.tree.setRootNode(root.node());
        assertThat(this.tree.getNode(name.element())).isSameAs(name.node());
        assertThat(this.tree.getNode(id.element())).isSameAs(id.node());
        assertThat(this.tree.getNode(name.element())).isSameAs(name.node());
        assertThat(this.tree.getNode(id.element())).isSameAs(id.node());
    }

    /**
     * The failure happens while hashing the lookup key, i.e. before the containsKey result is known -
     * getNode must not mask or convert it.
     */
    @Test
    void test_GetNode_PropagatesIllegalStateExceptionFromLookupHashCode() {
        final var pair = nodeWithSnapshot("Patient/id", valueAccessor("Patient/id"));
        this.tree.setRootNode(pair.node());
        // materialise the index
        assertThat(this.tree.getNode(pair.element())).isSameAs(pair.node());
        final var broken = proxyAccessor("Patient/id", new KeyContract() {

            @Override
            public int hashCodeOf() {
                throw new IllegalStateException("hashCode failure");
            }

            @Override
            public boolean equalsTo(final Object other) {
                return false;
            }
        });
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.tree.getNode(broken)).withMessage("hashCode failure");
    }

    /**
     * equals() of the queried accessor blows up while the hash bucket is being resolved - the
     * failure is distinguishable from the method's own message.
     */
    @Test
    void test_GetNode_PropagatesIllegalArgumentExceptionFromLookupEquals() {
        final var id = nodeWithSnapshot("Patient/id", valueAccessor("Patient/id"));
        final var name = nodeWithSnapshot("Patient/name", valueAccessor("Patient/name"));
        addChild(id.node(), name.node());
        this.tree.setRootNode(id.node());
        // materialise the index
        assertThat(this.tree.getNode(id.element())).isSameAs(id.node());
        final var exploding = proxyAccessor("Patient/id", new KeyContract() {

            @Override
            public int hashCodeOf() {
                return "Patient/id".hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                throw new IllegalArgumentException("equals failure");
            }
        });
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(exploding)).withMessage("equals failure");
    }

    /**
     * Boundary case: a mutable index key invalidates the memoized index - the exception branch is
     * taken instead of returning an inconsistent (stale) node.
     */
    @Test
    void test_GetNode_ThrowsForMutatedIndexKey() {
        final var indexed = valueAccessor("Patient/id");
        final var pair = nodeWithSnapshot("Patient/id", indexed);
        this.tree.setRootNode(pair.node());
        // materialise the index
        assertThat(this.tree.getNode(indexed)).isSameAs(pair.node());
        final var currentId = new AtomicReference<>("Patient/id");
        final var copy = proxyAccessor("Patient/id", new KeyContract() {

            @Override
            public int hashCodeOf() {
                // Keeps the original hash so that the lookup really reaches the equals() comparison.
                return "Patient/id".hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                return sameElementId(other, currentId.get());
            }
        });
        assertThat(this.tree.getNode(copy)).isSameAs(pair.node());
        currentId.set("Patient/changed");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(copy)).withMessage(NOT_PART_OF_THE_TREE);
    }

    /**
     * An over-permissive equals() (matching everything) still resolves deterministically through
     * HashMap semantics and the result is stable across repeated calls.
     */
    @Test
    void test_GetNode_ResolvesMatchAllEqualsAccessorStably() {
        final var id = nodeWithSnapshot("Patient/id", valueAccessor("Patient/id"));
        final var name = nodeWithSnapshot("Patient/name", valueAccessor("Patient/name"));
        addChild(id.node(), name.node());
        this.tree.setRootNode(id.node());
        final var matchAll = proxyAccessor("match all", new KeyContract() {

            @Override
            public int hashCodeOf() {
                return "Patient/id".hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                return true;
            }
        });
        final var first = this.tree.getNode(matchAll);
        final var second = this.tree.getNode(matchAll);
        assertThat(first).isIn(id.node(), name.node());
        assertThat(second).isSameAs(first);
    }

    /**
     * Full contract check of the thrown exception object for the false branch.
     */
    @Test
    void test_GetNode_ThrownExceptionHasExactContract() {
        final var pair = lenientNode("Patient/id");
        final var foreign = foreignElement("Patient/unknown");
        this.tree.setRootNode(pair.node());
        final var exception = catchThrowableOfType(() -> this.tree.getNode(foreign), IllegalArgumentException.class);
        assertThat(exception).isNotNull();
        assertThat(exception.getClass()).isEqualTo(IllegalArgumentException.class);
        assertThat(exception).hasMessage(NOT_PART_OF_THE_TREE);
        assertThat(exception.getCause()).isNull();
        assertThat(exception.getSuppressed()).isEmpty();
    }

    /**
     * The exception is created per invocation - no cached/shared exception object is reused.
     */
    @Test
    void test_GetNode_CreatesAFreshExceptionPerInvocation() {
        final var pair = lenientNode("Patient/id");
        final var first = foreignElement("Patient/unknown1");
        final var second = foreignElement("Patient/unknown2");
        this.tree.setRootNode(pair.node());
        final var exception1 = catchThrowableOfType(() -> this.tree.getNode(first), IllegalArgumentException.class);
        final var exception2 = catchThrowableOfType(() -> this.tree.getNode(second), IllegalArgumentException.class);
        assertThat(exception1).isNotNull().isNotSameAs(exception2);
        assertThat(exception1).hasMessage(NOT_PART_OF_THE_TREE);
        assertThat(exception2).hasMessage(NOT_PART_OF_THE_TREE);
    }

    /**
     * Behavioural verification of the false branch: the lookup short-circuits on the hash code,
     * equals() is never consulted when the hash bucket is empty.
     */
    @Test
    void test_GetNode_DoesNotConsultEqualsWhenTheHashBucketIsEmpty() {
        final var indexedId = "Patient/id";
        final var pair = nodeWithSnapshot(indexedId, valueAccessor(indexedId));
        this.tree.setRootNode(pair.node());
        final var equalsInvocations = new AtomicInteger();
        final var unrelatedId = idWithDifferentBucket(indexedId);
        final var unrelated = proxyAccessor(unrelatedId, new KeyContract() {

            @Override
            public int hashCodeOf() {
                return unrelatedId.hashCode();
            }

            @Override
            public boolean equalsTo(final Object other) {
                equalsInvocations.incrementAndGet();
                return false;
            }
        });
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(unrelated)).withMessage(NOT_PART_OF_THE_TREE);
        assertThat(equalsInvocations.get()).isZero();
    }

    /**
     * A partially populated map from an aborted build is never exposed: after the repair the rebuilt
     * index contains exactly the snapshot and differential elements of all nodes.
     */
    @Test
    void test_GetNode_RebuildsTheIndexAfterAPartiallyFailedConstruction() {
        final var id = lenientNode("Patient/id");
        final var broken = lenientNode("Patient/broken");
        final var failing = new AtomicBoolean(true);
        lenient().when(broken.node().getDifferentialElement()).thenAnswer(invocation -> {
            if (failing.get()) {
                throw new RuntimeException("differential failure");
            }
            return Optional.empty();
        });
        addChild(id.node(), broken.node());
        this.tree.setRootNode(id.node());
        // 'Patient/id' was already inserted when the build aborted.
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> this.tree.getNode(id.element())).withMessage("differential failure");
        failing.set(false);
        assertThat(this.tree.getNode(id.element())).isSameAs(id.node());
        assertThat(this.tree.getNode(broken.element())).isSameAs(broken.node());
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.tree.getNode(foreignElement("Patient/unknown"))).withMessage(NOT_PART_OF_THE_TREE);
    }
}