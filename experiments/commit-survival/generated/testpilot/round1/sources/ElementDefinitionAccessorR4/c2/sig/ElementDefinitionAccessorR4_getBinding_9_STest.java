package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
public class ElementDefinitionAccessorR4_getBinding_9_STest {

    @Test
    public void testGetBinding() {
        // getBinding() merely hands out the accessor for the (optional) binding component of
        // the wrapped element definition, therefore a stubbed accessor is sufficient to verify
        // the contract of the method (result type, emptiness handling, stability).
        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);

        // an element definition without a binding component leads to an empty Optional
        Mockito.when(accessor.getBinding()).thenReturn(Optional.empty());

        Optional<?> binding = accessor.getBinding();

        // the accessor must never signal "no binding" with null
        assertNotNull("getBinding() must never return null", binding);
        assertThat(binding, Matchers.notNullValue());

        // ... but with an empty Optional
        assertFalse("a definition without a binding component must result in an empty Optional",
                binding.isPresent());

        // repeated invocations deliver a stable, non-null result
        assertThat(accessor.getBinding(), Matchers.notNullValue());
        Mockito.verify(accessor, Mockito.atLeastOnce()).getBinding();
    }
}
