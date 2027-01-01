package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementDefinitionAccessorR4_getDefinition_5_STest {

    @Test
    public void testGetDefinition() {
        final String definition = "The definition of the element.";

        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition(definition);

        // The accessor requires an IAccessorCache as first constructor argument.
        // For this test the cache is not used by getDefinition(), therefore null is sufficient.
        ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(null, elementDefinition);

        // The definition of the wrapped element has to be exposed as an Optional.
        assertThat(accessor.getDefinition(), Matchers.equalTo(Optional.of(definition)));

        // If the underlying element carries no definition, an empty Optional is returned.
        ElementDefinition emptyElementDefinition = new ElementDefinition();
        ElementDefinitionAccessorR4 emptyAccessor =
                new ElementDefinitionAccessorR4(null, emptyElementDefinition);

        assertThat(emptyAccessor.getDefinition().isPresent(), Matchers.is(false));
    }
}
