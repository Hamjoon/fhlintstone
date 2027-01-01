// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<String> getValueSet()
public class ElementDefinitionBindingComponentAccessorR4_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        final String expectedValueSet = "http://hl7.org/fhir/ValueSet/administrative-gender";

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the binding component carries a value set -------------------
        ElementDefinition.ElementDefinitionBindingComponent component =
                new ElementDefinition.ElementDefinitionBindingComponent();
        component.setValueSet(expectedValueSet);

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(cache, component);

        Optional<String> result = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null", result);
        assertTrue("getValueSet() must be present when a value set is defined", result.isPresent());
        assertEquals(expectedValueSet, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedValueSet)));

        // --- case 2: the binding component has no value set ----------------------
        ElementDefinition.ElementDefinitionBindingComponent emptyComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();

        ElementDefinitionBindingComponentAccessorR4 emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR4(cache, emptyComponent);

        Optional<String> emptyResult = emptyAccessor.getValueSet();

        assertNotNull("getValueSet() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
