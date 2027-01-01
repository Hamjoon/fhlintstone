// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

public class ResourceAccessorR4_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // --- case 1: the wrapped resource carries an id -------------------
        final var expectedId = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final var patientWithId = new Patient();
        patientWithId.setId(expectedId);

        final ResourceAccessorR4 accessorWithId = new ResourceAccessorR4(cache, patientWithId);

        final Optional<String> actualId = accessorWithId.getId();

        assertThat(actualId, Matchers.not(Matchers.nullValue()));
        assertTrue("getId() must return a present Optional for a resource with an id",
                actualId.isPresent());
        assertEquals(expectedId, actualId.get());
        assertThat(accessorWithId.getId(), Matchers.equalTo(Optional.of(expectedId)));

        // --- case 2: the wrapped resource has no id -----------------------
        final var patientWithoutId = new Patient();
        assertFalse("precondition: the sample resource must not have an id",
                patientWithoutId.hasId());

        final ResourceAccessorR4 accessorWithoutId = new ResourceAccessorR4(cache, patientWithoutId);

        final Optional<String> emptyId = accessorWithoutId.getId();

        assertThat(emptyId, Matchers.not(Matchers.nullValue()));
        assertThat(emptyId, Matchers.equalTo(Optional.empty()));
        assertFalse("getId() must return an empty Optional for a resource without an id",
                emptyId.isPresent());

        // --- case 3: repeated calls are stable / side effect free ---------
        assertThat(accessorWithId.getId(), Matchers.equalTo(Optional.of(expectedId)));
        assertThat(accessorWithoutId.getId(), Matchers.equalTo(Optional.<String>empty()));
    }
}
