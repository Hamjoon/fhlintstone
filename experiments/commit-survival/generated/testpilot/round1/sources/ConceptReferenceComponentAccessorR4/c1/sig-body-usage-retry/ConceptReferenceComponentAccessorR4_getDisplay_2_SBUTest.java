// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ConceptReference;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBUTest {

    @Test
    public void testGetDisplay() {
        // ------------------------------------------------------------------
        // Case 1: no display is present -> the accessor must report an empty
        //         Optional (never null).
        // ------------------------------------------------------------------
        ConceptReference componentWithoutDisplay = new ConceptReference();

        ConceptReferenceComponentAccessorR4 accessorWithoutDisplay =
                new ConceptReferenceComponentAccessorR4(
                        componentWithoutDisplay,
                        Mockito.mock(IAccessorCache.class));

        Optional<String> displayWithoutValue = accessorWithoutDisplay.getDisplay();
        assertNotNull("getDisplay() must never return null", displayWithoutValue);
        assertThat(displayWithoutValue, Matchers.equalTo(Optional.<String>empty()));

        // ------------------------------------------------------------------
        // Case 2: a display is present -> the accessor must return exactly
        //         that display text.
        // ------------------------------------------------------------------
        ConceptReference componentWithDisplay = new ConceptReference();
        componentWithDisplay.setValue(new Coding()
                .setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode")
                .setCode("AMB")
                .setDisplay("ambulatory"));
        componentWithDisplay.setDisplay("ambulatory");

        ConceptReferenceComponentAccessorR4 accessorWithDisplay =
                new ConceptReferenceComponentAccessorR4(
                        componentWithDisplay,
                        Mockito.mock(IAccessorCache.class));

        Optional<String> displayWithValue = accessorWithDisplay.getDisplay();
        assertNotNull("getDisplay() must never return null", displayWithValue);
        assertThat(displayWithValue, Matchers.equalTo(Optional.of("ambulatory")));
        assertThat(displayWithValue.get(), Matchers.is("ambulatory"));
    }
}
