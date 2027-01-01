package de.fhlintstone.fhir.elements;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;

/**
 * Tests for {@link ElementTreeNode}.
 *
 * <p>{@code ElementTreeNode} is final and is created through the generated Lombok builder, therefore real
 * instances are always used. The two library interfaces it depends on ({@link IElementTree} and
 * {@link IElementDefinitionAccessor}) have no implementation or factory in the available API and are only
 * used as passive data carriers, so they are created with Mockito.</p>
 */
public class ElementTreeNodeTest {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IElementDefinitionAccessor mockSnapshot(final String id) {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getId()).thenReturn(Optional.ofNullable(id));
        return accessor;
    }

    private static ElementTreeNode newNode(final IElementTree tree,
                                           final IElementDefinitionAccessor snapshot,
                                           final String localName) {
        return ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName(localName)
                .build();
    }

    private static ElementTreeNode node(final String id, final String localName) {
        return newNode(Mockito.mock(IElementTree.class), mockSnapshot(id), localName);
    }

    private static ElementTreeNode slice(final String id, final String localName, final String sliceName) {
        return ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(mockSnapshot(id))
                .withLocalName(localName)
                .withSliceName(Optional.of(sliceName))
                .build();
    }

    // ------------------------------------------------------------------
    // builder / getters
    // ------------------------------------------------------------------

    @Test
    public void gettersReturnTheValuesProvidedByTheBuilder() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = mockSnapshot("Patient.name");
        final IElementDefinitionAccessor differential = mockSnapshot("Patient.name.given");
        final IElementDefinitionAccessor base = mockSnapshot("HumanName.given");
        final ElementTreeNode parent = node("Patient", "Patient");

        final ElementTreeNode node = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withSliceName(Optional.of("given"))
                .withDifferentialElement(Optional.of(differential))
                .withBaseElement(Optional.of(base))
                .withBaseRelationship(ElementBaseRelationship.CHANGED)
                .withParent(Optional.of(parent))
                .build();

        assertSame(tree, node.getTree());
        assertSame(snapshot, node.getSnapshotElement());
        assertEquals("name", node.getLocalName());
        assertEquals(Optional.of("given"), node.getSliceName());
        assertEquals(Optional.of(differential), node.getDifferentialElement());
        assertEquals(Optional.of(base), node.getBaseElement());
        assertEquals(ElementBaseRelationship.CHANGED, node.getBaseRelationship());
        assertEquals(Optional.of(parent), node.getParent());
    }

    @Test
    public void optionalPropertiesDefaultToEmptyAndRelationshipDefaultsToNull() {
        final ElementTreeNode node = node("Patient.birthDate", "birthDate");

        assertEquals(Optional.empty(), node.getSliceName());
        assertEquals(Optional.empty(), node.getDifferentialElement());
        assertEquals(Optional.empty(), node.getBaseElement());
        assertEquals(Optional.empty(), node.getParent());
        assertNull(node.getBaseRelationship());

        assertFalse(node.hasChildren());
        assertFalse(node.hasSlices());
        assertTrue(node.getChildren().isEmpty());
        assertTrue(node.getSlices().isEmpty());
        assertEquals(Optional.empty(), node.getChild("birthDate"));
        assertEquals(Optional.empty(), node.getSlice(""));
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void getIdReturnsTheIdOfTheSnapshotElement() {
        final ElementTreeNode node = node("Patient.name", "name");

        assertEquals("Patient.name", node.getId());
    }

    @Test
    public void getIdIsMemoizedAndDoesNotReReadTheSnapshotElement() {
        final IElementDefinitionAccessor snapshot = mockSnapshot("Patient.first");
        final ElementTreeNode node = newNode(Mockito.mock(IElementTree.class), snapshot, "first");

        assertEquals("Patient.first", node.getId());

        Mockito.when(snapshot.getId()).thenReturn(Optional.of("Patient.second"));

        assertEquals("Patient.first", node.getId());
        Mockito.verify(snapshot, Mockito.times(1)).getId();
    }

    @Test
    public void getIdThrowsIllegalStateExceptionWhenTheSnapshotElementHasNoId() {
        final ElementTreeNode node = node(null, "name");

        final IllegalStateException exception = assertThrows(IllegalStateException.class, node::getId);

        assertEquals("Element.id is missing", exception.getMessage());
    }

    @Test
    public void getIdDoesNotMemoizeFailuresAndIsEvaluatedAgain() {
        final IElementDefinitionAccessor snapshot = mockSnapshot(null);
        final ElementTreeNode node = newNode(Mockito.mock(IElementTree.class), snapshot, "name");

        assertThrows(IllegalStateException.class, node::getId);
        assertThrows(IllegalStateException.class, node::getId);

        Mockito.when(snapshot.getId()).thenReturn(Optional.of("Patient.recovered"));

        assertEquals("Patient.recovered", node.getId());
        Mockito.verify(snapshot, Mockito.times(3)).getId();
    }

    // ------------------------------------------------------------------
    // children
    // ------------------------------------------------------------------

    @Test
    public void hasChildrenAndGetChildrenReflectAddedChildrenInInsertionOrder() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode name = node("Patient.name", "name");
        final ElementTreeNode gender = node("Patient.gender", "gender");

        assertFalse(node.hasChildren());

        node.addChild(name);
        assertTrue(node.hasChildren());

        node.addChild(gender);

        assertTrue(node.hasChildren());
        assertThat(node.getChildren(), contains(name, gender));
        assertEquals(2, node.getChildren().size());
    }

    @Test
    public void getChildrenServesTheCachedListUntilAChildIsAdded() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ImmutableList<IElementTreeNode> before = node.getChildren();

        assertSame(before, node.getChildren());

        node.addChild(node("Patient.name", "name"));

        assertNotSame(before, node.getChildren());
        assertEquals(1, node.getChildren().size());
    }

    @Test
    public void getChildrenReturnsAnImmutableList() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addChild(node("Patient.name", "name"));

        final ImmutableList<IElementTreeNode> children = node.getChildren();

        assertThrows(UnsupportedOperationException.class,
                () -> children.add(node("Patient.gender", "gender")));
    }

    @Test
    public void getChildReturnsTheFirstChildMatchingTheLocalName() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode first = node("Patient.name", "name");
        node.addChild(first);
        node.addChild(node("Patient.name.family", "name"));
        node.addChild(node("Patient.gender", "gender"));

        assertSame(first, node.getChild("name").orElse(null));
        assertEquals("gender", node.getChild("gender").get().getLocalName());
    }

    @Test
    public void getChildReturnsEmptyWhenNoChildMatches() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addChild(node("Patient.name", "name"));

        assertFalse(node.getChild("gender").isPresent());
        assertFalse(node.getChild("").isPresent());
    }

    @Test
    public void childLookupIsInvalidatedWhenAChildWithTheSameLocalNameIsAdded() {
        final ElementTreeNode node = node("Patient", "Patient");
        assertFalse(node.getChild("name").isPresent());

        final ElementTreeNode child = node("Patient.name", "name");
        node.addChild(child);

        assertSame(child, node.getChild("name").orElse(null));
    }

    // ------------------------------------------------------------------
    // slices
    // ------------------------------------------------------------------

    @Test
    public void hasSlicesAndGetSlicesReflectAddedSlicesInInsertionOrder() {
        final ElementTreeNode node = node("Patient.name", "name");
        final ElementTreeNode given = slice("Patient.name.given", "name", "given");
        final ElementTreeNode family = slice("Patient.name.family", "name", "family");

        assertFalse(node.hasSlices());

        node.addSlice(given);
        assertTrue(node.hasSlices());

        node.addSlice(family);

        assertTrue(node.hasSlices());
        assertThat(node.getSlices(), contains(given, family));
        assertEquals(2, node.getSlices().size());
    }

    @Test
    public void getSlicesReturnsAnImmutableList() {
        final ElementTreeNode node = node("Patient.name", "name");
        node.addSlice(slice("Patient.name.given", "name", "given"));

        final ImmutableList<IElementTreeNode> slices = node.getSlices();

        assertThrows(UnsupportedOperationException.class,
                () -> slices.add(node("Patient.name.family", "name")));
    }

    @Test
    public void getSliceReturnsTheFirstSliceWithTheGivenName() {
        final ElementTreeNode node = node("Patient.name", "name");
        final ElementTreeNode given = slice("Patient.name.given", "name", "given");
        node.addSlice(given);
        node.addSlice(slice("Patient.name.family", "name", "family"));

        assertSame(given, node.getSlice("given").orElse(null));
        assertEquals("family", node.getSlice("family").get().getLocalName());
    }

    @Test
    public void getSliceReturnsEmptyForUnknownNames() {
        final ElementTreeNode node = node("Patient.name", "name");
        node.addSlice(slice("Patient.name.given", "name", "given"));

        assertFalse(node.getSlice("middle").isPresent());
        // nodes added as slices always carry a slice name, therefore the empty name never matches
        assertFalse(node.getSlice("").isPresent());
    }

    @Test
    public void sliceLookupIsInvalidatedWhenASliceWithTheSameNameIsAdded() {
        final ElementTreeNode node = node("Patient.name", "name");
        assertFalse(node.getSlice("given").isPresent());

        final ElementTreeNode given = slice("Patient.name.given", "name", "given");
        node.addSlice(given);

        assertSame(given, node.getSlice("given").orElse(null));
    }

    @Test
    public void addSliceRejectsNodesWithoutSliceName() {
        final ElementTreeNode node = node("Patient.name", "name");
        final ElementTreeNode unnamed = node("Patient.name.given", "name");

        final IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> node.addSlice(unnamed));

        assertEquals("Nodes added as slice must have a slice name set", exception.getMessage());
        assertFalse(node.hasSlices());
        assertTrue(node.getSlices().isEmpty());
    }

    // ------------------------------------------------------------------
    // children / slices are independent
    // ------------------------------------------------------------------

    @Test
    public void childrenAndSlicesAreTrackedIndependently() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode slice = slice("Patient.name", "name", "name");
        node.addSlice(slice);

        assertTrue(node.hasSlices());
        assertFalse(node.hasChildren());
        assertTrue(node.getChildren().isEmpty());

        final ElementTreeNode child = node("Patient.gender", "gender");
        node.addChild(child);

        assertTrue(node.hasChildren());
        assertSame(child, node.getChildren().get(0));
        assertThat(node.getSlices(), contains(slice));
    }

    @Test
    public void addChildNeverRegistersTheNodeAsSlice() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode named = slice("Patient.name", "name", "given");

        node.addChild(named);

        assertTrue(node.hasChildren());
        assertFalse(node.hasSlices());
        assertTrue(node.getSlices().isEmpty());
        assertEquals(Optional.of("given"), node.getChildren().get(0).getSliceName());
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringDescribesSnapshotElementLocalNameAndSliceName() {
        final IElementDefinitionAccessor snapshot = mockSnapshot("Patient.name");
        final ElementTreeNode node = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withSliceName(Optional.of("given"))
                .build();

        assertEquals("ElementTreeNode [snapshotElement=" + snapshot + ", localName=name, sliceName=Optional[given]]",
                node.toString());
    }

    @Test
    public void toStringWithoutSliceNameRendersAnEmptyOptional() {
        final IElementDefinitionAccessor snapshot = mockSnapshot("Patient.gender");
        final ElementTreeNode node = newNode(Mockito.mock(IElementTree.class), snapshot, "gender");

        assertEquals("ElementTreeNode [snapshotElement=" + snapshot + ", localName=gender, sliceName=Optional.empty]]",
                node.toString());
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void equalNodesShareTreeSnapshotElementAndLocalName() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = mockSnapshot("Patient.name");

        final ElementTreeNode one = newNode(tree, snapshot, "name");
        final ElementTreeNode another = newNode(tree, snapshot, "name");

        assertEquals(one, another);
        assertEquals(another, one);
        assertEquals(one.hashCode(), another.hashCode());

        final ElementTreeNode otherLocalName = newNode(tree, snapshot, "given");
        assertNotEquals(one, otherLocalName);

        final ElementTreeNode otherSnapshot =
                newNode(tree, mockSnapshot("Patient.name.family"), "name");
        assertNotEquals(one, otherSnapshot);

        final ElementTreeNode otherTree =
                newNode(Mockito.mock(IElementTree.class), snapshot, "name");
        assertNotEquals(one, otherTree);
    }

    @Test
    public void equalsTakesChildNodesIntoAccount() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor childSnapshot = mockSnapshot("Patient.name");

        final ElementTreeNode one = newNode(tree, mockSnapshot("Patient"), "Patient");
        final ElementTreeNode another = newNode(tree, mockSnapshot("Patient"), "Patient");

        assertEquals(one, another);

        one.addChild(newNode(tree, childSnapshot, "name"));
        assertNotEquals(one, another);

        another.addChild(newNode(tree, childSnapshot, "name"));
        assertEquals(one, another);
        assertEquals(one.hashCode(), another.hashCode());
    }

    @Test
    public void equalityIgnoresTheInternalCaches() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = mockSnapshot("Patient.name");

        final ElementTreeNode one = newNode(tree, snapshot, "name");
        final ElementTreeNode another = newNode(tree, snapshot, "name");

        // populate every cache of one instance only
        one.addChild(node("Patient.name", "name"));
        one.addSlice(slice("Patient.name.given", "name", "given"));
        one.getChild("name");
        one.getSlice("given");
        one.getId();

        assertEquals(one, another);
        assertEquals(one.hashCode(), another.hashCode());
    }
}
