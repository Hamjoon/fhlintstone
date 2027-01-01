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

/**
 * Unit test for {@link ConceptSetFilterComponentAccessorR4B#getValue()}.
 *
 * <p>The accessor simply forwards the value of the wrapped concept set filter
 * component: {@code Optional.of(filter.getValue())} if {@code filter.hasValue()}
 * is {@code true}, otherwise {@code Optional.empty()}.</p>
 */
public class ConceptSetFilterComponentAccessorR4B_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Create the accessor without running its constructor, so that the wrapped
        // component can be replaced by a test double. All real methods stay active.
        final ConceptSetFilterComponentAccessorR4B accessor = Mockito.mock(
                ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // The accessor delegates to its private "filter" component.
        final Field filterField = ConceptSetFilterComponentAccessorR4B.class.getDeclaredField("filter");
        filterField.setAccessible(true);

        final Class<?> filterType = filterField.getType();
        final Object filter = Mockito.mock(filterType);
        final Method hasValue = filterType.getMethod("hasValue");
        final Method getValue = filterType.getMethod("getValue");

        // --- case 1: the wrapped component carries a value -------------------------
        Mockito.when((Boolean) hasValue.invoke(filter)).thenReturn(true);
        Mockito.when((String) getValue.invoke(filter)).thenReturn("urn:oid:2.16.840.1.113883.3.1.1");
        filterField.set(accessor, filter);

        final Optional<String> result = accessor.getValue();

        assertTrue("a present component value must be wrapped into an Optional", result.isPresent());
        assertEquals(Optional.of("urn:oid:2.16.840.1.113883.3.1.1"), result);
        assertEquals("urn:oid:2.16.840.1.113883.3.1.1", result.get());

        // --- case 2: the wrapped component carries no value ------------------------
        Mockito.reset(filter);
        Mockito.when((Boolean) hasValue.invoke(filter)).thenReturn(false);
        filterField.set(accessor, filter);

        assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse("an absent component value must result in an empty Optional",
                accessor.getValue().isPresent());
    }
}
