package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementTreeTest {

    /* -------------------------------------------------------------
     *  Helper stub implementations for the required interfaces
     * ------------------------------------------------------------- */

    /** Minimal {@link IStructureDefinitionAccessor} stub – all optional data is empty. */
    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        private final String name;

        StubStructureDefinitionAccessor(String name) {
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

        // methods required by IMetadataResourceAccessor (super‑interface)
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
        @Override public Optional<String> getKind() { return Optional.empty(); }

        @Override public String toString() {
            return "StubStructureDefinition[" + name + "]";
        }
    }

    /** Minimal {@link IElementDefinitionAccessor} stub – only id and path are supplied. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final String id;
        private final String path;

        StubElementDefinitionAccessor(String id, String path) {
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

        // methods required by IBackboneTypeAccessor (super‑interface)
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }

        @Override public String toString() {
            return "StubElementDef[id=" + id + ",path=" + path + "]";
        }
    }

    /** Minimal {@link IElementTreeNode} implementation used only for the tests. */
    private static class StubElementTreeNode implements IElementTreeNode {
        private final ElementTree tree;
        private final String id;
        private final StubElementDefinitionAccessor snapshotElement;
        private final Optional<StubElementDefinitionAccessor> differentialElement;
        private final List<StubElementTreeNode> children = Lists.newArrayList();
        private final List<StubElementTreeNode> slices = Lists.newArrayList();

        StubElementTreeNode(ElementTree tree,
                            String id,
                            StubElementDefinitionAccessor snapshotElement,
                            Optional<StubElementDefinitionAccessor> differentialElement) {
            this.tree = tree;
            this.id = id;
            this.snapshotElement = snapshotElement;
            this.differentialElement = differentialElement;
        }

        /** Helper to add a child node (the child will reference the same tree). */
        StubElementTreeNode addChild(StubElementTreeNode child) {
            children.add(child);
            return this;
        }

        /** Helper to add a slice node. */
        StubElementTreeNode addSlice(StubElementTreeNode slice) {
            slices.add(slice);
            return this;
        }

        @Override public IElementTree getTree() { return tree; }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return id; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return snapshotElement; }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() {
            return differentialElement.map(e -> (IElementDefinitionAccessor) e);
        }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return null; }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.empty(); }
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
                    .filter(s -> s.getId().equals(name))
                    .findFirst()
                    .map(s -> (IElementTreeNode) s);
        }

        @Override public String toString() {
            return "StubNode[id=" + id + "]";
        }
    }

    /* -------------------------------------------------------------
     *  1.  Public method signatures extracted from ElementTree
     * ------------------------------------------------------------- */
    //  - ElementTree(IStructureDefinitionAccessor structureDefinition)
    //  - ElementTree(IStructureDefinitionAccessor structureDefinition,
    //                IStructureDefinitionAccessor baseStructureDefinition)
    //  - IStructureDefinitionAccessor getStructureDefinition()
    //  - Optional<IStructureDefinitionAccessor> getBaseStructureDefinition()
    //  - IElementTreeNode getRootNode()
    //  - IElementTreeNode getNode(IElementDefinitionAccessor element) throws IllegalArgumentException
    //  - Optional<IElementTreeNode> getNode(String id)
    //  - Iterator<IElementTreeNode> iterator()
    //  - String toString()

    /* -------------------------------------------------------------
     *  2.  Basic functional tests
     * ------------------------------------------------------------- */

    @Test
    public void constructorWithoutBase_setsStructureDefinitionAndEmptyBase() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("MainSD");
        ElementTree tree = new ElementTree(sd);

        assertEquals(sd, tree.getStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());
    }

    @Test
    public void constructorWithBase_setsBothDefinitions() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("DerivedSD");
        IStructureDefinitionAccessor base = new StubStructureDefinitionAccessor("BaseSD");
        ElementTree tree = new ElementTree(sd, base);

        assertEquals(sd, tree.getStructureDefinition());
        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertEquals(base, tree.getBaseStructureDefinition().get());
    }

    @Test
    public void getNode_byElement_returnsCorrespondingNode() {
        // build a tiny tree: root -> child
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);

        StubElementDefinitionAccessor rootElem = new StubElementDefinitionAccessor("rootId", "Patient");
        StubElementTreeNode rootNode = new StubElementTreeNode(tree, "root", rootElem, Optional.empty());

        StubElementDefinitionAccessor childElem = new StubElementDefinitionAccessor("childId", "Patient.name");
        StubElementTreeNode childNode = new StubElementTreeNode(tree, "child", childElem, Optional.empty());

        rootNode.addChild(childNode);
        tree.setRootNode(rootNode); // package‑private setter

        // exercise
        IElementTreeNode result = tree.getNode(childElem);

        // verify
        assertSame(childNode, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getNode_byElement_notPresent_throwsException() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);

        StubElementDefinitionAccessor rootElem = new StubElementDefinitionAccessor("rootId", "Patient");
        StubElementTreeNode rootNode = new StubElementTreeNode(tree, "root", rootElem, Optional.empty());
        tree.setRootNode(rootNode);

        // element that is NOT part of the tree
        StubElementDefinitionAccessor alien = new StubElementDefinitionAccessor("alienId", "Observation");
        tree.getNode(alien); // should throw
    }

    @Test
    public void getNode_byId_returnsOptionalNode() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);

        StubElementDefinitionAccessor rootElem = new StubElementDefinitionAccessor("rootId", "Patient");
        StubElementTreeNode rootNode = new StubElementTreeNode(tree, "rootNode", rootElem, Optional.empty());
        tree.setRootNode(rootNode);

        Optional<IElementTreeNode> opt = tree.getNode("rootNode");
        assertTrue(opt.isPresent());
        assertSame(rootNode, opt.get());
    }

    @Test
    public void getNode_byId_notFound_returnsEmptyOptional() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);
        tree.setRootNode(null); // root is null – the internal map will be empty

        Optional<IElementTreeNode> opt = tree.getNode("nonexistent");
        assertFalse(opt.isPresent());
    }

    @Test
    public void iterator_visitsAllNodesInBreadthFirstOrder() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);

        // Build a tree:
        // root
        // ├─ childA
        // │   └─ grandChildA1
        // └─ sliceB
        //     └─ childB1
        StubElementDefinitionAccessor rootElem = new StubElementDefinitionAccessor("rootId", "Root");
        StubElementTreeNode rootNode = new StubElementTreeNode(tree, "root", rootElem, Optional.empty());

        StubElementDefinitionAccessor childAElem = new StubElementDefinitionAccessor("cAId", "Root.childA");
        StubElementTreeNode childA = new StubElementTreeNode(tree, "childA", childAElem, Optional.empty());

        StubElementDefinitionAccessor gcAElem = new StubElementDefinitionAccessor("gcAId", "Root.childA.grandChildA1");
        StubElementTreeNode grandChildA1 = new StubElementTreeNode(tree, "grandA1", gcAElem, Optional.empty());

        StubElementDefinitionAccessor sliceBElem = new StubElementDefinitionAccessor("sBId", "Root.sliceB");
        StubElementTreeNode sliceB = new StubElementTreeNode(tree, "sliceB", sliceBElem, Optional.empty());

        StubElementDefinitionAccessor childB1Elem = new StubElementDefinitionAccessor("cB1Id", "Root.sliceB.childB1");
        StubElementTreeNode childB1 = new StubElementTreeNode(tree, "childB1", childB1Elem, Optional.empty());

        // assemble hierarchy
        childA.addChild(grandChildA1);
        rootNode.addChild(childA);
        sliceB.addChild(childB1);
        rootNode.addSlice(sliceB);
        tree.setRootNode(rootNode);

        // collect iterator output
        Iterator<IElementTreeNode> it = tree.iterator();
        List<String> visitedIds = Lists.newArrayList();
        while (it.hasNext()) {
            visitedIds.add(it.next().getId());
        }

        // Expected BFS order: root, childA, sliceB, grandA1, childB1
        List<String> expected = Lists.newArrayList("root", "childA", "sliceB", "grandA1", "childB1");
        assertEquals(expected, visitedIds);
    }

    @Test
    public void toString_containsStructureDefinitionAndRootNode() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("MySD");
        ElementTree tree = new ElementTree(sd);

        StubElementDefinitionAccessor rootElem = new StubElementDefinitionAccessor("rootId", "Root");
        StubElementTreeNode rootNode = new StubElementTreeNode(tree, "rootNode", rootElem, Optional.empty());
        tree.setRootNode(rootNode);

        String s = tree.toString();
        assertTrue(s.contains("MySD"));
        assertTrue(s.contains("rootNode"));
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getNode_byElement_nullArgument_throwsNPE() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);
        tree.setRootNode(null);
        tree.getNode((IElementDefinitionAccessor) null); // NPE expected when used as map key
    }

    @Test
    public void getNode_byId_nullArgument_returnsEmptyOptional() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);
        tree.setRootNode(null);
        // The method checks the map; passing null as key is allowed (hash map permits null keys)
        Optional<IElementTreeNode> opt = tree.getNode((String) null);
        // Because we never inserted a null key, the result must be empty
        assertFalse(opt.isPresent());
    }

    @Test
    public void iterator_onTreeWithNullRoot_returnsEmptyIterator() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor("SD");
        ElementTree tree = new ElementTree(sd);
        tree.setRootNode(null); // simulate missing root

        Iterator<IElementTreeNode> it = tree.iterator();
        assertFalse(it.hasNext());
    }
}
