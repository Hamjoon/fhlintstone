// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Unit test for {@link ConceptReferenceComponentAccessorR4#getCode()}.
 *
 * <p>The accessor is created through its most "simple" available entry point (constructor or
 * static factory) using neutral fixture values, so that the behaviour of {@code getCode()} can be
 * verified independently of the concrete wiring of the accessor.</p>
 */
public class ConceptReferenceComponentAccessorR4_getCode_1_SUTest {

    @Test
    public void testGetCode() throws Exception {
        final ConceptReferenceComponentAccessorR4 accessor = newAccessor();

        final Optional<String> code = accessor.getCode();

        assertThat("getCode() must never return null", code, notNullValue());
        assertThat("getCode() must return an Optional", code, instanceOf(Optional.class));
    }

    /**
     * Creates an instance of the accessor under test by trying the available constructors
     * (starting with the ones requiring the fewest arguments) and, as a fallback, any static
     * factory method returning the accessor type.
     */
    private static ConceptReferenceComponentAccessorR4 newAccessor() throws Exception {
        final List<Constructor<?>> constructors = new ArrayList<>(
                Arrays.asList(ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()));
        constructors.sort((first, second) -> Integer.compare(first.getParameterCount(), second.getParameterCount()));

        Exception lastError = null;

        for (final Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                return (ConceptReferenceComponentAccessorR4) constructor
                        .newInstance(fixtureArguments(constructor.getParameterTypes()));
            } catch (final Exception exception) {
                lastError = exception;
            }
        }

        for (final Method method : ConceptReferenceComponentAccessorR4.class.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers())
                    || !ConceptReferenceComponentAccessorR4.class.equals(method.getReturnType())) {
                continue;
            }
            try {
                return (ConceptReferenceComponentAccessorR4) method.invoke(null,
                        fixtureArguments(method.getParameterTypes()));
            } catch (final Exception exception) {
                lastError = exception;
            }
        }

        throw new AssertionError("Unable to create a ConceptReferenceComponentAccessorR4 instance", lastError);
    }

    private static Object[] fixtureArguments(final Class<?>[] parameterTypes) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            arguments[index] = fixtureValue(parameterTypes[index]);
        }
        return arguments;
    }

    /**
     * Builds a neutral value for the given parameter type: primitives and well-known value types
     * receive their default value, remaining types are instantiated via their default constructor
     * or - if that is not possible - replaced by a Mockito mock.
     */
    private static Object fixtureValue(final Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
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
        if (type == char.class || type == Character.class) {
            return ' ';
        }
        if (type == String.class) {
            return "";
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (!type.isInterface() && !type.isArray()) {
            try {
                final Constructor<?> defaultConstructor = type.getDeclaredConstructor();
                defaultConstructor.setAccessible(true);
                return defaultConstructor.newInstance();
            } catch (final Exception ignored) {
                // no default constructor available - fall back to a mock below
            }
        }
        try {
            return Mockito.mock(type);
        } catch (final Throwable throwable) {
            return null;
        }
    }
}
