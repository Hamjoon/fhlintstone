// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.hl7.fhir.r4.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getShort()
public class ElementDefinitionAccessorR4_getShort_6_STest {

    @Test
    public void testGetShort() {
        // given
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setShort("A simple alias for the element");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(elementDefinition, accessorCache);

        // when
        Optional<String> shortValue = accessor.getShort();

        // then
        assertNotNull("getShort() must never return null", shortValue);
        assertTrue("getShort() must be present for a populated 'short' element", shortValue.isPresent());
        assertEquals("A simple alias for the element", shortValue.get());
        assertThat(shortValue, Matchers.equalTo(Optional.of("A simple alias for the element")));

        // the accessor must keep delegating to the wrapped element definition
        elementDefinition.setShort("Updated short description");
        assertThat(accessor.getShort(), Matchers.equalTo(Optional.of("Updated short description")));
    }
}
