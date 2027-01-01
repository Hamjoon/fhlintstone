// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBUTest {

    @Test
    public void testGetDisplay() {
        // The accessor is built around a FHIR R4 concept reference component.
        org.hl7.fhir.r4.model.ConceptReference.ConceptReferenceComponent component =
                new org.hl7.fhir.r4.model.ConceptReference.ConceptReferenceComponent();

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(component, Mockito.mock(IAccessorCache.class));

        // No display present -> the accessor must report an empty Optional.
        Optional<String> displayWithoutValue = accessor.getDisplay();
        assertNotNull("getDisplay() must never return null", displayWithoutValue);
        assertThat(displayWithoutValue, Matchers.equalTo(Optional.<String>empty()));

        // A display is present -> the accessor must return exactly that display text.
        component.setValue(new org.hl7.fhir.r4.model.Coding()
                .setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode")
                .setCode("AMB")
                .setDisplay("ambulatory"));

        Optional<String> displayWithValue = accessor.getDisplay();
        assertNotNull("getDisplay() must never return null", displayWithValue);
        assertThat(displayWithValue, Matchers.equalTo(Optional.of("ambulatory")));
        assertThat(displayWithValue.get(), Matchers.is("ambulatory"));
    }
}
