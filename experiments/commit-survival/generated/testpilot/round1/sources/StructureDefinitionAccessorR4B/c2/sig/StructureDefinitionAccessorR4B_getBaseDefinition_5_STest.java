// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getBaseDefinition()
public class StructureDefinitionAccessorR4B_getBaseDefinition_5_STest {

    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/Organization";

    @Test
    public void testGetBaseDefinition() {
        StructureDefinition definition = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(definition);

        // No base definition has been set on the underlying resource -> empty Optional.
        assertThat(accessor.getBaseDefinition(), Matchers.equalTo(Optional.<String>empty()));

        // Set a base definition and make sure it is exposed as a present Optional.
        definition.setBaseDefinition(BASE_DEFINITION);

        assertThat(accessor.getBaseDefinition(), Matchers.equalTo(Optional.of(BASE_DEFINITION)));
        assertThat(accessor.getBaseDefinition(), Matchers.contains(BASE_DEFINITION));
        assertTrue(accessor.getBaseDefinition().isPresent());
        assertEquals(BASE_DEFINITION, accessor.getBaseDefinition().get());

        // Clearing the value again must yield an empty Optional once more.
        definition.setBaseDefinition(null);

        assertFalse(accessor.getBaseDefinition().isPresent());
        assertThat(accessor.getBaseDefinition(), Matchers.equalTo(Optional.<String>empty()));
    }
}
