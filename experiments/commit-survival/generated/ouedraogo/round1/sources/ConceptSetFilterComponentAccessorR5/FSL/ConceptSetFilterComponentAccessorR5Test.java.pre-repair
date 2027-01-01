
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetConceptOperator;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR5}.
 */
public class ConceptSetFilterComponentAccessorR5Test {

    /**
     * Builds an accessor around the given filter component. The cache is not used by the
     * accessors under test, therefore no (mocked) cache instance is required here.
     */
    private static ConceptSetFilterComponentAccessorR5 accessorOf(final ConceptSetFilterComponent filter) {
        final IAccessorCache unusedCache = null;
        return new ConceptSetFilterComponentAccessorR5(unusedCache, filter);
    }

    private static ConceptSetFilterComponent emptyFilter() {
        return new ConceptSetFilterComponent();
    }

    // ------------------------------------------------------------------
    // construction / typing
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesTypedAccessor() {
        final ConceptSetFilterComponent filter = emptyFilter();
        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR5);
    }

    @Test
    public void testEmptyFilterHasNothingSet() {
        final ConceptSetFilterComponent filter = emptyFilter();
        assertFalse(filter.hasOp());
        assertFalse(filter.hasProperty());
        assertFalse(filter.hasValue());

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    // ------------------------------------------------------------------
    // getOp()
    // ------------------------------------------------------------------

    @Test
    public void testGetOpEmptyIfNotSet() {
        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(emptyFilter());
        final Optional<FilterOperator> op = accessor.getOp();

        assertNotNull(op);
        assertFalse(op.isPresent());
        assertEquals(Optional.empty(), op);
    }

    @Test
    public void testGetOpReturnsEmptyAfterOpRemoved() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.EQUAL);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.EQUAL), accessor.getOp());

        filter.setOp(null);
        assertFalse(filter.hasOp());
        assertEquals(Optional.empty(), accessor.getOp());
    }

    @Test
    public void testGetOpEqual() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.EQUAL);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertTrue(accessor.getOp().isPresent());
        assertEquals(FilterOperator.EQUAL, accessor.getOp().get());
    }

    @Test
    public void testGetOpIsA() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.ISA);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.ISA), accessor.getOp());
    }

    @Test
    public void testGetOpIsNotA() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.ISNOTA);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.ISNOTA), accessor.getOp());
    }

    @Test
    public void testGetOpDescendentOf() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.DESCENDENTOF);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());
    }

    @Test
    public void testGetOpDescendentLeaf() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.DESCENDENTLEAF);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.DESCENDENTLEAF), accessor.getOp());
    }

    @Test
    public void testGetOpIn() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.IN);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.IN), accessor.getOp());
    }

    @Test
    public void testGetOpNotIn() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.NOTIN);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.NOTIN), accessor.getOp());
    }

    @Test
    public void testGetOpGeneralizes() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.GENERALIZES);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.GENERALIZES), accessor.getOp());
    }

    @Test
    public void testGetRegex() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.REGEX);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.REGEX), accessor.getOp());
    }

    @Test
    public void testGetExists() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.EXISTS);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.EXISTS), accessor.getOp());
    }

    @Test
    public void testGetChildOf() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.CHILDOF);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.of(FilterOperator.CHILDOF), accessor.getOp());
    }

    @Test
    public void testGetOpMapsEveryHapiOperatorToItsCounterpart() {
        final ValueSetConceptOperator[] hapiOperators = ValueSetConceptOperator.values();
        final FilterOperator[] expected = new FilterOperator[hapiOperators.length];
        for (int i = 0; i < hapiOperators.length; i++) {
            expected[i] = FilterOperator.fromString(hapiOperators[i].toString());
        }

        for (int i = 0; i < hapiOperators.length; i++) {
            final ConceptSetFilterComponent filter = emptyFilter();
            filter.setOp(hapiOperators[i]);

            final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
            final Optional<FilterOperator> actual = accessor.getOp();

            assertTrue("op must be present for " + hapiOperators[i], actual.isPresent());
            assertEquals(expected[i], actual.get());
        }
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyEmptyIfNotSet() {
        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(emptyFilter());
        final Optional<String> property = accessor.getProperty();

        assertNotNull(property);
        assertFalse(property.isPresent());
        assertEquals(Optional.empty(), property);
    }

    @Test
    public void testGetPropertyPresent() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setProperty("#code");

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertTrue(accessor.getProperty().isPresent());
        assertEquals(Optional.of("#code"), accessor.getProperty());
        assertEquals("#code", accessor.getProperty().get());
    }

    @Test
    public void testGetPropertyReflectsChangesOnWrappedElement() {
        final ConceptSetFilterComponent filter = emptyFilter();
        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.empty(), accessor.getProperty());

        filter.setProperty("value");
        assertEquals(Optional.of("value"), accessor.getProperty());

        filter.setProperty("");
        assertTrue(filter.hasProperty());
        assertEquals(Optional.of(""), accessor.getProperty());

        filter.setProperty(null);
        assertFalse(filter.hasProperty());
        assertEquals(Optional.empty(), accessor.getProperty());
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueEmptyIfNotSet() {
        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(emptyFilter());
        final Optional<String> value = accessor.getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void testGetValuePresent() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setValue("urn:oid:1.2.3");

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertTrue(accessor.getValue().isPresent());
        assertEquals(Optional.of("urn:oid:1.2.3"), accessor.getValue());
        assertEquals("urn:oid:1.2.3", accessor.getValue().get());
    }

    @Test
    public void testGetValueReflectsChangesOnWrappedElement() {
        final ConceptSetFilterComponent filter = emptyFilter();
        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);
        assertEquals(Optional.empty(), accessor.getValue());

        filter.setValue("abc");
        assertEquals(Optional.of("abc"), accessor.getValue());

        filter.setValue("");
        assertTrue(filter.hasValue());
        assertEquals(Optional.of(""), accessor.getValue());

        filter.setValue(null);
        assertFalse(filter.hasValue());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    // ------------------------------------------------------------------
    // combination of all properties
    // ------------------------------------------------------------------

    @Test
    public void testAllPropertiesTogether() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.DESCENDENTOF);
        filter.setProperty("#code");
        filter.setValue("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP");

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);

        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());
        assertEquals(Optional.of("#code"), accessor.getProperty());
        assertEquals(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP"), accessor.getValue());
    }

    @Test
    public void testOnlyValueSet() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setValue("some-value");

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.of("some-value"), accessor.getValue());
    }

    @Test
    public void testOnlyPropertySet() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setProperty("#code");

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.of("#code"), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testOnlyOpSet() {
        final ConceptSetFilterComponent filter = emptyFilter();
        filter.setOp(ValueSetConceptOperator.REGEX);

        final ConceptSetFilterComponentAccessorR5 accessor = accessorOf(filter);

        assertEquals(Optional.of(FilterOperator.REGEX), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    // ------------------------------------------------------------------
    // identity behaviour (accessors wrap distinct model elements)
    // ------------------------------------------------------------------

    @Test
    public void testSeparateAccessorsWrapSeparateElements() {
        final ConceptSetFilterComponent first = emptyFilter();
        first.setProperty("a");
        final ConceptSetFilterComponent second = emptyFilter();
        second.setProperty("b");

        final ConceptSetFilterComponentAccessorR5 firstAccessor = accessorOf(first);
        final ConceptSetFilterComponentAccessorR5 secondAccessor = accessorOf(second);

        assertNotSame(firstAccessor, secondAccessor);
        assertEquals(Optional.of("a"), firstAccessor.getProperty());
        assertEquals(Optional.of("b"), secondAccessor.getProperty());

        // the same accessor is stable
        assertEquals(firstAccessor, firstAccessor);
    }
}
