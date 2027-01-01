// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5
// // this method is not really complex, just long due to the number of types
//     public Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException
public class PrimitiveTypeAccessorR5_getStringifiedValue_2_STest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // the accessor only needs the cache as a collaborator, so a plain mock is enough here
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // given a supported primitive type (an Integer)
        // the cache is the first constructor argument, the wrapped value the second one
        PrimitiveTypeAccessorR5 integerAccessor =
                new PrimitiveTypeAccessorR5(cache, Integer.valueOf(42));

        // when the value is stringified
        // the result type is taken from the accessor itself, so no external qualifier is needed
        var integerStringified = integerAccessor.getStringifiedValue();

        // then an Optional is returned (never null) and it carries the stringified value
        assertNotNull("getStringifiedValue() must never return null", integerStringified);
        assertTrue("an Integer is a supported primitive type and must be stringified",
                integerStringified.isPresent());
        assertThat("the Integer must be returned as its string representation",
                integerStringified.get().getValue(), Matchers.is("42"));

        // the same holds for another supported primitive type (a Boolean)
        PrimitiveTypeAccessorR5 booleanAccessor =
                new PrimitiveTypeAccessorR5(cache, Boolean.TRUE);

        var booleanStringified = booleanAccessor.getStringifiedValue();

        assertNotNull("getStringifiedValue() must never return null", booleanStringified);
        assertTrue("a Boolean is a supported primitive type and must be stringified",
                booleanStringified.isPresent());
        assertThat("the Boolean must be returned as its string representation",
                booleanStringified.get().getValue(), Matchers.is("true"));
    }
}
