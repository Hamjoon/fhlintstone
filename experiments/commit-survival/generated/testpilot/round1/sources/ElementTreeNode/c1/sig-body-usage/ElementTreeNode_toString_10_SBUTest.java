// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;

public class ElementTreeNode_toString_10_SBUTest {

    private static final String LOCAL_NAME = "Patient.name";
    private static final String SLICE_NAME = "official";

    @Test
    public void testToString() throws Exception {
        ElementTreeNode node = newNode();

        // make the rendered state of the node predictable
        writeField(node, "localName", LOCAL_NAME);
        writeField(node, "sliceName", SLICE_NAME);

        String result = node.toString();

        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.startsWith("ElementTreeNode [snapshotElement="));
        assertThat(result, Matchers.containsString(", localName=" + LOCAL_NAME + ", sliceName=" + SLICE_NAME + "]"));
        assertThat(result, Matchers.endsWith("]"));
    }

    /**
     * Creates a node instance without depending on a single concrete constructor signature:
     * every declared constructor is tried (simplest one first) and filled with neutral values.
     */
    private static ElementTreeNode newNode() {
        Constructor<?>[] constructors = ElementTreeNode.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (first, second) -> Integer.compare(first.getParameterCount(), second.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                int stringArgument = 0;
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = sample(parameterTypes[i], stringArgument++);
                }
                return (ElementTreeNode) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }

        return Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object sample(Class<?> type, int stringArgument) {
        if (type == String.class) {
            return stringArgument == 0 ? LOCAL_NAME : SLICE_NAME;
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == char.class || type == Character.class) {
            return '\0';
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        return null;
    }

    private static void writeField(Object target, String name, Object value) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                // continue with the next superclass
            } catch (IllegalAccessException | IllegalArgumentException ignored) {
                return;
            }
        }
    }
}
