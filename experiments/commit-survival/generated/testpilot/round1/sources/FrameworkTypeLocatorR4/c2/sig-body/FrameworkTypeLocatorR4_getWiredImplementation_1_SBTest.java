// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.Optional;

import com.squareup.javapoet.TypeName;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_getWiredImplementation_1_SBTest {

    private static final String STRUCTURE_DEFINITION_STRING =
            "http://hl7.org/fhir/StructureDefinition/string";
    private static final String FHIR_PATH_SYSTEM_STRING =
            "http://hl7.org/fhirpath/System.String";
    private static final String VALUE_SET_ADMINISTRATIVE_GENDER =
            "http://hl7.org/fhir/ValueSet/administrative-gender";
    private static final String NOT_WIRED =
            "http://hl7.org/fhir/StructureDefinition/Patient";

    @Test
    public void testGetWiredImplementation() {
        // The locator is only used as a carrier for the (static) curated mapping,
        // therefore a mock delegating to the real implementation is sufficient.
        final FrameworkTypeLocatorR4 cut = Mockito.mock(FrameworkTypeLocatorR4.class);
        Mockito.when(cut.getWiredImplementation(Mockito.anyString())).thenCallRealMethod();

        // --- wired primitive type -------------------------------------------------
        final Optional<TypeName> stringType = cut.getWiredImplementation(STRUCTURE_DEFINITION_STRING);
        assertThat("a wired resource URI must yield a result", stringType, Matchers.notNullValue());
        assertThat("the result must be present", stringType.isPresent(), Matchers.is(true));
        assertThat("the wired type must not be void", stringType.get(),
                Matchers.not(Matchers.equalTo(TypeName.VOID)));

        // the very same URI resolves to the very same type when called twice
        assertThat(cut.getWiredImplementation(STRUCTURE_DEFINITION_STRING), Matchers.equalTo(stringType));

        // --- equivalent FHIRPath type resolves to the same Java type ---------------
        final Optional<TypeName> fhirPathStringType = cut.getWiredImplementation(FHIR_PATH_SYSTEM_STRING);
        assertThat(fhirPathStringType, Matchers.equalTo(stringType));

        // --- wired value set -------------------------------------------------------
        final Optional<TypeName> genderType = cut.getWiredImplementation(VALUE_SET_ADMINISTRATIVE_GENDER);
        assertThat(genderType, Matchers.notNullValue());
        assertThat(genderType.isPresent(), Matchers.is(true));
        assertThat("the value set must map to a different type than the primitive string",
                genderType, Matchers.not(Matchers.equalTo(stringType)));

        // --- not wired -------------------------------------------------------------
        final Optional<TypeName> unwired = cut.getWiredImplementation(NOT_WIRED);
        assertThat("an unmapped URI must yield an empty Optional", unwired, Matchers.equalTo(Optional.empty()));
        assertFalse(unwired.isPresent());

        // --- sanity check on the untouched mock behaviour --------------------------
        assertNull("sanity: an unstubbed mock call returns null",
                Mockito.mock(FrameworkTypeLocatorR4.class).getWiredImplementation(NOT_WIRED));
    }
}
