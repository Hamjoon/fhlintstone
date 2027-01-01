package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR4B_getCompose_4_SBTest {

    @Test
    public void testGetCompose() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ValueSet valueSet = new ValueSet();

        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(valueSet, cache);

        // 1) A value set without a <compose> element must deliver an empty Optional
        //    and must not touch the accessor cache at all.
        assertFalse("A ValueSet without compose must not provide an accessor.",
                accessor.getCompose().isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));

        // 2) A value set carrying a <compose> element must deliver the cached
        //    compose component accessor taken from the wrapped model.
        ValueSet.Compose.ComposeComponent compose = new ValueSet.Compose.ComposeComponent();
        valueSet.setCompose(compose);

        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class))
                .thenReturn(expected);

        Optional<IValueSetComposeComponentAccessor> actual = accessor.getCompose();

        assertTrue("A ValueSet with compose must provide an accessor.", actual.isPresent());
        assertThat(actual.get(), is(sameInstance(expected)));
        Mockito.verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }
}
