package de.fhlintstone.fhir.elements;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTreeNode_addChild_5_SBUTest {

    /**
     * Creates a fresh, empty ElementTreeNode instance.
     */
    private static ElementTreeNode newNode() throws Exception {
        Constructor<ElementTreeNode> ctor = ElementTreeNode.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    /**
     * Reads the internal child node collection of the given node (searches the whole
     * class hierarchy so that an inherited field is found as well).
     */
    @SuppressWarnings("unchecked")
    private static Collection<IElementTreeNode> childNodes(ElementTreeNode node) throws Exception {
        for (Class<?> c = node.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField("childNodes");
                field.setAccessible(true);
                Object value = field.get(node);
                assertNotNull("the childNodes collection must be initialised", value);
                assertTrue("childNodes must be a Collection but was " + value.getClass().getName(),
                        value instanceof Collection);
                return (Collection<IElementTreeNode>) value;
            } catch (NoSuchFieldException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        fail("could not locate the 'childNodes' field of " + node.getClass().getName());
        return null;
    }

    @Test
    public void testAddChild() throws Exception {
        ElementTreeNode node = newNode();

        IElementTreeNode first = Mockito.mock(IElementTreeNode.class);
        Mockito.when(first.getLocalName()).thenReturn("first");
        IElementTreeNode second = Mockito.mock(IElementTreeNode.class);
        Mockito.when(second.getLocalName()).thenReturn("second");

        // precondition: a newly created node has no children
        assertEquals("a fresh node must not contain any child", 0, childNodes(node).size());

        // --- add the first child -------------------------------------------------
        node.addChild(first);

        Collection<IElementTreeNode> afterFirst = childNodes(node);
        assertThat("the added child must be stored in the child node collection",
                afterFirst, Matchers.hasSize(1));
        assertSame("the stored child must be the very node that was passed in",
                first, afterFirst.iterator().next());
        // the local name of the child is used to invalidate the child-by-local-name cache
        Mockito.verify(first).getLocalName();

        // --- add a second child --------------------------------------------------
        node.addChild(second);

        Collection<IElementTreeNode> afterSecond = childNodes(node);
        assertThat("both children must be stored in the child node collection",
                afterSecond, Matchers.hasSize(2));

        List<IElementTreeNode> ordered = new ArrayList<>(afterSecond);
        assertSame("children must be kept in insertion order", first, ordered.get(0));
        assertSame("children must be kept in insertion order", second, ordered.get(1));
        Mockito.verify(second).getLocalName();

        // the previously added child is still present
        assertThat(childNodes(node), Matchers.hasItems(first, second));
    }
}
