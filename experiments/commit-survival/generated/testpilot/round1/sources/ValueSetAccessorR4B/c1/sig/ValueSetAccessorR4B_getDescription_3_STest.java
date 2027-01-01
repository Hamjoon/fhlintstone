// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link ValueSetAccessorR4B#getDescription()}.
 */
public class ValueSetAccessorR4B_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // An accessor that is fed with (mocked) collaborators only, i.e. without any
        // value set data behind it, must not blow up and must report "no description".
        ValueSetAccessorR4B accessor = newAccessorWithoutData();

        Optional<String> description = accessor.getDescription();

        assertThat("getDescription() must never return null", description, notNullValue());
        assertThat("without any value set data the description must be empty",
                description, is(Optional.<String>empty()));
    }

    /**
     * Builds an accessor instance whose collaborators (such as the {@code IAccessorCache})
     * are substituted by mocks, so that no description can be resolved.
     */
    private static ValueSetAccessorR4B newAccessorWithoutData() {
        Constructor<?>[] constructors = ValueSetAccessorR4B.class.getDeclaredConstructors();
        Arrays.sort(constructors, (left, right) -> Integer.compare(left.getParameterCount(),
                right.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            Object[] arguments = mockArgumentsFor(constructor.getParameterTypes());
            if (arguments == null) {
                // this constructor cannot be satisfied with mocks - try the next one
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ValueSetAccessorR4B) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }

        fail("Could not create an instance of " + ValueSetAccessorR4B.class.getName());
        return null;
    }

    private static Object[] mockArgumentsFor(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            try {
                arguments[i] = mockValueFor(parameterTypes[i]);
            } catch (RuntimeException e) {
                return null;
            }
        }
        return arguments;
    }

    private static Object mockValueFor(Class<?> parameterType) {
        if (parameterType.isInterface()) {
            return mock(parameterType);
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType == Optional.class) {
            return Optional.empty();
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == char.class) {
            return Character.valueOf('\0');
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
            return Float.valueOf(0F);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0D);
        }
        return mock(parameterType);
    }
}
