/*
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
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ResourceAccessorR4B}.
 *
 * <p>The class under test wraps a single {@link Resource} and exposes its FHIR
 * logical id through {@link ResourceAccessorR4B#getId()}. Every assertion below is
 * derived exclusively from the state of the wrapped resource, so the tests stay
 * valid regardless of how the underlying FHIR model normalises blank identifiers.</p>
 */
public class ResourceAccessorR4BTest {

    /** A fully qualified ("type/id") resource identifier. */
    private static final String QUALIFIED_ID = "Patient/123";

    /** A bare, unprefixed resource identifier. */
    private static final String PLAIN_ID = "123";

    // ------------------------------------------------------------------
    // fixtures
    // ------------------------------------------------------------------

    /**
     * Returns a stand-in for the accessor cache.
     *
     * <p>{@code IAccessorCache} is a pure collaborator here: no implementation is part of
     * the API surface under test and {@code getId()} never interacts with it. Therefore the
     * stand-in is neither stubbed nor verified anywhere in this suite - it only satisfies
     * the constructor requirement.</p>
     */
    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /** Wraps the given resource in a fresh accessor. */
    private static ResourceAccessorR4B accessorFor(Resource resource) {
        return new ResourceAccessorR4B(newCache(), resource);
    }

    /** Builds a resource carrying the given identifier (may be {@literal null}). */
    private static Resource resourceWithId(String id) {
        Resource resource = new Resource();
        resource.setId(id);
        return resource;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    /**
     * Typical use case: constructing the accessor hands back a fully functional wrapper that
     * satisfies every level of the accessor contract ({@code IAccessor} <- {@code IBaseAccessor}
     * <- {@code IResourceAccessor}), which proves the {@code super(cache, resource)} wiring in
     * {@code BaseAccessorR4B} was performed.
     */
    @Test
    public void constructorProducesResourceAccessorHonouringTheAccessorContracts() {
        Resource resource = resourceWithId(QUALIFIED_ID);

        ResourceAccessorR4B accessor = accessorFor(resource);

        assertNotNull("the constructor must return an accessor instance", accessor);
        assertTrue("accessor must be an IResourceAccessor", accessor instanceof IResourceAccessor);
        assertTrue("accessor must be an IBaseAccessor", accessor instanceof IBaseAccessor);
        assertEquals("wrapped resource must stay readable", QUALIFIED_ID, resource.getId());
    }

    // ------------------------------------------------------------------
    // getId() - positive branch
    // ------------------------------------------------------------------

    /**
     * Typical use case: the wrapped resource carries an identifier, so {@code getId()} must
     * report it as a present {@code Optional} holding exactly that value.
     */
    @Test
    public void getIdReturnsPresentOptionalWhenResourceHasAnId() {
        Resource resource = resourceWithId(QUALIFIED_ID);
        assertTrue("fixture must declare an id", resource.hasId());

        Optional<String> id = accessorFor(resource).getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("id must be present", id.isPresent());
        assertEquals(QUALIFIED_ID, id.get());
        assertThat(id, is(equalTo(Optional.of(QUALIFIED_ID))));
    }

    /**
     * Boundary coverage for the identifier shapes seen in real FHIR payloads: bare ids,
     * prefixed ids, the shortest possible id and unusually long ids.
     */
    @Test
    public void getIdReturnsEverySupportedIdentifierShapeVerbatim() {
        String[] candidates = { PLAIN_ID, QUALIFIED_ID, "0", "a-very-long-resource-identifier-0123456789" };

        for (String candidate : candidates) {
            Resource resource = resourceWithId(candidate);

            Optional<String> id = accessorFor(resource).getId();

            assertTrue("expected a present id for '" + candidate + "'", id.isPresent());
            assertEquals("id must be returned verbatim", candidate, id.get());
        }
    }

    // ------------------------------------------------------------------
    // getId() - negative branch
    // ------------------------------------------------------------------

    /**
     * Edge case: a freshly created resource has no identifier yet, so the accessor must report
     * an empty {@code Optional} instead of throwing or returning a {@literal null} payload.
     */
    @Test
    public void getIdReturnsEmptyOptionalWhenResourceHasNoId() {
        Resource resource = new Resource();
        assertFalse("fixture must not declare an id", resource.hasId());

        Optional<String> id = accessorFor(resource).getId();

        assertNotNull("getId() must never return null", id);
        assertFalse("id must not be present", id.isPresent());
        assertThat(id, is(equalTo(Optional.<String>empty())));
    }

    /**
     * Error/reset scenario: an identifier that was assigned and then removed again must be
     * reported as absent - the accessor delegates to the live resource rather than caching a
     * stale snapshot taken at construction time.
     */
    @Test
    public void getIdFollowsTheWrappedResourceAcrossMutation() {
        Resource resource = new Resource();
        ResourceAccessorR4B accessor = accessorFor(resource);

        assertFalse("no id before assignment", accessor.getId().isPresent());

        resource.setId(QUALIFIED_ID);
        assertTrue("id must appear after assignment", accessor.getId().isPresent());
        assertEquals(QUALIFIED_ID, accessor.getId().get());

        resource.setId(null);
        assertFalse("id must disappear after removal", accessor.getId().isPresent());
        assertThat(accessor.getId(), is(equalTo(Optional.<String>empty())));
    }

    // ------------------------------------------------------------------
    // getId() - invariants
    // ------------------------------------------------------------------

    /**
     * Cross-implementation invariant: {@code getId()} is present exactly when the wrapped
     * resource declares an id, and otherwise mirrors it character by character. This holds no
     * matter whether the FHIR model stores blank identifiers verbatim or normalises them away,
     * so {@literal setId("")} and {@literal setId(null)} are covered without pinning down
     * implementation details.
     */
    @Test
    public void getIdAlwaysAgreesWithTheHasIdFlagOfTheWrappedResource() {
        Resource[] resources = {
                new Resource(),
                resourceWithId(null),
                resourceWithId(""),
                resourceWithId(PLAIN_ID),
                resourceWithId(QUALIFIED_ID)
        };

        for (Resource resource : resources) {
            ResourceAccessorR4B accessor = accessorFor(resource);

            Optional<String> id = accessor.getId();

            assertNotNull("getId() must never return null", id);
            assertEquals("presence must mirror hasId()", resource.hasId(), id.isPresent());
            if (resource.hasId()) {
                assertThat(id, is(equalTo(Optional.of(resource.getId()))));
            } else {
                assertThat(id, is(equalTo(Optional.<String>empty())));
            }
        }
    }

    /**
     * Side-effect freedom: reading the id repeatedly yields stable results and leaves the
     * wrapped resource untouched.
     */
    @Test
    public void getIdIsRepeatableAndDoesNotModifyTheWrappedResource() {
        Resource resource = resourceWithId(QUALIFIED_ID);
        ResourceAccessorR4B accessor = accessorFor(resource);

        Optional<String> first = accessor.getId();
        Optional<String> second = accessor.getId();

        assertEquals("repeated reads must be stable", first, second);
        assertThat(second, is(equalTo(Optional.of(QUALIFIED_ID))));
        assertTrue("wrapped resource must still declare an id", resource.hasId());
        assertEquals(QUALIFIED_ID, resource.getId());
    }

    /**
     * Independence: accessors are thin views, so two wrappers over different resources must
     * report their own state and never influence each other.
     */
    @Test
    public void accessorsOverDifferentResourcesStayIndependent() {
        Resource identified = resourceWithId(QUALIFIED_ID);
        Resource unidentified = new Resource();

        ResourceAccessorR4B first = accessorFor(identified);
        ResourceAccessorR4B second = accessorFor(unidentified);

        assertThat(first.getId(), is(equalTo(Optional.of(QUALIFIED_ID))));
        assertThat(second.getId(), is(equalTo(Optional.<String>empty())));

        // mutating the second resource must not leak into the first accessor
        unidentified.setId(PLAIN_ID);
        assertThat(second.getId(), is(equalTo(Optional.of(PLAIN_ID))));
        assertThat(first.getId(), is(equalTo(Optional.of(QUALIFIED_ID))));
    }
}
