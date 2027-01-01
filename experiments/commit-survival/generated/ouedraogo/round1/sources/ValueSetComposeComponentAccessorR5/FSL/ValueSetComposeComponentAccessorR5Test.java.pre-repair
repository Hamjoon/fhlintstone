/*
 * Tests for {@link ValueSetComposeComponentAccessorR5}.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.Before;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;

public class ValueSetComposeComponentAccessorR5Test {

    private IAccessorCache cache;
    private ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = mock(IAccessorCache.class);
        composeComponent = new ValueSetComposeComponent();
        accessor = new ValueSetComposeComponentAccessorR5(cache, composeComponent);
    }

    private static IConceptSetComponentAccessor conceptSetAccessor() {
        return mock(IConceptSetComponentAccessor.class);
    }

    private void stubLookup(Base component, IConceptSetComponentAccessor wrapped) {
        when(cache.getAccessor(same(component), eq(IConceptSetComponentAccessor.class))).thenReturn(wrapped);
    }

    // ------------------------------------------------------------------
    // construction / typing
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorImplementingAllInterfaces() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.IBackboneElementAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.IElementAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.IBaseAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.IAccessor);
    }

    @Test
    public void testEqualsIsReflexiveAndTypeSafe() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
    }

    // ------------------------------------------------------------------
    // getInclude()
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeIsEmptyIfNoIncludesDefined() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertNotNull(result);
        assertThat(result, empty());
        assertTrue(composeComponent.getInclude().isEmpty());
        verify(cache, never()).getAccessor(any(Object.class), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeMapsSingleIncludeComponent() {
        Base include = composeComponent.addInclude();
        IConceptSetComponentAccessor wrapped = conceptSetAccessor();
        stubLookup(include, wrapped);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertEquals(1, result.size());
        assertSame(wrapped, result.get(0));
        verify(cache).getAccessor(same(include), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeUsesComponentsOfWrappedComposeComponent() {
        composeComponent.addInclude();

        accessor.getInclude();

        // the very component held by the wrapped FHIR object must be looked up
        verify(cache).getAccessor(same(composeComponent.getInclude().get(0)),
                eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludePreservesOrderOfIncludeComponents() {
        Base first = composeComponent.addInclude();
        Base second = composeComponent.addInclude();
        Base third = composeComponent.addInclude();

        IConceptSetComponentAccessor wrappedFirst = conceptSetAccessor();
        IConceptSetComponentAccessor wrappedSecond = conceptSetAccessor();
        IConceptSetComponentAccessor wrappedThird = conceptSetAccessor();

        stubLookup(first, wrappedFirst);
        stubLookup(second, wrappedSecond);
        stubLookup(third, wrappedThird);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, contains(sameInstance(wrappedFirst), sameInstance(wrappedSecond),
                sameInstance(wrappedThird)));
    }

    @Test
    public void testGetIncludeHandlesManyIncludeComponents() {
        for (int i = 0; i < 5; i++) {
            composeComponent.addInclude();
        }
        IConceptSetComponentAccessor shared = conceptSetAccessor();
        when(cache.getAccessor(any(Object.class), eq(IConceptSetComponentAccessor.class))).thenReturn(shared);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertEquals(5, result.size());
        for (int i = 0; i < 5; i++) {
            assertSame(shared, result.get(i));
        }
        verify(cache, times(5)).getAccessor(any(Object.class), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeReturnsEqualResultOnRepeatedInvocation() {
        Base include = composeComponent.addInclude();
        IConceptSetComponentAccessor wrapped = conceptSetAccessor();
        stubLookup(include, wrapped);

        ImmutableList<IConceptSetComponentAccessor> firstCall = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> secondCall = accessor.getInclude();

        assertEquals(firstCall, secondCall);
        assertEquals(1, secondCall.size());
        assertSame(wrapped, secondCall.get(0));
        verify(cache, times(2)).getAccessor(same(include), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeDoesNotModifyWrappedComposeComponent() {
        composeComponent.addInclude();
        IConceptSetComponentAccessor wrapped = conceptSetAccessor();
        when(cache.getAccessor(any(Object.class), eq(IConceptSetComponentAccessor.class))).thenReturn(wrapped);

        accessor.getInclude();
        accessor.getInclude();

        assertEquals(1, composeComponent.getInclude().size());
        assertTrue(composeComponent.getExclude().isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetIncludeReturnsImmutableList() {
        composeComponent.addInclude();
        IConceptSetComponentAccessor wrapped = conceptSetAccessor();
        when(cache.getAccessor(any(Object.class), eq(IConceptSetComponentAccessor.class))).thenReturn(wrapped);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        result.set(0, wrapped);
    }

    @Test
    public void testEmptyIncludeListIsImmutable() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        try {
            result.add(null);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getExclude()
    // ------------------------------------------------------------------

    @Test
    public void testGetExcludeIsEmptyIfNoExcludesDefined() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertNotNull(result);
        assertThat(result, empty());
        assertTrue(composeComponent.getExclude().isEmpty());
        verify(cache, never()).getAccessor(any(Object.class), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeMapsSingleExcludeComponent() {
        Base exclude = composeComponent.addExclude();
        IConceptSetComponentAccessor wrapped = conceptSetAccessor();
        stubLookup(exclude, wrapped);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertEquals(1, result.size());
        assertSame(wrapped, result.get(0));
        verify(cache).getAccessor(same(exclude), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeUsesComponentsOfWrappedComposeComponent() {
        composeComponent.addExclude();

        accessor.getExclude();

        verify(cache).getAccessor(same(composeComponent.getExclude().get(0)),
                eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludePreservesOrderOfExcludeComponents() {
        Base first = composeComponent.addExclude();
        Base second = composeComponent.addExclude();

        IConceptSetComponentAccessor wrappedFirst = conceptSetAccessor();
        IConceptSetComponentAccessor wrappedSecond = conceptSetAccessor();

        stubLookup(first, wrappedFirst);
        stubLookup(second, wrappedSecond);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertThat(result, contains(sameInstance(wrappedFirst), sameInstance(wrappedSecond)));
    }

    @Test
    public void testGetExcludeReturnsEqualResultOnRepeatedInvocation() {
        Base exclude = composeComponent.addExclude();
        IConceptSetComponentAccessor wrapped = conceptSetAccessor();
        stubLookup(exclude, wrapped);

        ImmutableList<IConceptSetComponentAccessor> firstCall = accessor.getExclude();
        ImmutableList<IConceptSetComponentAccessor> secondCall = accessor.getExclude();

        assertEquals(firstCall, secondCall);
        assertSame(wrapped, secondCall.get(0));
        verify(cache, times(2)).getAccessor(same(exclude), eq(IConceptSetComponentAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetExcludeReturnsImmutableList() {
        composeComponent.addExclude();
        IConceptSetComponentAccessor wrapped = conceptSetAccessor();
        when(cache.getAccessor(any(Object.class), eq(IConceptSetComponentAccessor.class))).thenReturn(wrapped);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        result.set(0, wrapped);
    }

    // ------------------------------------------------------------------
    // include / exclude interplay
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeDoesNotTouchExcludeComponents() {
        Base include = composeComponent.addInclude();
        Base exclude = composeComponent.addExclude();

        IConceptSetComponentAccessor wrappedInclude = conceptSetAccessor();
        stubLookup(include, wrappedInclude);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertEquals(1, includes.size());
        assertSame(wrappedInclude, includes.get(0));
        verify(cache, never()).getAccessor(same(exclude), eq(IConceptSetComponentAccessor.class));
        verify(cache, never()).getAccessor(same(exclude), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeDoesNotTouchIncludeComponents() {
        Base include = composeComponent.addInclude();
        Base exclude = composeComponent.addExclude();

        IConceptSetComponentAccessor wrappedExclude = conceptSetAccessor();
        stubLookup(exclude, wrappedExclude);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertEquals(1, excludes.size());
        assertSame(wrappedExclude, excludes.get(0));
        verify(cache, never()).getAccessor(same(include), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testIncludeAndExcludeCanBeResolvedIndependently() {
        Base include1 = composeComponent.addInclude();
        Base include2 = composeComponent.addInclude();
        Base exclude1 = composeComponent.addExclude();

        IConceptSetComponentAccessor wrappedInclude1 = conceptSetAccessor();
        IConceptSetComponentAccessor wrappedInclude2 = conceptSetAccessor();
        IConceptSetComponentAccessor wrappedExclude1 = conceptSetAccessor();

        stubLookup(include1, wrappedInclude1);
        stubLookup(include2, wrappedInclude2);
        stubLookup(exclude1, wrappedExclude1);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(includes, contains(sameInstance(wrappedInclude1), sameInstance(wrappedInclude2)));
        assertThat(excludes, contains(sameInstance(wrappedExclude1)));
        assertEquals(2, composeComponent.getInclude().size());
        assertEquals(1, composeComponent.getExclude().size());
    }
}
