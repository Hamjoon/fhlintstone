// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

// usage #1
//         final var context = FhirContext.forR4();
//         context.registerCustomType(ColorExtension.class);
//         context.registerCustomType(SpecializedPatient.class);
//
//         final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
//         if (sampleResource.isPresent()) {
//             final var patient = context.newJsonParser().parseResource(SpecializedPatient.class, sampleResource.get());
//             ...
//         }
//
// SUT under test: de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// Method under test: public Optional<String> getId()
public class ElementDefinitionAccessorR4_getId_1_SUTest {

    @Test
    public void testGetId() {
        // given: an element definition carrying an id
        final var elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.id");

        // when: the accessor is created for that element definition
        //       (the accessor requires an IAccessorCache plus the element definition)
        final var accessor = new ElementDefinitionAccessorR4(null, elementDefinition);

        // then: the id is exposed as an Optional holding the element's id
        final Optional<String> id = accessor.getId();

        assertNotNull(id);
        assertThat(id, Matchers.equalTo(Optional.of("ElementDefinition.id")));
        assertThat(id.get(), Matchers.is("ElementDefinition.id"));
    }
}
