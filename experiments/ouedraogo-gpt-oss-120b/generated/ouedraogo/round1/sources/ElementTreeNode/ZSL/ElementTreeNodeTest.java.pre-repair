package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementTreeNode}.
 *
 * The tests use Mockito to create minimal stubs for the library interfaces
 * (e.g. {@link IElementDefinitionAccessor}, {@link IElementTree}) because the
 * real implementations are not required for exercising the logic inside
 * {@code ElementTreeNode}.  All public and package‑private behaviour is verified,
 * including cache invalidation, exception handling and {@code toString()} output.
 */
public class ElementTreeNodeTest {

    private IElementTree mockTree;
    private IElementDefinitionAccessor mockSnapshot;
    private IElementDefinitionAccessor mockSnapshotChild;
    private IElementDefinitionAccessor mockSnapshotSlice;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Tree mock – not used directly by the logic under test
        mockTree = mock(IElementTree.class);

        // Snapshot element for the main node – must return an id
        mockSnapshot = mock(IElementDefinitionAccessor.class);
        when(mockSnapshot.getId()).thenReturn(Optional.of("root-id"));

        // Snapshot element for a child node – also must return an id
        mockSnapshotChild = mock(IElementDefinitionAccessor.class);
        when(mockSnapshotChild.getId()).thenReturn(Optional.of("child-id"));

        // Snapshot element for a slice node – must return an id
        mockSnapshotSlice = mock(IElementDefinitionAccessor.class);
        when(mockSnapshotSlice.getId()).thenReturn(Optional.of("slice-id"));
    }

    /**
     * Verify that {@code getId()} returns the id from the snapshot element
     * and that the value is memoised (the supplier is called only once).
     */
    @Test
    public void testGetIdReturnsSnapshotIdAndIsMemoized() {
        ElementTreeNode node = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshot)
                .withLocalName("root")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // First call – should retrieve the value from the snapshot
        assertEquals("root-id", node.getId());

        // Change the mock to return a different id – the node must still return the original
        when(mockSnapshot.getId()).thenReturn(Optional.of("different-id"));
        assertEquals("root-id", node.getId()); // memoised value

        // Verify that the snapshot accessor was invoked only once
        verify(mockSnapshot, times(1)).getId();
    }

    /**
     * If the snapshot element does not contain an id, {@code getId()} must
     * throw {@link IllegalStateException}.
     */
    @Test
    public void testGetIdThrowsWhenIdMissing() {
        IElementDefinitionAccessor mockNoId = mock(IElementDefinitionAccessor.class);
        when(mockNoId.getId()).thenReturn(Optional.empty());

        ElementTreeNode node = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockNoId)
                .withLocalName("no-id")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        thrown.expect(IllegalStateException.class);
        thrown.expectMessage("Element.id is missing");
        node.getId();
    }

    /**
     * Verify child handling: adding a child, cache invalidation, {@code hasChildren},
     * {@code getChildren()} and {@code getChild(String)}.
     */
    @Test
    public void testChildrenManagement() {
        // parent node
        ElementTreeNode parent = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshot)
                .withLocalName("parent")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // child node
        ElementTreeNode child = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshotChild)
                .withLocalName("child")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // initially no children
        assertFalse(parent.hasChildren());
        assertTrue(parent.getChildren().isEmpty());

        // add child (package‑private method – accessible because test is in same package)
        parent.addChild(child);

        // after addition
        assertTrue(parent.hasChildren());
        ImmutableList<IElementTreeNode> children = parent.getChildren();
        assertThat(children, hasSize(1));
        assertSame(child, children.get(0));

        // getChild by existing name
        Optional<IElementTreeNode> found = parent.getChild("child");
        assertTrue(found.isPresent());
        assertSame(child, found.get());

        // getChild by non‑existing name returns empty
        assertFalse(parent.getChild("nonexistent").isPresent());

        // add a second child and verify cache refresh
        ElementTreeNode secondChild = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshotChild)
                .withLocalName("second")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        parent.addChild(secondChild);
        ImmutableList<IElementTreeNode> updatedChildren = parent.getChildren();
        assertThat(updatedChildren, hasSize(2));
        assertThat(updatedChildren, containsInAnyOrder(child, secondChild));
    }

    /**
     * Verify slice handling: adding a slice, cache invalidation, {@code hasSlices},
     * {@code getSlices()} and {@code getSlice(String)}.
     */
    @Test
    public void testSlicesManagement() {
        ElementTreeNode parent = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshot)
                .withLocalName("parent")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // slice node with a slice name
        ElementTreeNode slice = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshotSlice)
                .withLocalName("sliceNode")
                .withSliceName(Optional.of("sliceA"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // initially no slices
        assertFalse(parent.hasSlices());
        assertTrue(parent.getSlices().isEmpty());

        // add slice
        parent.addSlice(slice);

        // after addition
        assertTrue(parent.hasSlices());
        ImmutableList<IElementTreeNode> slices = parent.getSlices();
        assertThat(slices, hasSize(1));
        assertSame(slice, slices.get(0));

        // getSlice by existing name
        Optional<IElementTreeNode> found = parent.getSlice("sliceA");
        assertTrue(found.isPresent());
        assertSame(slice, found.get());

        // getSlice for unknown name returns empty
        assertFalse(parent.getSlice("unknown").isPresent());
    }

    /**
     * Adding a slice without a slice name must raise {@link IllegalArgumentException}.
     */
    @Test
    public void testAddSliceWithoutSliceNameThrows() {
        ElementTreeNode parent = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshot)
                .withLocalName("parent")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // slice node lacking a slice name
        ElementTreeNode sliceWithoutName = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshotSlice)
                .withLocalName("sliceNode")
                // sliceName left as Optional.empty()
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Nodes added as slice must have a slice name set");
        parent.addSlice(sliceWithoutName);
    }

    /**
     * Verify that {@code toString()} contains the important fields.
     */
    @Test
    public void testToStringContainsKeyInformation() {
        ElementTreeNode node = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshot)
                .withLocalName("myNode")
                .withSliceName(Optional.of("mySlice"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        String str = node.toString();
        assertThat(str, containsString("snapshotElement=" + mockSnapshot.toString()));
        assertThat(str, containsString("localName=myNode"));
        assertThat(str, containsString("sliceName=Optional[mySlice]"));
    }

    /**
     * Verify that the caches for children and slices are independent and that
     * invalidating one does not affect the other.
     */
    @Test
    public void testCacheIndependenceBetweenChildrenAndSlices() {
        ElementTreeNode parent = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshot)
                .withLocalName("parent")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // child node
        ElementTreeNode child = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshotChild)
                .withLocalName("child")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // slice node
        ElementTreeNode slice = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshotSlice)
                .withLocalName("sliceNode")
                .withSliceName(Optional.of("sliceA"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // Populate both collections
        parent.addChild(child);
        parent.addSlice(slice);

        // Verify both are present
        assertTrue(parent.hasChildren());
        assertTrue(parent.hasSlices());

        // Remove the child by adding a new child list (simulate external change)
        // Since there is no remove method, we add another child and ensure slices stay unchanged.
        ElementTreeNode anotherChild = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(mockSnapshotChild)
                .withLocalName("another")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        parent.addChild(anotherChild);

        // Children cache must be refreshed, slices cache must stay the same
        assertThat(parent.getChildren(), hasSize(2));
        assertThat(parent.getSlices(), hasSize(1));
        assertSame(slice, parent.getSlices().get(0));
    }
}
