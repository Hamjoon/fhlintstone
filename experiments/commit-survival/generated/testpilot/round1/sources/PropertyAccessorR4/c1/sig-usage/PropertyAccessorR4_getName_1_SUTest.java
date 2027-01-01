// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR4_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Create an instance without relying on a specific constructor signature,
        // while still delegating to the real implementation of getName().
        PropertyAccessorR4 accessor =
                Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        String name = accessor.getName();

        // getName() must deliver a usable identifier for this accessor ...
        assertThat(name, Matchers.notNullValue());

        // ... and it must be stable/deterministic for repeated invocations.
        assertThat(accessor.getName(), Matchers.equalTo(name));
        assertThat(accessor.getName(), Matchers.is(name));
    }
}
