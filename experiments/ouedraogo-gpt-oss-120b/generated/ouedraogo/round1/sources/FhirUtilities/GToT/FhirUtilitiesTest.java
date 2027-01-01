/*
 * ---------------------------------------------------------------------------
 * JUnit‑4 test suite for de.fhlintstone.fhir.FhirUtilities
 *
 * The tests cover:
 *   1. All public static methods of FhirUtilities
 *   2. Normal (typical) use cases
 *   3. Edge‑case handling (empty collections, unusual identifiers, etc.)
 *   4. Expected exception scenarios (e.g. null arguments)
 *
 * The test file is completely self‑contained – a tiny concrete implementation
 * of IConceptDefinitionComponentAccessor (and the required IBackboneElementAccessor)
 * is provided so that no external mocking framework is needed.
 * ---------------------------------------------------------------------------
 */

package de.fhlintstone.fhir;

// ---------------------------------------------------------------------------
// Imports required for the tests
// ---------------------------------------------------------------------------
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

// ---------------------------------------------------------------------------
// Test class
// ---------------------------------------------------------------------------
public class FhirUtilitiesTest {

    // -----------------------------------------------------------------------
    // Helper concrete implementation of the accessor interfaces
    // -----------------------------------------------------------------------
    /**
     * Minimal stub that implements {@link IConceptDefinitionComponentAccessor}
     * and the super‑interface {@link IBackboneElementAccessor}.  Only the methods
     * required by {@code FhirUtilities.flattenConceptHierarchy} are implemented.
     */
    private static class TestConcept implements IConceptDefinitionComponentAccessor {

        private final ImmutableList<IConceptDefinitionComponentAccessor> children;

        TestConcept(List<IConceptDefinitionComponentAccessor> children) {
            // store children as an immutable list – this matches the real API contract
            this.children = ImmutableList.copyOf(children);
        }

        // --------------------------------------------------------------------
        // IConceptDefinitionComponentAccessor methods (stubbed)
        // --------------------------------------------------------------------
        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return children;
        }

        // --------------------------------------------------------------------
        // IBackboneElementAccessor methods – the real interface is unknown.
        // It is assumed to be a marker interface or to contain only default
        // methods; therefore no additional implementation is required here.
        // --------------------------------------------------------------------
    }

    // -----------------------------------------------------------------------
    // 1. Tests for flattenConceptHierarchy(...)
    // -----------------------------------------------------------------------

    /** Empty input list must yield an empty ImmutableList. */
    @Test
    public void flattenConceptHierarchy_EmptyInput_ReturnsEmpty() {
        List<IConceptDefinitionComponentAccessor> input = new ArrayList<>();
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(input);
        assertTrue("Result should be empty for empty input", result.isEmpty());
    }

    /** Single node without children should be returned as‑is. */
    @Test
    public void flattenConceptHierarchy_SingleNode_NoChildren() {
        TestConcept leaf = new TestConcept(List.of());
        List<IConceptDefinitionComponentAccessor> input = List.of(leaf);

        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(input);
        assertThat(result, contains(leaf));
    }

    /** A two‑level hierarchy must be flattened in breadth‑first order. */
    @Test
    public void flattenConceptHierarchy_TwoLevelHierarchy_BreadthFirstOrder() {
        // leaf node (no children)
        TestConcept leaf = new TestConcept(List.of());

        // child node that has the leaf as its child
        TestConcept child = new TestConcept(List.of(leaf));

        // root node that has the child as its child
        TestConcept root = new TestConcept(List.of(child));

        List<IConceptDefinitionComponentAccessor> input = List.of(root);

        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(input);

        // Expected BFS order: root → child → leaf
        assertThat(result, contains(root, child, leaf));
    }

    /** A forest (multiple root concepts) must be flattened preserving the order of roots. */
    @Test
    public void flattenConceptHierarchy_Forest_MultipleRootsPreserved() {
        TestConcept leaf1 = new TestConcept(List.of());
        TestConcept leaf2 = new TestConcept(List.of());

        TestConcept root1 = new TestConcept(List.of(leaf1));
        TestConcept root2 = new TestConcept(List.of(leaf2));

        List<IConceptDefinitionComponentAccessor> input = List.of(root1, root2);

        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(input);

        // Expected order: root1, leaf1, root2, leaf2
        assertThat(result, contains(root1, leaf1, root2, leaf2));
    }

    /** Passing a null list should result in a NullPointerException (as per Java
     *  standard library behaviour for null arguments). */
    @Test(expected = NullPointerException.class)
    public void flattenConceptHierarchy_NullInput_ThrowsNPE() {
        FhirUtilities.flattenConceptHierarchy(null);
    }

    // -----------------------------------------------------------------------
    // 2. Tests for getParentId(...)
    // -----------------------------------------------------------------------

    /** Typical dotted notation – parent is the substring before the last dot. */
    @Test
    public void getParentId_DottedNotation_ReturnsParent() {
        Optional<String> parent = FhirUtilities.getParentId("Patient.contact[0].name");
        assertTrue(parent.isPresent());
        assertEquals("Patient.contact[0]", parent.get());
    }

    /** Typical colon notation – parent is the substring before the last colon. */
    @Test
    public void getParentId_ColonNotation_ReturnsParent() {
        Optional<String> parent = FhirUtilities.getParentId("Observation:component:code");
        assertTrue(parent.isPresent());
        assertEquals("Observation:component", parent.get());
    }

    /** Mixed separators – the method must use the later separator (max index). */
    @Test
    public void getParentId_MixedSeparators_UsesLatestSeparator() {
        Optional<String> parent = FhirUtilities.getParentId("a.b:c.d");
        // last '.' is at index 5, last ':' at index 3 → max = 5 → parent = "a.b:c"
        assertTrue(parent.isPresent());
        assertEquals("a.b:c", parent.get());
    }

    /** Identifier without any separator has no parent – returns Optional.empty(). */
    @Test
    public void getParentId_NoSeparator_ReturnsEmpty() {
        Optional<String> parent = FhirUtilities.getParentId("simpleId");
        assertFalse(parent.isPresent());
    }

    /** Identifier that starts with a separator (e.g. ".child") – no parent. */
    @Test
    public void getParentId_LeadingSeparator_ReturnsEmpty() {
        Optional<String> parent = FhirUtilities.getParentId(".child");
        assertFalse(parent.isPresent());
    }

    /** Identifier that ends with a separator – parent is the part before it. */
    @Test
    public void getParentId_TrailingSeparator_ReturnsParent() {
        Optional<String> parent = FhirUtilities.getParentId("parent.");
        assertTrue(parent.isPresent());
        assertEquals("parent", parent.get());
    }

    /** Null argument must throw NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void getParentId_NullInput_ThrowsNPE() {
        FhirUtilities.getParentId(null);
    }

    /** Very long identifier with many separators – method should still return correct parent. */
    @Test
    public void getParentId_LongIdentifier_MultipleSeparators() {
        String id = "a.b.c.d:e.f:g.h";
        // last '.' at position 13, last ':' at position 9 → max = 13
        Optional<String> parent = FhirUtilities.getParentId(id);
        assertTrue(parent.isPresent());
        assertEquals("a.b.c.d:e.f:g", parent.get());
    }
}
