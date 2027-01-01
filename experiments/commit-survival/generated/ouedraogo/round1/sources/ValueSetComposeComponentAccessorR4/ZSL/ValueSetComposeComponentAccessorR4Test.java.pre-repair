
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
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.IdentityHashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4}.
 */
public class ValueSetComposeComponentAccessorR4Test {

    private static final String CONCEPT_SET_ACCESSOR_TYPE =
            "de.fhlintstone.accessors.model.IConceptSetComponentAccessor";

    private IAccessorCache cache;
    private ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.composeComponent = new ValueSet.ValueSetComposeComponent();
        this.accessor = new ValueSetComposeComponentAccessorR4(this.cache, this.composeComponent);
    }

    // ------------------------------------------------------------------
    // type / construction
    // ------------------------------------------------------------------

    @Test
    public void testAccessorImplementsExpectedTypes() {
        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4);
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue("class should be final",
                Modifier.isFinal(ValueSetComposeComponentAccessorR4.class.getModifiers()));
    }

    @Test
    public void testConstructorWrapsGivenComposeComponent() throws Exception {
        Method getter = ValueSetComposeComponentAccessorR4.class.getDeclaredMethod("getComposeComponent");
        assertTrue("the generated getter should be private", Modifier.isPrivate(getter.getModifiers()));
        getter.setAccessible(true);
        Object wrapped = getter.invoke(accessor);
        assertSame(composeComponent, wrapped);
    }

    @Test
    public void testConstructorWithComposeComponentFromValueSet() {
        ValueSet valueSet = new ValueSet();
        ValueSetComposeComponent compose = valueSet.getCompose();
        compose.addInclude();
        compose.addExclude();

        ValueSetComposeComponentAccessorR4 fromValueSet =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        assertThat(fromValueSet.getInclude(), Matchers.hasSize(1));
        assertThat(fromValueSet.getExclude(), Matchers.hasSize(1));
    }

    // ------------------------------------------------------------------
    // getInclude()
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeWithoutIncludesReturnsEmptyImmutableList() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertNotNull(result);
        assertThat(result, Matchers.empty());
        assertThat(result, Matchers.instanceOf(ImmutableList.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeWithSingleIncludeDelegatesToCache() {
        composeComponent.addInclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, Matchers.contains(expected));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getInclude().get(0)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludePreservesOrderOfIncludes() {
        composeComponent.addInclude();
        composeComponent.addInclude();
        composeComponent.addInclude();

        IConceptSetComponentAccessor first = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor second = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor third = Mockito.mock(IConceptSetComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(first)
                .thenReturn(second)
                .thenReturn(third);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, Matchers.contains(first, second, third));
        assertThat(result, Matchers.hasSize(3));

        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getInclude().get(0)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getInclude().get(1)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getInclude().get(2)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verifyNoMoreInteractionsOnCacheForConceptSets();
    }

    @Test
    public void testGetIncludeWithManyIncludes() {
        for (int i = 0; i < 5; i++) {
            composeComponent.addInclude();
        }
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, Matchers.hasSize(5));
        assertThat(result, Matchers.everyItem(Matchers.sameInstance(expected)));
        Mockito.verify(cache, Mockito.times(5))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeReturnsNewListOnEveryCall() {
        composeComponent.addInclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        ImmutableList<IConceptSetComponentAccessor> firstCall = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> secondCall = accessor.getInclude();

        assertNotNull(firstCall);
        assertNotNull(secondCall);
        assertNotSame("a new list should be created on each call", firstCall, secondCall);
        assertThat(firstCall, Matchers.equalTo(secondCall));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeReturnsImmutableList() {
        composeComponent.addInclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        try {
            result.add(expected);
            fail("expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetIncludeDoesNotModifyWrappedComponent() {
        composeComponent.addInclude();
        composeComponent.addInclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        accessor.getInclude();

        assertEquals(2, composeComponent.getInclude().size());
        assertEquals(0, composeComponent.getExclude().size());
    }

    // ------------------------------------------------------------------
    // getExclude()
    // ------------------------------------------------------------------

    @Test
    public void testGetExcludeWithoutExcludesReturnsEmptyImmutableList() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertNotNull(result);
        assertThat(result, Matchers.empty());
        assertThat(result, Matchers.instanceOf(ImmutableList.class));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeWithSingleExcludeDelegatesToCache() {
        composeComponent.addExclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertThat(result, Matchers.contains(expected));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getExclude().get(0)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludePreservesOrderOfExcludes() {
        composeComponent.addExclude();
        composeComponent.addExclude();

        IConceptSetComponentAccessor first = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor second = Mockito.mock(IConceptSetComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(first)
                .thenReturn(second);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertThat(result, Matchers.contains(first, second));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getExclude().get(0)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getExclude().get(1)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeReturnsNewListOnEveryCall() {
        composeComponent.addExclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        ImmutableList<IConceptSetComponentAccessor> firstCall = accessor.getExclude();
        ImmutableList<IConceptSetComponentAccessor> secondCall = accessor.getExclude();

        assertNotSame(firstCall, secondCall);
        assertThat(firstCall, Matchers.equalTo(secondCall));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeReturnsImmutableList() {
        composeComponent.addExclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        try {
            result.remove(expected);
            fail("expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // interaction of include / exclude
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeAndExcludeAreIndependent() {
        composeComponent.addInclude();
        composeComponent.addInclude();
        composeComponent.addExclude();

        IConceptSetComponentAccessor includeAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor excludeAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        final Map<Object, IConceptSetComponentAccessor> byModel = new IdentityHashMap<>();
        byModel.put(composeComponent.getInclude().get(0), includeAccessor);
        byModel.put(composeComponent.getInclude().get(1), includeAccessor);
        byModel.put(composeComponent.getExclude().get(0), excludeAccessor);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenAnswer(invocation -> byModel.get(invocation.getArgument(0)));

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(includes, Matchers.contains(includeAccessor, includeAccessor));
        assertThat(excludes, Matchers.contains(excludeAccessor));
        assertFalse("include and exclude results must not be the same list",
                includes == excludes);

        Mockito.verify(cache)
                .getAccessor(Mockito.same(composeComponent.getExclude().get(0)),
                        Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeIgnoresExcludesAndViceVersa() {
        composeComponent.addExclude();
        IConceptSetComponentAccessor excludeAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(excludeAccessor);

        assertThat(accessor.getInclude(), Matchers.empty());

        composeComponent.addInclude();
        IConceptSetComponentAccessor includeAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(includeAccessor);

        assertThat(accessor.getExclude(), Matchers.contains(excludeAccessor));
        assertThat(accessor.getInclude(), Matchers.contains(includeAccessor));
    }

    @Test
    public void testAccessorsAreUsableThroughInterface() {
        composeComponent.addInclude();
        IConceptSetComponentAccessor expected = Mockito.mock(IConceptSetComponentAccessor.class);
        stubConceptSetAccessors(expected);

        IValueSetComposeComponentAccessor viaInterface =
                new ValueSetComposeComponentAccessorR4(cache, composeComponent);

        assertThat(viaInterface.getInclude(), Matchers.contains(expected));
        assertThat(viaInterface.getExclude(), Matchers.empty());
    }

    // ------------------------------------------------------------------
    // equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsAgainstNullAndForeignObjects() {
        assertFalse(accessor.equals(null));
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "some string");
    }

    @Test
    public void testNotEqualToAccessorWrappingDifferentComponent() {
        ValueSetComposeComponent otherComponent = new ValueSet.ValueSetComposeComponent();
        otherComponent.addInclude();
        ValueSetComposeComponentAccessorR4 other =
                new ValueSetComposeComponentAccessorR4(cache, otherComponent);

        assertNotEquals(accessor, other);
        assertNotEquals(other, accessor);
    }

    @Test
    public void testHashCodeIsStable() {
        int first = accessor.hashCode();
        int second = accessor.hashCode();
        assertEquals(first, second);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private void stubConceptSetAccessors(final IConceptSetComponentAccessor... accessors) {
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenAnswer(invocation -> accessors.length == 0 ? null : accessors[0]);
    }

    /**
     * Small helper to keep the "no further interactions" verification readable.
     */
    private void verifyNoMoreInteractionsOnCacheForConceptSets() {
        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
        assertTrue(CONCEPT_SET_ACCESSOR_TYPE.endsWith("IConceptSetComponentAccessor"));
    }
}
