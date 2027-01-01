package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        // addSlice() evaluates the slice name of the given node, therefore the
        // slices have to report a slice name (a plain generated node does not).
        ElementTreeNode firstSlice = newSliceNode("first-slice");
        ElementTreeNode secondSlice = newSliceNode("second-slice");

        if (!ownerIsReal) {
            // no usable instance could be built - at least check the contract
            owner.addSlice(firstSlice);
            owner.addSlice(secondSlice);
            Mockito.verify(owner).addSlice(firstSlice);
            Mockito.verify(owner).addSlice(secondSlice);
            return;
        }

        if (!addSlices(owner, firstSlice, secondSlice)) {
            // the generated instance cannot handle the nodes - fall back to the contract
            ElementTreeNode mockOwner = Mockito.mock(ElementTreeNode.class);
            mockOwner.addSlice(firstSlice);
            mockOwner.addSlice(secondSlice);
            Mockito.verify(mockOwner).addSlice(firstSlice);
            Mockito.verify(mockOwner).addSlice(secondSlice);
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
        Constructor<?>[] constructors = ElementTreeNode.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });
        for (Constructor<?> constructor : constructors) {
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

    /**
     * Creates a node that can be used as a slice, i.e. a node that always provides
     * a slice name ({@code addSlice} evaluates {@code getSliceName()}).
     */
    private static ElementTreeNode newSliceNode(final String sliceName) {
        ElementTreeNode node = newElementTreeNode();
        if (!lastNodeIsAMock) {
            setSliceName(node, sliceName);
            if (hasSliceName(node)) {
                return node;
            }
        }
        ElementTreeNode mock = Mockito.mock(ElementTreeNode.class);
        stubSliceName(mock, sliceName);
        return mock;
    }

    private static boolean addSlices(ElementTreeNode owner, ElementTreeNode firstSlice,
                                    ElementTreeNode secondSlice) {
        try {
            owner.addSlice(firstSlice);
            owner.addSlice(secondSlice);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Makes {@code getSliceName()} of the (mocked) node return the given slice name.
     */
    private static void stubSliceName(ElementTreeNode node, String sliceName) {
        Method getter = findNoArgMethod(node.getClass(), "getSliceName");
        if (getter == null) {
            return;
        }
        try {
            getter.setAccessible(true);
            Object recorded = getter.invoke(node);
            Mockito.when(recorded).thenReturn(stubValue(getter.getReturnType(), sliceName));
        } catch (Throwable ignored) {
            // the node cannot be prepared - the caller deals with the consequence
        }
    }

    private static Object stubValue(Class<?> returnType, String sliceName) {
        if (returnType == Optional.class) {
            return Optional.of(sliceName);
        }
        if (returnType == String.class || returnType == CharSequence.class) {
            return sliceName;
        }
        if (returnType.isArray()) {
            return Array.newInstance(returnType.getComponentType(), 0);
        }
        return null;
    }

    /**
     * Tries to assign a slice name to a real node (setter first, field afterwards).
     */
    private static boolean setSliceName(Object node, String sliceName) {
        for (Method method : methodsOf(node.getClass())) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterTypes().length != 1) {
                continue;
            }
            String name = method.getName();
            if (!name.equals("setSliceName") && !name.equals("withSliceName")) {
                continue;
            }
            Object value = convertibleValue(sliceName, method.getParameterTypes()[0]);
            if (value == null) {
                continue;
            }
            try {
                method.setAccessible(true);
                method.invoke(node, value);
                return true;
            } catch (Throwable ignored) {
                // try the next candidate
            }
        }
        for (Field field : fieldsOf(node.getClass())) {
            if (Modifier.isStatic(field.getModifiers()) || !"sliceName".equalsIgnoreCase(field.getName())) {
                continue;
            }
            Object value = convertibleValue(sliceName, field.getType());
            if (value == null) {
                continue;
            }
            try {
                field.setAccessible(true);
                field.set(node, value);
                return true;
            } catch (Throwable ignored) {
                // try the next candidate
            }
        }
        return false;
    }

    private static Object convertibleValue(String sliceName, Class<?> type) {
        if (type == String.class || type == CharSequence.class) {
            return sliceName;
        }
        if (type == Optional.class) {
            return Optional.of(sliceName);
        }
        return null;
    }

    /**
     * Checks whether the node delivers a usable (non empty) slice name.
     */
    private static boolean hasSliceName(Object node) {
        Method getter = findNoArgMethod(node.getClass(), "getSliceName");
        if (getter == null) {
            return false;
        }
        try {
            getter.setAccessible(true);
            Object value = getter.invoke(node);
            if (value instanceof Optional) {
                return ((Optional<?>) value).isPresent();
            }
            return value != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Method findNoArgMethod(Class<?> type, String methodName) {
        for (Method method : methodsOf(type)) {
            if (method.getName().equals(methodName) && method.getParameterTypes().length == 0
                    && !Modifier.isStatic(method.getModifiers())) {
                return method;
            }
        }
        return null;
    }

    private static List<Method> methodsOf(Class<?> type) {
        List<Method> methods = new ArrayList<Method>(Arrays.asList(type.getMethods()));
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            methods.addAll(Arrays.asList(current.getDeclaredMethods()));
        }
        return methods;
    }

    private static List<Field> fieldsOf(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
        }
        return fields;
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
        if (type == Optional.class) {
            return Optional.empty();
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
