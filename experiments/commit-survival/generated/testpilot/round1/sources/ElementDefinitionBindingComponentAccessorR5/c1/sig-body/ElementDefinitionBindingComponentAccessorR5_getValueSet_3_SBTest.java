// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r5.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<String> getValueSet()
// @Override
//     public Optional<String> getValueSet() {
//         if (this.bindingComponent.hasValueSet()) {
//             return Optional.of(this.bindingComponent.getValueSet());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR5_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // --- case 1: the binding component does carry a value set -------------------
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
        bindingComponent.setValueSet("http://fhlintstone.de/fhir/ValueSet/example");

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent);

        Optional<String> valueSet = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null.", valueSet);
        assertTrue("Expected the value set to be present.", valueSet.isPresent());
        assertThat(valueSet.get(), Matchers.equalTo("http://fhlintstone.de/fhir/ValueSet/example"));
        assertThat(valueSet, Matchers.equalTo(Optional.of("http://fhlintstone.de/fhir/ValueSet/example")));

        // --- case 2: the binding component has no value set -------------------------
        ElementDefinition.BindingComponent emptyBindingComponent = new ElementDefinition.BindingComponent();
        assertFalse("Precondition: no value set must be set.", emptyBindingComponent.hasValueSet());

        ElementDefinitionBindingComponentAccessorR5 emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR5(emptyBindingComponent);

        Optional<String> emptyValueSet = emptyAccessor.getValueSet();

        assertNotNull("getValueSet() must never return null.", emptyValueSet);
        assertFalse("Expected an empty optional when no value set is set.", emptyValueSet.isPresent());
        assertThat(emptyValueSet, Matchers.equalTo(Optional.empty()));
    }
}
