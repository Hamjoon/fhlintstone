// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.ElementDefinition;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<String> getValueSet()
// @Override
//     public Optional<String> getValueSet() {
//         if (this.bindingComponent.hasValueSet()) {
//             return Optional.of(this.bindingComponent.getValueSet());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR4B_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // Case 1: the binding component carries a value set -> Optional.of(valueSet)
        ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        bindingComponent.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, bindingComponent);

        Optional<String> result = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null", result);
        assertTrue("getValueSet() must return a present Optional when a value set exists",
                result.isPresent());
        assertThat(result, Matchers.equalTo(
                Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender")));
        assertEquals("http://hl7.org/fhir/ValueSet/administrative-gender", result.get());

        // Case 2: no value set set -> Optional.empty()
        ElementDefinition.ElementDefinitionBindingComponent emptyBindingComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        assertFalse(emptyBindingComponent.hasValueSet());

        ElementDefinitionBindingComponentAccessorR4B emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, emptyBindingComponent);

        Optional<String> emptyResult = emptyAccessor.getValueSet();

        assertNotNull("getValueSet() must never return null", emptyResult);
        assertFalse("getValueSet() must be empty when no value set exists",
                emptyResult.isPresent());
        assertThat(emptyResult, Matchers.<Optional<String>>equalTo(Optional.empty()));
        assertEquals(Optional.empty(), emptyResult);
    }
}
