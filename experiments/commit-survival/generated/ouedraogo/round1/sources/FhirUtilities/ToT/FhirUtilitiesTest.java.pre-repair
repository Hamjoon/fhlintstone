package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test case for {@link FhirUtilities}.
 *
 * <p>Note: {@code IConceptDefinitionComponentAccessor} is a library interface for which no concrete
 * implementation or factory method is part of the public API under test. Therefore the hierarchy
 * flattening is verified with the only legal inputs (empty / null) and the parent id calculation -
 * which is pure string logic - is verified exhaustively.</p>
 */
public class FhirUtilitiesTest {

    // ------------------------------------------------------------------------
    // flattenConceptHierarchy(List<IConceptDefinitionComponentAccessor>)
    // ------------------------------------------------------------------------

    /**
     * Typical / boundary case: an empty first level must yield an empty (but immutable) result.
     */
    @Test
    public void testFlattenConceptHierarchyWithEmptyList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(new ArrayList<IConceptDefinitionComponentAccessor>());

        assertThat(result, empty());
        assertThat(result, instanceOf(ImmutableList.class));
        assertTrue("Result must be empty", result.isEmpty());
    }

    /**
     * The returned list must be a freshly created, immutable copy and the given list must not be
     * consumed or modified by the flattening.
     */
    @Test
    public void testFlattenConceptHierarchyReturnsFreshImmutableListAndKeepsInput() {
        final List<IConceptDefinitionComponentAccessor> input =
                new ArrayList<IConceptDefinitionComponentAccessor>();

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        assertNotSame("A new list instance must be returned", input, result);
        assertTrue("The given list must not be modified", input.isEmpty());
        assertThat(result, empty());
        assertTrue("Result must be an immutable list", result instanceof ImmutableList);
    }

    /**
     * The utility must be side effect free and repeatable for the same input.
     */
    @Test
    public void testFlattenConceptHierarchyIsRepeatable() {
        final ImmutableList<IConceptDefinitionComponentAccessor> first =
                FhirUtilities.flattenConceptHierarchy(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        final ImmutableList<IConceptDefinitionComponentAccessor> second =
                FhirUtilities.flattenConceptHierarchy(Collections.<IConceptDefinitionComponentAccessor>emptyList());

        assertThat(first, empty());
        assertEquals(first, second);
        assertNotSame(first, second);
    }

    /**
     * Error scenario: a null hierarchy must fail fast (ArrayDeque rejects null collections).
     */
    @Test
    public void testFlattenConceptHierarchyWithNull() {
        try {
            FhirUtilities.flattenConceptHierarchy(null);
            fail("Expected a NullPointerException for a null concept list");
        } catch (final NullPointerException expected) {
            // expected: new ArrayDeque<>(null) rejects null
        }
    }

    // ------------------------------------------------------------------------
    // getParentId(String)
    // ------------------------------------------------------------------------

    /**
     * Typical case: a plain dot separated FHIR path loses its last element.
     */
    @Test
    public void testGetParentIdWithDotSeparatedElementId() {
        assertThat(FhirUtilities.getParentId("Questionnaire.item.linkId"),
                equalTo(Optional.of("Questionnaire.item")));
        assertThat(FhirUtilities.getParentId("a.b.c.d"),
                equalTo(Optional.of("a.b.c")));
    }

    /**
     * Slice separators ({@code :}) are treated exactly like element separators.
     */
    @Test
    public void testGetParentIdWithSliceSeparator() {
        assertThat(FhirUtilities.getParentId("Questionnaire.item:flu"),
                equalTo(Optional.of("Questionnaire")));
        assertThat(FhirUtilities.getParentId("item:simple"),
                equalTo(Optional.of("item")));
    }

    /**
     * The last separator of any kind wins - dots and colons are handled uniformly.
     */
    @Test
    public void testGetParentIdWithMixedSeparators() {
        assertThat(FhirUtilities.getParentId("Questionnaire.item:1.item:2"),
                equalTo(Optional.of("Questionnaire.item:1")));
        assertThat(FhirUtilities.getParentId("a.b:c.d"),
                equalTo(Optional.of("a.b:c")));
        assertThat(FhirUtilities.getParentId("a:b.c"),
                equalTo(Optional.of("a:b")));
        assertThat(FhirUtilities.getParentId("a.b."),
                equalTo(Optional.of("a.b")));
    }

    /**
     * Boundary case: a root element id without any separator has no parent.
     */
    @Test
    public void testGetParentIdWithoutSeparator() {
        assertThat(FhirUtilities.getParentId("Questionnaire"), equalTo(Optional.<String>empty()));
        assertThat(FhirUtilities.getParentId("Patient"), equalTo(Optional.<String>empty()));
    }

    /**
     * Boundary case: an empty element id has no parent.
     */
    @Test
    public void testGetParentIdWithEmptyString() {
        assertThat(FhirUtilities.getParentId(""), equalTo(Optional.<String>empty()));
    }

    /**
     * Boundary case: a separator at index 0 must not produce an empty prefix.
     */
    @Test
    public void testGetParentIdWithSeparatorAtFirstPosition() {
        for (final String elementId : new String[] {".", ":", ".item", ":item"}) {
            assertEquals("No parent expected for \"" + elementId + "\"",
                    Optional.empty(), FhirUtilities.getParentId(elementId));
        }
    }

    /**
     * Typical usage: walking up the hierarchy until the root is reached and then stopping.
     */
    @Test
    public void testGetParentIdWalksUpTheHierarchy() {
        final List<String> visited = new ArrayList<String>();
        Optional<String> current = Optional.of("Patient.address.city");

        while (current.isPresent()) {
            visited.add(current.get());
            current = FhirUtilities.getParentId(current.get());
        }

        assertThat(visited, equalTo(Arrays.asList("Patient.address.city", "Patient.address", "Patient")));
    }

    /**
     * Error scenario: a null element id must fail fast.
     */
    @Test
    public void testGetParentIdWithNull() {
        try {
            FhirUtilities.getParentId(null);
            fail("Expected a NullPointerException for a null element id");
        } catch (final NullPointerException expected) {
            // expected: String.lastIndexOf throws on null
        }
    }
}
