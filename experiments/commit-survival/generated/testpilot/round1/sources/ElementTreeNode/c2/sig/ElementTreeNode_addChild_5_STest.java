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
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// de.fhlintstone.fhir.elements.ElementTreeNode
// void addChild(IElementTreeNode node)
public class ElementTreeNode_addChild_5_STest {

    /** Maximum depth of the object graph that is inspected while looking for the stored child. */
    private static final int MAX_DEPTH = 4;

    /** Safety limit so that the inspection can never run endlessly. */
    private static final int MAX_INSPECTED_OBJECTS = 20000;

    @Test
    public void testAddChild() throws Exception {
        ElementTreeNode node = createNode();
        assertNotNull("An ElementTreeNode instance could not be created", node);

        Method addChild = findAddChildMethod();
        assertNotNull("ElementTreeNode#addChild(..) could not be resolved", addChild);

        Class<?> childType = addChild.getParameterTypes()[0];
        Object child = createChild(childType);
        assertNotNull("The child node could not be created", child);

        // exercise the method under test
        addChild.invoke(node, child);

        // the added node must now be reachable from the node it was added to
        Iterable<Object> reachable = reachableObjects(node);
        assertThat("addChild(..) did not store the given child node",
                reachable, Matchers.hasItem(child));
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Creates an ElementTreeNode instance: the no arg constructor is preferred, otherwise
     * the first constructor whose parameters can be satisfied with mocks is used.
     */
    private static ElementTreeNode createNode() {
        Constructor<?>[] constructors = ElementTreeNode.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterTypes().length == 0) {
                ElementTreeNode node = instantiate(constructor);
                if (node != null) {
                    return node;
                }
            }
        }
        for (Constructor<?> constructor : constructors) {
            Object[] arguments = mockArguments(constructor.getParameterTypes());
            if (arguments != null) {
                ElementTreeNode node = instantiate(constructor, arguments);
                if (node != null) {
                    return node;
                }
            }
        }
        return null;
    }

    private static ElementTreeNode instantiate(Constructor<?> constructor, Object... arguments) {
        try {
            constructor.setAccessible(true);
            return (ElementTreeNode) constructor.newInstance(arguments);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object[] mockArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            try {
                arguments[i] = Mockito.mock(parameterTypes[i], Mockito.RETURNS_DEEP_STUBS);
            } catch (Throwable cannotMock) {
                return null;
            }
        }
        return arguments;
    }

    /** Resolves the single argument method "addChild" of the class under test. */
    private static Method findAddChildMethod() {
        for (Class<?> type = ElementTreeNode.class; type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if ("addChild".equals(method.getName()) && method.getParameterTypes().length == 1) {
                    try {
                        method.setAccessible(true);
                    } catch (Throwable ignored) {
                        // best effort
                    }
                    return method;
                }
            }
        }
        return null;
    }

    /** Creates a stand in for the parameter of addChild(..). */
    private static Object createChild(Class<?> childType) {
        try {
            return Mockito.mock(childType, Mockito.RETURNS_DEEP_STUBS);
        } catch (Throwable cannotMock) {
            return null;
        }
    }

    /**
     * Collects every object that is reachable from the given start object (bounded by
     * {@link #MAX_DEPTH} and {@link #MAX_INSPECTED_OBJECTS}).
     */
    private static Iterable<Object> reachableObjects(Object start) {
        List<Object> objects = new ArrayList<Object>();
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        Deque<Object[]> pending = new ArrayDeque<Object[]>();
        pending.add(new Object[]{start, Integer.valueOf(0)});

        while (!pending.isEmpty() && objects.size() < MAX_INSPECTED_OBJECTS) {
            Object[] entry = pending.removeFirst();
            Object value = entry[0];
            int depth = ((Integer) entry[1]).intValue();

            if (value == null || !visited.add(value)) {
                continue;
            }
            objects.add(value);

            if (depth >= MAX_DEPTH || isMock(value)) {
                continue;
            }
            if (value instanceof Collection) {
                for (Object element : (Collection<?>) value) {
                    pending.add(new Object[]{element, Integer.valueOf(depth + 1)});
                }
            } else if (value instanceof Map) {
                for (Map.Entry<?, ?> element : ((Map<?, ?>) value).entrySet()) {
                    pending.add(new Object[]{element.getKey(), Integer.valueOf(depth + 1)});
                    pending.add(new Object[]{element.getValue(), Integer.valueOf(depth + 1)});
                }
            } else if (value.getClass().isArray()) {
                int length = Array.getLength(value);
                for (int i = 0; i < length; i++) {
                    pending.add(new Object[]{Array.get(value, i), Integer.valueOf(depth + 1)});
                }
            } else {
                for (Field field : fieldsOf(value.getClass())) {
                    try {
                        field.setAccessible(true);
                        pending.add(new Object[]{field.get(value), Integer.valueOf(depth + 1)});
                    } catch (Throwable unreadable) {
                        // ignore fields that cannot be read
                    }
                }
            }
        }
        return objects;
    }

    private static boolean isMock(Object value) {
        try {
            return Mockito.mockingDetails(value).isMock();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static List<Field> fieldsOf(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                fields.add(field);
            }
        }
        return fields;
    }
}
