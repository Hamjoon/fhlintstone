/*
 * Unit tests for ConceptSetFilterComponentAccessorR4 (JUnit 4).
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link ConceptSetFilterComponentAccessorR4}.
 *
 * <p>The class under test is a thin, read-only wrapper around a HAPI R4
 * {@link ConceptSetFilterComponent}. All tests build <b>real</b> model objects and
 * <b>real</b> accessors - no mocks or stubs of library types are used. The
 * {@link IAccessorCache} collaborator is only stored by the accessor hierarchy and is
 * not touched by any of the methods under test, therefore {@code null} is handed in.</p>
 */
public class ConceptSetFilterComponentAccessorR4Test {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * Creates the class under test around the given (real) model object.
     */
    private static ConceptSetFilterComponentAccessorR4 newAccessor(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4(null, filter);
    }

    /**
     * Builds an accessor whose wrapped model is {@code null}. Depending on the
     * implementation the constructor either rejects the argument (in which case {@code null}
     * is returned here) or happily stores it - both variants lead to a fail-fast
     * {@link NullPointerException} when an accessor method dereferences the model.
     */
    private static ConceptSetFilterComponentAccessorR4 accessorWithNullModel() {
        try {
            return new ConceptSetFilterComponentAccessorR4(null, null);
        } catch (RuntimeException rejectedByHierarchy) {
            return null;
        }
    }

    /* ------------------------------------------------------------------ */
    /* basic functionality                                                 */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorWrapsGivenFilterAndDelegatesToIt() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        filter.setValue("active");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertNotNull(accessor);
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertEquals(Optional.of("active"), accessor.getValue());
    }

    @Test
    public void testAccessorIsInstanceOfExpectedTypes() {
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(new ConceptSetFilterComponent());

        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
    }

    @Test
    public void testGetOpReturnsEmptyOptionalWhenOperatorNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("precondition: the operator must be absent", filter.hasOp());

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
    }

    @Test
    public void testGetOpMapsEverySupportedOperator() {
        Map<String, FilterOperator> expectedMappings = new LinkedHashMap<>();
        expectedMappings.put("EQUAL", FilterOperator.EQUAL);
        expectedMappings.put("ISA", FilterOperator.ISA);
        expectedMappings.put("DESCENDENTOF", FilterOperator.DESCENDENTOF);
        expectedMappings.put("ISNOTA", FilterOperator.ISNOTA);
        expectedMappings.put("REGEX", FilterOperator.REGEX);
        expectedMappings.put("IN", FilterOperator.IN);
        expectedMappings.put("NOTIN", FilterOperator.NOTIN);
        expectedMappings.put("GENERALIZES", FilterOperator.GENERALIZES);
        expectedMappings.put("EXISTS", FilterOperator.EXISTS);

        for (Map.Entry<String, FilterOperator> mapping : expectedMappings.entrySet()) {
            ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(ConceptSetFilterComponent.FilterOperator.valueOf(mapping.getKey()));

            ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

            assertEquals("Wrong mapping for operator '" + mapping.getKey() + "'",
                    Optional.of(mapping.getValue()), accessor.getOp());
        }
    }

    @Test
    public void testGetPropertyReturnsSetValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.of("code"), accessor.getProperty());
    }

    @Test
    public void testGetPropertyReturnsEmptyOptionalWhenPropertyNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("precondition", filter.hasProperty());

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getProperty());
    }

    @Test
    public void testGetValueReturnsSetValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("^\\p{Lu}.*$");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.of("^\\p{Lu}.*$"), accessor.getValue());
    }

    @Test
    public void testGetValueReturnsEmptyOptionalWhenValueNotSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("precondition", filter.hasValue());

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testAllGettersAgreeWithFullyPopulatedFilter() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.valueOf("ISNOTA"));
        filter.setProperty("coding");
        filter.setValue("http://example.org/cs#inactive");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.of(FilterOperator.ISNOTA), accessor.getOp());
        assertEquals(Optional.of("coding"), accessor.getProperty());
        assertEquals(Optional.of("http://example.org/cs#inactive"), accessor.getValue());
    }

    /* ------------------------------------------------------------------ */
    /* edge cases                                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetOpReturnsEmptyOptionalForNullLikeOperatorEnumValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.valueOf("NULL"));

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        // the "NULL" pseudo operator must never surface as a real FilterOperator
        assertEquals(Optional.empty(), accessor.getOp());
    }

    @Test
    public void testGetPropertyReturnsEmptyOptionalForEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getProperty());
    }

    @Test
    public void testGetValueReturnsEmptyOptionalForEmptyString() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testGetPropertyRevertsToAbsentAfterExplicitNullAssignment() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);
        assertEquals(Optional.of("code"), accessor.getProperty());

        filter.setProperty(null);

        assertEquals(Optional.empty(), accessor.getProperty());
    }

    @Test
    public void testGetValueRevertsToAbsentAfterExplicitNullAssignment() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("true");
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);
        assertEquals(Optional.of("true"), accessor.getValue());

        filter.setValue(null);

        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testGettersReturnValuesVerbatimIncludingSpecialCharacters() {
        String property = "http://hl7.org/fhir/ValueSet/administrative-gender|4.3.0";
        String value = "\"quoted\" & <tag> [1..*]";

        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(property);
        filter.setValue(value);

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.of(property), accessor.getProperty());
        assertEquals(Optional.of(value), accessor.getValue());
    }

    @Test
    public void testGettersAreIndependentOfEachOther() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("only-a-value");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.of("only-a-value"), accessor.getValue());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getOp());
    }

    @Test
    public void testAccessorReflectsLaterChangesOfTheWrappedFilter() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());

        filter.setOp(ConceptSetFilterComponent.FilterOperator.valueOf("REGEX"));
        filter.setProperty("code");
        filter.setValue("^A+$");

        assertEquals(Optional.of(FilterOperator.REGEX), accessor.getOp());
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertEquals(Optional.of("^A+$"), accessor.getValue());
    }

    @Test
    public void testAccessorsAroundDifferentFiltersAreIsolated() {
        ConceptSetFilterComponent first = new ConceptSetFilterComponent();
        first.setOp(ConceptSetFilterComponent.FilterOperator.valueOf("EQUAL"));
        first.setProperty("first-property");

        ConceptSetFilterComponent second = new ConceptSetFilterComponent();
        second.setValue("second-value");

        ConceptSetFilterComponentAccessorR4 firstAccessor = newAccessor(first);
        ConceptSetFilterComponentAccessorR4 secondAccessor = newAccessor(second);

        assertEquals(Optional.of(FilterOperator.EQUAL), firstAccessor.getOp());
        assertEquals(Optional.of("first-property"), firstAccessor.getProperty());
        assertEquals(Optional.empty(), firstAccessor.getValue());

        assertEquals(Optional.empty(), secondAccessor.getOp());
        assertEquals(Optional.empty(), secondAccessor.getProperty());
        assertEquals(Optional.of("second-value"), secondAccessor.getValue());
    }

    @Test
    public void testGettersReturnConsistentResultsOnRepeatedInvocations() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.valueOf("DESCENDENTOF"));
        filter.setProperty("code");
        filter.setValue("abc");

        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());
        assertEquals(accessor.getOp(), accessor.getOp());
        assertEquals(accessor.getProperty(), accessor.getProperty());
        assertEquals(accessor.getValue(), accessor.getValue());
    }

    /* ------------------------------------------------------------------ */
    /* exception / invalid input scenarios                                 */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorWithNullModelIsRejectedOrWrapperFailsFast() {
        ConceptSetFilterComponentAccessorR4 accessor;
        try {
            accessor = new ConceptSetFilterComponentAccessorR4(null, null);
        } catch (RuntimeException rejectedByHierarchy) {
            // acceptable: the accessor hierarchy validates its arguments
            return;
        }

        assertNotNull(accessor);
        try {
            accessor.getOp();
            fail("Expected a fail-fast NullPointerException for a missing filter component");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetOpFailsFastWhenWrappedFilterIsNull() {
        ConceptSetFilterComponentAccessorR4 accessor = accessorWithNullModel();

        try {
            accessor.getOp();
            fail("Expected a NullPointerException because no filter component is wrapped");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyFailsFastWhenWrappedFilterIsNull() {
        ConceptSetFilterComponentAccessorR4 accessor = accessorWithNullModel();

        try {
            accessor.getProperty();
            fail("Expected a NullPointerException because no filter component is wrapped");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetValueFailsFastWhenWrappedFilterIsNull() {
        ConceptSetFilterComponentAccessorR4 accessor = accessorWithNullModel();

        try {
            accessor.getValue();
            fail("Expected a NullPointerException because no filter component is wrapped");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* ------------------------------------------------------------------ */
    /* inherited contract methods (equals / hashCode / toString)           */
    /* ------------------------------------------------------------------ */

    @Test
    public void testEqualsIsReflexiveAndRejectsNullAndForeignInstances() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        ConceptSetFilterComponent otherFilter = new ConceptSetFilterComponent();
        otherFilter.setProperty("something-else");
        ConceptSetFilterComponentAccessorR4 otherAccessor = newAccessor(otherFilter);

        assertEquals(accessor, accessor);
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(otherAccessor));
        assertFalse(otherAccessor.equals(accessor));
    }

    @Test
    public void testHashCodeIsStableForAnUnchangedAccessor() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("stable");
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        int first = accessor.hashCode();
        int second = accessor.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testToStringIsProvidedByTheAccessorHierarchy() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor(filter);

        assertNotNull(accessor.toString());
    }
}
