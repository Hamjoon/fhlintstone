package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementTreeNodeTest {

    private IElementTree mockTree;
    private IElementDefinitionAccessor rootDef;
    private IElementDefinitionAccessor childDef;
    private IElementDefinitionAccessor sliceDef;

    private ElementTreeNode rootNode;
    private ElementTreeNode childNode;
    private ElementTreeNode sliceNode;

    @Before
    public void setUp() {
        // ----- common mocks -------------------------------------------------
        mockTree = Mockito.mock(IElementTree.class);
        IStructureDefinitionAccessor mockStructureDef = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(mockTree.getStructureDefinition()).thenReturn(mockStructureDef);

        // ----- root element definition ---------------------------------------
        rootDef = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(rootDef.getId()).thenReturn(Optional.of("root-id"));
        Mockito.when(rootDef.toString()).thenReturn("RootDef");

        // ----- child element definition ---------------------------------------
        childDef = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(childDef.getId()).thenReturn(Optional.of("child-id"));
        Mockito.when(childDef.toString()).thenReturn("ChildDef");

        // ----- slice element definition ---------------------------------------
        sliceDef = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(sliceDef.getId()).thenReturn(Optional.of("slice-id"));
        Mockito.when(sliceDef.toString()).thenReturn("SliceDef");

        // ----- build nodes ----------------------------------------------------
        rootNode = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(rootDef)
                .withLocalName("root")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        childNode = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(childDef)
                .withLocalName("child")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        sliceNode = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(sliceDef)
                .withLocalName("slice")
                .withSliceName(Optional.of("sliceName"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
    }

    // -----------------------------------------------------------------------
    //  getId() – normal path
    // -----------------------------------------------------------------------
    @Test
    public void testGetId_ReturnsIdFromSnapshotElement() {
        assertEquals("root-id", rootNode.getId());
    }

    // -----------------------------------------------------------------------
    //  getId() – missing id should throw IllegalStateException
    // -----------------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testGetId_MissingIdThrows() {
        IElementDefinitionAccessor badDef = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(badDef.getId()).thenReturn(Optional.empty());

        ElementTreeNode badNode = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(badDef)
                .withLocalName("bad")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        // this call must throw
        badNode.getId();
    }

    // -----------------------------------------------------------------------
    //  hasChildren() and getChildren() – empty case
    // -----------------------------------------------------------------------
    @Test
    public void testHasChildren_Empty() {
        assertFalse(rootNode.hasChildren());
        assertTrue(rootNode.getChildren().isEmpty());
    }

    // -----------------------------------------------------------------------
    //  addChild(), hasChildren(), getChildren(), getChild()
    // -----------------------------------------------------------------------
    @Test
    public void testAddChild_UpdatesChildrenAndCache() {
        // add child
        rootNode.addChild(childNode);

        // hasChildren should now be true
        assertTrue(rootNode.hasChildren());

        // getChildren should contain the child
        ImmutableList<IElementTreeNode> children = rootNode.getChildren();
        assertThat(children, hasSize(1));
        assertThat(children.get(0).getLocalName(), is("child"));

        // getChild by name should return the child
        Optional<IElementTreeNode> found = rootNode.getChild("child");
        assertTrue(found.isPresent());
        assertSame(childNode, found.get());

        // non‑existent child returns empty
        assertFalse(rootNode.getChild("nonexistent").isPresent());

        // Verify cache invalidation – add a second child and ensure list updates
        ElementTreeNode secondChild = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(childDef) // reuse mock, name differs
                .withLocalName("second")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        rootNode.addChild(secondChild);
        ImmutableList<IElementTreeNode> updatedChildren = rootNode.getChildren();
        assertThat(updatedChildren, hasSize(2));
        assertThat(updatedChildren.stream().map(IElementTreeNode::getLocalName).toArray(),
                arrayContainingInAnyOrder("child", "second"));
    }

    // -----------------------------------------------------------------------
    //  hasSlices() and getSlices() – empty case
    // -----------------------------------------------------------------------
    @Test
    public void testHasSlices_Empty() {
        assertFalse(rootNode.hasSlices());
        assertTrue(rootNode.getSlices().isEmpty());
    }

    // -----------------------------------------------------------------------
    //  addSlice(), hasSlices(), getSlices(), getSlice()
    // -----------------------------------------------------------------------
    @Test
    public void testAddSlice_UpdatesSlicesAndCache() {
        // add slice
        rootNode.addSlice(sliceNode);

        // hasSlices should now be true
        assertTrue(rootNode.hasSlices());

        // getSlices should contain the slice
        ImmutableList<IElementTreeNode> slices = rootNode.getSlices();
        assertThat(slices, hasSize(1));
        assertThat(slices.get(0).getSliceName().orElse(""), is("sliceName"));

        // getSlice by name returns the slice
        Optional<IElementTreeNode> found = rootNode.getSlice("sliceName");
        assertTrue(found.isPresent());
        assertSame(sliceNode, found.get());

        // non‑existent slice returns empty
        assertFalse(rootNode.getSlice("unknown").isPresent());

        // Verify cache invalidation – add a second slice and ensure list updates
        ElementTreeNode secondSlice = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(sliceDef)
                .withLocalName("slice2")
                .withSliceName(Optional.of("slice2"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        rootNode.addSlice(secondSlice);
        ImmutableList<IElementTreeNode> updatedSlices = rootNode.getSlices();
        assertThat(updatedSlices, hasSize(2));
        assertThat(updatedSlices.stream()
                        .map(node -> node.getSliceName().orElse(""))
                        .toArray(),
                arrayContainingInAnyOrder("sliceName", "slice2"));
    }

    // -----------------------------------------------------------------------
    //  addSlice() – illegal argument when slice name missing
    // -----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testAddSlice_MissingSliceNameThrows() {
        // create a node without a sliceName
        ElementTreeNode noSliceNameNode = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(sliceDef)
                .withLocalName("noSlice")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build(); // sliceName defaults to Optional.empty

        rootNode.addSlice(noSliceNameNode); // should throw
    }

    // -----------------------------------------------------------------------
    //  toString() – contains key fields
    // -----------------------------------------------------------------------
    @Test
    public void testToString_IncludesRelevantData() {
        String str = rootNode.toString();
        assertThat(str, both(containsString("snapshotElement=" + rootDef.toString()))
                .and(containsString("localName=root"))
                .and(containsString("sliceName=Optional.empty")));
    }

    // -----------------------------------------------------------------------
    //  getParent() – default is empty, ensure builder respects supplied parent
    // -----------------------------------------------------------------------
    @Test
    public void testParentOptional() {
        // node without explicit parent
        assertFalse(rootNode.getParent().isPresent());

        // node with explicit parent
        ElementTreeNode childWithParent = ElementTreeNode.builder()
                .withTree(mockTree)
                .withSnapshotElement(childDef)
                .withLocalName("childWithParent")
                .withParent(Optional.of(rootNode))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        assertTrue(childWithParent.getParent().isPresent());
        assertSame(rootNode, childWithParent.getParent().get());
    }

    // -----------------------------------------------------------------------
    //  getDifferentialElement() and getBaseElement() – default empty
    // -----------------------------------------------------------------------
    @Test
    public void testOptionalElementsDefaultEmpty() {
        assertFalse(rootNode.getDifferentialElement().isPresent());
        assertFalse(rootNode.getBaseElement().isPresent());
    }

    // -----------------------------------------------------------------------
    //  getTree() returns the tree supplied at construction
    // -----------------------------------------------------------------------
    @Test
    public void testGetTree_ReturnsSuppliedTree() {
        assertSame(mockTree, rootNode.getTree());
    }

    // -----------------------------------------------------------------------
    //  getLocalName() returns the name supplied at construction
    // -----------------------------------------------------------------------
    @Test
    public void testGetLocalName() {
        assertEquals("root", rootNode.getLocalName());
    }

    // -----------------------------------------------------------------------
    //  getSliceName() returns the Optional set via builder
    // -----------------------------------------------------------------------
    @Test
    public void testGetSliceName() {
        assertFalse(rootNode.getSliceName().isPresent());
        assertEquals(Optional.of("sliceName"), sliceNode.getSliceName());
    }

    // -----------------------------------------------------------------------
    //  getBaseRelationship() returns the enum value supplied at construction
    // -----------------------------------------------------------------------
    @Test
    public void testGetBaseRelationship() {
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());
    }
}
