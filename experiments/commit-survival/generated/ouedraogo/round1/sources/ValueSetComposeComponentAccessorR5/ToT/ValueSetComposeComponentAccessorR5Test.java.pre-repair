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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test cases for {@link ValueSetComposeComponentAccessorR5}.
 *
 * <p>No concrete {@link IAccessorCache} implementation and no concrete
 * {@link IConceptSetComponentAccessor} implementation are part of the API under test, so the
 * cache used here is a tiny hand written recorder (no mocking framework, no library type is
 * subclassed). Consequently the tests verify the observable contract of the accessor: the
 * interactions it performs with the cache (which model objects, which accessor type, in which
 * order, how often) and the shape of the returned list (cardinality, immutability, repeatability
 * and error propagation).</p>
 */
public class ValueSetComposeComponentAccessorR5Test {

    private static final String SYSTEM_ACT_CODE = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
    private static final String SYSTEM_LABORATORY = "http://example.org/fhir/CodeSystem/laboratory";

    private RecordingAccessorCache cache;
    private ValueSet.ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = new RecordingAccessorCache();
        this.composeComponent = new ValueSet.ValueSetComposeComponent();
        this.accessor = new ValueSetComposeComponentAccessorR5(this.cache, this.composeComponent);
    }

    // ------------------------------------------------------------------
    // construction
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenComposeComponentWithoutTouchingTheCache() {
        assertNotNull(this.accessor);
        assertTrue("accessor must be usable as a value set compose component accessor",
                this.accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue("accessor must be usable as a backbone element accessor",
                this.accessor instanceof IBackboneElementAccessor);

        assertEquals("wrapping alone must not trigger any cache lookup", 0, this.cache.lookupCount());
    }

    // ------------------------------------------------------------------
    // getInclude() - happy paths
    // ------------------------------------------------------------------

    @Test
    public void getIncludeReturnsEmptyListWhenNoIncludeComponentExists() {
        ImmutableList<IConceptSetComponentAccessor> include = this.accessor.getInclude();

        assertNotNull("the result must never be null", include);
        assertTrue("a compose component without includes must yield an empty list", include.isEmpty());
        assertTrue("the result must be an immutable list", include instanceof ImmutableList);
        assertEquals("no cache lookup may happen without include components", 0, this.cache.lookupCount());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getIncludeResultIsImmutable() {
        this.accessor.getInclude().add(null);
    }

    @Test
    public void getIncludeRequestsOneAccessorPerIncludeComponentInDocumentOrder() {
        ValueSet.ConceptSetComponent first = newConceptSetComponent(SYSTEM_ACT_CODE);
        ValueSet.ConceptSetComponent second = newConceptSetComponent(SYSTEM_LABORATORY);
        this.composeComponent.addInclude(first);
        this.composeComponent.addInclude(second);

        ImmutableList<IConceptSetComponentAccessor> include = this.accessor.getInclude();

        assertEquals(2, include.size());
        assertEquals("exactly one cache lookup per include component", 2, this.cache.lookupCount());
        assertSame("the first include component must be resolved first",
                first, this.cache.modelObjectOfLookup(0));
        assertSame("the second include component must be resolved second",
                second, this.cache.modelObjectOfLookup(1));
        assertEquals(IConceptSetComponentAccessor.class, this.cache.accessorTypeOfLookup(0));
        assertEquals(IConceptSetComponentAccessor.class, this.cache.accessorTypeOfLookup(1));
    }

    @Test
    public void getIncludeHandlesManyIncludeComponents() {
        for (int i = 0; i < 5; i++) {
            this.composeComponent.addInclude(newConceptSetComponent(SYSTEM_ACT_CODE));
        }

        ImmutableList<IConceptSetComponentAccessor> include = this.accessor.getInclude();

        assertEquals(5, include.size());
        assertEquals(5, this.cache.lookupCount());
        for (int i = 0; i < 5; i++) {
            assertEquals(IConceptSetComponentAccessor.class, this.cache.accessorTypeOfLookup(i));
        }
    }

    @Test
    public void getIncludeMapsEveryResolvedComponentEvenThoughTheRecorderReturnsNull() {
        this.composeComponent.addInclude(newConceptSetComponent(SYSTEM_ACT_CODE));
        this.composeComponent.addInclude(newConceptSetComponent(SYSTEM_LABORATORY));

        ImmutableList<IConceptSetComponentAccessor> include = this.accessor.getInclude();

        assertEquals("one slot per include component", 2, include.size());
        // the recording cache hands back null, the accessor must not filter or replace it
        assertNull(include.get(0));
        assertNull(include.get(1));
    }

    // ------------------------------------------------------------------
    // getInclude() - isolation, liveness, repeatability
    // ------------------------------------------------------------------

    @Test
    public void getIncludeOnlyTouchesIncludeComponents() {
        ValueSet.ConceptSetComponent include = newConceptSetComponent(SYSTEM_ACT_CODE);
        ValueSet.ConceptSetComponent exclude = newConceptSetComponent(SYSTEM_LABORATORY);
        this.composeComponent.addInclude(include);
        this.composeComponent.addExclude(exclude);

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getInclude();

        assertEquals(1, result.size());
        assertEquals("exclude components must be ignored by getInclude()", 1, this.cache.lookupCount());
        assertSame(include, this.cache.modelObjectOfLookup(0));
    }

    @Test
    public void getIncludeSeesComponentsAddedAfterTheAccessorWasCreated() {
        assertTrue(this.accessor.getInclude().isEmpty());

        ValueSet.ConceptSetComponent addedLate = newConceptSetComponent(SYSTEM_LABORATORY);
        this.composeComponent.addInclude(addedLate);

        ImmutableList<IConceptSetComponentAccessor> include = this.accessor.getInclude();

        assertEquals("the wrapper must delegate to the wrapped model element", 1, include.size());
        assertEquals(1, this.cache.lookupCount());
        assertSame(addedLate, this.cache.modelObjectOfLookup(0));
    }

    @Test
    public void getIncludeIsRepeatable() {
        this.composeComponent.addInclude(newConceptSetComponent(SYSTEM_ACT_CODE));

        ImmutableList<IConceptSetComponentAccessor> firstCall = this.accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> secondCall = this.accessor.getInclude();

        assertThat(secondCall, equalTo(firstCall));
        assertEquals("each call resolves the components again", 2, this.cache.lookupCount());
    }

    // ------------------------------------------------------------------
    // getInclude() - error scenarios
    // ------------------------------------------------------------------

    @Test
    public void getIncludePropagatesCacheFailures() {
        this.cache.failWith(new IllegalStateException("cannot resolve concept set accessor"));
        this.composeComponent.addInclude(newConceptSetComponent(SYSTEM_ACT_CODE));

        try {
            this.accessor.getInclude();
            fail("a failing cache must not be swallowed by getInclude()");
        } catch (IllegalStateException expected) {
            assertThat(expected.getMessage(), is("cannot resolve concept set accessor"));
        }

        assertEquals("the failing lookup is still counted", 1, this.cache.lookupCount());
    }

    @Test
    public void accessorRecoversAfterAFailingCacheLookup() {
        ValueSet.ConceptSetComponent include = newConceptSetComponent(SYSTEM_ACT_CODE);
        this.composeComponent.addInclude(include);

        this.cache.failWith(new IllegalStateException("temporary cache outage"));
        try {
            this.accessor.getInclude();
            fail("the first call must fail");
        } catch (IllegalStateException expected) {
            // expected
        }

        this.cache.reset();

        ImmutableList<IConceptSetComponentAccessor> includeAccessors = this.accessor.getInclude();
        assertEquals(1, includeAccessors.size());
        assertSame(include, this.cache.modelObjectOfLookup(0));
    }

    // ------------------------------------------------------------------
    // getExclude() - happy paths
    // ------------------------------------------------------------------

    @Test
    public void getExcludeReturnsEmptyListWhenNoExcludeComponentExists() {
        ImmutableList<IConceptSetComponentAccessor> exclude = this.accessor.getExclude();

        assertNotNull("the result must never be null", exclude);
        assertTrue("a compose component without excludes must yield an empty list", exclude.isEmpty());
        assertTrue("the result must be an immutable list", exclude instanceof ImmutableList);
        assertEquals("no cache lookup may happen without exclude components", 0, this.cache.lookupCount());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getExcludeResultIsImmutable() {
        this.accessor.getExclude().add(null);
    }

    @Test
    public void getExcludeRequestsOneAccessorPerExcludeComponentInDocumentOrder() {
        ValueSet.ConceptSetComponent first = newConceptSetComponent(SYSTEM_LABORATORY);
        ValueSet.ConceptSetComponent second = newConceptSetComponent(SYSTEM_ACT_CODE);
        this.composeComponent.addExclude(first);
        this.composeComponent.addExclude(second);

        ImmutableList<IConceptSetComponentAccessor> exclude = this.accessor.getExclude();

        assertEquals(2, exclude.size());
        assertEquals(2, this.cache.lookupCount());
        assertSame(first, this.cache.modelObjectOfLookup(0));
        assertSame(second, this.cache.modelObjectOfLookup(1));
        assertEquals(IConceptSetComponentAccessor.class, this.cache.accessorTypeOfLookup(0));
        assertEquals(IConceptSetComponentAccessor.class, this.cache.accessorTypeOfLookup(1));
    }

    @Test
    public void getExcludeHandlesManyExcludeComponents() {
        for (int i = 0; i < 4; i++) {
            this.composeComponent.addExclude(newConceptSetComponent(SYSTEM_LABORATORY));
        }

        assertEquals(4, this.accessor.getExclude().size());
        assertEquals(4, this.cache.lookupCount());
    }

    // ------------------------------------------------------------------
    // getExclude() - isolation, liveness, repeatability, errors
    // ------------------------------------------------------------------

    @Test
    public void getExcludeOnlyTouchesExcludeComponents() {
        ValueSet.ConceptSetComponent include = newConceptSetComponent(SYSTEM_ACT_CODE);
        ValueSet.ConceptSetComponent exclude = newConceptSetComponent(SYSTEM_LABORATORY);
        this.composeComponent.addInclude(include);
        this.composeComponent.addExclude(exclude);

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getExclude();

        assertEquals(1, result.size());
        assertEquals("include components must be ignored by getExclude()", 1, this.cache.lookupCount());
        assertSame(exclude, this.cache.modelObjectOfLookup(0));
    }

    @Test
    public void getExcludeSeesComponentsAddedAfterTheAccessorWasCreated() {
        assertTrue(this.accessor.getExclude().isEmpty());

        ValueSet.ConceptSetComponent addedLate = newConceptSetComponent(SYSTEM_ACT_CODE);
        this.composeComponent.addExclude(addedLate);

        assertEquals(1, this.accessor.getExclude().size());
        assertEquals(1, this.cache.lookupCount());
        assertSame(addedLate, this.cache.modelObjectOfLookup(0));
    }

    @Test
    public void getExcludeIsRepeatable() {
        this.composeComponent.addExclude(newConceptSetComponent(SYSTEM_LABORATORY));

        ImmutableList<IConceptSetComponentAccessor> firstCall = this.accessor.getExclude();
        ImmutableList<IConceptSetComponentAccessor> secondCall = this.accessor.getExclude();

        assertThat(secondCall, equalTo(firstCall));
        assertEquals(2, this.cache.lookupCount());
    }

    @Test
    public void getExcludePropagatesCacheFailures() {
        this.cache.failWith(new IllegalArgumentException("unknown model object"));
        this.composeComponent.addExclude(newConceptSetComponent(SYSTEM_LABORATORY));

        try {
            this.accessor.getExclude();
            fail("a failing cache must not be swallowed by getExclude()");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), is("unknown model object"));
        }

        assertEquals(1, this.cache.lookupCount());
    }

    // ------------------------------------------------------------------
    // combined use
    // ------------------------------------------------------------------

    @Test
    public void includeAndExcludeLookupsAreIndependentAndCumulative() {
        ValueSet.ConceptSetComponent include = newConceptSetComponent(SYSTEM_ACT_CODE);
        ValueSet.ConceptSetComponent exclude = newConceptSetComponent(SYSTEM_LABORATORY);
        this.composeComponent.addInclude(include);
        this.composeComponent.addExclude(exclude);

        ImmutableList<IConceptSetComponentAccessor> excludeAccessors = this.accessor.getExclude();
        assertEquals(1, excludeAccessors.size());
        assertEquals(1, this.cache.lookupCount());
        assertSame(exclude, this.cache.modelObjectOfLookup(0));

        ImmutableList<IConceptSetComponentAccessor> includeAccessors = this.accessor.getInclude();
        assertEquals(1, includeAccessors.size());
        assertEquals("the second call appends to the recorded lookups", 2, this.cache.lookupCount());
        assertSame(include, this.cache.modelObjectOfLookup(1));
    }

    @Test
    public void realisticComposeComponentResolvesIncludesAndExcludesSeparately() {
        ValueSet.ConceptSetComponent included = newConceptSetComponent(SYSTEM_ACT_CODE);
        included.getValueSet().add("http://terminology.hl7.org/ValueSet/administrative-gender");

        ValueSet.ConceptSetComponent excluded = newConceptSetComponent(SYSTEM_LABORATORY);
        excluded.getValueSet().add("http://example.org/fhir/ValueSet/deprecated-codes");

        this.composeComponent.addInclude(included);
        this.composeComponent.addInclude(included);
        this.composeComponent.addExclude(excluded);

        assertEquals(2, this.accessor.getInclude().size());
        assertEquals(1, this.accessor.getExclude().size());

        assertEquals(3, this.cache.lookupCount());
        assertSame(included, this.cache.modelObjectOfLookup(0));
        assertSame(included, this.cache.modelObjectOfLookup(1));
        assertSame(excluded, this.cache.modelObjectOfLookup(2));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ValueSet.ConceptSetComponent newConceptSetComponent(String system) {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem(system);
        return component;
    }

    /**
     * Hand written {@link IAccessorCache} that only records the lookups performed by the accessor.
     *
     * <p>The library exposes no concrete cache implementation and no concrete
     * {@link IConceptSetComponentAccessor}, therefore no meaningful accessor instances can be
     * created here; the recorded interactions are the observable behaviour of the accessor.</p>
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final List<Class<?>> requestedAccessorTypes = new ArrayList<>();
        private RuntimeException errorToThrow;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.requestedModelObjects.add(modelObject);
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.requestedModelObjects.add(modelObject);
            this.requestedAccessorTypes.add(accessorType);
            if (this.errorToThrow != null) {
                throw this.errorToThrow;
            }
            return null;
        }

        void failWith(RuntimeException error) {
            this.errorToThrow = error;
        }

        void reset() {
            this.errorToThrow = null;
            this.requestedModelObjects.clear();
            this.requestedAccessorTypes.clear();
        }

        int lookupCount() {
            return this.requestedModelObjects.size();
        }

        Object modelObjectOfLookup(int index) {
            return this.requestedModelObjects.get(index);
        }

        Class<?> accessorTypeOfLookup(int index) {
            return this.requestedAccessorTypes.get(index);
        }
    }
}
