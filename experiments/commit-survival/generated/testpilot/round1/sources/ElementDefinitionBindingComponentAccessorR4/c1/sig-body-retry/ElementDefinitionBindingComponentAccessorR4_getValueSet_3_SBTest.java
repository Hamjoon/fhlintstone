package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<String> getValueSet()
// @Override
//     public Optional<String> getValueSet() {
//         if (this.bindingComponent.hasValueSet()) {
//             return Optional.of(this.bindingComponent.getValueSet());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR4_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        final String valueSetUrl = "http://example.org/fhir/ValueSet/binding-test";

        ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();

        // The accessor's constructor expects an IAccessorCache plus the binding component.
        // getValueSet() does not rely on the cache, so a null cache is sufficient here.
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(null, bindingComponent);

        // Case 1: no value set present -> Optional.empty()
        assertFalse(bindingComponent.hasValueSet());
        assertNull(bindingComponent.getValueSet());

        Optional<String> resultWithoutValueSet = accessor.getValueSet();
        assertNotNull(resultWithoutValueSet);
        assertThat(resultWithoutValueSet, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(resultWithoutValueSet.isPresent());

        // Case 2: value set present -> Optional.of(valueSet)
        bindingComponent.setValueSet(valueSetUrl);
        assertTrue(bindingComponent.hasValueSet());
        assertEquals(valueSetUrl, bindingComponent.getValueSet());

        Optional<String> resultWithValueSet = accessor.getValueSet();
        assertNotNull(resultWithValueSet);
        assertTrue(resultWithValueSet.isPresent());
        assertThat(resultWithValueSet, Matchers.equalTo(Optional.of(valueSetUrl)));
        assertEquals(valueSetUrl, resultWithValueSet.get());
    }
}
