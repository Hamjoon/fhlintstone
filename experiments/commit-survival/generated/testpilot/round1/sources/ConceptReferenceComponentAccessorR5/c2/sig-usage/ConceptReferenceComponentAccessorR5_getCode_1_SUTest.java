// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Optional;

public class ConceptReferenceComponentAccessorR5_getCode_1_SUTest {

    /**
     * Tests {@link ConceptReferenceComponentAccessorR5#getCode()}.
     * <p>
     * The accessor is created in its "empty" state (all required collaborators are replaced by
     * Mockito mocks, so no concept reference data is populated at all). Therefore
     * {@code getCode()} must deliver an {@link Optional} - never {@code null} - which is empty,
     * and repeated calls must be stable.
     */
    @Test
    public void testGetCode() throws Exception {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor();

        assertNotNull("The accessor under test must not be null.", accessor);

        final Optional<String> code = accessor.getCode();

        assertThat("getCode() must always return an Optional and never null.",
                code, Matchers.notNullValue());

        assertThat("A brand new accessor carries no concept reference, therefore it has no code.",
                code, Matchers.is(Optional.empty()));

        assertEquals("Calling getCode() repeatedly must deliver the same result.",
                code, accessor.getCode());
    }

    /**
     * Creates the accessor under test. The instance is built reflectively so that this test does
     * not depend on the concrete constructor signature nor on the (wrapped) element type of the
     * accessor; every parameter is filled with a harmless dummy value (mostly Mockito mocks).
     */
    private static ConceptReferenceComponentAccessorR5 newAccessor() throws Exception {
        final Constructor<?>[] constructors =
                ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (first, second) -> Integer.compare(first.getParameterCount(), second.getParameterCount()));

        ReflectiveOperationException failure = null;
        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            try {
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = dummy(parameterTypes[i]);
                }
                return (ConceptReferenceComponentAccessorR5) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException e) {
                failure = e;
            }
        }

        throw new IllegalStateException(
                "Cannot instantiate " + ConceptReferenceComponentAccessorR5.class.getName(), failure);
    }

    private static Object dummy(final Class<?> type) {
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == String.class) {
            return "";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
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
                return Float.valueOf(0f);
            }
            if (type == double.class) {
                return Double.valueOf(0d);
            }
            if (type == char.class) {
                return Character.valueOf('\u0000');
            }
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (final RuntimeException e) {
            return null;
        }
    }
}
