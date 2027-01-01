// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<String> getValueSet()
public class ElementDefinitionBindingComponentAccessorR5_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        final String expectedValueSet = "http://hl7.org/fhir/ValueSet/administrative-gender";

        // --- arrange: a binding component that carries a value set ---
        ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        bindingComponent.setValueSet(expectedValueSet);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent, accessorCache);

        // --- act ---
        Optional<String> valueSet = accessor.getValueSet();

        // --- assert ---
        assertNotNull("getValueSet() must never return null", valueSet);
        assertTrue("getValueSet() must be present when a value set is defined", valueSet.isPresent());
        assertEquals(expectedValueSet, valueSet.get());
        assertThat(accessor.getValueSet(), Matchers.equalTo(Optional.of(expectedValueSet)));

        // --- a binding component without a value set yields an empty Optional ---
        ElementDefinition.ElementDefinitionBindingComponent emptyComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR5 emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR5(emptyComponent, accessorCache);

        Optional<String> emptyValueSet = emptyAccessor.getValueSet();
        assertNotNull(emptyValueSet);
        assertFalse("getValueSet() must be empty when no value set is defined", emptyValueSet.isPresent());
        assertEquals(Optional.empty(), emptyValueSet);
    }
}
