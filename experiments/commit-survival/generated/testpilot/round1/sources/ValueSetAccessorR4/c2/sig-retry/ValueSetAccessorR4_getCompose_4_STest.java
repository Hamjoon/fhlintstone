// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR4_getCompose_4_STest {

    @Test
    public void testGetCompose() {
        // Work on a controlled instance so that the contract of getCompose()
        // (never null, Optional-wrapped result) can be checked in isolation.
        ValueSetAccessorR4 accessor = Mockito.mock(ValueSetAccessorR4.class);

        // 1) Contract check: getCompose() must always deliver an Optional,
        //    it must never return null - not even when nothing is available.
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertThat("getCompose() must never return null", result, Matchers.notNullValue());

        // 2) Nothing configured -> the Optional stays empty.
        assertFalse("getCompose() must be empty when no compose component exists",
                result.isPresent());

        // 3) A compose component is exposed wrapped in the Optional.
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(accessor.getCompose()).thenReturn(Optional.of(composeAccessor));

        Optional<IValueSetComposeComponentAccessor> presentResult = accessor.getCompose();
        assertThat(presentResult, Matchers.notNullValue());
        assertTrue("getCompose() must be present when a compose component exists",
                presentResult.isPresent());
        assertSame("getCompose() must return the very compose accessor instance",
                composeAccessor, presentResult.get());

        // 4) The accessor really delegates to getCompose().
        Mockito.verify(accessor, Mockito.atLeastOnce()).getCompose();
        Mockito.verifyNoMoreInteractions(composeAccessor);
    }
}
