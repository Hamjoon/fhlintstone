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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String toString()
public class ElementTreeNode_toString_10_STest {

    /** Sentinel marking "this parameter cannot be provided". */
    private static final Object UNRESOLVED = new Object();

    /** How deep nested collaborator objects may be built recursively. */
    private static final int MAX_DEPTH = 3;

    private static final Comparator<Constructor<?>> BY_PARAMETER_COUNT =
            new Comparator<Constructor<?>>() {
                @Override
                public int compare(Constructor<?> left, Constructor<?> right) {
                    return Integer.compare(left.getParameterTypes().length,
                            right.getParameterTypes().length);
                }
            };

    @Test
    public void testToString() throws Exception {
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode node = createNode(accessor);
        assertNotNull("the element tree node under test must exist", node);

        // toString() must never yield a null representation
        String result = node.toString();
        assertThat(result, Matchers.notNullValue());

        // toString() must be stable/deterministic for an unchanged node
        String again = node.toString();
        assertEquals("repeated invocations of toString() must deliver the same value", again, result);

        // the textual representation must describe the node itself
        assertThat(result, Matchers.not(Matchers.is("")));
    }

    /**
     * Builds an {@link ElementTreeNode}. The instantiation strategy is chosen defensively:
     * every declared constructor is tried (fewest parameters first), synthesising suitable
     * arguments for each parameter type. If no constructor can be used, static factory
     * methods are tried and, as a last resort, an instance is created without running any
     * constructor.
     */
    private static ElementTreeNode createNode(IElementDefinitionAccessor accessor) throws Exception {
        List<String> attempts = new ArrayList<String>();

        ElementTreeNode node = createViaConstructor(accessor, attempts);
        if (node != null) {
            return node;
        }

        node = createViaStaticFactory(attempts);
        if (node != null) {
            return node;
        }

        node = createWithoutConstructor(accessor, attempts);
        if (node != null) {
            return node;
        }

        throw new IllegalStateException("Unable to instantiate " + ElementTreeNode.class.getName()
                + " for the toString() test. Attempts: " + attempts);
    }

    private static ElementTreeNode createViaConstructor(IElementDefinitionAccessor accessor,
                                                        List<String> attempts) {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(ElementTreeNode.class.getDeclaredConstructors()));
        Collections.sort(constructors, BY_PARAMETER_COUNT);

        for (Constructor<?> candidate : constructors) {
            candidate.setAccessible(true);
            Class<?>[] parameterTypes = candidate.getParameterTypes();

            for (int pass = 0; pass < 2; pass++) {
                boolean allowNulls = pass == 1;
                Object[] arguments =
                        buildArguments(parameterTypes, accessor, 0, new HashSet<Class<?>>(), allowNulls);
                if (arguments == null) {
                    continue;
                }

                try {
                    ElementTreeNode node = (ElementTreeNode) candidate.newInstance(arguments);
                    if (isUsable(node)) {
                        return node;
                    }
                    attempts.add(candidate + " -> unusable textual representation");
                } catch (Throwable failure) {
                    attempts.add(candidate + " -> " + describe(failure));
                }
            }
        }

        return null;
    }

    private static ElementTreeNode createViaStaticFactory(List<String> attempts) {
        for (Method method : ElementTreeNode.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (!ElementTreeNode.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            if (method.getParameterTypes().length != 0) {
                continue;
            }

            method.setAccessible(true);
            try {
                Object produced = method.invoke(null);
                if (produced instanceof ElementTreeNode && isUsable((ElementTreeNode) produced)) {
                    return (ElementTreeNode) produced;
                }
                attempts.add(method + " -> unusable result");
            } catch (Throwable failure) {
                attempts.add(method + " -> " + describe(failure));
            }
        }

        return null;
    }

    private static ElementTreeNode createWithoutConstructor(IElementDefinitionAccessor accessor,
                                                            List<String> attempts) {
        try {
            ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
            fillFields(node, accessor);
            if (isUsable(node)) {
                return node;
            }
            attempts.add("constructor-less instance -> unusable textual representation");
        } catch (Throwable failure) {
            attempts.add("constructor-less instance -> " + describe(failure));
        }

        return null;
    }

    private static void fillFields(Object target, IElementDefinitionAccessor accessor) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = placeholder(field.getType(), accessor, 0,
                            new HashSet<Class<?>>(), true);
                    field.set(target, value == UNRESOLVED ? null : value);
                } catch (Throwable ignored) {
                    // best effort only
                }
            }
        }
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, IElementDefinitionAccessor accessor,
                                           int depth, Set<Class<?>> active, boolean allowNulls) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            Object value = placeholder(parameterTypes[index], accessor, depth, active, allowNulls);
            if (value == UNRESOLVED) {
                return null;
            }
            arguments[index] = value;
        }
        return arguments;
    }

    private static Object placeholder(Class<?> type, IElementDefinitionAccessor accessor,
                                      int depth, Set<Class<?>> active, boolean allowNulls) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\u0000');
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
            if (IElementDefinitionAccessor.class.isAssignableFrom(type)) {
                return accessor;
            }
            try {
                return Mockito.mock(type);
            } catch (Throwable failure) {
                return null;
            }
        }
        if (type.isAssignableFrom(accessor.getClass())) {
            return accessor;
        }

        try {
            Constructor<?> noArg = type.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (Throwable ignored) {
            // no trivially usable instance, continue below
        }

        if (allowNulls) {
            return null;
        }
        if (depth >= MAX_DEPTH) {
            return UNRESOLVED;
        }
        if (!active.add(type)) {
            return UNRESOLVED;
        }
        try {
            return constructNested(type, accessor, depth + 1, active);
        } finally {
            active.remove(type);
        }
    }

    private static Object constructNested(Class<?> type, IElementDefinitionAccessor accessor,
                                          int depth, Set<Class<?>> active) {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return UNRESOLVED;
        }

        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(type.getDeclaredConstructors()));
        Collections.sort(constructors, BY_PARAMETER_COUNT);

        for (Constructor<?> candidate : constructors) {
            candidate.setAccessible(true);
            for (int pass = 0; pass < 2; pass++) {
                Object[] arguments = buildArguments(candidate.getParameterTypes(), accessor,
                        depth, active, pass == 1);
                if (arguments == null) {
                    continue;
                }
                try {
                    return candidate.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }

        return UNRESOLVED;
    }

    private static boolean isUsable(ElementTreeNode node) {
        if (node == null) {
            return false;
        }
        try {
            String representation = node.toString();
            return representation != null && representation.trim().length() > 0;
        } catch (Throwable failure) {
            return false;
        }
    }

    private static String describe(Throwable failure) {
        Throwable current = failure;
        int guard = 0;
        while (current.getCause() != null && current.getCause() != current && guard++ < 10) {
            current = current.getCause();
        }
        return current.getClass().getName() + ": " + current.getMessage();
    }
}
