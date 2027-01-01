// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.Matchers.equalTo;

public class ResourceAccessorR5_getId_1_SBUTest {

    @Test
    public void testGetId() {
        final String expectedId = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";

        // given: a resource that carries an id
        final var patientWithId = new ca.uhn.hl7fhir.model.r5.Patient();
        patientWithId.setId(expectedId);

        final var accessorWithId = new ResourceAccessorR5(patientWithId);

        // when / then: the id of the wrapped resource is returned
        final Optional<String> idResult = accessorWithId.getId();
        assertNotNull(idResult);
        assertTrue(idResult.isPresent());
        assertEquals(expectedId, idResult.get());
        assertThat(idResult, equalTo(Optional.of(expectedId)));

        // given: a resource without an id
        final var patientWithoutId = new ca.uhn.hl7fhir.model.r5.Patient();

        final var accessorWithoutId = new ResourceAccessorR5(patientWithoutId);

        // when / then: an empty optional is returned
        final Optional<String> emptyResult = accessorWithoutId.getId();
        assertNotNull(emptyResult);
        assertFalse(emptyResult.isPresent());
        assertThat(emptyResult, equalTo(Optional.<String>empty()));
    }
}
