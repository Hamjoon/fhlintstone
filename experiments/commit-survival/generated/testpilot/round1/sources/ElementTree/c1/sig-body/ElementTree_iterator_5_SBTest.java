// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests {@link ElementTree#iterator()}.
 */
public class ElementTree_iterator_5_SBTest {

    /** Safety net so a broken traversal cannot hang the test run forever. */
    private static final int MAX_VISITED_NODES = 10000;

    /** Sentinel used when no dummy value can be produced for a parameter type. */
    private static final Object UNSUPPORTED = new Object();

    @Test
    public void testIterator() throws Exception {
        ElementTree tree = newElementTree();

        Iterator<IElementTreeNode> iterator = tree.iterator();

        // iterator() must always hand out a usable iterator ...
        assertNotNull("iterator() must never return null", iterator);

        // ... and every call has to create a brand new iterator over the tree
        assertNotSame("every call to iterator() must return a new iterator",
                iterator, tree.iterator());

        // Walking the returned iterator must terminate and must only deliver nodes
        int visited = 0;
        while (iterator.hasNext()) {
            IElementTreeNode node = iterator.next();
            assertNotNull("the iterator must not deliver null nodes", node);
            visited++;
            assertTrue("iterator() does not seem to terminate (visited " + visited + " nodes)",
                    visited <= MAX_VISITED_NODES);
        }
    }

    /**
     * Creates an {@code ElementTree} instance by invoking the "smallest" available
     * constructor with dummy/mock arguments.
     */
    private static ElementTree newElementTree() throws Exception {
        Constructor<?>[] constructors = ElementTree.class.getDeclaredConstructors();
        Comparator<Constructor<?>> byParameterCount =
                (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount());
        Arrays.sort(constructors, byParameterCount);

        List<String> failures = new ArrayList<String>();
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                Object argument = dummyValueFor(parameterTypes[i]);
                if (argument == UNSUPPORTED) {
                    usable = false;
                    break;
                }
                arguments[i] = argument;
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                ElementTree tree = (ElementTree) constructor.newInstance(arguments);
                seedMissingRootNode(tree);
                return tree;
            } catch (Exception e) {
                failures.add(constructor.toString() + " -> " + e);
            }
        }
        throw new IllegalStateException("Could not create an ElementTree instance: " + failures);
    }

    /** Builds a dummy value suitable for the given parameter type. */
    private static Object dummyValueFor(Class<?> type) {
        if (type.isInterface()) {
            return mockOf(type);
        }
        if (type == String.class) {
            return "";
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
            return Character.valueOf('\0');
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
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (!type.isPrimitive()) {
            return mockOf(type);
        }
        return UNSUPPORTED;
    }

    private static Object mockOf(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return UNSUPPORTED;
        }
    }

    /** Makes sure the tree owns a root node so that the iterator can be exercised. */
    private static void seedMissingRootNode(ElementTree tree) {
        for (Field field : ElementTree.class.getDeclaredFields()) {
            if (!IElementTreeNode.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                field.setAccessible(true);
                if (field.get(tree) == null) {
                    field.set(tree, Mockito.mock(IElementTreeNode.class));
                }
            } catch (Exception ignored) {
                // not essential - the tree stays usable either way
            }
        }
    }
}
