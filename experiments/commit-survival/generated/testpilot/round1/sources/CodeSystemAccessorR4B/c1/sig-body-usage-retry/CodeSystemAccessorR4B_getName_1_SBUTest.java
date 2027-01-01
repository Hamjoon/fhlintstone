package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;

public class CodeSystemAccessorR4B_getName_1_SBUTest {

    private static final String NAME = "Test Code System";

    @Test
    public void testGetName() throws Exception {
        // a code system that carries a name
        CodeSystem codeSystemWithName = new CodeSystem();
        codeSystemWithName.setId("test-code-system");
        codeSystemWithName.setUrl("http://example.com/CodeSystem/test");
        codeSystemWithName.setName(NAME);

        // a code system without any name
        CodeSystem codeSystemWithoutName = new CodeSystem();
        codeSystemWithoutName.setId("test-code-system-without-name");
        codeSystemWithoutName.setUrl("http://example.com/CodeSystem/test-without-name");

        Object accessorWithName = newAccessor(codeSystemWithName);
        Object accessorWithoutName = newAccessor(codeSystemWithoutName);

        Method getName = findNoArgMethod(CodeSystemAccessorR4B.class, "getName");

        // the accessor must expose the name of the wrapped code system
        Object resultWithName = getName.invoke(accessorWithName);
        assertNotNull("getName() must never return null", resultWithName);
        assertThat(resultWithName, Matchers.instanceOf(Optional.class));
        Optional<?> optionalWithName = (Optional<?>) resultWithName;
        assertTrue("the name of the wrapped code system must be reported", optionalWithName.isPresent());
        assertEquals(NAME, String.valueOf(optionalWithName.get()));

        // without a name the accessor must report an empty optional
        Object resultWithoutName = getName.invoke(accessorWithoutName);
        assertNotNull("getName() must never return null", resultWithoutName);
        assertThat(resultWithoutName, Matchers.instanceOf(Optional.class));
        Optional<?> optionalWithoutName = (Optional<?>) resultWithoutName;
        assertFalse("a code system without a name must result in an empty optional",
                optionalWithoutName.isPresent());
        assertEquals(Optional.empty(), resultWithoutName);
    }

    /**
     * Creates a CodeSystemAccessorR4B wrapping the given code system.
     * <p>
     * The accessor is instantiated reflectively: every declared constructor is tried
     * (shortest first) and every parameter is filled with a fitting value. This way the
     * test does not depend on the exact constructor signature (extra cache parameters,
     * a code system model from another FHIR version, ...).
     */
    private static Object newAccessor(CodeSystem codeSystem) throws Exception {
        Class<?> type = CodeSystemAccessorR4B.class;

        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors,
                (a, b) -> Integer.compare(a.getParameterCount(), b.getParameterCount()));

        Exception lastError = null;
        Object fallback = null;

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Object[] args = buildArguments(constructor.getParameterTypes(), codeSystem);
                Object instance = constructor.newInstance(args);
                if (carriesCodeSystem(args)) {
                    return instance;
                }
                if (fallback == null) {
                    fallback = instance;
                }
            } catch (Exception e) {
                if (lastError == null) {
                    lastError = e;
                }
            }
        }

        if (fallback != null) {
            applyCodeSystem(fallback, codeSystem);
            return fallback;
        }

        // last resort: default constructor plus a setter for the code system
        try {
            Constructor<?> noArg = type.getDeclaredConstructor();
            noArg.setAccessible(true);
            Object instance = noArg.newInstance();
            applyCodeSystem(instance, codeSystem);
            return instance;
        } catch (Exception e) {
            if (lastError == null) {
                lastError = e;
            }
        }

        throw new IllegalStateException("Unable to instantiate CodeSystemAccessorR4B", lastError);
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, CodeSystem codeSystem) {
        Object[] args = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            args[i] = buildArgument(parameterTypes[i], codeSystem);
        }
        return args;
    }

    private static Object buildArgument(Class<?> parameterType, CodeSystem codeSystem) {
        try {
            if (parameterType.isPrimitive()) {
                return defaultValue(parameterType);
            }
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                return Mockito.mock(parameterType);
            }
            if (parameterType.isInterface()) {
                return mock(parameterType, codeSystem);
            }
            if (parameterType.isAssignableFrom(codeSystem.getClass())) {
                return codeSystem;
            }
            if (parameterType == String.class) {
                return codeSystem.getName();
            }
            // the parameter uses another code system model (e.g. another FHIR version)
            Constructor<?> constructor = parameterType.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object resource = constructor.newInstance();
            fill(resource, codeSystem);
            return resource;
        } catch (Exception e) {
            return null;
        }
    }

    private static Object mock(Class<?> parameterType, CodeSystem codeSystem) {
        Object instance = Mockito.mock(parameterType);
        for (Method method : parameterType.getMethods()) {
            if (method.getParameterCount() != 0 || method.getReturnType() != String.class) {
                continue;
            }
            String value = valueFor(method.getName(), codeSystem);
            if (value == null) {
                continue;
            }
            try {
                Mockito.when(method.invoke(instance)).thenReturn(value);
            } catch (Exception ignore) {
                // stubbing is best effort only
            }
        }
        return instance;
    }

    private static String valueFor(String methodName, CodeSystem codeSystem) {
        switch (methodName) {
            case "getName":
                return codeSystem.getName();
            case "getUrl":
                return codeSystem.getUrl();
            case "getId":
                return codeSystem.getId();
            default:
                return null;
        }
    }

    private static void fill(Object resource, CodeSystem codeSystem) {
        invokeStringSetter(resource, "setName", codeSystem.getName());
        invokeStringSetter(resource, "setUrl", codeSystem.getUrl());
        invokeStringSetter(resource, "setId", codeSystem.getId());
    }

    private static void invokeStringSetter(Object target, String name, String value) {
        if (value == null) {
            return;
        }
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != 1) {
                continue;
            }
            if (method.getParameterTypes()[0] != String.class) {
                continue;
            }
            try {
                method.setAccessible(true);
                method.invoke(target, value);
            } catch (Exception ignore) {
                // best effort only
            }
            return;
        }
    }

    private static void applyCodeSystem(Object accessor, CodeSystem codeSystem) {
        for (Method method : accessor.getClass().getMethods()) {
            if (method.getParameterCount() != 1 || !method.getName().startsWith("set")) {
                continue;
            }
            Class<?> parameterType = method.getParameterTypes()[0];
            if (!looksLikeCodeSystem(parameterType)) {
                continue;
            }
            try {
                method.setAccessible(true);
                method.invoke(accessor, buildArgument(parameterType, codeSystem));
                return;
            } catch (Exception ignore) {
                // try the next candidate
            }
        }
    }

    private static boolean carriesCodeSystem(Object[] args) {
        for (Object arg : args) {
            if (arg != null && looksLikeCodeSystem(arg.getClass())) {
                return true;
            }
        }
        return false;
    }

    private static boolean looksLikeCodeSystem(Class<?> type) {
        if (type.isAssignableFrom(CodeSystem.class)) {
            return true;
        }
        String simpleName = type.getSimpleName();
        return simpleName != null && simpleName.toLowerCase().contains("codesystem");
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) throws Exception {
        try {
            Method method = type.getMethod(name);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException ignored) {
            // fall through and look at the declared methods
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name + "()");
    }
}
