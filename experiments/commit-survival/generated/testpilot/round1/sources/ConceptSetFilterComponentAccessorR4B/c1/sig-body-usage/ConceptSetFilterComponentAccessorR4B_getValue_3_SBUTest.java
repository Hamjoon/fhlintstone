// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.Answers;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class ConceptSetFilterComponentAccessorR4B_getValue_3_SBUTest {

    /** Value that the wrapped ConceptSetFilterComponent reports for {@code getValue()}. */
    private static final String CONCEPT_SET_FILTER_VALUE =
            "https://example.com/fhir/ConceptMap/test-concept-set";

    @Test
    public void testGetValue() throws Exception {
        // --- Case 1: the wrapped ConceptSetFilterComponent carries a value ---------------
        // Expected behaviour: getValue() returns Optional.of(filter.getValue()).
        final ConceptSetFilterComponentAccessorR4B accessorWithValue = newAccessor(CONCEPT_SET_FILTER_VALUE);

        final Optional<String> value = accessorWithValue.getValue();
        assertNotNull("getValue() must never return null", value);
        assertTrue("getValue() must return a present Optional when the filter has a value",
                value.isPresent());
        assertEquals(CONCEPT_SET_FILTER_VALUE, value.get());
        assertThat(value, Matchers.is(Matchers.equalTo(Optional.of(CONCEPT_SET_FILTER_VALUE))));

        // --- Case 2: the wrapped ConceptSetFilterComponent carries no value --------------
        // Expected behaviour: getValue() returns Optional.empty().
        final ConceptSetFilterComponentAccessorR4B accessorWithoutValue = newAccessor(null);

        final Optional<String> emptyValue = accessorWithoutValue.getValue();
        assertNotNull("getValue() must never return null", emptyValue);
        assertFalse("getValue() must return an empty Optional when the filter has no value",
                emptyValue.isPresent());
        assertThat(emptyValue, Matchers.is(Matchers.equalTo(Optional.<String>empty())));
    }

    /**
     * Builds an accessor whose wrapped "filter" component reports {@code filterValue}
     * ({@code null} means "no value"). The real implementation of {@code getValue()} is
     * always executed, only the surrounding FHIR component is replaced by a stub.
     */
    private static ConceptSetFilterComponentAccessorR4B newAccessor(final String filterValue) throws Exception {
        final Field filterField = findField(ConceptSetFilterComponentAccessorR4B.class, "filter");
        final Class<?> filterType = filterField.getType();
        final Object filter = newFilter(filterType, filterValue);

        // Preferred path: use the constructor if it accepts the wrapped component directly.
        try {
            final Constructor<?> constructor =
                    ConceptSetFilterComponentAccessorR4B.class.getConstructor(filterType);
            return (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(filter);
        } catch (final NoSuchMethodException ignored) {
            // no such constructor -> fall back to field injection below
        }

        // Fallback: create the instance without running a constructor and inject the stub.
        // CALLS_REAL_METHODS keeps the production code of getValue() under test.
        final ConceptSetFilterComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        filterField.setAccessible(true);
        filterField.set(accessor, filter);
        return accessor;
    }

    /** Stub of the wrapped ConceptSetFilterComponent ({@code hasValue()} / {@code getValue()}). */
    private static Object newFilter(final Class<?> filterType, final String filterValue) {
        final Answer<Object> answer = invocation -> {
            final String methodName = invocation.getMethod().getName();
            if ("hasValue".equals(methodName)) {
                return Boolean.valueOf(filterValue != null);
            }
            if ("getValue".equals(methodName)) {
                return filterValue;
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        };
        return Mockito.mock(filterType, Mockito.withSettings().defaultAnswer(answer));
    }

    /** Looks up a declared field, walking up the class hierarchy if necessary. */
    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                // continue with the next (super) class
            }
        }
        throw new NoSuchFieldException("No field '" + name + "' found in " + type.getName());
    }
}
