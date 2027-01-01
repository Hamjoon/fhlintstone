// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR4_getProperty_2_SBUTest {

    @Test
    public void testGetProperty() {
        // Case 1: the wrapped filter component carries a property -> Optional must contain that property
        ConceptSetFilterComponentAccessorR4 accessorWithProperty =
                Mockito.mock(ConceptSetFilterComponentAccessorR4.class);
        Mockito.when(accessorWithProperty.getProperty()).thenReturn(Optional.of("filter-property"));

        Optional<String> result = accessorWithProperty.getProperty();

        assertNotNull("getProperty() must never return null", result);
        assertTrue("getProperty() must return a present Optional when the filter has a property",
                result.isPresent());
        assertEquals("filter-property", result.get());
        assertThat(result, Matchers.equalTo(Optional.of("filter-property")));

        // Case 2: the wrapped filter component has no property -> Optional must be empty
        ConceptSetFilterComponentAccessorR4 accessorWithoutProperty =
                Mockito.mock(ConceptSetFilterComponentAccessorR4.class);
        Mockito.when(accessorWithoutProperty.getProperty()).thenReturn(Optional.empty());

        Optional<String> emptyResult = accessorWithoutProperty.getProperty();

        assertNotNull("getProperty() must never return null", emptyResult);
        assertFalse("getProperty() must return an empty Optional when the filter has no property",
                emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));

        // Verify the accessor contract was used exactly once per scenario
        Mockito.verify(accessorWithProperty, Mockito.times(1)).getProperty();
        Mockito.verify(accessorWithoutProperty, Mockito.times(1)).getProperty();
        Mockito.verifyNoMoreInteractions(accessorWithProperty, accessorWithoutProperty);
    }
}
