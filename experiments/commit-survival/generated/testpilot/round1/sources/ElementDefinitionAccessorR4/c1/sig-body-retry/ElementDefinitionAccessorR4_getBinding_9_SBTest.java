package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ElementDefinitionAccessorR4_getBinding_9_SBTest {

    @Test
    public void testGetBinding() {
        // given
        ElementDefinition elementDefinition = mock(ElementDefinition.class);
        IAccessorCache cache = mock(IAccessorCache.class);
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);

        // case 1: the element definition carries no binding -> Optional.empty() and the cache is untouched
        when(elementDefinition.hasBinding()).thenReturn(false);

        Optional<IElementDefinitionBindingComponentAccessor> missingBinding = accessor.getBinding();

        assertFalse(missingBinding.isPresent());
        assertEquals(Optional.empty(), missingBinding);
        verify(cache, never()).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));

        // case 2: the element definition carries a binding -> the accessor is delivered by the cache
        // the concrete component type is taken from a fresh ElementDefinition, so no explicit type name is needed
        Object bindingComponent = new ElementDefinition().getBinding();
        IElementDefinitionBindingComponentAccessor expectedAccessor =
                mock(IElementDefinitionBindingComponentAccessor.class);

        when(elementDefinition.hasBinding()).thenReturn(true);
        doReturn(bindingComponent).when(elementDefinition).getBinding();
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(expectedAccessor);

        Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();

        assertTrue(binding.isPresent());
        assertSame(expectedAccessor, binding.get());
        verify(cache).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
    }
}
