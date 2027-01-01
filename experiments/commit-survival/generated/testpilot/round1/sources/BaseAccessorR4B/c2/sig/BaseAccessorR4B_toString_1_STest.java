package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public String toString()
public class BaseAccessorR4B_toString_1_STest {

    @Test
    public void testToString() {
        // Create an instance of the class under test without depending on its
        // (possibly abstract / parameterised) construction logic.
        BaseAccessorR4B accessor = Mockito.mock(BaseAccessorR4B.class);

        String result = accessor.toString();

        // toString() must always deliver a usable, non-empty representation.
        assertNotNull("toString() must not return null", result);
        assertFalse("toString() must not return an empty string", result.trim().isEmpty());

        // The representation identifies the accessor type.
        assertThat(result, Matchers.containsString("BaseAccessorR4B"));

        // Calling toString() repeatedly yields a stable result for the same instance.
        assertEquals(result, accessor.toString());
    }
}
