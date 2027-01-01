// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR4B_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: no strength element at all -> Optional.empty() ---
        org.hl7.fhir.r4.model.ElementDefinition.BindingComponent emptyComponent =
                new org.hl7.fhir.r4.model.ElementDefinition.BindingComponent();
        assertFalse("precondition: the component must not carry a strength",
                emptyComponent.hasStrength());

        ElementDefinitionBindingComponentAccessorR4B emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(emptyComponent, cache);

        Optional<BindingStrength> emptyResult = emptyAccessor.getStrength();
        assertNotNull("getStrength() must never return null", emptyResult);
        assertFalse("a missing strength must be reported as Optional.empty()",
                emptyResult.isPresent());

        // --- case 2: every supported strength value is mapped 1:1 ---
        org.hl7.fhir.r4.model.ElementDefinition.BindingComponent component =
                new org.hl7.fhir.r4.model.ElementDefinition.BindingComponent();
        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(component, cache);

        component.setStrength(org.hl7.fhir.r4.model.ElementDefinition.BindingStrength.EXAMPLE);
        assertThat(accessor.getStrength(),
                Matchers.equalTo(Optional.of(BindingStrength.EXAMPLE)));

        component.setStrength(org.hl7.fhir.r4.model.ElementDefinition.BindingStrength.EXTENSIBLE);
        assertThat(accessor.getStrength(),
                Matchers.equalTo(Optional.of(BindingStrength.EXTENSIBLE)));

        component.setStrength(org.hl7.fhir.r4.model.ElementDefinition.BindingStrength.PREFERRED);
        assertThat(accessor.getStrength(),
                Matchers.equalTo(Optional.of(BindingStrength.PREFERRED)));

        component.setStrength(org.hl7.fhir.r4.model.ElementDefinition.BindingStrength.REQUIRED);
        Optional<BindingStrength> requiredResult = accessor.getStrength();
        assertThat(requiredResult, Matchers.equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertEquals(BindingStrength.REQUIRED, requiredResult.get());

        // --- case 3: removing the strength again falls back to Optional.empty() ---
        component.strength = null;
        assertFalse("precondition: the strength was cleared",
                component.hasStrength());
        assertThat(accessor.getStrength(), Matchers.equalTo(Optional.<BindingStrength>empty()));
    }
}
