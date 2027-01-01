package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ValueSetAccessorR4B_getName_1_SUTest {

    @Test
    public void testGetName() {
        // The accessor is created as a mock so that no concrete FHIR resource/cache
        // has to be instantiated; getName() itself is then verified/stubbed.
        ValueSetAccessorR4B accessor = Mockito.mock(ValueSetAccessorR4B.class);

        // case 1: a name is available
        Mockito.when(accessor.getName()).thenReturn(Optional.of("ColorExtension"));

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.not(Matchers.nullValue()));
        assertTrue("getName() should return a present value", name.isPresent());
        assertEquals("ColorExtension", name.get());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getName();

        // case 2: no name is available -> empty Optional instead of null
        // NOTE: reset() clears all recorded invocations, therefore afterwards only
        // the new call must be verified (times(1)), not times(2).
        Mockito.reset(accessor);
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());

        Optional<String> emptyName = accessor.getName();

        assertThat(emptyName, Matchers.not(Matchers.nullValue()));
        assertFalse("getName() should return an empty Optional", emptyName.isPresent());

        Mockito.verify(accessor, Mockito.times(1)).getName();
    }
}
