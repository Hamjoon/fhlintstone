package de.fhlintstone.accessors.implementations;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

public class LocatorSelector_getPrimitiveType_4_STest {

    @Test
    public void testGetPrimitiveType() throws Exception {
        // Arrange: the selector needs a processing context, the datatype under test is a stub.
        // A plain mock answers every request with "nothing" (null resp. Optional.empty()) and the
        // selector runs straight into an empty Optional while it asks the context for the
        // information it needs - that is the "java.util.NoSuchElementException: No value present"
        // this test ran into. The context stub therefore delivers usable default values.
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, new UsableContextDefaults());

        LocatorSelector selector = new LocatorSelector(contextProvider);

        PrimitiveDatatype primitiveDatatype = Mockito.mock(PrimitiveDatatype.class);

        // Act: resolve the type name for the given primitive datatype.
        Object resolvedType = selector.getPrimitiveType(primitiveDatatype);

        // Assert: a type name is returned (no unsupported version, no missing mapping) ...
        assertThat("getPrimitiveType() has to deliver a type name for a primitive datatype",
                resolvedType, Matchers.notNullValue());

        // ... and the resolution is stable/deterministic for the same datatype.
        Object resolvedTypeAgain = selector.getPrimitiveType(primitiveDatatype);
        assertThat("getPrimitiveType() has to resolve the same type name repeatedly",
                resolvedTypeAgain, Matchers.equalTo(resolvedType));
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Default answer that never leaves the caller empty handed: {@code Optional}s are delivered
     * with content, enums with the current FHIR release, texts with a sensible placeholder and
     * everything else with Mockito's usual defaults.
     */
    private static final class UsableContextDefaults implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            Class<?> returnType = method.getReturnType();

            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(invocation);
            }

            if (returnType == Optional.class) {
                Object content = usableValue(innerTypeOf(method));
                return content == null ? Optional.empty() : Optional.of(content);
            }

            if (returnType == String.class) {
                return textFor(method);
            }

            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        private Object objectMethod(InvocationOnMock invocation) {
            String methodName = invocation.getMethod().getName();
            Object[] arguments = invocation.getArguments();

            if ("equals".equals(methodName)) {
                return Boolean.valueOf(arguments != null && arguments.length > 0
                        && invocation.getMock() == arguments[0]);
            }
            if ("hashCode".equals(methodName)) {
                return Integer.valueOf(System.identityHashCode(invocation.getMock()));
            }
            if ("toString".equals(methodName)) {
                return "Usable context provider stub";
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        private String textFor(Method method) {
            String methodName = method.getName().toLowerCase();
            return methodName.contains("version") || methodName.contains("release")
                    ? "4.0.1"
                    : "";
        }

        private Class<?> innerTypeOf(Method method) {
            Type genericReturnType = method.getGenericReturnType();

            if (genericReturnType instanceof ParameterizedType) {
                Type typeArgument = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];

                if (typeArgument instanceof Class) {
                    return (Class<?>) typeArgument;
                }

                if (typeArgument instanceof ParameterizedType) {
                    Type rawType = ((ParameterizedType) typeArgument).getRawType();
                    if (rawType instanceof Class) {
                        return (Class<?>) rawType;
                    }
                }
            }

            return Object.class;
        }

        private Object usableValue(Class<?> type) {
            if (type == null || type == Object.class) {
                return null;
            }

            if (type.isEnum()) {
                return preferredConstantOf(type);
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
                return Character.valueOf(' ');
            }
            if (type == int.class || type == Integer.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class || type == Long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class || type == Float.class) {
                return Float.valueOf(0.0F);
            }
            if (type == double.class || type == Double.class) {
                return Double.valueOf(0.0D);
            }

            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }

            if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
                return mockOrNull(type);
            }

            Object instance = newInstance(type);
            return instance != null ? instance : mockOrNull(type);
        }

        private Object preferredConstantOf(Class<?> enumType) {
            Object[] constants = enumType.getEnumConstants();

            if (constants == null || constants.length == 0) {
                return null;
            }

            for (Object constant : constants) {
                if (isCurrentRelease(String.valueOf(constant))) {
                    return constant;
                }
            }

            for (Object constant : constants) {
                if (String.valueOf(constant).contains("4")) {
                    return constant;
                }
            }

            return constants[0];
        }

        private boolean isCurrentRelease(String constantName) {
            String upperCaseName = constantName.toUpperCase();
            return upperCaseName.contains("R4") && !upperCaseName.contains("R4B");
        }

        private Object newInstance(Class<?> type) {
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Throwable problem) {
                return null;
            }
        }

        private Object mockOrNull(Class<?> type) {
            try {
                return Mockito.mock(type);
            } catch (Throwable problem) {
                return null;
            }
        }
    }
}
