package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ElementTreeNode}.
 */
public class ElementTreeNodeTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    private static IElementDefinitionAccessor element(final String id) {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getId()).thenReturn(Optional.ofNullable(id));
        return accessor;
    }

    private static ElementTreeNode.Builder builder(final IElementTree tree,
                                                   final IElementDefinitionAccessor snapshotElement,
                                                   final String localName) {
        return ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshotElement)
                .withLocalName(localName)
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED);
    }

    private static ElementTreeNode node(final String localName, final String id) {
        return builder(Mockito.mock(IElementTree.class), element(id), localName).build();
    }

    private static ElementTreeNode slice(final String sliceName, final String id) {
        return builder(Mockito.mock(IElementTree.class), element(id), "element")
                .withSliceName(Optional.of(sliceName))
                .build();
    }

    /* ------------------------------------------------------------------ */
    /* builder defaults + simple getters                                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void testBuilderDefaults() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshotElement = element("StructureDefinition.url");

        final ElementTreeNode node = builder(tree, snapshotElement, "url")
                .build();

        assertSame(tree, node.getTree());
        assertSame(snapshotElement, node.getSnapshotElement());
        assertEquals("url", node.getLocalName());
        assertEquals(ElementBaseRelationship.UNCHANGED, node.getBaseRelationship());
        assertEquals(Optional.empty(), node.getSliceName());
        assertEquals(Optional.empty(), node.getDifferentialElement());
        assertEquals(Optional.empty(), node.getBaseElement());
        assertEquals(Optional.empty(), node.getParent());

        assertFalse(node.hasChildren());
        assertFalse(node.hasSlices());
        assertTrue(node.getChildren().isEmpty());
        assertTrue(node.getSlices().isEmpty());
        assertThat(node.getChild("anything"), is(Optional.empty()));
        assertThat(node.getSlice("anything"), is(Optional.empty()));
    }

    @Test
    public void testAllPropertiesSet() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshotElement = element("fsh.Structure.element");
        final IElementDefinitionAccessor differentialElement = element("fsh.Structure.differential");
        final IElementDefinitionAccessor baseElement = element("fsh.Structure.base");
        final ElementTreeNode parent = node("parent", "parent.id");

        final ElementTreeNode node = builder(tree, snapshotElement, "element")
                .withSliceName(Optional.of("mySlice"))
                .withDifferentialElement(Optional.of(differentialElement))
                .withBaseElement(Optional.of(baseElement))
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .withParent(Optional.of(parent))
                .build();

        assertSame(tree, node.getTree());
        assertSame(snapshotElement, node.getSnapshotElement());
        assertEquals("element", node.getLocalName());
        assertEquals(Optional.of("mySlice"), node.getSliceName());
        assertEquals(Optional.of(differentialElement), node.getDifferentialElement());
        assertEquals(Optional.of(baseElement), node.getBaseElement());
        assertEquals(ElementBaseRelationship.ADDED, node.getBaseRelationship());
        assertEquals(Optional.of(parent), node.getParent());
    }

    /* ------------------------------------------------------------------ */
    /* getId                                                              */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetId() {
        final IElementDefinitionAccessor snapshotElement = element("Patient.name");
        final ElementTreeNode node = builder(Mockito.mock(IElementTree.class), snapshotElement, "name").build();

        assertEquals("Patient.name", node.getId());
    }

    @Test
    public void testGetIdIsMemoized() {
        final IElementDefinitionAccessor snapshotElement = element("Patient.birthDate");
        final ElementTreeNode node = builder(Mockito.mock(IElementTree.class), snapshotElement, "birthDate").build();

        assertEquals("Patient.birthDate", node.getId());
        assertEquals("Patient.birthDate", node.getId());
        assertEquals("Patient.birthDate", node.getId());

        Mockito.verify(snapshotElement, Mockito.times(1)).getId();
    }

    @Test
    public void testGetIdThrowsIfSnapshotElementIdIsMissing() {
        final ElementTreeNode node = builder(Mockito.mock(IElementTree.class), element(null), "broken").build();

        assertThrows(IllegalStateException.class, node::getId);
        // the failed computation is not memoized, therefore it fails again
        assertThrows(IllegalStateException.class, node::getId);
    }

    /* ------------------------------------------------------------------ */
    /* children                                                           */
    /* ------------------------------------------------------------------ */

    @Test
    public void testChildrenInInsertionOrder() {
        final ElementTreeNode node = node("root", "root.id");
        final IElementTreeNode first = node("first", "first.id");
        final IElementTreeNode second = node("second", "second.id");

        node.addChild(first);
        node.addChild(second);

        assertTrue(node.hasChildren());

        final ImmutableList<IElementTreeNode> children = node.getChildren();
        assertEquals(2, children.size());
        assertSame(first, children.get(0));
        assertSame(second, children.get(1));

        // repeated access delivers the very same cached list
        assertSame(children, node.getChildren());
    }

    @Test
    public void testGetChildrenIsImmutable() {
        final ElementTreeNode node = node("root", "root.id");
        node.addChild(node("child", "child.id"));

        final ImmutableList<IElementTreeNode> children = node.getChildren();

        assertThrows(UnsupportedOperationException.class,
                () -> children.add(node("another", "another.id")));
    }

    @Test
    public void testGetChildrenReflectsLaterAdditions() {
        final ElementTreeNode node = node("root", "root.id");

        final ImmutableList<IElementTreeNode> before = node.getChildren();
        assertTrue(before.isEmpty());

        final IElementTreeNode child = node("child", "child.id");
        node.addChild(child);

        final ImmutableList<IElementTreeNode> after = node.getChildren();
        assertNotSame(before, after);
        assertEquals(1, after.size());
        assertSame(child, after.get(0));
        assertTrue(node.hasChildren());
    }

    @Test
    public void testGetChildFound() {
        final ElementTreeNode node = node("root", "root.id");
        final IElementTreeNode child = node("alpha", "alpha.id");

        // negative lookup first, to prove the cache is invalidated on addChild
        assertThat(node.getChild("alpha"), is(Optional.empty()));

        node.addChild(child);

        final Optional<IElementTreeNode> found = node.getChild("alpha");
        assertTrue(found.isPresent());
        assertSame(child, found.get());
        assertTrue(found.get().getChild("alpha").isPresent());
    }

    @Test
    public void testGetChildReturnsFirstMatchOnDuplicateLocalNames() {
        final ElementTreeNode node = node("root", "root.id");
        final IElementTreeNode first = node("duplicate", "first.id");
        final IElementTreeNode second = node("duplicate", "second.id");

        node.addChild(first);
        node.addChild(second);

        final Optional<IElementTreeNode> found = node.getChild("duplicate");
        assertTrue(found.isPresent());
        assertSame(first, found.get());
        assertEquals(2, node.getChildren().size());
    }

    @Test
    public void testGetChildUnknownLocalNameIsEmpty() {
        final ElementTreeNode node = node("root", "root.id");
        node.addChild(node("known", "known.id"));

        assertThat(node.getChild("unknown"), is(Optional.empty()));
        assertThat(node.getChild(""), is(Optional.empty()));
    }

    /* ------------------------------------------------------------------ */
    /* slices                                                             */
    /* ------------------------------------------------------------------ */

    @Test
    public void testSlicesInInsertionOrder() {
        final ElementTreeNode node = node("root", "root.id");
        final IElementTreeNode first = slice("s1", "root.slice.1");
        final IElementTreeNode second = slice("s2", "root.slice.2");

        assertFalse(node.hasSlices());

        node.addSlice(first);
        node.addSlice(second);

        assertTrue(node.hasSlices());

        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertEquals(2, slices.size());
        assertSame(first, slices.get(0));
        assertSame(second, slices.get(1));
        assertSame(slices, node.getSlices());

        assertFalse(node.hasChildren());
        assertTrue(node.getChildren().isEmpty());
    }

    @Test
    public void testGetSliceFound() {
        final ElementTreeNode node = node("root", "root.id");
        final IElementTreeNode wanted = slice("system", "root.slice.system");

        // negative lookup first, to prove the cache is invalidated on addSlice
        assertThat(node.getSlice("system"), is(Optional.empty()));

        node.addSlice(wanted);

        final Optional<IElementTreeNode> found = node.getSlice("system");
        assertTrue(found.isPresent());
        assertSame(wanted, found.get());
        assertEquals(Optional.of("system"), found.get().getSliceName());
    }

    @Test
    public void testGetSliceReturnsFirstMatchOnDuplicateSliceNames() {
        final ElementTreeNode node = node("root", "root.id");
        final IElementTreeNode first = slice("dup", "first.id");
        final IElementTreeNode second = slice("dup", "second.id");

        node.addSlice(first);
        node.addSlice(second);

        final Optional<IElementTreeNode> found = node.getSlice("dup");
        assertTrue(found.isPresent());
        assertSame(first, found.get());
        assertEquals(2, node.getSlices().size());
    }

    @Test
    public void testGetSliceUnknownNameIsEmpty() {
        final ElementTreeNode node = node("root", "root.id");
        node.addSlice(slice("known", "known.id"));

        assertThat(node.getSlice("unknown"), is(Optional.empty()));
    }

    @Test
    public void testAddSliceRequiresSliceName() {
        final ElementTreeNode node = node("root", "root.id");
        final IElementTreeNode withoutSliceName = node("plain", "plain.id");

        assertThrows(IllegalArgumentException.class, () -> node.addSlice(withoutSliceName));

        assertFalse(node.hasSlices());
        assertTrue(node.getSlices().isEmpty());
        assertThat(node.getSlice(""), is(Optional.empty()));
    }

    @Test
    public void testGetSlicesIsImmutable() {
        final ElementTreeNode node = node("root", "root.id");
        node.addSlice(slice("s", "root.slice.s"));

        final ImmutableList<IElementTreeNode> slices = node.getSlices();

        assertThrows(UnsupportedOperationException.class,
                () -> slices.add(slice("other", "other.id")));
    }

    @Test
    public void testGetSlicesReflectsLaterAdditions() {
        final ElementTreeNode node = node("root", "root.id");

        final ImmutableList<IElementTreeNode> before = node.getSlices();
        assertTrue(before.isEmpty());

        final IElementTreeNode added = slice("late", "root.slice.late");
        node.addSlice(added);

        final ImmutableList<IElementTreeNode> after = node.getSlices();
        assertNotSame(before, after);
        assertEquals(1, after.size());
        assertSame(added, after.get(0));
    }

    /* ------------------------------------------------------------------ */
    /* toString                                                           */
    /* ------------------------------------------------------------------ */

    @Test
    public void testToString() {
        final IElementDefinitionAccessor snapshotElement = element("Patient.identifier.use");
        final ElementTreeNode node = builder(Mockito.mock(IElementTree.class), snapshotElement, "use")
                .withSliceName(Optional.of("system"))
                .build();

        final String representation = node.toString();

        assertThat(representation, containsString("ElementTreeNode ["));
        assertThat(representation, containsString("snapshotElement=" + snapshotElement));
        assertThat(representation, containsString("localName=use"));
        assertThat(representation, containsString("sliceName=Optional[system]"));
    }

    @Test
    public void testToStringWithoutSliceName() {
        final ElementTreeNode node = node("local", "local.id");

        assertThat(node.toString(), containsString("localName=local"));
        assertThat(node.toString(), containsString("sliceName=Optional.empty"));
    }

    /* ------------------------------------------------------------------ */
    /* equals / hashCode                                                  */
    /* ------------------------------------------------------------------ */

    @Test
    public void testEqualsReflexiveAndConsistent() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshotElement = element("Structure.url");

        final ElementTreeNode left = builder(tree, snapshotElement, "url").build();
        final ElementTreeNode right = builder(tree, snapshotElement, "url").build();

        assertEquals(left, left);
        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void testNotEqualsOnDifferentProperties() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshotElement = element("Structure.url");
        final ElementTreeNode reference = builder(tree, snapshotElement, "url").build();

        assertNotEquals(reference, builder(tree, snapshotElement, "other").build());
        assertNotEquals(reference, builder(Mockito.mock(IElementTree.class), snapshotElement, "url").build());
        assertNotEquals(reference, builder(tree, element("other.id"), "url").build());
        assertNotEquals(reference, builder(tree, snapshotElement, "url")
                .withSliceName(Optional.of("slice")).build());
        assertNotEquals(reference, builder(tree, snapshotElement, "url")
                .withBaseRelationship(ElementBaseRelationship.CHANGED).build());
        assertNotEquals(reference, builder(tree, snapshotElement, "url")
                .withDifferentialElement(Optional.of(element("diff"))).build());
        assertNotEquals(reference, builder(tree, snapshotElement, "url")
                .withBaseElement(Optional.of(element("base"))).build());
        assertNotEquals(reference, builder(tree, snapshotElement, "url")
                .withParent(Optional.of(node("parent", "parent.id"))).build());
    }

    @Test
    public void testNotEqualsAfterAddingChildOrSlice() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshotElement = element("Structure.url");

        final ElementTreeNode left = builder(tree, snapshotElement, "url").build();
        final ElementTreeNode right = builder(tree, snapshotElement, "url").build();

        assertEquals(left, right);

        left.addChild(node("child", "child.id"));

        assertNotEquals(left, right);
        assertThat(right, is(not(left)));
        assertEquals(right, right);

        // restoring the state makes them equal again
        final ElementTreeNode freshLeft = builder(tree, snapshotElement, "url").build();
        final ElementTreeNode freshRight = builder(tree, snapshotElement, "url").build();
        assertEquals(freshLeft, freshRight);

        freshLeft.addSlice(slice("slice", "slice.id"));
        assertNotEquals(freshLeft, freshRight);
    }
}
