// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Base;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BaseAccessorR5_toString_1_SBUTest {

    @Test
    public void testToString() {
        // The wrapped base object is the only collaborator of BaseAccessorR5#toString(),
        // so a mock is sufficient - no real FHIR instance is required.
        final Base base = Mockito.mock(Base.class);

        // The accessor also needs an accessor cache; it is not used by toString(),
        // therefore a plain mock is enough here.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // BaseAccessorR5 is instantiated through an (anonymous) subclass so that the test
        // works whether the accessor itself is abstract or concrete.
        final BaseAccessorR5 accessor = new BaseAccessorR5(cache, base) {
        };

        // toString() must never return null ...
        assertThat(accessor.toString(), Matchers.notNullValue());

        // ... and it must delegate to the wrapped base object.
        assertThat(accessor.toString(), Matchers.equalTo(base.toString()));
        assertEquals(base.toString(), accessor.toString());
    }
}
