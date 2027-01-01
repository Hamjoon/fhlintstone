// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class ElementTreeNode_toString_10_SBUTest {

    private static final String LOCAL_NAME = "Patient.name";
    private static final String SLICE_NAME = "official";

    /**
     * Every collaborator handed to the node answers in a predictable way, so that the
     * rendered state (no matter whether it is read from a field or from the snapshot
     * element) always contains the expected local- and slice-name.
     */
    private static final Answer<Object> PREDICTABLE_STUB = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Object mock = invocation.getMock();
            String methodName = method.getName();
            int parameterCount = method.getParameterCount();
            Class<?> declaringClass = method.getDeclaringClass();

            if (declaringClass == Object.class) {
                if (parameterCount == 0 && "toString".equals(methodName)) {
                    return "Mock for " + mock.getClass() + ", hashCode: " + System.identityHashCode(mock);
                }
                if (parameterCount == 0 && "hashCode".equals(methodName)) {
                    return System.identityHashCode(mock);
                }
                if (parameterCount == 1 && "equals".equals(methodName)) {
                    Object argument = invocation.getArguments()[0];
                    return argument == mock;
                }
            }
            return predictReturnValue(method);
        }
    };

    @Test
    public void testToString() throws Exception {
        ElementTreeNode node = newNode();

        // make the rendered state of the node predictable
        writeAnyField(node, LOCAL_NAME, "localName", "local");
        writeAnyField(node, SLICE_NAME, "sliceName", "slice");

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
            return Mockito.mock(type, PREDICTABLE_STUB);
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

    private static Object predictReturnValue(Method method) {
        Class<?> type = method.getReturnType();
        String name = method.getName().toLowerCase(Locale.ROOT);

        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == String.class) {
            if (name.contains("slice")) {
                return SLICE_NAME;
            }
            if (name.contains("local") || name.contains("name")) {
                return LOCAL_NAME;
            }
            return "";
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
            return ' ';
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }
        if (Map.class.isAssignableFrom(type)) {
            return Collections.emptyMap();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return Collections.emptyList();
        }
        if (!type.isPrimitive() && !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type, PREDICTABLE_STUB);
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    private static void writeAnyField(Object target, Object value, String... candidateNames) {
        for (String candidate : candidateNames) {
            if (writeField(target, candidate, value)) {
                return;
            }
        }
    }

    private static boolean writeField(Object target, String name, Object value) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return true;
            } catch (NoSuchFieldException ignored) {
                // continue with the next superclass
            } catch (IllegalAccessException | IllegalArgumentException ignored) {
                return false;
            }
        }
        return false;
    }
}
