// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getProperty()
// @Override
//     public Optional<String> getProperty() {
//         if (this.filter.hasProperty()) {
//             return Optional.of(this.filter.getProperty());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetFilterComponentAccessorR5_getProperty_2_SBTest {

    @Test
    public void testGetProperty() throws Exception {
        // Instantiate the accessor without relying on its constructor signature and
        // make sure the *real* implementation of getProperty() is executed.
        ConceptSetFilterComponentAccessorR5 accessor = Mockito.mock(
                ConceptSetFilterComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // Locate the collaborator field "filter" (declared either here or in a super class).
        Field filterField = null;
        for (Class<?> type = ConceptSetFilterComponentAccessorR5.class;
             type != null && filterField == null;
             type = type.getSuperclass()) {
            try {
                filterField = type.getDeclaredField("filter");
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super class
            }
        }
        assertNotNull("the accessor must provide a 'filter' field", filterField);
        filterField.setAccessible(true);

        Class<?> filterType = filterField.getType();
        Method hasProperty = filterType.getMethod("hasProperty");
        Method getProperty = filterType.getMethod("getProperty");

        // ---- Case 1: filter.hasProperty() == true -> Optional.of(filter.getProperty())
        Object filterWithProperty = Mockito.mock(filterType);
        Mockito.when(((Boolean) hasProperty.invoke(filterWithProperty))).thenReturn(Boolean.TRUE);
        Mockito.when(((String) getProperty.invoke(filterWithProperty)))
               .thenReturn("http://fhlintstone.de/concepts#property");
        filterField.set(accessor, filterWithProperty);

        Optional<String> result = accessor.getProperty();
        assertNotNull("getProperty() must never return null", result);
        assertTrue("a present property must be wrapped in an Optional", result.isPresent());
        assertEquals("http://fhlintstone.de/concepts#property", result.get());
        assertThat(result, Matchers.equalTo(Optional.of("http://fhlintstone.de/concepts#property")));

        // ---- Case 2: filter.hasProperty() == false -> Optional.empty()
        Object filterWithoutProperty = Mockito.mock(filterType);
        Mockito.when(((Boolean) hasProperty.invoke(filterWithoutProperty))).thenReturn(Boolean.FALSE);
        filterField.set(accessor, filterWithoutProperty);

        Optional<String> emptyResult = accessor.getProperty();
        assertNotNull("getProperty() must never return null", emptyResult);
        assertFalse("without a property an empty Optional must be returned", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
