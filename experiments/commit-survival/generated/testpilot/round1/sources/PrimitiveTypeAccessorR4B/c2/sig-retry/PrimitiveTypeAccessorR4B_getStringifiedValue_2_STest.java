package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PrimitiveTypeAccessorR4B_getStringifiedValue_2_STest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        final String expectedValue = "Hello FHIR World";

        // a primitive type (StringType) that carries a simple textual value
        final StringType primitiveType = new StringType(expectedValue);

        // PrimitiveTypeAccessorR4B is constructed with an IAccessorCache and the
        // primitive type itself. The cache is only consulted when nested/complex
        // values have to be resolved, so it is irrelevant for this test case.
        final PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(null, primitiveType);

        final Optional<StringifiedValue> stringifiedValue = accessor.getStringifiedValue();

        assertNotNull("getStringifiedValue() must never return null", stringifiedValue);
        assertTrue("A StringType must be convertible into a StringifiedValue",
                stringifiedValue.isPresent());
        assertThat("The stringified value must contain the original primitive value",
                stringifiedValue.get().getValue(), Matchers.is(expectedValue));
    }
}
