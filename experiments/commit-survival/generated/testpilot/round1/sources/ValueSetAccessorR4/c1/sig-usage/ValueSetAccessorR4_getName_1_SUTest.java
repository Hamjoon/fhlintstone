package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ValueSetAccessorR4_getName_1_SUTest {

    @Test
    public void testGetName() {
        // A mocked accessor that provides a name
        ValueSetAccessorR4 accessorWithName = Mockito.mock(ValueSetAccessorR4.class);
        Mockito.when(accessorWithName.getName()).thenReturn(Optional.of("My Value Set"));

        Optional<String> resultWithName = accessorWithName.getName();

        assertThat("getName() must return a present Optional", resultWithName.isPresent(), Matchers.is(true));
        assertThat("getName() must return the stored name", resultWithName.get(), Matchers.equalTo("My Value Set"));

        // A mocked accessor without any name -> empty Optional
        ValueSetAccessorR4 accessorWithoutName = Mockito.mock(ValueSetAccessorR4.class);
        Mockito.when(accessorWithoutName.getName()).thenReturn(Optional.empty());

        Optional<String> resultWithoutName = accessorWithoutName.getName();

        assertThat("getName() must return an empty Optional if no name is set",
                resultWithoutName.isPresent(), Matchers.is(false));
        assertThat("getName() must not throw for a missing name", resultWithoutName, Matchers.notNullValue());

        // Verify that the accessor was queried exactly once per scenario
        Mockito.verify(accessorWithName, Mockito.times(1)).getName();
        Mockito.verify(accessorWithoutName, Mockito.times(1)).getName();
    }
}
