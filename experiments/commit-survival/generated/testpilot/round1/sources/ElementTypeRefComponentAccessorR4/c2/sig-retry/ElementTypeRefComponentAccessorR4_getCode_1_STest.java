package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR4_getCode_1_STest {

    /** The code that the wrapped type reference component is expected to deliver. */
    private static final String CODE = "http://hl7.org/fhir/resource-types";

    /** Sentinel telling the caller that a value could not be produced for a parameter. */
    private static final Object UNSUPPORTED = new Object();

    @Test
    public void testGetCode() {
        ElementTypeRefComponentAccessorR4 accessor = newAccessor();

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertThat("getCode() must return the code of the element type reference component",
                code, equalTo(Optional.of(CODE)));
    }

    /**
     * Creates the accessor under test, feeding it mocked collaborators so that the
     * wrapped component answers {@code getCode()} with {@link #CODE}.
     */
    private static ElementTypeRefComponentAccessorR4 newAccessor() {
        Constructor<?>[] constructors = ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors();
        // prefer the constructors that actually receive something to wrap
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() > 0) {
                ElementTypeRefComponentAccessorR4 accessor = newAccessor(constructor);
                if (accessor != null) {
                    return accessor;
                }
            }
        }
        for (Constructor<?> constructor : constructors) {
            ElementTypeRefComponentAccessorR4 accessor = newAccessor(constructor);
            if (accessor != null) {
                return accessor;
            }
        }
        fail("No usable constructor found on " + ElementTypeRefComponentAccessorR4.class.getName());
        return null;
    }

    private static ElementTypeRefComponentAccessorR4 newAccessor(Constructor<?> constructor) {
        Object[] arguments = argumentsFor(constructor.getParameterTypes());
        if (arguments == null) {
            return null;
        }
        try {
            constructor.setAccessible(true);
            ElementTypeRefComponentAccessorR4 accessor =
                    (ElementTypeRefComponentAccessorR4) constructor.newInstance(arguments);
            accessor.getCode(); // make sure this candidate really works
            return accessor;
        } catch (RuntimeException | ReflectiveOperationException unusable) {
            return null;
        }
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Object argument = valueFor(parameterTypes[i]);
            if (argument == UNSUPPORTED) {
                return null;
            }
            arguments[i] = argument;
        }
        return arguments;
    }

    private static Object valueFor(Class<?> type) {
        if (type == String.class) {
            return CODE;
        }
        if (type == Object.class) {
            return null;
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
            return Character.valueOf((char) 0);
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
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0 && constants[0] != null) {
                return constants[0];
            }
            return UNSUPPORTED;
        }
        if (isMockable(type)) {
            try {
                return Mockito.mock(type, codeAnswer());
            } catch (RuntimeException cannotMock) {
                return UNSUPPORTED;
            }
        }
        return UNSUPPORTED;
    }

    private static boolean isMockable(Class<?> type) {
        return !type.isPrimitive() && (type.isInterface() || !Modifier.isFinal(type.getModifiers()));
    }

    /**
     * Answer that makes every mocked collaborator report {@link #CODE} for its code
     * getter and hands out further mocks for object return values.
     */
    private static Answer<Object> codeAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                String name = method.getName();
                if ("hashCode".equals(name) || "equals".equals(name) || "toString".equals(name)) {
                    return defaultsAnswer(invocation);
                }
                if (method.getParameterCount() == 0 && method.getReturnType() == String.class) {
                    return CODE;
                }
                Class<?> returnType = method.getReturnType();
                if (returnType == Optional.class) {
                    return Optional.empty();
                }
                if (isMockable(returnType)) {
                    try {
                        return Mockito.mock(returnType, codeAnswer());
                    } catch (RuntimeException cannotMock) {
                        return null;
                    }
                }
                return defaultsAnswer(invocation);
            }

            private Object defaultsAnswer(InvocationOnMock invocation) {
                try {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                } catch (Throwable cannotDelegate) {
                    return null;
                }
            }
        };
    }
}
