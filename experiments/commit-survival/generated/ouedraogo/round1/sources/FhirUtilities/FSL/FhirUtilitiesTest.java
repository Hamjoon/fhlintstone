package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FhirUtilitiesTest {

    /**
     * Creates a test concept accessor.
     */
    private static IConceptDefinitionComponentAccessor concept(final String code,
            final IConceptDefinitionComponentAccessor... children) {
        final IConceptDefinitionComponentAccessor accessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(accessor.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("display-" + code));
        Mockito.when(accessor.getProperty()).thenReturn(ImmutableList.of());
        Mockito.when(accessor.getChildConcept()).thenReturn(ImmutableList.copyOf(children));
        return accessor;
    }

    // ------------------------------------------------------------------
    // flattenConceptHierarchy
    // ------------------------------------------------------------------

    @Test
    public void testFlattenConceptHierarchyNullInput() {
        try {
            FhirUtilities.flattenConceptHierarchy(null);
            fail("Expected an exception for a null input");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testFlattenConceptHierarchyEmptyList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(Collections.emptyList());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFlattenConceptHierarchySingleConceptWithoutChildren() {
        final IConceptDefinitionComponentAccessor only = concept("a");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(only));

        assertThat(result, Matchers.contains(only));
    }

    @Test
    public void testFlattenConceptHierarchyFlatListKeepsOrder() {
        final IConceptDefinitionComponentAccessor first = concept("first");
        final IConceptDefinitionComponentAccessor second = concept("second");
        final IConceptDefinitionComponentAccessor third = concept("third");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(first, second, third));

        assertThat(result, Matchers.contains(first, second, third));
    }

    @Test
    public void testFlattenConceptHierarchyTwoLevels() {
        final IConceptDefinitionComponentAccessor childOne = concept("child-one");
        final IConceptDefinitionComponentAccessor childTwo = concept("child-two");
        final IConceptDefinitionComponentAccessor root =
                concept("root", childOne, childTwo);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        assertThat(result, Matchers.contains(root, childOne, childTwo));
    }

    @Test
    public void testFlattenConceptHierarchyThreeLevelsIs breadthFirst() {
        final IConceptDefinitionComponentAccessor grandChild = concept("grand-child");
        final IConceptDefinitionComponentAccessor childOne = concept("child-one", grandChild);
        final IConceptDefinitionComponentAccessor childTwo = concept("child-two");
        final IConceptDefinitionComponentAccessor root =
                concept("root", childOne, childTwo);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(root));

        // breadth first: root, child-one, child-two, grand-child
        assertThat(result, Matchers.contains(root, childOne, childTwo, grandChild));
        assertEquals(4, result.size());
    }

    @Test
    public void testFlattenConceptHierarchyMultipleRoots() {
        final IConceptDefinitionComponentAccessor deepChild = concept("deep");
        final IConceptDefinitionComponentAccessor leftChild = concept("left", deepChild);
        final IConceptDefinitionComponentAccessor leftRoot = concept("left-root", leftChild);
        final IConceptDefinitionComponentAccessor rightRoot = concept("right-root");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(leftRoot, rightRoot));

        assertThat(result,
                Matchers.contains(leftRoot, rightRoot, leftChild, deepChild));
    }

    @Test
    public void testFlattenConceptHierarchyDoesNotModifyInputList() {
        final IConceptDefinitionComponentAccessor child = concept("child");
        final IConceptDefinitionComponentAccessor root = concept("root", child);
        final List<IConceptDefinitionComponentAccessor> input = new ArrayList<>(
                ImmutableList.of(root));

        FhirUtilities.flattenConceptHierarchy(input);

        assertEquals(1, input.size());
        assertEquals(root, input.get(0));
    }

    @Test
    public void testFlattenConceptHierarchyReturnsImmutableList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(ImmutableList.of(concept("a")));

        try {
            result.add(concept("b"));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getParentId
    // ------------------------------------------------------------------

    @Test
    public void testGetParentIdNullInput() {
        try {
            FhirUtilities.getParentId(null);
            fail("Expected an exception for a null input");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetParentIdWithDotSeparatedId() {
        assertEquals(Optional.of("Patient"), FhirUtilities.getParentId("Patient.name"));
        assertEquals(Optional.of("a.b"), FhirUtilities.getParentId("a.b.c"));
        assertEquals(Optional.of("a.b.c.d"), FhirUtilities.getParentId("a.b.c.d.e"));
    }

    @Test
    public void testGetParentIdWithSliceSyntax() {
        assertEquals(Optional.of("Patient"), FhirUtilities.getParentId("Patient:name"));
        assertEquals(Optional.of("a:b"), FhirUtilities.getParentId("a:b:c"));
        assertEquals(Optional.of("a:b:c"), FhirUtilities.getParentId("a:b:c:d"));
    }

    @Test
    public void testGetParentIdUsesLastSeparator() {
        // last '.' wins because it appears after the last ':'
        assertEquals(Optional.of("a.b:c"), FhirUtilities.getParentId("a.b:c.d"));
        // last ':' wins because it appears after the last '.'
        assertEquals(Optional.of("a.b.c"), FhirUtilities.getParentId("a.b.c:d"));
    }

    @Test
    public void testGetParentIdWithoutSeparatorIsEmpty() {
        assertEquals(Optional.empty(), FhirUtilities.getParentId("Patient"));
        assertEquals(Optional.empty(), FhirUtilities.getParentId("abc123"));
    }

    @Test
    public void testGetParentIdWithEmptyStringIsEmpty() {
        final Optional<String> result = FhirUtilities.getParentId("");

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetParentIdWithLeadingSeparatorIsEmpty() {
        assertEquals(Optional.empty(), FhirUtilities.getParentId(".name"));
        assertEquals(Optional.empty(), FhirUtilities.getParentId(":name"));
    }

    @Test
    public void testGetParentIdWithTrailingSeparator() {
        assertEquals(Optional.of("a"), FhirUtilities.getParentId("a."));
        assertEquals(Optional.of("a"), FhirUtilities.getParentId("a:"));
    }

    @Test
    public void testGetParentIdWithDoubleSeparatorAtStart() {
        assertEquals(Optional.of("."), FhirUtilities.getParentId("..a"));
        assertEquals(Optional.of(":"), FhirUtilities.getParentId(":a"));
        assertEquals(Optional.of("a."), FhirUtilities.getParentId("a..b"));
        assertEquals(Optional.of("a:"), FhirUtilities.getParentId("a::b"));
    }

    // ------------------------------------------------------------------
    // utility class contract
    // ------------------------------------------------------------------

    @Test
    public void testUtilityClassHasPrivateConstructor() throws Exception {
        final Constructor<FhirUtilities> constructor =
                FhirUtilities.class.getDeclaredConstructor();

        assertNotNull(constructor);
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        try {
            constructor.newInstance();
            fail("Expected an exception while instantiating the utility class");
        } catch (final java.lang.reflect.InvocationTargetException expected) {
            // expected
        }
    }
}

Note: the `ArrayList` used in `testFlattenConceptHierarchyDoesNotModifyInputList` requires `java.util.ArrayList`; the complete import block for the test file is:

package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
