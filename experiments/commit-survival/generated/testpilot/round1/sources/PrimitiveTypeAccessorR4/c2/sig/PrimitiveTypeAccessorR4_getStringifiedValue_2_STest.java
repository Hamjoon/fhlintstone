// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4
// // this method is not really complex, just long due to the number of types
//     public Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException
public class PrimitiveTypeAccessorR4_getStringifiedValue_2_STest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // given: an accessor for a supported primitive type (an Integer value)
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final Integer value = Integer.valueOf(42);
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, value);

        // when: the value is stringified
        Optional<?> result = accessor.getStringifiedValue();

        // then: a StringifiedValue is returned and it carries the original value
        assertThat("getStringifiedValue() must never return null", result, Matchers.notNullValue());
        assertTrue("the returned Optional must be present for a supported primitive type", result.isPresent());
        assertThat("the StringifiedValue must contain the stringified primitive value",
                String.valueOf(result.get()), Matchers.containsString("42"));
    }
}
