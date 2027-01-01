// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class PrimitiveTypeAccessorR4_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // given an accessor that does not hold any primitive type (yet)
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache);

        // when the stringified value is requested
        final var result = accessor.getStringifiedValue();

        // then the shortcut for a missing value is taken and no StringifiedValue is built
        assertTrue("an empty primitive type must not be converted", result.isEmpty());
        assertThat(result, Matchers.is(Optional.empty()));

        // and the accessor stays usable/repeatable without throwing an UnsupportedTypeException
        final var resultAgain = accessor.getStringifiedValue();
        assertThat(resultAgain, Matchers.is(Optional.empty()));
    }
}
