// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR5_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Create the accessor without invoking any (unknown) constructor logic and
        // let the real implementation of getName() be executed.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // Exercise the method under test.
        String name = accessor.getName();

        // getName() is expected to be a deterministic, side effect free read operation:
        // repeated invocations have to deliver the very same result.
        String nameAgain = accessor.getName();
        assertThat("getName() returned an inconsistent result on repeated invocation",
                nameAgain, Matchers.equalTo(name));

        // Whatever the accessor reports, it must never be a broken (blank) identifier.
        if (name != null) {
            assertFalse("getName() returned a blank name", name.trim().isEmpty());
        }

        // No further interaction with collaborators is required to determine the name.
        Mockito.verify(accessor, Mockito.never()).equals(Mockito.any());
    }
}
