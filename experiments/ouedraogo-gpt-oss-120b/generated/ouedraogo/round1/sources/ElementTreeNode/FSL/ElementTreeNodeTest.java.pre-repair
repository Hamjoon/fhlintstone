package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import java.util.Optional;
import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;

public class ElementTreeNodeTest {

    /** Minimal stub for {@link IElementDefinitionAccessor}. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final Optional<String> id;
        private final Optional<String> path;

        StubElementDefinition(String id, String path) {
            this.id = Optional.ofNullable(id);
            this.path = Optional.ofNullable(path);
        }

        @Override public Optional<String> getId() { return id; }
        @Override public Optional<String> getPath() { return path; }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }

        // IBackboneTypeAccessor methods (none are needed for the tests)
    }

    /** Minimal stub for {@link IElementTree}. */
    private static class StubElementTree implements IElementTree {
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor getStructureDefinition() { return null; }
        @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionAccessor> getBaseStructureDefinition() { return Optional.empty(); }
        @Override public IElementTreeNode getRootNode() { return null; }
        @Override public IElementTreeNode getNode(IElementDefinitionAccessor element) { return null; }
        @Override public Optional<IElementTreeNode> getNode(String id) { return Optional.empty(); }
        @Override public Iterator<IElementTreeNode> iterator() { return Collections.emptyIterator(); }
    }

    /** Helper to create a fully‑initialised {@link ElementTreeNode}. */
    private static ElementTreeNode node(String localName, String id, Optional<String> sliceName) {
        return ElementTreeNode.builder()
                .withTree(new StubElementTree())
                .withSnapshotElement(new StubElementDefinition(id, "some.path"))
                .withLocalName(localName)
                .withSliceName(sliceName)
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
    }

    @Test
    public void getId_returnsIdFromSnapshotElement() {
        ElementTreeNode n = node("root", "element-123", Optional.empty());
        assertEquals("element-123", n.getId());
    }

    @Test(expected = IllegalStateException.class)
    public void getId_throwsWhenSnapshotIdMissing() {
        // snapshot element returns Optional.empty() for id
        ElementTreeNode n = ElementTreeNode.builder()
                .withTree(new StubElementTree())
                .withSnapshotElement(new StubElementDefinition(null, "path"))
                .withLocalName("root")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        n.getId(); // should throw IllegalStateException
    }

    @Test
    public void childrenManagement_worksCorrectly() {
        ElementTreeNode parent = node("parent", "p1", Optional.empty());
        assertFalse(parent.hasChildren());
        assertTrue(parent.getChildren().isEmpty());

        // create child node
        ElementTreeNode child = node("child", "c1", Optional.empty());
        parent.addChild(child); // package‑private, same package as test

        // after adding
        assertTrue(parent.hasChildren());
        ImmutableList<IElementTreeNode> children = parent.getChildren();
        assertEquals(1, children.size());
        assertSame(child, children.get(0));

        // getChild by name
        Optional<IElementTreeNode> found = parent.getChild("child");
        assertTrue(found.isPresent());
        assertSame(child, found.get());

        // non‑existent child
        assertFalse(parent.getChild("unknown").isPresent());
    }

    @Test
    public void childCacheIsInvalidatedWhenAddingNewChild() {
        ElementTreeNode parent = node("parent", "p2", Optional.empty());
        ElementTreeNode first = node("first", "c2", Optional.empty());
        parent.addChild(first);

        // first retrieval populates cache
        assertTrue(parent.getChild("first").isPresent());

        // add second child with a *different* name
        ElementTreeNode second = node("second", "c3", Optional.empty());
        parent.addChild(second);

        // cache must have been invalidated – now second child is visible
        Optional<IElementTreeNode> optSecond = parent.getChild("second");
        assertTrue(optSecond.isPresent());
        assertSame(second, optSecond.get());
    }

    @Test
    public void slicesManagement_worksCorrectly() {
        ElementTreeNode parent = node("parentSlice", "ps1", Optional.empty());
        assertFalse(parent.hasSlices());
        assertTrue(parent.getSlices().isEmpty());

        // slice node must have a slice name
        ElementTreeNode slice = ElementTreeNode.builder()
                .withTree(new StubElementTree())
                .withSnapshotElement(new StubElementDefinition("slice-1", "path"))
                .withLocalName("sliceNode")
                .withSliceName(Optional.of("sliceA"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        parent.addSlice(slice);

        // after adding
        assertTrue(parent.hasSlices());
        ImmutableList<IElementTreeNode> slices = parent.getSlices();
        assertEquals(1, slices.size());
        assertSame(slice, slices.get(0));

        // getSlice by name
        Optional<IElementTreeNode> found = parent.getSlice("sliceA");
        assertTrue(found.isPresent());
        assertSame(slice, found.get());

        // non‑existent slice
        assertFalse(parent.getSlice("doesNotExist").isPresent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void addSlice_requiresSliceName() {
        ElementTreeNode parent = node("parentBadSlice", "ps2", Optional.empty());
        // slice without a slice name – should trigger IllegalArgumentException
        ElementTreeNode badSlice = ElementTreeNode.builder()
                .withTree(new StubElementTree())
                .withSnapshotElement(new StubElementDefinition("bad-slice", "path"))
                .withLocalName("bad")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build(); // sliceName defaults to Optional.empty()
        parent.addSlice(badSlice);
    }

    @Test
    public void getSlices_returnsImmutableList() {
        ElementTreeNode parent = node("parentImmutable", "pi1", Optional.empty());
        ElementTreeNode slice = ElementTreeNode.builder()
                .withTree(new StubElementTree())
                .withSnapshotElement(new StubElementDefinition("s1", "path"))
                .withLocalName("sliceNode")
                .withSliceName(Optional.of("immutableSlice"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        parent.addSlice(slice);

        ImmutableList<IElementTreeNode> slices = parent.getSlices();
        try {
            slices.add(slice); // should throw UnsupportedOperationException
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void toString_containsKeyFields() {
        ElementTreeNode node = ElementTreeNode.builder()
                .withTree(new StubElementTree())
                .withSnapshotElement(new StubElementDefinition("id-xyz", "path"))
                .withLocalName("myNode")
                .withSliceName(Optional.of("mySlice"))
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .build();

        String s = node.toString();
        assertTrue(s.contains("snapshotElement="));
        assertTrue(s.contains("localName=myNode"));
        assertTrue(s.contains("sliceName=Optional[mySlice]"));
    }
}
