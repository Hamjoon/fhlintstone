package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR4B}.
 */
public class ConceptSetFilterComponentAccessorR4BTest {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    private ConceptSetFilterComponentAccessorR4B newAccessor(final ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4B(cache, filter);
    }

    @Test
    public void testConstructorCreatesWrapper() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertNotNull(accessor);
        assertTrue("accessor must implement the R4B concept set filter accessor",
                accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue("accessor must be a backbone element accessor",
                accessor instanceof IBackboneElementAccessor);
        assertNotSame(filter, accessor);
    }

    @Test
    public void testGetOpWithoutOp() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse("no operator must be reported", accessor.getOp().isPresent());
        assertEquals(Optional.empty(), accessor.getOp());
    }

    @Test
    public void testGetOpEqual() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.EQUAL);

        assertEquals(Optional.of(FilterOperator.EQUAL), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpIsA() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.ISA);

        assertEquals(Optional.of(FilterOperator.ISA), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpDescendentOf() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.DESCENDENTOF);

        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpIsNotA() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.ISNOTA);

        assertEquals(Optional.of(FilterOperator.ISNOTA), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpRegex() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.REGEX);

        assertEquals(Optional.of(FilterOperator.REGEX), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpIn() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.IN);

        assertEquals(Optional.of(FilterOperator.IN), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpNotIn() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.NOTIN);

        assertEquals(Optional.of(FilterOperator.NOTIN), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpGeneralizes() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.GENERALIZES);

        assertEquals(Optional.of(FilterOperator.GENERALIZES), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpExists() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.EXISTS);

        assertEquals(Optional.of(FilterOperator.EXISTS), newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpNullEnumValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.NULL);

        assertEquals("the NULL operator must not be mapped", Optional.empty(),
                newAccessor(filter).getOp());
    }

    @Test
    public void testGetOpFollowsUnderlyingModelChanges() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getOp());

        filter.setOp(ConceptSetFilterComponent.Op.DESCENDENTOF);
        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());

        filter.setOp(ConceptSetFilterComponent.Op.REGEX);
        assertEquals(Optional.of(FilterOperator.REGEX), accessor.getOp());
    }

    @Test
    public void testGetPropertyWithoutProperty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse("no property must be reported", accessor.getProperty().isPresent());
        assertEquals(Optional.empty(), accessor.getProperty());
    }

    @Test
    public void testGetProperty() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertEquals("repeated calls must be stable", Optional.of("code"), accessor.getProperty());
    }

    @Test
    public void testGetPropertyFollowsUnderlyingModelChanges() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        filter.setProperty("_id");
        assertEquals(Optional.of("_id"), accessor.getProperty());

        filter.setProperty("system");
        assertEquals(Optional.of("system"), accessor.getProperty());
    }

    @Test
    public void testGetValueWithoutValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse("no value must be reported", accessor.getValue().isPresent());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testGetValue() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("[A-Z]+");

        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);
        assertEquals(Optional.of("[A-Z]+"), accessor.getValue());
        assertEquals("repeated calls must be stable", Optional.of("[A-Z]+"), accessor.getValue());
    }

    @Test
    public void testGetValueFollowsUnderlyingModelChanges() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        filter.setValue("http://terminology.hl7.org/CodeSystem/v3-ActCode|AMB");
        assertEquals(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode|AMB"),
                accessor.getValue());

        filter.setValue("urn:oid:1.2.276.0.76|113031000");
        assertEquals(Optional.of("urn:oid:1.2.276.0.76|113031000"), accessor.getValue());
    }

    @Test
    public void testOnlyOperatorSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.ISNOTA);
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(Optional.of(FilterOperator.ISNOTA), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testOnlyPropertySet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("display");
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.of("display"), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testOnlyValueSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("true");
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.of("true"), accessor.getValue());
    }

    @Test
    public void testAllElementsSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.IN);
        filter.setProperty("_id");
        filter.setValue("http://example.com|abc, http://example.com|def");

        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(Optional.of(FilterOperator.IN), accessor.getOp());
        assertEquals(Optional.of("_id"), accessor.getProperty());
        assertEquals(Optional.of("http://example.com|abc, http://example.com|def"),
                accessor.getValue());
    }

    @Test
    public void testTwoAccessorsOnSameModelAreIndependent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4B first = newAccessor(filter);
        ConceptSetFilterComponentAccessorR4B second = newAccessor(filter);

        filter.setOp(ConceptSetFilterComponent.Op.GENERALIZES);
        filter.setProperty("concept");
        filter.setValue("urn:oid:1.2.3");

        assertEquals(second.getOp(), first.getOp());
        assertEquals(second.getProperty(), first.getProperty());
        assertEquals(second.getValue(), first.getValue());
        assertEquals(Optional.of(FilterOperator.GENERALIZES), first.getOp());
    }
}
