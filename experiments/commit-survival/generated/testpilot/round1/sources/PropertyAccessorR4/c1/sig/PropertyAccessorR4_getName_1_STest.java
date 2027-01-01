// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getName()
public class PropertyAccessorR4_getName_1_STest {

    @Test
    public void testGetName() {
        PropertyAccessorR4 accessor = new PropertyAccessorR4();

        String name = accessor.getName();

        // getName() must deliver a usable property name ...
        assertThat(name, Matchers.notNullValue());

        // ... and it must be stable, i.e. repeated calls return the same value.
        assertThat(accessor.getName(), Matchers.equalTo(name));
    }
}
