/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Observation;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Resource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ResourceAccessorR5}.
 */
public class ResourceAccessorR5Test {

    /**
     * Creates a cache instance that is only used for the wiring of the accessor.
     * The accessor under test never relies on cache behaviour inside the tested
     * methods, so a plain stub instance is sufficient.
     *
     * @return a cache instance
     */
    private IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForResourceWithoutId() {
        Patient patient = new Patient();
        assertFalse("Precondition: patient must not have an id.", patient.hasId());

        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        assertNotNull("Accessor must be created.", accessor);
    }

    @Test
    public void testConstructorCreatesAccessorForResourceWithId() {
        Patient patient = new Patient();
        patient.setId("Patient-123");

        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        assertNotNull("Accessor must be created.", accessor);
        assertEquals("The wrapped resource must be the given one.", "Patient-123", patient.getId());
    }

    @Test
    public void testAccessorIsAResourceAccessor() {
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), new Patient());

        assertTrue("ResourceAccessorR5 must implement IResourceAccessor.",
                accessor instanceof IResourceAccessor);
    }

    @Test
    public void testAccessorIsABaseAccessor() {
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), new Patient());

        assertTrue("ResourceAccessorR5 must implement IBaseAccessor.",
                accessor instanceof IBaseAccessor);
    }

    @Test
    public void testAccessorIsAnAccessor() {
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), new Patient());

        assertTrue("ResourceAccessorR5 must implement IAccessor.",
                accessor instanceof IAccessor);
    }

    @Test
    public void testAccessorIsABaseAccessorR5() {
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), new Patient());

        assertTrue("ResourceAccessorR5 must extend BaseAccessorR5.",
                accessor instanceof BaseAccessorR5);
    }

    // ------------------------------------------------------------------
    // getId() - positive cases
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsIdIfResourceHasId() {
        Patient patient = new Patient();
        patient.setId("Patient-123");
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        Optional<String> id = accessor.getId();

        assertThat("getId() must return the resource id.", id, Matchers.is(Optional.of("Patient-123")));
        assertTrue("The returned optional must be present.", id.isPresent());
        assertEquals("Patient-123", id.get());
    }

    @Test
    public void testGetIdReturnsIdForObservation() {
        Observation observation = new Observation();
        observation.setId("Observation-abc-42");
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), observation);

        assertThat(accessor.getId(), Matchers.is(Optional.of("Observation-abc-42")));
    }

    @Test
    public void testGetIdReturnsIdForBundle() {
        Bundle bundle = new Bundle();
        bundle.setId("some-bundle-id");
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), bundle);

        assertThat(accessor.getId(), Matchers.is(Optional.of("some-bundle-id")));
    }

    @Test
    public void testGetIdReturnsIdWithSpecialCharacters() {
        Patient patient = new Patient();
        patient.setId("urn:uuid:5c1f2a3e-0001-2345-6789-abcdef012345");
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        Optional<String> id = accessor.getId();

        assertThat(id, Matchers.is(Optional.of("urn:uuid:5c1f2a3e-0001-2345-6789-abcdef012345")));
        assertEquals(patient.getId(), id.get());
    }

    @Test
    public void testGetIdReturnsIdWithLeadingAndTrailingWhitespace() {
        Patient patient = new Patient();
        patient.setId(" Patient-123 ");
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        Optional<String> id = accessor.getId();

        assertTrue("The optional must be present.", id.isPresent());
        assertEquals(" Patient-123 ", id.get());
    }

    @Test
    public void testGetIdIsConsistentOnRepeatedCalls() {
        Patient patient = new Patient();
        patient.setId("Patient-77");
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        Optional<String> first = accessor.getId();
        Optional<String> second = accessor.getId();
        Optional<String> third = accessor.getId();

        assertThat(first, Matchers.is(second));
        assertThat(second, Matchers.is(third));
        assertEquals("Patient-77", first.get());
        assertEquals("Patient-77", third.get());
    }

    @Test
    public void testGetIdReflectsIdAssignedAfterConstruction() {
        Patient patient = new Patient();
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        assertThat("Without an id the optional must be empty.",
                accessor.getId(), Matchers.is(Optional.empty()));

        patient.setId("Patient-late");

        assertThat("The accessor must see the id assigned afterwards.",
                accessor.getId(), Matchers.is(Optional.of("Patient-late")));
    }

    // ------------------------------------------------------------------
    // getId() - negative cases
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsEmptyOptionalIfResourceHasNoId() {
        Patient patient = new Patient();
        assertFalse("Precondition: patient must not have an id.", patient.hasId());
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null.", id);
        assertThat(id, Matchers.is(Optional.empty()));
        assertFalse("The optional must not be present.", id.isPresent());
    }

    @Test
    public void testGetIdReturnsEmptyOptionalForObservationWithoutId() {
        Observation observation = new Observation();
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), observation);

        assertThat(accessor.getId(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void testGetIdReturnsEmptyOptionalForBundleWithoutId() {
        Bundle bundle = new Bundle();
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), bundle);

        assertThat(accessor.getId(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void testGetIdReturnsEmptyOptionalAndDoesNotReturnResourceName() {
        Patient patient = new Patient();
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        Optional<String> id = accessor.getId();

        assertThat("An id-less resource must not produce a class name as id.",
                id, Matchers.is(Matchers.not(Optional.of(Patient.class.getName()))));
        assertThat(id, Matchers.is(Matchers.not(Optional.of("Patient"))));
    }

    // ------------------------------------------------------------------
    // interaction between several accessors
    // ------------------------------------------------------------------

    @Test
    public void testTwoAccessorsForDifferentResourcesReturnTheirOwnIds() {
        Patient patient = new Patient();
        patient.setId("Patient-1");
        Observation observation = new Observation();
        observation.setId("Observation-2");

        IAccessorCache cache = newCache();
        ResourceAccessorR5 patientAccessor = new ResourceAccessorR5(cache, patient);
        ResourceAccessorR5 observationAccessor = new ResourceAccessorR5(cache, observation);

        assertThat(patientAccessor.getId(), Matchers.is(Optional.of("Patient-1")));
        assertThat(observationAccessor.getId(), Matchers.is(Optional.of("Observation-2")));
    }

    @Test
    public void testTwoAccessorsForTheSameResourceReturnTheSameId() {
        Resource resource = new Patient();
        ((Patient) resource).setId("Patient-shared");

        IAccessorCache cache = newCache();
        ResourceAccessorR5 first = new ResourceAccessorR5(cache, resource);
        ResourceAccessorR5 second = new ResourceAccessorR5(cache, resource);

        assertThat(first.getId(), Matchers.is(second.getId()));
        assertEquals("Patient-shared", first.getId().get());
    }

    @Test
    public void testAccessorsForIdenticalResourcesWithoutIdBothReturnEmpty() {
        IAccessorCache cache = newCache();
        ResourceAccessorR5 first = new ResourceAccessorR5(cache, new Patient());
        ResourceAccessorR5 second = new ResourceAccessorR5(cache, new Observation());

        assertThat(first.getId(), Matchers.is(Optional.<String>empty()));
        assertThat(second.getId(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void testGetIdResultIsIndependentOfTheResourceAfterwards() {
        Patient patient = new Patient();
        patient.setId("Patient-keep");
        ResourceAccessorR5 accessor = new ResourceAccessorR5(newCache(), patient);

        Optional<String> id = accessor.getId();
        patient.setId("Patient-changed");

        assertThat("The previously returned optional must stay unchanged.",
                id, Matchers.is(Optional.of("Patient-keep")));
        assertThat(accessor.getId(), Matchers.is(Optional.of("Patient-changed")));
    }
}
