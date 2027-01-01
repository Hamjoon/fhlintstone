// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementDefinitionBindingComponentAccessorR4B_isRequired_1_SBTest {

    @Test
    public void testIsRequired() {
        // 1) strength == REQUIRED  ->  Optional.of(true)
        final ElementDefinition.ElementDefinitionBindingComponent requiredComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        requiredComponent.setStrength(Enumerations.BindingStrength.REQUIRED);

        final ElementDefinitionBindingComponentAccessorR4B requiredAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(requiredComponent);

        final Optional<Boolean> requiredResult = requiredAccessor.isRequired();
        assertTrue("A binding with strength 'required' must be reported.", requiredResult.isPresent());
        assertThat(requiredResult, Matchers.equalTo(Optional.of(Boolean.TRUE)));
        assertEquals(Boolean.TRUE, requiredResult.get());

        // 2) strength != REQUIRED  ->  Optional.of(false)
        final ElementDefinition.ElementDefinitionBindingComponent optionalComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        optionalComponent.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        final ElementDefinitionBindingComponentAccessorR4B optionalAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(optionalComponent);

        final Optional<Boolean> optionalResult = optionalAccessor.isRequired();
        assertTrue("A binding with a strength set must be reported.", optionalResult.isPresent());
        assertThat(optionalResult, Matchers.equalTo(Optional.of(Boolean.FALSE)));
        assertEquals(Boolean.FALSE, optionalResult.get());

        // 3) no strength at all  ->  Optional.empty()
        final ElementDefinition.ElementDefinitionBindingComponent strengthlessComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        assertFalse("The fixture must not carry a strength.", strengthlessComponent.hasStrength());

        final ElementDefinitionBindingComponentAccessorR4B strengthlessAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(strengthlessComponent);

        final Optional<Boolean> strengthlessResult = strengthlessAccessor.isRequired();
        assertFalse("Without a strength no result may be reported.", strengthlessResult.isPresent());
        assertEquals(Optional.empty(), strengthlessResult);
    }
}
