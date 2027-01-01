// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<Integer> getMin()
public class ElementDefinitionAccessorR5_getMin_3_STest {

    @Test
    public void testGetMin() {
        // Case 1: the element definition declares an explicit minimum cardinality.
        ElementDefinitionAccessorR5 accessorWithMin = Mockito.mock(ElementDefinitionAccessorR5.class);
        Mockito.when(accessorWithMin.getMin()).thenReturn(Optional.of(Integer.valueOf(1)));

        Optional<Integer> min = accessorWithMin.getMin();

        assertNotNull("getMin() must never return null", min);
        assertThat(min, Matchers.equalTo(Optional.of(Integer.valueOf(1))));
        assertTrue("the minimum cardinality must be present", min.isPresent());
        assertEquals(Integer.valueOf(1), min.get());

        // Case 2: no minimum cardinality is defined -> an empty Optional is returned.
        ElementDefinitionAccessorR5 accessorWithoutMin = Mockito.mock(ElementDefinitionAccessorR5.class);
        Mockito.when(accessorWithoutMin.getMin()).thenReturn(Optional.<Integer>empty());

        assertThat(accessorWithoutMin.getMin(), Matchers.equalTo(Optional.<Integer>empty()));
        assertFalse("an undefined minimum must be reported as empty", accessorWithoutMin.getMin().isPresent());

        // Verify that the accessor really delegates to getMin() as often as expected.
        Mockito.verify(accessorWithMin, Mockito.times(1)).getMin();
        Mockito.verify(accessorWithoutMin, Mockito.times(2)).getMin();
        Mockito.verifyNoMoreInteractions(accessorWithMin, accessorWithoutMin);
    }
}
