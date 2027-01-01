// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionBindingComponentAccessorR5_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: a strength is present on the binding component ---
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent bindingComponent = elementDefinition.getBinding();
        assertNotNull(bindingComponent);
        assertFalse(bindingComponent.hasStrength());

        CodeableConcept strength = new CodeableConcept();
        strength.addCoding(new Coding()
                .setSystem("http://terminology.hl7.org/CodeSystem/v2-0512")
                .setCode("required")
                .setDisplay("Required"));
        bindingComponent.setStrength(strength);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent, cache);

        Optional<?> optionalStrength = accessor.getStrength();

        assertThat(optionalStrength, Matchers.notNullValue());
        assertTrue("strength should be present", optionalStrength.isPresent());
        assertNotNull("strength value should not be null", optionalStrength.get());
        assertEquals(strength, optionalStrength.get());

        // --- case 2: no strength set -> Optional.empty() ---
        ElementDefinition otherElementDefinition = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent otherBindingComponent =
                otherElementDefinition.getBinding();
        assertNotNull(otherBindingComponent);
        assertFalse(otherBindingComponent.hasStrength());

        ElementDefinitionBindingComponentAccessorR5 emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR5(otherBindingComponent, cache);

        Optional<?> emptyStrength = emptyAccessor.getStrength();

        assertThat(emptyStrength, Matchers.notNullValue());
        assertFalse("strength should be empty", emptyStrength.isPresent());
    }
}
