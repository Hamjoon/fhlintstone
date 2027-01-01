// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B
// tests the conversion of a supported primitive type into a StringifiedValue
public class PrimitiveTypeAccessorR4B_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // given - an accessor holding a supported primitive type (StringType)
        final var primitiveType = StringType.builder()
                .withValue("some string value")
                .build();

        final var accessor = PrimitiveTypeAccessorR4B.builder()
                .withPrimitiveType(primitiveType)
                .build();

        // when
        final Optional<StringifiedValue> stringifiedValue = accessor.getStringifiedValue();

        // then - a value is returned and mapped to the correct datatype
        assertThat(stringifiedValue, Matchers.notNullValue());
        assertTrue("expected a StringifiedValue for a supported primitive type",
                stringifiedValue.isPresent());

        final var result = stringifiedValue.get();
        assertThat(result.getDatatype(), Matchers.is(PrimitiveDatatype.STRING));
        assertThat(result.getValue(), Matchers.is("some string value"));
        assertThat(result.getSetterMethod(), Matchers.is("setValue"));
        assertFalse("string types are not written as literals", result.getLiteral());
    }
}
