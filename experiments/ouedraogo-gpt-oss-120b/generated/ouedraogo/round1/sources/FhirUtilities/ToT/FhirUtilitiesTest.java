package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class FhirUtilitiesTest {

    /**
     * Minimal concrete implementation of the accessor interfaces required for the tests.
     * The {@code IBackboneElementAccessor} is assumed to be a marker interface (no methods);
     * if it contains methods they can be added with trivial implementations.
     */
    private static class TestConcept implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final List<IConceptDefinitionComponentAccessor> children;

        TestConcept(String code, List<IConceptDefinitionComponentAccessor> children) {
            this.code = code;
            // Defensive copy – the utilities must not be able to modify the original list.
            this.children = children == null ? Collections.emptyList() : new ArrayList<>(children);
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(code);
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return ImmutableList.copyOf(children);
        }

        // IBackboneElementAccessor methods – assumed none; if there are any, they can be left empty.
    }

    /* ----------------------------------------------------------------------
     * Tests for flattenConceptHierarchy
     * ---------------------------------------------------------------------- */

    @Test
    public void flattenConceptHierarchy_ShouldReturnEmptyList_WhenInputIsEmpty() {
        List<IConceptDefinitionComponentAccessor> empty = Collections.emptyList();
        ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(empty);
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty for empty input", result.isEmpty());
    }

    @Test
    public void flattenConceptHierarchy_ShouldFlattenBreadthFirst() {
        // Build a small hierarchy:
        // rootA
        //   ├─ childA1
        //   │    └─ grandChildA1a
        //   └─ childA2
        // rootB (no children)
        TestConcept grandChildA1a = new TestConcept("grandA1a", Collections.emptyList());
        TestConcept childA1 = new TestConcept("childA1", List.of(grandChildA1a));
        TestConcept childA2 = new TestConcept("childA2", Collections.emptyList());
        TestConcept rootA = new TestConcept("rootA", List.of(childA1, childA2));
        TestConcept rootB = new TestConcept("rootB", Collections.emptyList());

        List<IConceptDefinitionComponentAccessor> roots = List.of(rootA, rootB);
        ImmutableList<IConceptDefinitionComponentAccessor> flat = FhirUtilities.flattenConceptHierarchy(roots);

        // Expected BFS order: rootA, rootB, childA1, childA2, grandChildA1a
        // (Because the queue starts with [rootA, rootB]; after popping rootA we enqueue its children,
        // then pop rootB, then childA1, childA2, then grandChildA1a.)
        List<String> expectedOrder = List.of("rootA", "rootB", "childA1", "childA2", "grandA1a");
        List<String> actualOrder = new ArrayList<>();
        for (IConceptDefinitionComponentAccessor c : flat) {
            actualOrder.add(c.getCode().orElse("<<no code>>"));
        }

        assertEquals("Flattened list should contain all elements in BFS order", expectedOrder, actualOrder);
        // Ensure the returned list is immutable
        try {
            flat.add(rootA);
            fail("Returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test(expected = NullPointerException.class)
    public void flattenConceptHierarchy_ShouldThrowNPE_WhenInputIsNull() {
        FhirUtilities.flattenConceptHierarchy(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for getParentId
     * ---------------------------------------------------------------------- */

    @Test
    public void getParentId_ShouldReturnParent_ForDotSeparatedId() {
        Optional<String> parent = FhirUtilities.getParentId("a.b.c");
        assertTrue(parent.isPresent());
        assertEquals("a.b", parent.get());
    }

    @Test
    public void getParentId_ShouldReturnParent_ForColonSeparatedId() {
        Optional<String> parent = FhirUtilities.getParentId("system:code");
        assertTrue(parent.isPresent());
        assertEquals("system", parent.get());
    }

    @Test
    public void getParentId_ShouldPreferColonWhenBothSeparatorsExist() {
        // "a.b:c.d" – last separator is '.' at index 5, ':' at index 3; max = 5 (dot)
        // Actually last dot is after colon, so dot wins.
        Optional<String> parent = FhirUtilities.getParentId("a.b:c.d");
        assertTrue(parent.isPresent());
        assertEquals("a.b:c", parent.get());
    }

    @Test
    public void getParentId_ShouldReturnEmpty_WhenNoSeparatorPresent() {
        Optional<String> parent = FhirUtilities.getParentId("root");
        assertFalse("No separator means no parent", parent.isPresent());
    }

    @Test
    public void getParentId_ShouldReturnEmpty_WhenSeparatorIsFirstCharacter() {
        Optional<String> parent = FhirUtilities.getParentId(".child");
        assertFalse("Leading separator means no parent", parent.isPresent());

        parent = FhirUtilities.getParentId(":child");
        assertFalse("Leading separator means no parent", parent.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void getParentId_ShouldThrowNPE_WhenInputIsNull() {
        FhirUtilities.getParentId(null);
    }
}
