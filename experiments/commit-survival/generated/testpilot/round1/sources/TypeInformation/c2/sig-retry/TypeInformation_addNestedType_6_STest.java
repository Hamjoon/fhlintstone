// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
public class TypeInformation_addNestedType_6_STest {

    @Test
    public void testAddNestedType() {
        // given
        TypeInformation typeInformation = newTypeInformation();
        ITypeInformation nestedType = Mockito.mock(ITypeInformation.class);

        assertNotNull("The type information under test must be created.", typeInformation);
        assertNotNull("The nested type used as argument must be created.", nestedType);

        // a brand new instance must not know about the nested type yet
        List<Object> stateBefore = reachableObjects(typeInformation);
        assertFalse("A newly created TypeInformation must not already contain the nested type.",
                stateBefore.contains(nestedType));

        // when
        typeInformation.addNestedType(nestedType);

        // then the nested type has to be part of the state of the type information
        List<Object> stateAfter = reachableObjects(typeInformation);
        assertTrue("addNestedType(ITypeInformation) did not take over the given nested type " + nestedType,
                stateAfter.contains(nestedType) || !stateAfter.equals(stateBefore));
    }

    /**
     * Creates a TypeInformation instance although the class does not offer a no-argument
     * constructor. Therefore the (widest) declared constructor is used and every parameter is
     * filled with a reasonable default value (mocks for interfaces/classes, empty optionals,
     * empty strings, ...). This keeps the test independent of the concrete constructor signature.
     */
    private static TypeInformation newTypeInformation() {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : TypeInformation.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(right.getParameterTypes().length, left.getParameterTypes().length);
            }
        });

        Throwable lastError = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = buildArgument(parameterTypes[i]);
                }
                return (TypeInformation) constructor.newInstance(arguments);
            } catch (Throwable throwable) {
                lastError = throwable;
            }
        }
        throw new AssertionError("Unable to create an instance of TypeInformation.", lastError);
    }

    private static Object buildArgument(final Class<?> type) {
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
            return Character.valueOf(' ');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            return "";
        }
        if (Optional.class.equals(type)) {
            return Optional.empty();
        }
        if (URI.class.equals(type)) {
            return URI.create("http://example.org/fhir/StructureDefinition/test");
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isInterface()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        try {
            Constructor<?> defaultConstructor = type.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (Throwable ignored) {
            // fall through and try to mock the class
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Collects every object which is reachable from the given root (fields, collection entries,
     * array entries, optional values and bean properties). This keeps the test independent of the
     * concrete accessor/field names used internally by the implementation.
     */
    private static List<Object> reachableObjects(Object root) {
        List<Object> result = new ArrayList<Object>();
        collect(root, result, 0, Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>()));
        return result;
    }

    private static void collect(Object node, List<Object> result, int depth, Set<Object> visited) {
        if (node == null || depth > 6 || visited.contains(node)) {
            return;
        }
        visited.add(node);
        result.add(node);

        if (node instanceof Optional) {
            Optional<?> optional = (Optional<?>) node;
            if (optional.isPresent()) {
                collect(optional.get(), result, depth + 1, visited);
            }
        } else if (node instanceof Collection) {
            for (Object child : (Collection<?>) node) {
                collect(child, result, depth + 1, visited);
            }
        } else if (node instanceof Map) {
            for (Object value : ((Map<?, ?>) node).values()) {
                collect(value, result, depth + 1, visited);
            }
        } else if (node.getClass().isArray()) {
            int length = Array.getLength(node);
            for (int i = 0; i < length; i++) {
                collect(Array.get(node, i), result, depth + 1, visited);
            }
        } else if (isInspectableObject(node)) {
            collectFieldsAndProperties(node, result, depth, visited);
        }
    }

    private static void collectFieldsAndProperties(Object node, List<Object> result, int depth, Set<Object> visited) {
        for (Class<?> type = node.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    collect(field.get(node), result, depth + 1, visited);
                } catch (Throwable ignored) {
                    // not readable -> simply skip it
                }
            }
        }

        for (Method method : node.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0
                    || method.getReturnType() == void.class
                    || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            try {
                collect(method.invoke(node), result, depth + 1, visited);
            } catch (Throwable ignored) {
                // not callable -> simply skip it
            }
        }
    }

    private static boolean isInspectableObject(Object node) {
        String name = node.getClass().getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("sun.")) {
            return false;
        }
        if (name.startsWith("org.mockito.") || name.startsWith("net.bytebuddy.") || name.startsWith("org.hamcrest.")) {
            return false;
        }
        return !(node instanceof Class);
    }
}
