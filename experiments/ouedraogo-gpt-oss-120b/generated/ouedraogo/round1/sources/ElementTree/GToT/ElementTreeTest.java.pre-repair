package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import com.google.common.collect.ImmutableList;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.Iterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTreeTest {

    /* ----------------------------------------------------------------------
     * Minimal stub implementations for the library interfaces
     * ---------------------------------------------------------------------- */

    /** Very small {@link IStructureDefinitionAccessor} implementation used only for tests. */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String name;

        StubStructureDefinition(String name) {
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

        // IMetadataResourceAccessor methods (not used in the tests)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public Optional<String> getContact() { return Optional.empty(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getAllExtensions() { return ImmutableList.of(); }

        @Override public String toString() {
            return "StubStructureDefinition[" + name + "]";
        }
    }

    /** Very small {@link IElementDefinitionAccessor} implementation used only for tests. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;
        private final String path;

        StubElementDefinition(String id, String path) {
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

        // IBackboneTypeAccessor methods (not required for our tests)
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }

        @Override public String toString() {
            return "StubElementDefinition[id=" + id + ",path=" + path + "]";
        }
    }

    /**
     * Minimal {@link IElementTreeNode} implementation that can hold a list of children
     * and a list of slices.  Only the methods used by {@link ElementTree} are fully
     * implemented; the rest return simple defaults.
     */
    private static class StubNode implements IElementTreeNode {
        private final String id;
        private final StubElementDefinition snapshot;
        private final Optional<StubElementDefinition> differential;
        private final List<IElementTreeNode> children = new ArrayList<>();
        private final List<IElementTreeNode> slices = new ArrayList<>();
        private final ElementTree tree;          // back‑reference required by getTree()
        private final StubNode parent;           // may be null for the root

        StubNode(ElementTree tree, String id, StubElementDefinition snapshot,
                 Optional<StubElementDefinition> differential, StubNode parent) {
            this.tree = tree;
            this.id = id;
            this.snapshot = snapshot;
            this.differential = differential;
            this.parent = parent;
        }

        // --- IElementTreeNode -------------------------------------------------

        @Override public IElementTree getTree() { return tree; }

        @Override public String getId() { return id; }

        @Override public String getLocalName() { return id; }

        @Override public Optional<String> getSliceName() { return Optional.empty(); }

        @Override public IElementDefinitionAccessor getSnapshotElement() { return snapshot; }

        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return differential; }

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
                    .findFirst();
        }

        @Override public boolean hasSlices() { return !slices.isEmpty(); }

        @Override public ImmutableList<IElementTreeNode> getSlices() {
            return ImmutableList.copyOf(slices);
        }

        @Override public Optional<IElementTreeNode> getSlice(String name) {
            return slices.stream()
                    .filter(s -> s.getId().equals(name))
                    .findFirst();
        }

        // Helper methods used only by the test suite
        void addChild(StubNode child) {
            children.add(child);
        }

        void addSlice(StubNode slice) {
            slices.add(slice);
        }

        @Override public String toString() {
            return "StubNode[id=" + id + "]";
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to build a tiny tree used by several tests
     * ---------------------------------------------------------------------- */
    private ElementTree buildSimpleTree() {
        StubStructureDefinition struct = new StubStructureDefinition("TestStructure");
        ElementTree tree = new ElementTree(struct);

        // root node
        StubElementDefinition rootDef = new StubElementDefinition("rootDef", "Root");
        StubNode root = new StubNode(tree, "root", rootDef, Optional.empty(), null);
        tree.setRootNode(root);

        // child node
        StubElementDefinition childDef = new StubElementDefinition("childDef", "Root.child");
        StubNode child = new StubNode(tree, "child", childDef, Optional.empty(), root);
        root.addChild(child);

        // slice node (used for differential element test)
        StubElementDefinition sliceDef = new StubElementDefinition("sliceDef", "Root.slice");
        StubNode slice = new StubNode(tree, "slice", sliceDef, Optional.empty(), root);
        root.addSlice(slice);

        return tree;
    }

    /* ----------------------------------------------------------------------
     * 1. Constructor & basic getters
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorWithoutBase() {
        StubStructureDefinition struct = new StubStructureDefinition("NoBase");
        ElementTree tree = new ElementTree(struct);

        assertThat(tree.getStructureDefinition(), is(struct));
        assertThat(tree.getBaseStructureDefinition().isPresent(), is(false));
        assertThat(tree.getRootNode(), is(nullValue()));
    }

    @Test
    public void testConstructorWithBase() {
        StubStructureDefinition struct = new StubStructureDefinition("Main");
        StubStructureDefinition base = new StubStructureDefinition("Base");
        ElementTree tree = new ElementTree(struct, base);

        assertThat(tree.getStructureDefinition(), is(struct));
        assertThat(tree.getBaseStructureDefinition().isPresent(), is(true));
        assertThat(tree.getBaseStructureDefinition().get(), is(base));
    }

    /* ----------------------------------------------------------------------
     * 2. getNode(IElementDefinitionAccessor)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetNodeByElementFound() {
        ElementTree tree = buildSimpleTree();
        // The snapshot element of the child node
        IElementDefinitionAccessor childSnapshot = ((StubNode) tree.getRootNode())
                .getChildren().get(0).getSnapshotElement();

        IElementTreeNode result = tree.getNode(childSnapshot);
        assertThat(result.getId(), is("child"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNodeByElementNotFound() {
        ElementTree tree = buildSimpleTree();
        // An element definition that is *not* part of the tree
        IElementDefinitionAccessor foreign = new StubElementDefinition("unknown", "Unknown");
        tree.getNode(foreign); // should throw
    }

    @Test(expected = NullPointerException.class)
    public void testGetNodeByElementNullArgument() {
        ElementTree tree = buildSimpleTree();
        tree.getNode(null);
    }

    /* ----------------------------------------------------------------------
     * 3. getNode(String)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetNodeByIdFound() {
        ElementTree tree = buildSimpleTree();
        Optional<IElementTreeNode> opt = tree.getNode("child");
        assertThat(opt.isPresent(), is(true));
        assertThat(opt.get().getId(), is("child"));
    }

    @Test
    public void testGetNodeByIdNotFound() {
        ElementTree tree = buildSimpleTree();
        Optional<IElementTreeNode> opt = tree.getNode("nonexistent");
        assertThat(opt.isPresent(), is(false));
    }

    @Test
    public void testGetNodeByIdNullArgument() {
        ElementTree tree = buildSimpleTree();
        // The implementation uses a HashMap; passing null yields a NPE from HashMap.containsKey
        try {
            tree.getNode((String) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * 4. iterator()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIteratorTraversesAllNodes() {
        ElementTree tree = buildSimpleTree();
        Iterator<IElementTreeNode> it = tree.iterator();

        List<String> ids = new ArrayList<>();
        while (it.hasNext()) {
            ids.add(it.next().getId());
        }

        // Expected order: root, child, slice (the iterator in ElementTreeIterator is a
        // depth‑first pre‑order traversal; we only need to assert that all three ids appear)
        assertThat(ids, containsInAnyOrder("root", "child", "slice"));
        assertThat(ids.size(), is(3));
    }

    /* ----------------------------------------------------------------------
     * 5. toString()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringContainsImportantInfo() {
        StubStructureDefinition struct = new StubStructureDefinition("MyStruct");
        ElementTree tree = new ElementTree(struct);
        tree.setRootNode(null);
        String s = tree.toString();

        assertThat(s, containsString("ElementTree"));
        assertThat(s, containsString(struct.toString()));
        assertThat(s, containsString("rootNode=null"));
    }
}
