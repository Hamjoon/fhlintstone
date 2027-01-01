/*
 * Tests for de.fhlintstone.fhir.FhirUtilities
 */
package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 tests for {@link FhirUtilities}.
 */
public class FhirUtilitiesTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * Creates a test double of a concept definition component.
     */
    private static IConceptDefinitionComponentAccessor concept(final String code,
            final IConceptDefinitionComponentAccessor... children) {
        final IConceptDefinitionComponentAccessor result =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(result.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(result.getDisplay()).thenReturn(Optional.empty());
        Mockito.when(result.getProperty())
                .thenReturn(ImmutableList.<IConceptPropertyComponentAccessor>of());
        Mockito.when(result.getChildConcept()).thenReturn(ImmutableList.copyOf(children));
        return result;
    }

    /* ================================================================== */
    /* flattenConceptHierarchy - basic functionality                       */
    /* ================================================================== */

    @Test
    public void testFlattenConceptHierarchyWithEmptyList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of());

        assertNotNull("Result must never be null", result);
        assertTrue("Empty input must lead to an empty result", result.isEmpty());
    }

    @Test
    public void testFlattenConceptHierarchyWithMutableEmptyList() {
        final List<IConceptDefinitionComponentAccessor> input = new ArrayList<>();

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFlattenConceptHierarchyWithSingleConceptWithoutChildren() {
        final IConceptDefinitionComponentAccessor only = concept("only-one");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(only));

        assertEquals(1, result.size());
        assertThat(result, Matchers.contains(Matchers.sameInstance(only)));
    }

    @Test
    public void testFlattenConceptHierarchyWithFlatListOfConcepts() {
        final IConceptDefinitionComponentAccessor first = concept("first");
        final IConceptDefinitionComponentAccessor second = concept("second");
        final IConceptDefinitionComponentAccessor third = concept("third");

        final ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities
                .flattenConceptHierarchy(ImmutableList.of(first, second, third));

        assertEquals(3, result.size());
        assertThat(result, Matchers.contains(Matchers.sameInstance(first),
                Matchers.sameInstance(second), Matchers.sameInstance(third)));
    }

    @Test
    public void testFlattenConceptHierarchyWithTwoLevels() {
        final IConceptDefinitionComponentAccessor leafOne = concept("leaf-1");
        final IConceptDefinitionComponentAccessor leafTwo = concept("leaf-2");
        final IConceptDefinitionComponentAccessor root = concept("root", leafOne, leafTwo);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        assertEquals(3, result.size());
        assertThat(result, Matchers.contains(Matchers.sameInstance(root),
                Matchers.sameInstance(leafOne), Matchers.sameInstance(leafTwo)));
    }

    @Test
    public void testFlattenConceptHierarchyUsesBreadthFirstOrder() {
        final IConceptDefinitionComponentAccessor a1 = concept("a1");
        final IConceptDefinitionComponentAccessor a2 = concept("a2");
        final IConceptDefinitionComponentAccessor branchA = concept("a", a1, a2);
        final IConceptDefinitionComponentAccessor b1 = concept("b1");
        final IConceptDefinitionComponentAccessor branchB = concept("b", b1);
        final IConceptDefinitionComponentAccessor root = concept("root", branchA, branchB);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        assertEquals(6, result.size());
        assertThat(result, Matchers.contains(Matchers.sameInstance(root),
                Matchers.sameInstance(branchA), Matchers.sameInstance(branchB),
                Matchers.sameInstance(a1), Matchers.sameInstance(a2),
                Matchers.sameInstance(b1)));
    }

    @Test
    public void testFlattenConceptHierarchyWithSeveralRoots() {
        final IConceptDefinitionComponentAccessor childOfFirstRoot = concept("child-of-1");
        final IConceptDefinitionComponentAccessor firstRoot =
                concept("root-1", childOfFirstRoot);
        final IConceptDefinitionComponentAccessor secondRoot = concept("root-2");
        final IConceptDefinitionComponentAccessor grandChild = concept("grand-child");
        final IConceptDefinitionComponentAccessor childOfSecondRoot =
                concept("child-of-2", grandChild);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities
                .flattenConceptHierarchy(ImmutableList.of(firstRoot, secondRoot));

        assertEquals(5, result.size());
        assertThat(result, Matchers.contains(Matchers.sameInstance(firstRoot),
                Matchers.sameInstance(secondRoot),
                Matchers.sameInstance(childOfFirstRoot),
                Matchers.sameInstance(childOfSecondRoot),
                Matchers.sameInstance(grandChild)));
    }

    @Test
    public void testFlattenConceptHierarchyKeepsEveryElementExactlyOnceInATree() {
        final IConceptDefinitionComponentAccessor l1 = concept("l1");
        final IConceptDefinitionComponentAccessor l2 = concept("l2");
        final IConceptDefinitionComponentAccessor l3 = concept("l3");
        final IConceptDefinitionComponentAccessor c1 = concept("c1", l1, l2);
        final IConceptDefinitionComponentAccessor c2 = concept("c2", l3);
        final IConceptDefinitionComponentAccessor root = concept("root", c1, c2);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        assertEquals(6, result.size());
        assertEquals(6, new java.util.HashSet<>(result).size());
    }

    /* ================================================================== */
    /* flattenConceptHierarchy - edge cases                                */
    /* ================================================================== */

    @Test
    public void testFlattenConceptHierarchyDoesNotModifyInputList() {
        final IConceptDefinitionComponentAccessor leaf = concept("leaf");
        final IConceptDefinitionComponentAccessor root = concept("root", leaf);
        final List<IConceptDefinitionComponentAccessor> input =
                new ArrayList<>(ImmutableList.of(root));

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        assertEquals("Input list must not be altered", 1, input.size());
        assertSame("Input list must still contain the original root", root, input.get(0));
        assertEquals(2, result.size());
    }

    @Test
    public void testFlattenConceptHierarchyReturnsImmutableList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(concept("a")));

        assertThat(result, Matchers.instanceOf(ImmutableList.class));
    }

    @Test
    public void testFlattenConceptHierarchyResultCannotBeModified() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(concept("a")));

        try {
            result.add(concept("b"));
            fail("The flattened result must be unmodifiable (add)");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            result.clear();
            fail("The flattened result must be unmodifiable (clear)");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            result.set(0, concept("replaced"));
            fail("The flattened result must be unmodifiable (set)");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testFlattenConceptHierarchyWithSharedChildKeepsDuplicates() {
        final IConceptDefinitionComponentAccessor shared = concept("shared");
        final IConceptDefinitionComponentAccessor left = concept("left", shared);
        final IConceptDefinitionComponentAccessor right = concept("right", shared);
        final IConceptDefinitionComponentAccessor root = concept("root", left, right);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        // no "visited" bookkeeping: the shared concept is emitted once per parent
        assertEquals(5, result.size());
        assertThat(result, Matchers.contains(Matchers.sameInstance(root),
                Matchers.sameInstance(left), Matchers.sameInstance(right),
                Matchers.sameInstance(shared), Matchers.sameInstance(shared)));
    }

    @Test
    public void testFlattenConceptHierarchyIgnoresConceptsWithoutChildren() {
        final IConceptDefinitionComponentAccessor emptyBranch = concept("empty-branch");
        final IConceptDefinitionComponentAccessor leaf = concept("leaf");
        final IConceptDefinitionComponentAccessor root =
                concept("root", emptyBranch, leaf);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        assertEquals(3, result.size());
        assertThat(result.get(2), Matchers.sameInstance(leaf));
    }

    @Test(timeout = 10000L)
    public void testFlattenConceptHierarchyWithDeepChain() {
        final int depth = 200;
        IConceptDefinitionComponentAccessor node = concept("level-" + (depth - 1));
        for (int i = depth - 2; i >= 0; i--) {
            node = concept("level-" + i, node);
        }

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(node));

        assertEquals(depth, result.size());
        assertEquals(Optional.of("level-0"), result.get(0).getCode());
        assertEquals(Optional.of("level-" + (depth - 1)), result.get(depth - 1).getCode());
    }

    @Test(expected = NullPointerException.class)
    public void testFlattenConceptHierarchyWithNullElementThrowsNullPointerException() {
        FhirUtilities.flattenConceptHierarchy(ImmutableList.of((IConceptDefinitionComponentAccessor) null));
    }

    /* ================================================================== */
    /* getParentId - basic functionality                                   */
    /* ================================================================== */

    @Test
    public void testGetParentIdWithSingleLevelId() {
        final Optional<String> result = FhirUtilities.getParentId("Observation.code");

        assertTrue(result.isPresent());
        assertEquals("Observation", result.get());
    }

    @Test
    public void testGetParentIdWithNestedElementId() {
        final Optional<String> result = FhirUtilities.getParentId("Observation.component.code");

        assertTrue(result.isPresent());
        assertEquals("Observation.component", result.get());
    }

    @Test
    public void testGetParentIdWithoutSeparatorIsEmpty() {
        final Optional<String> result = FhirUtilities.getParentId("code");

        assertNotNull(result);
        assertFalse("An id without separator has no parent", result.isPresent());
    }

    @Test
    public void testGetParentIdWithSliceSeparator() {
        final Optional<String> result = FhirUtilities.getParentId("Patient:gender");

        assertTrue(result.isPresent());
        assertEquals("Patient", result.get());
    }

    @Test
    public void testGetParentIdAlwaysShortensTheId() {
        final String[] ids = { "Observation.code", "Observation.component.code",
                "Patient:name.family", "Bundle:entry.resource.id" };

        for (final String id : ids) {
            final Optional<String> parent = FhirUtilities.getParentId(id);
            assertTrue("Expected a parent for " + id, parent.isPresent());
            assertTrue("Parent must be shorter than the child id (" + id + ")",
                    parent.get().length() < id.length());
            assertTrue("Parent must be a prefix of the child id (" + id + ")",
                    id.startsWith(parent.get()));
        }
    }

    @Test
    public void testGetParentIdWalksUpToTheRoot() {
        String id = "a.b.c.d.e";
        int steps = 0;

        Optional<String> parent = FhirUtilities.getParentId(id);
        while (parent.isPresent()) {
            id = parent.get();
            steps++;
            parent = FhirUtilities.getParentId(id);
        }

        assertEquals("a", id);
        assertEquals(4, steps);
    }

    @Test
    public void testGetParentIdWithRealisticFhirIds() {
        assertEquals(Optional.of("Patient.telecom[System]"),
                FhirUtilities.getParentId("Patient.telecom[System].value"));
        assertEquals(Optional.of("Bundle.entry[0].resource"),
                FhirUtilities.getParentId("Bundle.entry[0].resource.id"));
        assertEquals(Optional.of("Organization.name.0.given"),
                FhirUtilities.getParentId("Organization.name.0.given.family"));
    }

    /* ================================================================== */
    /* getParentId - edge cases and exception handling                     */
    /* ================================================================== */

    @Test(expected = NullPointerException.class)
    public void testGetParentIdWithNullThrowsNullPointerException() {
        FhirUtilities.getParentId(null);
    }

    @Test
    public void testGetParentIdWithEmptyString() {
        final Optional<String> result = FhirUtilities.getParentId("");

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetParentIdWithSingleCharacter() {
        final Optional<String> result = FhirUtilities.getParentId("a");

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetParentIdWithSeparatorAtPositionZero() {
        assertFalse(FhirUtilities.getParentId(".").isPresent());
        assertFalse(FhirUtilities.getParentId(":x").isPresent());
        assertFalse(FhirUtilities.getParentId(".abc").isPresent());
        assertFalse(FhirUtilities.getParentId(":abc").isPresent());
    }

    @Test
    public void testGetParentIdWithTrailingSeparator() {
        assertEquals(Optional.of("a"), FhirUtilities.getParentId("a."));
        assertEquals(Optional.of("a"), FhirUtilities.getParentId("a:"));
        assertEquals(Optional.of("a.b"), FhirUtilities.getParentId("a.b."));
    }

    @Test
    public void testGetParentIdWithLastSeparatorWins() {
        // the last '.' (index 9) is newer than the ':' (index 7)
        assertEquals(Optional.of("Patient:a"), FhirUtilities.getParentId("Patient:a.b"));
        // the last '.' (index 18) is newer than the ':' (index 7)
        assertEquals(Optional.of("Patient:birthDate.x"),
                FhirUtilities.getParentId("Patient:birthDate.x"));
        // the last ':' (index 3) is newer than the '.' (index 1)
        assertEquals(Optional.of("a.b"), FhirUtilities.getParentId("a.b:c"));
    }

    @Test
    public void testGetParentIdWithOnlySeparators() {
        // documents the current behaviour: the guard only rejects indexes <= 0
        assertEquals(Optional.of(".."), FhirUtilities.getParentId("..."));
        assertEquals(Optional.of("::"), FhirUtilities.getParentId(":::"));
    }

    @Test
    public void testGetParentIdIsRepeatableForTheSameInput() {
        assertEquals(FhirUtilities.getParentId("Observation.code"),
                FhirUtilities.getParentId("Observation.code"));
        assertEquals(FhirUtilities.getParentId("code"), FhirUtilities.getParentId("code"));
    }

    /* ================================================================== */
    /* utility class contract                                              */
    /* ================================================================== */

    @Test
    public void testUtilityClassIsFinal() {
        assertTrue("FhirUtilities must be declared final",
                Modifier.isFinal(FhirUtilities.class.getModifiers()));
    }

    @Test
    public void testUtilityClassHasOnlyAPrivateConstructor() {
        final Constructor<?>[] constructors = FhirUtilities.class.getDeclaredConstructors();

        assertEquals(1, constructors.length);
        assertTrue("The constructor of a utility class must be private",
                Modifier.isPrivate(constructors[0].getModifiers()));
    }
}
