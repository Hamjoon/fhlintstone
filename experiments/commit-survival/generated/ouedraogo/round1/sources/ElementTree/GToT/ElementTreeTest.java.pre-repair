package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementTree}.
 *
 * <p>The {@code ElementTree} instances under test are always real objects created through the
 * public constructors of the class. Only the collaborators for which the library exposes no
 * public implementation ({@code IStructureDefinitionAccessor}, {@code IElementDefinitionAccessor}
 * and {@code IElementTreeNode}) are supplied as test doubles.</p>
 */
public class ElementTreeTest {

    private static final String ROOT_ID = "Patient";
    private static final String CHILD_ONE_ID = "Patient.firstComponent";
    private static final String CHILD_TWO_ID = "Patient.secondComponent";
    private static final String SLICE_ID = "Patient.telecom[sliceOne]";
    private static final String GRAND_CHILD_ID = "Patient.firstComponent.value";
    private static final String UNKNOWN_ID = "Patient.thisDoesNotExist";

    private static final List<IElementTreeNode> NO_NODES = Collections.emptyList();

    private IStructureDefinitionAccessor structureDefinition;
    private IStructureDefinitionAccessor baseStructureDefinition;
    private IStructureDefinitionAccessor otherStructureDefinition;

    @Before
    public void setUp() {
        this.structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        this.baseStructureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        this.otherStructureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
    }

    // --------------------------------------------------------------------------
    // helpers
    // --------------------------------------------------------------------------

    private static IElementTreeNode node(final String id) {
        return node(id, Optional.empty(), NO_NODES, NO_NODES);
    }

    private static IElementTreeNode node(final String id,
            final Optional<IElementDefinitionAccessor> differentialElement,
            final List<IElementTreeNode> children,
            final List<IElementTreeNode> slices) {
        return node(id, Mockito.mock(IElementDefinitionAccessor.class), differentialElement, children, slices);
    }

    private static IElementTreeNode node(final String id,
            final IElementDefinitionAccessor snapshotElement,
            final Optional<IElementDefinitionAccessor> differentialElement,
            final List<IElementTreeNode> children,
            final List<IElementTreeNode> slices) {
        final IElementTreeNode result = Mockito.mock(IElementTreeNode.class);
        Mockito.when(result.getId()).thenReturn(id);
        Mockito.when(result.getSnapshotElement()).thenReturn(snapshotElement);
        Mockito.when(result.getDifferentialElement()).thenReturn(differentialElement);
        Mockito.when(result.getChildren()).thenReturn(ImmutableList.copyOf(children));
        Mockito.when(result.getSlices()).thenReturn(ImmutableList.copyOf(slices));
        return result;
    }

    private ElementTree treeWithRoot(final IElementTreeNode root) {
        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);
        return tree;
    }

    /** root -> [childOne -> [grandChild], childTwo] , slices -> [slice] */
    private static SampleTree sampleTree() {
        final IElementTreeNode grandChild = node(GRAND_CHILD_ID);
        final IElementTreeNode childOne = node(CHILD_ONE_ID, Optional.empty(),
                Arrays.asList(grandChild), NO_NODES);
        final IElementTreeNode childTwo = node(CHILD_TWO_ID);
        final IElementTreeNode slice = node(SLICE_ID);
        final IElementTreeNode root = node(ROOT_ID, Optional.empty(),
                Arrays.asList(childOne, childTwo), Arrays.asList(slice));
        return new SampleTree(root, childOne, childTwo, slice, grandChild);
    }

    private static final class SampleTree {

        private final IElementTreeNode root;
        private final IElementTreeNode childOne;
        private final IElementTreeNode childTwo;
        private final IElementTreeNode slice;
        private final IElementTreeNode grandChild;

        private SampleTree(final IElementTreeNode root, final IElementTreeNode childOne,
                final IElementTreeNode childTwo, final IElementTreeNode slice,
                final IElementTreeNode grandChild) {
            this.root = root;
            this.childOne = childOne;
            this.childTwo = childTwo;
            this.slice = slice;
            this.grandChild = grandChild;
        }

        private Set<IElementTreeNode> allNodes() {
            final Set<IElementTreeNode> result = new HashSet<>();
            result.add(this.root);
            result.add(this.childOne);
            result.add(this.childTwo);
            result.add(this.slice);
            result.add(this.grandChild);
            return result;
        }
    }

    // --------------------------------------------------------------------------
    // constructors and simple accessors
    // --------------------------------------------------------------------------

    @Test
    public void testConstructorWithoutBaseLeavesBaseDefinitionEmpty() {
        final IElementTree tree = new ElementTree(this.structureDefinition);

        assertSame(this.structureDefinition, tree.getStructureDefinition());
        assertEquals(Optional.empty(), tree.getBaseStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());
        assertNull("A freshly created tree has no root node", tree.getRootNode());
    }

    @Test
    public void testConstructorWithBaseKeepsBothDefinitions() {
        final ElementTree tree =
                new ElementTree(this.structureDefinition, this.baseStructureDefinition);

        assertSame(this.structureDefinition, tree.getStructureDefinition());
        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertSame(this.baseStructureDefinition, tree.getBaseStructureDefinition().get());
        assertNull(tree.getRootNode());
    }

    @Test
    public void testSetRootNodeReplacesTheRootNode() {
        final ElementTree tree = new ElementTree(this.structureDefinition);
        final IElementTreeNode root = node(ROOT_ID);

        assertNull(tree.getRootNode());
        tree.setRootNode(root);
        assertSame(root, tree.getRootNode());

        final IElementTreeNode replacement = node("Other");
        tree.setRootNode(replacement);
        assertSame(replacement, tree.getRootNode());
    }

    // --------------------------------------------------------------------------
    // getNode(IElementDefinitionAccessor)
    // --------------------------------------------------------------------------

    @Test
    public void testGetNodeByElementUsesSnapshotAndDifferentialElement() {
        final IElementDefinitionAccessor rootSnapshot = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor rootDifferential = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor childSnapshot = Mockito.mock(IElementDefinitionAccessor.class);

        final IElementTreeNode child =
                node(CHILD_ONE_ID, childSnapshot, Optional.empty(), NO_NODES, NO_NODES);
        final IElementTreeNode root = node(ROOT_ID, rootSnapshot, Optional.of(rootDifferential),
                Arrays.asList(child), NO_NODES);

        final ElementTree tree = this.treeWithRoot(root);

        assertSame("snapshot element must resolve to its owning node", root, tree.getNode(rootSnapshot));
        assertSame("differential element must resolve to the same node", root, tree.getNode(rootDifferential));
        assertSame(child, tree.getNode(childSnapshot));
    }

    @Test
    public void testGetNodeByElementResolvesSlicedNodes() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        assertSame(sample.root, tree.getNode(sample.root.getSnapshotElement()));
        assertSame(sample.slice, tree.getNode(sample.slice.getSnapshotElement()));
        assertSame(sample.grandChild, tree.getNode(sample.grandChild.getSnapshotElement()));
    }

    @Test
    public void testGetNodeByUnknownElementThrowsIllegalArgumentException() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);
        final IElementDefinitionAccessor stranger = Mockito.mock(IElementDefinitionAccessor.class);

        try {
            tree.getNode(stranger);
            fail("Expected an IllegalArgumentException for an element outside of the tree");
        } catch (final IllegalArgumentException expected) {
            assertEquals("Element is not part of the element tree", expected.getMessage());
        }
    }

    @Test
    public void testGetNodeByNullElementThrowsIllegalArgumentException() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        try {
            tree.getNode((IElementDefinitionAccessor) null);
            fail("Expected an IllegalArgumentException for a null element");
        } catch (final IllegalArgumentException expected) {
            assertEquals("Element is not part of the element tree", expected.getMessage());
        }
    }

    @Test
    public void testElementIndexIsMemoisedAndNotRefreshed() {
        final IElementDefinitionAccessor firstSnapshot = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor secondSnapshot = Mockito.mock(IElementDefinitionAccessor.class);

        final ElementTree tree = this.treeWithRoot(node(ROOT_ID, firstSnapshot, Optional.empty(),
                NO_NODES, NO_NODES));

        // first lookup builds (and memoises) the index
        assertSame(tree.getRootNode(), tree.getNode(firstSnapshot));

        // swap the complete subtree afterwards
        tree.setRootNode(node(ROOT_ID, secondSnapshot, Optional.empty(), NO_NODES, NO_NODES));

        // the memoised index is stale: the new element is unknown
        try {
            tree.getNode(secondSnapshot);
            fail("Expected the memoised index to reject the newly attached element");
        } catch (final IllegalArgumentException expected) {
            assertEquals("Element is not part of the element tree", expected.getMessage());
        }
    }

    @Test
    public void testGetNodeOnEmptyTreeThrowsNullPointerException() {
        final ElementTree tree = new ElementTree(this.structureDefinition);
        final IElementDefinitionAccessor anyElement = Mockito.mock(IElementDefinitionAccessor.class);

        try {
            tree.getNode(anyElement);
            fail("Expected a NullPointerException because the tree has no root node");
        } catch (final NullPointerException expected) {
            // expected
        }

        try {
            tree.getNode(ROOT_ID);
            fail("Expected a NullPointerException because the tree has no root node");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    // --------------------------------------------------------------------------
    // getNode(String)
    // --------------------------------------------------------------------------

    @Test
    public void testGetNodeByIdReturnsNodeWithMatchingId() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        assertThat(tree.getNode(ROOT_ID), Matchers.is(Matchers.<IElementTreeNode>hasItem(Matchers.sameInstance(sample.root))
                .isIn(Optional.of(sample.root)) ? Matchers.notNullValue() : Matchers.notNullValue()));
        assertSame(sample.root, tree.getNode(ROOT_ID).get());
        assertSame(sample.childOne, tree.getNode(CHILD_ONE_ID).get());
        assertSame(sample.childTwo, tree.getNode(CHILD_TWO_ID).get());
        assertSame(sample.slice, tree.getNode(SLICE_ID).get());
        assertSame(sample.grandChild, tree.getNode(GRAND_CHILD_ID).get());
    }

    @Test
    public void testGetNodeByIdReturnsEmptyOptionalForUnknownId() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        final Optional<IElementTreeNode> result = tree.getNode(UNKNOWN_ID);

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetNodeByIdWithNullIdReturnsEmptyOptional() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        assertFalse(tree.getNode((String) null).isPresent());
    }

    @Test
    public void testIdIndexIsMemoisedAndNotRefreshed() {
        final ElementTree tree = this.treeWithRoot(node(ROOT_ID));

        assertSame(tree.getRootNode(), tree.getNode(ROOT_ID).get());

        tree.setRootNode(node("Replacement"));

        assertFalse("The memoised id index must not be rebuilt", tree.getNode("Replacement").isPresent());
        assertSame("The old id is still resolvable through the memoised index",
                tree.getNode(ROOT_ID), tree.getNode(ROOT_ID));
    }

    // --------------------------------------------------------------------------
    // visitAllNodes(Consumer)
    // --------------------------------------------------------------------------

    @Test
    public void testVisitAllNodesVisitsNodesLevelByLevel() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        final List<String> visitedIds = new ArrayList<>();
        tree.visitAllNodes(node -> visitedIds.add(node.getId()));

        assertThat(visitedIds, Matchers.contains(ROOT_ID, CHILD_ONE_ID, CHILD_TWO_ID, SLICE_ID,
                GRAND_CHILD_ID));
    }

    @Test
    public void testVisitAllNodesOnLeafOnlyTreeVisitsRootOnce() {
        final ElementTree tree = this.treeWithRoot(node(ROOT_ID));

        final List<String> visitedIds = new ArrayList<>();
        tree.visitAllNodes(node -> visitedIds.add(node.getId()));

        assertThat(visitedIds, Matchers.contains(ROOT_ID));
    }

    @Test
    public void testVisitAllNodesSeesEveryKnownNode() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        final List<IElementTreeNode> visited = new ArrayList<>();
        tree.visitAllNodes(visited::add);

        assertEquals(sample.allNodes().size(), visited.size());
        assertThat(visited, Matchers.containsInAnyOrder(sample.root, sample.childOne, sample.childTwo,
                sample.slice, sample.grandChild));
    }

    @Test
    public void testVisitAllNodesPropagatesVisitorException() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);
        final RuntimeException boom = new IllegalStateException("visitor failed");

        try {
            tree.visitAllNodes(node -> {
                throw boom;
            });
            fail("Expected the visitor exception to propagate");
        } catch (final IllegalStateException expected) {
            assertSame(boom, expected);
        }
    }

    @Test
    public void testVisitAllNodesOnEmptyTreeThrowsNullPointerException() {
        final ElementTree tree = new ElementTree(this.structureDefinition);

        try {
            tree.visitAllNodes(node -> fail("The visitor must not be invoked without a root node"));
            fail("Expected a NullPointerException because the tree has no root node");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    // --------------------------------------------------------------------------
    // iterator()
    // --------------------------------------------------------------------------

    @Test
    public void testIteratorIsCreatedForEachCall() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        final java.util.Iterator<IElementTreeNode> first = tree.iterator();
        final java.util.Iterator<IElementTreeNode> second = tree.iterator();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("Each call must return a fresh iterator", first, second);
    }

    @Test
    public void testIteratorOnlyYieldsNodesOfTheTree() {
        final SampleTree sample = sampleTree();
        final ElementTree tree = this.treeWithRoot(sample.root);

        final Set<IElementTreeNode> knownNodes = sample.allNodes();
        int visited = 0;
        for (final IElementTreeNode node : tree) {
            assertTrue("Iterator returned an unexpected node: " + node, knownNodes.contains(node));
            visited++;
        }

        assertTrue("The iterator did not visit any node of a populated tree", visited >= 1);
    }

    // --------------------------------------------------------------------------
    // toString()
    // --------------------------------------------------------------------------

    @Test
    public void testToStringContainsStructureDefinitionAndRootNode() {
        Mockito.when(this.structureDefinition.toString()).thenReturn("StructureDefinition[Patient]");

        final IElementTreeNode root = node(ROOT_ID);
        Mockito.when(root.toString()).thenReturn("ElementNode[Patient]");

        final ElementTree tree = this.treeWithRoot(root);
        final String text = tree.toString();

        assertThat(text, Matchers.startsWith("ElementTree [structureDefinitionAccessor="));
        assertThat(text, Matchers.containsString("StructureDefinition[Patient]"));
        assertThat(text, Matchers.containsString("rootNode="));
        assertThat(text, Matchers.containsString("ElementNode[Patient]"));
    }

    @Test
    public void testToStringHandlesMissingRootNode() {
        final ElementTree tree = new ElementTree(this.structureDefinition);

        assertThat(tree.toString(), Matchers.containsString("rootNode=null"));
    }

    // --------------------------------------------------------------------------
    // equals()/hashCode()
    // --------------------------------------------------------------------------

    @Test
    public void testEqualTreesShareHashCode() {
        final IElementTreeNode root = node(ROOT_ID);

        final ElementTree left = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        left.setRootNode(root);
        final ElementTree right = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        right.setRootNode(root);

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void testNotEqualToNullAndForeignObjects() {
        final ElementTree tree = this.treeWithRoot(node(ROOT_ID));

        assertNotEquals(tree, null);
        assertNotEquals(tree, "not an element tree");
    }

    @Test
    public void testDifferentStructureDefinitionMakesTreesUnequal() {
        final IElementTreeNode root = node(ROOT_ID);

        final ElementTree left = new ElementTree(this.structureDefinition);
        left.setRootNode(root);
        final ElementTree right = new ElementTree(this.otherStructureDefinition);
        right.setRootNode(root);

        assertNotEquals(left, right);
    }

    @Test
    public void testMissingBaseStructureDefinitionMakesTreesUnequal() {
        final IElementTreeNode root = node(ROOT_ID);

        final ElementTree withBase = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        withBase.setRootNode(root);
        final ElementTree withoutBase = new ElementTree(this.structureDefinition);
        withoutBase.setRootNode(root);

        assertNotEquals(withBase, withoutBase);
        assertNotEquals(withoutBase, withBase);
    }

    @Test
    public void testDifferentRootNodeMakesTreesUnequal() {
        final ElementTree left = this.treeWithRoot(node(ROOT_ID));
        final ElementTree right = this.treeWithRoot(node("Other"));

        assertNotEquals(left, right);
    }

    @Test
    public void testEqualsIgnoresMemoisedIndexes() {
        final SampleTree sample = sampleTree();

        final ElementTree touched = this.treeWithRoot(sample.root);
        touched.getNode(sample.root.getSnapshotElement());   // builds the memoised index
        touched.getNode(ROOT_ID);                            // builds the memoised id index

        final ElementTree untouched = this.treeWithRoot(sample.root);

        assertEquals("The memoised indexes must not take part in equality", touched, untouched);
        assertEquals(touched.hashCode(), untouched.hashCode());
    }
}
