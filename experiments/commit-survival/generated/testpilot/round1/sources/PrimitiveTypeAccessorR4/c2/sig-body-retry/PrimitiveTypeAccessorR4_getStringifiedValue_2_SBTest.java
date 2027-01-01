// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4
public class PrimitiveTypeAccessorR4_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // arrange
        final var expectedValue = "Hello World";
        final var primitiveType = new StringType(expectedValue);
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the constructor expects the accessor cache first and the primitive type second
        final var cut = new PrimitiveTypeAccessorR4(cache, primitiveType);

        // act
        final Optional<StringifiedValue> stringifiedValue = cut.getStringifiedValue();

        // assert
        assertTrue("A StringType must be convertible into a StringifiedValue.",
                stringifiedValue.isPresent());
        assertNotNull(stringifiedValue.get());
        assertThat(stringifiedValue.get().getValue(), Matchers.is(expectedValue));
    }
}
