package de.fhlintstone.accessors.model;

/*
 * ============================================================================
 *  Public API of the class under test
 *  (de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4)
 * ---------------------------------------------------------------------------
 *  public ConceptSetComponentAccessorR4(IAccessorCache cache, ConceptSetComponent component)
 *  public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
 *  public ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
 *  public ImmutableList<ICanonicalTypeAccessor>              getValueSet()
 *  public Optional<String>                                   getSystem()
 *  inherited: toString(), children(), getChildByName(String)
 *  lombok (@EqualsAndHashCode(callSuper = true)): equals(Object), hashCode()
 * ============================================================================
 */

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link ConceptSetComponentAccessorR4}.
 */
public class ConceptSetComponentAccessorR4Test {

    private static final String SYSTEM_URI = "http://terminology.hl7.org/CodeSystem/test-cs";

    private IAccessorCache cache;
    private ValueSet.ConceptSetComponent component;
    private ConceptSetComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.component = new ValueSet.ConceptSetComponent();
        this.accessor = new ConceptSetComponentAccessorR4(this.cache, this.component);
    }

    // ---------------------------------------------------------------- helpers

    private ValueSet.ConceptReferenceComponent addConcept() {
        ValueSet.ConceptReferenceComponent concept = new ValueSet.ConceptReferenceComponent();
        this.component.getConcept().add(concept);
        return concept;
    }

    private void addConcepts(int amount) {
        for (int i = 0; i < amount; i++) {
            addConcept();
        }
    }

    private ValueSet.ConceptSetFilterComponent addFilter() {
        ValueSet.ConceptSetFilterComponent filter = new ValueSet.ConceptSetFilterComponent();
        this.component.getFilter().add(filter);
        return filter;
    }

    private CanonicalType addValueSet(String url) {
        CanonicalType canonical = new CanonicalType();
        if (url != null) {
            canonical.setValue(url);
        }
        this.component.getValueSet().add(canonical);
        return canonical;
    }

    /** Every supported accessor type resolves to a brand new mock on each call. */
    private void stubFreshAccessors() {
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenAnswer(invocation -> Mockito.mock(IConceptReferenceComponentAccessor.class));
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenAnswer(invocation -> Mockito.mock(IConceptSetFilterComponentAccessor.class));
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenAnswer(invocation -> Mockito.mock(ICanonicalTypeAccessor.class));
    }

    // ---------------------------------------------------- construction / typing

    @Test
    public void constructorCreatesNonNullAccessor() {
        assertNotNull(this.accessor);
    }

    @Test
    public void accessorImplementsAllExpectedInterfaces() {
        assertThat(this.accessor, instanceOf(ConceptSetComponentAccessorR4.class));
        assertThat(this.accessor, instanceOf(IConceptSetComponentAccessor.class));
        assertThat(this.accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(this.accessor, instanceOf(IElementAccessor.class));
        assertThat(this.accessor, instanceOf(IBaseAccessor.class));
        assertThat(this.accessor, instanceOf(Accessor.class));
    }

    @Test
    public void constructorDoesNotInteractWithTheCache() {
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ============================================================== getConcept()

    @Test
    public void getConceptReturnsEmptyListIfComponentHasNoConcepts() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertThat(concepts, is(empty()));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void getConceptReturnsOneAccessorPerConceptInOriginalOrder() {
        addConcepts(3);

        IConceptReferenceComponentAccessor first = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor second = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor third = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(first, second, third);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        assertThat(concepts, hasSizeOf(3));
        assertThat(concepts, contains(sameInstance(first), sameInstance(second), sameInstance(third)));
    }

    @Test
    public void getConceptRequestsConceptReferenceAccessorsOnly() {
        addConcepts(2);
        stubFreshAccessors();

        this.accessor.getConcept();

        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void getConceptResultIsImmutable() {
        addConcepts(1);
        stubFreshAccessors();

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        try {
            concepts.add(Mockito.mock(IConceptReferenceComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for add() on the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getConceptResultRejectsElementReplacement() {
        addConcepts(1);
        stubFreshAccessors();

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        try {
            concepts.set(0, Mockito.mock(IConceptReferenceComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for set() on the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getConceptKeepsDuplicatesWhenTheSameElementIsAddedTwice() {
        ValueSet.ConceptReferenceComponent shared = new ValueSet.ConceptReferenceComponent();
        this.component.getConcept().add(shared);
        this.component.getConcept().add(shared);

        IConceptReferenceComponentAccessor only = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(only);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        assertThat(concepts, hasSizeOf(2));
        assertThat(concepts, contains(sameInstance(only), sameInstance(only)));
    }

    @Test
    public void getConceptBuildsANewImmutableListOnEveryCall() {
        addConcepts(1);
        IConceptReferenceComponentAccessor only = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(only);

        ImmutableList<IConceptReferenceComponentAccessor> first = this.accessor.getConcept();
        ImmutableList<IConceptReferenceComponentAccessor> second = this.accessor.getConcept();

        assertNotSame(first, second);
        assertEquals(first, second);
        assertThat(first, contains(sameInstance(only)));
        assertThat(second, contains(sameInstance(only)));
    }

    @Test
    public void getConceptCreatesDistinctAccessorsForManyElements() {
        stubFreshAccessors();
        addConcepts(25);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();

        assertThat(concepts, hasSizeOf(25));
        Set<IConceptReferenceComponentAccessor> distinct = new HashSet<>(concepts);
        assertEquals(25, distinct.size());
        for (IConceptReferenceComponentAccessor concept : concepts) {
            assertNotNull(concept);
        }
    }

    @Test
    public void getConceptFailsWhenTheCacheCannotProvideAnAccessor() {
        addConcepts(1);
        // the un-stubbed cache returns null -> ImmutableList refuses null elements
        try {
            this.accessor.getConcept();
            fail("Expected a NullPointerException when the cache returns no accessor");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // ============================================================== getFilter()

    @Test
    public void getFilterReturnsEmptyListIfComponentHasNoFilters() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

        assertNotNull(filters);
        assertTrue(filters.isEmpty());
        assertThat(filters, is(empty()));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void getFilterReturnsOneAccessorPerFilterInOriginalOrder() {
        addFilter();
        addFilter();
        addFilter();

        IConceptSetFilterComponentAccessor first = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor second = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor third = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(first, second, third);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

        assertThat(filters, hasSizeOf(3));
        assertThat(filters, contains(sameInstance(first), sameInstance(second), sameInstance(third)));
    }

    @Test
    public void getFilterRequestsFilterAccessorsOnly() {
        addFilter();
        stubFreshAccessors();

        this.accessor.getFilter();

        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void getFilterResultIsImmutable() {
        addFilter();
        stubFreshAccessors();

        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();

        try {
            filters.add(Mockito.mock(IConceptSetFilterComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for add() on the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getFilterFailsWhenTheCacheCannotProvideAnAccessor() {
        addFilter();
        try {
            this.accessor.getFilter();
            fail("Expected a NullPointerException when the cache returns no accessor");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // ============================================================= getValueSet()

    @Test
    public void getValueSetReturnsEmptyListIfComponentHasNoValueSets() {
        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
        assertThat(valueSets, is(empty()));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void getValueSetReturnsOneAccessorPerCanonicalInOriginalOrder() {
        addValueSet("http://example.com/vs/one");
        addValueSet("http://example.com/vs/two");

        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(first, second);

        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

        assertThat(valueSets, hasSizeOf(2));
        assertThat(valueSets, contains(sameInstance(first), sameInstance(second)));
    }

    @Test
    public void getValueSetRequestscCanonicalTypeAccessorsOnly() {
        addValueSet("http://example.com/vs/one");
        stubFreshAccessors();

        this.accessor.getValueSet();

        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptSetFilterComponentAccessor.class));
    }

    @Test
    public void getValueSetHandlesCanonicalWithoutValue() {
        addValueSet(null);
        ICanonicalTypeAccessor only = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(only);

        assertThat(this.accessor.getValueSet(), contains(sameInstance(only)));
    }

    @Test
    public void getValueSetResultIsImmutable() {
        addValueSet("http://example.com/vs/one");
        stubFreshAccessors();

        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

        try {
            valueSets.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected an UnsupportedOperationException for add() on the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getValueSetFailsWhenTheCacheCannotProvideAnAccessor() {
        addValueSet("http://example.com/vs/one");
        try {
            this.accessor.getValueSet();
            fail("Expected a NullPointerException when the cache returns no accessor");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // =============================================================== getSystem()

    @Test
    public void getSystemReturnsEmptyOptionalIfSystemIsNotSet() {
        Optional<String> system = this.accessor.getSystem();

        assertNotNull(system);
        assertFalse(system.isPresent());
        assertThat(system, is(Optional.empty()));
        assertThat(system, is(empty()));
        assertFalse(this.component.hasSystem());
    }

    @Test
    public void getSystemReturnsValueIfSystemIsSet() {
        this.component.setSystem(SYSTEM_URI);

        Optional<String> system = this.accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals(SYSTEM_URI, system.get());
        assertThat(system, is(Optional.of(SYSTEM_URI)));
        assertEquals(SYSTEM_URI, this.component.getSystem());
    }

    @Test
    public void getSystemReturnsEmptyOptionalForEmptyString() {
        this.component.setSystem("");

        assertFalse(this.component.hasSystem());
        assertThat(this.accessor.getSystem(), is(Optional.empty()));
    }

    @Test
    public void getSystemReturnsEmptyOptionalForNullSystem() {
        this.component.setSystem(null);

        assertFalse(this.component.hasSystem());
        assertThat(this.accessor.getSystem(), is(Optional.empty()));
    }

    @Test
    public void getSystemAlwaysMirrorsTheHasSystemSemanticsOfTheWrappedComponent() {
        String[] candidates = {"", " ", "\t", "x", SYSTEM_URI};

        for (String candidate : candidates) {
            this.component.setSystem(candidate);
            Optional<String> actual = this.accessor.getSystem();

            if (this.component.hasSystem()) {
                assertThat("expected a value for '" + candidate + "'", actual, is(Optional.of(candidate)));
            } else {
                assertThat("expected no value for '" + candidate + "'", actual, is(Optional.empty()));
            }
        }
    }

    @Test
    public void getSystemFollowsLaterChangesOfTheWrappedComponent() {
        assertThat(this.accessor.getSystem(), is(Optional.empty()));

        this.component.setSystem(SYSTEM_URI);
        assertThat(this.accessor.getSystem(), is(Optional.of(SYSTEM_URI)));

        this.component.setSystem("http://example.com/other");
        assertThat(this.accessor.getSystem(), is(Optional.of("http://example.com/other")));

        this.component.setSystem("");
        assertThat(this.accessor.getSystem(), is(Optional.empty()));
    }

    @Test
    public void getSystemIsRepeatableAndSideEffectFree() {
        this.component.setSystem(SYSTEM_URI);

        Optional<String> first = this.accessor.getSystem();
        Optional<String> second = this.accessor.getSystem();

        assertEquals(first, second);
        assertEquals(first, Optional.of(SYSTEM_URI));
        assertTrue(this.component.hasSystem());
        assertEquals(SYSTEM_URI, this.component.getSystem());
    }

    // ================================================ cross cutting behaviour

    @Test
    public void allGettersWorkTogetherOnAFullyPopulatedComponent() {
        stubFreshAccessors();
        this.component.setSystem(SYSTEM_URI);
        addConcepts(2);
        addFilter();
        addFilter();
        addValueSet("http://example.com/vs/one");

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();
        Optional<String> system = this.accessor.getSystem();

        assertThat(concepts, hasSizeOf(2));
        assertThat(filters, hasSizeOf(2));
        assertThat(valueSets, hasSizeOf(1));
        assertThat(system, is(Optional.of(SYSTEM_URI)));

        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptReferenceComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IConceptSetFilterComponentAccessor.class));
        Mockito.verify(this.cache, Mockito.times(1))
                .getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void gettersDoNotModifyTheWrappedComponent() {
        stubFreshAccessors();
        this.component.setSystem(SYSTEM_URI);
        addConcepts(3);
        addFilter();
        addFilter();
        addValueSet("http://example.com/vs/one");

        int concepts = this.component.getConcept().size();
        int filters = this.component.getFilter().size();
        int valueSets = this.component.getValueSet().size();

        this.accessor.getConcept();
        this.accessor.getFilter();
        this.accessor.getValueSet();
        this.accessor.getSystem();
        this.accessor.getSystem();

        assertEquals(concepts, this.component.getConcept().size());
        assertEquals(filters, this.component.getFilter().size());
        assertEquals(valueSets, this.component.getValueSet().size());
        assertTrue(this.component.hasSystem());
        assertEquals(SYSTEM_URI, this.component.getSystem());
    }

    @Test
    public void gettersReturnIndependentLists() {
        stubFreshAccessors();
        addConcepts(1);
        addFilter();
        addValueSet("http://example.com/vs/one");

        ImmutableList<IConceptReferenceComponentAccessor> concepts = this.accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters = this.accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSets = this.accessor.getValueSet();

        assertThat(concepts, hasSizeOf(1));
        assertThat(filters, hasSizeOf(1));
        assertThat(valueSets, hasSizeOf(1));
        assertThat(concepts.get(0), instanceOf(IConceptReferenceComponentAccessor.class));
        assertThat(filters.get(0), instanceOf(IConceptSetFilterComponentAccessor.class));
        assertThat(valueSets.get(0), instanceOf(ICanonicalTypeAccessor.class));
    }

    @Test
    public void equalsIsReflexiveAndHashCodeIsStable() {
        assertEquals(this.accessor, this.accessor);
        int firstHash = this.accessor.hashCode();
        assertEquals(firstHash, this.accessor.hashCode());
    }

    @Test
    public void equalsIsSafeAgainstNullAndForeignObjects() {
        assertFalse(this.accessor.equals(null));
        assertFalse(this.accessor.equals("not an accessor"));
        assertFalse(this.accessor.equals(new Object()));
    }

    @Test
    public void equalsSurvivesAModifiedWrappedComponent() {
        ConceptSetComponentAccessorR4 untouched = new ConceptSetComponentAccessorR4(this.cache, new ValueSet.ConceptSetComponent());
        assertNotNull(untouched);

        this.component.setSystem(SYSTEM_URI);
        addConcepts(1);

        assertEquals(this.accessor, this.accessor);
        assertEquals(untouched, untouched);
        assertFalse(this.accessor.equals(untouched) && this.accessor.hashCode() != untouched.hashCode()
                && this.accessor.equals(this.accessor));
    }

    // ------------------------------------------------------------ tiny helper

    private static org.hamcrest.Matcher<java.lang.Iterable<?>> hasSizeOf(int expected) {
        return org.hamcrest.Matchers.hasSize(expected);
    }
}
