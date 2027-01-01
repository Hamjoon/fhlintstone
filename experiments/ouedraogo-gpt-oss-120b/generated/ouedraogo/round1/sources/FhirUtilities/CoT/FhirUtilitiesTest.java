package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link FhirUtilities}.
 *
 * The suite covers:
 * <ul>
 *   <li>basic functional verification of each public method,</li>
 *   <li>edge‑case handling (empty collections, leading separators, null arguments, etc.),</li>
 *   <li>exception expectations where the contract does not define a graceful return value.</li>
 * </ul>
 *
 * All tests are written against the public API only and use real objects
 * (or Mockito mocks when a concrete implementation is not available) as
 * required by the task description.
 */
public class FhirUtilitiesTest {

    /* ----------------------------------------------------------------------
     * Helper – creates a mock {@link IConceptDefinitionComponentAccessor}
     * ---------------------------------------------------------------------- */
    private IConceptDefinitionComponentAccessor mockConcept(String name,
                                                            List<IConceptDefinitionComponentAccessor> children) {
        @SuppressWarnings("unchecked")
        IConceptDefinitionComponentAccessor mock = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        // Minimal stubbing – the methods used by FhirUtilities are getChildConcept()
        Mockito.when(mock.getChildConcept()).thenReturn(ImmutableList.copyOf(children));
        // The other accessor methods are not used by the code under test but are stubbed
        // to avoid accidental NPEs if future changes call them.
        Mockito.when(mock.getDisplay()).thenReturn(Optional.empty());
        Mockito.when(mock.getCode()).thenReturn(Optional.empty());
        Mockito.when(mock.getProperty()).thenReturn(ImmutableList.of());
        return mock;
    }

    /* ----------------------------------------------------------------------
     * Tests for flattenConceptHierarchy(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void flattenConceptHierarchy_EmptyInput_ReturnsEmptyList() {
        List<IConceptDefinitionComponentAccessor> empty = Collections.emptyList();
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(empty);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void flattenConceptHierarchy_SingleNode_NoChildren() {
        IConceptDefinitionComponentAccessor leaf = mockConcept("leaf", Collections.emptyList());

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(Collections.singletonList(leaf));

        assertEquals(1, result.size());
        assertSame(leaf, result.get(0));
    }

    @Test
    public void flattenConceptHierarchy_Tree_BreadthFirstOrder() {
        // Build hierarchy:
        // root
        // ├─ child1
        // │   └─ grandChild
        // └─ child2
        IConceptDefinitionComponentAccessor grandChild = mockConcept("grandChild", Collections.emptyList());
        IConceptDefinitionComponentAccessor child1 = mockConcept("child1", Collections.singletonList(grandChild));
        IConceptDefinitionComponentAccessor child2 = mockConcept("child2", Collections.emptyList());
        IConceptDefinitionComponentAccessor root = mockConcept("root", List.of(child1, child2));

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(Collections.singletonList(root));

        // Expected BFS order: root, child1, child2, grandChild
        assertEquals(4, result.size());
        assertSame(root, result.get(0));
        assertSame(child1, result.get(1));
        assertSame(child2, result.get(2));
        assertSame(grandChild, result.get(3));
    }

    @Test(expected = NullPointerException.class)
    public void flattenConceptHierarchy_NullInput_ThrowsNPE() {
        FhirUtilities.flattenConceptHierarchy(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for getParentId(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void getParentId_NoSeparator_ReturnsEmpty() {
        Optional<String> parent = FhirUtilities.getParentId("Patient");
        assertFalse(parent.isPresent());
    }

    @Test
    public void getParentId_DotSeparator_ReturnsParent() {
        Optional<String> parent = FhirUtilities.getParentId("Patient.name");
        assertTrue(parent.isPresent());
        assertEquals("Patient", parent.get());
    }

    @Test
    public void getParentId_ColonSeparator_ReturnsParent() {
        Optional<String> parent = FhirUtilities.getParentId("Observation:component");
        assertTrue(parent.isPresent());
        assertEquals("Observation", parent.get());
    }

    @Test
    public void getParentId_MixedSeparators_ReturnsParentBeforeLastSeparator() {
        // The last separator is ':' (index > '.'), so parent is up to that colon.
        Optional<String> parent = FhirUtilities.getParentId("Observation.component:code");
        assertTrue(parent.isPresent());
        assertEquals("Observation.component", parent.get());
    }

    @Test
    public void getParentId_LeadingDot_ReturnsEmpty() {
        Optional<String> parent = FhirUtilities.getParentId(".child");
        assertFalse(parent.isPresent());
    }

    @Test
    public void getParentId_LeadingColon_ReturnsEmpty() {
        Optional<String> parent = FhirUtilities.getParentId(":child");
        assertFalse(parent.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void getParentId_NullInput_ThrowsNPE() {
        FhirUtilities.getParentId(null);
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks using Hamcrest matchers (optional but nice)
     * ---------------------------------------------------------------------- */

    @Test
    public void getParentId_HamcrestMatcherExample() {
        assertThat(FhirUtilities.getParentId("Encounter.location.period:start"),
                is(Optional.of("Encounter.location.period")));
    }

    @Test
    public void flattenConceptHierarchy_HamcrestSizeCheck() {
        IConceptDefinitionComponentAccessor leaf = mockConcept("leaf", Collections.emptyList());
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(Collections.singletonList(leaf));

        assertThat(result, hasSize(1));
    }
}
