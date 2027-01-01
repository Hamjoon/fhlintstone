
package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link ElementTreeNode}.
 */
public class ElementTreeNodeTest {

    // ---------------------------------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------------------------------

    private static IElementDefinitionAccessor element(final String id) {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getId()).thenReturn(Optional.ofNullable(id));
        return accessor;
    }

    private static IElementDefinitionAccessor elementWithoutId() {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getId()).thenReturn(Optional.empty());
        return accessor;
    }

    private static ElementTreeNode node(final IElementDefinitionAccessor snapshotElement, final String localName) {
        return ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(snapshotElement)
                .withLocalName(localName)
                .build();
    }

    private static ElementTreeNode node(final String id, final String localName) {
        return node(element(id), localName);
    }

    private static ElementTreeNode nodeWithTree(final IElementTree tree,
                                                final IElementDefinitionAccessor snapshotElement,
                                                final String localName) {
        return ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshotElement)
                .withLocalName(localName)
                .build();
    }

    private static ElementTreeNode slice(final String id, final String localName, final String sliceName) {
        return ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(element(id))
                .withLocalName(localName)
                .withSliceName(Optional.ofNullable(sliceName))
                .build();
    }

    // ---------------------------------------------------------------------------------------------
    // builder + simple getters
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getTreeReturnsConfiguredTree() {
        final IElementTree tree = Mockito.mock(IElementTree.class);

        final ElementTreeNode node = nodeWithTree(tree, element("Patient"), "Patient");

        assertThat(node.getTree(), sameInstance(tree));
    }

    @Test
    public void getSnapshotElementReturnsConfiguredElement() {
        final IElementDefinitionAccessor snapshot = element("Patient.name");

        final ElementTreeNode node = node(snapshot, "name");

        assertThat(node.getSnapshotElement(), sameInstance(snapshot));
    }

    @Test
    public void getLocalNameReturnsConfiguredValue() {
        final ElementTreeNode node = node("Patient.name", "name");

        assertThat(node.getLocalName(), is("name"));
    }

    @Test
    public void getSliceNameIsEmptyByDefault() {
        final ElementTreeNode node = node("Patient.name", "name");

        assertEquals(Optional.empty(), node.getSliceName());
        assertFalse(node.getSliceName().isPresent());
    }

    @Test
    public void getSliceNameReturnsConfiguredValue() {
        final ElementTreeNode node = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(element("Patient.name.core"))
                .withLocalName("name")
                .withSliceName(Optional.of("core"))
                .build();

        assertEquals(Optional.of("core"), node.getSliceName());
    }

    @Test
    public void getDifferentialElementIsEmptyByDefault() {
        final ElementTreeNode node = node("Patient.name", "name");

        assertEquals(Optional.empty(), node.getDifferentialElement());
    }

    @Test
    public void getDifferentialElementReturnsConfiguredValue() {
        final IElementDefinitionAccessor differential = element("Patient.name");
        final ElementTreeNode node = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(element("Patient.name"))
                .withLocalName("name")
                .withDifferentialElement(Optional.of(differential))
                .build();

        assertThat(node.getDifferentialElement(), is(Optional.of(differential)));
    }

    @Test
    public void getBaseElementIsEmptyByDefault() {
        final ElementTreeNode node = node("Patient.name", "name");

        assertEquals(Optional.empty(), node.getBaseElement());
    }

    @Test
    public void getBaseElementReturnsConfiguredValue() {
        final IElementDefinitionAccessor base = element("Patient.name");
        final ElementTreeNode node = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(element("Patient.name"))
                .withLocalName("name")
                .withBaseElement(Optional.of(base))
                .build();

        assertThat(node.getBaseElement(), is(Optional.of(base)));
    }

    @Test
    public void getBaseRelationshipReturnsConfiguredValue() {
        final ElementTreeNode node = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(element("Patient.name"))
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.CHANGED)
                .build();

        assertThat(node.getBaseRelationship(), is(ElementBaseRelationship.CHANGED));
    }

    @Test
    public void getBaseRelationshipIsNullWhenNotConfigured() {
        final ElementTreeNode node = node("Patient.name", "name");

        assertNull(node.getBaseRelationship());
        assertThat(node.getBaseRelationship(), nullValue());
    }

    @Test
    public void getParentIsEmptyByDefault() {
        final ElementTreeNode node = node("Patient.name", "name");

        assertEquals(Optional.empty(), node.getParent());
    }

    @Test
    public void getParentReturnsConfiguredParent() {
        final ElementTreeNode parent = node("Patient", "Patient");
        final ElementTreeNode child = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(element("Patient.name"))
                .withLocalName("name")
                .withParent(Optional.of(parent))
                .build();

        assertThat(child.getParent(), is(Optional.of(parent)));
        assertThat(child.getParent().get(), sameInstance(parent));
    }

    // ---------------------------------------------------------------------------------------------
    // getId()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getIdReturnsIdOfSnapshotElement() {
        final ElementTreeNode node = node("Patient.name.family", "family");

        assertThat(node.getId(), is("Patient.name.family"));
    }

    @Test
    public void getIdIsEvaluatedLazilyAndMemoized() {
        final IElementDefinitionAccessor snapshot = element("Patient.name.family");
        final ElementTreeNode node = node(snapshot, "family");

        assertThat(node.getId(), is("Patient.name.family"));
        assertThat(node.getId(), is("Patient.name.family"));
        assertThat(node.getId(), is("Patient.name.family"));

        verify(snapshot, times(1)).getId();
    }

    @Test
    public void getIdThrowsIllegalStateWhenSnapshotIdIsMissing() {
        final ElementTreeNode node = node(elementWithoutId(), "family");

        try {
            node.getId();
            fail("Expected an IllegalStateException when Element.id is missing");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), is("Element.id is missing"));
        }
    }

    @Test
    public void getIdFailsAgainOnEveryCallWhenSnapshotIdIsMissing() {
        final IElementDefinitionAccessor snapshot = elementWithoutId();
        final ElementTreeNode node = node(snapshot, "family");

        // construction and unrelated getters must not touch the id supplier
        assertThat(node.getLocalName(), is("family"));
        verify(snapshot, times(0)).getId();

        for (int i = 0; i < 2; i++) {
            try {
                node.getId();
                fail("Expected an IllegalStateException on invocation " + (i + 1));
            } catch (final IllegalStateException e) {
                assertThat(e.getMessage(), is("Element.id is missing"));
            }
        }

        // the failing supplier is not memoized
        verify(snapshot, times(2)).getId();
    }

    // ---------------------------------------------------------------------------------------------
    // children
    // ---------------------------------------------------------------------------------------------

    @Test
    public void nodeHasNoChildrenByDefault() {
        final ElementTreeNode node = node("Patient", "Patient");

        assertFalse(node.hasChildren());
        assertTrue(node.getChildren().isEmpty());
        assertThat(node.getChildren(), hasSize(0));
        assertThat(node.getChildren(), instanceOf(ImmutableList.class));
    }

    @Test
    public void getChildrenReturnsCachedImmutableList() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addChild(node("Patient.name", "name"));

        final ImmutableList<IElementTreeNode> first = node.getChildren();
        final ImmutableList<IElementTreeNode> second = node.getChildren();

        assertThat(first, sameInstance(second));
    }

    @Test
    public void getChildrenReturnsAddedChildrenInInsertionOrder() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode name = node("Patient.name", "name");
        final ElementTreeNode gender = node("Patient.gender", "gender");

        node.addChild(name);
        node.addChild(gender);

        assertTrue(node.hasChildren());
        assertThat(node.getChildren(), hasSize(2));
        assertThat(node.getChildren().get(0), sameInstance(name));
        assertThat(node.getChildren().get(1), sameInstance(gender));
    }

    @Test
    public void addChildRegistersTheSameNodeTwice() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode duplicate = node("Patient.name", "name");

        node.addChild(duplicate);
        node.addChild(duplicate);

        assertThat(node.getChildren(), hasSize(2));
    }

    @Test
    public void addChildInvalidatesCachedChildrenAndChildLookup() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ImmutableList<IElementTreeNode> before = node.getChildren();
        assertEquals(Optional.empty(), node.getChild("name"));

        final ElementTreeNode child = node("Patient.name", "name");
        node.addChild(child);

        // previously handed out list is a snapshot and stays untouched
        assertTrue(before.isEmpty());
        assertTrue(node.hasChildren());
        assertThat(node.getChildren(), hasSize(1));
        assertThat(node.getChildren(), not(sameInstance(before)));
        assertThat(node.getChild("name").get(), sameInstance(child));
    }

    @Test
    public void childrenListIsImmutable() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addChild(node("Patient.name", "name"));

        try {
            node.getChildren().add(node);
            fail("Expected an UnsupportedOperationException for an immutable children list");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void getChildReturnsMatchingChild() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode child = node("Patient.name", "name");
        node.addChild(child);

        final Optional<IElementTreeNode> found = node.getChild("name");

        assertTrue(found.isPresent());
        assertThat(found.get(), sameInstance(child));
    }

    @Test
    public void getChildReturnsEmptyOptionalForUnknownLocalName() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addChild(node("Patient.name", "name"));

        assertEquals(Optional.empty(), node.getChild("birthDate"));
    }

    @Test
    public void getChildReturnsFirstMatchForDuplicateLocalNames() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode first = node("Patient.name.first", "name");
        final ElementTreeNode second = node("Patient.name.second", "name");
        node.addChild(first);
        node.addChild(second);

        assertThat(node.getChild("name").get(), sameInstance(first));
    }

    @Test
    public void getChildSupportsEmptyLocalName() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode anonymous = node("Patient.", "");
        node.addChild(anonymous);

        assertThat(node.getChild("").get(), sameInstance(anonymous));
    }

    @Test
    public void getChildDoesNotSearchInSlices() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addSlice(slice("Patient.name.core", "name", "core"));

        assertFalse(node.hasChildren());
        assertEquals(Optional.empty(), node.getChild("name"));
    }

    // ---------------------------------------------------------------------------------------------
    // slices
    // ---------------------------------------------------------------------------------------------

    @Test
    public void nodeHasNoSlicesByDefault() {
        final ElementTreeNode node = node("Patient", "Patient");

        assertFalse(node.hasSlices());
        assertTrue(node.getSlices().isEmpty());
        assertThat(node.getSlices(), hasSize(0));
        assertThat(node.getSlices(), instanceOf(ImmutableList.class));
    }

    @Test
    public void getSlicesReturnsCachedImmutableList() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addSlice(slice("Patient.name.core", "name", "core"));

        final ImmutableList<IElementTreeNode> first = node.getSlices();
        final ImmutableList<IElementTreeNode> second = node.getSlices();

        assertThat(first, sameInstance(second));
    }

    @Test
    public void getSlicesReturnsAddedSlicesInInsertionOrder() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode core = slice("Patient.name.core", "name", "core");
        final ElementTreeNode secondary = slice("Patient.name.secondary", "name", "secondary");

        node.addSlice(core);
        node.addSlice(secondary);

        assertTrue(node.hasSlices());
        assertThat(node.getSlices(), hasSize(2));
        assertThat(node.getSlices().get(0), sameInstance(core));
        assertThat(node.getSlices().get(1), sameInstance(secondary));
    }

    @Test
    public void slicesAreNotChildren() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addSlice(slice("Patient.name.core", "name", "core"));

        assertFalse(node.hasChildren());
        assertTrue(node.getChildren().isEmpty());
        assertTrue(node.hasSlices());
    }

    @Test
    public void childrenAreNotSlices() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addChild(node("Patient.name", "name"));

        assertTrue(node.hasChildren());
        assertFalse(node.hasSlices());
        assertTrue(node.getSlices().isEmpty());
    }

    @Test
    public void slicesListIsImmutable() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addSlice(slice("Patient.name.core", "name", "core"));

        try {
            node.getSlices().clear();
            fail("Expected an UnsupportedOperationException for an immutable slices list");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void addSliceRejectsNodesWithoutSliceName() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode unnamed = node("Patient.name", "name");

        try {
            node.addSlice(unnamed);
            fail("Expected an IllegalArgumentException for a slice without slice name");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), is("Nodes added as slice must have a slice name set"));
        }

        assertFalse(node.hasSlices());
        assertTrue(node.getSlices().isEmpty());
    }

    @Test
    public void getSliceReturnsMatchingSlice() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode core = slice("Patient.name.core", "name", "core");
        node.addSlice(core);

        final Optional<IElementTreeNode> found = node.getSlice("core");

        assertTrue(found.isPresent());
        assertThat(found.get(), sameInstance(core));
    }

    @Test
    public void getSliceReturnsEmptyOptionalForUnknownName() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addSlice(slice("Patient.name.core", "name", "core"));

        assertEquals(Optional.empty(), node.getSlice("unknown"));
    }

    @Test
    public void getSliceReturnsFirstMatchForDuplicateSliceNames() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ElementTreeNode first = slice("Patient.name.first", "name", "duplicate");
        final ElementTreeNode second = slice("Patient.name.second", "name", "duplicate");
        node.addSlice(first);
        node.addSlice(second);

        assertThat(node.getSlice("duplicate").get(), sameInstance(first));
    }

    @Test
    public void getSliceWithEmptyNameFindsNothing() {
        final ElementTreeNode node = node("Patient", "Patient");
        node.addSlice(slice("Patient.name.core", "name", "core"));

        assertEquals(Optional.empty(), node.getSlice(""));
    }

    @Test
    public void addSliceInvalidatesCachedSlicesAndSliceLookup() {
        final ElementTreeNode node = node("Patient", "Patient");
        final ImmutableList<IElementTreeNode> before = node.getSlices();
        assertEquals(Optional.empty(), node.getSlice("core"));

        final ElementTreeNode core = slice("Patient.name.core", "name", "core");
        node.addSlice(core);

        assertTrue(before.isEmpty());
        assertTrue(node.hasSlices());
        assertThat(node.getSlices(), hasSize(1));
        assertThat(node.getSlices(), not(sameInstance(before)));
        assertThat(node.getSlice("core").get(), sameInstance(core));
    }

    // ---------------------------------------------------------------------------------------------
    // toString(), equals(), hashCode()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void toStringContainsSnapshotElementLocalNameAndEmptySliceName() {
        final IElementDefinitionAccessor snapshot = element("Patient.name");
        final ElementTreeNode node = node(snapshot, "name");

        assertThat(node.toString(),
                is("ElementTreeNode [snapshotElement=" + snapshot + ", localName=name, sliceName=Optional[]]"));
    }

    @Test
    public void toStringContainsSliceNameIfPresent() {
        final IElementDefinitionAccessor snapshot = element("Patient.name.core");
        final ElementTreeNode node = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withSliceName(Optional.of("core"))
                .build();

        assertThat(node.toString(),
                is("ElementTreeNode [snapshotElement=" + snapshot + ", localName=name, sliceName=Optional[core]]"));
    }

    @Test
    public void equalNodesHaveEqualHashCode() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = element("Patient.name");

        final ElementTreeNode one = nodeWithTree(tree, snapshot, "name");
        final ElementTreeNode another = nodeWithTree(tree, snapshot, "name");

        assertEquals(one, another);
        assertEquals(another, one);
        assertEquals(one.hashCode(), another.hashCode());
    }

    @Test
    public void nodesDifferingInStructuralStateAreNotEqual() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = element("Patient.name");
        final ElementTreeNode base = nodeWithTree(tree, snapshot, "name");

        assertNotEquals(base, nodeWithTree(tree, snapshot, "family"));
        assertNotEquals(base, nodeWithTree(Mockito.mock(IElementTree.class), snapshot, "name"));
        assertNotEquals(base, nodeWithTree(tree, element("Patient.name.other"), "name"));

        final ElementTreeNode withSlice = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withSliceName(Optional.of("core"))
                .build();
        assertNotEquals(base, withSlice);

        final ElementTreeNode withChild = nodeWithTree(tree, snapshot, "name");
        withChild.addChild(node("Patient.name.family", "family"));
        assertNotEquals(base, withChild);

        final ElementTreeNode withSliceNode = nodeWithTree(tree, snapshot, "name");
        withSliceNode.addSlice(slice("Patient.name.core", "name", "core"));
        assertNotEquals(base, withSliceNode);
    }

    @Test
    public void equalityIgnoresInternalCaches() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = element("Patient.name");

        final ElementTreeNode left = nodeWithTree(tree, snapshot, "name");
        final ElementTreeNode right = nodeWithTree(tree, snapshot, "name");

        // populate the internal caches of both nodes
        left.getChildren();
        left.getChild("name");
        left.getSlices();
        left.getSlice("core");
        right.getChildren();
        right.getChild("name");
        right.getSlices();
        right.getSlice("core");

        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
    }
}
