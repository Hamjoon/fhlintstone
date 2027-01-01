// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.valueSet.hasDescription()) {
//             return Optional.of(this.valueSet.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR4B_getDescription_3_SBTest {

    private static final String DESCRIPTION = "A description of the value set";

    @Test
    public void testGetDescription() throws Exception {
        // --- a value set that does carry a description ---------------------
        ValueSetAccessorR4B accessor = createAccessor(true, DESCRIPTION);

        Optional<String> result = accessor.getDescription();

        assertTrue("A description is expected when the value set has one", result.isPresent());
        assertEquals(DESCRIPTION, result.get());
        assertThat(result, Matchers.is(Optional.of(DESCRIPTION)));

        // --- a value set without a description ----------------------------
        ValueSetAccessorR4B emptyAccessor = createAccessor(false, null);

        Optional<String> emptyResult = emptyAccessor.getDescription();

        assertFalse("An empty optional is expected when the value set has no description",
                emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.<String>empty()));
    }

    /**
     * Builds a ValueSetAccessorR4B whose underlying value set answers the given
     * {@code hasDescription()} / {@code getDescription()} calls.
     */
    private static ValueSetAccessorR4B createAccessor(boolean hasDescription, String description)
            throws Exception {
        ValueSetAccessorR4B accessor =
                Mockito.mock(ValueSetAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        Field valueSetField = findValueSetField();
        assertNotNull("ValueSetAccessorR4B is expected to hold a value set", valueSetField);
        valueSetField.setAccessible(true);

        Class<?> valueSetType = valueSetField.getType();
        Object valueSet = Mockito.mock(valueSetType);

        Method hasDescriptionMethod = valueSetType.getMethod("hasDescription");
        Mockito.when(hasDescriptionMethod.invoke(valueSet)).thenReturn(hasDescription);

        if (hasDescription) {
            Method getDescriptionMethod = valueSetType.getMethod("getDescription");
            Mockito.when(getDescriptionMethod.invoke(valueSet)).thenReturn(description);
        }

        valueSetField.set(accessor, valueSet);
        return accessor;
    }

    private static Field findValueSetField() {
        Class<?> type = ValueSetAccessorR4B.class;
        Field fallback = null;
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if ("valueSet".equals(field.getName())) {
                    return field;
                }
                if (fallback == null && hasValueSetApi(field.getType())) {
                    fallback = field;
                }
            }
            type = type.getSuperclass();
        }
        return fallback;
    }

    private static boolean hasValueSetApi(Class<?> type) {
        if (type == null) {
            return false;
        }
        try {
            type.getMethod("hasDescription");
            type.getMethod("getDescription");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
