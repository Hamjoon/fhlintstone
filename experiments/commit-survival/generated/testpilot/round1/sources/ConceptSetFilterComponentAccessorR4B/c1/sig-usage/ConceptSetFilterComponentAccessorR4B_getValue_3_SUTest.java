package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Unit test for {@link ConceptSetFilterComponentAccessorR4B#getValue()}.
 */
public class ConceptSetFilterComponentAccessorR4B_getValue_3_SUTest {

    /** Value handed to the accessor whenever a plain {@code String} is required. */
    private static final String PLAIN_STRING = "urn:oid:1.2.276.0.76.10.999.42";

    @Test
    public void testGetValue() throws Exception {
        // Arrange: build the accessor together with mocked collaborators.
        final ConceptSetFilterComponentAccessorR4B sut = newSut();

        // Act: the behaviour under test.
        final Optional<String> value = sut.getValue();

        // Assert: getValue() is an Optional based accessor, therefore it must
        // never hand out null and it must deliver the very same result again.
        assertThat("getValue() must never return null but an Optional", value, Matchers.notNullValue());
        assertThat("getValue() must be side effect free and therefore repeatable",
                sut.getValue(), Matchers.equalTo(value));
    }

    /**
     * Creates the system under test by using the shortest available constructor and
     * filling every parameter with a suitable dummy (mock, enum constant, empty array
     * or primitive default).
     *
     * @return a ready to use accessor instance, never {@code null}.
     */
    private static ConceptSetFilterComponentAccessorR4B newSut() throws Exception {
        final Constructor<?>[] constructors = ConceptSetFilterComponentAccessorR4B.class.getDeclaredConstructors();
        Arrays.sort(constructors, (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                return (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(argumentsFor(constructor));
            } catch (final Exception ignored) {
                // This candidate did not work out, try the next one instead.
            }
        }

        fail("Unable to instantiate " + ConceptSetFilterComponentAccessorR4B.class.getName());
        return null;
    }

    private static Object[] argumentsFor(final Constructor<?> constructor) {
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            arguments[index] = argumentFor(parameterTypes[index]);
        }
        return arguments;
    }

    private static Object argumentFor(final Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0.0f);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0.0d);
        }
        if (parameterType == char.class) {
            return Character.valueOf('\0');
        }
        if (parameterType == String.class) {
            return PLAIN_STRING;
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        try {
            // Deep stubs keep chained calls on the mocked collaborator alive.
            return Mockito.mock(parameterType, Mockito.RETURNS_DEEP_STUBS);
        } catch (final Throwable problem) {
            return null;
        }
    }
}
