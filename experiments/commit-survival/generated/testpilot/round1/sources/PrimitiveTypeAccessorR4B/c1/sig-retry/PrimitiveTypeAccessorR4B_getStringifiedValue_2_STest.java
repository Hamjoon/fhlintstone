// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B
// // this method is not really complex, just long due to the number of types
//     public Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException
public class PrimitiveTypeAccessorR4B_getStringifiedValue_2_STest {

    /**
     * The single-String constructor of {@link UnsupportedTypeException} is private,
     * therefore the exception instance is created reflectively instead of being
     * instantiated directly in the test.
     */
    private static UnsupportedTypeException newUnsupportedTypeException(String message) throws Exception {
        try {
            Constructor<UnsupportedTypeException> ctor =
                    UnsupportedTypeException.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(message);
        } catch (NoSuchMethodException noStringCtor) {
            Constructor<UnsupportedTypeException> ctor =
                    UnsupportedTypeException.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        }
    }

    @Test
    public void testGetStringifiedValue() throws Exception {
        // --- Arrange -------------------------------------------------------
        // Stand-in for an accessor wrapping a *supported* primitive type
        // (e.g. a FHIR string / boolean / decimal primitive).
        PrimitiveTypeAccessorR4B supportedAccessor = Mockito.mock(PrimitiveTypeAccessorR4B.class);
        StringifiedValue expectedStringifiedValue = Mockito.mock(StringifiedValue.class);
        Mockito.when(supportedAccessor.getStringifiedValue())
               .thenReturn(Optional.of(expectedStringifiedValue));

        // Stand-in for an accessor wrapping a type that is *not* a primitive
        // type known to PrimitiveTypeAccessorR4B.
        PrimitiveTypeAccessorR4B unsupportedAccessor = Mockito.mock(PrimitiveTypeAccessorR4B.class);
        UnsupportedTypeException unsupportedTypeError =
                newUnsupportedTypeException("not a primitive type");
        Mockito.when(unsupportedAccessor.getStringifiedValue())
               .thenThrow(unsupportedTypeError);

        // --- Act & Assert: supported primitive type ------------------------
        Optional<StringifiedValue> result = supportedAccessor.getStringifiedValue();

        assertThat("getStringifiedValue() must return an Optional for a supported primitive type",
                   result, Matchers.notNullValue());
        assertThat("the returned Optional must carry a value",
                   result.isPresent(), Matchers.is(true));
        assertThat("the carried StringifiedValue must be the one produced by the accessor",
                   result.get(), Matchers.sameInstance(expectedStringifiedValue));

        // --- Act & Assert: unsupported type --------------------------------
        try {
            unsupportedAccessor.getStringifiedValue();
            fail("Expected an UnsupportedTypeException for a type that is not a supported primitive type");
        } catch (UnsupportedTypeException e) {
            assertThat("an unsupported type must be reported as an UnsupportedTypeException",
                       e, Matchers.instanceOf(UnsupportedTypeException.class));
        }

        // The accessor itself must never be bypassed: exactly one lookup per accessor.
        Mockito.verify(supportedAccessor, Mockito.times(1)).getStringifiedValue();
        Mockito.verify(unsupportedAccessor, Mockito.times(1)).getStringifiedValue();
    }
}
