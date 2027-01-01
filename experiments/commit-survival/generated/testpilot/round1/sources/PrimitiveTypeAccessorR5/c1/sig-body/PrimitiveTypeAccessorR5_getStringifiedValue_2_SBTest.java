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
public class PrimitiveTypeAccessorR5_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // given - a primitive type accessor holding a string type
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        final StringType stringType = Mockito.mock(StringType.class);
        Mockito.when(stringType.getValue()).thenReturn("fh-lintstone");

        final PrimitiveTypeAccessorR5 primitiveTypeAccessor =
                new PrimitiveTypeAccessorR5(accessorCache, stringType);

        // when
        final Optional<StringifiedValue> stringifiedValue = primitiveTypeAccessor.getStringifiedValue();

        // then - the string type is converted into a stringified value
        assertTrue("a stringified value is expected for a supported primitive type",
                stringifiedValue.isPresent());

        final StringifiedValue value = stringifiedValue.get();
        assertThat(value.getDatatype(), Matchers.is(PrimitiveDatatype.STRING));
        assertThat(value.getValue(), Matchers.is("fh-lintstone"));
        assertThat(value.getSetterMethod(), Matchers.is("setValue"));
    }
}
