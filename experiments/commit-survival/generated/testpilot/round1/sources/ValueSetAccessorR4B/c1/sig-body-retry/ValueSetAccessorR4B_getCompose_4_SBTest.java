package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSetCompose;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR4B_getCompose_4_SBTest {

    @Test
    public void testGetCompose() {
        // given a value set without any compose component and a mocked accessor cache
        ValueSet valueSet = new ValueSet();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSet);

        // when asking for the compose component
        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        // then the result must be an existing (empty) optional and the cache must not be touched
        assertThat(compose, Matchers.is(Matchers.notNullValue()));
        assertFalse("getCompose() must be empty if the value set has no compose component",
                compose.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));

        // given a value set that does contain a compose component
        ValueSetCompose composeComponent = new ValueSetCompose();
        valueSet.setCompose(composeComponent);
        IValueSetComposeComponentAccessor expectedAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(composeComponent, IValueSetComposeComponentAccessor.class))
                .thenReturn(expectedAccessor);

        // when asking for the compose component again
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // then the cached accessor of the compose component is returned
        assertTrue("getCompose() must be present if the value set has a compose component",
                result.isPresent());
        assertThat(result.get(), Matchers.instanceOf(IValueSetComposeComponentAccessor.class));
        assertSame(expectedAccessor, result.get());
        Mockito.verify(cache)
                .getAccessor(composeComponent, IValueSetComposeComponentAccessor.class);
    }
}
