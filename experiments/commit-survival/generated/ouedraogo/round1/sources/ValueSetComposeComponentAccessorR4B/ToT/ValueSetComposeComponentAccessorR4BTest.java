package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4B}.
 *
 * <p>The class under test is always created through its public constructor and wraps a real
 * {@link ValueSet.ValueSetComposeComponent}. The only mocked collaborator is {@link IAccessorCache},
 * because the public API offers no implementation of it.</p>
 */
public class ValueSetComposeComponentAccessorR4BTest {

    private static final String SYSTEM_A = "http://terminology.hl7.org/CodeSystem/compose-a";
    private static final String SYSTEM_B = "http://snomed.info/sct";

    private IAccessorCache cache;
    private ValueSet.ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        composeComponent = new ValueSet.ValueSetComposeComponent();
        accessor = new ValueSetComposeComponentAccessorR4B(cache, composeComponent);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates a distinguishable concept set component (different systems keep the model objects
     * unequal, so Mockito argument matching stays unambiguous).
     */
    private ValueSet.ConceptSetComponent newConceptSetComponent(String system) {
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem(system);
        return component;
    }

    /**
     * Stubs the cache so that exactly the given component resolves to a fresh concept set accessor.
     */
    private IConceptSetComponentAccessor stubAccessorFor(ValueSet.ConceptSetComponent component) {
        IConceptSetComponentAccessor conceptAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(component, IConceptSetComponentAccessor.class)).thenReturn(conceptAccessor);
        return conceptAccessor;
    }

    /**
     * Stubs the cache generically: every concept set component resolves to the same accessor.
     */
    private IConceptSetComponentAccessor stubAnyConceptSetAccessor() {
        IConceptSetComponentAccessor conceptAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(conceptAccessor);
        return conceptAccessor;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWiresTheAccessorIntoTheWholeChain() {
        assertNotNull(accessor);

        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR4B.class));
        assertThat(accessor, instanceOf(IValueSetComposeComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
        assertThat(accessor, instanceOf(ElementAccessorR4B.class));
        assertThat(accessor, instanceOf(BaseAccessorR4B.class));
        assertThat(accessor, instanceOf(Accessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
    }

    @Test
    public void equalityIsDerivedFromCacheAndWrappedComponent() {
        ValueSetComposeComponentAccessorR4B twin = new ValueSetComposeComponentAccessorR4B(cache, composeComponent);

        assertEquals(accessor, twin);
        assertEquals(twin, accessor);
        assertEquals(accessor.hashCode(), twin.hashCode());
        assertEquals(accessor, accessor);

        IAccessorCache otherCache = Mockito.mock(IAccessorCache.class);
        ValueSet.ValueSetComposeComponent otherComponent = new ValueSet.ValueSetComposeComponent();
        otherComponent.addInclude(newConceptSetComponent(SYSTEM_B));
        ValueSetComposeComponentAccessorR4B different =
                new ValueSetComposeComponentAccessorR4B(otherCache, otherComponent);

        assertNotEquals(accessor, different);
        assertNotEquals(different, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not an accessor");
    }

    // ------------------------------------------------------------------
    // getInclude() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void getIncludeMapsEachIncludeComponentToItsOwnAccessor() {
        ValueSet.ConceptSetComponent first = newConceptSetComponent(SYSTEM_A);
        ValueSet.ConceptSetComponent second = newConceptSetComponent(SYSTEM_B);
        composeComponent.addInclude(first);
        composeComponent.addInclude(second);

        IConceptSetComponentAccessor firstAccessor = stubAccessorFor(first);
        IConceptSetComponentAccessor secondAccessor = stubAccessorFor(second);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, notNullValue());
        assertThat(includes, hasSize(2));
        assertThat(includes, contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));
    }

    @Test
    public void getIncludeReturnsOneEntryPerIncludeComponentPreservingOrder() {
        IConceptSetComponentAccessor resolved = stubAnyConceptSetAccessor();

        composeComponent.addInclude(newConceptSetComponent(SYSTEM_A));
        composeComponent.addInclude(newConceptSetComponent(SYSTEM_B));
        composeComponent.addInclude(newConceptSetComponent(SYSTEM_A + "-third"));

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, hasSize(3));
        assertThat(includes, contains(sameInstance(resolved), sameInstance(resolved), sameInstance(resolved)));
    }

    // ------------------------------------------------------------------
    // getInclude() - edge cases
    // ------------------------------------------------------------------

    @Test
    public void getIncludeOnAnEmptyComponentYieldsAnEmptyImmutableListAndNeverTouchesTheCache() {
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, notNullValue());
        assertThat(includes, is(empty()));
        assertThat(includes, instanceOf(ImmutableList.class));

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getIncludeReadsTheWrappedComponentLive() {
        IConceptSetComponentAccessor resolved = stubAnyConceptSetAccessor();

        assertThat(accessor.getInclude(), is(empty()));

        composeComponent.addInclude(newConceptSetComponent(SYSTEM_A));
        assertThat(accessor.getInclude(), hasSize(1));

        composeComponent.addInclude(newConceptSetComponent(SYSTEM_B));
        assertThat(accessor.getInclude(), hasSize(2));

        assertThat(resolved, notNullValue());
    }

    @Test
    public void getIncludeReturnsAnImmutableListWithoutModifyingTheWrappedModel() {
        composeComponent.addInclude(newConceptSetComponent(SYSTEM_A));
        stubAnyConceptSetAccessor();

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, hasSize(1));
        try {
            includes.add(Mockito.mock(IConceptSetComponentAccessor.class));
            fail("Expected the returned include list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList rejects mutation
        }

        assertThat(composeComponent.getInclude(), hasSize(1));
    }

    // ------------------------------------------------------------------
    // getInclude() - error scenarios
    // ------------------------------------------------------------------

    @Test
    public void getIncludeFailsWhenTheCacheCannotResolveAnIncludeComponent() {
        composeComponent.addInclude(newConceptSetComponent(SYSTEM_A));
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(null);

        try {
            accessor.getInclude();
            fail("Expected a NullPointerException because an ImmutableList rejects null elements");
        } catch (NullPointerException expected) {
            // expected: ImmutableList.toImmutableList() rejects null accessors
        }
    }

    @Test
    public void getIncludePropagatesAFailureOfTheCacheUnchanged() {
        composeComponent.addInclude(newConceptSetComponent(SYSTEM_A));
        IllegalStateException cacheFailure = new IllegalStateException("cache is broken");
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenThrow(cacheFailure);

        try {
            accessor.getInclude();
            fail("Expected the cache failure to be propagated");
        } catch (IllegalStateException expected) {
            assertSame(cacheFailure, expected);
        }
    }

    // ------------------------------------------------------------------
    // getExclude() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void getExcludeMapsEachExcludeComponentToItsOwnAccessor() {
        ValueSet.ConceptSetComponent first = newConceptSetComponent(SYSTEM_A);
        ValueSet.ConceptSetComponent second = newConceptSetComponent(SYSTEM_B);
        composeComponent.addExclude(first);
        composeComponent.addExclude(second);

        IConceptSetComponentAccessor firstAccessor = stubAccessorFor(first);
        IConceptSetComponentAccessor secondAccessor = stubAccessorFor(second);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, notNullValue());
        assertThat(excludes, hasSize(2));
        assertThat(excludes, contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));
    }

    @Test
    public void getExcludeReturnsOneEntryPerExcludeComponentPreservingOrder() {
        IConceptSetComponentAccessor resolved = stubAnyConceptSetAccessor();

        composeComponent.addExclude(newConceptSetComponent(SYSTEM_A));
        composeComponent.addExclude(newConceptSetComponent(SYSTEM_B));
        composeComponent.addExclude(newConceptSetComponent(SYSTEM_A + "-third"));

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, hasSize(3));
        assertThat(excludes, contains(sameInstance(resolved), sameInstance(resolved), sameInstance(resolved)));
    }

    // ------------------------------------------------------------------
    // getExclude() - edge cases
    // ------------------------------------------------------------------

    @Test
    public void getExcludeOnAnEmptyComponentYieldsAnEmptyImmutableListAndNeverTouchesTheCache() {
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, notNullValue());
        assertThat(excludes, is(empty()));
        assertThat(excludes, instanceOf(ImmutableList.class));

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getExcludeReadsTheWrappedComponentLive() {
        IConceptSetComponentAccessor resolved = stubAnyConceptSetAccessor();

        assertThat(accessor.getExclude(), is(empty()));

        composeComponent.addExclude(newConceptSetComponent(SYSTEM_A));
        assertThat(accessor.getExclude(), hasSize(1));

        composeComponent.addExclude(newConceptSetComponent(SYSTEM_B));
        assertThat(accessor.getExclude(), hasSize(2));

        assertThat(resolved, notNullValue());
    }

    @Test
    public void getExcludeReturnsAnImmutableListWithoutModifyingTheWrappedModel() {
        composeComponent.addExclude(newConceptSetComponent(SYSTEM_A));
        stubAnyConceptSetAccessor();

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, hasSize(1));
        try {
            excludes.add(Mockito.mock(IConceptSetComponentAccessor.class));
            fail("Expected the returned exclude list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList rejects mutation
        }

        assertThat(composeComponent.getExclude(), hasSize(1));
    }

    // ------------------------------------------------------------------
    // getExclude() - error scenarios
    // ------------------------------------------------------------------

    @Test
    public void getExcludeFailsWhenTheCacheCannotResolveAnExcludeComponent() {
        composeComponent.addExclude(newConceptSetComponent(SYSTEM_A));
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(null);

        try {
            accessor.getExclude();
            fail("Expected a NullPointerException because an ImmutableList rejects null elements");
        } catch (NullPointerException expected) {
            // expected: ImmutableList.toImmutableList() rejects null accessors
        }
    }

    @Test
    public void getExcludePropagatesAFailureOfTheCacheUnchanged() {
        composeComponent.addExclude(newConceptSetComponent(SYSTEM_A));
        IllegalArgumentException cacheFailure = new IllegalArgumentException("unknown model object");
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenThrow(cacheFailure);

        try {
            accessor.getExclude();
            fail("Expected the cache failure to be propagated");
        } catch (IllegalArgumentException expected) {
            assertSame(cacheFailure, expected);
        }
    }

    // ------------------------------------------------------------------
    // interaction between both methods
    // ------------------------------------------------------------------

    @Test
    public void includeAndExcludeAreResolvedIndependently() {
        ValueSet.ConceptSetComponent included = newConceptSetComponent(SYSTEM_A);
        ValueSet.ConceptSetComponent excluded = newConceptSetComponent(SYSTEM_B);
        composeComponent.addInclude(included);
        composeComponent.addExclude(excluded);

        IConceptSetComponentAccessor includedAccessor = stubAccessorFor(included);
        IConceptSetComponentAccessor excludedAccessor = stubAccessorFor(excluded);

        assertThat(accessor.getInclude(), contains(sameInstance(includedAccessor)));
        assertThat(accessor.getExclude(), contains(sameInstance(excludedAccessor)));

        // resolving the exclude side must not leak into the include side (and vice versa)
        assertThat(accessor.getInclude(), contains(sameInstance(includedAccessor)));
        assertThat(accessor.getExclude(), contains(sameInstance(excludedAccessor)));
        assertThat(accessor.getInclude(), hasSize(1));
        assertThat(accessor.getExclude(), hasSize(1));
    }
}
