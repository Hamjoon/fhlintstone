// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ResourceAccessorR4;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.model.ResourceAccessorR4
// public Optional<String> getId()
public class ResourceAccessorR4_getId_1_SUTest {

    /** Logical id used by the sample resource below (no resource type prefix on purpose). */
    private static final String SAMPLE_ID = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";

    @Test
    public void testGetId() {
        // arrange: the accessor is backed by an (unused) accessor cache and a resource carrying an id
        final IAccessorCache cache = mock(IAccessorCache.class);

        final Patient patient = new Patient();
        patient.setId(SAMPLE_ID);

        final ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        // act
        final Optional<String> id = accessor.getId();

        // assert: the id of the wrapped resource is exposed as a present Optional
        assertNotNull("getId() must never return null", id);
        assertThat("getId() must be present for a resource with an id", id.isPresent(), is(true));
        assertThat(id.get(), equalTo(SAMPLE_ID));
    }
}
