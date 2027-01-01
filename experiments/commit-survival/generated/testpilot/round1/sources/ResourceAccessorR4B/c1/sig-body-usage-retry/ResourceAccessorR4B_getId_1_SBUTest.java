package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Patient;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ResourceAccessorR4B_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // --- case 1: the wrapped resource carries an id -------------------------
        final Patient patientWithId = new Patient();
        patientWithId.setId("3ca1884d-d3f0-495d-8ac6-87c71f8fff7e");

        final IAccessorCache cacheWithId = Mockito.mock(IAccessorCache.class);
        final ResourceAccessorR4B accessorWithId = new ResourceAccessorR4B(cacheWithId, patientWithId);
        final Optional<String> idOfResourceWithId = accessorWithId.getId();

        assertNotNull("getId() must never return null", idOfResourceWithId);
        assertTrue("An id must be reported when the resource has one", idOfResourceWithId.isPresent());
        assertEquals("3ca1884d-d3f0-495d-8ac6-87c71f8fff7e", idOfResourceWithId.get());
        assertThat(
                idOfResourceWithId,
                Matchers.is(Matchers.equalTo(Optional.of("3ca1884d-d3f0-495d-8ac6-87c71f8fff7e"))));

        // --- case 2: the wrapped resource does not carry an id ------------------
        final Patient patientWithoutId = new Patient();
        assertFalse("Precondition: the sample resource has no id", patientWithoutId.hasId());

        final IAccessorCache cacheWithoutId = Mockito.mock(IAccessorCache.class);
        final ResourceAccessorR4B accessorWithoutId = new ResourceAccessorR4B(cacheWithoutId, patientWithoutId);
        final Optional<String> idOfResourceWithoutId = accessorWithoutId.getId();

        assertNotNull("getId() must never return null", idOfResourceWithoutId);
        assertFalse("No id must result in an empty Optional", idOfResourceWithoutId.isPresent());
        assertEquals(Optional.empty(), idOfResourceWithoutId);
        assertThat(idOfResourceWithoutId, Matchers.is(Matchers.equalTo(Optional.empty())));
    }
}
