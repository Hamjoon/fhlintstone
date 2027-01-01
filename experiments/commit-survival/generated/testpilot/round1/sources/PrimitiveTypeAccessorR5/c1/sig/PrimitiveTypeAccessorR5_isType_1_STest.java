// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PrimitiveTypeAccessorR5_isType_1_STest {

    @Test
    public void testIsType() {
        // The accessor is built on top of an accessor cache, so provide a stubbed cache.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache);

        // A datatype instance that is not one of the primitives served by this accessor
        // must never be reported as a matching type.
        PrimitiveDatatype foreignDatatype = Mockito.mock(PrimitiveDatatype.class);

        boolean result = accessor.isType(foreignDatatype);

        assertFalse("A datatype that is not handled by PrimitiveTypeAccessorR5 must not be reported as a type.",
                result);

        // The predicate is side effect free: repeated calls with the same argument stay stable.
        assertEquals("isType must return a stable result for the same argument.",
                result, accessor.isType(foreignDatatype));
    }
}
