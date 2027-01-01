// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class ElementTree_visitAllNodes_3_SBTest {

    @Test
    public void testVisitAllNodes() throws Exception {
        final ImmutableList<IElementTreeNode> noChildren = ImmutableList.of();

        //      root
        //       |-- children : child -- children : leaf
        //       |-- slices   : slice
        final IElementTreeNode leaf = node(noChildren, noChildren);
        final IElementTreeNode child = node(ImmutableList.of(leaf), noChildren);
        final IElementTreeNode slice = node(noChildren, noChildren);
        final IElementTreeNode root = node(ImmutableList.of(child), ImmutableList.of(slice));

        final ElementTree tree = treeWithRoot(root);

        final List<IElementTreeNode> visitedNodes = new ArrayList<>();
        final Consumer<IElementTreeNode> visitor = visitedNodes::add;

        tree.visitAllNodes(visitor);

        // every node of the tree is handed to the visitor exactly once,
        // starting at the root and continuing with the children before the slices
        assertThat(visitedNodes, Matchers.contains(root, child, slice, leaf));
        assertEquals(4, visitedNodes.size());
        assertSame(root, visitedNodes.get(0));
        assertEquals(1, Collections.frequency(visitedNodes, root));
        assertEquals(1, Collections.frequency(visitedNodes, child));
        assertEquals(1, Collections.frequency(visitedNodes, slice));
        assertEquals(1, Collections.frequency(visitedNodes, leaf));

        // a root without children and without slices is the only node being visited
        final IElementTreeNode lonelyRoot = node(noChildren, noChildren);
        final List<IElementTreeNode> lonelyVisitedNodes = new ArrayList<>();
        treeWithRoot(lonelyRoot).visitAllNodes(lonelyVisitedNodes::add);

        assertThat(lonelyVisitedNodes, Matchers.contains(lonelyRoot));
        assertSame(lonelyRoot, lonelyVisitedNodes.get(0));
    }

    private static IElementTreeNode node(final List<IElementTreeNode> children, final List<IElementTreeNode> slices) {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        // getChildren()/getSlices() are typed as ImmutableList -> hand out ImmutableLists
        Mockito.doReturn(ImmutableList.copyOf(children)).when(node).getChildren();
        Mockito.doReturn(ImmutableList.copyOf(slices)).when(node).getSlices();
        return node;
    }

    private static ElementTree treeWithRoot(final IElementTreeNode root) throws Exception {
        final ElementTree tree = Mockito.mock(ElementTree.class, Mockito.CALLS_REAL_METHODS);
        final Field rootNodeField = findRootNodeField(ElementTree.class);
        assertNotNull("ElementTree is expected to hold its root node in a field of type IElementTreeNode", rootNodeField);
        rootNodeField.setAccessible(true);
        rootNodeField.set(tree, root);
        return tree;
    }

    private static Field findRootNodeField(final Class<?> type) {
        final Field byName = findField(type, "rootNode");
        if (byName != null) {
            return byName;
        }
        for (final String candidate : new String[]{"root", "myRoot", "m_root", "theRoot"}) {
            final Field field = findField(type, candidate);
            if (field != null) {
                return field;
            }
        }
        // fall back to any instance field able to hold an element tree node
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (final Field field : current.getDeclaredFields()) {
                if (!field.isSynthetic()
                        && !Modifier.isStatic(field.getModifiers())
                        && IElementTreeNode.class.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    private static Field findField(final Class<?> type, final String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
