// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ResourceAccessorR4_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // --- case 1: the wrapped resource carries an id -------------------------
        final String expectedId = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";

        final Patient patientWithId = new Patient();
        patientWithId.setId(expectedId);

        final IAccessorCache cacheWithId = Mockito.mock(IAccessorCache.class);
        final ResourceAccessorR4 accessorWithId =
                new ResourceAccessorR4(cacheWithId, patientWithId);

        final Optional<String> actualId = accessorWithId.getId();

        assertThat(actualId, Matchers.not(Matchers.nullValue()));
        assertTrue("getId() must return a present Optional when the resource has an id",
                actualId.isPresent());
        assertEquals(expectedId, actualId.get());

        // repeated calls must stay stable (no side effects on the wrapped resource)
        assertEquals(expectedId, accessorWithId.getId().orElse(null));
        assertEquals(expectedId, patientWithId.getId());

        // --- case 2: the wrapped resource has no id -----------------------------
        final Patient patientWithoutId = new Patient();
        assertFalse("precondition: the fresh Patient must not have an id",
                patientWithoutId.hasId());

        final IAccessorCache cacheWithoutId = Mockito.mock(IAccessorCache.class);
        final ResourceAccessorR4 accessorWithoutId =
                new ResourceAccessorR4(cacheWithoutId, patientWithoutId);

        final Optional<String> emptyId = accessorWithoutId.getId();

        assertThat(emptyId, Matchers.not(Matchers.nullValue()));
        assertTrue("getId() must return an empty Optional when the resource has no id",
                emptyId.isEmpty());
        assertFalse(accessorWithoutId.getId().isPresent());
    }
}
