package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Iterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTreeTest {

    /* ----------------------------------------------------------------------
     * Minimal stub implementations of the library interfaces. They are
     * deliberately tiny – only the behaviour needed for the tests is
     * provided.
     * ---------------------------------------------------------------------- */

    /** Simple {@link IStructureDefinitionAccessor} that returns empty optionals. */
    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }

        // IMetadataResourceAccessor methods (not used in tests)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getContact() { return ImmutableList.of(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getUseContext() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getJurisdiction() { return ImmutableList.of(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public Optional<String> getFhirVersion() { return Optional.empty(); }
        @Override public Optional<String> getKind() { return Optional.empty(); }
        @Override public Optional<String> getAbstract() { return Optional.empty(); }
        @Override public Optional<String> getContext() { return Optional.empty(); }
        @Override public Optional<String> getContextInvariant() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
        @Override public Optional<String> getDerivation() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getDifferential() { return ImmutableList.of(); }
    }

    /** Simple {@link IElementDefinitionAccessor} that only holds an id. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final String id;
        private final String path;

        StubElementDefinitionAccessor(String id, String path) {
            this.id = id;
            this.path = path;
        }

        @Override public Optional<String> getId() { return Optional.of(id); }
        @Override public Optional<String> getPath() { return Optional.of(path); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }

        // IBackboneTypeAccessor methods (not used in tests)
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    /** Simple {@link IElementTreeNode} implementation sufficient for the tests. */
    private static class StubElementTreeNode implements IElementTreeNode {
        private final IElementTree tree;
        private final String id;
        private final String localName;
        private final IElementDefinitionAccessor snapshotElement;
        private final Optional<IElementDefinitionAccessor> differentialElement;
        private final List<IElementTreeNode> children = new ArrayList<>();
        private final List<IElementTreeNode> slices = new ArrayList<>();
        private final IElementTreeNode parent; // may be null

        StubElementTreeNode(IElementTree tree,
                            String id,
                            String localName,
                            IElementDefinitionAccessor snapshotElement,
                            Optional<IElementDefinitionAccessor> differentialElement,
                            IElementTreeNode parent) {
            this.tree = tree;
            this.id = id;
            this.localName = localName;
            this.snapshotElement = snapshotElement;
            this.differentialElement = differentialElement;
            this.parent = parent;
        }

        void addChild(StubElementTreeNode child) {
            children.add(child);
        }

        void addSlice(StubElementTreeNode slice) {
            slices.add(slice);
        }

        // -----------------------------------------------------------------
        // IElementTreeNode methods – only the ones required for the tests
        // -----------------------------------------------------------------
        @Override public IElementTree getTree() { return tree; }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return snapshotElement; }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return differentialElement; }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return null; }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.ofNullable(parent); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() { return ImmutableList.copyOf(children); }
        @Override public Optional<IElementTreeNode> getChild(String localName) {
            return children.stream()
                    .filter(c -> c.getLocalName().equals(localName))
                    .findFirst();
        }
        @Override public boolean hasSlices() { return !slices.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return ImmutableList.copyOf(slices); }
        @Override public Optional<IElementTreeNode> getSlice(String name) {
            return slices.stream()
                    .filter(s -> s.getSliceName().orElse("").equals(name))
                    .findFirst();
        }

        @Override public String toString() {
            return "StubNode[id=" + id + ",localName=" + localName + "]";
        }
    }

    /* ----------------------------------------------------------------------
     * Helper method to build a tiny tree used by several tests.
     * ---------------------------------------------------------------------- */
    private ElementTree buildSampleTree() {
        IStructureDefinitionAccessor struct = new StubStructureDefinitionAccessor();
        ElementTree tree = new ElementTree(struct);

        // root element definition
        IElementDefinitionAccessor rootDef = new StubElementDefinitionAccessor("rootDef", "Root");
        StubElementTreeNode rootNode = new StubElementTreeNode(
                tree,
                "root",
                "root",
                rootDef,
                Optional.empty(),
                null);

        // child 1 with a differential element
        IElementDefinitionAccessor childDef1 = new StubElementDefinitionAccessor("childDef1", "Root.child1");
        IElementDefinitionAccessor childDiff1 = new StubElementDefinitionAccessor("childDiff1", "Root.child1");
        StubElementTreeNode child1 = new StubElementTreeNode(
                tree,
                "c1",
                "child1",
                childDef1,
                Optional.of(childDiff1),
                rootNode);
        rootNode.addChild(child1);

        // child 2 without differential element
        IElementDefinitionAccessor childDef2 = new StubElementDefinitionAccessor("childDef2", "Root.child2");
        StubElementTreeNode child2 = new StubElementTreeNode(
                tree,
                "c2",
                "child2",
                childDef2,
                Optional.empty(),
                rootNode);
        rootNode.addChild(child2);

        // assign root node (package‑private setter, test is in same package)
        tree.setRootNode(rootNode);
        return tree;
    }

    /* ----------------------------------------------------------------------
     * 1. Constructor & basic getters
     * ---------------------------------------------------------------------- */
    @Test
    public void constructorWithoutBase_ShouldSetFieldsCorrectly() {
        IStructureDefinitionAccessor struct = new StubStructureDefinitionAccessor();
        ElementTree tree = new ElementTree(struct);

        assertSame(struct, tree.getStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());
    }

    @Test
    public void constructorWithBase_ShouldSetBaseDefinition() {
        IStructureDefinitionAccessor struct = new StubStructureDefinitionAccessor();
        IStructureDefinitionAccessor baseStruct = new StubStructureDefinitionAccessor();
        ElementTree tree = new ElementTree(struct, baseStruct);

        assertSame(struct, tree.getStructureDefinition());
        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertSame(baseStruct, tree.getBaseStructureDefinition().get());
    }

    /* ----------------------------------------------------------------------
     * 2. getNode(IElementDefinitionAccessor) – happy path & error case
     * ---------------------------------------------------------------------- */
    @Test
    public void getNodeByElement_ShouldReturnCorrectNode_ForSnapshotAndDifferential() {
        ElementTree tree = buildSampleTree();

        // root snapshot element
        IElementDefinitionAccessor rootSnapshot = tree.getRootNode().getSnapshotElement();
        IElementTreeNode nodeRoot = tree.getNode(rootSnapshot);
        assertSame(tree.getRootNode(), nodeRoot);

        // differential element of child1
        StubElementTreeNode child1 = (StubElementTreeNode) tree.getRootNode().getChildren().get(0);
        IElementDefinitionAccessor diffElem = child1.getDifferentialElement().get();
        IElementTreeNode nodeChild1 = tree.getNode(diffElem);
        assertSame(child1, nodeChild1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getNodeByElement_WithUnknownElement_ShouldThrow() {
        ElementTree tree = buildSampleTree();

        // an element that does not belong to the tree
        IElementDefinitionAccessor unknown = new StubElementDefinitionAccessor("unknown", "No.where");
        tree.getNode(unknown); // should throw
    }

    /* ----------------------------------------------------------------------
     * 3. getNode(String) – present & absent id
     * ---------------------------------------------------------------------- */
    @Test
    public void getNodeById_ShouldReturnOptionalOfNode_WhenIdExists() {
        ElementTree tree = buildSampleTree();

        Optional<IElementTreeNode> opt = tree.getNode("c2");
        assertTrue(opt.isPresent());
        assertEquals("c2", opt.get().getId());
    }

    @Test
    public void getNodeById_ShouldReturnEmptyOptional_WhenIdDoesNotExist() {
        ElementTree tree = buildSampleTree();

        Optional<IElementTreeNode> opt = tree.getNode("does-not-exist");
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * 4. iterator() – verify traversal order (breadth‑first as implemented)
     * ---------------------------------------------------------------------- */
    @Test
    public void iterator_ShouldTraverseAllNodesInBreadthFirstOrder() {
        ElementTree tree = buildSampleTree();

        Iterator<IElementTreeNode> it = tree.iterator();
        List<String> visitedIds = new ArrayList<>();
        while (it.hasNext()) {
            visitedIds.add(it.next().getId());
        }

        // Expected BFS order: root, child1, child2
        assertThat(visitedIds, contains("root", "c1", "c2"));
    }

    /* ----------------------------------------------------------------------
     * 5. toString() – sanity check that it contains key information
     * ---------------------------------------------------------------------- */
    @Test
    public void toString_ShouldContainStructureDefinitionAndRootNode() {
        ElementTree tree = buildSampleTree();
        String s = tree.toString();

        assertThat(s, containsString(tree.getStructureDefinition().toString()));
        assertThat(s, containsString(tree.getRootNode().toString()));
        assertThat(s, startsWith("ElementTree [structureDefinitionAccessor="));
    }
}
