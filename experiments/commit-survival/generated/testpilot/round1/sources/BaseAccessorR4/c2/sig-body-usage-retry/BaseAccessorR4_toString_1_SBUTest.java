// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Patient;

public class BaseAccessorR4_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: build a small base resource that the accessor delegates to.
        final Patient base = new Patient();
        base.setId("Patient/base-accessor-r4");
        base.addName()
            .setUse(HumanName.NameUse.OFFICIAL)
            .given("Jane")
            .family("Doe");

        // Act: wrap the base resource in an accessor (instantiated through an
        // anonymous subclass so that the test also works if the accessor is abstract).
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final var accessor = new BaseAccessorR4(cache, base) {
        };

        final String actual = accessor.toString();

        // Assert: toString() simply forwards to the wrapped base resource.
        assertNotNull("toString() must not return null", actual);
        assertEquals(base.toString(), actual);
        assertThat(actual, Matchers.containsString("Jane"));
    }
}
