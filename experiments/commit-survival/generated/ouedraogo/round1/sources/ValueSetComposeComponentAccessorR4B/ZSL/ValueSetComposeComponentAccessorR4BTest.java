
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
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4B}.
 */
public class ValueSetComposeComponentAccessorR4BTest {

    private IAccessorCache cache;
    private ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.composeComponent = new ValueSetComposeComponent();
        this.accessor = new ValueSetComposeComponentAccessorR4B(this.cache, this.composeComponent);
    }

    // ------------------------------------------------------------------ helpers

    private IConceptSetComponentAccessor addStubbedInclude() {
        this.composeComponent.addInclude();
        return stubConceptSetAccessor(includeAt(this.includeCount() - 1));
    }

    private IConceptSetComponentAccessor addStubbedExclude() {
        this.composeComponent.addExclude();
        return stubConceptSetAccessor(excludeAt(this.excludeCount() - 1));
    }

    private Object includeAt(final int index) {
        List<?> includes = this.composeComponent.getInclude();
        return includes.get(index);
    }

    private Object excludeAt(final int index) {
        List<?> excludes = this.composeComponent.getExclude();
        return excludes.get(index);
    }

    private int includeCount() {
        return this.composeComponent.getInclude().size();
    }

    private int excludeCount() {
        return this.composeComponent.getExclude().size();
    }

    private IConceptSetComponentAccessor stubConceptSetAccessor(final Object modelObject) {
        IConceptSetComponentAccessor result = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same(modelObject), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(result);
        return result;
    }

    private void verifyNoConceptSetLookup() {
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    private Object readWrappedComponent(final ValueSetComposeComponentAccessorR4B accessorUnderTest) throws Exception {
        Method getter = ValueSetComposeComponentAccessorR4B.class.getDeclaredMethod("getComposeComponent");
        assertTrue("getComposeComponent() is expected to be private", Modifier.isPrivate(getter.getModifiers()));
        getter.setAccessible(true);
        Object wrappedViaGetter = getter.invoke(accessorUnderTest);

        Field field = ValueSetComposeComponentAccessorR4B.class.getDeclaredField("composeComponent");
        assertEquals(ValueSetComposeComponent.class, field.getType());
        field.setAccessible(true);
        Object wrappedViaField = field.get(accessorUnderTest);

        assertSame(wrappedViaField, wrappedViaGetter);
        return wrappedViaGetter;
    }

    // ------------------------------------------------------------------ tests

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        assertNotNull(this.accessor);
        assertNotNull(this.accessor.getInclude());
        assertNotNull(this.accessor.getExclude());
    }

    @Test
    public void testConstructorStoresGivenComposeComponent() throws Exception {
        assertSame(this.composeComponent, readWrappedComponent(this.accessor));
    }

    @Test
    public void testEachAccessorKeepsItsOwnComposeComponent() throws Exception {
        ValueSetComposeComponent otherComponent = new ValueSetComposeComponent();
        ValueSetComposeComponentAccessorR4B otherAccessor =
                new ValueSetComposeComponentAccessorR4B(this.cache, otherComponent);

        assertNotSame(this.accessor, otherAccessor);
        assertSame(otherComponent, readWrappedComponent(otherAccessor));
        assertSame(this.composeComponent, readWrappedComponent(this.accessor));
    }

    @Test
    public void testAccessorImplementsAllExpectedTypes() {
        assertThat(this.accessor, notNullValue());
        assertThat(this.accessor, instanceOf(ValueSetComposeComponentAccessorR4B.class));
        assertThat(this.accessor, instanceOf(IValueSetComposeComponentAccessor.class));
        assertThat(this.accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(this.accessor, instanceOf(IElementAccessor.class));
        assertThat(this.accessor, instanceOf(IBaseAccessor.class));
        assertThat(this.accessor, instanceOf(IAccessor.class));
        assertThat(this.accessor, instanceOf(BackboneElementAccessorR4B.class));
        assertThat(this.accessor, instanceOf(ElementAccessorR4B.class));
        assertThat(this.accessor, instanceOf(BaseAccessorR4B.class));
        assertThat(this.accessor, instanceOf(Accessor.class));

        IValueSetComposeComponentAccessor asInterface = this.accessor;
        assertThat(asInterface.getInclude(), hasSize(0));
        assertThat(asInterface.getExclude(), hasSize(0));
    }

    @Test
    public void testGetIncludeOnEmptyComposeComponentIsEmpty() {
        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getInclude();

        assertNotNull(result);
        assertThat(result, hasSize(0));
        assertTrue(result.isEmpty());
        verifyNoConceptSetLookup();
    }

    @Test
    public void testGetExcludeOnEmptyComposeComponentIsEmpty() {
        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getExclude();

        assertNotNull(result);
        assertThat(result, hasSize(0));
        assertTrue(result.isEmpty());
        verifyNoConceptSetLookup();
    }

    @Test
    public void testGetIncludeMapsEveryIncludeInOrder() {
        List<IConceptSetComponentAccessor> expected = new ArrayList<>();
        expected.add(addStubbedInclude());
        expected.add(addStubbedInclude());
        expected.add(addStubbedInclude());

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getInclude();

        assertThat(result, hasSize(3));
        for (int i = 0; i < expected.size(); i++) {
            assertSame(expected.get(i), result.get(i));
        }
        Mockito.verify(this.cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeMapsEveryExcludeInOrder() {
        List<IConceptSetComponentAccessor> expected = new ArrayList<>();
        expected.add(addStubbedExclude());
        expected.add(addStubbedExclude());

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getExclude();

        assertThat(result, hasSize(2));
        for (int i = 0; i < expected.size(); i++) {
            assertSame(expected.get(i), result.get(i));
        }
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeReturnsSingleElementForSingleInclude() {
        IConceptSetComponentAccessor expected = addStubbedInclude();

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getInclude();

        assertThat(result, hasSize(1));
        assertSame(expected, result.get(0));
    }

    @Test
    public void testGetExcludeReturnsSingleElementForSingleExclude() {
        IConceptSetComponentAccessor expected = addStubbedExclude();

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getExclude();

        assertThat(result, hasSize(1));
        assertSame(expected, result.get(0));
    }

    @Test
    public void testGetIncludeIsImmutable() {
        addStubbedInclude();
        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getInclude();

        try {
            result.add(Mockito.mock(IConceptSetComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for the returned ImmutableList");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }
        try {
            result.set(0, Mockito.mock(IConceptSetComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for the returned ImmutableList");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }
        assertThat(result, hasSize(1));
    }

    @Test
    public void testGetExcludeIsImmutable() {
        addStubbedExclude();
        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getExclude();

        try {
            result.add(Mockito.mock(IConceptSetComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for the returned ImmutableList");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }
        assertThat(result, hasSize(1));
    }

    @Test
    public void testGetIncludeReflectsChangesAddedAfterFirstInvocation() {
        IConceptSetComponentAccessor first = addStubbedInclude();
        assertThat(this.accessor.getInclude(), hasSize(1));

        IConceptSetComponentAccessor second = addStubbedInclude();

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getInclude();
        assertThat(result, hasSize(2));
        assertSame(first, result.get(0));
        assertSame(second, result.get(1));
    }

    @Test
    public void testGetExcludeReflectsChangesAddedAfterFirstInvocation() {
        IConceptSetComponentAccessor first = addStubbedExclude();
        assertThat(this.accessor.getExclude(), hasSize(1));

        IConceptSetComponentAccessor second = addStubbedExclude();

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getExclude();
        assertThat(result, hasSize(2));
        assertSame(first, result.get(0));
        assertSame(second, result.get(1));
    }

    @Test
    public void testGetIncludeAndExcludeAreIndependent() {
        IConceptSetComponentAccessor included = addStubbedInclude();
        IConceptSetComponentAccessor excluded = addStubbedExclude();

        ImmutableList<IConceptSetComponentAccessor> includes = this.accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = this.accessor.getExclude();

        assertThat(includes, hasSize(1));
        assertThat(excludes, hasSize(1));
        assertSame(included, includes.get(0));
        assertSame(excluded, excludes.get(0));
        assertNotSame(included, excludes.get(0));
    }

    @Test
    public void testCacheIsQueriedWithExactlyTheWrappedModelObjects() {
        this.composeComponent.addInclude();
        this.composeComponent.addInclude();
        this.composeComponent.addExclude();
        stubConceptSetAccessor(includeAt(0));
        stubConceptSetAccessor(includeAt(1));
        stubConceptSetAccessor(excludeAt(0));

        this.accessor.getInclude();
        this.accessor.getExclude();

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(this.cache, Mockito.times(3))
                .getAccessor(captor.capture(), Mockito.eq(IConceptSetComponentAccessor.class));

        List<Object> queried = captor.getAllValues();
        assertSame(includeAt(0), queried.get(0));
        assertSame(includeAt(1), queried.get(1));
        assertSame(excludeAt(0), queried.get(2));
    }

    @Test
    public void testGetIncludeStaysEmptyWhenOnlyExcludesArePresent() {
        addStubbedExclude();
        addStubbedExclude();

        assertThat(this.accessor.getInclude(), hasSize(0));
        verifyNoConceptSetLookup();

        assertThat(this.accessor.getExclude(), hasSize(2));
    }

    @Test
    public void testGetExcludeStaysEmptyWhenOnlyIncludesArePresent() {
        addStubbedInclude();
        addStubbedInclude();

        assertThat(this.accessor.getExclude(), hasSize(0));
        verifyNoConceptSetLookup();

        assertThat(this.accessor.getInclude(), hasSize(2));
    }

    @Test
    public void testRepeatedInvocationsReturnConsistentResults() {
        addStubbedInclude();
        addStubbedInclude();
        addStubbedExclude();

        ImmutableList<IConceptSetComponentAccessor> firstIncludeCall = this.accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> secondIncludeCall = this.accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> firstExcludeCall = this.accessor.getExclude();
        ImmutableList<IConceptSetComponentAccessor> secondExcludeCall = this.accessor.getExclude();

        assertEquals(firstIncludeCall, secondIncludeCall);
        assertEquals(firstExcludeCall, secondExcludeCall);
        assertThat(firstIncludeCall, hasSize(2));
        assertThat(firstExcludeCall, hasSize(1));
    }

    @Test
    public void testGettersDoNotModifyWrappedComposeComponent() {
        addStubbedInclude();
        addStubbedInclude();
        addStubbedExclude();

        int includesBefore = includeCount();
        int excludesBefore = excludeCount();

        this.accessor.getInclude();
        this.accessor.getExclude();

        assertEquals(includesBefore, includeCount());
        assertEquals(excludesBefore, excludeCount());
    }

    @Test
    public void testGetIncludePreservesOrderForManyIncludes() {
        final int numberOfIncludes = 50;
        List<IConceptSetComponentAccessor> expected = new ArrayList<>(numberOfIncludes);
        for (int i = 0; i < numberOfIncludes; i++) {
            expected.add(addStubbedInclude());
        }
        assertEquals(numberOfIncludes, includeCount());

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getInclude();

        assertThat(result, hasSize(numberOfIncludes));
        for (int i = 0; i < numberOfIncludes; i++) {
            assertSame(expected.get(i), result.get(i));
        }
    }

    @Test
    public void testGetExcludePreservesOrderForManyExcludes() {
        final int numberOfExcludes = 25;
        List<IConceptSetComponentAccessor> expected = new ArrayList<>(numberOfExcludes);
        for (int i = 0; i < numberOfExcludes; i++) {
            expected.add(addStubbedExclude());
        }
        assertEquals(numberOfExcludes, excludeCount());

        ImmutableList<IConceptSetComponentAccessor> result = this.accessor.getExclude();

        assertThat(result, hasSize(numberOfExcludes));
        for (int i = 0; i < numberOfExcludes; i++) {
            assertSame(expected.get(i), result.get(i));
        }
    }

    @Test
    public void testEqualsAndHashCodeAreUsable() {
        assertEquals(this.accessor, this.accessor);
        int firstHashCode = this.accessor.hashCode();
        assertEquals(firstHashCode, this.accessor.hashCode());

        ValueSetComposeComponentAccessorR4B otherAccessor =
                new ValueSetComposeComponentAccessorR4B(this.cache, new ValueSetComposeComponent());
        assertNotNull(otherAccessor);
        otherAccessor.hashCode();
        otherAccessor.equals(otherAccessor);
    }

    @Test
    public void testAccessorCanBeCreatedWithAFreshCacheInstance() throws Exception {
        IAccessorCache freshCache = Mockito.mock(IAccessorCache.class);
        ValueSetComposeComponent freshComponent = new ValueSetComposeComponent();
        ValueSetComposeComponentAccessorR4B freshAccessor =
                new ValueSetComposeComponentAccessorR4B(freshCache, freshComponent);

        assertSame(freshComponent, readWrappedComponent(freshAccessor));
        assertThat(freshAccessor.getInclude(), hasSize(0));
        assertThat(freshAccessor.getExclude(), hasSize(0));

        freshComponent.addInclude();
        stubConceptSetAccessor(includeAt(0));
        assertThat(freshAccessor.getInclude(), hasSize(1));
        Mockito.verify(freshCache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verifyNoInteractions(this.cache);
    }
}
