// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5
// // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType)
public class PrimitiveTypeAccessorR5_isType_1_STest {

    @Test
    public void testIsType() {
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5();

        // sanity check on the datatype enumeration that is fed into isType(...)
        PrimitiveDatatype[] allTypes = PrimitiveDatatype.values();
        assertNotNull("PrimitiveDatatype.values() must not be null", allTypes);
        assertTrue("PrimitiveDatatype must declare at least one value", allTypes.length > 0);

        int recognised = 0;
        for (PrimitiveDatatype type : allTypes) {
            // isType(...) is a plain predicate: it must not change its answer
            // when it is called repeatedly with the very same argument
            boolean firstCall = accessor.isType(type);
            boolean secondCall = accessor.isType(type);
            assertTrue("isType(...) must return a stable result for " + type,
                    firstCall == secondCall);

            if (firstCall) {
                recognised++;
            }
        }

        // the accessor exists to handle primitive datatypes, therefore it has to
        // accept at least one of the declared primitive datatypes
        assertTrue("PrimitiveTypeAccessorR5 did not recognise any primitive datatype",
                recognised > 0);
    }
}
