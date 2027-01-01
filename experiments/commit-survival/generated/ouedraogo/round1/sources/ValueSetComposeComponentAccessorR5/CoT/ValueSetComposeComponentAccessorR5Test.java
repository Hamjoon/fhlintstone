package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR5}.
 *
 * <p>The class under test is a thin wrapper around
 * {@link ValueSet.ValueSetComposeComponent}; therefore the tests focus on
 * <ul>
 *   <li>wiring of the wrapped component / cache,</li>
 *   <li>the mapping of include / exclude components to
 *       {@link IConceptSetComponentAccessor}s via the cache,</li>
 *   <li>immutability, liveness and independence of the returned lists,</li>
 *   <li>failure behaviour when the cache cannot deliver an accessor.</li>
 * </ul>
 */
public class ValueSetComposeComponentAccessorR5Test {

    private IAccessorCache cache;
    private IConceptSetComponentAccessor conceptSetAccessor;
    private ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        conceptSetAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(
                        cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(conceptSetAccessor);

        composeComponent = new ValueSetComposeComponent();
        accessor = new ValueSetComposeComponentAccessorR5(cache, composeComponent);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesAccessorForGivenComponent() {
        ValueSetComposeComponent component = new ValueSetComposeComponent();

        ValueSetComposeComponentAccessorR5 created =
                new ValueSetComposeComponentAccessorR5(cache, component);

        assertNotNull(created);
        assertTrue(created instanceof IValueSetComposeComponentAccessor);
        assertTrue(created instanceof IBackboneElementAccessor);
        assertTrue(created instanceof IElementAccessor);
        assertTrue(created instanceof IBaseAccessor);
        assertTrue(created instanceof IAccessor);
    }

    @Test
    public void constructorAllowsSeveralAccessorsForDifferentComponents() {
        ValueSetComposeComponent first = new ValueSetComposeComponent();
        ValueSetComposeComponent second = new ValueSetComposeComponent();

        ValueSetComposeComponentAccessorR5 firstAccessor =
                new ValueSetComposeComponentAccessorR5(cache, first);
        ValueSetComposeComponentAccessorR5 secondAccessor =
                new ValueSetComposeComponentAccessorR5(cache, second);

        assertNotNull(firstAccessor);
        assertNotNull(secondAccessor);
        assertFalse(firstAccessor.equals(secondAccessor));
    }

    // ------------------------------------------------------------------
    // getInclude()
    // ------------------------------------------------------------------

    @Test
    public void getIncludeOnEmptyComponentReturnsEmptyList() {
        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertNotNull(include);
        assertTrue(include.isEmpty());
        assertEquals(0, include.size());
    }

    @Test
    public void getIncludeDoesNotTouchCacheWhenComponentHasNoIncludes() {
        accessor.getInclude();

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getIncludeMapsEveryIncludeComponentThroughTheCache() {
        composeComponent.addInclude();
        composeComponent.addInclude();

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertEquals(2, include.size());
        for (IConceptSetComponentAccessor entry : include) {
            assertSame(conceptSetAccessor, entry);
        }
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getIncludeHandlesManyComponents() {
        for (int i = 0; i < 10; i++) {
            composeComponent.addInclude();
        }

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertEquals(10, include.size());
        assertEquals(10, composeComponent.getInclude().size());
    }

    @Test
    public void getIncludeKeepsDuplicateComponents() {
        composeComponent.addInclude();
        composeComponent.addInclude();
        composeComponent.addInclude();

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertEquals(3, include.size());
    }

    @Test
    public void getIncludeReturnsImmutableList() {
        composeComponent.addInclude();

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertTrue(include instanceof ImmutableList);
        try {
            include.add(conceptSetAccessor);
            fail("Adding to the include list should not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            include.remove(conceptSetAccessor);
            fail("Removing from the include list should not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            include.set(0, conceptSetAccessor);
            fail("Setting an element of the include list should not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            include.clear();
            fail("Clearing the include list should not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getIncludeReflectsComponentsAddedAfterConstruction() {
        assertEquals(0, accessor.getInclude().size());

        composeComponent.addInclude();
        assertEquals(1, accessor.getInclude().size());

        composeComponent.addInclude();
        composeComponent.addInclude();
        assertEquals(3, accessor.getInclude().size());
    }

    @Test
    public void repeatedGetIncludeCallsReturnEquivalentLists() {
        composeComponent.addInclude();
        composeComponent.addInclude();

        ImmutableList<IConceptSetComponentAccessor> first = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();

        assertEquals(first, second);
        assertEquals(2, second.size());
    }

    // ------------------------------------------------------------------
    // getExclude()
    // ------------------------------------------------------------------

    @Test
    public void getExcludeOnEmptyComponentReturnsEmptyList() {
        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertNotNull(exclude);
        assertTrue(exclude.isEmpty());
        assertEquals(0, exclude.size());
    }

    @Test
    public void getExcludeDoesNotTouchCacheWhenComponentHasNoExcludes() {
        accessor.getExclude();

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getExcludeMapsEveryExcludeComponentThroughTheCache() {
        composeComponent.addExclude();
        composeComponent.addExclude();

        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertEquals(2, exclude.size());
        for (IConceptSetComponentAccessor entry : exclude) {
            assertSame(conceptSetAccessor, entry);
        }
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getExcludeHandlesManyComponents() {
        for (int i = 0; i < 5; i++) {
            composeComponent.addExclude();
        }

        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertEquals(5, exclude.size());
        assertEquals(5, composeComponent.getExclude().size());
    }

    @Test
    public void getExcludeReturnsImmutableList() {
        composeComponent.addExclude();

        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        try {
            exclude.add(conceptSetAccessor);
            fail("Adding to the exclude list should not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            exclude.set(0, conceptSetAccessor);
            fail("Setting an element of the exclude list should not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getExcludeReflectsComponentsAddedAfterConstruction() {
        assertEquals(0, accessor.getExclude().size());

        composeComponent.addExclude();
        assertEquals(1, accessor.getExclude().size());

        composeComponent.addExclude();
        assertEquals(2, accessor.getExclude().size());
    }

    // ------------------------------------------------------------------
    // Interaction between include and exclude
    // ------------------------------------------------------------------

    @Test
    public void includeAndExcludeListsAreIndependent() {
        composeComponent.addInclude();

        assertEquals(1, accessor.getInclude().size());
        assertEquals(0, accessor.getExclude().size());

        composeComponent.addExclude();

        assertEquals(1, accessor.getExclude().size());
        assertEquals(1, accessor.getInclude().size());

        composeComponent.addInclude();
        composeComponent.addExclude();

        assertEquals(2, accessor.getInclude().size());
        assertEquals(2, accessor.getExclude().size());
    }

    @Test
    public void accessorsDoNotModifyTheWrappedComponent() {
        composeComponent.addInclude();
        composeComponent.addInclude();
        composeComponent.addExclude();

        int includesBefore = composeComponent.getInclude().size();
        int excludesBefore = composeComponent.getExclude().size();

        accessor.getInclude();
        accessor.getExclude();
        accessor.getInclude();

        assertEquals(includesBefore, composeComponent.getInclude().size());
        assertEquals(excludesBefore, composeComponent.getExclude().size());
        assertEquals(2, includesBefore);
        assertEquals(1, excludesBefore);
    }

    @Test
    public void accessorsWorkTogetherOnAFullyPopulatedComponent() {
        composeComponent.addInclude();
        composeComponent.addInclude();
        composeComponent.addInclude();
        composeComponent.addExclude();

        ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertEquals(3, include.size());
        assertEquals(1, exclude.size());
        assertFalse(include.isEmpty());
        assertFalse(exclude.isEmpty());
    }

    // ------------------------------------------------------------------
    // Exception / error scenarios
    // ------------------------------------------------------------------

    @Test
    public void getIncludeThrowsNullPointerExceptionWhenCacheResolvesNothing() {
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        ValueSetComposeComponent component = new ValueSetComposeComponent();
        component.addInclude();
        ValueSetComposeComponentAccessorR5 localAccessor =
                new ValueSetComposeComponentAccessorR5(emptyCache, component);

        try {
            localAccessor.getInclude();
            fail("Expected a NullPointerException because an ImmutableList may not contain nulls");
        } catch (NullPointerException expected) {
            // expected: the cache did not deliver an accessor
        }
    }

    @Test
    public void getExcludeThrowsNullPointerExceptionWhenCacheResolvesNothing() {
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        ValueSetComposeComponent component = new ValueSetComposeComponent();
        component.addExclude();
        ValueSetComposeComponentAccessorR5 localAccessor =
                new ValueSetComposeComponentAccessorR5(emptyCache, component);

        try {
            localAccessor.getExclude();
            fail("Expected a NullPointerException because an ImmutableList may not contain nulls");
        } catch (NullPointerException expected) {
            // expected: the cache did not deliver an accessor
        }
    }

    @Test
    public void getIncludeStillWorksWhenCacheDeliversTheSameAccessorForAllComponents() {
        IAccessorCache sharedCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(sharedCache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(conceptSetAccessor);

        ValueSetComposeComponent component = new ValueSetComposeComponent();
        component.addInclude();
        component.addInclude();
        ValueSetComposeComponentAccessorR5 localAccessor =
                new ValueSetComposeComponentAccessorR5(sharedCache, component);

        ImmutableList<IConceptSetComponentAccessor> include = localAccessor.getInclude();

        assertEquals(2, include.size());
        assertSame(conceptSetAccessor, include.get(0));
        assertSame(conceptSetAccessor, include.get(1));
    }

    // ------------------------------------------------------------------
    // Object contract (equals / hashCode / toString)
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndHashCodeIsStable() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void equalsRejectsNullAndForeignObjects() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("value-set-compose-component"));
        assertFalse(accessor.equals(new ValueSetComposeComponent()));
    }

    @Test
    public void toStringIsAvailable() {
        assertNotNull(accessor.toString());
    }
}
