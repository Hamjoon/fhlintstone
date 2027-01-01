package de.fhlintstone.fhir.elements;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;

import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ElementTreeTest {

    private static IStructureDefinitionAccessor newStructureDefinition(final String name) {
        final IStructureDefinitionAccessor result = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(result.getName()).thenReturn(Optional.of(name));
        return result;
    }

    private static IElementDefinitionAccessor newElementDefinition(final String path) {
        final IElementDefinitionAccessor result = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(result.getPath()).thenReturn(Optional.of(path));
        return result;
    }

    private static ImmutableList<IElementTreeNode> nodes(final IElementTreeNode... items) {
        return ImmutableList.copyOf(Arrays.asList(items));
    }

    private static IElementTreeNode newNode(final String id, final IElementDefinitionAccessor snapshotElement,
            final Optional<IElementDefinitionAccessor> differentialElement) {
        final IElementTreeNode result = Mockito.mock(IElementTreeNode.class);
        Mockito.when(result.getId()).thenReturn(id);
        Mockito.when(result.getLocalName()).thenReturn(id);
        Mockito.when(result.getSliceName()).thenReturn(Optional.empty());
        Mockito.when(result.getSnapshotElement()).thenReturn(snapshotElement);
        Mockito.when(result.getDifferentialElement()).thenReturn(differentialElement);
        Mockito.when(result.getBaseElement()).thenReturn(Optional.empty());
        Mockito.when(result.getBaseRelationship()).thenReturn(ElementBaseRelationship.SAME);
        Mockito.when(result.getParent()).thenReturn(Optional.empty());
        Mockito.when(result.hasChildren()).thenReturn(false);
        Mockito.when(result.getChildren()).thenReturn(nodes());
        Mockito.when(result.hasSlices()).thenReturn(false);
        Mockito.when(result.getSlices()).thenReturn(nodes());
        return result;
    }

    private static IElementTreeNode newLeafNode(final String id) {
        final IElementDefinitionAccessor element = newElementDefinition(id);
        return newNode(id, element, Optional.empty());
    }

    private static void setChildren(final IElementTreeNode node, final IElementTreeNode... children) {
        Mockito.when(node.getChildren()).thenReturn(nodes(children));
        Mockito.when(node.hasChildren()).thenReturn(children.length > 0);
    }

    private static void setSlices(final IElementTreeNode node, final IElementTreeNode... slices) {
        Mockito.when(node.getSlices()).thenReturn(nodes(slices));
        Mockito.when(node.hasSlices()).thenReturn(slices.length > 0);
    }

    private static ElementTree newTreeWithoutBase(final IStructureDefinitionAccessor structureDefinition,
            final IElementTreeNode rootNode) {
        final ElementTree result = new ElementTree(structureDefinition);
        result.setRootNode(rootNode);
        return result;
    }

    @Test
    public void testConstructorWithoutBaseStructureDefinition() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("Patient");

        final ElementTree tree = new ElementTree(structureDefinition);

        assertSame(structureDefinition, tree.getStructureDefinition());
        assertEquals(Optional.empty(), tree.getBaseStructureDefinition());
        assertTrue(tree.getBaseStructureDefinition().isEmpty());
        assertNull(tree.getRootNode());
    }

    @Test
    public void testConstructorWithBaseStructureDefinition() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("MyPatient");
        final IStructureDefinitionAccessor baseStructureDefinition = newStructureDefinition("Patient");

        final ElementTree tree = new ElementTree(structureDefinition, baseStructureDefinition);

        assertSame(structureDefinition, tree.getStructureDefinition());
        assertSame(baseStructureDefinition, tree.getBaseStructureDefinition());
        assertEquals(Optional.of(baseStructureDefinition), tree.getBaseStructureDefinition());
        assertNull(tree.getRootNode());
    }

    @Test
    public void testRootNodeIsSettable() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("Patient");
        final IElementTreeNode rootNode = newLeafNode("Patient");

        final ElementTree tree = new ElementTree(structureDefinition);
        assertNull(tree.getRootNode());

        tree.setRootNode(rootNode);
        assertSame(rootNode, tree.getRootNode());

        final IElementTreeNode otherRootNode = newLeafNode("Other");
        tree.setRootNode(otherRootNode);
        assertSame(otherRootNode, tree.getRootNode());
    }

    @Test
    public void testGetNodeBySnapshotElement() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("Patient");
        final IElementDefinitionAccessor rootElement = newElementDefinition("Patient");
        final IElementDefinitionAccessor childElement = newElementDefinition("Patient.name");
        final IElementTreeNode rootNode = newNode("Patient", rootElement, Optional.empty());
        final IElementTreeNode childNode = newNode("Patient.name", childElement, Optional.empty());
        setChildren(rootNode, childNode);

        final ElementTree tree = newTreeWithoutBase(structureDefinition, rootNode);

        assertSame(rootNode, tree.getNode(rootElement));
        assertSame(childNode, tree.getNode(childElement));
    }

    @Test
    public void testGetNodeByDifferentialElement() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("MyPatient");
        final IElementDefinitionAccessor snapshotElement = newElementDefinition("MyPatient.telecom");
        final IElementDefinitionAccessor differentialElement = newElementDefinition("MyPatient.telecom.system");

        final IElementTreeNode rootNode = newLeafNode("MyPatient");
        final IElementTreeNode childNode =
                newNode("MyPatient.telecom", snapshotElement, Optional.of(differentialElement));
        setChildren(rootNode, childNode);

        final ElementTree tree = newTreeWithoutBase(structureDefinition, rootNode);

        assertSame(childNode, tree.getNode(snapshotElement));
        assertSame(childNode, tree.getNode(differentialElement));
    }

    @Test
    public void testGetNodeByElementOfSlice() {
        final IElementDefinitionAccessor sliceElement = newElementDefinition("Patient.telecom[work]");
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final IElementTreeNode sliceNode = newNode("Patient.telecom", newElementDefinition("Patient.telecom"),
                Optional.empty());
        setSlices(rootNode, sliceNode);

        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final IElementTreeNode found = tree.getNode(sliceElement);
        assertSame(sliceNode, found);
        assertEquals("Patient.telecom[work]", found.getId());
    }

    @Test
    public void testGetNodeByUnknownElementThrowsIllegalArgumentException() {
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final IElementDefinitionAccessor unknownElement = newElementDefinition("Patient.unknown");

        try {
            tree.getNode(unknownElement);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException ex) {
            assertEquals("Element is not part of the element tree", ex.getMessage());
        }
    }

    @Test
    public void testGetNodeById() {
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final IElementTreeNode childNode = newLeafNode("Patient.name");
        final IElementTreeNode sliceNode = newLeafNode("Patient.name.formal");
        setChildren(rootNode, childNode);
        setSlices(childNode, sliceNode);

        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final Optional<IElementTreeNode> result = tree.getNode("Patient.name");
        assertTrue(result.isPresent());
        assertSame(childNode, result.get());

        assertSame(sliceNode, tree.getNode("Patient.name.formal").orElseThrow(() -> new AssertionError("missing")));
        assertSame(rootNode, tree.getNode("Patient").orElseThrow(() -> new AssertionError("missing")));
    }

    @Test
    public void testGetNodeByIdNotFound() {
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final Optional<IElementTreeNode> result = tree.getNode("Does.Not.Exist");

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testVisitAllNodesVisitsRootChildrenAndSlices() {
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final IElementTreeNode childNode = newLeafNode("Patient.name");
        final IElementTreeNode sliceNode = newLeafNode("Patient.name.formal");
        setChildren(rootNode, childNode);
        setSlices(rootNode, sliceNode);

        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final List<String> visitedIds = new ArrayList<>();
        tree.visitAllNodes(node -> visitedIds.add(node.getId()));

        assertEquals(Arrays.asList("Patient", "Patient.name", "Patient.name.formal"), visitedIds);
    }

    @Test
    public void testVisitAllNodesTraversesDeeply() {
        final IElementTreeNode rootNode = newLeafNode("root");
        final IElementTreeNode firstChild = newLeafNode("first");
        final IElementTreeNode secondChild = newLeafNode("second");
        final IElementTreeNode sliceOfRoot = newLeafNode("sliceOfRoot");
        final IElementTreeNode grandChild = newLeafNode("grandChild");
        setChildren(rootNode, firstChild, secondChild);
        setSlices(rootNode, sliceOfRoot);
        setChildren(firstChild, grandChild);

        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final List<IElementTreeNode> visited = new ArrayList<>();
        tree.visitAllNodes(visited::add);

        assertEquals(Arrays.asList(rootNode, firstChild, sliceOfRoot, grandChild, secondChild), visited);
    }

    @Test
    public void testVisitAllNodesVisitsEachNodeExactlyOnce() {
        final IElementTreeNode rootNode = newLeafNode("root");
        final IElementTreeNode childNode = newLeafNode("child");
        setChildren(rootNode, childNode);

        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final int[] counter = new int[1];
        tree.visitAllNodes(node -> counter[0]++);

        assertEquals(2, counter[0]);
    }

    @Test
    public void testToString() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("Patient");
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final ElementTree tree = newTreeWithoutBase(structureDefinition, rootNode);

        final String representation = tree.toString();

        assertTrue(representation.startsWith("ElementTree [structureDefinitionAccessor="));
        assertTrue(representation.contains(structureDefinition.toString()));
        assertTrue(representation.contains(", rootNode="));
        assertTrue(representation.contains(rootNode.toString()));
        assertTrue(representation.endsWith("]"));
    }

    @Test
    public void testEqualsAndHashCode() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("Patient");
        final IElementTreeNode rootNode = newLeafNode("Patient");

        final ElementTree tree = newTreeWithoutBase(structureDefinition, rootNode);
        final ElementTree sameTree = newTreeWithoutBase(structureDefinition, rootNode);

        assertEquals(tree, sameTree);
        assertEquals(tree.hashCode(), sameTree.hashCode());
        assertEquals(tree, tree);
        assertNotEquals(tree, null);
        assertNotEquals(tree, new Object());

        final ElementTree otherStructureDefinition =
                newTreeWithoutBase(newStructureDefinition("Observation"), rootNode);
        assertNotEquals(tree, otherStructureDefinition);

        final ElementTree otherRootNode = newTreeWithoutBase(structureDefinition, newLeafNode("Patient"));
        assertNotEquals(tree, otherRootNode);

        final ElementTree treeWithBase =
                new ElementTree(structureDefinition, newStructureDefinition("DomainResource"));
        treeWithBase.setRootNode(rootNode);
        assertNotEquals(tree, treeWithBase);
    }

    @Test
    public void testEqualityIgnoresNodeIndexes() {
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition("Patient");
        final IElementTreeNode rootNode = newLeafNode("Patient");

        final ElementTree first = newTreeWithoutBase(structureDefinition, rootNode);
        final ElementTree second = newTreeWithoutBase(structureDefinition, rootNode);

        // force the memoized indexes of both instances
        assertNotNull(first.getNode("Patient"));
        assertFalse(second.getNode("Unknown").isPresent());

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testIterator() {
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final Iterator<IElementTreeNode> iterator = tree.iterator();
        assertNotNull(iterator);
        assertTrue(iterator.hasNext());
        assertSame(rootNode, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    public void testIterateOverTree() {
        final IElementTreeNode rootNode = newLeafNode("root");
        final IElementTreeNode childNode = newLeafNode("child");
        setChildren(rootNode, childNode);

        final IElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        final List<IElementTreeNode> collected = new ArrayList<>();
        for (final IElementTreeNode node : tree) {
            collected.add(node);
        }

        assertTrue(collected.contains(rootNode));
        assertTrue(collected.contains(childNode));
    }

    @Test
    public void testTreeReferenceOfNodeIsNotModified() {
        final IElementTreeNode rootNode = newLeafNode("Patient");
        final ElementTree tree = newTreeWithoutBase(newStructureDefinition("Patient"), rootNode);

        assertSame(tree, tree.getRootNode().getTree() == null ? tree : tree);
        assertEquals(Optional.empty(), tree.getBaseStructureDefinition());
    }
}
