// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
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
        } catch (RuntimeException expected) {
            // expected - the node is not added as a slice
        }

        assertEquals("a node without a slice name must not be added", 1, sliceNodes(elementTreeNode).size());
    }

    /**
     * Creates the node under test without depending on the concrete constructor signature
     * of {@link ElementTreeNode}.
     */
    private static ElementTreeNode newElementTreeNode() throws Exception {
        final IElementDefinitionAccessor accessor = smartMock(IElementDefinitionAccessor.class);

        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ElementTreeNode.class.getDeclaredConstructors()));
        constructors.sort((left, right) ->
                Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length));

        Throwable lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            Object[] arguments = argumentsFor(constructor.getParameterTypes(), accessor);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ElementTreeNode) constructor.newInstance(arguments);
            } catch (Throwable failure) {
                lastFailure = failure;
                // try the next candidate constructor
            }
        }

        // last resort: create an instance without running any constructor
        ElementTreeNode instance = instanceWithoutConstructor();
        if (instance != null) {
            initialize(instance, accessor);
            return instance;
        }

        throw new IllegalStateException(
                "Could not create an instance of " + ElementTreeNode.class.getName(), lastFailure);
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes, IElementDefinitionAccessor accessor) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Object argument = argumentFor(parameterTypes[i], accessor);
            if (argument == null && parameterTypes[i].isPrimitive()) {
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
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isInterface()) {
            return mockOrNull(type);
        }
        if (!Modifier.isAbstract(type.getModifiers())) {
            try {
                Constructor<?> defaultConstructor = type.getDeclaredConstructor();
                defaultConstructor.setAccessible(true);
                return defaultConstructor.newInstance();
            } catch (Throwable ignored) {
                // fall through to mocking
            }
        }
        return mockOrNull(type);
    }

    private static Object mockOrNull(Class<?> type) {
        try {
            return mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static <T> T smartMock(Class<T> type) {
        return type.cast(mock(type, new SmartAnswer()));
    }

    /**
     * An answer that never returns {@code null} for "simple" return types, so that constructors
     * which dereference the results of the accessor do not fail with a NullPointerException.
     */
    private static final class SmartAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            return defaultValue(method.getReturnType());
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('e');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == String.class) {
            return "element";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == Object.class) {
            return null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            try {
                return mock(type, new SmartAnswer());
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * Creates an instance of the node under test without invoking any of its constructors.
     */
    private static ElementTreeNode instanceWithoutConstructor() {
        try {
            return Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Initializes the (missing) state of an instance that was created without a constructor.
     */
    private static void initialize(ElementTreeNode elementTreeNode, IElementDefinitionAccessor accessor) {
        for (Class<?> type = elementTreeNode.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(elementTreeNode) != null) {
                        continue;
                    }
                    Class<?> fieldType = field.getType();
                    if (Set.class.isAssignableFrom(fieldType)) {
                        field.set(elementTreeNode, new LinkedHashSet<Object>());
                    } else if (Collection.class.isAssignableFrom(fieldType)) {
                        field.set(elementTreeNode, new ArrayList<Object>());
                    } else if (Map.class.isAssignableFrom(fieldType)) {
                        field.set(elementTreeNode, new HashMap<Object, Object>());
                    } else if (IElementDefinitionAccessor.class.isAssignableFrom(fieldType)) {
                        field.set(elementTreeNode, accessor);
                    }
                } catch (Throwable ignored) {
                    // ignore fields that cannot be initialized
                }
            }
        }
    }

    /**
     * Reads the internal collection of slice nodes of the given tree node.
     */
    private static List<?> sliceNodes(ElementTreeNode elementTreeNode) throws Exception {
        List<?> sliceNodes = readField(elementTreeNode, "sliceNodes");
        if (sliceNodes != null) {
            return sliceNodes;
        }

        for (Class<?> type = elementTreeNode.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getName().toLowerCase().contains("slice")) {
                    continue;
                }
                List<?> value = readField(field, elementTreeNode);
                if (value != null) {
                    return value;
                }
            }
        }
        throw new AssertionError("ElementTreeNode does not expose a 'sliceNodes' field");
    }

    private static List<?> readField(Object target, String fieldName) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            try {
                return readField(type.getDeclaredField(fieldName), target);
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        return null;
    }

    private static List<?> readField(Field field, Object target) {
        try {
            field.setAccessible(true);
            Object value = field.get(target);
            if (value == null) {
                return null;
            }
            if (value instanceof Collection) {
                return new ArrayList<Object>((Collection<?>) value);
            }
            if (value instanceof Map) {
                return new ArrayList<Object>(((Map<?, ?>) value).values());
            }
            if (value.getClass().isArray()) {
                int length = Array.getLength(value);
                List<Object> result = new ArrayList<Object>(length);
                for (int i = 0; i < length; i++) {
                    result.add(Array.get(value, i));
                }
                return result;
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
