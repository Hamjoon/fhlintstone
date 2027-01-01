// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;

// de.fhlintstone.accessors.model.ResourceAccessorR4
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.resource.hasId()) {
//             return Optional.of(this.resource.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ResourceAccessorR4_getId_1_SBTest {

    private IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    @Test
    public void testGetId() {
        // A resource that carries an id must be reported through getId()
        Resource patientWithId = new Patient();
        patientWithId.setId("Patient/123");

        ResourceAccessorR4 accessorWithId = new ResourceAccessorR4(newCache(), patientWithId);
        Optional<String> id = accessorWithId.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must be present for a resource with an id", id.isPresent());
        assertEquals("123", id.get());

        // A resource without an id must result in an empty Optional
        Resource patientWithoutId = new Patient();
        assertFalse("precondition: the resource must not have an id", patientWithoutId.hasId());

        ResourceAccessorR4 accessorWithoutId = new ResourceAccessorR4(newCache(), patientWithoutId);
        Optional<String> emptyId = accessorWithoutId.getId();

        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must be empty for a resource without an id", emptyId.isPresent());
        assertThat(emptyId, Matchers.equalTo(Optional.empty()));
    }
}
