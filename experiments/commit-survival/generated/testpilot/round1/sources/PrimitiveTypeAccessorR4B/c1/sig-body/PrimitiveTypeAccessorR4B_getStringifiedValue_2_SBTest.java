package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B
//     public Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException
public class PrimitiveTypeAccessorR4B_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws Exception {
        // Arrange: create the accessor without executing its constructor,
        // but make sure the real implementation of getStringifiedValue() is used.
        final PrimitiveTypeAccessorR4B accessor =
                Mockito.mock(PrimitiveTypeAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // ... and let it carry no primitive type at all, so that the documented
        // shortcut ("no value exists -> Optional.empty()") is exercised.
        final Field primitiveTypeField = findField(PrimitiveTypeAccessorR4B.class, "primitiveType");
        primitiveTypeField.setAccessible(true);
        primitiveTypeField.set(accessor, emptyPrimitiveType(primitiveTypeField.getType()));

        // Act
        final var stringifiedValue = accessor.getStringifiedValue();

        // Assert
        assertThat("the method must always deliver an Optional", stringifiedValue, Matchers.notNullValue());
        assertTrue("without a primitive type no stringified value can be delivered",
                stringifiedValue.isEmpty());
        assertEquals("the missing value is signalled with an empty Optional",
                Optional.empty(), stringifiedValue);
    }

    /**
     * Builds an "empty" instance of the given type, i.e. an instance whose
     * {@code isEmpty()} answers with {@code true}.
     *
     * @param type the type of the field holding the primitive type
     * @return an empty instance of {@code type}
     */
    private static Object emptyPrimitiveType(final Class<?> type) throws Exception {
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }

        final Object emptyType = Mockito.mock(type);
        final Method isEmpty = findMethod(type, "isEmpty");
        isEmpty.setAccessible(true);
        Mockito.when((Boolean) isEmpty.invoke(emptyType)).thenReturn(true);
        return emptyType;
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException(name + " not found in " + type.getName());
    }

    private static Method findMethod(final Class<?> type, final String name) throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name);
            } catch (final NoSuchMethodException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchMethodException(name + " not found in " + type.getName());
    }
}
