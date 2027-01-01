package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4}.
 *
 * <p>The wrapped {@code ValueSet.ValueSetComposeComponent} is a real HAPI R4 model object and the
 * {@link IAccessorCache} is a test double, because the accessor is defined exclusively as a thin
 * delegation layer onto the cache.</p>
 */
public class ValueSetComposeComponentAccessorR4Test {

    private IAccessorCache cache;
    private ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        composeComponent = new ValueSetComposeComponent();
        accessor = new ValueSetComposeComponentAccessorR4(cache, composeComponent);
    }

    // ------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------

    /** Makes the cache resolve {@code modelObject} to a freshly created stub accessor. */
    private IConceptSetComponentAccessor stubCacheFor(final Object modelObject) {
        IConceptSetComponentAccessor stub = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(modelObject), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(stub);
        return stub;
    }

    /** Adds an include child to the given component and returns the created model object. */
    private Object addInclude(ValueSetComposeComponent component) {
        component.addInclude();
        return component.getInclude().get(component.getInclude().size() - 1);
    }

    /** Adds an exclude child to the given component and returns the created model object. */
    private Object addExclude(ValueSetComposeComponent component) {
        component.addExclude();
        return component.getExclude().get(component.getExclude().size() - 1);
    }

    // ------------------------------------------------------------------------------------------
    // construction / type contract
    // ------------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForGivenComposeComponent() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4);
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
    }

    @Test
    public void testConstructorWrapsExactlyTheGivenModelObject() {
        Object first = addInclude(composeComponent);
        Object second = addInclude(composeComponent);

        ValueSetComposeComponentAccessorR4 fresh =
                new ValueSetComposeComponentAccessorR4(cache, composeComponent);

        assertEquals(2, fresh.getInclude().size());
        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testUsableThroughInterfaceReference() {
        IValueSetComposeComponentAccessor asInterface = accessor;
        Object excluded = addExclude(composeComponent);
        IConceptSetComponentAccessor stub = stubCacheFor(excluded);

        ImmutableList<IConceptSetComponentAccessor> excludes = asInterface.getExclude();

        assertEquals(1, excludes.size());
        assertSame(stub, excludes.get(0));
        assertTrue(asInterface.getInclude().isEmpty());
    }

    // ------------------------------------------------------------------------------------------
    // getInclude()
    // ------------------------------------------------------------------------------------------

    @Test
    public void testGetIncludeReturnsEmptyListWhenComponentHasNoIncludes() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetIncludeResolvesSingleIncludeViaCache() {
        Object include = addInclude(composeComponent);
        IConceptSetComponentAccessor stub = stubCacheFor(include);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertEquals(1, result.size());
        assertSame(stub, result.get(0));
        Mockito.verify(cache).getAccessor(Mockito.same(include), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetIncludePreservesOrderOfMultipleIncludes() {
        Object first = addInclude(composeComponent);
        Object second = addInclude(composeComponent);
        Object third = addInclude(composeComponent);

        IConceptSetComponentAccessor firstStub = stubCacheFor(first);
        IConceptSetComponentAccessor secondStub = stubCacheFor(second);
        IConceptSetComponentAccessor thirdStub = stubCacheFor(third);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertEquals(3, result.size());
        assertSame(firstStub, result.get(0));
        assertSame(secondStub, result.get(1));
        assertSame(thirdStub, result.get(2));
    }

    @Test
    public void testGetIncludeHandlesLargeNumberOfIncludes() {
        Object[] includes = new Object[25];
        IConceptSetComponentAccessor[] stubs = new IConceptSetComponentAccessor[25];
        for (int i = 0; i < includes.length; i++) {
            includes[i] = addInclude(composeComponent);
            stubs[i] = stubCacheFor(includes[i]);
        }

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertEquals(25, result.size());
        for (int i = 0; i < stubs.length; i++) {
            assertSame("entry " + i + " must be resolved in order", stubs[i], result.get(i));
        }
    }

    @Test
    public void testGetIncludeAllowsTheSameAccessorInstanceTwice() {
        Object first = addInclude(composeComponent);
        Object second = addInclude(composeComponent);
        IConceptSetComponentAccessor shared = stubCacheFor(first);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(shared);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertEquals(2, result.size());
        assertSame(shared, result.get(0));
        assertSame(shared, result.get(1));
    }

    @Test
    public void testGetIncludeReturnsFreshListOnEveryCall() {
        Object include = addInclude(composeComponent);
        stubCacheFor(include);

        ImmutableList<IConceptSetComponentAccessor> first = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();

        assertEquals(first, second);
        assertNotSame(first, second);
    }

    @Test
    public void testGetIncludeReflectsEntriesAddedAfterPreviousCall() {
        Object first = addInclude(composeComponent);
        stubCacheFor(first);
        assertEquals(1, accessor.getInclude().size());

        Object second = addInclude(composeComponent);
        IConceptSetComponentAccessor secondStub = stubCacheFor(second);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertEquals(2, result.size());
        assertSame(secondStub, result.get(1));
    }

    // ------------------------------------------------------------------------------------------
    // getExclude()
    // ------------------------------------------------------------------------------------------

    @Test
    public void testGetExcludeReturnsEmptyListWhenComponentHasNoExcludes() {
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetExcludeResolvesSingleExcludeViaCache() {
        Object exclude = addExclude(composeComponent);
        IConceptSetComponentAccessor stub = stubCacheFor(exclude);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertEquals(1, result.size());
        assertSame(stub, result.get(0));
        Mockito.verify(cache).getAccessor(Mockito.same(exclude), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetExcludePreservesOrderOfMultipleExcludes() {
        Object first = addExclude(composeComponent);
        Object second = addExclude(composeComponent);

        IConceptSetComponentAccessor firstStub = stubCacheFor(first);
        IConceptSetComponentAccessor secondStub = stubCacheFor(second);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertEquals(2, result.size());
        assertSame(firstStub, result.get(0));
        assertSame(secondStub, result.get(1));
    }

    // ------------------------------------------------------------------------------------------
    // include / exclude interplay
    // ------------------------------------------------------------------------------------------

    @Test
    public void testIncludeAndExcludeAreResolvedIndependently() {
        Object include = addInclude(composeComponent);
        Object excludeOne = addExclude(composeComponent);
        Object excludeTwo = addExclude(composeComponent);

        IConceptSetComponentAccessor includeStub = stubCacheFor(include);
        IConceptSetComponentAccessor excludeOneStub = stubCacheFor(excludeOne);
        IConceptSetComponentAccessor excludeTwoStub = stubCacheFor(excludeTwo);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertEquals(1, includes.size());
        assertSame(includeStub, includes.get(0));
        assertEquals(2, excludes.size());
        assertSame(excludeOneStub, excludes.get(0));
        assertSame(excludeTwoStub, excludes.get(1));
    }

    @Test
    public void testGetExcludeNeverTouchesIncludedConceptSets() {
        Object include = addInclude(composeComponent);
        Object exclude = addExclude(composeComponent);
        stubCacheFor(exclude);

        assertEquals(1, accessor.getExclude().size());

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.same(include), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeNeverTouchesExcludedConceptSets() {
        Object include = addInclude(composeComponent);
        Object exclude = addExclude(composeComponent);
        stubCacheFor(include);

        assertEquals(1, accessor.getInclude().size());

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.same(exclude), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testReadingThroughAccessorDoesNotModifyWrappedComponent() {
        addInclude(composeComponent);
        addExclude(composeComponent);
        stubCacheFor(composeComponent.getInclude().get(0));
        stubCacheFor(composeComponent.getExclude().get(0));

        accessor.getInclude();
        accessor.getExclude();

        assertEquals(1, composeComponent.getInclude().size());
        assertEquals(1, composeComponent.getExclude().size());
    }

    // ------------------------------------------------------------------------------------------
    // edge cases / exception handling
    // ------------------------------------------------------------------------------------------

    @Test
    public void testReturnedIncludeListIsImmutable() {
        Object include = addInclude(composeComponent);
        stubCacheFor(include);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertTrue(result instanceof ImmutableList);
        try {
            result.add(null);
            fail("Expected the returned include list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testReturnedExcludeListIsImmutable() {
        Object exclude = addExclude(composeComponent);
        stubCacheFor(exclude);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertTrue(result instanceof ImmutableList);
        try {
            result.set(0, null);
            fail("Expected the returned exclude list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetIncludeFailsWhenCacheCannotProvideAnAccessor() {
        addInclude(composeComponent);
        // the plain mock returns null for un-stubbed model objects

        try {
            accessor.getInclude();
            fail("Expected a NullPointerException because ImmutableList rejects null elements");
        } catch (NullPointerException expected) {
            // expected: Guava's ImmutableList.toImmutableList() rejects null entries
        }
    }

    @Test
    public void testGetExcludeFailsWhenCacheCannotProvideAnAccessor() {
        addExclude(composeComponent);

        try {
            accessor.getExclude();
            fail("Expected a NullPointerException because ImmutableList rejects null elements");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testNullComposeComponentIsRejected() {
        ValueSetComposeComponentAccessorR4 broken = null;
        try {
            broken = new ValueSetComposeComponentAccessorR4(cache, null);
            broken.getInclude();
            fail("Expected an exception when the wrapped compose component is null");
        } catch (NullPointerException | IllegalArgumentException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testEmptyComponentNeverUsesTheCache() {
        assertTrue(accessor.getInclude().isEmpty());
        assertTrue(accessor.getExclude().isEmpty());

        Mockito.verifyNoMoreInteractions(cache);
    }

    // ------------------------------------------------------------------------------------------
    // Object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("not an accessor"));
        assertFalse(accessor.equals(new ValueSet.ValueSetComposeComponent()));
        assertFalse(accessor.equals(new ValueSet()));
    }

    @Test
    public void testToStringIsAvailable() {
        assertNotNull(accessor.toString());
    }
}
