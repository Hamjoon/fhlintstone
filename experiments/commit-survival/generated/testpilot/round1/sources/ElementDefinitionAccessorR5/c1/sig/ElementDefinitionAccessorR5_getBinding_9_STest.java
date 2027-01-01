// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
public class ElementDefinitionAccessorR5_getBinding_9_STest {

    @Test
    public void testGetBinding() {
        // The accessor delegates to the wrapped R5 model object, so the model is stubbed.
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(elementDefinition);

        // --- Case 1: the model carries no binding component -------------------
        Mockito.when(elementDefinition.getBinding()).thenReturn(null);

        Optional<?> bindingWithoutComponent = accessor.getBinding();
        assertNotNull("getBinding() must never return null, but an empty Optional", bindingWithoutComponent);
        assertThat("a missing binding must be reported as an empty Optional",
                bindingWithoutComponent, Matchers.empty());
        assertFalse(accessor.getBinding().isPresent());

        // --- Case 2: the model carries a binding component --------------------
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
        bindingComponent.setValueUri("http://example.org/fhir/ValueSet/example");
        Mockito.when(elementDefinition.getBinding()).thenReturn(bindingComponent);

        Optional<?> bindingWithComponent = accessor.getBinding();
        assertNotNull("getBinding() must never return null, but an Optional", bindingWithComponent);
        assertTrue("an existing binding must be reported as a present Optional",
                bindingWithComponent.isPresent());
        assertNotNull("the present Optional must carry the binding accessor",
                bindingWithComponent.get());

        // --- Case 3: the result is stable for repeated invocations ------------
        assertTrue("repeated calls must stay consistent", accessor.getBinding().isPresent());
        assertThat(accessor.getBinding(), Matchers.not(Matchers.empty()));

        Mockito.verify(elementDefinition, Mockito.atLeastOnce()).getBinding();
    }
}
