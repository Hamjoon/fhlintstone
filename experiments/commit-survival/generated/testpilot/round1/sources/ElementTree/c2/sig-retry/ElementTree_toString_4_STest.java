// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

// de.fhlintstone.fhir.elements.ElementTree
// public String toString()
public class ElementTree_toString_4_STest {

    /**
     * ElementTree has no no-arg constructor (it requires one or two
     * IStructureDefinitionAccessor instances), therefore the instance under
     * test is created reflectively. All interface parameters are filled with
     * dynamically generated stubs so that the constructor can run without
     * knowing anything about the concrete accessor implementations.
     */
    private static ElementTree newElementTree() {
        Constructor<?>[] constructors = ElementTree.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        List<String> problems = new ArrayList<String>();
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    Class<?> type = parameterTypes[i];
                    arguments[i] = type.isInterface() ? stubOf(type) : defaultValueOf(type);
                }
                return (ElementTree) constructor.newInstance(arguments);
            } catch (Throwable t) {
                problems.add(constructor + " failed with " + t);
            }
        }
        fail("Unable to create an ElementTree instance for this test: " + problems);
        return null; // not reached
    }

    private static Object stubOf(final Class<?> interfaceType) {
        ClassLoader loader = interfaceType.getClassLoader();
        if (loader == null) {
            loader = ElementTree.class.getClassLoader();
        }
        return Proxy.newProxyInstance(loader, new Class<?>[]{interfaceType}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("toString".equals(name)) {
                    return "stub:" + interfaceType.getSimpleName();
                }
                if ("hashCode".equals(name)) {
                    return Integer.valueOf(System.identityHashCode(proxy));
                }
                if ("equals".equals(name)) {
                    return Boolean.valueOf(proxy == (args == null || args.length == 0 ? null : args[0]));
                }
                return defaultValueOf(method.getReturnType());
            }
        });
    }

    private static Object defaultValueOf(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type == String.class) {
            return "";
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Iterable.class.isAssignableFrom(type)) {
            return Collections.emptyList();
        }
        if (SetHelper.isSet(type)) {
            return new HashSet<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new LinkedHashMap<Object, Object>();
        }
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static final class SetHelper {
        static boolean isSet(Class<?> type) {
            return java.util.Set.class.isAssignableFrom(type);
        }
    }

    @Test
    public void testToString() {
        // Arrange: a freshly created element tree
        ElementTree tree = newElementTree();

        // Act
        String result = tree.toString();

        // Assert: toString() must deliver a usable, non-null textual
        // representation of the tree and must be stable across calls
        assertNotNull("toString() must never return null", result);
        assertTrue("toString() must return a String value", result instanceof String);
        assertEquals("repeated invocations must yield the same representation",
                result, tree.toString());
    }
}
