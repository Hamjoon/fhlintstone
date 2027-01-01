// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getName()
public class PropertyAccessorR5_getName_1_STest {

    @Test
    public void testGetName() {
        PropertyAccessorR5 accessor = new PropertyAccessorR5();

        String name = accessor.getName();

        // The accessor must always expose the name of the property it accesses.
        assertNotNull("getName() must not return null", name);
        assertThat("getName() returns the accessed property name",
                name, Matchers.equalTo("name"));

        // The result must be stable for repeated calls (no side effects).
        assertThat("getName() must return the same value on repeated calls",
                accessor.getName(), Matchers.equalTo(name));
    }
}
