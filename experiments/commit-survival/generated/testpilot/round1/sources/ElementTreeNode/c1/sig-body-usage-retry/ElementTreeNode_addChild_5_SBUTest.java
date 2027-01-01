package de.fhlintstone.fhir.elements;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class ElementTreeNode_addChild_5_SBUTest {

    @Test
    public void testAddChild() throws Exception {
        // build the node under test using its only (all-args) constructor
        ElementTreeNode node = new ElementTreeNode(
                Mockito.mock(IElementTree.class),
                Mockito.mock(IElementDefinitionAccessor.class),
                "parentNode",
                Optional.<String>empty(),
                Optional.<IElementDefinitionAccessor>empty(),
                Optional.<IElementDefinitionAccessor>empty(),
                Mockito.mock(ElementBaseRelationship.class),
                Optional.<IElementTreeNode>empty());

        IElementTreeNode child = Mockito.mock(IElementTreeNode.class);
        Mockito.when(child.getLocalName()).thenReturn("childElement");

        Collection<?> childrenBefore = readChildNodes(node);
        int sizeBefore = (childrenBefore == null) ? 0 : childrenBefore.size();

        // exercise the method under test
        node.addChild(child);

        Collection<?> childrenAfter = readChildNodes(node);
        assertNotNull("childNodes must not be null after addChild", childrenAfter);

        // the node has been appended to the child list
        assertThat(childrenAfter.size(), Matchers.equalTo(sizeBefore + 1));
        assertTrue("childNodes must contain the added node", childrenAfter.contains(child));
        assertSame(child, childrenAfter.iterator().next());

        // the local name of the added node is used to invalidate the cached lookup
        Mockito.verify(child, Mockito.atLeastOnce()).getLocalName();
    }

    /**
     * Reads the internal child collection of the given tree node by reflection so that the
     * test does not depend on a specific (possibly protected) accessor method.
     */
    private static Collection<?> readChildNodes(Object target) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("childNodes");
                field.setAccessible(true);
                Object value = field.get(target);
                if (value instanceof Collection) {
                    return (Collection<?>) value;
                }
                return null;
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new IllegalStateException("No 'childNodes' field found on " + target.getClass());
    }
}
