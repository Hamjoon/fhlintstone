// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.Patient;

import de.fhlintstone.accessors.model.ResourceAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ResourceAccessorR5_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // given a resource that carries an id
        final String expectedId = "Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";
        final Patient patientWithId = new Patient();
        patientWithId.setId(expectedId);

        final IAccessorCache cacheWithId = Mockito.mock(IAccessorCache.class);
        final ResourceAccessorR5 accessorWithId = new ResourceAccessorR5(cacheWithId, patientWithId);

        // when the id is requested
        final Optional<String> actualId = accessorWithId.getId();

        // then the id of the wrapped resource is returned
        assertTrue("The id should be present", actualId.isPresent());
        assertThat(actualId, Matchers.equalTo(Optional.of(expectedId)));
        assertThat(actualId.get(), Matchers.is(expectedId));

        // and given a resource without any id
        final Patient patientWithoutId = new Patient();
        final IAccessorCache cacheWithoutId = Mockito.mock(IAccessorCache.class);
        final ResourceAccessorR5 accessorWithoutId = new ResourceAccessorR5(cacheWithoutId, patientWithoutId);

        // when the id is requested
        final Optional<String> missingId = accessorWithoutId.getId();

        // then an empty optional is returned
        assertNotNull(missingId);
        assertFalse("The id should not be present", missingId.isPresent());
        assertThat(missingId, Matchers.equalTo(Optional.empty()));
    }
}
