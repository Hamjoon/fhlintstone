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
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 test suite for {@link ValueSetComposeComponentAccessorR4}.
 *
 * <p>Covers:</p>
 * <ul>
 *   <li><b>Typical use cases</b> – construction, include/exclude resolution, order preservation.</li>
 *   <li><b>Edge cases</b> – empty compose components, mixed include/exclude, repeated invocations,
 *       independence of two accessors sharing one cache, immutability of the returned lists.</li>
 *   <li><b>Error scenarios</b> – propagation of a failing accessor resolution.</li>
 * </ul>
 *
 * <p>All FHIR model objects are real instances; only the {@link IAccessorCache} collaborator
 * (for which the public API provides no concrete implementation) is stubbed with Mockito.</p>
 */
public class ValueSetComposeComponentAccessorR4Test {

    private IAccessorCache cache;

    private ValueSet.ValueSetComposeComponent composeComponent;

    private ValueSetComposeComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        composeComponent = new ValueSet.ValueSetComposeComponent();
        accessor = new ValueSetComposeComponentAccessorR4(cache, composeComponent);
    }

    // ----------------------------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------------------------

    /**
     * Stubs the cache so that every concept set lookup hands out the very same (stubbed) accessor.
     *
     * @return the shared accessor handed out by the cache
     */
    private IConceptSetComponentAccessor stubCacheWithSharedConceptSetAccessor() {
        IConceptSetComponentAccessor shared = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(shared);
        return shared;
    }

    /**
     * Verifies that no concept set accessor was requested from the cache. Scoped to the
     * {@code IConceptSetComponentAccessor} lookup so that unrelated cache traffic (e.g. performed
     * by a super constructor) cannot falsify the assertion.
     */
    private void verifyNoConceptSetLookup() {
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    // ----------------------------------------------------------------------------------------
    // constructor
    // ----------------------------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenComponentAndHonoursTheAccessorContract() {
        ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();

        ValueSetComposeComponentAccessorR4 underTest = new ValueSetComposeComponentAccessorR4(cache, component);

        assertThat(underTest, is(notNullValue()));
        assertTrue("accessor must be usable through its own interface",
                underTest instanceof IValueSetComposeComponentAccessor);
        assertTrue("a brand new compose component has no includes", underTest.getInclude().isEmpty());
        assertTrue("a brand new compose component has no excludes", underTest.getExclude().isEmpty());
        verifyNoConceptSetLookup();
    }

    @Test
    public void equalsAndHashCodeAreReflexiveForTheSameInstance() {
        assertEquals("an accessor must always equal itself", accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    // ----------------------------------------------------------------------------------------
    // getInclude() - typical use cases
    // ----------------------------------------------------------------------------------------

    @Test
    public void getIncludeReturnsEmptyImmutableListWhenComposeHasNoInclude() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, is(notNullValue()));
        assertThat(result, hasSize(0));
        assertTrue(result.isEmpty());
        verifyNoConceptSetLookup();
    }

    @Test
    public void getIncludeMapsEveryIncludeComponentToItsOwnAccessorInDocumentOrder() {
        composeComponent.addInclude();
        composeComponent.addInclude();

        ValueSet.ValueSetComposeComponent.IncludeComponent first = composeComponent.getInclude().get(0);
        ValueSet.ValueSetComposeComponent.IncludeComponent second = composeComponent.getInclude().get(1);

        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        // resolve by identity: two structurally empty HAPI components are value-equal
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenAnswer(invocation -> {
                    Object requested = invocation.getArguments()[0];
                    if (requested == first) {
                        return firstAccessor;
                    }
                    if (requested == second) {
                        return secondAccessor;
                    }
                    return null;
                });

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, hasSize(2));
        assertSame("first include must map to its own accessor", firstAccessor, result.get(0));
        assertSame("second include must map to its own accessor", secondAccessor, result.get(1));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    // ----------------------------------------------------------------------------------------
    // getExclude() - typical use cases
    // ----------------------------------------------------------------------------------------

    @Test
    public void getExcludeReturnsEmptyImmutableListWhenComposeHasNoExclude() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertThat(result, is(notNullValue()));
        assertThat(result, hasSize(0));
        assertTrue(result.isEmpty());
        verifyNoConceptSetLookup();
    }

    @Test
    public void getExcludeMapsEveryExcludeComponentToItsOwnAccessorInDocumentOrder() {
        composeComponent.addExclude();
        composeComponent.addExclude();

        ValueSet.ValueSetComposeComponent.ExcludeComponent first = composeComponent.getExclude().get(0);
        ValueSet.ValueSetComposeComponent.ExcludeComponent second = composeComponent.getExclude().get(1);

        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenAnswer(invocation -> {
                    Object requested = invocation.getArguments()[0];
                    if (requested == first) {
                        return firstAccessor;
                    }
                    if (requested == second) {
                        return secondAccessor;
                    }
                    return null;
                });

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertThat(result, hasSize(2));
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    // ----------------------------------------------------------------------------------------
    // edge cases
    // ----------------------------------------------------------------------------------------

    @Test
    public void getIncludeAndExcludeAreResolvedIndependently() {
        composeComponent.addInclude();
        composeComponent.addExclude();
        composeComponent.addExclude();
        composeComponent.addExclude();
        stubCacheWithSharedConceptSetAccessor();

        assertThat(accessor.getInclude(), hasSize(1));
        assertThat(accessor.getExclude(), hasSize(3));

        // exactly one cache lookup per resolved model element (1 include + 3 excludes)
        Mockito.verify(cache, Mockito.times(4))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getIncludeResultIsImmutable() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThrows("the returned list must be an ImmutableList",
                UnsupportedOperationException.class, () -> result.add(null));
    }

    @Test
    public void getExcludeResultIsImmutable() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertThrows("the returned list must be an ImmutableList",
                UnsupportedOperationException.class, () -> result.remove(0));
    }

    @Test
    public void repeatedInvocationsAreIdempotentAndDoNotMutateTheWrappedComponent() {
        composeComponent.addInclude();
        composeComponent.addInclude();
        composeComponent.addExclude();
        IConceptSetComponentAccessor shared = stubCacheWithSharedConceptSetAccessor();

        ImmutableList<IConceptSetComponentAccessor> firstIncludeCall = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> secondIncludeCall = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> firstExcludeCall = accessor.getExclude();

        assertEquals(firstIncludeCall, secondIncludeCall);
        assertEquals(firstIncludeCall.size(), firstExcludeCall.size());
        assertSame("the cache decides which accessor is handed out", shared, firstIncludeCall.get(0));

        // the wrapped FHIR component must stay untouched
        assertEquals(2, composeComponent.getInclude().size());
        assertEquals(1, composeComponent.getExclude().size());
    }

    @Test
    public void twoAccessorsResolveTheirOwnComponentsIndependently() {
        ValueSet.ValueSetComposeComponent otherComponent = new ValueSet.ValueSetComposeComponent();
        otherComponent.addInclude();
        otherComponent.addInclude();
        ValueSetComposeComponentAccessorR4 otherAccessor =
                new ValueSetComposeComponentAccessorR4(cache, otherComponent);
        stubCacheWithSharedConceptSetAccessor();

        assertThat(otherAccessor.getInclude(), hasSize(2));
        assertTrue("the first accessor wraps a component without includes", accessor.getInclude().isEmpty());
        assertTrue("the first accessor wraps a component without excludes", accessor.getExclude().isEmpty());
        assertTrue(otherAccessor.getExclude().isEmpty());
    }

    // ----------------------------------------------------------------------------------------
    // error scenarios
    // ----------------------------------------------------------------------------------------

    @Test
    public void getIncludePropagatesFailureWhenCacheCannotResolveAnInclude() {
        composeComponent.addInclude();

        // the un-stubbed cache returns null for an unresolvable model element and
        // ImmutableList.toImmutableList() refuses null elements -> the failure surfaces as NPE
        assertThrows(NullPointerException.class, () -> accessor.getInclude());
    }

    @Test
    public void getExcludePropagatesFailureWhenCacheCannotResolveAnExclude() {
        composeComponent.addExclude();

        assertThrows(NullPointerException.class, () -> accessor.getExclude());
    }
}
