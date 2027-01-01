// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTypeRefComponentAccessorR5_getCode_1_SBUTest {

    @Test
    public void testGetCode() {
        // The accessor cache is not used by getCode(), but it is part of the accessor's
        // construction, so a simple mock is sufficient here.
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the underlying TypeRefComponent carries a code -------------------
        final ElementDefinition.TypeRefComponent typeRefComponentWithCode =
                new ElementDefinition.TypeRefComponent();
        typeRefComponentWithCode.setCode("Patient");

        final ElementTypeRefComponentAccessorR5 accessorWithCode =
                new ElementTypeRefComponentAccessorR5(typeRefComponentWithCode, accessorCache);

        final Optional<String> code = accessorWithCode.getCode();

        assertThat(code, Matchers.notNullValue());
        assertThat(code.isPresent(), Matchers.is(true));
        assertThat(code.get(), Matchers.equalTo("Patient"));
        assertThat(code, Matchers.equalTo(Optional.of("Patient")));
        assertThat(code, Matchers.hasValue("Patient"));

        // --- case 2: the underlying TypeRefComponent has no code ----------------------
        final ElementDefinition.TypeRefComponent typeRefComponentWithoutCode =
                new ElementDefinition.TypeRefComponent();

        final ElementTypeRefComponentAccessorR5 accessorWithoutCode =
                new ElementTypeRefComponentAccessorR5(typeRefComponentWithoutCode, accessorCache);

        final Optional<String> emptyCode = accessorWithoutCode.getCode();

        assertThat(emptyCode, Matchers.notNullValue());
        assertThat(emptyCode.isPresent(), Matchers.is(false));
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));
        assertThat(emptyCode, Matchers.is(Optional.empty()));
    }
}
