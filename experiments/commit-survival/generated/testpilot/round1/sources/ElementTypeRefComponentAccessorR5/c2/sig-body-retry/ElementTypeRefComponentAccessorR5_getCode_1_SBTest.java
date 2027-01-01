// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR5_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        // Case 1: the wrapped TypeRefComponent carries no code -> Optional.empty()
        ElementDefinition.TypeRefComponent typeRefComponentWithoutCode = new ElementDefinition.TypeRefComponent();
        assertFalse(typeRefComponentWithoutCode.hasCode());

        ElementTypeRefComponentAccessorR5 accessorWithoutCode =
                new ElementTypeRefComponentAccessorR5(null, typeRefComponentWithoutCode);

        Optional<String> emptyResult = accessorWithoutCode.getCode();
        assertNotNull("getCode() must never return null", emptyResult);
        assertFalse("getCode() must be empty if the component has no code", emptyResult.isPresent());
        assertEquals(Optional.empty(), emptyResult);

        // Case 2: the wrapped TypeRefComponent carries a code -> Optional.of(code)
        ElementDefinition.TypeRefComponent typeRefComponentWithCode = new ElementDefinition.TypeRefComponent();
        typeRefComponentWithCode.setCode("Patient");
        assertTrue(typeRefComponentWithCode.hasCode());

        ElementTypeRefComponentAccessorR5 accessorWithCode =
                new ElementTypeRefComponentAccessorR5(null, typeRefComponentWithCode);

        Optional<String> result = accessorWithCode.getCode();
        assertNotNull("getCode() must never return null", result);
        assertTrue("getCode() must be present if the component has a code", result.isPresent());
        assertEquals("Patient", result.get());
        assertEquals(Optional.of("Patient"), result);
    }
}
