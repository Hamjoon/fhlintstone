// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4
// // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType)
public class PrimitiveTypeAccessorR4_isType_1_STest {

    /**
     * Builds a usable PrimitiveType stand-in for the constructor of the class under test.
     * Works whether PrimitiveType is an enum (no mocking possible) or a regular
     * class / interface (mockable).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static PrimitiveType aPrimitiveType() {
        Class<?> primitiveTypeClass = PrimitiveType.class;

        if (primitiveTypeClass.isEnum()) {
            Object[] constants = primitiveTypeClass.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return (PrimitiveType) constants[0];
            }
        }

        return Mockito.mock(PrimitiveType.class);
    }

    @Test
    public void testIsType() {
        // arrange: the accessor under test needs an accessor cache and a primitive type
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("The accessor cache stand-in must not be null.", cache);

        PrimitiveType primitiveType = aPrimitiveType();
        assertNotNull("A PrimitiveType is required to instantiate the accessor under test.", primitiveType);

        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, primitiveType);
        assertNotNull("The accessor under test must be instantiated.", accessor);

        PrimitiveDatatype checkType = Mockito.mock(PrimitiveDatatype.class);
        assertNotNull("The mocked PrimitiveDatatype must not be null.", checkType);

        // act
        boolean result = accessor.isType(checkType);

        // assert: an arbitrary PrimitiveDatatype is not one of the primitive
        // types that PrimitiveTypeAccessorR4 is responsible for
        assertThat("isType() has to report an unknown PrimitiveDatatype as not supported.",
                result, Matchers.is(false));

        // the query is a pure, repeatable check - asking twice must give the same answer
        assertEquals("isType() must be stable for the very same argument.",
                result, accessor.isType(checkType));
    }
}
