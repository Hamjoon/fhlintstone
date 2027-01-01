package de.fhlintstone.fhir.elements;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementTree}.
 *
 * <p>The library exposes no public concrete implementations of
 * {@link IStructureDefinitionAccessor} or {@link IElementTreeNode}, therefore these read only
 * interfaces are supplied by Mockito. {@link ElementTree} itself is always instantiated through
 * its public constructors.
 */
public class ElementTreeTest {

    private IStructureDefinitionAccessor structureDefinition;
    private IStructureDefinitionAccessor baseStructureDefinition;

    @Before
    public void setUp() {
        this.structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        this.baseStructureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
    }

    // ------------------------------------------------------------------ helpers

    private static IElementDefinitionAccessor element(final String path) {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getPath()).thenReturn(Optional.of(path));
        return accessor;
    }

    private static IElementTreeNode treeNode(final String id,
            final IElementDefinitionAccessor snapshotElement,
            final IElementDefinitionAccessor differentialElement) {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        Mockito.when(node.getId()).thenReturn(id);
        Mockito.when(node.getSnapshotElement()).thenReturn(snapshotElement);
        Mockito.when(node.getDifferentialElement()).thenReturn(Optional.ofNullable(differentialElement));
        Mockito.when(node.getChildren()).thenReturn(ImmutableList.of());
        Mockito.when(node.getSlices()).thenReturn(ImmutableList.of());
        return node;
    }

    private static void attachChildren(final IElementTreeNode parent, final IElementTreeNode... children) {
        Mockito.when(parent.getChildren()).thenReturn(ImmutableList.copyOf(Arrays.asList(children)));
    }

    private static void attachSlices(final IElementTreeNode parent, final IElementTreeNode... slices) {
        Mockito.when(parent.getSlices()).thenReturn(ImmutableList.copyOf(Arrays.asList(slices)));
    }

    // ------------------------------------------------------- constructors

    @Test
    public void constructorWithoutBaseKeepsStructureDefinitionAndNoBase() {
        final ElementTree tree = new ElementTree(this.structureDefinition);

        assertSame(this.structureDefinition, tree.getStructureDefinition());
        assertThat(tree.getBaseStructureDefinition(), is(Optional.empty()));
        assertFalse(tree.getBaseStructureDefinition().isPresent());
        assertNull(tree.getRootNode());
    }

    @Test
    public void constructorWithBaseKeepsBothStructureDefinitions() {
        final ElementTree tree = new ElementTree(this.structureDefinition, this.baseStructureDefinition);

        assertSame(this.structureDefinition, tree.getStructureDefinition());
        assertThat(tree.getBaseStructureDefinition(), is(Optional.of(this.baseStructureDefinition)));
        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertSame(this.baseStructureDefinition, tree.getBaseStructureDefinition().get());
        assertNull(tree.getRootNode());
    }

    // ------------------------------------------------------- root node accessors

    @Test
    public void rootNodeIsNullUntilItIsSetAndIsReturnedAfterwards() {
        final ElementTree tree = new ElementTree(this.structureDefinition);
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);

        assertNull(tree.getRootNode());

        tree.setRootNode(root);

        assertSame(root, tree.getRootNode());
    }

    // ------------------------------------------------------- getNode(IElementDefinitionAccessor)

    @Test
    public void getNodeResolvesNodesByTheirSnapshotElement() {
        final IElementDefinitionAccessor patientElement = element("Patient");
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        final IElementTreeNode root = treeNode("Patient", patientElement, null);
        final IElementTreeNode name = treeNode("Patient.name", nameElement, null);
        attachChildren(root, name);

        final ElementTree tree = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        tree.setRootNode(root);

        assertSame(root, tree.getNode(patientElement));
        assertSame(name, tree.getNode(nameElement));
    }

    @Test
    public void getNodeResolvesANodeByItsDifferentialElementAsWell() {
        final IElementDefinitionAccessor snapshotElement = element("Patient.telecom");
        final IElementDefinitionAccessor differentialElement = element("Patient.telecom.use");
        final IElementTreeNode node = treeNode("Patient.telecom", snapshotElement, differentialElement);

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(node);

        assertSame(node, tree.getNode(snapshotElement));
        assertSame(node, tree.getNode(differentialElement));
    }

    @Test
    public void getNodeResolvesSliceNodes() {
        final IElementDefinitionAccessor rootElement = element("Patient.telecom");
        final IElementDefinitionAccessor sliceElement = element("Patient.telecom:mobile");
        final IElementTreeNode root = treeNode("Patient.telecom", rootElement, null);
        final IElementTreeNode slice = treeNode("Patient.telecom:mobile", sliceElement, null);
        attachSlices(root, slice);

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);

        assertSame(root, tree.getNode(rootElement));
        assertSame(slice, tree.getNode(sliceElement));
    }

    @Test
    public void getNodeThrowsIllegalArgumentExceptionForAnUnknownElement() {
        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(treeNode("Patient", element("Patient"), null));

        try {
            tree.getNode(element("Observation.subject"));
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), containsString("Element is not part of the element tree"));
        }
    }

    @Test
    public void getNodeThrowsIllegalArgumentExceptionForANullElement() {
        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(treeNode("Patient", element("Patient"), null));

        try {
            tree.getNode((IElementDefinitionAccessor) null);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), containsString("Element is not part of the element tree"));
        }
    }

    // ------------------------------------------------------- getNode(String)

    @Test
    public void getNodeByIdReturnsTheMatchingNode() {
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);
        final IElementTreeNode name = treeNode("Patient.name", element("Patient.name"), null);
        attachChildren(root, name);

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);

        assertThat(tree.getNode("Patient"), is(Optional.of(root)));
        assertThat(tree.getNode("Patient.name"), is(Optional.of(name)));
    }

    @Test
    public void getNodeByIdReturnsAnEmptyOptionalForAnUnknownId() {
        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(treeNode("Patient", element("Patient"), null));

        assertThat(tree.getNode("Observation.subject"), is(Optional.empty()));
        assertThat(tree.getNode(""), is(Optional.empty()));
    }

    @Test
    public void lookupByIdAndLookupByElementAreConsistent() {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);
        final IElementTreeNode name = treeNode("Patient.name", nameElement, null);
        attachChildren(root, name);

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);

        assertSame(tree.getNode(nameElement), tree.getNode("Patient.name").get());
    }

    @Test
    public void getNodeByIdCharacterisesTheMissingRootNodeBehaviour() {
        final ElementTree tree = new ElementTree(this.structureDefinition);

        try {
            tree.getNode("Patient");
            fail("Expected a NullPointerException");
        } catch (final NullPointerException expected) {
            // Characterisation of the current implementation: the traversal starts at a null root node.
        }
    }

    // ------------------------------------------------------- visitAllNodes(Consumer)

    @Test
    public void visitAllNodesVisitsRootChildrenSlicesAndNestedSlices() {
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);
        final IElementTreeNode name = treeNode("Patient.name", element("Patient.name"), null);
        final IElementTreeNode gender = treeNode("Patient.gender", element("Patient.gender"), null);
        final IElementTreeNode telecom = treeNode("Patient.telecom", element("Patient.telecom"), null);
        final IElementTreeNode nameOld = treeNode("Patient.name:old", element("Patient.name:old"), null);
        attachChildren(root, name, gender);
        attachSlices(root, telecom);
        attachSlices(name, nameOld);

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);

        final List<String> visitedIds = new ArrayList<>();
        tree.visitAllNodes(node -> visitedIds.add(node.getId()));

        assertThat(visitedIds, is(ImmutableList.of("Patient", "Patient.name", "Patient.gender",
                "Patient.telecom", "Patient.name:old")));
    }

    @Test
    public void visitAllNodesVisitsASingleLeafExactlyOnce() {
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);
        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);

        final List<IElementTreeNode> visited = new ArrayList<>();
        tree.visitAllNodes(visited::add);

        assertThat(visited, is(ImmutableList.of(root)));
    }

    // ------------------------------------------------------- toString()

    @Test
    public void toStringContainsStructureDefinitionAndRootNode() {
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);
        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);

        final String description = tree.toString();

        assertThat(description, startsWith("ElementTree [structureDefinitionAccessor="));
        assertThat(description, containsString(String.valueOf(this.structureDefinition)));
        assertThat(description, containsString(String.valueOf(root)));
        assertThat(description, endsWith("]"));
    }

    // ------------------------------------------------------- iterator()

    @Test
    public void iteratorReturnsAFreshIteratorOverTheTree() {
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);
        attachChildren(root, treeNode("Patient.name", element("Patient.name"), null));

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);

        final Iterator<IElementTreeNode> iterator = tree.iterator();
        assertThat(iterator, is(notNullValue()));
        assertTrue(iterator.hasNext());
        assertNotSame(iterator, tree.iterator());

        int visited = 0;
        while (iterator.hasNext()) {
            assertThat(iterator.next(), is(notNullValue()));
            visited++;
        }
        assertTrue(visited > 0);
    }

    // ------------------------------------------------------- equals()/hashCode()

    @Test
    public void treesWithIdenticalStateAreEqualAndShareAHashCode() {
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);

        final ElementTree first = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        first.setRootNode(root);
        final ElementTree second = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        second.setRootNode(root);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void treesWithDifferentStateAreNotEqual() {
        final ElementTree tree = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        tree.setRootNode(treeNode("Patient", element("Patient"), null));

        final ElementTree otherRoot = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        otherRoot.setRootNode(treeNode("Observation", element("Observation"), null));
        assertFalse(tree.equals(otherRoot));

        final ElementTree otherStructure = new ElementTree(this.baseStructureDefinition, this.baseStructureDefinition);
        otherStructure.setRootNode(treeNode("Patient", element("Patient"), null));
        assertFalse(tree.equals(otherStructure));
    }

    // ------------------------------------------------------- memoised indices

    @Test
    public void elementIndexIsBuiltOnlyOnce() {
        final IElementDefinitionAccessor patientElement = element("Patient");
        final IElementDefinitionAccessor lateElement = element("Late");
        final IElementTreeNode root = treeNode("Patient", patientElement, null);

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);
        assertSame(root, tree.getNode(patientElement));

        tree.setRootNode(treeNode("Late", lateElement, null));

        try {
            tree.getNode(lateElement);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), containsString("Element is not part of the element tree"));
        }
        assertSame(root, tree.getNode(patientElement));
    }

    @Test
    public void idIndexIsBuiltOnlyOnce() {
        final IElementTreeNode root = treeNode("Patient", element("Patient"), null);

        final ElementTree tree = new ElementTree(this.structureDefinition);
        tree.setRootNode(root);
        assertThat(tree.getNode("Patient"), is(Optional.of(root)));

        tree.setRootNode(treeNode("Late", element("Late"), null));

        assertThat(tree.getNode("Late"), is(Optional.empty()));
        assertThat(tree.getNode("Patient"), is(Optional.of(root)));
    }
}
