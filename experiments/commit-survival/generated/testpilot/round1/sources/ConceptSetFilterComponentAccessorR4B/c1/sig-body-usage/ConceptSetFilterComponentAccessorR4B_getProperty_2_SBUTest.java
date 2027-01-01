// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class ConceptSetFilterComponentAccessorR4B_getProperty_2_SBUTest {

    @Test
    public void testGetProperty() throws Exception {
        // create an instance of the accessor without relying on a concrete constructor signature
        ConceptSetFilterComponentAccessorR4B accessor = Mockito.mock(
                ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull(accessor);

        // the accessor delegates to the wrapped filter component stored in its "filter" field
        Field filterField = resolveFilterField(accessor.getClass());
        assertNotNull("the accessor has to hold the wrapped filter component", filterField);
        filterField.setAccessible(true);

        Class<?> filterType = filterField.getType();
        Object filter = Mockito.mock(filterType);
        Method hasProperty = filterType.getMethod("hasProperty");
        Method readProperty = filterType.getMethod("getProperty");

        // --- case 1: the wrapped component carries a property -> the value is exposed ---
        Mockito.when(((Boolean) hasProperty.invoke(filter))).thenReturn(Boolean.TRUE);
        Mockito.when(readProperty.invoke(filter)).thenReturn("path/to/concept");
        filterField.set(accessor, filter);

        Optional<String> result = accessor.getProperty();
        assertNotNull("getProperty() must never return null", result);
        assertTrue("a present property must be reported", result.isPresent());
        assertThat(result.get(), Matchers.is("path/to/concept"));

        // --- case 2: the wrapped component has no property -> empty optional ---
        Mockito.when(hasProperty.invoke(filter)).thenReturn(Boolean.FALSE);
        filterField.set(accessor, filter);

        Optional<String> emptyResult = accessor.getProperty();
        assertNotNull("getProperty() must never return null", emptyResult);
        assertFalse("an absent property must lead to an empty optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.<String>empty()));

        // --- case 3: no filter component at all -> empty optional, no exception ---
        filterField.set(accessor, null);
        Optional<String> nullResult = accessor.getProperty();
        assertNotNull(nullResult);
        assertFalse(nullResult.isPresent());
    }

    /**
     * Locates the field holding the wrapped filter component (preferring the one named "filter").
     */
    private static Field resolveFilterField(Class<?> type) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if ("filter".equals(field.getName()) && isCandidate(field.getType())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (isCandidate(field.getType())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    /**
     * A candidate is a complex type offering the hasProperty()/getProperty() contract.
     */
    private static boolean isCandidate(Class<?> candidate) {
        if (candidate == null
                || candidate.isPrimitive()
                || candidate.isArray()
                || candidate.isEnum()
                || String.class.equals(candidate)
                || CharSequence.class.isAssignableFrom(candidate)
                || Number.class.isAssignableFrom(candidate)
                || Boolean.class.equals(candidate)
                || Character.class.equals(candidate)) {
            return false;
        }
        try {
            candidate.getMethod("hasProperty");
            candidate.getMethod("getProperty");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
