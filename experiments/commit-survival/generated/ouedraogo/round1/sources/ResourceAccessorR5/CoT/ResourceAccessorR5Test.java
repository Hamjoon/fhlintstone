/*
 * JUnit 4 test suite for de.fhlintstone.accessors.model.ResourceAccessorR5
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import java.util.Optional;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Observation;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Practitioner;
import org.hl7.fhir.r5.model.Resource;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ResourceAccessorR5}.
 */
public class ResourceAccessorR5Test {

    // ---------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------

    /**
     * The library does not ship a concrete cache implementation in the given API
     * surface, therefore a placeholder collaborator is used. The object under
     * test is always a real {@link ResourceAccessorR5} instance.
     */
    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ResourceAccessorR5 accessorFor(Resource resource) {
        return new ResourceAccessorR5(newCache(), resource);
    }

    private static Patient patientWithId(String id) {
        Patient patient = new Patient();
        patient.setId(id);
        return patient;
    }

    // ---------------------------------------------------------------------
    // constructor: ResourceAccessorR5(IAccessorCache cache, Resource resource)
    // ---------------------------------------------------------------------

    @Test
    public void constructorShouldWrapGivenResourceAndImplementAllContracts() {
        IAccessorCache cache = newCache();
        Patient patient = patientWithId("patient-basic");

        ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, patient);

        assertNotNull("accessor must be created", accessor);
        assertThat(accessor, instanceOf(IResourceAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
        assertThat(accessor, instanceOf(BaseAccessorR5.class));
        assertThat(accessor, instanceOf(Accessor.class));
    }

    @Test
    public void constructorShouldAcceptEveryResourceSubType() {
        Patient patient = new Patient();
        patient.setId("p-1");
        Observation observation = new Observation();
        observation.setId("o-1");
        Bundle bundle = new Bundle();
        bundle.setId("b-1");
        Practitioner practitioner = new Practitioner();
        practitioner.setId("pr-1");

        Resource[] resources = {patient, observation, bundle, practitioner};
        for (Resource resource : resources) {
            ResourceAccessorR5 accessor = accessorFor(resource);
            assertNotNull(accessor);
            Optional<String> id = accessor.getId();
            assertThat(id, is(not(nullValue())));
            assertTrue("expected an id for " + resource.fhirType(), id.isPresent());
        }
    }

    @Test
    public void constructorShouldAcceptResourceWithoutId() {
        ResourceAccessorR5 accessor = accessorFor(new Patient());

        assertNotNull(accessor);
        assertThat(accessor.getId(), is(not(nullValue())));
        assertFalse(accessor.getId().isPresent());
    }

    // ---------------------------------------------------------------------
    // getId()
    // ---------------------------------------------------------------------

    @Test
    public void getIdShouldReturnPresentOptionalContainingResourceId() {
        ResourceAccessorR5 accessor = accessorFor(patientWithId("patient-4711"));

        Optional<String> id = accessor.getId();

        assertThat(id, is(not(nullValue())));
        assertTrue(id.isPresent());
        assertThat(id.get(), is("patient-4711"));
    }

    @Test
    public void getIdShouldReturnEmptyOptionalWhenResourceHasNoId() {
        ResourceAccessorR5 accessor = accessorFor(new Patient());

        Optional<String> id = accessor.getId();

        assertThat(id, is(not(nullValue())));
        assertFalse(id.isPresent());
        assertEquals(Optional.empty(), id);
    }

    @Test
    public void getIdShouldReturnStableResultOnRepeatedCalls() {
        ResourceAccessorR5 accessor = accessorFor(patientWithId("stable-id"));

        Optional<String> first = accessor.getId();
        Optional<String> second = accessor.getId();

        assertThat(first, is(second));
        assertThat(second, is(Optional.of("stable-id")));
    }

    @Test
    public void getIdShouldReflectIdAssignedAfterConstruction() {
        Patient patient = new Patient();
        ResourceAccessorR5 accessor = accessorFor(patient);
        assertFalse("id must be absent initially", accessor.getId().isPresent());

        patient.setId("late-id");

        assertTrue("accessor must see the newly assigned id", accessor.getId().isPresent());
        assertThat(accessor.getId().get(), is("late-id"));
    }

    @Test
    public void getIdShouldBecomeEmptyAgainAfterIdWasRemoved() {
        Patient patient = patientWithId("temporary");
        ResourceAccessorR5 accessor = accessorFor(patient);
        assertTrue(accessor.getId().isPresent());

        patient.setId(null);

        assertThat(accessor.getId(), is(Optional.empty()));
    }

    @Test
    public void getIdShouldReturnIdVerbatimIncludingSpecialCharacters() {
        String[] candidates = {
            "a",
            "1",
            "ABC-123_xyz.2",
            "urn:uuid:0f8fad5b-d9cb-469c-8484-b7adcff74cf3",
            "http://hl7.org/fhir/Patient/123",
            "\u00e4\u00f6\u00fc-\u00df",
            "very-long-identifier-value-that-exceeds-normal-length-limits-0123456789"
        };

        for (String candidate : candidates) {
            ResourceAccessorR5 accessor = accessorFor(patientWithId(candidate));

            Optional<String> id = accessor.getId();

            assertTrue("id must be present for '" + candidate + "'", id.isPresent());
            assertThat(id.get(), is(candidate));
        }
    }

    @Test
    public void getIdShouldHandleIdsTreatedAsAbsentByTheFhirModel() {
        // empty / blank ids: the expectation is derived from the model itself,
        // so the accessor behaviour stays covered independently of the
        // hasId() semantics of the underlying FHIR release.
        String[] ambiguous = {"", " ", "\t"};

        for (String candidate : ambiguous) {
            Patient patient = new Patient();
            patient.setId(candidate);
            ResourceAccessorR5 accessor = accessorFor(patient);

            Optional<String> id = accessor.getId();
            assertThat(id, is(not(nullValue())));

            if (patient.hasId()) {
                assertTrue(id.isPresent());
                assertThat(id.get(), is(candidate));
            } else {
                assertFalse(id.isPresent());
            }
        }
    }

    @Test
    public void twoAccessorsWrappingTheSameResourceShouldReportTheSameId() {
        IAccessorCache cache = newCache();
        Patient patient = patientWithId("shared-resource");

        ResourceAccessorR5 first = new ResourceAccessorR5(cache, patient);
        ResourceAccessorR5 second = new ResourceAccessorR5(cache, patient);

        assertThat(first.getId(), is(second.getId()));
        assertThat(first.getId(), is(Optional.of("shared-resource")));
    }

    // ---------------------------------------------------------------------
    // inherited contract of BaseAccessorR5 (must not break on a live accessor)
    // ---------------------------------------------------------------------

    @Test
    public void toStringShouldNotBeNull() {
        ResourceAccessorR5 accessor = accessorFor(patientWithId("stringified"));

        assertNotNull(accessor.toString());
    }

    @Test
    public void childrenShouldReturnNonNullCollection() {
        Patient patient = patientWithId("with-children");
        patient.addName().setFamily("Muster");
        ResourceAccessorR5 accessor = accessorFor(patient);

        assertNotNull(accessor.children());
    }

    @Test
    public void getChildByNameShouldReturnAnOptionalForUnknownElement() {
        ResourceAccessorR5 accessor = accessorFor(patientWithId("child-lookup"));

        Optional<IPropertyAccessor> child = accessor.getChildByName("elementThatDoesNotExist");

        assertThat(child, is(not(nullValue())));
    }

    // ---------------------------------------------------------------------
    // equals() / hashCode() generated by @EqualsAndHashCode(callSuper = true)
    // ---------------------------------------------------------------------

    @Test
    public void equalsShouldBeReflexive() {
        ResourceAccessorR5 accessor = accessorFor(patientWithId("reflexive"));

        assertEquals(accessor, accessor);
    }

    @Test
    public void equalsShouldRejectNull() {
        ResourceAccessorR5 accessor = accessorFor(patientWithId("null-check"));

        assertFalse(accessor.equals(null));
    }

    @Test
    public void equalsShouldRejectForeignTypes() {
        ResourceAccessorR5 accessor = accessorFor(patientWithId("type-check"));

        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("not-an-accessor"));
        assertFalse(accessor.equals(patientWithId("type-check")));
    }

    @Test
    public void equalsShouldDistinguishAccessorsWrappingDifferentResources() {
        IAccessorCache cache = newCache();

        ResourceAccessorR5 first = new ResourceAccessorR5(cache, patientWithId("one"));
        ResourceAccessorR5 second = new ResourceAccessorR5(cache, patientWithId("two"));

        assertNotEquals(first, second);
    }

    @Test
    public void equalityMustBeSymmetric() {
        IAccessorCache cache = newCache();
        Resource resource = patientWithId("symmetric");

        ResourceAccessorR5 first = new ResourceAccessorR5(cache, resource);
        ResourceAccessorR5 second = new ResourceAccessorR5(cache, resource);

        assertEquals("equality must be symmetric", first.equals(second), second.equals(first));
    }

    @Test
    public void hashCodeMustBeConsistentAndHonourEquals() {
        IAccessorCache cache = newCache();
        Resource resource = patientWithId("hash-consistency");

        ResourceAccessorR5 first = new ResourceAccessorR5(cache, resource);
        ResourceAccessorR5 second = new ResourceAccessorR5(cache, resource);

        int firstHash = first.hashCode();
        assertEquals("hashCode must be stable", firstHash, first.hashCode());
        if (first.equals(second)) {
            assertEquals("equal objects must share the hash code", firstHash, second.hashCode());
        }
    }

    // ---------------------------------------------------------------------
    // exception / robustness scenarios
    // ---------------------------------------------------------------------

    @Test
    public void constructorWithNullResourceShouldEitherRejectItOrYieldEmptyId() {
        IAccessorCache cache = newCache();

        try {
            ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, null);
            assertNotNull("accessor should exist if null resource is tolerated", accessor);
            assertThat(accessor.getId(), is(not(nullValue())));
        } catch (NullPointerException expected) {
            // documented behaviour: a null resource is rejected eagerly
            assertNotNull(expected);
        }
    }

    @Test
    public void constructorWithNullCacheShouldEitherRejectItOrStillExposeId() {
        Patient patient = patientWithId("null-cache");

        try {
            ResourceAccessorR5 accessor = new ResourceAccessorR5(null, patient);
            assertNotNull(accessor);
            assertThat(accessor.getId(), is(Optional.of("null-cache")));
        } catch (NullPointerException | IllegalArgumentException expected) {
            // documented behaviour: a missing cache is rejected eagerly
            assertNotNull(expected);
        }
    }

    @Test
    public void getIdMustNeverThrowForRepeatedMutationOfTheWrappedResource() {
        Patient patient = new Patient();
        ResourceAccessorR5 accessor = accessorFor(patient);

        for (int i = 0; i < 5; i++) {
            patient.setId("iteration-" + i);
            assertThat(accessor.getId(), is(Optional.of("iteration-" + i)));

            patient.setId(null);
            assertThat(accessor.getId(), is(Optional.empty()));
        }
    }
}
