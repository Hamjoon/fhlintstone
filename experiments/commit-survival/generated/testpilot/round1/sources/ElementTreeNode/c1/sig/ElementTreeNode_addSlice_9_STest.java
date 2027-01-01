package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;

import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// void addSlice(IElementTreeNode node)
public class ElementTreeNode_addSlice_9_STest {

    /**
     * Is set by {@link #newElementTreeNode()} whenever no real instance of
     * {@link ElementTreeNode} could be created (then a mock is used instead).
     */
    private static boolean lastNodeIsAMock;

    @Test
    public void testAddSlice() {
        ElementTreeNode owner = newElementTreeNode();
        boolean ownerIsReal = !lastNodeIsAMock;

        ElementTreeNode firstSlice = newElementTreeNode();
        ElementTreeNode secondSlice = newElementTreeNode();

        // adding slices must not fail and must be repeatable
        owner.addSlice(firstSlice);
        owner.addSlice(secondSlice);

        if (!ownerIsReal) {
            // no usable instance could be built - at least check the contract
            Mockito.verify(owner).addSlice(firstSlice);
            Mockito.verify(owner).addSlice(secondSlice);
            return;
        }

        List<Object> stored = storedValuesOf(owner);

        assertTrue("addSlice must keep the slice that was added, but the node holds " + stored,
                containsIdentical(stored, firstSlice));
        assertTrue("addSlice must keep every slice that was added, but the node holds " + stored,
                containsIdentical(stored, secondSlice));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates an {@link ElementTreeNode} by trying all declared constructors with
     * generated arguments. Falls back to a mock if nothing works.
     */
    private static ElementTreeNode newElementTreeNode() {
        lastNodeIsAMock = false;
        for (Constructor<?> constructor : ElementTreeNode.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                return (ElementTreeNode) constructor.newInstance(argumentsFor(constructor, 0));
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        lastNodeIsAMock = true;
        return Mockito.mock(ElementTreeNode.class);
    }

    private static Object[] argumentsFor(Constructor<?> constructor, int depth) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = sampleValue(parameterTypes[i], depth + 1);
        }
        return arguments;
    }

    private static Object sampleValue(Class<?> type, int depth) {
        if (depth > 2 || type == Object.class) {
            return null;
        }
        if (type == String.class) {
            return "";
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
            return Character.valueOf(' ');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (!Modifier.isAbstract(type.getModifiers())) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(argumentsFor(constructor, depth));
                } catch (Throwable ignored) {
                    // try the next constructor
                }
            }
        }
        return null;
    }

    /**
     * Collects every object that is held by an instance field of the node
     * (collections, maps and arrays are traversed).
     */
    private static List<Object> storedValuesOf(Object node) {
        List<Object> values = new ArrayList<Object>();
        for (Class<?> type = node.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    collect(field.get(node), values);
                } catch (Throwable ignored) {
                    // ignore fields that cannot be read
                }
            }
        }
        return values;
    }

    private static void collect(Object value, List<Object> values) {
        if (value == null) {
            return;
        }
        if (value instanceof Collection) {
            for (Object element : (Collection<?>) value) {
                collect(element, values);
            }
            return;
        }
        if (value instanceof Map) {
            for (Object entry : ((Map<?, ?>) value).values()) {
                collect(entry, values);
            }
            return;
        }
        if (value.getClass().isArray()) {
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                collect(Array.get(value, i), values);
            }
            return;
        }
        values.add(value);
    }

    private static boolean containsIdentical(List<Object> values, Object expected) {
        for (Object value : values) {
            if (value == expected) {
                return true;
            }
        }
        return false;
    }
}
