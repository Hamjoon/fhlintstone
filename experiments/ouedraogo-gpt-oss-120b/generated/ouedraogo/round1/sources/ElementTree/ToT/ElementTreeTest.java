package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTreeTest {

    /* ----------------------------------------------------------------------
     * Simple concrete implementations of the library interfaces used only for
     * the purpose of the tests.  They are deliberately minimal – they implement
     * only the methods that the ElementTree class touches.
     * ---------------------------------------------------------------------- */

    private static class SimpleStructureDefinition implements IStructureDefinitionAccessor {
        private final String name;

        SimpleStructureDefinition(String name) {
            this.name = name;
        }

        @Override public java.util.Optional<String> getName() { return java.util.Optional.of(name); }
        @Override public java.util.Optional<String> getUrl() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getType() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getBaseDefinition() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return java.util.Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
        @Override public java.util.Optional<String> getId() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return java.util.Optional.empty(); }
    }

    private static class SimpleElementDefinition implements IElementDefinitionAccessor {
        private final String id;
        private final String path;

        SimpleElementDefinition(String id, String path) {
            this.id = id;
            this.path = path;
        }

        @Override public java.util.Optional<String> getId() { return java.util.Optional.of(id); }
        @Override public java.util.Optional<String> getPath() { return java.util.Optional.of(path); }
        @Override public java.util.Optional<Integer> getMin() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getMax() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getDefinition() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getShort() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<ITypeAccessor> getFixed() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<ITypeAccessor> getPattern() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return java.util.Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    private static class SimpleTreeNode implements IElementTreeNode {
        private final ElementTree tree;
        private final String id;
        private final SimpleElementDefinition snapshotElement;
        private final Optional<SimpleElementDefinition> differentialElement;
        private final ImmutableList<IElementTreeNode> children;
        private final ImmutableList<IElementTreeNode> slices;

        SimpleTreeNode(ElementTree tree,
                       String id,
                       SimpleElementDefinition snapshot,
                       Optional<SimpleElementDefinition> differential,
                       ImmutableList<IElementTreeNode> children,
                       ImmutableList<IElementTreeNode> slices) {
            this.tree = tree;
            this.id = id;
            this.snapshotElement = snapshot;
            this.differentialElement = differential;
            this.children = children;
            this.slices = slices;
        }

        @Override public IElementTree getTree() { return tree; }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return id; }
        @Override public java.util.Optional<String> getSliceName() { return java.util.Optional.empty(); }
        @Override public SimpleElementDefinition getSnapshotElement() { return snapshotElement; }
        @Override public java.util.Optional<SimpleElementDefinition> getDifferentialElement() { return differentialElement; }
        @Override public java.util.Optional<IElementDefinitionAccessor> getBaseElement() { return java.util.Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return null; }
        @Override public java.util.Optional<IElementTreeNode> getParent() { return java.util.Optional.empty(); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() { return children; }
        @Override public java.util.Optional<IElementTreeNode> getChild(String localName) {
            return children.stream().filter(c -> c.getLocalName().equals(localName)).findFirst();
        }
        @Override public boolean hasSlices() { return !slices.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return slices; }
        @Override public java.util.Optional<IElementTreeNode> getSlice(String name) {
            return slices.stream().filter(s -> s.getId().equals(name)).findFirst();
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to build a tiny tree:
     *
     * root (id="root")
     *   ├─ child (id="child")
     *   └─ slice (id="slice")
     *
     * The root node holds a snapshot element with id "rootSnap".
     * The child node holds a snapshot element with id "childSnap".
     * The slice node holds a snapshot element with id "sliceSnap".
     * ---------------------------------------------------------------------- */

    private ElementTree buildTree() {
        SimpleStructureDefinition structDef = new SimpleStructureDefinition("TestStructure");
        ElementTree tree = new ElementTree(structDef);

        SimpleElementDefinition rootSnap = new SimpleElementDefinition("rootSnap", "Root.path");
        SimpleElementDefinition childSnap = new SimpleElementDefinition("childSnap", "Root.child");
        SimpleElementDefinition sliceSnap = new SimpleElementDefinition("sliceSnap", "Root.slice");

        // leaf nodes (no children / slices)
        SimpleTreeNode childNode = new SimpleTreeNode(
                tree,
                "child",
                childSnap,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of());

        SimpleTreeNode sliceNode = new SimpleTreeNode(
                tree,
                "slice",
                sliceSnap,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of());

        // root node aggregates child and slice
        SimpleTreeNode rootNode = new SimpleTreeNode(
                tree,
                "root",
                rootSnap,
                Optional.empty(),
                ImmutableList.of(childNode),
                ImmutableList.of(sliceNode));

        // set the package‑private rootNode field
        tree.setRootNode(rootNode);
        return tree;
    }

    /* ----------------------------------------------------------------------
     * 1. Constructors
     * ---------------------------------------------------------------------- */

    @Test
    public void constructorWithoutBaseStructure_setsFieldsCorrectly() {
        SimpleStructureDefinition structDef = new SimpleStructureDefinition("NoBase");
        ElementTree tree = new ElementTree(structDef);

        assertEquals(structDef, tree.getStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());
    }

    @Test
    public void constructorWithBaseStructure_setsBaseOptional() {
        SimpleStructureDefinition structDef = new SimpleStructureDefinition("Main");
        SimpleStructureDefinition baseDef = new SimpleStructureDefinition("Base");
        ElementTree tree = new ElementTree(structDef, baseDef);

        assertEquals(structDef, tree.getStructureDefinition());
        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertEquals(baseDef, tree.getBaseStructureDefinition().get());
    }

    /* ----------------------------------------------------------------------
     * 2. getNode(IElementDefinitionAccessor)
     * ---------------------------------------------------------------------- */

    @Test
    public void getNode_bySnapshotElement_returnsCorrespondingNode() {
        ElementTree tree = buildTree();
        SimpleElementDefinition target = ((SimpleTreeNode) tree.getRootNode()).getSnapshotElement();

        IElementTreeNode node = tree.getNode(target);
        assertNotNull(node);
        assertEquals("root", node.getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void getNode_unknownElement_throwsException() {
        ElementTree tree = buildTree();
        SimpleElementDefinition unknown = new SimpleElementDefinition("unknown", "path.unknown");
        tree.getNode(unknown); // should throw
    }

    /* ----------------------------------------------------------------------
     * 3. getNode(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void getNode_byId_present_returnsOptionalNode() {
        ElementTree tree = buildTree();
        Optional<IElementTreeNode> opt = tree.getNode("child");
        assertTrue(opt.isPresent());
        assertEquals("child", opt.get().getId());
    }

    @Test
    public void getNode_byId_absent_returnsEmptyOptional() {
        ElementTree tree = buildTree();
        Optional<IElementTreeNode> opt = tree.getNode("nonexistent");
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * 4. iterator()
     * ---------------------------------------------------------------------- */

    @Test
    public void iterator_visitsAllNodesExactlyOnce() {
        ElementTree tree = buildTree();
        Iterator<IElementTreeNode> it = tree.iterator();

        // collect ids while iterating
        java.util.Set<String> visited = new java.util.HashSet<>();
        while (it.hasNext()) {
            visited.add(it.next().getId());
        }

        // we expect root, child and slice
        assertEquals(3, visited.size());
        assertTrue(visited.containsAll(java.util.Arrays.asList("root", "child", "slice")));
    }

    /* ----------------------------------------------------------------------
     * 5. toString()
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_containsStructureDefinitionAndRootNode() {
        ElementTree tree = buildTree();
        String s = tree.toString();

        assertTrue(s.contains("structureDefinitionAccessor=" + tree.getStructureDefinition()));
        assertTrue(s.contains("rootNode=" + tree.getRootNode()));
    }

    /* ----------------------------------------------------------------------
     * 6. visitAllNodes (indirectly exercised through the above tests)
     * ---------------------------------------------------------------------- */

    @Test
    public void visitAllNodes_buildsBothIndexesConsistently() {
        ElementTree tree = buildTree();

        // Access by element (snapshot) – should succeed for each node
        SimpleTreeNode root = (SimpleTreeNode) tree.getRootNode();
        SimpleTreeNode child = (SimpleTreeNode) root.getChildren().get(0);
        SimpleTreeNode slice = (SimpleTreeNode) root.getSlices().get(0);

        // snapshot elements
        assertEquals(root, tree.getNode(root.getSnapshotElement()));
        assertEquals(child, tree.getNode(child.getSnapshotElement()));
        assertEquals(slice, tree.getNode(slice.getSnapshotElement()));

        // ids
        assertTrue(tree.getNode(root.getId()).isPresent());
        assertTrue(tree.getNode(child.getId()).isPresent());
        assertTrue(tree.getNode(slice.getId()).isPresent());
    }
}
