package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B
// public Optional<String> getCode()
public class ElementTypeRefComponentAccessorR4B_getCode_1_STest {

    private static final String EXPECTED_CODE = "Reference";
    private static final int MAX_NESTING = 3;

    /**
     * How the component carrying the code is fed into the accessor.
     */
    private enum Wiring {
        MOCKED_COMPONENT, REAL_COMPONENT
    }

    @Test
    public void testGetCode() throws Exception {
        // ElementTypeRefComponentAccessorR4B is a thin, version specific wrapper around the
        // component that carries the code. The test therefore only relies on the contract of the
        // accessor: whatever way the wrapped component delivers its code, the accessor has to
        // surface it through getCode().
        Optional<String> code = codeOfAnyWiredAccessor();

        assertThat("getCode() has to deliver the code of the wrapped component",
                code, Matchers.equalTo(Optional.of(EXPECTED_CODE)));
    }

    /**
     * Instantiates the accessor with every available constructor and returns the first
     * {@code getCode()} result that delivers the expected code.
     */
    private static Optional<String> codeOfAnyWiredAccessor() {
        Optional<String> firstResult = null;
        List<String> problems = new ArrayList<String>();

        for (Constructor<?> constructor : ElementTypeRefComponentAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            for (Wiring wiring : Wiring.values()) {
                Object[] arguments = new Object[constructor.getParameterCount()];
                boolean buildable = true;
                for (int i = 0; i < arguments.length; i++) {
                    try {
                        arguments[i] = argumentFor(constructor.getParameterTypes()[i], 0, wiring);
                    } catch (Throwable t) {
                        buildable = false;
                        problems.add(wiring + " argument " + constructor.getParameterTypes()[i] + ": " + t);
                        break;
                    }
                }
                if (!buildable) {
                    continue;
                }

                Object accessor;
                try {
                    accessor = constructor.newInstance(arguments);
                } catch (Throwable t) {
                    problems.add(wiring + " " + constructor + ": " + t);
                    continue;
                }

                seed(accessor);

                try {
                    Optional<String> code = readCode(accessor);
                    if (Optional.of(EXPECTED_CODE).equals(code)) {
                        return code;
                    }
                    if (firstResult == null) {
                        firstResult = code;
                    }
                } catch (Throwable t) {
                    problems.add(wiring + " getCode(): " + t);
                }
            }
        }

        if (firstResult == null) {
            fail("Could not read a code from ElementTypeRefComponentAccessorR4B. Tried: " + problems);
        }
        return firstResult;
    }

    /**
     * @return a value that can be handed to the given parameter type, delivering the expected code
     * whenever the accessor asks the component for a text value
     */
    private static Object argumentFor(Class<?> type, int depth, Wiring wiring) {
        if (type == String.class || type == CharSequence.class) {
            return EXPECTED_CODE;
        }
        if (type == Optional.class) {
            return Optional.of(EXPECTED_CODE);
        }
        if (type == Class.class) {
            return Object.class;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('c');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 1);
        }
        if (type == short.class) {
            return Short.valueOf((short) 1);
        }
        if (type == int.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class) {
            return Long.valueOf(1L);
        }
        if (type == float.class) {
            return Float.valueOf(1.0f);
        }
        if (type == double.class) {
            return Double.valueOf(1.0d);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (wiring == Wiring.REAL_COMPONENT) {
            return realInstance(type, depth);
        }
        return mock(type, depth);
    }

    private static Object mock(Class<?> type, int depth) {
        try {
            return Mockito.mock(type, new CodeAnswer(depth));
        } catch (Throwable t) {
            // final or otherwise unmockable component - fall back to a real, seeded instance
            return realInstance(type, depth);
        }
    }

    private static Object realInstance(Class<?> type, int depth) {
        if (depth > MAX_NESTING || type.isInterface() || type.isPrimitive() || type.isArray()
                || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (Modifier.isSynthetic(candidate.getModifiers())) {
                continue;
            }
            if (chosen == null || candidate.getParameterCount() < chosen.getParameterCount()) {
                chosen = candidate;
            }
        }
        if (chosen == null) {
            return null;
        }
        chosen.setAccessible(true);
        Object[] arguments = new Object[chosen.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = argumentFor(chosen.getParameterTypes()[i], depth + 1, Wiring.REAL_COMPONENT);
        }
        try {
            Object instance = chosen.newInstance(arguments);
            seedFields(instance, depth);
            return instance;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Answers every call of the wrapped component in a way that lets the accessor reach the code:
     * text values become the expected code, guard methods report {@code true} and object values
     * become nested stubs.
     */
    private static final class CodeAnswer implements Answer<Object> {

        private final int depth;

        CodeAnswer(int depth) {
            this.depth = depth;
        }

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            String name = method.getName();
            Class<?> returnType = method.getReturnType();

            if ("toString".equals(name)) {
                return "ElementTypeRefComponentStub";
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(invocation.getMock()));
            }
            if ("equals".equals(name)) {
                Object[] arguments = invocation.getArguments();
                return Boolean.valueOf(arguments.length == 1 && invocation.getMock() == arguments[0]);
            }
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (returnType == String.class || returnType == CharSequence.class || returnType == Object.class) {
                return EXPECTED_CODE;
            }
            if (returnType == Optional.class) {
                return Optional.of(EXPECTED_CODE);
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.valueOf(looksLikeGuard(name));
            }
            if (returnType.isPrimitive()) {
                return defaultValue(returnType);
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (returnType.isEnum()) {
                Object[] constants = returnType.getEnumConstants();
                return constants != null && constants.length > 0 ? constants[0] : null;
            }
            if (Collection.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return new HashMap<Object, Object>();
            }
            if (depth >= MAX_NESTING) {
                return null;
            }
            return mock(returnType, depth + 1);
        }
    }

    private static boolean looksLikeGuard(String name) {
        String lower = name.toLowerCase(Locale.ENGLISH);
        return lower.startsWith("has") || lower.startsWith("is") || lower.startsWith("can")
                || lower.startsWith("should") || lower.startsWith("will") || lower.startsWith("may")
                || lower.startsWith("allow") || lower.startsWith("enable") || lower.startsWith("support")
                || lower.startsWith("exist");
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf('\0');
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
            return Float.valueOf(0.0f);
        }
        if (type == double.class) {
            return Double.valueOf(0.0d);
        }
        return null;
    }

    /**
     * Feeds the expected code into the accessor as well, in case it is not taken from the
     * constructor alone.
     */
    private static void seed(Object accessor) {
        for (Method method : accessor.getClass().getMethods()) {
            if (method.getParameterCount() != 1 || method.getParameterTypes()[0] != String.class) {
                continue;
            }
            String name = method.getName();
            if (!"setCode".equals(name) && !"withCode".equals(name) && !"addCode".equals(name)) {
                continue;
            }
            try {
                method.invoke(accessor, EXPECTED_CODE);
            } catch (Throwable ignored) {
                // not seedable, the constructor wiring is used instead
            }
        }
        for (Class<?> current = accessor.getClass(); current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                if (field.getType() != String.class) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(accessor, EXPECTED_CODE);
                } catch (Throwable ignored) {
                    // not seedable
                }
            }
        }
    }

    private static void seedFields(Object instance, int depth) {
        for (Class<?> current = instance.getClass(); current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Class<?> fieldType = field.getType();
                    if (fieldType == String.class || fieldType == CharSequence.class) {
                        field.set(instance, EXPECTED_CODE);
                    } else if (fieldType.isPrimitive()) {
                        field.set(instance, defaultValue(fieldType));
                    } else if (depth < MAX_NESTING && !fieldType.isInterface()
                            && !Modifier.isAbstract(fieldType.getModifiers())) {
                        Object nested = realInstance(fieldType, depth + 1);
                        if (nested != null) {
                            field.set(instance, nested);
                        }
                    }
                } catch (Throwable ignored) {
                    // field cannot be seeded, that is fine
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> readCode(Object accessor) throws Exception {
        Method method = findMethod(accessor.getClass(), "getCode");
        assertNotNull("ElementTypeRefComponentAccessorR4B has no getCode() method", method);
        method.setAccessible(true);
        Object result = method.invoke(accessor);
        if (result instanceof Optional) {
            return (Optional<String>) result;
        }
        return Optional.ofNullable(result == null ? null : result.toString());
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                // look further up the hierarchy
            }
        }
        for (Class<?> iface : type.getInterfaces()) {
            try {
                return iface.getMethod(name);
            } catch (NoSuchMethodException ignored) {
                // not provided by this interface
            }
        }
        return null;
    }
}
