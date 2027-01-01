// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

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
        // 1) A value set without a compose element must result in an empty Optional
        //    and the accessor cache must not be used at all.
        org.hl7.fhir.r4.model.ValueSet valueSetWithoutCompose = new org.hl7.fhir.r4.model.ValueSet();
        IAccessorCache cacheWithoutCompose = Mockito.mock(IAccessorCache.class);

        assertFalse("precondition: the value set must not have a compose element",
                valueSetWithoutCompose.hasCompose());

        ValueSetAccessorR4 accessorWithoutCompose = new ValueSetAccessorR4(valueSetWithoutCompose, cacheWithoutCompose);

        Optional<IValueSetComposeComponentAccessor> composeWithout = accessorWithoutCompose.getCompose();
        assertThat("getCompose() must never return null", composeWithout, Matchers.notNullValue());
        assertFalse("getCompose() must be empty when the value set has no compose",
                composeWithout.isPresent());
        assertEquals(Optional.empty(), composeWithout);
        Mockito.verifyNoMoreInteractions(cacheWithoutCompose);

        // 2) A value set with a compose element must deliver the accessor provided by the cache.
        org.hl7.fhir.r4.model.ValueSet valueSetWithCompose = new org.hl7.fhir.r4.model.ValueSet();
        org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent composeComponent =
                valueSetWithCompose.addComposeElement();

        assertTrue("precondition: the value set must have a compose element",
                valueSetWithCompose.hasCompose());
        assertSame("precondition: getCompose() must return the compose element",
                composeComponent, valueSetWithCompose.getCompose());

        IValueSetComposeComponentAccessor cachedAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(composeComponent, IValueSetComposeComponentAccessor.class))
                .thenReturn(cachedAccessor);

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(valueSetWithCompose, cache);

        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();
        assertThat("getCompose() must never return null", compose, Matchers.notNullValue());
        assertTrue("getCompose() must be present when the value set has a compose",
                compose.isPresent());
        assertSame("getCompose() must return the accessor taken from the cache",
                cachedAccessor, compose.get());
        Mockito.verify(cache).getAccessor(composeComponent, IValueSetComposeComponentAccessor.class);
    }
}
