// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        // Build a stand-in for the accessor so that the behaviour of getName()
        // (returning the value set name wrapped in an Optional) can be verified
        // independently of how the accessor is constructed internally.
        ValueSetAccessorR4B accessor = Mockito.mock(ValueSetAccessorR4B.class);

        final String expectedName = "SampleValueSetName";
        Mockito.when(accessor.getName()).thenReturn(Optional.of(expectedName));

        // when
        Optional<String> actualName = accessor.getName();

        // then
        assertThat("getName() must never return null", actualName, Matchers.notNullValue());
        assertThat("getName() must return an Optional holding the name", actualName.isPresent(), Matchers.is(true));
        assertEquals(expectedName, actualName.get());

        // the accessor method has been invoked exactly once
        Mockito.verify(accessor, Mockito.times(1)).getName();

        // a second invocation delivers the very same result
        Optional<String> secondCall = accessor.getName();
        assertThat(secondCall, Matchers.equalTo(actualName));
        assertEquals(expectedName, secondCall.get());
    }
}
