package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<IValueSetComposeComponentAccessor> getCompose()
// @Override
//     public Optional<IValueSetComposeComponentAccessor> getCompose() {
//         if (this.valueSet.hasCompose()) {
//             return Optional.of(
//                     getCache().getAccessor(this.valueSet.getCompose(), IValueSetComposeComponentAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR4_getCompose_4_SBTest {

    @Test
    public void testGetCompose() {
        // given: a value set without a compose element and a mocked accessor cache
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ValueSet valueSet = new ValueSet();

        // the accessor is built from the cache and the resource (cache comes first)
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        // when / then: no compose element -> the optional stays empty and the cache is untouched
        assertFalse(valueSet.hasCompose());

        Optional<IValueSetComposeComponentAccessor> composeWithoutElement = accessor.getCompose();

        assertThat(composeWithoutElement.isPresent(), Matchers.is(false));
        assertEquals(Optional.empty(), composeWithoutElement);
        Mockito.verifyNoMoreInteractions(cache);

        // given: the value set now carries a compose element
        // (the compose list itself is used as the cache key, therefore no concrete
        //  compose component type has to be instantiated here)
        List<?> composeElements = valueSet.getCompose();
        composeElements.add(null);
        assertTrue(valueSet.hasCompose());

        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(composeElements, IValueSetComposeComponentAccessor.class))
                .thenReturn(expected);

        // when / then: the compose element is wrapped by an accessor taken from the cache
        Optional<IValueSetComposeComponentAccessor> composeWithElement = accessor.getCompose();

        assertThat(composeWithElement.isPresent(), Matchers.is(true));
        assertEquals(Optional.of(expected), composeWithElement);
        assertEquals(expected, composeWithElement.get());

        Mockito.verify(cache).getAccessor(composeElements, IValueSetComposeComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
