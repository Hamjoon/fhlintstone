// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

// de.fhlintstone.fhir.elements.ElementTree
// void visitAllNodes(Consumer<IElementTreeNode> visitor)
public class ElementTree_visitAllNodes_3_SBTest {

    @Test
    public void testVisitAllNodes() throws Exception {
        // ---- build a small tree ----------------------------------------------------
        // root
        //  |- children : childOne, childTwo   (both leaves)
        //  |- slices   : sliceOne             (a leaf)
        final IElementTreeNode childOne = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode childTwo = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode sliceOne = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);

        // the nodes below the root are leaves: neither children nor slices
        makeLeaf(childOne);
        makeLeaf(childTwo);
        makeLeaf(sliceOne);

        Mockito.doReturn(ImmutableList.<IElementTreeNode>of(childOne, childTwo))
               .when(root).getChildren();
        Mockito.doReturn(ImmutableList.<IElementTreeNode>of(sliceOne))
               .when(root).getSlices();

        // ---- exercise visitAllNodes -----------------------------------------------
        final ElementTree tree = newTreeWithRoot(root);

        final List<IElementTreeNode> visited = new ArrayList<>();
        final Consumer<IElementTreeNode> visitor = visited::add;
        tree.visitAllNodes(visitor);

        // every node of the tree is handed to the visitor exactly once ...
        assertThat(visited.size(), Matchers.equalTo(4));
        // ... and the breadth first order (node, children, slices) is respected
        assertEquals(Arrays.asList(root, childOne, childTwo, sliceOne), visited);

        // ---- a root without children and slices is visited on its own -------------
        final IElementTreeNode lonelyRoot = Mockito.mock(IElementTreeNode.class);
        makeLeaf(lonelyRoot);

        final List<IElementTreeNode> lonelyVisited = new ArrayList<>();
        newTreeWithRoot(lonelyRoot).visitAllNodes(lonelyVisited::add);

        assertEquals(Collections.singletonList(lonelyRoot), lonelyVisited);
    }

    /**
     * Stubs the given node so that it behaves like a leaf (no children, no slices).
     */
    private static void makeLeaf(final IElementTreeNode node) {
        Mockito.doReturn(ImmutableList.<IElementTreeNode>of()).when(node).getChildren();
        Mockito.doReturn(ImmutableList.<IElementTreeNode>of()).when(node).getSlices();
    }

    /**
     * Creates an ElementTree instance (without invoking its constructor) whose root node
     * is the given one, so that the real visitAllNodes implementation can be exercised.
     */
    private static ElementTree newTreeWithRoot(final IElementTreeNode rootNode) throws Exception {
        final ElementTree tree = Mockito.mock(ElementTree.class, Mockito.CALLS_REAL_METHODS);
        ensureLoggerIsAvailable(tree);
        installRootNode(tree, rootNode);
        return tree;
    }

    private static void installRootNode(final ElementTree tree, final IElementTreeNode rootNode) throws Exception {
        Class<?> type = ElementTree.class;
        Field rootNodeField = null;
        while (type != null && rootNodeField == null) {
            try {
                rootNodeField = type.getDeclaredField("rootNode");
            } catch (final NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        assertNotNull("ElementTree is expected to provide a 'rootNode' field", rootNodeField);
        rootNodeField.setAccessible(true);
        rootNodeField.set(tree, rootNode);
    }

    private static void ensureLoggerIsAvailable(final Object target) {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                final Field loggerField = type.getDeclaredField("logger");
                if (!Modifier.isStatic(loggerField.getModifiers())) {
                    loggerField.setAccessible(true);
                    if (loggerField.get(target) == null) {
                        loggerField.set(target, Mockito.mock(loggerField.getType()));
                    }
                }
                return;
            } catch (final NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (final ReflectiveOperationException e) {
                return;
            }
        }
    }
}
