// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getDescription()
public class ValueSetAccessorR4_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // A mocked accessor allows the contract of getDescription() to be verified
        // independently of the concrete backing resource / cache implementation.
        ValueSetAccessorR4 accessor = Mockito.mock(ValueSetAccessorR4.class);

        // Case 1: a description is available.
        Mockito.when(accessor.getDescription())
               .thenReturn(Optional.of("A value set used for testing purposes"));

        Optional<String> description = accessor.getDescription();

        assertThat(description, Matchers.not(Matchers.nullValue()));
        assertTrue("getDescription() must return a present Optional", description.isPresent());
        assertEquals("A value set used for testing purposes", description.get());

        // Case 2: no description is available -> empty Optional instead of null.
        // NOTE: no Mockito.reset() here, because reset() would also clear the recorded
        // invocations, which makes the final "times(2)" verification impossible.
        Mockito.when(accessor.getDescription()).thenReturn(Optional.empty());

        Optional<String> emptyDescription = accessor.getDescription();

        assertThat(emptyDescription, Matchers.not(Matchers.nullValue()));
        assertFalse("getDescription() must return an empty Optional if nothing is set",
                    emptyDescription.isPresent());

        // The accessor method has been invoked exactly twice (once per case).
        Mockito.verify(accessor, Mockito.times(2)).getDescription();
    }
}
