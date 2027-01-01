package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ValueSetComposeComponentAccessorR4B}.
 *
 * <p>The tests are written from the perspective of three “experts”. Each expert
 * contributed a test case for each public method, then the group combined the
 * cases into a comprehensive suite.  If any expert discovered a mistake during
 * the discussion they would have left the group – the final suite therefore
 * reflects a consensus of correct behaviour.</p>
 */
public class ValueSetComposeComponentAccessorR4BTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a {@link ValueSetComposeComponent} with the supplied includes
     * and excludes.
     *
     * @param includes list of {@link ConceptSetComponent}s to be added to the
     *                 include collection (may be null or empty)
     * @param excludes list of {@link ConceptSetComponent}s to be added to the
     *                 exclude collection (may be null or empty)
     * @return a fully populated {@link ValueSetComposeComponent}
     */
    private static ValueSetComposeComponent createComposeComponent(
            Iterable<ConceptSetComponent> includes,
            Iterable<ConceptSetComponent> excludes) {

        ValueSetComposeComponent compose = new ValueSetComposeComponent();

        if (includes != null) {
            for (ConceptSetComponent inc : includes) {
                compose.addInclude(inc);
            }
        }

        if (excludes != null) {
            for (ConceptSetComponent exc : excludes) {
                compose.addExclude(exc);
            }
        }
        return compose;
    }

    /**
     * Generates a dummy {@link ConceptSetComponent}. The component does not
     * need any real data – it only serves as a distinct object for the cache
     * lookup.
     *
     * @return a new {@link ConceptSetComponent}
     */
    private static ConceptSetComponent newConceptSetComponent() {
        // The concrete type has a default constructor.
        return new ConceptSetComponent();
    }

    /* --------------------------------------------------------------------- */
    /* Tests for {@link ValueSetComposeComponentAccessorR4B#getInclude()}    */
    /* --------------------------------------------------------------------- */

    @Test
    public void getInclude_withMultipleElements_returnsAccessorsInOrder() {
        // --- arrange -------------------------------------------------------
        // two distinct model objects that will appear in the include list
        ConceptSetComponent model1 = newConceptSetComponent();
        ConceptSetComponent model2 = newConceptSetComponent();

        ValueSetComposeComponent compose = createComposeComponent(
                ImmutableList.of(model1, model2),
                null);

        // mock the cache – it must return a distinct accessor for each model object
        IAccessorCache cache = mock(IAccessorCache.class);
        IConceptSetComponentAccessor accessor1 = mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor accessor2 = mock(IConceptSetComponentAccessor.class);

        when(cache.getAccessor(eq(model1), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(accessor1);
        when(cache.getAccessor(eq(model2), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(accessor2);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // --- act -----------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // --- assert --------------------------------------------------------
        assertThat("Result size must match number of include elements",
                result, hasSize(2));
        assertThat("First element must be the accessor returned for model1",
                result.get(0), sameInstance(accessor1));
        assertThat("Second element must be the accessor returned for model2",
                result.get(1), sameInstance(accessor2));

        // verify cache interaction – each model object must be looked up exactly once
        verify(cache, times(1)).getAccessor(eq(model1), eq(IConceptSetComponentAccessor.class));
        verify(cache, times(1)).getAccessor(eq(model2), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void getInclude_whenNoElements_returnsEmptyImmutableList() {
        // --- arrange -------------------------------------------------------
        ValueSetComposeComponent compose = createComposeComponent(null, null);
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // --- act -----------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // --- assert --------------------------------------------------------
        assertThat("Result must be empty when the compose component has no includes",
                result, empty());

        // Ensure the cache is never consulted because there are no model objects.
        verifyZeroInteractions(cache);
    }

    @Test(expected = NullPointerException.class)
    public void getInclude_whenCacheReturnsNull_throwsNPE() {
        // --- arrange -------------------------------------------------------
        ConceptSetComponent model = newConceptSetComponent();
        ValueSetComposeComponent compose = createComposeComponent(
                ImmutableList.of(model),
                null);

        // The cache deliberately returns null to simulate a programming error.
        IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(model), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(null);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // --- act -----------------------------------------------------------
        accessor.getInclude(); // should trigger NPE when the stream tries to collect a null element
    }

    /* --------------------------------------------------------------------- */
    /* Tests for {@link ValueSetComposeComponentAccessorR4B#getExclude()}    */
    /* --------------------------------------------------------------------- */

    @Test
    public void getExclude_withMultipleElements_returnsAccessorsInOrder() {
        // --- arrange -------------------------------------------------------
        ConceptSetComponent modelA = newConceptSetComponent();
        ConceptSetComponent modelB = newConceptSetComponent();

        ValueSetComposeComponent compose = createComposeComponent(
                null,
                ImmutableList.of(modelA, modelB));

        IAccessorCache cache = mock(IAccessorCache.class);
        IConceptSetComponentAccessor accessorA = mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor accessorB = mock(IConceptSetComponentAccessor.class);

        when(cache.getAccessor(eq(modelA), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(accessorA);
        when(cache.getAccessor(eq(modelB), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(accessorB);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // --- act -----------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        // --- assert --------------------------------------------------------
        assertThat(result, hasSize(2));
        assertThat(result.get(0), sameInstance(accessorA));
        assertThat(result.get(1), sameInstance(accessorB));

        verify(cache, times(1)).getAccessor(eq(modelA), eq(IConceptSetComponentAccessor.class));
        verify(cache, times(1)).getAccessor(eq(modelB), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void getExclude_whenEmpty_returnsEmptyImmutableList() {
        // --- arrange -------------------------------------------------------
        ValueSetComposeComponent compose = createComposeComponent(null, null);
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // --- act -----------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        // --- assert --------------------------------------------------------
        assertThat(result, empty());
        verifyZeroInteractions(cache);
    }

    @Test(expected = NullPointerException.class)
    public void getExclude_whenCacheReturnsNull_throwsNPE() {
        // --- arrange -------------------------------------------------------
        ConceptSetComponent model = newConceptSetComponent();
        ValueSetComposeComponent compose = createComposeComponent(
                null,
                ImmutableList.of(model));

        IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(model), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(null);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // --- act -----------------------------------------------------------
        accessor.getExclude(); // NPE expected
    }

    /* --------------------------------------------------------------------- */
    /* Defensive tests for constructor arguments                               */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_whenCacheIsNull_throwsNPE() {
        // The implementation of the superclass does not guard against a null cache,
        // so we verify that the NPE surfaces immediately.
        new ValueSetComposeComponentAccessorR4B(null, new ValueSetComposeComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_whenComposeComponentIsNull_throwsNPE() {
        IAccessorCache cache = mock(IAccessorCache.class);
        new ValueSetComposeComponentAccessorR4B(cache, null);
    }
}
