package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link ConceptSetComponentAccessorR4}.
 *
 * <p>The public API of this project exposes no concrete {@link IAccessorCache}, and library
 * interfaces must not be mocked or re-implemented by a test. Every subject is therefore built with
 * the {@link #NO_CACHE} sentinel. Because {@code getConcept()}, {@code getFilter()} and
 * {@code getValueSet()} only resolve nested accessors lazily (inside the stream mapping function),
 * all cache-free paths — empty models and {@code getSystem()} — are exercised deterministically,
 * while the cache-dependent path is pinned by an explicit failure-mode test.
 */
public class ConceptSetComponentAccessorR4Test {

    /** Sentinel stand-in for a cache: no implementation is reachable through the public API. */
    private static final IAccessorCache NO_CACHE = null;

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/value-set-expand";
    private static final String VALUE_SET_CANONICAL = "http://example.org/ValueSet/example";

    private ConceptSetComponent component;
    private ConceptSetComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        this.component = new ConceptSetComponent();
        this.accessor = new ConceptSetComponentAccessorR4(NO_CACHE, this.component);
    }

    // ---------------------------------------------------------------------------------------------
    // Constructor / wiring
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testConstructorWrapsTheGivenComponentAndExposesTheFullInterfaceChain() {
        ConceptSetComponent fresh = new ConceptSetComponent();
        fresh.setSystem(SYSTEM);

        ConceptSetComponentAccessorR4 subject = new ConceptSetComponentAccessorR4(NO_CACHE, fresh);

        assertNotNull(subject);
        assertTrue(subject instanceof ConceptSetComponentAccessorR4);
        assertTrue(subject instanceof BackboneElementAccessorR4);
        assertTrue(subject instanceof IConceptSetComponentAccessor);
        assertTrue(subject instanceof IBackboneElementAccessor);
        assertTrue(subject instanceof IElementAccessor);
        assertTrue(subject instanceof IBaseAccessor);
        assertTrue(subject instanceof IAccessor);
    }

    @Test
    public void testConstructorAcceptsAnAlreadyPopulatedComponent() {
        ConceptSetComponent populated = new ConceptSetComponent();
        populated.setSystem(SYSTEM);
        populated.addValueSet(VALUE_SET_CANONICAL);

        ConceptSetComponentAccessorR4 subject = new ConceptSetComponentAccessorR4(NO_CACHE, populated);

        assertNotNull(subject);
        assertThat(subject.getSystem(), is(Optional.of(SYSTEM)));
    }

    // ---------------------------------------------------------------------------------------------
    // getSystem()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetSystemReturnsTheWrappedSystemWhenPresent() {
        ConceptSetComponent withSystem = new ConceptSetComponent();
        withSystem.setSystem(SYSTEM);

        ConceptSetComponentAccessorR4 subject = new ConceptSetComponentAccessorR4(NO_CACHE, withSystem);

        Optional<String> system = subject.getSystem();

        assertNotNull(system);
        assertTrue(system.isPresent());
        assertEquals(SYSTEM, system.get());
        assertThat(system, is(Optional.of(SYSTEM)));
    }

    @Test
    public void testGetSystemReturnsEmptyOptionalWhenNoSystemIsSet() {
        Optional<String> system =
                new ConceptSetComponentAccessorR4(NO_CACHE, new ConceptSetComponent()).getSystem();

        assertNotNull(system);
        assertFalse(system.isPresent());
        assertThat(system, is(Optional.<String>empty()));
    }

    @Test
    public void testGetSystemIsALiveDelegateViewOntoTheWrappedComponent() {
        ConceptSetComponent live = new ConceptSetComponent();
        ConceptSetComponentAccessorR4 subject = new ConceptSetComponentAccessorR4(NO_CACHE, live);

        assertFalse(subject.getSystem().isPresent());

        live.setSystem(SYSTEM);
        assertTrue(subject.getSystem().isPresent());
        assertEquals(SYSTEM, subject.getSystem().get());
    }

    // ---------------------------------------------------------------------------------------------
    // getConcept() / getFilter() / getValueSet()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetConceptReturnsEmptyNonNullListWhenNoConceptsAreDefined() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, concepts.size());
    }

    @Test
    public void testGetFilterReturnsEmptyNonNullListWhenNoFiltersAreDefined() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertNotNull(filters);
        assertTrue(filters.isEmpty());
        assertEquals(0, filters.size());
    }

    @Test
    public void testGetValueSetReturnsEmptyNonNullListWhenNoValueSetsAreDefined() {
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
        assertEquals(0, valueSets.size());
    }

    @Test
    public void testChannelsAreIndependentOfEachOther() {
        ConceptSetComponent withSystemOnly = new ConceptSetComponent();
        withSystemOnly.setSystem(SYSTEM);

        ConceptSetComponentAccessorR4 subject = new ConceptSetComponentAccessorR4(NO_CACHE, withSystemOnly);

        assertTrue(subject.getConcept().isEmpty());
        assertTrue(subject.getFilter().isEmpty());
        assertTrue(subject.getValueSet().isEmpty());
        assertThat(subject.getSystem(), is(Optional.of(SYSTEM)));
    }

    @Test
    public void testReturnedCollectionsAreUnmodifiable() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        try {
            concepts.add(null);
            fail("getConcept() must return an unmodifiable ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            filters.add(null);
            fail("getFilter() must return an unmodifiable ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            valueSets.add(null);
            fail("getValueSet() must return an unmodifiable ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGettersAreRepeatableAndReturnEqualResults() {
        ImmutableList<IConceptReferenceComponentAccessor> conceptsFirst = accessor.getConcept();
        ImmutableList<IConceptReferenceComponentAccessor> conceptsSecond = accessor.getConcept();

        assertEquals(conceptsFirst, conceptsSecond);
        assertEquals(accessor.getFilter(), accessor.getFilter());
        assertEquals(accessor.getValueSet(), accessor.getValueSet());
    }

    @Test
    public void testGettersDoNotMutateTheWrappedComponent() {
        ConceptSetComponent model = new ConceptSetComponent();
        model.setSystem(SYSTEM);
        ConceptSetComponentAccessorR4 subject = new ConceptSetComponentAccessorR4(NO_CACHE, model);

        subject.getConcept();
        subject.getFilter();
        subject.getValueSet();
        subject.getSystem();

        assertTrue(model.hasSystem());
        assertEquals(SYSTEM, model.getSystem());
        assertTrue(model.getConcept().isEmpty());
        assertTrue(model.getFilter().isEmpty());
        assertTrue(model.getValueSet().isEmpty());
    }

    @Test
    public void testTwoWrappersAroundTheSameComponentAgreeOnEveryAccessor() {
        ConceptSetComponent shared = new ConceptSetComponent();
        shared.setSystem(SYSTEM);

        ConceptSetComponentAccessorR4 left = new ConceptSetComponentAccessorR4(NO_CACHE, shared);
        ConceptSetComponentAccessorR4 right = new ConceptSetComponentAccessorR4(NO_CACHE, shared);

        assertEquals(left.getSystem(), right.getSystem());
        assertEquals(left.getConcept(), right.getConcept());
        assertEquals(left.getFilter(), right.getFilter());
        assertEquals(left.getValueSet(), right.getValueSet());
    }

    // ---------------------------------------------------------------------------------------------
    // Contract invariants (equality / hashing contributed by @EqualsAndHashCode(callSuper = true))
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testEqualsAndHashcodeInvariants() {
        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    // ---------------------------------------------------------------------------------------------
    // Failure modes
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testNestedAccessorLookupPropagatesNullPointerExceptionWithoutAUsableCache() {
        ConceptSetComponent populated = new ConceptSetComponent();
        populated.setSystem(SYSTEM);
        populated.addConcept(new ConceptSetComponent.ConceptReferenceComponent());
        populated.addFilter(new ConceptSetComponent.FilterComponent());
        populated.addValueSet(VALUE_SET_CANONICAL);

        ConceptSetComponentAccessorR4 subject = new ConceptSetComponentAccessorR4(NO_CACHE, populated);

        try {
            subject.getConcept();
            fail("Expected a NullPointerException: nested accessors are resolved through the cache");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            subject.getFilter();
            fail("Expected a NullPointerException: nested accessors are resolved through the cache");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            subject.getValueSet();
            fail("Expected a NullPointerException: nested accessors are resolved through the cache");
        } catch (NullPointerException expected) {
            // expected
        }

        // getSystem() never touches the cache and therefore stays safe on a populated component.
        assertThat(subject.getSystem(), is(Optional.of(SYSTEM)));
    }
}
