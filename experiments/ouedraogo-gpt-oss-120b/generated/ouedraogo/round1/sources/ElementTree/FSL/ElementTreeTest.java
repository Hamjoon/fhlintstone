package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.util.*;
import java.util.Optional;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTreeTest {

    /* --------------------------------------------------------------------- */
    /*  Simple stub implementations for the required library interfaces      */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link IStructureDefinitionAccessor} implementation. */
    private static class StubStructureDef implements IStructureDefinitionAccessor {
        private final String name;

        StubStructureDef(String name) {
            this.name = name;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }

        // Methods from IMetadataResourceAccessor (super‑interface)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public Optional<String> getContact() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }

        @Override public String toString() {
            return "StubStructureDef[name=" + name + "]";
        }
    }

    /** Minimal {@link IElementDefinitionAccessor} implementation. */
    private static class StubElementDef implements IElementDefinitionAccessor {
        private final String id;
        private final String path;

        StubElementDef(String id, String path) {
            this.id = id;
            this.path = path;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getPath() { return Optional.ofNullable(path); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }

        // Methods from IBackboneTypeAccessor (super‑interface)
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }

        @Override public String toString() {
            return "StubElementDef[id=" + id + ",path=" + path + "]";
        }
    }

    /** Minimal {@link IElementTreeNode} implementation used for all tests. */
    private static class StubNode implements IElementTreeNode {
        private final ElementTree tree;
        private final String id;
        private final String localName;
        private final StubElementDef snapshotElement;
        private final Optional<StubElementDef> differentialElement;
        private final List<StubNode> children = new ArrayList<>();
        private final List<StubNode> slices = new ArrayList<>();
        private StubNode parent = null;

        StubNode(ElementTree tree, String id, String localName,
                 StubElementDef snapshotElement,
                 Optional<StubElementDef> differentialElement) {
            this.tree = tree;
            this.id = id;
            this.localName = localName;
            this.snapshotElement = snapshotElement;
            this.differentialElement = differentialElement;
        }

        /** Helper to add a child and set its parent reference. */
        void addChild(StubNode child) {
            child.parent = this;
            this.children.add(child);
        }

        /** Helper to add a slice (treated like a child for traversal). */
        void addSlice(StubNode slice) {
            slice.parent = this;
            this.slices.add(slice);
        }

        @Override public IElementTree getTree() { return tree; }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return snapshotElement; }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() {
            return differentialElement.map(e -> (IElementDefinitionAccessor) e);
        }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return null; }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.ofNullable(parent); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() {
            return ImmutableList.copyOf(children);
        }
        @Override public Optional<IElementTreeNode> getChild(String localName) {
            return children.stream()
                    .filter(c -> c.getLocalName().equals(localName))
                    .findFirst()
                    .map(c -> (IElementTreeNode) c);
        }
        @Override public boolean hasSlices() { return !slices.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getSlices() {
            return ImmutableList.copyOf(slices);
        }
        @Override public Optional<IElementTreeNode> getSlice(String name) {
            return slices.stream()
                    .filter(s -> s.getSliceName().orElse("").equals(name))
                    .findFirst()
                    .map(s -> (IElementTreeNode) s);
        }

        @Override public String toString() {
            return "StubNode[id=" + id + ",localName=" + localName + "]";
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test helpers                                                       */
    /* --------------------------------------------------------------------- */

    private ElementTree buildSimpleTree() {
        StubStructureDef struct = new StubStructureDef("TestStructure");
        ElementTree tree = new ElementTree(struct);
        // root node
        StubElementDef rootSnap = new StubElementDef("rootSnap", "Patient");
        StubNode root = new StubNode(tree, "root", "Patient", rootSnap, Optional.empty());

        // child node with both snapshot and differential elements
        StubElementDef childSnap = new StubElementDef("childSnap", "Patient.name");
        StubElementDef childDiff = new StubElementDef("childDiff", "Patient.name");
        StubNode child = new StubNode(tree, "child", "name", childSnap, Optional.of(childDiff));

        // grand‑child without differential element
        StubElementDef gcSnap = new StubElementDef("gcSnap", "Patient.name.given");
        StubNode grandChild = new StubNode(tree, "gc", "given", gcSnap, Optional.empty());

        // assemble hierarchy
        child.addChild(grandChild);
        root.addChild(child);
        // expose root via package‑private setter
        tree.setRootNode(root);
        return tree;
    }

    /* --------------------------------------------------------------------- */
    /*  Actual test cases                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorWithoutBaseStructure_setsOptionalEmpty() {
        StubStructureDef struct = new StubStructureDef("Main");
        ElementTree tree = new ElementTree(struct);
        assertThat(tree.getStructureDefinition(), sameInstance(struct));
        assertFalse(tree.getBaseStructureDefinition().isPresent());
    }

    @Test
    public void constructorWithBaseStructure_setsOptionalPresent() {
        StubStructureDef main = new StubStructureDef("Main");
        StubStructureDef base = new StubStructureDef("Base");
        ElementTree tree = new ElementTree(main, base);
        assertThat(tree.getStructureDefinition(), sameInstance(main));
        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertThat(tree.getBaseStructureDefinition().get(), sameInstance(base));
    }

    @Test
    public void getNode_byElement_returnsCorrectNode_snapshotAndDifferential() {
        ElementTree tree = buildSimpleTree();
        // retrieve nodes via snapshot elements
        StubNode root = (StubNode) tree.getRootNode();
        IElementDefinitionAccessor rootSnap = root.getSnapshotElement();
        IElementTreeNode foundRoot = tree.getNode(rootSnap);
        assertSame(root, foundRoot);

        // child via snapshot
        StubNode child = (StubNode) root.getChildren().get(0);
        IElementDefinitionAccessor childSnap = child.getSnapshotElement();
        IElementTreeNode foundChildBySnap = tree.getNode(childSnap);
        assertSame(child, foundChildBySnap);

        // child via differential element (present)
        IElementDefinitionAccessor childDiff = child.getDifferentialElement().get();
        IElementTreeNode foundChildByDiff = tree.getNode(childDiff);
        assertSame(child, foundChildByDiff);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getNode_byElement_throwsWhenElementNotInTree() {
        ElementTree tree = buildSimpleTree();
        // element that does not belong to any node
        StubElementDef alien = new StubElementDef("alien", "Patient.alien");
        tree.getNode(alien); // should throw
    }

    @Test
    public void getNode_byId_returnsOptionalCorrectly() {
        ElementTree tree = buildSimpleTree();
        StubNode root = (StubNode) tree.getRootNode();
        StubNode child = (StubNode) root.getChildren().get(0);
        StubNode gc = (StubNode) child.getChildren().get(0);

        Optional<IElementTreeNode> optRoot = tree.getNode("root");
        assertTrue(optRoot.isPresent());
        assertSame(root, optRoot.get());

        Optional<IElementTreeNode> optGc = tree.getNode("gc");
        assertTrue(optGc.isPresent());
        assertSame(gc, optGc.get());

        Optional<IElementTreeNode> missing = tree.getNode("nonexistent");
        assertFalse(missing.isPresent());
    }

    @Test
    public void iterator_traversesAllNodesInBreadthFirstOrder() {
        ElementTree tree = buildSimpleTree();
        List<IElementTreeNode> expected = new ArrayList<>();
        // Breadth‑first order: root, child, grand‑child
        StubNode root = (StubNode) tree.getRootNode();
        StubNode child = (StubNode) root.getChildren().get(0);
        StubNode gc = (StubNode) child.getChildren().get(0);
        expected.add(root);
        expected.add(child);
        expected.add(gc);

        List<IElementTreeNode> actual = new ArrayList<>();
        for (Iterator<IElementTreeNode> it = tree.iterator(); it.hasNext(); ) {
            actual.add(it.next());
        }

        assertEquals(expected, actual);
    }

    @Test
    public void toString_containsStructureDefinitionAndRootNode() {
        StubStructureDef struct = new StubStructureDef("MyStruct");
        ElementTree tree = new ElementTree(struct);
        StubNode root = new StubNode(tree, "rootId", "Root", new StubElementDef("snap", "Path"), Optional.empty());
        tree.setRootNode(root);

        String txt = tree.toString();

        assertThat(txt, containsString("structureDefinitionAccessor=" + struct));
        assertThat(txt, containsString("rootNode=" + root));
    }
}
