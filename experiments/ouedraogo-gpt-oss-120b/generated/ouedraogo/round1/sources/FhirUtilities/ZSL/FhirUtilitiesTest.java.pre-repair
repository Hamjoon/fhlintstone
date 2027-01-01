package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link FhirUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>flattenConceptHierarchy – empty input, single‑level hierarchy and multi‑level (breadth‑first) hierarchy.</li>
 *   <li>getParentId – typical dot notation, slice notation, mixed notation, no‑parent cases and edge cases.</li>
 * </ul>
 */
public class FhirUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods for creating mock concept objects                        */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a mock {@link IConceptDefinitionComponentAccessor} with the supplied
     * child list. All other methods return empty {@link Optional}s or empty property
     * lists – they are irrelevant for the flattening algorithm.
     */
    private static IConceptDefinitionComponentAccessor mockConcept(List<IConceptDefinitionComponentAccessor> children) {
        @SuppressWarnings("unchecked")
        IConceptDefinitionComponentAccessor mock = (IConceptDefinitionComponentAccessor) Mockito.mock(IConceptDefinitionComponentAccessor.class);
        // Child concepts
        Mockito.when(mock.getChildConcept()).thenReturn(ImmutableList.copyOf(children));
        // Unused methods – return empty values to keep the mock simple
        Mockito.when(mock.getDisplay()).thenReturn(Optional.empty());
        Mockito.when(mock.getCode()).thenReturn(Optional.empty());
        Mockito.when(mock.getProperty()).thenReturn(ImmutableList.of());
        return mock;
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for flattenConceptHierarchy                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void flattenConceptHierarchy_emptyInput_returnsEmptyList() {
        List<IConceptDefinitionComponentAccessor> empty = List.of();
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(empty);
        assertThat(result, is(empty()));
    }

    @Test
    public void flattenConceptHierarchy_singleLevel_returnsSameElementsInOrder() {
        // Build three independent leaf concepts
        IConceptDefinitionComponentAccessor leaf1 = mockConcept(List.of());
        IConceptDefinitionComponentAccessor leaf2 = mockConcept(List.of());
        IConceptDefinitionComponentAccessor leaf3 = mockConcept(List.of());

        List<IConceptDefinitionComponentAccessor> input = List.of(leaf1, leaf2, leaf3);
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(input);

        // The result must contain exactly the same three objects in the original order
        assertThat(result, contains(leaf1, leaf2, leaf3));
    }

    @Test
    public void flattenConceptHierarchy_multiLevel_performsBreadthFirstTraversal() {
        /*
         * Construct the following hierarchy (breadth‑first order expected):
         *
         * rootA
         *   ├─ childA1
         *   │    └─ grandChildA1a
         *   └─ childA2
         *
         * rootB
         *   └─ childB1
         *
         * Expected order: rootA, rootB, childA1, childA2, childB1, grandChildA1a
         */
        IConceptDefinitionComponentAccessor grandChildA1a = mockConcept(List.of());
        IConceptDefinitionComponentAccessor childA1 = mockConcept(List.of(grandChildA1a));
        IConceptDefinitionComponentAccessor childA2 = mockConcept(List.of());
        IConceptDefinitionComponentAccessor rootA = mockConcept(List.of(childA1, childA2));

        IConceptDefinitionComponentAccessor childB1 = mockConcept(List.of());
        IConceptDefinitionComponentAccessor rootB = mockConcept(List.of(childB1));

        List<IConceptDefinitionComponentAccessor> input = List.of(rootA, rootB);
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(input);

        // Verify the breadth‑first order
        assertThat(result, contains(rootA, rootB, childA1, childA2, childB1, grandChildA1a));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for getParentId                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getParentId_simpleDotNotation_returnsParent() {
        Optional<String> parent = FhirUtilities.getParentId("Patient.name");
        assertTrue(parent.isPresent());
        assertEquals("Patient", parent.get());
    }

    @Test
    public void getParentId_sliceNotation_returnsParentBeforeSlice() {
        Optional<String> parent = FhirUtilities.getParentId("Observation.component:code");
        assertTrue(parent.isPresent());
        assertEquals("Observation.component", parent.get());
    }

    @Test
    public void getParentId_mixedNotation_returnsCorrectParent() {
        // The last separator (either '.' or ':') determines the cut point.
        Optional<String> parent = FhirUtilities.getParentId("Encounter.participant:actor.id");
        assertTrue(parent.isPresent());
        // The last separator is the dot before "id"
        assertEquals("Encounter.participant:actor", parent.get());
    }

    @Test
    public void getParentId_noSeparator_returnsEmpty() {
        Optional<String> parent = FhirUtilities.getParentId("Patient");
        assertTrue(parent.isEmpty());
    }

    @Test
    public void getParentId_leadingSeparator_returnsEmpty() {
        // ".leading" -> lastIndexOf('.') == 0, which triggers empty result
        Optional<String> parent = FhirUtilities.getParentId(".leading");
        assertTrue(parent.isEmpty());
    }

    @Test
    public void getParentId_multipleSeparators_returnsLastParentSegment() {
        Optional<String> parent = FhirUtilities.getParentId("a.b.c.d");
        assertTrue(parent.isPresent());
        assertEquals("a.b.c", parent.get());
    }

    @Test
    public void getParentId_nullInput_throwsNullPointerException() {
        // The method does not guard against null; a NPE is the expected behaviour.
        assertThrows(NullPointerException.class, () -> FhirUtilities.getParentId(null));
    }
}
