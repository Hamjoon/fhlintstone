// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
public class ElementDefinitionAccessorR4B_getBinding_9_STest {

    @Test
    public void testGetBinding() {
        // the accessor needs a cache for the (nested) component accessors
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // an ElementDefinition without any binding element
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, accessorCache);

        // getBinding() must always deliver an Optional (never null) ...
        final Optional<?> binding = accessor.getBinding();
        assertThat("getBinding() must never return null", binding, Matchers.notNullValue());
        assertThat("getBinding() must return an Optional", binding, Matchers.instanceOf(Optional.class));

        // ... and it must be empty as long as no binding element exists
        assertFalse("an ElementDefinition without a binding must result in an empty Optional",
                binding.isPresent());

        // as soon as a binding element is present, getBinding() must return an accessor for it
        elementDefinition.setBinding(new ElementDefinition.BindingComponent());
        final Optional<?> bindingOfElement = accessor.getBinding();
        assertThat("getBinding() must return an Optional for an existing binding element",
                bindingOfElement, Matchers.notNullValue());
        assertThat("getBinding() must return an Optional for an existing binding element",
                bindingOfElement, Matchers.instanceOf(Optional.class));
    }
}
