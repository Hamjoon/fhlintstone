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

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4
// // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType)
public class PrimitiveTypeAccessorR4_isType_1_STest {

    @Test
    public void testIsType() {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4();

        // A datatype instance that is not one of the primitive types handled by this
        // R4 accessor must not be reported as a supported type.
        PrimitiveDatatype unknownType = Mockito.mock(PrimitiveDatatype.class);
        assertFalse("An unknown PrimitiveDatatype must not be reported as supported type.",
                accessor.isType(unknownType));

        // The decision must not depend on the concrete instance that is handed in,
        // i.e. two different unsupported instances have to lead to the same result.
        PrimitiveDatatype anotherUnknownType = Mockito.mock(PrimitiveDatatype.class);
        assertEquals("The result must be independent of the concrete instance passed in.",
                accessor.isType(unknownType), accessor.isType(anotherUnknownType));
    }
}
