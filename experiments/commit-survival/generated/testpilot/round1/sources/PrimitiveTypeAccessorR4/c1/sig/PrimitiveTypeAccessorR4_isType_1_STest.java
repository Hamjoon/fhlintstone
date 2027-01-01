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

    @Test
    public void testIsType() {
        // arrange: the accessor under test plus a stand-in primitive datatype
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4();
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

        // the check must not modify the handed in datatype
        Mockito.verify(checkType, Mockito.never()).toString();
    }
}
