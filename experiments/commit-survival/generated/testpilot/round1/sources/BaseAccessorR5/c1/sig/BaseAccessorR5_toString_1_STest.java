package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR5
// public String toString()
public class BaseAccessorR5_toString_1_STest {

    @Test
    public void testToString() {
        // Create an instance without relying on a concrete constructor signature.
        BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class);

        String result = accessor.toString();

        // toString() must never return null ...
        assertNotNull("toString() must not return null", result);

        // ... and it must produce a meaningful (non empty) representation
        // that refers to the accessor type.
        assertThat(result, Matchers.not(Matchers.isEmptyString()));
        assertThat(result, Matchers.containsString("BaseAccessorR5"));

        // Calling it again must deliver a stable representation.
        assertEquals(result, accessor.toString());
    }
}
