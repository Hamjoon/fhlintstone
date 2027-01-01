// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR5_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // The accessor is instantiated without running its constructor, so the test does not
        // depend on the concrete FHIR component type that is wrapped by the accessor.
        final ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // getValue() evaluates the "filter" field of the accessor (hasValue()/getValue()).
        Field filterField = null;
        for (Class<?> owner = ConceptSetFilterComponentAccessorR5.class;
                owner != null && filterField == null;
                owner = owner.getSuperclass()) {
            try {
                filterField = owner.getDeclaredField("filter");
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        assertNotNull("The accessor is expected to provide a 'filter' field", filterField);
        filterField.setAccessible(true);

        final Class<?> filterType = filterField.getType();
        final Object filter = Mockito.mock(filterType);
        filterField.set(accessor, filter);

        final Method hasValueMethod = filterType.getMethod("hasValue");
        final Method getValueMethod = filterType.getMethod("getValue");

        // 1) the filter carries no value -> Optional.empty()
        Mockito.when(hasValueMethod.invoke(filter)).thenReturn(false);
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));

        // 2) the filter carries a value -> Optional.of(value)
        final String expectedValue = "http://example.com/CodeSystem/filter#test";
        Mockito.when(hasValueMethod.invoke(filter)).thenReturn(true);
        Mockito.when(getValueMethod.invoke(filter)).thenReturn(expectedValue);
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(expectedValue)));
    }
}
