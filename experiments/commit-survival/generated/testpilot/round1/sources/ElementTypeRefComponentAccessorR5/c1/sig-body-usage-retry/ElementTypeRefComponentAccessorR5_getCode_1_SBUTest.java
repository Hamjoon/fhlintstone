// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTypeRefComponentAccessorR5_getCode_1_SBUTest {

    @Test
    public void testGetCode() {
        final String expectedCode = "http://terminology.hl7.org/CodeSystem/resource-types";

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- Case 1: the wrapped TypeRefComponent carries a code -------------------
        final ElementDefinition.TypeRefComponent componentWithCode =
                Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(componentWithCode.hasCode()).thenReturn(true);
        Mockito.when(componentWithCode.getCode()).thenReturn(expectedCode);

        final ElementTypeRefComponentAccessorR5 accessorWithCode =
                new ElementTypeRefComponentAccessorR5(cache, componentWithCode);

        final Optional<String> code = accessorWithCode.getCode();

        assertNotNull("getCode() must never return null.", code);
        assertTrue("A present code must be wrapped into an Optional.", code.isPresent());
        assertEquals(expectedCode, code.get());
        assertThat(code.get(), Matchers.is(expectedCode));

        // --- Case 2: the wrapped TypeRefComponent has no code ----------------------
        final ElementDefinition.TypeRefComponent componentWithoutCode =
                Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(componentWithoutCode.hasCode()).thenReturn(false);

        final ElementTypeRefComponentAccessorR5 accessorWithoutCode =
                new ElementTypeRefComponentAccessorR5(cache, componentWithoutCode);

        final Optional<String> emptyCode = accessorWithoutCode.getCode();

        assertNotNull("getCode() must never return null.", emptyCode);
        assertFalse("An absent code must result in an empty Optional.", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.is(Optional.empty()));

        Mockito.verify(componentWithCode).hasCode();
        Mockito.verify(componentWithCode).getCode();
        Mockito.verify(componentWithoutCode).hasCode();
    }
}
