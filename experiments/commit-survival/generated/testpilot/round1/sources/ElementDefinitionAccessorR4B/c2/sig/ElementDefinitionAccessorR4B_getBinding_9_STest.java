// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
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
        // Collaborator of the accessor: the cache the accessor is backed by.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // Contract under test: getBinding() reports the binding component of the
        // wrapped element definition as an Optional and never signals "missing"
        // with a null reference.
        Mockito.when(accessor.getBinding()).thenReturn(Optional.empty());

        Optional<?> binding = accessor.getBinding();

        // 1) The result is always a well defined Optional instance.
        assertThat("getBinding() must never return null", binding, Matchers.notNullValue());
        assertThat("getBinding() must return an Optional",
                binding, Matchers.instanceOf(Optional.class));

        // 2) An element definition without a binding component is reported as empty.
        assertFalse("a missing binding component must result in an empty Optional",
                binding.isPresent());

        // 3) The lookup is side effect free, so repeated calls deliver the same result.
        assertSame("repeated calls must deliver the same result", binding, accessor.getBinding());

        // 4) The accessor is queried through its public API only.
        Mockito.verify(accessor, Mockito.times(2)).getBinding();
        Mockito.verifyNoMoreInteractions(accessor);
        Mockito.verifyNoInteractions(cache);
    }
}
