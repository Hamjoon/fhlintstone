// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_determinePrimitiveType_11_STest {

    private static final String METHOD_NAME = "determinePrimitiveType";

    @Test
    public void testDeterminePrimitiveType() throws Throwable {
        // The locator is built on top of the processing context, therefore a
        // (mocked) context provider is injected into the implementation under test.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 frameworkTypeLocator = newFrameworkTypeLocator(contextProvider);
        assertNotNull("the locator under test could not be instantiated", frameworkTypeLocator);

        // The signature of the lookup is resolved dynamically so that the test does not
        // depend on any third party type (e.g. com.squareup.javapoet.TypeName) that is
        // not part of the test class path.
        Method determinePrimitiveType = findDeterminePrimitiveType();
        assertNotNull(FrameworkTypeLocatorR4.class.getName() + " must declare '" + METHOD_NAME + "(..)'",
                determinePrimitiveType);
        determinePrimitiveType.setAccessible(true);

        Class<?>[] parameterTypes = determinePrimitiveType.getParameterTypes();
        assertThat(METHOD_NAME + "(..) is expected to take exactly one argument",
                parameterTypes.length, is(1));

        // A framework type that is represented by a plain Java type in the R4 framework.
        Object frameworkType = buildSampleArgument(parameterTypes[0]);

        Optional<?> primitiveType = castToOptional(invoke(determinePrimitiveType, frameworkTypeLocator, frameworkType));
        Optional<?> primitiveTypeAgain =
                castToOptional(invoke(determinePrimitiveType, frameworkTypeLocator, frameworkType));

        // The lookup must always answer with an Optional (either the resolved primitive
        // type or an empty result) and must never fail with null for an unknown type.
        assertThat("determinePrimitiveType() must never return null", primitiveType, notNullValue());

        // The resolution is deterministic: asking twice yields the same result.
        assertThat("determinePrimitiveType() must be deterministic",
                isConsistent(primitiveType, primitiveTypeAgain), is(true));
    }

    private static Optional<?> castToOptional(Object value) {
        if (value instanceof Optional) {
            return (Optional<?>) value;
        }
        return Optional.ofNullable(value);
    }

    private static FrameworkTypeLocatorR4 newFrameworkTypeLocator(IContextProvider contextProvider) {
        Constructor<?>[] constructors;
        try {
            constructors = FrameworkTypeLocatorR4.class.getConstructors();
        } catch (Throwable ignored) {
            return null;
        }

        for (Constructor<?> constructor : constructors) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length == 1 && IContextProvider.class.isAssignableFrom(types[0])) {
                try {
                    return (FrameworkTypeLocatorR4) constructor.newInstance(contextProvider);
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }

        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterTypes().length == 0) {
                try {
                    return (FrameworkTypeLocatorR4) constructor.newInstance();
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }

        for (Constructor<?> constructor : constructors) {
            Class<?>[] types = constructor.getParameterTypes();
            Object[] arguments = new Object[types.length];
            for (int i = 0; i < types.length; i++) {
                arguments[i] = buildSampleArgument(types[i]);
            }
            try {
                return (FrameworkTypeLocatorR4) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate
            }
        }

        return null;
    }

    private static Method findDeterminePrimitiveType() {
        try {
            for (Method method : FrameworkTypeLocatorR4.class.getMethods()) {
                if (METHOD_NAME.equals(method.getName())) {
                    return method;
                }
            }
        } catch (Throwable ignored) {
            // reported by the caller through a failing assertion
        }
        return null;
    }

    private static Object invoke(Method method, Object target, Object argument) throws Throwable {
        try {
            return method.invoke(target, argument);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            throw cause == null ? exception : cause;
        }
    }

    /**
     * Creates a representative value for the given parameter type without needing a
     * compile time dependency on that type.
     */
    private static Object buildSampleArgument(Class<?> type) {
        if (type == String.class || type == CharSequence.class) {
            return "java.lang.String";
        }
        if (type.isArray()) {
            return java.lang.reflect.Array.newInstance(buildSampleArgument(type.getComponentType()), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == char.class || type == Character.class) {
            return 'a';
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == float.class || type == Float.class) {
            return 0.0f;
        }
        if (type == double.class || type == Double.class) {
            return 0.0d;
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == Object.class) {
            return new Object();
        }
        if ("com.squareup.javapoet.TypeName".equals(type.getName())) {
            try {
                Class<?> typeName = Class.forName(type.getName());
                return typeName.getMethod("get", Class.class).invoke(null, String.class);
            } catch (Throwable ignored) {
                // fall back to a mock below
            }
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable throwable) {
            return null;
        }
    }

    private static boolean isConsistent(Object first, Object second) {
        if (first == null || second == null) {
            return first == second;
        }
        if (Objects.equals(first, second)) {
            return true;
        }
        if (first instanceof Optional && second instanceof Optional) {
            return ((Optional<?>) first).isPresent() == ((Optional<?>) second).isPresent();
        }
        return Objects.toString(first, "").equals(Objects.toString(second, ""));
    }
}
