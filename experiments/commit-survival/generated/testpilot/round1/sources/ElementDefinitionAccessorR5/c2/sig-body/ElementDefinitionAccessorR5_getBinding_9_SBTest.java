// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.IElementDefinition;
import org.hl7.fhir.r5.model.IElementDefinitionBindingComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR5_getBinding_9_SBTest {

    @Test
    public void testGetBinding() throws Exception {
        IElementDefinition elementDefinition = Mockito.mock(IElementDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(elementDefinition, cache);

        // --- element definition without a binding -------------------------
        Mockito.when(elementDefinition.hasBinding()).thenReturn(false);

        Optional<IElementDefinitionBindingComponentAccessor> withoutBinding = accessor.getBinding();

        assertThat(withoutBinding.isPresent(), Matchers.is(false));
        assertEquals(Optional.empty(), withoutBinding);

        // --- element definition with a binding ----------------------------
        IElementDefinitionBindingComponent binding =
                Mockito.mock(IElementDefinitionBindingComponent.class);
        IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);

        Mockito.when(elementDefinition.hasBinding()).thenReturn(true);
        Mockito.when(elementDefinition.getBinding()).thenReturn(binding);
        Mockito.when(cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class))
                .thenReturn(bindingAccessor);

        Optional<IElementDefinitionBindingComponentAccessor> withBinding = accessor.getBinding();

        assertThat(withBinding.isPresent(), Matchers.is(true));
        assertThat(withBinding.get(), Matchers.sameInstance(bindingAccessor));
        assertEquals(bindingAccessor, withBinding.get());

        Mockito.verify(cache)
                .getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);
    }
}
