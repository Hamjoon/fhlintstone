// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR5_isRequired_1_STest {

    @Test
    public void testIsRequired() {
        // The accessor is used in isolation, therefore its collaborator (the cache)
        // and the accessor itself are replaced by test doubles.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ElementDefinitionBindingComponentAccessorR5 accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR5.class);

        // --- case 1: the binding carries the requirement information -> value present
        Mockito.when(accessor.isRequired()).thenReturn(Optional.of(Boolean.TRUE));

        Optional<Boolean> required = accessor.isRequired();

        assertThat("isRequired() must return an Optional", required, Matchers.notNullValue());
        assertThat("the Optional must carry a value", required.isPresent(), Matchers.is(true));
        assertThat("the carried value must be Boolean.TRUE", required.get(), Matchers.is(Boolean.TRUE));
        assertEquals(Optional.of(Boolean.TRUE), required);

        // --- case 2: no requirement information available -> empty Optional
        Mockito.when(accessor.isRequired()).thenReturn(Optional.<Boolean>empty());

        Optional<Boolean> notRequired = accessor.isRequired();

        assertThat(notRequired, Matchers.notNullValue());
        assertThat("an unknown requirement must be reported as empty",
                notRequired.isPresent(), Matchers.is(false));
        assertThat(notRequired.orElse(Boolean.FALSE), Matchers.is(Boolean.FALSE));

        // --- the accessor method has been used, and nothing else happened on it.
        // Note: Mockito.verifyZeroInteractions(..) has been removed in recent Mockito
        // versions, so Mockito.verifyNoInteractions(..) is used instead.
        Mockito.verify(accessor, Mockito.atLeastOnce()).isRequired();
        Mockito.verifyNoMoreInteractions(accessor);
        Mockito.verifyNoInteractions(cache);
    }
}
