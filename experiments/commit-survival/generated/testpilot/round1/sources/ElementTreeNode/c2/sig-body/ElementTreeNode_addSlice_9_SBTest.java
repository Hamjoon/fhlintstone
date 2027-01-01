// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Tests for de.fhlintstone.fhir.elements.ElementTreeNode#addSlice(IElementTreeNode)
public class ElementTreeNode_addSlice_9_SBTest {

    private static final String SLICE_NAME = "testSlice";

    @Test
    public void testAddSlice() throws Exception {
        ElementTreeNode elementTreeNode = newElementTreeNode();

        // a node that carries a slice name can be added as a slice
        IElementTreeNode sliceNode = mock(IElementTreeNode.class);
        when(sliceNode.getSliceName()).thenReturn(Optional.of(SLICE_NAME));

        elementTreeNode.addSlice(sliceNode);

        List<?> sliceNodes = sliceNodes(elementTreeNode);
        assertEquals("the added slice should be the only slice node", 1, sliceNodes.size());
        assertSame(sliceNode, sliceNodes.get(0));
        assertTrue("the slice node should be contained in the slice nodes", sliceNodes.contains(sliceNode));

        // a node without a slice name must be rejected and must not be stored
        IElementTreeNode nodeWithoutSliceName = mock(IElementTreeNode.class);
        when(nodeWithoutSliceName.getSliceName()).thenReturn(Optional.empty());

        try {
            elementTreeNode.addSlice(nodeWithoutSliceName);
            fail("addSlice(...) must reject nodes without a slice name");
        } catch (IllegalArgumentException expected) {
            // expected - the node is not added as a slice
        }

        assertEquals("a node without a slice name must not be added", 1, sliceNodes(elementTreeNode).size());
    }

    /**
     * Creates the node under test without depending on the concrete constructor signature
     * of {@link ElementTreeNode}.
     */
    private static ElementTreeNode newElementTreeNode() throws Exception {
        final IElementDefinitionAccessor accessor = mock(IElementDefinitionAccessor.class);

        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ElementTreeNode.class.getDeclaredConstructors()));
        constructors.sort((left, right) ->
                Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length));

        for (Constructor<?> constructor : constructors) {
            Object[] arguments = argumentsFor(constructor.getParameterTypes(), accessor);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ElementTreeNode) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException("Could not create an instance of " + ElementTreeNode.class.getName());
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes, IElementDefinitionAccessor accessor) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Object argument = argumentFor(parameterTypes[i], accessor);
            if (argument == null) {
                return null;
            }
            arguments[i] = argument;
        }
        return arguments;
    }

    private static Object argumentFor(Class<?> type, IElementDefinitionAccessor accessor) {
        if (IElementDefinitionAccessor.class.isAssignableFrom(type)) {
            return accessor;
        }
        if (type == String.class) {
            return "element";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('e');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type.isInterface()) {
            return mock(type);
        }
        return null;
    }

    /**
     * Reads the internal collection of slice nodes of the given tree node.
     */
    private static List<?> sliceNodes(ElementTreeNode elementTreeNode) throws Exception {
        for (Class<?> type = elementTreeNode.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("sliceNodes");
                field.setAccessible(true);
                Object value = field.get(elementTreeNode);
                assertTrue("the slice nodes should be held in a collection", value instanceof Collection);
                return new ArrayList<Object>((Collection<?>) value);
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        throw new AssertionError("ElementTreeNode does not expose a 'sliceNodes' field");
    }
}
