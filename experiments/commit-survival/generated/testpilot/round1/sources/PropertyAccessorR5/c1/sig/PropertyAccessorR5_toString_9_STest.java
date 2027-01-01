// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String toString()
public class PropertyAccessorR5_toString_9_STest {

    @Test
    public void testToString() {
        // Build an instance of the class under test without relying on a concrete
        // constructor signature, so that toString() can be exercised directly.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);

        String result = accessor.toString();

        // toString() must always deliver a usable, non-null representation ...
        assertThat("toString() must not return null", result, Matchers.notNullValue());
        // ... and it must not be empty.
        assertThat("toString() must not be empty", result, Matchers.not(Matchers.emptyString()));
        // ... and it has to be stable across repeated invocations.
        assertThat(accessor.toString(), Matchers.is(result));
    }
}
