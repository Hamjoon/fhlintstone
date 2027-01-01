package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link ElementTree}.
 */
public class ElementTreeTest {

    // ---------------------------------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------------------------------

    private static IStructureDefinitionAccessor mockStructureDefinition() {
        return Mockito.mock(IStructureDefinitionAccessor.class);
    }

    private static IElementDefinitionAccessor mockElement(final String path) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getPath()).thenReturn(Optional.of(path));
        return element;
    }

    private static IElementTreeNode mockNode(final String id, final IElementDefinitionAccessor snapshotElement,
            final Optional<IElementDefinitionAccessor> differentialElement) {
        return mockNode(id, snapshotElement, differentialElement, ImmutableList.of(), ImmutableList.of());
    }

    private static IElementTreeNode mockNode(final String id, final IElementDefinitionAccessor snapshotElement,
            final Optional<IElementDefinitionAccessor> differentialElement,
            final ImmutableList<IElementTreeNode> children, final ImmutableList<IElementTreeNode> slices) {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        Mockito.when(node.getId()).thenReturn(id);
        Mockito.when(node.getSnapshotElement()).thenReturn(snapshotElement);
        Mockito.when(node.getDifferentialElement()).thenReturn(differentialElement);
        Mockito.when(node.getChildren()).thenReturn(children);
        Mockito.when(node.getSlices()).thenReturn(slices);
        return node;
    }

    private static ElementTree newTree(final IElementTreeNode rootNode) {
        final ElementTree tree = new ElementTree(mockStructureDefinition());
        tree.setRootNode(rootNode);
        return tree;
    }

    // ---------------------------------------------------------------------------------------------
    // basic functionality
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testConstructorWithoutBaseStructureDefinitionLeavesBaseEmpty() {
        final IStructureDefinitionAccessor structureDefinition = mockStructureDefinition();

        final ElementTree tree = new ElementTree(structureDefinition);

        assertSame(structureDefinition, tree.getStructureDefinition());
        assertNotNull(tree.getBaseStructureDefinition());
        assertFalse("base structure definition must not be present", tree.getBaseStructureDefinition().isPresent());
        assertEquals(Optional.empty(), tree.getBaseStructureDefinition());
        assertNull("root node is not set by the constructor", tree.getRootNode());
    }

    @Test
    public void testConstructorWithBaseStructureDefinitionKeepsBase() {
        final IStructureDefinitionAccessor structureDefinition = mockStructureDefinition();
        final IStructureDefinitionAccessor baseStructureDefinition = mockStructureDefinition();

        final ElementTree tree = new ElementTree(structureDefinition, baseStructureDefinition);

        assertSame(structureDefinition, tree.getStructureDefinition());
        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertEquals(Optional.of(baseStructureDefinition), tree.getBaseStructureDefinition());
        assertSame(baseStructureDefinition, tree.getBaseStructureDefinition().get());
        assertNull(tree.getRootNode());
    }

    @Test
    public void testGetStructureDefinitionReturnsProvidedAccessor() {
        final IStructureDefinitionAccessor first = mockStructureDefinition();
        final IStructureDefinitionAccessor second = mockStructureDefinition();

        assertSame(first, new ElementTree(first).getStructureDefinition());
        assertSame(first, new ElementTree(first, second).getStructureDefinition());
        assertNotSame(second, new ElementTree(first, second).getStructureDefinition());
    }

    @Test
    public void testGetAndSetRootNode() {
        final ElementTree tree = new ElementTree(mockStructureDefinition());
        assertNull(tree.getRootNode());

        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty());
        tree.setRootNode(root);
        assertSame(root, tree.getRootNode());

        tree.setRootNode(null);
        assertNull(tree.getRootNode());
    }

    @Test
    public void testGetNodeByElementReturnsNodeRegisteredBySnapshotElement() {
        final IElementDefinitionAccessor rootElement = mockElement("Patient");
        final IElementDefinitionAccessor childElement = mockElement("Patient.name");

        final IElementTreeNode child = mockNode("name", childElement, Optional.empty());
        final IElementTreeNode root = mockNode("Patient", rootElement, Optional.empty(), ImmutableList.of(child),
                ImmutableList.of());

        final ElementTree tree = newTree(root);

        assertSame(root, tree.getNode(rootElement));
        assertSame(child, tree.getNode(childElement));
    }

    @Test
    public void testGetNodeByElementReturnsNodeRegisteredByDifferentialElement() {
        final IElementDefinitionAccessor snapshotElement = mockElement("Patient.telecom");
        final IElementDefinitionAccessor differentialElement = mockElement("Patient.telecom[diff]");

        final IElementTreeNode node = mockNode("telecom", snapshotElement, Optional.of(differentialElement));
        final ElementTree tree = newTree(node);

        assertSame(node, tree.getNode(snapshotElement));
        assertSame(node, tree.getNode(differentialElement));
    }

    @Test
    public void testGetNodeByIdReturnsNodeForKnownId() {
        final IElementTreeNode child = mockNode("Patient.name", mockElement("Patient.name"), Optional.empty());
        final IElementTreeNode slice = mockNode("Patient.name.slice", mockElement("Patient.name.slice"),
                Optional.empty());
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty(),
                ImmutableList.of(child), ImmutableList.of(slice));

        final ElementTree tree = newTree(root);

        assertEquals(Optional.of(root), tree.getNode("Patient"));
        assertEquals(Optional.of(child), tree.getNode("Patient.name"));
        assertEquals(Optional.of(slice), tree.getNode("Patient.name.slice"));
        assertTrue(tree.getNode("Patient").isPresent());
    }

    @Test
    public void testGetNodeByIdReturnsEmptyOptionalForUnknownId() {
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty());
        final ElementTree tree = newTree(root);

        final Optional<IElementTreeNode> result = tree.getNode("does.not.exist");

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testVisitAllNodesVisitsAllNodesStartingAtRoot() {
        final IElementTreeNode grandChild = mockNode("given", mockElement("Patient.name.given"), Optional.empty());
        final IElementTreeNode child = mockNode("name", mockElement("Patient.name"), Optional.empty(),
                ImmutableList.of(grandChild), ImmutableList.of());
        final IElementTreeNode slice = mockNode("nickname", mockElement("Patient.name.nickname"), Optional.empty());
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty(),
                ImmutableList.of(child), ImmutableList.of(slice));

        final ElementTree tree = newTree(root);
        final List<IElementTreeNode> visited = new ArrayList<>();
        tree.visitAllNodes(visited::add);

        assertSame("breadth first walk starts at the root node", root, visited.get(0));
        assertEquals(4, visited.size());
        assertThat(visited, Matchers.containsInAnyOrder(root, child, slice, grandChild));
    }

    @Test
    public void testToStringFormatsStructureDefinitionAndRootNode() {
        final IStructureDefinitionAccessor structureDefinition = mockStructureDefinition();
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty());

        final ElementTree tree = new ElementTree(structureDefinition);
        tree.setRootNode(root);

        assertEquals("ElementTree [structureDefinitionAccessor=" + structureDefinition + ", rootNode=" + root + "]",
                tree.toString());
    }

    @Test
    public void testIteratorIteratesOverAllNodes() {
        final IElementTreeNode child = mockNode("child", mockElement("child"), Optional.empty());
        final IElementTreeNode slice = mockNode("slice", mockElement("slice"), Optional.empty());
        final IElementTreeNode root = mockNode("root", mockElement("root"), Optional.empty(),
                ImmutableList.of(child), ImmutableList.of(slice));

        final ElementTree tree = newTree(root);

        final List<IElementTreeNode> collected = new ArrayList<>();
        for (final IElementTreeNode node : tree) {
            collected.add(node);
        }

        assertThat(collected, Matchers.containsInAnyOrder(root, child, slice));
        assertEquals(3, collected.size());
    }

    @Test
    public void testIteratorReturnsFreshIteratorOnEveryCall() {
        final IElementTreeNode root = mockNode("root", mockElement("root"), Optional.empty());
        final ElementTree tree = newTree(root);

        final Iterator<IElementTreeNode> first = tree.iterator();
        final Iterator<IElementTreeNode> second = tree.iterator();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    @Test
    public void testEqualsAndHashCodeComparesStructureDefinitionAndRootNode() {
        final IStructureDefinitionAccessor structureDefinition = mockStructureDefinition();
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty());

        final ElementTree first = new ElementTree(structureDefinition);
        first.setRootNode(root);
        final ElementTree second = new ElementTree(structureDefinition);
        second.setRootNode(root);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse("a tree is not equal to null", first.equals(null));
        assertFalse("a tree is not equal to a foreign object", first.equals("ElementTree"));

        // different root node
        final ElementTree otherRoot = new ElementTree(structureDefinition);
        otherRoot.setRootNode(mockNode("Other", mockElement("Other"), Optional.empty()));
        assertFalse(first.equals(otherRoot));

        // different base structure definition
        final ElementTree withBase = new ElementTree(structureDefinition, mockStructureDefinition());
        withBase.setRootNode(root);
        assertFalse(first.equals(withBase));

        // different structure definition
        final ElementTree withOtherStructure = new ElementTree(mockStructureDefinition());
        withOtherStructure.setRootNode(root);
        assertFalse(first.equals(withOtherStructure));
    }

    // ---------------------------------------------------------------------------------------------
    // edge cases and exception handling
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetNodeByUnknownElementThrowsIllegalArgumentException() {
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty());
        final ElementTree tree = newTree(root);

        try {
            tree.getNode(mockElement("Other.element"));
            fail("expected an IllegalArgumentException for an element outside of the tree");
        } catch (final IllegalArgumentException e) {
            assertEquals("Element is not part of the element tree", e.getMessage());
        }
    }

    @Test
    public void testGetNodeByElementWhichIsOnlyADifferentialOfAnotherNodeThrows() {
        final IElementDefinitionAccessor snapshotElement = mockElement("A");
        final IElementDefinitionAccessor differentialElement = mockElement("A.diff");
        final IElementTreeNode node = mockNode("node", snapshotElement, Optional.of(differentialElement));
        final ElementTree tree = newTree(node);

        // the snapshot element of another node is unknown
        try {
            tree.getNode(mockElement("B"));
            fail("expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNodeByNullElementThrowsIllegalArgumentException() {
        final ElementTree tree = newTree(mockNode("Patient", mockElement("Patient"), Optional.empty()));

        tree.getNode((IElementDefinitionAccessor) null);
    }

    @Test
    public void testGetNodeByIdWithEmptyStringReturnsEmptyOptional() {
        final ElementTree tree = newTree(mockNode("Patient", mockElement("Patient"), Optional.empty()));

        assertEquals(Optional.empty(), tree.getNode(""));
    }

    @Test
    public void testGetNodeByIdWithNullIdReturnsEmptyOptional() {
        final ElementTree tree = newTree(mockNode("Patient", mockElement("Patient"), Optional.empty()));

        assertEquals(Optional.empty(), tree.getNode((String) null));
    }

    @Test
    public void testGetNodeByIdWithDuplicateIdsReturnsOneOfTheMatchingNodes() {
        final IElementTreeNode first = mockNode("duplicate", mockElement("first"), Optional.empty());
        final IElementTreeNode second = mockNode("duplicate", mockElement("second"), Optional.empty());
        final IElementTreeNode root = mockNode("root", mockElement("root"), Optional.empty(),
                ImmutableList.of(first, second), ImmutableList.of());

        final ElementTree tree = newTree(root);
        final Optional<IElementTreeNode> result = tree.getNode("duplicate");

        assertTrue(result.isPresent());
        assertTrue("one of the two nodes with the duplicated id is returned",
                result.get() == first || result.get() == second);
    }

    @Test(expected = NullPointerException.class)
    public void testVisitAllNodesWithoutRootNodeThrowsNullPointerException() {
        final ElementTree tree = new ElementTree(mockStructureDefinition());

        tree.visitAllNodes(node -> {
            // not invoked
        });
    }

    @Test(expected = NullPointerException.class)
    public void testGetNodeByElementWithoutRootNodeThrowsNullPointerException() {
        final ElementTree tree = new ElementTree(mockStructureDefinition());

        tree.getNode(mockElement("Patient"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetNodeByIdWithoutRootNodeThrowsNullPointerException() {
        final ElementTree tree = new ElementTree(mockStructureDefinition());

        tree.getNode("Patient");
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullBaseStructureDefinitionThrowsNullPointerException() {
        new ElementTree(mockStructureDefinition(), null);
    }

    @Test
    public void testConstructorWithoutBaseAcceptsNullStructureDefinition() {
        final ElementTree tree = new ElementTree((IStructureDefinitionAccessor) null);

        assertNull("the constructor performs no validation", tree.getStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());
    }

    @Test
    public void testToStringWithoutRootNodePrintsNull() {
        final IStructureDefinitionAccessor structureDefinition = mockStructureDefinition();
        final ElementTree tree = new ElementTree(structureDefinition);

        assertEquals("ElementTree [structureDefinitionAccessor=" + structureDefinition + ", rootNode=null]",
                tree.toString());
    }

    @Test
    public void testToStringWithNullStructureDefinitionPrintsNull() {
        final ElementTree tree = new ElementTree((IStructureDefinitionAccessor) null);
        tree.setRootNode(mockNode("Patient", mockElement("Patient"), Optional.empty()));

        assertEquals("ElementTree [structureDefinitionAccessor=null, rootNode=" + tree.getRootNode() + "]",
                tree.toString());
    }

    @Test
    public void testIdIndexIsMemoizedWhenRootNodeIsReplaced() {
        final ElementTree tree = new ElementTree(mockStructureDefinition());
        tree.setRootNode(mockNode("first", mockElement("first"), Optional.empty()));

        // builds (and memoizes) the id index
        assertEquals(Optional.empty(), tree.getNode("second"));

        tree.setRootNode(mockNode("second", mockElement("second"), Optional.empty()));

        // the memoized index is not rebuilt, therefore the new node stays invisible
        assertEquals(Optional.empty(), tree.getNode("second"));
        assertTrue("the previously indexed node is still resolvable", tree.getNode("first").isPresent());
    }

    @Test
    public void testElementIndexIsMemoizedWhenRootNodeIsReplaced() {
        final IElementDefinitionAccessor firstElement = mockElement("first");
        final IElementDefinitionAccessor secondElement = mockElement("second");

        final ElementTree tree = new ElementTree(mockStructureDefinition());
        tree.setRootNode(mockNode("first", firstElement, Optional.empty()));

        try {
            tree.getNode(secondElement);
            fail("expected an IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // index is built here
        }

        tree.setRootNode(mockNode("second", secondElement, Optional.empty()));

        try {
            tree.getNode(secondElement);
            fail("the memoized element index is not refreshed after the root node changed");
        } catch (final IllegalArgumentException expected) {
            assertNotNull(expected.getMessage());
        }
    }

    @Test
    public void testIteratorOnTreeWithoutChildrenOrSlicesYieldsOnlyRootNode() {
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty());
        final ElementTree tree = newTree(root);

        final Iterator<IElementTreeNode> iterator = tree.iterator();

        assertTrue(iterator.hasNext());
        assertSame(root, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    public void testVisitAllNodesHandlesDeeplyNestedNodesAndSlices() {
        final IElementTreeNode greatGrandChild = mockNode("deep", mockElement("a.b.c.d"), Optional.empty());
        final IElementTreeNode grandChild = mockNode("c", mockElement("a.b.c"), Optional.empty(),
                ImmutableList.of(greatGrandChild), ImmutableList.of());
        final IElementTreeNode deepSlice = mockNode("slice.deep", mockElement("a.b.slice"), Optional.empty());
        final IElementTreeNode child = mockNode("b", mockElement("a.b"), Optional.empty(),
                ImmutableList.of(grandChild), ImmutableList.of(deepSlice));
        final IElementTreeNode root = mockNode("a", mockElement("a"), Optional.empty(), ImmutableList.of(child),
                ImmutableList.of());

        final ElementTree tree = newTree(root);

        final List<IElementTreeNode> visited = new ArrayList<>();
        tree.visitAllNodes(visited::add);

        assertEquals(5, visited.size());
        assertSame(root, visited.get(0));
        assertThat(visited, Matchers.containsInAnyOrder(root, child, grandChild, deepSlice, greatGrandChild));

        assertEquals(Optional.of(greatGrandChild), tree.getNode("deep"));
        assertEquals(Optional.of(deepSlice), tree.getNode("slice.deep"));
    }

    @Test
    public void testVisitAllNodesWithNoOpVisitorVisitsExactlyTheRootOfALeafTree() {
        final IElementTreeNode root = mockNode("Patient", mockElement("Patient"), Optional.empty());
        final ElementTree tree = newTree(root);

        final List<IElementTreeNode> visited = new ArrayList<>();
        tree.visitAllNodes(node -> visited.add(node));

        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }
}
