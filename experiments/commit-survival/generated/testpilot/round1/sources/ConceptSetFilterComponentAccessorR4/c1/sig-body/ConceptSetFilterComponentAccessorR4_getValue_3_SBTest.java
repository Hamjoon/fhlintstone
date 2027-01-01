// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getValue()
// @Override
//     public Optional<String> getValue() {
//         if (this.filter.hasValue()) {
//             return Optional.of(this.filter.getValue());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetFilterComponentAccessorR4_getValue_3_SBTest {

    private static final String FILTER_VALUE = "http://example.org/fhir/CodeSystem/example#some-code";

    @Test
    public void testGetValue() throws Exception {
        // Create an instance without invoking the production constructor so that the
        // real getValue() implementation can be exercised in isolation.
        ConceptSetFilterComponentAccessorR4 accessor = Mockito.mock(
                ConceptSetFilterComponentAccessorR4.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // The accessor delegates to its wrapped "filter" property.
        Field filterField = findField(ConceptSetFilterComponentAccessorR4.class, "filter");
        filterField.setAccessible(true);

        Class<?> filterType = filterField.getType();
        Object filter = Mockito.mock(filterType);

        Method hasValueMethod = filterType.getMethod("hasValue");
        Method getValueMethod = filterType.getMethod("getValue");

        // --- Case 1: the wrapped filter carries a value -> Optional.of(value) ---
        Mockito.when(((Boolean) hasValueMethod.invoke(filter))).thenReturn(true);
        Mockito.when(((String) getValueMethod.invoke(filter))).thenReturn(FILTER_VALUE);
        filterField.set(accessor, filter);

        Optional<String> result = accessor.getValue();

        assertNotNull("getValue() must never return null", result);
        assertTrue("getValue() must return a value if the filter has one", result.isPresent());
        assertEquals(FILTER_VALUE, result.get());
        assertThat(result, Matchers.is(Optional.of(FILTER_VALUE)));

        // --- Case 2: the wrapped filter carries no value -> Optional.empty() ---
        Mockito.when(((Boolean) hasValueMethod.invoke(filter))).thenReturn(false);
        filterField.set(accessor, filter);

        Optional<String> emptyResult = accessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must return an empty Optional if the filter has no value",
                emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.empty()));
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
