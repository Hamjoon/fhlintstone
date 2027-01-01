package de.fhlintstone.fhir;

import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FhirUtilitiesTest {

    /** -----------------------------------------------------------------------
     *  Helper concrete implementation of the accessor interfaces.
     *  The implementation is deliberately minimal – it only stores a code,
     *  a display value and a list of child concepts.  All other methods return
     *  empty optionals or empty lists because they are irrelevant for the
     *  behaviour under test.
     *  --------------------------------------------------------------------- */
    private static class TestConcept implements IConceptDefinitionComponentAccessor {

        private final Optional<String> code;
        private final Optional<String> display;
        private final ImmutableList<IConceptDefinitionComponentAccessor> children;

        TestConcept(String code, String display, List<IConceptDefinitionComponentAccessor> children) {
            this.code = Optional.ofNullable(code);
            this.display = Optional.ofNullable(display);
            this.children = ImmutableList.copyOf(children);
        }

        @Override
        public Optional<String> getCode() {
            return code;
        }

        @Override
        public Optional<String> getDisplay() {
            return display;
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.of(); // not needed for the tests
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return children;
        }

        // IBackboneElementAccessor does not declare any methods in the current version,
        // therefore no additional implementation is required.
    }

    /** -----------------------------------------------------------------------
     *  Tests for {@link FhirUtilities#flattenConceptHierarchy(List)}.
     *  --------------------------------------------------------------------- */

    @Test
    public void flattenConceptHierarchy_emptyInput_returnsEmptyList() {
        List<IConceptDefinitionComponentAccessor> empty = List.of();
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(empty);
        assertThat(result, is(empty()));
    }

    @Test
    public void flattenConceptHierarchy_singleNode_returnsThatNodeOnly() {
        IConceptDefinitionComponentAccessor leaf = new TestConcept("leaf", "Leaf", List.of());
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(List.of(leaf));
        assertThat(result, contains(leaf));
    }

    @Test
    public void flattenConceptHierarchy_multipleLevels_preservesBreadthFirstOrder() {
        // Build the following hierarchy (breadth‑first order expected):
        // root
        // ├─ childA
        // │   └─ grandChildA1
        // └─ childB
        IConceptDefinitionComponentAccessor grandChildA1 = new TestConcept("gA1", "Grand A1", List.of());
        IConceptDefinitionComponentAccessor childA = new TestConcept("cA", "Child A", List.of(grandChildA1));
        IConceptDefinitionComponentAccessor childB = new TestConcept("cB", "Child B", List.of());
        IConceptDefinitionComponentAccessor root = new TestConcept("root", "Root", List.of(childA, childB));

        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(List.of(root));

        // Expected BFS order: root, childA, childB, grandChildA1
        assertThat(result, contains(root, childA, childB, grandChildA1));
    }

    @Test
    public void flattenConceptHierarchy_multipleRoots_allRootsAndTheirDescendants() {
        IConceptDefinitionComponentAccessor leaf1 = new TestConcept("leaf1", "Leaf 1", List.of());
        IConceptDefinitionComponentAccessor leaf2 = new TestConcept("leaf2", "Leaf 2", List.of());
        IConceptDefinitionComponentAccessor root1 = new TestConcept("root1", "Root 1", List.of(leaf1));
        IConceptDefinitionComponentAccessor root2 = new TestConcept("root2", "Root 2", List.of(leaf2));

        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(List.of(root1, root2));

        // BFS across the two independent trees: root1, leaf1, root2, leaf2
        assertThat(result, contains(root1, leaf1, root2, leaf2));
    }

    /** -----------------------------------------------------------------------
     *  Tests for {@link FhirUtilities#getParentId(String)}.
     *  --------------------------------------------------------------------- */

    @Test
    public void getParentId_nullSeparator_returnsEmpty() {
        assertThat(FhirUtilities.getParentId("element"), is(Optional.empty()));
    }

    @Test
    public void getParentId_simpleDot_returnsParentBeforeDot() {
        Optional<String> parent = FhirUtilities.getParentId("parent.child");
        assertTrue(parent.isPresent());
        assertEquals("parent", parent.get());
    }

    @Test
    public void getParentId_simpleColon_returnsParentBeforeColon() {
        Optional<String> parent = FhirUtilities.getParentId("parent:child");
        assertTrue(parent.isPresent());
        assertEquals("parent", parent.get());
    }

    @Test
    public void getParentId_mixedSeparators_returnsParentUpToLastSeparator() {
        // Last separator is a dot at index 5
        Optional<String> parent = FhirUtilities.getParentId("a:b.c");
        assertTrue(parent.isPresent());
        assertEquals("a:b", parent.get());

        // Last separator is a colon at index 3
        Optional<String> parent2 = FhirUtilities.getParentId("a:b.c:d");
        // string is "a:b.c:d" -> last '.' at 5, last ':' at 3, max =5 => "a:b.c"
        assertTrue(parent2.isPresent());
        assertEquals("a:b.c", parent2.get());
    }

    @Test
    public void getParentId_leadingSeparator_returnsEmpty() {
        // Leading dot -> index 0, should be considered invalid
        assertThat(FhirUtilities.getParentId(".child"), is(Optional.empty()));

        // Leading colon -> index 0, also invalid
        assertThat(FhirUtilities.getParentId(":child"), is(Optional.empty()));
    }

    @Test
    public void getParentId_multipleDots_returnsParentUpToLastDot() {
        Optional<String> parent = FhirUtilities.getParentId("a.b.c.d");
        assertTrue(parent.isPresent());
        assertEquals("a.b.c", parent.get());
    }

    @Test
    public void getParentId_multipleColons_returnsParentUpToLastColon() {
        Optional<String> parent = FhirUtilities.getParentId("a:b:c:d");
        assertTrue(parent.isPresent());
        assertEquals("a:b:c", parent.get());
    }

    @Test
    public void getParentId_dotAndColonAtSamePosition_returnsParentBeforeThatPosition() {
        // Both '.' and ':' at the same index cannot happen, but we test the logic where
        // the max of the two indices is used.
        Optional<String> parent = FhirUtilities.getParentId("segment1.segment2:segment3");
        // last '.' at 8, last ':' at 16 -> max = 16
        assertTrue(parent.isPresent());
        assertEquals("segment1.segment2", parent.get());
    }
}
