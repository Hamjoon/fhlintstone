// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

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
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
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
        Method addChild = findAddChildMethod();
        assertNotNull("ElementTreeNode#addChild(..) could not be resolved", addChild);

        Class<?> childType = addChild.getParameterTypes()[0];
        Object child = createChild(childType);
        assertNotNull("The child node could not be created", child);

        ElementTreeNode node = createNode(addChild, child);
        assertNotNull("An ElementTreeNode instance could not be created", node);

        // exercise the method under test
        addChild.invoke(node, child);

        // the added node must now be reachable from the node it was added to
        Iterable<Object> reachable = reachableObjects(node);
        assertThat("addChild(..) did not store the given child node",
                reachable, Matchers.hasItem(child));
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Creates an ElementTreeNode instance. Every possible strategy is tried:
     * <ol>
     * <li>the declared constructors (simplest signature first) filled with mocks or
     * sensible default values,</li>
     * <li>allocation without running a constructor (Objenesis / {@code sun.misc.Unsafe}),</li>
     * <li>a generated subclass whose real methods are executed.</li>
     * </ol>
     * The first instance on which {@code addChild(..)} can be executed without blowing up wins.
     */
    private static ElementTreeNode createNode(Method addChild, Object child) {
        ElementTreeNode firstCandidate = null;

        for (Constructor<?> constructor : declaredConstructors()) {
            Object[] arguments = buildArguments(constructor.getParameterTypes());
            if (arguments == null) {
                continue;
            }
            ElementTreeNode node = instantiate(constructor, arguments);
            if (node == null) {
                continue;
            }
            if (firstCandidate == null) {
                firstCandidate = node;
            }
            if (canAddChild(node, addChild, child)) {
                return node;
            }
        }

        ElementTreeNode allocated = allocateWithoutConstructor();
        if (allocated != null) {
            initializeContainers(allocated);
            if (firstCandidate == null) {
                firstCandidate = allocated;
            }
            if (canAddChild(allocated, addChild, child)) {
                return allocated;
            }
        }

        ElementTreeNode stub = createStubNode();
        if (stub != null) {
            if (firstCandidate == null) {
                firstCandidate = stub;
            }
            if (canAddChild(stub, addChild, child)) {
                return stub;
            }
        }

        return firstCandidate;
    }

    /** All declared constructors, the ones with the fewest parameters first. */
    private static Constructor<?>[] declaredConstructors() {
        Constructor<?>[] declared;
        try {
            declared = ElementTreeNode.class.getDeclaredConstructors();
        } catch (Throwable unavailable) {
            return new Constructor<?>[0];
        }
        List<Constructor<?>> sorted = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : declared) {
            sorted.add(constructor);
        }
        Collections.sort(sorted, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });
        return sorted.toArray(new Constructor<?>[sorted.size()]);
    }

    /** Builds the arguments for a constructor: mocks where possible, defaults otherwise. */
    private static Object[] buildArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object createArgument(Class<?> type) {
        try {
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (Throwable cannotMock) {
            return defaultValue(type);
        }
    }

    /** Best effort default value for a type that cannot be mocked (primitives, final classes, ..). */
    private static Object defaultValue(Class<?> type) {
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
        if (type == String.class) {
            return "";
        }
        if (type == StringBuilder.class) {
            return new StringBuilder();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
            return null;
        }
        try {
            return type.newInstance();
        } catch (Throwable noUsableInstance) {
            // fall through to the container defaults
        }
        if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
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

    /** Creates an instance without executing any constructor. */
    private static ElementTreeNode allocateWithoutConstructor() {
        ElementTreeNode node = allocateWithObjenesis();
        if (node != null) {
            return node;
        }
        return allocateWithUnsafe();
    }

    private static ElementTreeNode allocateWithObjenesis() {
        try {
            Class<?> factoryType = Class.forName("org.objenesis.ObjenesisStd");
            Object factory = factoryType.getConstructor().newInstance();
            Method newInstance = factoryType.getMethod("newInstance", Class.class);
            return (ElementTreeNode) newInstance.invoke(factory, ElementTreeNode.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ElementTreeNode allocateWithUnsafe() {
        try {
            Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeType.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeType.getMethod("allocateInstance", Class.class);
            return (ElementTreeNode) allocateInstance.invoke(unsafe, ElementTreeNode.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Last resort: a subclass in which the real implementation of addChild(..) is executed. */
    private static ElementTreeNode createStubNode() {
        try {
            ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
            initializeContainers(node);
            return node;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Fills all unset collection/map/array fields so that the real code can store something. */
    private static void initializeContainers(Object target) {
        for (Field field : fieldsOf(target.getClass())) {
            try {
                field.setAccessible(true);
                if (field.get(target) != null) {
                    continue;
                }
                Object replacement = emptyContainer(field.getType());
                if (replacement != null) {
                    field.set(target, replacement);
                }
            } catch (Throwable unwritable) {
                // ignore fields that cannot be written
            }
        }
    }

    private static Object emptyContainer(Class<?> type) {
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        return null;
    }

    /** Checks whether the method under test can be executed on the given instance. */
    private static boolean canAddChild(ElementTreeNode node, Method addChild, Object child) {
        if (node == null) {
            return false;
        }
        try {
            addChild.invoke(node, child);
            return true;
        } catch (Throwable broken) {
            return false;
        }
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
            return defaultValue(childType);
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

            // the start object is always inspected, mocks below it are treated as leaves
            if (depth >= MAX_DEPTH || (depth > 0 && isMock(value))) {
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
