// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
// @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR5_toString_1_SBTest {

    @Test
    public void testToString() {
        // The base accessor is delegated to, so replace it with a stub whose
        // toString() delivers a clearly recognizable value.
        Accessor base = Mockito.mock(Accessor.class);
        final String expected = "mocked-base-accessor";
        Mockito.when(base.toString()).thenReturn(expected);

        BaseAccessorR5 accessor = new BaseAccessorR5(base);

        // toString() must simply return the base's string representation.
        String result = accessor.toString();

        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.equalTo(expected));
        assertEquals(expected, result);
        assertNotEquals("toString() must not fall back to Object's default",
                BaseAccessorR5.class.getName() + "@0", result);
    }
}
