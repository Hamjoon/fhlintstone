package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;

/**
 * Unit tests for {@link ConceptSetComponentAccessorR4B}.
 *
 * <p>The wrapped {@link ConceptSetComponent} and the {@link IAccessorCache} are replaced by
 * collaborators, because the accessor is nothing else than a thin wrapper delegating to the
 * wrapped model object and to the cache.</p>
 */
public class ConceptSetComponentAccessorR4BTest {

    private static final String SYSTEM = "http://snomed.info/sct";

    /** Builds an (unchecked) list of "model objects" - the concrete HAPI element types are irrelevant. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> List<T> modelList(Object... models) {
        return (List<T>) (List<?>) Arrays.asList(models);
    }

    private static IAccessorCache cache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ConceptSetComponent component() {
        return Mockito.mock(ConceptSetComponent.class);
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptWithoutAnyConcept() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.getConcept()).thenReturn(modelList());

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertNotNull("the result must never be null", concepts);
        assertTrue("the result must be empty", concepts.isEmpty());
        assertThat(concepts, Matchers.<IConceptReferenceComponentAccessor>empty());
        Mockito.verify(component).getConcept();
        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    public void testGetConceptWrapsASingleConcept() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Object conceptModel = new Object();
        Mockito.when(component.getConcept()).thenReturn(modelList(conceptModel));

        IConceptReferenceComponentAccessor expected = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(conceptModel),
                Mockito.eq(IConceptReferenceComponentAccessor.class))).thenReturn(expected);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertEquals(1, concepts.size());
        assertSame(expected, concepts.get(0));
        Mockito.verify(cache).getAccessor(Mockito.same(conceptModel),
                Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    public void testGetConceptKeepsTheOrderOfTheWrappedComponent() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Object first = new Object();
        Object second = new Object();
        Object third = new Object();
        Mockito.when(component.getConcept()).thenReturn(modelList(first, second, third));

        IConceptReferenceComponentAccessor firstAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor thirdAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(first), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(third), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(thirdAccessor);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertEquals(3, concepts.size());
        assertSame(firstAccessor, concepts.get(0));
        assertSame(secondAccessor, concepts.get(1));
        assertSame(thirdAccessor, concepts.get(2));
        assertThat(concepts, Matchers.contains(firstAccessor, secondAccessor, thirdAccessor));
    }

    @Test
    public void testGetConceptReturnsAnImmutableList() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.getConcept()).thenReturn(modelList(new Object()));

        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(conceptAccessor);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        try {
            concepts.add(conceptAccessor);
            fail("the returned list must be immutable");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetConceptReadsTheWrappedComponentOnEveryCall() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.getConcept()).thenReturn(modelList());

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        assertTrue(accessor.getConcept().isEmpty());
        assertTrue(accessor.getConcept().isEmpty());

        Mockito.verify(component, Mockito.times(2)).getConcept();
    }

    // ------------------------------------------------------------------
    // getFilter()
    // ------------------------------------------------------------------

    @Test
    public void testGetFilterWithoutAnyFilter() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.getFilter()).thenReturn(modelList());

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertNotNull(filters);
        assertTrue(filters.isEmpty());
        assertThat(filters, Matchers.<IConceptSetFilterComponentAccessor>empty());
        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(),
                Mockito.eq(IConceptSetFilterComponentAccessor.class));
    }

    @Test
    public void testGetFilterWrapsEveryFilter() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Object firstFilter = new Object();
        Object secondFilter = new Object();
        Mockito.when(component.getFilter()).thenReturn(modelList(firstFilter, secondFilter));

        IConceptSetFilterComponentAccessor firstAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(firstFilter), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(secondFilter), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertEquals(2, filters.size());
        assertSame(firstAccessor, filters.get(0));
        assertSame(secondAccessor, filters.get(1));
        assertThat(filters, Matchers.contains(firstAccessor, secondAccessor));
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetWithoutAnyValueSet() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.getValueSet()).thenReturn(modelList());

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
        assertThat(valueSets, Matchers.<ICanonicalTypeAccessor>empty());
        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(),
                Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetValueSetWrapsEveryCanonical() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Object firstCanonical = new Object();
        Object secondCanonical = new Object();
        Mockito.when(component.getValueSet()).thenReturn(modelList(firstCanonical, secondCanonical));

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(firstCanonical), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(secondCanonical), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertEquals(2, valueSets.size());
        assertSame(firstAccessor, valueSets.get(0));
        assertSame(secondAccessor, valueSets.get(1));
        assertThat(valueSets, Matchers.contains(firstAccessor, secondAccessor));
    }

    // ------------------------------------------------------------------
    // All child lists together
    // ------------------------------------------------------------------

    @Test
    public void testAllChildListsAreMappedIndependently() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Object conceptModel = new Object();
        Object filterModel = new Object();
        Object firstCanonical = new Object();
        Object secondCanonical = new Object();
        Mockito.when(component.getConcept()).thenReturn(modelList(conceptModel));
        Mockito.when(component.getFilter()).thenReturn(modelList(filterModel));
        Mockito.when(component.getValueSet()).thenReturn(modelList(firstCanonical, secondCanonical));

        IConceptReferenceComponentAccessor conceptAccessor = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptSetFilterComponentAccessor filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        ICanonicalTypeAccessor canonicalAccessor1 = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor canonicalAccessor2 = Mockito.mock(ICanonicalTypeAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.same(conceptModel), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(conceptAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(filterModel), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenReturn(filterAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(firstCanonical), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(canonicalAccessor1);
        Mockito.when(cache.getAccessor(Mockito.same(secondCanonical), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(canonicalAccessor2);

        IConceptSetComponentAccessor accessor = new ConceptSetComponentAccessorR4B(cache, component);

        assertEquals(ImmutableList.of(conceptAccessor), accessor.getConcept());
        assertEquals(ImmutableList.of(filterAccessor), accessor.getFilter());
        assertEquals(ImmutableList.of(canonicalAccessor1, canonicalAccessor2), accessor.getValueSet());
        assertEquals(accessor.getConcept(), accessor.getConcept());
        assertEquals(accessor.getFilter(), accessor.getFilter());
        assertEquals(accessor.getValueSet(), accessor.getValueSet());
    }

    // ------------------------------------------------------------------
    // getSystem()
    // ------------------------------------------------------------------

    @Test
    public void testGetSystemWithSystem() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.hasSystem()).thenReturn(true);
        Mockito.when(component.getSystem()).thenReturn(SYSTEM);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        Optional<String> system = accessor.getSystem();

        assertNotNull(system);
        assertTrue(system.isPresent());
        assertEquals(Optional.of(SYSTEM), system);
        assertEquals(SYSTEM, system.get());
        Mockito.verify(component).hasSystem();
        Mockito.verify(component).getSystem();
    }

    @Test
    public void testGetSystemWithoutSystem() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.hasSystem()).thenReturn(false);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        Optional<String> system = accessor.getSystem();

        assertNotNull(system);
        assertFalse(system.isPresent());
        assertEquals(Optional.empty(), system);
        Mockito.verify(component).hasSystem();
        Mockito.verify(component, Mockito.never()).getSystem();
    }

    @Test(expected = IllegalStateException.class)
    public void testGetSystemFailsWhenSystemIsMissing() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.hasSystem()).thenReturn(false);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);

        accessor.getSystem().orElseThrow(() -> new IllegalStateException("no system present"));
    }

    // ------------------------------------------------------------------
    // Type hierarchy / general behaviour
    // ------------------------------------------------------------------

    @Test
    public void testImplementsExpectedTypes() {
        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(cache(), component());

        assertTrue(accessor instanceof ConceptSetComponentAccessorR4B);
        assertTrue(accessor instanceof IConceptSetComponentAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testEqualsAndHashCode() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        ConceptSetComponent otherComponent = component();

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(cache, component);
        ConceptSetComponentAccessorR4B other = new ConceptSetComponentAccessorR4B(cache, otherComponent);

        // reflexive
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());

        // never equal to null or foreign objects
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("a string"));
        assertFalse(accessor.equals(cache));

        // a wrapper is never equal to a wrapper around another component
        assertNotEquals(accessor, other);
        assertNotEquals(other, accessor);
    }

    @Test
    public void testUsableAsInterface() {
        IAccessorCache cache = cache();
        ConceptSetComponent component = component();
        Mockito.when(component.getConcept()).thenReturn(modelList());
        Mockito.when(component.getFilter()).thenReturn(modelList());
        Mockito.when(component.getValueSet()).thenReturn(modelList());
        Mockito.when(component.hasSystem()).thenReturn(true);
        Mockito.when(component.getSystem()).thenReturn(SYSTEM);

        IConceptSetComponentAccessor accessor = new ConceptSetComponentAccessorR4B(cache, component);

        assertTrue(accessor.getConcept().isEmpty());
        assertTrue(accessor.getFilter().isEmpty());
        assertTrue(accessor.getValueSet().isEmpty());
        assertEquals(Optional.of(SYSTEM), accessor.getSystem());
    }
}
