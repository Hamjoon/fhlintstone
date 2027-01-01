package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ElementTreeNode}.
 *
 * These tests are written with JUnit 4 and use Mockito only to provide
 * lightweight stub implementations of the various accessor interfaces
 * required by the builder.
 */
public class ElementTreeNodeTest {

    /** Helper to create a minimal {@link IElementDefinitionAccessor}. */
    private static IElementDefinitionAccessor elementDef(String id) {
        return new IElementDefinitionAccessor() {
            @Override public Optional<String> getId() { return Optional.ofNullable(id); }
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<Integer> getMin() { return Optional.empty(); }
            @Override public Optional<String> getMax() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
            // IBackboneTypeAccessor methods (none are required for the current tests)
        };
    }

    /** Helper to create a mock {@link IElementTree}. */
    private static IElementTree mockTree() {
        @SuppressWarnings("unchecked")
        IElementTree tree = (IElementTree) Mockito.mock(IElementTree.class);
        return tree;
    }

    /** Creates a simple {@link ElementTreeNode} with the given parameters. */
    private static ElementTreeNode node(String localName,
                                        String elementId,
                                        Optional<String> sliceName,
                                        Optional<IElementTreeNode> parent) {
        ElementTreeNode.Builder builder = ElementTreeNode.builder()
                .withTree(mockTree())
                .withSnapshotElement(elementDef(elementId))
                .withLocalName(localName)
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED);
        sliceName.ifPresent(sn -> builder.withSliceName(Optional.of(sn)));
        parent.ifPresent(p -> builder.withParent(Optional.of(p)));
        return builder.build();
    }

    /* --------------------------------------------------------------------- *
     *  Public method list (extracted from the source)
     *
     *  - String getId()
     *  - boolean hasChildren()
     *  - ImmutableList<IElementTreeNode> getChildren()
     *  - Optional<IElementTreeNode> getChild(String localName)
     *  - boolean hasSlices()
     *  - ImmutableList<IElementTreeNode> getSlices()
     *  - Optional<IElementTreeNode> getSlice(String name)
     *  - String toString()
     *
     *  Package‑private mutators (used by the tests):
     *  - void addChild(IElementTreeNode node)
     *  - void addSlice(IElementTreeNode node)
     * --------------------------------------------------------------------- */

    /* --------------------------- getId() --------------------------- */

    @Test
    public void getId_returnsIdFromSnapshotElement() {
        ElementTreeNode node = node("patient", "patient-1", Optional.empty(), Optional.empty());
        assertEquals("patient-1", node.getId());
    }

    @Test(expected = IllegalStateException.class)
    public void getId_missingId_throwsIllegalStateException() {
        // snapshot element returns empty Optional for id
        IElementDefinitionAccessor emptyIdDef = new IElementDefinitionAccessor() {
            @Override public Optional<String> getId() { return Optional.empty(); }
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<Integer> getMin() { return Optional.empty(); }
            @Override public Optional<String> getMax() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
        };
        ElementTreeNode node = ElementTreeNode.builder()
                .withTree(mockTree())
                .withSnapshotElement(emptyIdDef)
                .withLocalName("node")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        // should throw
        node.getId();
    }

    /* ------------------------ Children handling ------------------------ */

    @Test
    public void hasChildren_and_getChildren_reflectAddedChildren() {
        ElementTreeNode parent = node("parent", "parent-1", Optional.empty(), Optional.empty());
        assertFalse(parent.hasChildren());
        assertTrue(parent.getChildren().isEmpty());

        ElementTreeNode child1 = node("child1", "child1-1", Optional.empty(), Optional.of(parent));
        parent.addChild(child1);

        assertTrue(parent.hasChildren());
        ImmutableList<IElementTreeNode> children = parent.getChildren();
        assertThat(children, hasSize(1));
        assertEquals(child1, children.get(0));

        // add a second child and verify cache invalidation works
        ElementTreeNode child2 = node("child2", "child2-1", Optional.empty(), Optional.of(parent));
        parent.addChild(child2);
        ImmutableList<IElementTreeNode> childrenAfter = parent.getChildren();
        assertThat(childrenAfter, hasSize(2));
        assertThat(childrenAfter, containsInAnyOrder(child1, child2));
    }

    @Test
    public void getChild_returnsCorrectNodeOrEmpty() {
        ElementTreeNode parent = node("parent", "parent-1", Optional.empty(), Optional.empty());
        ElementTreeNode child = node("target", "target-1", Optional.empty(), Optional.of(parent));
        parent.addChild(child);

        Optional<IElementTreeNode> found = parent.getChild("target");
        assertTrue(found.isPresent());
        assertEquals(child, found.get());

        Optional<IElementTreeNode> notFound = parent.getChild("nonexistent");
        assertFalse(notFound.isPresent());
    }

    /* -------------------------- Slices handling -------------------------- */

    @Test
    public void hasSlices_and_getSlices_reflectAddedSlices() {
        ElementTreeNode parent = node("parent", "parent-1", Optional.empty(), Optional.empty());
        assertFalse(parent.hasSlices());
        assertTrue(parent.getSlices().isEmpty());

        ElementTreeNode sliceA = node("sliceNode", "sliceA-1", Optional.of("sliceA"), Optional.of(parent));
        parent.addSlice(sliceA);

        assertTrue(parent.hasSlices());
        ImmutableList<IElementTreeNode> slices = parent.getSlices();
        assertThat(slices, hasSize(1));
        assertEquals(sliceA, slices.get(0));

        // add another slice
        ElementTreeNode sliceB = node("sliceNode", "sliceB-1", Optional.of("sliceB"), Optional.of(parent));
        parent.addSlice(sliceB);
        ImmutableList<IElementTreeNode> slicesAfter = parent.getSlices();
        assertThat(slicesAfter, hasSize(2));
        assertThat(slicesAfter, containsInAnyOrder(sliceA, sliceB));
    }

    @Test
    public void getSlice_returnsSliceByNameOrEmpty() {
        ElementTreeNode parent = node("parent", "parent-1", Optional.empty(), Optional.empty());
        ElementTreeNode slice = node("sliceNode", "slice-1", Optional.of("mySlice"), Optional.of(parent));
        parent.addSlice(slice);

        Optional<IElementTreeNode> found = parent.getSlice("mySlice");
        assertTrue(found.isPresent());
        assertEquals(slice, found.get());

        Optional<IElementTreeNode> notFound = parent.getSlice("unknown");
        assertFalse(notFound.isPresent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void addSlice_withoutSliceName_throwsIllegalArgumentException() {
        ElementTreeNode parent = node("parent", "parent-1", Optional.empty(), Optional.empty());
        // slice node without a slice name (sliceName Optional.empty())
        ElementTreeNode badSlice = node("badSlice", "bad-1", Optional.empty(), Optional.of(parent));
        parent.addSlice(badSlice); // should throw
    }

    /* --------------------------- toString() --------------------------- */

    @Test
    public void toString_containsKeyFields() {
        IElementDefinitionAccessor snapshot = elementDef("elem-123");
        ElementTreeNode node = ElementTreeNode.builder()
                .withTree(mockTree())
                .withSnapshotElement(snapshot)
                .withLocalName("myNode")
                .withSliceName(Optional.of("mySlice"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        String s = node.toString();

        assertThat(s, allOf(
                containsString("snapshotElement=" + snapshot.toString()),
                containsString("localName=myNode"),
                containsString("sliceName=Optional[mySlice]")
        ));
    }
}
