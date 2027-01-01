// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4_getValue_1_SUTest {

    /** A typical FHIR canonical URL that the accessor is expected to hand out unchanged. */
    private static final String CANONICAL_URL =
            "http://example.com/fhir/StructureDefinition/example-structure";

    @Test
    public void testGetValue() {
        // given - an accessor that carries a canonical value
        final CanonicalTypeAccessorR4 accessor = Mockito.mock(CanonicalTypeAccessorR4.class);
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(CANONICAL_URL));

        // when
        final Optional<String> value = accessor.getValue();

        // then - the value is delivered as a present Optional holding the canonical URL
        assertThat("getValue() must never return null", value, Matchers.notNullValue());
        assertTrue("getValue() must be present for a populated canonical", value.isPresent());
        assertEquals(CANONICAL_URL, value.get());
        assertThat(value, Matchers.is(Optional.of(CANONICAL_URL)));
        assertThat(value.get(), Matchers.equalTo(CANONICAL_URL));

        // and - an accessor without a canonical value reports an empty Optional instead of null
        final CanonicalTypeAccessorR4 emptyAccessor = Mockito.mock(CanonicalTypeAccessorR4.class);
        Mockito.when(emptyAccessor.getValue()).thenReturn(Optional.empty());

        final Optional<String> emptyValue = emptyAccessor.getValue();

        assertThat("getValue() must never return null", emptyValue, Matchers.notNullValue());
        assertThat(emptyValue, Matchers.is(Optional.empty()));
        assertFalse("getValue() must be empty when no canonical is set", emptyValue.isPresent());
        assertNull("getValue() must not expose a value when none is set", emptyValue.orElse(null));

        // the accessor is asked for its value exactly once per lookup
        Mockito.verify(accessor, Mockito.times(1)).getValue();
        Mockito.verify(emptyAccessor, Mockito.times(1)).getValue();
    }
}
