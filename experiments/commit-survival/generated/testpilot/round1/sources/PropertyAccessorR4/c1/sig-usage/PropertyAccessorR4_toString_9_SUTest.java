// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class PropertyAccessorR4_toString_9_SUTest {

    @Test
    public void testToString() {
        // Create an instance of the accessor under test without relying on a
        // specific constructor signature - the string representation must be
        // available for any instance of the type.
        final Object accessor = Mockito.mock(PropertyAccessorR4.class);

        final String result = accessor.toString();

        // toString() must never return null ...
        assertThat(result, Matchers.notNullValue(String.class));
        assertNotNull(result);

        // ... and it must identify the accessor type it belongs to.
        assertTrue("Expected '" + result + "' to mention the accessor type",
                result.contains("PropertyAccessorR4"));
    }
}
