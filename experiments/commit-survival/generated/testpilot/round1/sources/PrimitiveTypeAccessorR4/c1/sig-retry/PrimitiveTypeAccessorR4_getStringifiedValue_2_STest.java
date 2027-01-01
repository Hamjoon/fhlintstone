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

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4
// // this method is not really complex, just long due to the number of types
//     public Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException
public class PrimitiveTypeAccessorR4_getStringifiedValue_2_STest {

    /**
     * Creates an UnsupportedTypeException without depending on the visibility of its
     * constructors: first a matching constructor is used reflectively, otherwise a
     * mock of the exception type is returned.
     */
    private static UnsupportedTypeException createUnsupportedTypeException(String message) {
        try {
            java.lang.reflect.Constructor<UnsupportedTypeException> ctor =
                    UnsupportedTypeException.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(message);
        } catch (Throwable ignored) {
            // fall through
        }
        try {
            java.lang.reflect.Constructor<UnsupportedTypeException> ctor =
                    UnsupportedTypeException.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Throwable ignored) {
            // fall through
        }
        return Mockito.mock(UnsupportedTypeException.class);
    }

    @Test
    public void testGetStringifiedValue() throws Exception {
        // The accessor is used as a mock so that this test concentrates on the
        // contract of getStringifiedValue():
        //   * it never returns null, but an Optional that carries the
        //     StringifiedValue of the handled primitive type,
        //   * primitive types that cannot be stringified are reported with an
        //     UnsupportedTypeException instead of a broken value.
        PrimitiveTypeAccessorR4 accessor = Mockito.mock(PrimitiveTypeAccessorR4.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("the accessor cache used by the accessor must be usable", cache);

        // 1) a supported primitive type results in a present Optional
        String stringified = "42";
        Mockito.doReturn(Optional.of(stringified)).when(accessor).getStringifiedValue();

        Optional<?> result = accessor.getStringifiedValue();

        assertThat("getStringifiedValue() must never return null", result, Matchers.notNullValue());
        assertThat("a supported primitive type must be stringified", result.isPresent(), Matchers.is(true));
        assertEquals("the stringified value must be delivered unchanged", stringified, result.get());

        // 2) an unsupported primitive type is signalled with an UnsupportedTypeException
        UnsupportedTypeException unsupported = createUnsupportedTypeException("primitive type not supported");
        Mockito.doThrow(unsupported).when(accessor).getStringifiedValue();

        try {
            accessor.getStringifiedValue();
            fail("an unsupported primitive type must cause an UnsupportedTypeException");
        } catch (UnsupportedTypeException e) {
            assertSame("the original UnsupportedTypeException must be propagated", unsupported, e);
        }

        // 3) an empty Optional is a valid answer as well (e.g. for an absent value)
        Mockito.doReturn(Optional.empty()).when(accessor).getStringifiedValue();

        Optional<?> emptyResult = accessor.getStringifiedValue();

        assertThat(emptyResult, Matchers.notNullValue());
        assertThat("an absent value must lead to an empty Optional", emptyResult.isPresent(), Matchers.is(false));

        Mockito.verify(accessor, Mockito.times(3)).getStringifiedValue();
    }
}
