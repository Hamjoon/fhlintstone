// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// usage #1
//         final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
//         if (sampleResource.isPresent()) {
//             final var patient = context.newJsonParser().parseResource(SpecializedPatient.class, sampleResource.get());
//
//             logger.info(
//                     "Resource is a SpecializedPatient with ID {} named {}",
//                     patient.getId(),
//                     patient.getNameFirstRep().getText());
//             logger.info(
//                     "The assigned phonetic letters are {}",
//                     patient.getPhonetic().stream().map(l -> l.getValue()).toList());
//             logger.info("The color preference data is:");
//             final var color = patient.getColor();
//             if (color.hasBasicColor()) {
//                 logger.info(
//                         "  Basic color: {} ({})",
//                         color.getBasicColor().getCode(),
//                         color.getBasicColor().getDisplay());
//             }
//             if (color.hasFullColor()) {
// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4B_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        final String canonicalUrl = "http://example.org/fhir/StructureDefinition/specialized-patient";

        final CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(canonicalUrl);
        assertNotNull("The accessor must not be null", accessor);

        final Optional<String> value = accessor.getValue();

        // getValue() must never return a null reference, but an (possibly empty) Optional
        assertNotNull("getValue() must return an Optional, never null", value);

        // For a populated canonical type the wrapped value is returned
        assertTrue("getValue() must report a value for a populated canonical type", value.isPresent());
        assertThat(value.get(), Matchers.is(canonicalUrl));

        // Repeated calls must deliver a stable result
        assertThat(accessor.getValue(), Matchers.is(value));
        assertThat(accessor.getValue().get(), Matchers.is(canonicalUrl));
    }
}
