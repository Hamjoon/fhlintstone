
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

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Bundle;
import org.hl7.fhir.r4b.model.Observation;
import org.hl7.fhir.r4b.model.Organization;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Before;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Tests for {@link ResourceAccessorR4B}.
 */
public class ResourceAccessorR4BTest {

    /**
     * Minimal, hand written cache implementation so that real objects can be
     * constructed without relying on any mocking framework.
     */
    private static final class StubAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            return null;
        }
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = new StubAccessorCache();
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);
        assertNotNull(accessor);
    }

    @Test
    public void testAccessorIsInstanceOfAllExpectedTypes() {
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, new Patient());

        assertTrue(accessor instanceof ResourceAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testConstructorAcceptsDifferentResourceTypes() {
        assertNotNull(new ResourceAccessorR4B(this.cache, new Patient()));
        assertNotNull(new ResourceAccessorR4B(this.cache, new Observation()));
        assertNotNull(new ResourceAccessorR4B(this.cache, new Organization()));
        assertNotNull(new ResourceAccessorR4B(this.cache, new Bundle()));
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsEmptyIfResourceHasNoId() {
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        assertFalse(patient.hasId());

        Optional<String> id = accessor.getId();
        assertNotNull(id);
        assertThat(id, Matchers.is(Matchers.instanceOf(Optional.class)));
        assertThat(id.isPresent(), Matchers.is(false));
        assertThat(id, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetIdReturnsIdOfResource() {
        Patient patient = new Patient();
        patient.setId("patient-1");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        Optional<String> id = accessor.getId();
        assertThat(id.isPresent(), Matchers.is(true));
        assertThat(id.get(), Matchers.equalTo("patient-1"));
        assertThat(id.get(), Matchers.equalTo(patient.getId()));
    }

    @Test
    public void testGetIdWorksForEverySupportedResourceType() {
        Patient patient = new Patient();
        patient.setId("p1");
        Observation observation = new Observation();
        observation.setId("o2");
        Organization organization = new Organization();
        organization.setId("org3");
        Bundle bundle = new Bundle();
        bundle.setId("bundle4");

        assertThat(new ResourceAccessorR4B(this.cache, patient).getId().get(), Matchers.equalTo("p1"));
        assertThat(new ResourceAccessorR4B(this.cache, observation).getId().get(), Matchers.equalTo("o2"));
        assertThat(new ResourceAccessorR4B(this.cache, organization).getId().get(), Matchers.equalTo("org3"));
        assertThat(new ResourceAccessorR4B(this.cache, bundle).getId().get(), Matchers.equalTo("bundle4"));
    }

    @Test
    public void testGetIdIsEmptyForResourcesWithoutIdOfDifferentTypes() {
        assertThat(new ResourceAccessorR4B(this.cache, new Observation()).getId(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(new ResourceAccessorR4B(this.cache, new Organization()).getId(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(new ResourceAccessorR4B(this.cache, new Bundle()).getId(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetIdReflectsIdAssignedAfterConstruction() {
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        assertThat(accessor.getId(), Matchers.equalTo(Optional.<String>empty()));

        patient.setId("late-id");

        Optional<String> id = accessor.getId();
        assertThat(id.isPresent(), Matchers.is(true));
        assertThat(id.get(), Matchers.equalTo("late-id"));
    }

    @Test
    public void testGetIdReflectsIdRemovedAfterConstruction() {
        Patient patient = new Patient();
        patient.setId("to-be-removed");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        assertThat(accessor.getId().get(), Matchers.equalTo("to-be-removed"));

        patient.getIdElement().setValueAsString(null);

        assertThat(accessor.getId().isPresent(), Matchers.is(false));
    }

    @Test
    public void testGetIdIsConsistentOnRepeatedCalls() {
        Patient patient = new Patient();
        patient.setId("stable-id");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        Optional<String> first = accessor.getId();
        Optional<String> second = accessor.getId();

        assertThat(first, Matchers.equalTo(second));
        assertThat(first.get(), Matchers.equalTo("stable-id"));
        assertThat(second.get(), Matchers.equalTo("stable-id"));
    }

    @Test
    public void testGetIdHandlesIdLikeValuesUnchanged() {
        Patient patient = new Patient();
        patient.setId("a-b_c.1-2");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        assertThat(accessor.getId().get(), Matchers.equalTo("a-b_c.1-2"));
    }

    // ------------------------------------------------------------------
    // inherited behaviour exposed by ResourceAccessorR4B
    // ------------------------------------------------------------------

    @Test
    public void testToStringIsAvailable() {
        Patient patient = new Patient();
        patient.setId("string-test");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        String representation = accessor.toString();
        assertNotNull(representation);
        assertThat(representation.length(), Matchers.greaterThan(0));
    }

    @Test
    public void testChildrenReturnsList() {
        Patient patient = new Patient();
        patient.setId("children-test");
        patient.addName().addFamily("Doe").addGiven("John");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        List<IPropertyAccessor> children = accessor.children();
        assertThat(children, Matchers.notNullValue());
    }

    @Test
    public void testGetChildByNameReturnsOptional() {
        Patient patient = new Patient();
        patient.setId("child-by-name");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        Optional<IPropertyAccessor> child = accessor.getChildByName("name");
        assertThat(child, Matchers.notNullValue());

        Optional<IPropertyAccessor> unknown = accessor.getChildByName("noSuchElementAtAll");
        assertThat(unknown, Matchers.notNullValue());
        assertThat(unknown.isPresent(), Matchers.is(false));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        Patient patient = new Patient();
        patient.setId("reflexive");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        assertEquals(accessor, accessor);
    }

    @Test
    public void testHashCodeIsStable() {
        Patient patient = new Patient();
        patient.setId("hash-code");
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, patient);

        int first = accessor.hashCode();
        int second = accessor.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testNotEqualToNull() {
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, new Patient());
        assertFalse(accessor.equals(null));
    }

    @Test
    public void testNotEqualToOtherType() {
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(this.cache, new Patient());
        assertFalse(accessor.equals("some string"));
        assertFalse(accessor.equals(new Patient()));
    }

    @Test
    public void testAccessorsWrappingDifferentResourcesAreNotIdentical() {
        Patient first = new Patient();
        first.setId("same-id");
        Patient second = new Patient();
        second.setId("same-id");

        ResourceAccessorR4B accessorFirst = new ResourceAccessorR4B(this.cache, first);
        ResourceAccessorR4B accessorSecond = new ResourceAccessorR4B(this.cache, second);

        assertNotSame(accessorFirst, accessorSecond);
        assertThat(accessorFirst.getId().get(), Matchers.equalTo(accessorSecond.getId().get()));
    }
}

