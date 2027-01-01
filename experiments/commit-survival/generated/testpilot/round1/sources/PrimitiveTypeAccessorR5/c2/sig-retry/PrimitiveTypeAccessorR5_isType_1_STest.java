// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5
// // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType)
public class PrimitiveTypeAccessorR5_isType_1_STest {

    @Test
    public void testIsType() throws Exception {
        // PrimitiveTypeAccessorR5 does NOT provide a no-argument constructor.
        // Its only constructor is PrimitiveTypeAccessorR5(IAccessorCache, PrimitiveType),
        // therefore the two collaborators have to be handed over.
        // isType(...) is a plain predicate on the PrimitiveDatatype that is fed into it,
        // so the collaborators are not touched and may stay null here.
        // The type variable is bound to PrimitiveDatatype so that the call below
        // stays type safe no matter how T is used inside the class.
        PrimitiveTypeAccessorR5<PrimitiveDatatype> accessor =
                new PrimitiveTypeAccessorR5<PrimitiveDatatype>(null, null);

        assertNotNull("the accessor under test must not be null", accessor);

        // sanity check on the datatype enumeration that is fed into isType(...)
        PrimitiveDatatype[] allTypes = PrimitiveDatatype.values();
        assertNotNull("PrimitiveDatatype.values() must not be null", allTypes);
        assertTrue("PrimitiveDatatype must declare at least one value", allTypes.length > 0);

        // the predicate really has to be exposed as documented
        Method isType = PrimitiveTypeAccessorR5.class.getMethod("isType", PrimitiveDatatype.class);
        assertEquals("isType(...) must answer with a boolean", Boolean.class, isType.getReturnType());

        for (PrimitiveDatatype type : allTypes) {
            // isType(...) is a plain predicate: it must not change its answer
            // when it is called repeatedly with the very same argument
            boolean firstCall = accessor.isType(type);
            boolean secondCall = accessor.isType(type);
            assertTrue("isType(...) must return a stable result for " + type,
                    firstCall == secondCall);

            // the very same answer must also be delivered through the reflective view
            Object reflectiveResult = isType.invoke(accessor, type);
            assertNotNull("isType(...) must never return null for " + type, reflectiveResult);
            assertEquals("isType(...) must be consistent for " + type,
                    Boolean.valueOf(firstCall), reflectiveResult);
        }
    }
}
