// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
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
        // Build a mock for the wrapped "base" accessor and give it a
        // well-known textual representation.
        Accessor base = Mockito.mock(Accessor.class);
        Mockito.when(base.toString()).thenReturn("mocked-base-accessor");

        // The accessor under test delegates its toString() to the base accessor.
        BaseAccessorR5 accessor = new BaseAccessorR5(base);

        String result = accessor.toString();

        // It must be exactly the representation of the base accessor.
        assertNotNull(result);
        assertEquals("mocked-base-accessor", result);
        assertThat(result, Matchers.is(base.toString()));
        assertThat(result, Matchers.equalTo("mocked-base-accessor"));
    }
}
