package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4}.
 *
 * Everything under test is a real object: the accessor itself and the wrapped HAPI R4 model
 * ({@link ValueSet.ValueSetComposeComponent} / {@link ValueSet.ConceptSetComponent}).
 * Only the two collaborators that have no concrete implementation exposed by the library
 * ({@link IAccessorCache} and {@link IConceptSetComponentAccessor}) are replaced by doubles.
 */
public class ValueSetComposeComponentAccessorR4Test {

    private static final String LOOKUP_TYPE_MESSAGE = "expected lookup for IConceptSetComponentAccessor";

    private IAccessorCache cache;
    private ValueSet.ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        composeComponent = new ValueSet.ValueSetComposeComponent();
        accessor = new ValueSetComposeComponentAccessorR4(cache, composeComponent);
    }

    /** Builds a real FHIR concept-set component with a distinguishable system. */
    private static ValueSet.ConceptSetComponent concept(String system) {
        return new ValueSet.ConceptSetComponent().setSystem(system);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsComponentAndImplementsFullInterfaceHierarchy() {
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR4.class));
        assertThat(accessor, instanceOf(IValueSetComposeComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(BackboneElementAccessorR4.class));
        assertThat((IAccessor) accessor, instanceOf(IAccessor.class));

        // the contract is fully usable through the interface type
        IValueSetComposeComponentAccessor asInterface = accessor;
        assertNotNull(asInterface.getInclude());
        assertNotNull(asInterface.getExclude());
        assertTrue(asInterface.getInclude().isEmpty());
        assertTrue(asInterface.getExclude().isEmpty());
    }

    @Test
    public void equalsAndHashCodeSatisfyBasicContract() {
        // reflexivity + stable hash code (guaranteed regardless of the superclass strategy)
        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());

        // clearly foreign objects
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "not an accessor");
    }

    // ------------------------------------------------------------------
    // getInclude()
    // ------------------------------------------------------------------

    @Test
    public void getIncludeWithoutComponentsReturnsEmptyImmutableList() {
        List<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertNotNull(includes);
        assertTrue("a fresh compose element has no includes", includes.isEmpty());
        assertThat(includes, hasSize(0));

        // no component -> no cache lookup at all
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getIncludeResultIsImmutable() {
        composeComponent.getInclude().add(concept("http://example.com/system-a"));
        IConceptSetComponentAccessor stub = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(stub);

        List<IConceptSetComponentAccessor> includes = accessor.getInclude();
        assertThat(includes, hasSize(1));

        try {
            includes.add(stub);
            fail("expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList cannot be modified
        }
    }

    @Test
    public void getIncludeMapsEveryComponentInDeclarationOrderThroughTheCache() {
        ValueSet.ConceptSetComponent first = concept("http://example.com/system-a");
        ValueSet.ConceptSetComponent second = concept("http://example.com/system-b");
        ValueSet.ConceptSetComponent third = concept("http://example.com/system-c");
        composeComponent.getInclude().add(first);
        composeComponent.getInclude().add(second);
        composeComponent.getInclude().add(third);

        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor thirdAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor, thirdAccessor);

        List<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, hasSize(3));
        assertThat(includes.get(0), sameInstance(firstAccessor));
        assertThat(includes.get(1), sameInstance(secondAccessor));
        assertThat(includes.get(2), sameInstance(thirdAccessor));

        // exactly one lookup per include, always asking for the concept-set accessor type
        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(third), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // getExclude()
    // ------------------------------------------------------------------

    @Test
    public void getExcludeWithoutComponentsReturnsEmptyImmutableList() {
        List<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertNotNull(excludes);
        assertTrue("a fresh compose element has no excludes", excludes.isEmpty());
        assertThat(excludes, hasSize(0));

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void getExcludeMapsEveryComponentInDeclarationOrderThroughTheCache() {
        ValueSet.ConceptSetComponent first = concept("http://snomed.info/sct");
        ValueSet.ConceptSetComponent second = concept("http://www.nlm.nih.gov/research/umls/rxnorm");
        composeComponent.getExclude().add(first);
        composeComponent.getExclude().add(second);

        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        List<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, hasSize(2));
        assertThat(excludes.get(0), sameInstance(firstAccessor));
        assertThat(excludes.get(1), sameInstance(secondAccessor));

        Mockito.verify(cache).getAccessor(Mockito.same(first), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(second), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // interaction between both accessors and the wrapped element
    // ------------------------------------------------------------------

    @Test
    public void includeAndExcludeAreResolvedIndependentlyAndLeaveTheWrappedComponentUntouched() {
        composeComponent.getInclude().add(concept("http://example.com/included"));
        composeComponent.getExclude().add(concept("http://example.com/excluded-1"));
        composeComponent.getExclude().add(concept("http://example.com/excluded-2"));

        IConceptSetComponentAccessor includeStub = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor excludeStub1 = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor excludeStub2 = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(includeStub, excludeStub1, excludeStub2);

        List<IConceptSetComponentAccessor> includes = accessor.getInclude();
        List<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(includes, hasSize(1));
        assertThat(excludes, hasSize(2));
        assertThat(includes.get(0), sameInstance(includeStub));
        assertThat(excludes.get(0), sameInstance(excludeStub1));
        assertThat(excludes.get(1), sameInstance(excludeStub2));

        // resolving is read-only: the wrapped FHIR element is untouched
        assertEquals(1, composeComponent.getInclude().size());
        assertEquals(2, composeComponent.getExclude().size());
    }

    @Test
    public void accessorsSeeLaterChangesOfTheWrappedComponent() {
        IConceptSetComponentAccessor lateStub = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(lateStub);

        assertTrue("nothing composed yet", accessor.getInclude().isEmpty());

        composeComponent.getInclude().add(concept("http://example.com/added-later"));

        List<IConceptSetComponentAccessor> includes = accessor.getInclude();
        assertThat(includes, hasSize(1));
        assertThat(includes.get(0), sameInstance(lateStub));
        assertTrue("excludes stay empty", accessor.getExclude().isEmpty());
    }

    @Test
    public void repeatedCallsResolveTheSameComponentsAgain() {
        composeComponent.getInclude().add(concept("http://example.com/system"));
        composeComponent.getExclude().add(concept("http://example.com/excluded"));

        IConceptSetComponentAccessor includeStub = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor excludeStub = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(includeStub, includeStub, excludeStub, excludeStub);

        List<IConceptSetComponentAccessor> firstIncludes = accessor.getInclude();
        List<IConceptSetComponentAccessor> secondIncludes = accessor.getInclude();
        List<IConceptSetComponentAccessor> firstExcludes = accessor.getExclude();
        List<IConceptSetComponentAccessor> secondExcludes = accessor.getExclude();

        assertThat(firstIncludes, hasSize(1));
        assertThat(secondIncludes, hasSize(1));
        assertThat(firstExcludes, hasSize(1));
        assertThat(secondExcludes, hasSize(1));
        assertThat(secondIncludes.get(0), sameInstance(includeStub));
        assertThat(secondExcludes.get(0), sameInstance(excludeStub));

        Mockito.verify(cache, Mockito.times(4))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void inactiveFlagDoesNotAffectHowComponentsAreResolved() {
        composeComponent.getInclude().add(concept("http://example.com/system"));
        composeComponent.setInactive(true);
        assertTrue(composeComponent.getInactive());

        IConceptSetComponentAccessor stub = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(stub);

        List<IConceptSetComponentAccessor> includes = accessor.getInclude();
        assertThat(includes, hasSize(1));
        assertThat(includes.get(0), sameInstance(stub));
        assertThat(accessor.getExclude(), hasSize(0));
    }

    // ------------------------------------------------------------------
    // error scenarios
    // ------------------------------------------------------------------

    @Test
    public void getIncludePropagatesCacheFailures() {
        composeComponent.getInclude().add(concept("http://example.com/system"));

        String message = "no accessor registered for " + LOOKUP_TYPE_MESSAGE;
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenThrow(new IllegalArgumentException(message));

        try {
            accessor.getInclude();
            fail("expected the cache failure to propagate out of getInclude()");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }
    }

    @Test
    public void getExcludePropagatesCacheFailures() {
        composeComponent.getExclude().add(concept("http://example.com/system"));

        String message = "cache unavailable";
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenThrow(new IllegalStateException(message));

        try {
            accessor.getExclude();
            fail("expected the cache failure to propagate out of getExclude()");
        } catch (IllegalStateException e) {
            assertEquals(message, e.getMessage());
        }
    }
}
