package de.fhlintstone.accessors.model;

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
// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getValue()
public class ConceptSetFilterComponentAccessorR4_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // The accessor is fed by an accessor cache, which is replaced by a mock so that
        // no caching side effects influence the value that is delivered.
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // The wrapped component is not populated, therefore no value can be delivered.
        // Note: the constructor expects the accessor cache first and the wrapped
        // component second, so the arguments must be passed in this order.
        final ConceptSetFilterComponentAccessorR4 sut =
                new ConceptSetFilterComponentAccessorR4(accessorCache, null);

        final Optional<String> value = sut.getValue();

        // getValue() must never return null, it always signals "no value" via an empty Optional.
        assertThat(value, Matchers.notNullValue());
        assertThat(value, Matchers.equalTo(Optional.empty()));
        assertThat(value.isPresent(), Matchers.is(false));
        assertThat(value.orElse("<none>"), Matchers.equalTo("<none>"));
    }
}
