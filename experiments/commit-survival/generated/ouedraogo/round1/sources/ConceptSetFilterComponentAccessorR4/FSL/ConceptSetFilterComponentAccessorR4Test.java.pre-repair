package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR4}.
 */
public class ConceptSetFilterComponentAccessorR4Test {

    /**
     * Creates a wrapper around the given component. The cache is not used by the
     * methods under test, therefore no cache instance is required here.
     */
    private static ConceptSetFilterComponentAccessorR4 accessorOf(final ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4((IAccessorCache) null, filter);
    }

    private static void assertOpMapping(final ConceptSetFilterComponent.ConceptFilterOperator conceptOp,
            final FilterOperator expected) {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(conceptOp);

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertTrue("expected an op to be present", accessor.getOp().isPresent());
        assertEquals(expected, accessor.getOp().get());
        assertEquals(Optional.of(expected), accessor.getOp());
    }

    @Test
    public void testConstructorWrapsGivenComponent() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.Accessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testGetOpOnEmptyComponent() {
        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(new ConceptSetFilterComponent());

        final Optional<FilterOperator> op = accessor.getOp();

        assertNotNull(op);
        assertFalse(op.isPresent());
        assertEquals(Optional.empty(), op);
    }

    @Test
    public void testGetOpMapsEqual() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.EQUAL, FilterOperator.EQUAL);
    }

    @Test
    public void testGetOpMapsIsA() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.ISA, FilterOperator.ISA);
    }

    @Test
    public void testGetOpMapsDescendentOf() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.DESCENDENTOF,
                FilterOperator.DESCENDENTOF);
    }

    @Test
    public void testGetOpMapsIsNotA() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.ISNOTA, FilterOperator.ISNOTA);
    }

    @Test
    public void testGetOpMapsRegex() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.REGEX, FilterOperator.REGEX);
    }

    @Test
    public void testGetOpMapsIn() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.IN, FilterOperator.IN);
    }

    @Test
    public void testGetOpMapsNotIn() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.NOTIN, FilterOperator.NOTIN);
    }

    @Test
    public void testGetOpMapsGeneralizes() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.GENERALIZES,
                FilterOperator.GENERALIZES);
    }

    @Test
    public void testGetOpMapsExists() {
        assertOpMapping(ConceptSetFilterComponent.ConceptFilterOperator.EXISTS, FilterOperator.EXISTS);
    }

    @Test
    public void testGetOpNeverYieldsUnmappedOperators() {
        // CHILDOF and DESCENDENTLEAF exist in FilterOperator but cannot be produced
        // by this accessor, since the wrapped component has no matching values.
        final ConceptSetFilterComponent[] filters = new ConceptSetFilterComponent[] {
            new ConceptSetFilterComponent(),
            buildFilter(ConceptSetFilterComponent.ConceptFilterOperator.EQUAL, "p", "v"),
            buildFilter(ConceptSetFilterComponent.ConceptFilterOperator.IN, null, null),
            buildFilter(ConceptSetFilterComponent.ConceptFilterOperator.NOTIN, null, null)
        };

        for (final ConceptSetFilterComponent filter : filters) {
            final Optional<FilterOperator> op = accessorOf(filter).getOp();
            if (op.isPresent()) {
                assertFalse(op.get() == FilterOperator.CHILDOF);
                assertFalse(op.get() == FilterOperator.DESCENDENTLEAF);
            }
        }
    }

    @Test
    public void testGetOpEmptyAfterResetToNull() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.ConceptFilterOperator.REGEX);
        assertEquals(Optional.of(FilterOperator.REGEX), accessorOf(filter).getOp());

        filter.setOp(null);
        assertEquals(Optional.empty(), accessorOf(filter).getOp());
    }

    @Test
    public void testGetPropertyOnEmptyComponent() {
        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(new ConceptSetFilterComponent());

        final Optional<String> property = accessor.getProperty();

        assertNotNull(property);
        assertFalse(property.isPresent());
        assertEquals(Optional.empty(), property);
    }

    @Test
    public void testGetPropertyWithValue() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertTrue(accessor.getProperty().isPresent());
        assertEquals("code", accessor.getProperty().get());
        assertEquals(Optional.of("code"), accessor.getProperty());
    }

    @Test
    public void testGetPropertyWithUrlLikeValue() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("http://hl7.org/fhir/concept-properties#deprecated");

        assertEquals(Optional.of("http://hl7.org/fhir/concept-properties#deprecated"),
                accessorOf(filter).getProperty());
    }

    @Test
    public void testGetPropertyEmptyAfterResetToNull() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        assertEquals(Optional.of("code"), accessorOf(filter).getProperty());

        filter.setProperty(null);
        assertEquals(Optional.empty(), accessorOf(filter).getProperty());
    }

    @Test
    public void testGetValueOnEmptyComponent() {
        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(new ConceptSetFilterComponent());

        final Optional<String> value = accessor.getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void testGetValueWithValue() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("urn:uuid:12148a89-8eb8-4c05-bf0b-9a5b7fc4d298");

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertTrue(accessor.getValue().isPresent());
        assertEquals("urn:uuid:12148a89-8eb8-4c05-bf0b-9a5b7fc4d298", accessor.getValue().get());
        assertEquals(Optional.of("urn:uuid:12148a89-8eb8-4c05-bf0b-9a5b7fc4d298"), accessor.getValue());
    }

    @Test
    public void testGetValueWithSpecialCharacters() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("[A-Za-z]+\\d{4}");

        assertEquals(Optional.of("[A-Za-z]+\\d{4}"), accessorOf(filter).getValue());
    }

    @Test
    public void testGetValueEmptyAfterResetToNull() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("abc");
        assertEquals(Optional.of("abc"), accessorOf(filter).getValue());

        filter.setValue(null);
        assertEquals(Optional.empty(), accessorOf(filter).getValue());
    }

    @Test
    public void testAllPropertiesTogether() {
        final ConceptSetFilterComponent filter = buildFilter(
                ConceptSetFilterComponent.ConceptFilterOperator.DESCENDENTOF, "status", "active");

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());
        assertEquals(Optional.of("status"), accessor.getProperty());
        assertEquals(Optional.of("active"), accessor.getValue());
    }

    @Test
    public void testOnlyValueSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("active");

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.of("active"), accessor.getValue());
    }

    @Test
    public void testOnlyPropertySet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("status");

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.of("status"), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testOnlyOpSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.ConceptFilterOperator.ISA);

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertEquals(Optional.of(FilterOperator.ISA), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testRepeatedCallsAreStable() {
        final ConceptSetFilterComponent filter = buildFilter(
                ConceptSetFilterComponent.ConceptFilterOperator.NOTIN, "name", "foo");

        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertEquals(Optional.of(FilterOperator.NOTIN), accessor.getOp());
        assertEquals(Optional.of(FilterOperator.NOTIN), accessor.getOp());
        assertEquals(Optional.of("name"), accessor.getProperty());
        assertEquals(Optional.of("name"), accessor.getProperty());
        assertEquals(Optional.of("foo"), accessor.getValue());
        assertEquals(Optional.of("foo"), accessor.getValue());
    }

    @Test
    public void testAccessorReflectsChangesOfWrappedComponent() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 accessor = accessorOf(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());

        filter.setOp(ConceptSetFilterComponent.ConceptFilterOperator.EQUAL);
        filter.setProperty("value");
        filter.setValue("#deprecated");

        assertEquals(Optional.of(FilterOperator.EQUAL), accessor.getOp());
        assertEquals(Optional.of("value"), accessor.getProperty());
        assertEquals(Optional.of("#deprecated"), accessor.getValue());
    }

    @Test
    public void testTwoAccessorsOnSameComponentAgree() {
        final ConceptSetFilterComponent filter = buildFilter(
                ConceptSetFilterComponent.ConceptFilterOperator.IN, "code", "1234");

        final ConceptSetFilterComponentAccessorR4 first = accessorOf(filter);
        final ConceptSetFilterComponentAccessorR4 second = accessorOf(filter);

        assertEquals(first.getOp(), second.getOp());
        assertEquals(first.getProperty(), second.getProperty());
        assertEquals(first.getValue(), second.getValue());
        assertEquals(Optional.of("1234"), second.getValue());
    }

    private static ConceptSetFilterComponent buildFilter(
            final ConceptSetFilterComponent.ConceptFilterOperator op,
            final String property,
            final String value) {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(op);
        if (property != null) {
            filter.setProperty(property);
        }
        if (value != null) {
            filter.setValue(value);
        }
        return filter;
    }
}
