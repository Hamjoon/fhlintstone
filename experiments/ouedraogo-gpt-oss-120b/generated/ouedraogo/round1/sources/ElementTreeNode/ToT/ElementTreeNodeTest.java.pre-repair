package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Optional;
import static org.junit.Assert.*;

public class ElementTreeNodeTest {

    /* ----------------------------------------------------------------------
     * Helper methods – create very small proxy implementations for the library
     * interfaces.  The proxies only implement the methods that are exercised by
     * the tests; all other calls return reasonable defaults (empty Optional,
     * empty ImmutableList, null, etc.).
     * ---------------------------------------------------------------------- */

    private static IElementDefinitionAccessor elementDef(String id, Optional<String> sliceName) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "getId":
                    return id != null ? Optional.of(id) : Optional.empty();
                case "getSliceName":   // not part of IElementDefinitionAccessor – ignore
                case "getPath":
                case "getMin":
                case "getMax":
                case "getDefinition":
                case "getShort":
                case "getFixed":
                case "getPattern":
                case "getBinding":
                case "getType":
                    return Optional.empty();
                default:
                    // For any other method (including those from IBackboneTypeAccessor)
                    return null;
            }
        };
        return (IElementDefinitionAccessor) Proxy.newProxyInstance(
                IElementDefinitionAccessor.class.getClassLoader(),
                new Class[]{IElementDefinitionAccessor.class},
                handler);
    }

    private static IElementTree elementTree() {
        InvocationHandler handler = (proxy, method, args) -> {
            // Minimal stub: iterator over empty list, everything else returns null/empty
            if ("iterator".equals(method.getName())) {
                return Collections.emptyIterator();
            }
            return null;
        };
        return (IElementTree) Proxy.newProxyInstance(
                IElementTree.class.getClassLoader(),
                new Class[]{IElementTree.class},
                handler);
    }

    private static ElementTreeNode buildNode(String localName,
                                             Optional<String> sliceName,
                                             IElementDefinitionAccessor snapshot) {
        ElementTreeNode.Builder builder = ElementTreeNode.builder()
                .withTree(elementTree())
                .withSnapshotElement(snapshot)
                .withLocalName(localName)
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED);
        sliceName.ifPresent(s -> builder.withSliceName(s));
        return builder.build();
    }

    /* ----------------------------------------------------------------------
     * 1. getId()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetIdReturnsIdWhenPresent() {
        IElementDefinitionAccessor snapshot = elementDef("element-1", Optional.empty());
        ElementTreeNode node = buildNode("node", Optional.empty(), snapshot);
        assertEquals("element-1", node.getId());
    }

    @Test
    public void testGetIdThrowsWhenMissing() {
        IElementDefinitionAccessor snapshot = elementDef(null, Optional.empty());
        ElementTreeNode node = buildNode("node", Optional.empty(), snapshot);
        try {
            node.getId();
            fail("Expected IllegalStateException because snapshot.id is absent");
        } catch (IllegalStateException e) {
            assertEquals("Element.id is missing", e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * 2. hasChildren() / addChild() / getChildren()
     * ---------------------------------------------------------------------- */

    @Test
    public void testHasChildrenAndAddChild() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        assertFalse(parent.hasChildren());

        ElementTreeNode child = buildNode("child", Optional.empty(),
                elementDef("child-id", Optional.empty()));
        parent.addChild(child); // package‑private, same package as test

        assertTrue(parent.hasChildren());

        ImmutableList<IElementTreeNode> children = parent.getChildren();
        assertEquals(1, children.size());
        assertSame(child, children.get(0));
    }

    @Test
    public void testGetChildCacheInvalidation() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        ElementTreeNode child1 = buildNode("alpha", Optional.empty(),
                elementDef("c1", Optional.empty()));
        parent.addChild(child1);

        // first lookup – fills cache
        Optional<IElementTreeNode> found = parent.getChild("alpha");
        assertTrue(found.isPresent());
        assertSame(child1, found.get());

        // add another child with same name – should invalidate the cache
        ElementTreeNode child2 = buildNode("alpha", Optional.empty(),
                elementDef("c2", Optional.empty()));
        parent.addChild(child2);

        // cache should be refreshed; the first matching child (now child2) is returned
        Optional<IElementTreeNode> foundAfter = parent.getChild("alpha");
        assertTrue(foundAfter.isPresent());
        assertSame(child2, foundAfter.get());
    }

    /* ----------------------------------------------------------------------
     * 3. hasSlices() / addSlice() / getSlices()
     * ---------------------------------------------------------------------- */

    @Test
    public void testHasSlicesAndAddSlice() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        assertFalse(parent.hasSlices());

        ElementTreeNode slice = buildNode("sliceNode",
                Optional.of("sliceA"),
                elementDef("slice-id", Optional.empty()));
        parent.addSlice(slice);

        assertTrue(parent.hasSlices());

        ImmutableList<IElementTreeNode> slices = parent.getSlices();
        assertEquals(1, slices.size());
        assertSame(slice, slices.get(0));
    }

    @Test
    public void testAddSliceWithoutSliceNameThrows() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        ElementTreeNode badSlice = buildNode("badSlice", Optional.empty(),
                elementDef("bad-id", Optional.empty()));
        try {
            parent.addSlice(badSlice);
            fail("Expected IllegalArgumentException because slice name is missing");
        } catch (IllegalArgumentException e) {
            assertEquals("Nodes added as slice must have a slice name set", e.getMessage());
        }
    }

    @Test
    public void testGetSliceCacheInvalidation() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        ElementTreeNode slice1 = buildNode("node",
                Optional.of("sliceX"),
                elementDef("s1", Optional.empty()));
        parent.addSlice(slice1);

        // first lookup – fills cache
        Optional<IElementTreeNode> found = parent.getSlice("sliceX");
        assertTrue(found.isPresent());
        assertSame(slice1, found.get());

        // add a new slice with same name – should invalidate cache
        ElementTreeNode slice2 = buildNode("node",
                Optional.of("sliceX"),
                elementDef("s2", Optional.empty()));
        parent.addSlice(slice2);

        // after invalidation the newest slice is returned
        Optional<IElementTreeNode> foundAfter = parent.getSlice("sliceX");
        assertTrue(foundAfter.isPresent());
        assertSame(slice2, foundAfter.get());
    }

    @Test
    public void testGetSliceReturnsEmptyWhenNotFound() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        Optional<IElementTreeNode> result = parent.getSlice("nonexistent");
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * 4. toString()
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringContainsRelevantFields() {
        IElementDefinitionAccessor snapshot = elementDef("snap-id", Optional.empty());
        ElementTreeNode node = ElementTreeNode.builder()
                .withTree(elementTree())
                .withSnapshotElement(snapshot)
                .withLocalName("myNode")
                .withSliceName(Optional.of("mySlice"))
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .build();

        String str = node.toString();

        assertTrue(str.contains("snapshotElement=" + snapshot.toString()));
        assertTrue(str.contains("localName=myNode"));
        assertTrue(str.contains("sliceName=Optional[mySlice]"));
    }

    /* ----------------------------------------------------------------------
     * 5. getChildren / getSlices return immutable copies
     * ---------------------------------------------------------------------- */

    @Test
    public void testChildrenListIsImmutable() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        ElementTreeNode child = buildNode("child", Optional.empty(),
                elementDef("child-id", Optional.empty()));
        parent.addChild(child);

        ImmutableList<IElementTreeNode> children = parent.getChildren();
        try {
            children.add(buildNode("another", Optional.empty(),
                    elementDef("another-id", Optional.empty())));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSlicesListIsImmutable() {
        ElementTreeNode parent = buildNode("parent", Optional.empty(),
                elementDef("parent-id", Optional.empty()));
        ElementTreeNode slice = buildNode("sliceNode",
                Optional.of("sliceA"),
                elementDef("slice-id", Optional.empty()));
        parent.addSlice(slice);

        ImmutableList<IElementTreeNode> slices = parent.getSlices();
        try {
            slices.add(buildNode("anotherSlice",
                    Optional.of("sliceB"),
                    elementDef("another-id", Optional.empty())));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
