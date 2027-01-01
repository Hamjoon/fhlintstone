// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ValueSetAccessorR5_getCompose_4_SBTest {

    @Test
    public void testGetCompose() {
        // given
        IValueSet valueSet = Mockito.mock(IValueSet.class);
        IValueSetCompose compose = Mockito.mock(IValueSetCompose.class);
        IValueSetComposeComponentAccessor expectedComposeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Mockito.doReturn(expectedComposeAccessor).when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));

        ValueSetAccessorR5 valueSetAccessor = new ValueSetAccessorR5(valueSet, cache);

        // when / then : the value set carries no compose element -> Optional.empty()
        Mockito.when(valueSet.hasCompose()).thenReturn(false);

        Optional<IValueSetComposeComponentAccessor> composeResult = valueSetAccessor.getCompose();

        assertNotNull("getCompose() must never return null", composeResult);
        assertFalse("getCompose() must be empty when the value set has no compose element",
                composeResult.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));

        // when / then : the value set carries a compose element -> accessor taken from the cache
        Mockito.when(valueSet.hasCompose()).thenReturn(true);
        Mockito.when(valueSet.getCompose()).thenReturn(compose);

        composeResult = valueSetAccessor.getCompose();

        assertNotNull("getCompose() must never return null", composeResult);
        assertTrue("getCompose() must be present when the value set has a compose element",
                composeResult.isPresent());
        assertThat("the accessor delivered by the cache must be returned",
                composeResult.get(), Matchers.sameInstance(expectedComposeAccessor));
        Mockito.verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }
}
