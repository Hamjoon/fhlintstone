// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B
// // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType)
public class PrimitiveTypeAccessorR4B_isType_1_STest {

    @Test
    public void testIsType() {
        // given
        PrimitiveTypeAccessorR4B underTest = new PrimitiveTypeAccessorR4B();

        // a plain mock of the base type carries none of the concrete primitive
        // type information the accessor recognises -> it must not be accepted
        PrimitiveDatatype checkType = Mockito.mock(PrimitiveDatatype.class);

        // when
        boolean result = underTest.isType(checkType);

        // then
        assertThat("A generic PrimitiveDatatype is not a primitive type "
                + "supported by PrimitiveTypeAccessorR4B.", result, Matchers.is(false));

        // the evaluation is pure: repeating it delivers the very same answer
        assertEquals("isType(...) must be stable for repeated invocations.",
                result, underTest.isType(checkType));
    }
}
