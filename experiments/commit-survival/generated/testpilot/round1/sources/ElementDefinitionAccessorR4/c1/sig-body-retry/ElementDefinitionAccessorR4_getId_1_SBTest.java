// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.elementDefinition.hasId()) {
//             return Optional.of(this.elementDefinition.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getId_1_SBTest {

    @Test
    public void testGetId() {
        // --- case 1: the wrapped ElementDefinition carries an id ---
        final String expectedId = "ElementDefinition-example";

        org.hl7.fhir.r4.model.ElementDefinition elementDefinition =
                new org.hl7.fhir.r4.model.ElementDefinition();
        elementDefinition.setId(expectedId);

        // The accessor requires an IAccessorCache plus the wrapped ElementDefinition.
        // getId() does not rely on the cache, therefore a null cache is sufficient here.
        ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(null, elementDefinition);

        Optional<String> result = accessor.getId();

        assertNotNull("getId() must never return null", result);
        assertTrue("getId() must be present when the ElementDefinition has an id", result.isPresent());
        assertEquals(expectedId, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedId)));

        // repeated calls must deliver the same value (no side effects)
        assertThat(accessor.getId(), Matchers.equalTo(Optional.of(expectedId)));

        // --- case 2: the wrapped ElementDefinition has no id ---
        org.hl7.fhir.r4.model.ElementDefinition withoutId =
                new org.hl7.fhir.r4.model.ElementDefinition();
        assertFalse("precondition: no id set", withoutId.hasId());

        ElementDefinitionAccessorR4 accessorWithoutId =
                new ElementDefinitionAccessorR4(null, withoutId);

        Optional<String> emptyResult = accessorWithoutId.getId();

        assertNotNull("getId() must never return null", emptyResult);
        assertFalse("getId() must be empty when the ElementDefinition has no id", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
