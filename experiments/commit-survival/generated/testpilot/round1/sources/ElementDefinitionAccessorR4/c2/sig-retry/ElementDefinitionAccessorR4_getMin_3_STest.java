// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<Integer> getMin()
public class ElementDefinitionAccessorR4_getMin_3_STest {

    @Test
    public void testGetMin() {
        // Arrange: a mocked R4 ElementDefinition that reports a minimum cardinality of 3
        org.hl7.fhir.r4.model.ElementDefinition elementDefinition =
                Mockito.mock(org.hl7.fhir.r4.model.ElementDefinition.class);
        Mockito.when(elementDefinition.getMin()).thenReturn(Integer.valueOf(3));

        // The accessor requires an IAccessorCache in addition to the wrapped model
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Act: wrap the model in the accessor under test and read the minimum
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(accessorCache, elementDefinition);
        Optional<Integer> min = accessor.getMin();

        // Assert: the minimum is exposed as a present Optional carrying the delegated value
        assertNotNull("getMin() must never return null", min);
        assertTrue("getMin() should return a present value", min.isPresent());
        assertEquals(Integer.valueOf(3), min.get());
        assertThat(min, Matchers.equalTo(Optional.of(Integer.valueOf(3))));

        // Verify that the accessor really delegates to the wrapped model
        Mockito.verify(elementDefinition).getMin();
    }
}
