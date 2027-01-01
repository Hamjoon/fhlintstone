/*
 * Unit tests for ValueSetComposeComponentAccessorR4B.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
 * Test suite covering {@link ValueSetComposeComponentAccessorR4B}.
 */
public class ValueSetComposeComponentAccessorR4BTest {

    private static final int MANY_ENTRIES = 100;

    private IAccessorCache cache;
    private ValueSet.ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR4B underTest;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        composeComponent = new ValueSet.ValueSetComposeComponent();
        underTest = new ValueSetComposeComponentAccessorR4B(cache, composeComponent);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ValueSet.ConceptSetComponent addInclude() {
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        composeComponent.addInclude(include);
        return include;
    }

    private ValueSet.ConceptSetComponent addExclude() {
        ValueSet.ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        composeComponent.addExclude(exclude);
        return exclude;
    }

    /**
     * Stubs the cache so that the given model object is resolved to a fresh
     * {@link IConceptSetComponentAccessor} mock.
     */
    private IConceptSetComponentAccessor stubAccessorFor(ValueSet.ConceptSetComponent component) {
        IConceptSetComponentAccessor conceptSetAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(component), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(conceptSetAccessor);
        return conceptSetAccessor;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForGivenComposeComponent() {
        ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();
        ValueSetComposeComponentAccessorR4B accessor = new ValueSetComposeComponentAccessorR4B(cache, component);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4B);
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);

        // the component handed to the constructor is the one being wrapped
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        component.addInclude(include);
        IConceptSetComponentAccessor mapped = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(include), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(mapped);

        assertThat(accessor.getInclude(), Matchers.contains(mapped));
    }

    @Test
    public void testConstructorWithNullComposeComponentFailsLoudly() {
        try {
            ValueSetComposeComponentAccessorR4B accessor = new ValueSetComposeComponentAccessorR4B(cache, null);
            // if construction accepted null, every read operation has to blow up
            accessor.getInclude();
            fail("A null compose component must not be handled silently");
        } catch (RuntimeException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // getInclude()
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeReturnsEmptyListWhenNoIncludesExist() {
        ImmutableList<IConceptSetComponentAccessor> result = underTest.getInclude();

        assertNotNull(result);
        assertThat(result, Matchers.empty());
        assertThat(result, Matchers.hasSize(0));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetIncludeMapsEveryIncludeToItsOwnAccessor() {
        ValueSet.ConceptSetComponent first = addInclude();
        ValueSet.ConceptSetComponent second = addInclude();

        IConceptSetComponentAccessor firstAccessor = stubAccessorFor(first);
        IConceptSetComponentAccessor secondAccessor = stubAccessorFor(second);

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getInclude();

        assertThat(result, Matchers.hasSize(2));
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
    }

    @Test
    public void testGetIncludePreservesInsertionOrder() {
        ValueSet.ConceptSetComponent first = addInclude();
        ValueSet.ConceptSetComponent second = addInclude();
        ValueSet.ConceptSetComponent third = addInclude();

        IConceptSetComponentAccessor firstAccessor = stubAccessorFor(first);
        IConceptSetComponentAccessor secondAccessor = stubAccessorFor(second);
        IConceptSetComponentAccessor thirdAccessor = stubAccessorFor(third);

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getInclude();

        assertThat(result, Matchers.contains(firstAccessor, secondAccessor, thirdAccessor));
    }

    @Test
    public void testGetIncludeAsksTheCacheForEveryIncludeExactlyOnce() {
        addInclude();
        addInclude();
        addInclude();

        underTest.getInclude();

        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeReturnsImmutableList() {
        ValueSet.ConceptSetComponent include = addInclude();
        IConceptSetComponentAccessor mapped = stubAccessorFor(include);

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getInclude();

        assertTrue(result instanceof ImmutableList);
        try {
            result.add(mapped);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertThat(result, Matchers.hasSize(1));
    }

    @Test
    public void testGetIncludeDoesNotModifyTheWrappedComposeComponent() {
        addInclude();
        addInclude();
        int includesBefore = composeComponent.getInclude().size();
        int excludesBefore = composeComponent.getExclude().size();

        underTest.getInclude();
        underTest.getExclude();

        assertEquals(includesBefore, composeComponent.getInclude().size());
        assertEquals(excludesBefore, composeComponent.getExclude().size());
    }

    @Test
    public void testGetIncludeResultIsASnapshotNotALiveView() {
        ValueSet.ConceptSetComponent firstInclude = addInclude();
        stubAccessorFor(firstInclude);

        ImmutableList<IConceptSetComponentAccessor> firstResult = underTest.getInclude();
        assertThat(firstResult, Matchers.hasSize(1));

        ValueSet.ConceptSetComponent secondInclude = addInclude();
        stubAccessorFor(secondInclude);

        // the previously returned list must stay untouched
        assertThat(firstResult, Matchers.hasSize(1));
        assertThat(composeComponent.getInclude(), Matchers.hasSize(2));
        assertThat(underTest.getInclude(), Matchers.hasSize(2));
    }

    @Test
    public void testRepeatedCallsToGetIncludeReturnConsistentResults() {
        ValueSet.ConceptSetComponent include = addInclude();
        IConceptSetComponentAccessor mapped = stubAccessorFor(include);

        ImmutableList<IConceptSetComponentAccessor> first = underTest.getInclude();
        ImmutableList<IConceptSetComponentAccessor> second = underTest.getInclude();

        assertThat(first, Matchers.equalTo(second));
        assertNotSame(first, second);
        assertThat(second, Matchers.contains(mapped));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.same(include), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeKeepsDuplicateEntriesOfTheSameComponent() {
        ValueSet.ConceptSetComponent duplicated = addInclude();
        composeComponent.addInclude(duplicated);

        IConceptSetComponentAccessor mapped = stubAccessorFor(duplicated);

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getInclude();

        assertThat(result, Matchers.contains(mapped, mapped));
        assertThat(result, Matchers.hasSize(2));
    }

    @Test
    public void testGetIncludeKeepsDuplicateAccessorsReturnedByTheCache() {
        addInclude();
        addInclude();

        IConceptSetComponentAccessor shared = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(shared);

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getInclude();

        assertThat(result, Matchers.contains(shared, shared));
        assertThat(result, Matchers.hasSize(2));
    }

    @Test
    public void testGetIncludeHandlesManyIncludesInCorrectOrder() {
        List<ValueSet.ConceptSetComponent> includes = new ArrayList<>();
        for (int i = 0; i < MANY_ENTRIES; i++) {
            includes.add(addInclude());
        }

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenAnswer(invocation -> Mockito.mock(IConceptSetComponentAccessor.class));

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getInclude();

        assertThat(result, Matchers.hasSize(MANY_ENTRIES));
        Set<IConceptSetComponentAccessor> unique = new HashSet<>(result);
        assertEquals(MANY_ENTRIES, unique.size());
        for (IConceptSetComponentAccessor entry : result) {
            assertNotNull(entry);
        }
        Mockito.verify(cache, Mockito.times(MANY_ENTRIES))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
        assertEquals(MANY_ENTRIES, includes.size());
    }

    @Test
    public void testGetIncludePropagatesNullReturnedByTheCache() {
        ValueSet.ConceptSetComponent include = addInclude();
        Mockito.when(cache.getAccessor(Mockito.same(include), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(null);

        try {
            underTest.getInclude();
            fail("Expected a NullPointerException when the cache resolves to null");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // getExclude()
    // ------------------------------------------------------------------

    @Test
    public void testGetExcludeReturnsEmptyListWhenNoExcludesExist() {
        ImmutableList<IConceptSetComponentAccessor> result = underTest.getExclude();

        assertNotNull(result);
        assertThat(result, Matchers.empty());
        assertThat(result, Matchers.hasSize(0));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetExcludeMapsEveryExcludeToItsOwnAccessor() {
        ValueSet.ConceptSetComponent first = addExclude();
        ValueSet.ConceptSetComponent second = addExclude();

        IConceptSetComponentAccessor firstAccessor = stubAccessorFor(first);
        IConceptSetComponentAccessor secondAccessor = stubAccessorFor(second);

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getExclude();

        assertThat(result, Matchers.hasSize(2));
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
    }

    @Test
    public void testGetExcludeAsksTheCacheForEveryExcludeExactlyOnce() {
        addExclude();
        addExclude();

        underTest.getExclude();

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeReturnsImmutableList() {
        ValueSet.ConceptSetComponent exclude = addExclude();
        IConceptSetComponentAccessor mapped = stubAccessorFor(exclude);

        ImmutableList<IConceptSetComponentAccessor> result = underTest.getExclude();

        assertTrue(result instanceof ImmutableList);
        try {
            result.remove(mapped);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertThat(result, Matchers.hasSize(1));
    }

    @Test
    public void testGetExcludePropagatesNullReturnedByTheCache() {
        ValueSet.ConceptSetComponent exclude = addExclude();
        Mockito.when(cache.getAccessor(Mockito.same(exclude), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(null);

        try {
            underTest.getExclude();
            fail("Expected a NullPointerException when the cache resolves to null");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // interaction of include / exclude
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeAndGetExcludeAreEvaluatedIndependently() {
        ValueSet.ConceptSetComponent included = addInclude();
        ValueSet.ConceptSetComponent excluded = addExclude();

        IConceptSetComponentAccessor includedAccessor = stubAccessorFor(included);
        IConceptSetComponentAccessor excludedAccessor = stubAccessorFor(excluded);

        ImmutableList<IConceptSetComponentAccessor> includes = underTest.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = underTest.getExclude();

        assertThat(includes, Matchers.contains(includedAccessor));
        assertThat(excludes, Matchers.contains(excludedAccessor));
        assertFalse(includes.contains(excludedAccessor));
        assertFalse(excludes.contains(includedAccessor));
    }

    @Test
    public void testTwoAccessorsSharingTheSameCacheDoNotInfluenceEachOther() {
        ValueSet.ValueSetComposeComponent otherComponent = new ValueSet.ValueSetComposeComponent();
        ValueSet.ConceptSetComponent ownInclude = addInclude();
        ValueSet.ConceptSetComponent otherInclude = new ValueSet.ConceptSetComponent();
        otherComponent.addInclude(otherInclude);

        ValueSetComposeComponentAccessorR4B other = new ValueSetComposeComponentAccessorR4B(cache, otherComponent);

        IConceptSetComponentAccessor ownMapped = stubAccessorFor(ownInclude);
        IConceptSetComponentAccessor otherMapped = stubAccessorFor(otherInclude);

        assertThat(underTest.getInclude(), Matchers.contains(ownMapped));
        assertThat(other.getInclude(), Matchers.contains(otherMapped));
        assertThat(other.getExclude(), Matchers.empty());
    }

    // ------------------------------------------------------------------
    // equals / hashCode / toString
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndTypeSafe() {
        assertEquals(underTest, underTest);
        assertNotEquals(underTest, null);
        assertNotEquals(underTest, "not an accessor");
        assertFalse(underTest.equals(new Object()));
    }

    @Test
    public void testHashCodeIsStable() {
        int firstHash = underTest.hashCode();
        int secondHash = underTest.hashCode();

        assertEquals(firstHash, secondHash);
    }

    @Test
    public void testAccessorsWrappingDifferentComponentsAreNotEqual() {
        ValueSet.ValueSetComposeComponent otherComponent = new ValueSet.ValueSetComposeComponent();
        otherComponent.addInclude(new ValueSet.ConceptSetComponent());
        ValueSetComposeComponentAccessorR4B other = new ValueSetComposeComponentAccessorR4B(cache, otherComponent);

        assertNotEquals(underTest, other);
        assertFalse(underTest.equals(other));
    }

    @Test
    public void testToStringProvidesADescription() {
        assertNotNull(underTest.toString());
    }
}
