
/*
 * Fhlintstone FHIR implementation generator
 *
 * Tests for {@link FhirUtilities}.
 */
package de.fhlintstone.fhir;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link FhirUtilities}.
 */
public class FhirUtilitiesTest {

    // ---------------------------------------------------------------------------------------------
    // Helper factories (real accessor instances created through the accessors' contract)
    // ---------------------------------------------------------------------------------------------

    /**
     * Creates a concept without any child concepts.
     */
    private static IConceptDefinitionComponentAccessor leaf(final String code) {
        return concept(code, Collections.<IConceptDefinitionComponentAccessor>emptyList());
    }

    /**
     * Creates a concept with the given code and child concepts.
     */
    private static IConceptDefinitionComponentAccessor concept(final String code,
            final List<IConceptDefinitionComponentAccessor> children) {
        final IConceptDefinitionComponentAccessor result =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(result.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(result.getDisplay()).thenReturn(Optional.of("Display of " + code));
        Mockito.when(result.getProperty())
                .thenReturn(ImmutableList.<IConceptPropertyComponentAccessor>of());
        Mockito.when(result.getChildConcept()).thenReturn(ImmutableList.copyOf(children));
        return result;
    }

    private static List<String> codesOf(
            final ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
        final List<String> result = new ArrayList<>();
        for (final IConceptDefinitionComponentAccessor concept : concepts) {
            result.add(concept.getCode().orElse("<none>"));
        }
        return result;
    }

    // ---------------------------------------------------------------------------------------------
    // flattenConceptHierarchy
    // ---------------------------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testFlattenConceptHierarchyWithNullThrowsNullPointerException() {
        FhirUtilities.flattenConceptHierarchy(null);
    }

    @Test
    public void testFlattenConceptHierarchyWithEmptyListReturnsEmptyList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(
                        Collections.<IConceptDefinitionComponentAccessor>emptyList());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFlattenConceptHierarchyWithSingleChildlessConcept() {
        final IConceptDefinitionComponentAccessor only = leaf("observation-value");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(only));

        assertThat(result, Matchers.contains(only));
        assertEquals(1, result.size());
        assertSame(only, result.get(0));
    }

    @Test
    public void testFlattenConceptHierarchyWithFlatListKeepsOrder() {
        final IConceptDefinitionComponentAccessor first = leaf("a");
        final IConceptDefinitionComponentAccessor second = leaf("b");
        final IConceptDefinitionComponentAccessor third = leaf("c");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(
                        ImmutableList.of(first, second, third));

        assertEquals(Arrays.asList("a", "b", "c"), codesOf(result));
        assertSame(first, result.get(0));
        assertSame(second, result.get(1));
        assertSame(third, result.get(2));
    }

    @Test
    public void testFlattenConceptHierarchyWithTwoLevels() {
        // A
        //  |- B
        //  `- C
        final IConceptDefinitionComponentAccessor b = leaf("B");
        final IConceptDefinitionComponentAccessor c = leaf("C");
        final IConceptDefinitionComponentAccessor a =
                concept("A", ImmutableList.of(b, c));

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(a));

        assertEquals(Arrays.asList("A", "B", "C"), codesOf(result));
        assertThat(result, Matchers.contains(a, b, c));
    }

    @Test
    public void testFlattenConceptHierarchyProcessesLevelByLevel() {
        //        A
        //      /   \
        //     B     C
        //    /       \
        //   D         E
        final IConceptDefinitionComponentAccessor d = leaf("D");
        final IConceptDefinitionComponentAccessor e = leaf("E");
        final IConceptDefinitionComponentAccessor b = concept("B", ImmutableList.of(d));
        final IConceptDefinitionComponentAccessor c = concept("C", ImmutableList.of(e));
        final IConceptDefinitionComponentAccessor a =
                concept("A", ImmutableList.of(b, c));

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(a));

        // Breadth first: parents before their children, siblings in insertion order
        assertEquals(Arrays.asList("A", "B", "C", "D", "E"), codesOf(result));
    }

    @Test
    public void testFlattenConceptHierarchyWithThreeLevels() {
        final IConceptDefinitionComponentAccessor level3 = leaf("1.1.1");
        final IConceptDefinitionComponentAccessor level2 =
                concept("1.1", ImmutableList.of(level3));
        final IConceptDefinitionComponentAccessor level1 =
                concept("1", ImmutableList.of(level2));

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(level1));

        assertEquals(Arrays.asList("1", "1.1", "1.1.1"), codesOf(result));
        assertThat(result, Matchers.contains(level1, level2, level3));
    }

    @Test
    public void testFlattenConceptHierarchyWithDeeplyNestedConcepts() {
        final int depth = 5;
        IConceptDefinitionComponentAccessor current = leaf("level-" + depth);
        for (int i = depth - 1; i >= 0; i--) {
            current = concept("level-" + i, ImmutableList.of(current));
        }

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(current));

        assertThat(result, Matchers.hasSize(depth + 1));
        for (int i = 0; i < depth; i++) {
            assertEquals("level-" + i, result.get(i).getCode().orElse("<none>"));
        }
        assertEquals("level-" + depth, result.get(depth).getCode().orElse("<none>"));
    }

    @Test
    public void testFlattenConceptHierarchyWithMultipleRootConcepts() {
        final IConceptDefinitionComponentAccessor childOfSecond = leaf("B.1");
        final IConceptDefinitionComponentAccessor first = leaf("A");
        final IConceptDefinitionComponentAccessor second =
                concept("B", ImmutableList.of(childOfSecond));
        final IConceptDefinitionComponentAccessor third = leaf("C");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(
                        ImmutableList.of(first, second, third));

        assertEquals(Arrays.asList("A", "B", "C", "B.1"), codesOf(result));
    }

    @Test
    public void testFlattenConceptHierarchyContainsEveryConceptExactlyOnce() {
        final IConceptDefinitionComponentAccessor shared = leaf("shared");
        final IConceptDefinitionComponentAccessor left =
                concept("left", ImmutableList.of(shared));
        final IConceptDefinitionComponentAccessor right =
                concept("right", ImmutableList.of(shared));
        final IConceptDefinitionComponentAccessor root =
                concept("root", ImmutableList.of(left, right));

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        // every occurrence is retained (no deduplication)
        assertEquals(Arrays.asList("root", "left", "right", "shared", "shared"),
                codesOf(result));
        assertEquals(5, result.size());
    }

    @Test
    public void testFlattenConceptHierarchyDoesNotModifyInputList() {
        final IConceptDefinitionComponentAccessor child = leaf("child");
        final IConceptDefinitionComponentAccessor root =
                concept("root", ImmutableList.of(child));
        final List<IConceptDefinitionComponentAccessor> input = new ArrayList<>();
        input.add(root);

        FhirUtilities.flattenConceptHierarchy(input);

        assertEquals(1, input.size());
        assertSame(root, input.get(0));
    }

    @Test
    public void testFlattenConceptHierarchyReadsChildrenOfEachConceptExactlyOnce() {
        final IConceptDefinitionComponentAccessor child = leaf("child");
        final IConceptDefinitionComponentAccessor root =
                concept("root", ImmutableList.of(child));

        FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        Mockito.verify(root, Mockito.times(1)).getChildConcept();
        Mockito.verify(child, Mockito.times(1)).getChildConcept();
    }

    @Test
    public void testFlattenConceptHierarchyReturnsImmutableList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(leaf("a")));

        try {
            result.add(leaf("b"));
            fail("Expected an UnsupportedOperationException for a modified immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, result.size());
    }

    @Test
    public void testFlattenConceptHierarchyKeepsConceptDataIntact() {
        final IConceptDefinitionComponentAccessor root =
                concept("code-a", ImmutableList.of(leaf("code-b")));

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        assertEquals(Optional.of("code-a"), result.get(0).getCode());
        assertEquals(Optional.of("Display of code-a"), result.get(0).getDisplay());
        assertTrue(result.get(0).getProperty().isEmpty());
        assertEquals(Optional.of("code-b"), result.get(1).getCode());
    }

    // ---------------------------------------------------------------------------------------------
    // getParentId
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetParentIdReturnsEmptyForSimpleElementId() {
        final Optional<String> result = FhirUtilities.getParentId("Observation");

        assertFalse(result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetParentIdReturnsEmptyForEmptyElementId() {
        assertFalse(FhirUtilities.getParentId("").isPresent());
    }

    @Test
    public void testGetParentIdReturnsEmptyWhenSeparatorIsAtFirstPosition() {
        assertFalse(FhirUtilities.getParentId(".child").isPresent());
        assertFalse(FhirUtilities.getParentId(":id").isPresent());
    }

    @Test
    public void testGetParentIdRemovesLastDotSeparatedSegment() {
        final Optional<String> result = FhirUtilities.getParentId("Observation.value");

        assertTrue(result.isPresent());
        assertEquals("Observation", result.get());
    }

    @Test
    public void testGetParentIdRemovesLastSegmentOfDeeplyNestedElementId() {
        final Optional<String> result =
                FhirUtilities.getParentId("Patient.name.family._id");

        assertTrue(result.isPresent());
        assertEquals("Patient.name.family", result.get());
    }

    @Test
    public void testGetParentIdHandlesColonSeparatedResourceName() {
        final Optional<String> result = FhirUtilities.getParentId("Observation:123");

        assertTrue(result.isPresent());
        assertEquals("Observation", result.get());
    }

    @Test
    public void testGetParentIdHandlesColonBeforeDot() {
        final Optional<String> result =
                FhirUtilities.getParentId("Observation:123.value");

        assertTrue(result.isPresent());
        assertEquals("Observation:123", result.get());
    }

    @Test
    public void testGetParentIdHandlesColonAfterDot() {
        final Optional<String> result =
                FhirUtilities.getParentId("Group.group.child:42");

        assertTrue(result.isPresent());
        assertEquals("Group.group.child", result.get());
    }

    @Test
    public void testGetParentIdChoosesRightmostSeparator() {
        final Optional<String> result =
                FhirUtilities.getParentId("Encounter.instance:7.status");

        assertTrue(result.isPresent());
        // The last separator is the dot, therefore only '.status' is removed
        assertEquals("Encounter.instance:7", result.get());
    }

    @Test
    public void testGetParentIdKeepsPrefixForTrailingSeparator() {
        assertEquals(Optional.of("Observation"), FhirUtilities.getParentId("Observation."));
        assertEquals(Optional.of("Observation:1"), FhirUtilities.getParentId("Observation:1:"));
    }

    @Test
    public void testGetParentIdHandlesConsecutiveSeparators() {
        final Optional<String> result = FhirUtilities.getParentId("a..b");

        assertTrue(result.isPresent());
        assertEquals("a.", result.get());
    }

    @Test
    public void testGetParentIdCanWalkUpTheWholeHierarchy() {
        String elementId = "Questionnaire.item.item.linkId";
        final List<String> visited = new ArrayList<>();

        while (FhirUtilities.getParentId(elementId).isPresent()) {
            elementId = FhirUtilities.getParentId(elementId).get();
            visited.add(elementId);
        }

        assertEquals(Arrays.asList("Questionnaire.item.item", "Questionnaire.item",
                "Questionnaire"), visited);
        assertFalse(FhirUtilities.getParentId(elementId).isPresent());
    }

    @Test
    public void testGetParentIdOfFlattenedHierarchyElements() {
        final List<String> ids = Arrays.asList("Observation", "Observation.value",
                "Observation.value.coding", "Observation.value.coding.system");

        final Optional<String> deepest = FhirUtilities.getParentId("Observation.value.coding.system");
        assertTrue(deepest.isPresent());
        assertEquals("Observation.value.coding", deepest.get());

        for (final String id : ids) {
            final Optional<String> parent = FhirUtilities.getParentId(id);
            if ("Observation".equals(id)) {
                assertFalse(parent.isPresent());
            } else {
                assertTrue(parent.isPresent());
                assertTrue(id.startsWith(parent.get() + "."));
            }
        }
    }
}
