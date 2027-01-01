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

public class PrimitiveTypeAccessorR4B_isType_1_STest {

    @Test
    public void testIsType() {
        // isType(...) is a pure type check, therefore a plain instance of the
        // accessor under test is sufficient - nothing has to be stubbed.
        PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B();

        // A bare PrimitiveDatatype mock is not an instance of any of the concrete
        // primitive datatypes the accessor knows about, so it must be rejected.
        PrimitiveDatatype unknownType = Mockito.mock(PrimitiveDatatype.class);

        boolean result = accessor.isType(unknownType);

        assertFalse("isType(...) must not accept a PrimitiveDatatype that is not one "
                + "of the primitive types supported by PrimitiveTypeAccessorR4B", result);

        // The check is side effect free, so repeating it has to deliver the same answer.
        assertEquals("isType(...) must be deterministic for the same argument",
                result, accessor.isType(unknownType));
    }
}
