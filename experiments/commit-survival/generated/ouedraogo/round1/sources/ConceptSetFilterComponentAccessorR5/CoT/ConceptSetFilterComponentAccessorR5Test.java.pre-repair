package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive JUnit 4 tests for {@link ConceptSetFilterComponentAccessorR5}.
 *
 * <p>All FHIR model objects are created through their real public constructors/setters, no
 * mocking framework is used. The only hand written collaborator is a trivial
 * {@link IAccessorCache} stub, because the accessor constructor requires a cache instance.</p>
 */
public class ConceptSetFilterComponentAccessorR5Test {

    /** Minimal, non-mocking cache implementation used to instantiate accessors. */
    private static final class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private static final IAccessorCache CACHE = new TestAccessorCache();

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ConceptSetFilterComponentAccessorR5 accessorOf(ConceptSetFilterComponent component) {
        return new ConceptSetFilterComponentAccessorR5(CACHE, component);
    }

    private static ConceptSetFilterComponent componentWithOp(ValueSet.ConceptSetFilterOperator operator) {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(operator);
        return component;
    }

    private static void assertOpMapping(ValueSet.ConceptSetFilterOperator fhirOperator, FilterOperator expected) {
        ConceptSetFilterComponent component = componentWithOp(fhirOperator);
        assertTrue("component must report an op for " + fhirOperator, component.hasOp());
        Optional<FilterOperator> actual = accessorOf(component).getOp();
        assertNotNull("getOp() must never return null", actual);
        assertTrue("getOp() must contain a value for " + fhirOperator, actual.isPresent());
        assertEquals(expected, actual.get());
    }

    // ------------------------------------------------------------------
    // 1) constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForGivenComponent() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = new ConceptSetFilterComponentAccessorR5(CACHE, component);

        assertNotNull(accessor);
    }

    @Test
    public void testAccessorImplementsFullAccessorHierarchy() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = accessorOf(component);

        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    // ------------------------------------------------------------------
    // 2) getOp()
    // ------------------------------------------------------------------

    @Test
    public void testGetOpReturnsEmptyOptionalWhenOpIsNotSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        assertFalse(component.hasOp());

        Optional<FilterOperator> op = accessorOf(component).getOp();

        assertNotNull(op);
        assertFalse(op.isPresent());
        assertEquals(Optional.empty(), op);
    }

    @Test
    public void testGetOpReturnsEqualOperator() {
        assertOpMapping(ValueSet.ConceptSetFilterOperator.EQUAL, FilterOperator.EQUAL);
    }

    @Test
    public void testGetOpReturnsIsaOperator() {
        assertOpMapping(ValueSet.ConceptSetFilterOperator.ISA, FilterOperator.ISA);
    }

    @Test
    public void testGetOpReturnsRegexOperator() {
        assertOpMapping(ValueSet.ConceptSetFilterOperator.REGEX, FilterOperator.REGEX);
    }

    @Test
    public void testGetOpReturnsNotInOperator() {
        assertOpMapping(ValueSet.ConceptSetFilterOperator.NOTIN, FilterOperator.NOTIN);
    }

    @Test
    public void testGetOpReturnsExistsOperator() {
        assertOpMapping(ValueSet.ConceptSetFilterOperator.EXISTS, FilterOperator.EXISTS);
    }

    @Test
    public void testGetOpMapsEverySupportedOperator() {
        assertOpMapping(ValueSet.ConceptSetFilterOperator.EQUAL, FilterOperator.EQUAL);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.ISA, FilterOperator.ISA);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.DESCENDENTOF, FilterOperator.DESCENDENTOF);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.ISNOTA, FilterOperator.ISNOTA);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.REGEX, FilterOperator.REGEX);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.IN, FilterOperator.IN);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.NOTIN, FilterOperator.NOTIN);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.GENERALIZES, FilterOperator.GENERALIZES);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.EXISTS, FilterOperator.EXISTS);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.CHILDOF, FilterOperator.CHILDOF);
        assertOpMapping(ValueSet.ConceptSetFilterOperator.DESCENDENTLEAF, FilterOperator.DESCENDENTLEAF);
    }

    // ------------------------------------------------------------------
    // 3) getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyReturnsWrappedValueWhenSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty("code");

        Optional<String> property = accessorOf(component).getProperty();

        assertNotNull(property);
        assertTrue(property.isPresent());
        assertEquals("code", property.get());
    }

    @Test
    public void testGetPropertyReturnsEmptyOptionalWhenNotSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        assertFalse(component.hasProperty());

        Optional<String> property = accessorOf(component).getProperty();

        assertNotNull(property);
        assertFalse(property.isPresent());
        assertEquals(Optional.empty(), property);
    }

    @Test
    public void testGetPropertyHandlesEmptyStringValue() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty("");

        Optional<String> property = accessorOf(component).getProperty();

        assertNotNull(property);
        if (component.hasProperty()) {
            assertTrue(property.isPresent());
            assertEquals("", property.get());
        } else {
            assertFalse(property.isPresent());
        }
    }

    @Test
    public void testGetPropertyPreservesSpecialCharacters() {
        String value = "code#fragment with spaces & symbols";
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty(value);

        Optional<String> property = accessorOf(component).getProperty();

        assertTrue(property.isPresent());
        assertEquals(value, property.get());
    }

    // ------------------------------------------------------------------
    // 4) getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsWrappedValueWhenSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP");

        Optional<String> value = accessorOf(component).getValue();

        assertNotNull(value);
        assertTrue(value.isPresent());
        assertEquals("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP", value.get());
    }

    @Test
    public void testGetValueReturnsEmptyOptionalWhenNotSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        assertFalse(component.hasValue());

        Optional<String> value = accessorOf(component).getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void testGetValueHandlesEmptyStringValue() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue("");

        Optional<String> value = accessorOf(component).getValue();

        assertNotNull(value);
        if (component.hasValue()) {
            assertTrue(value.isPresent());
            assertEquals("", value.get());
        } else {
            assertFalse(value.isPresent());
        }
    }

    @Test
    public void testGetValueReturnsBlankStringAsPresentValue() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue(" ");

        Optional<String> value = accessorOf(component).getValue();

        assertTrue(value.isPresent());
        assertEquals(" ", value.get());
    }

    // ------------------------------------------------------------------
    // 5) combined behaviour / integration
    // ------------------------------------------------------------------

    @Test
    public void testAllPropertiesOfFullyPopulatedComponent() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(ValueSet.ConceptSetFilterOperator.ISA);
        component.setProperty("code");
        component.setValue("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP");

        ConceptSetFilterComponentAccessorR5 accessor = accessorOf(component);

        assertEquals(Optional.of(FilterOperator.ISA), accessor.getOp());
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertEquals(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP"), accessor.getValue());
    }

    @Test
    public void testGettersAreIndependentWhenOnlyOpIsSet() {
        ConceptSetFilterComponent component = componentWithOp(ValueSet.ConceptSetFilterOperator.CHILDOF);

        ConceptSetFilterComponentAccessorR5 accessor = accessorOf(component);

        assertEquals(Optional.of(FilterOperator.CHILDOF), accessor.getOp());
        assertFalse(accessor.getProperty().isPresent());
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void testAccessorReflectsLaterChangesOfWrappedComponent() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = accessorOf(component);

        assertFalse(accessor.getOp().isPresent());
        assertFalse(accessor.getProperty().isPresent());
        assertFalse(accessor.getValue().isPresent());

        component.setProperty("code");
        assertEquals(Optional.of("code"), accessor.getProperty());

        component.setValue("urn:oid:1.2.276.0.76#110135");
        assertEquals(Optional.of("urn:oid:1.2.276.0.76#110135"), accessor.getValue());

        component.setOp(ValueSet.ConceptSetFilterOperator.DESCENDENTLEAF);
        assertEquals(Optional.of(FilterOperator.DESCENDENTLEAF), accessor.getOp());
    }

    @Test
    public void testAccessorsOnDifferentComponentsAreIndependent() {
        ConceptSetFilterComponent first = new ConceptSetFilterComponent();
        first.setOp(ValueSet.ConceptSetFilterOperator.EQUAL);
        first.setProperty("code");

        ConceptSetFilterComponent second = new ConceptSetFilterComponent();
        second.setOp(ValueSet.ConceptSetFilterOperator.REGEX);

        ConceptSetFilterComponentAccessorR5 firstAccessor = accessorOf(first);
        ConceptSetFilterComponentAccessorR5 secondAccessor = accessorOf(second);

        assertEquals(Optional.of(FilterOperator.EQUAL), firstAccessor.getOp());
        assertEquals(Optional.of("code"), firstAccessor.getProperty());
        assertFalse(firstAccessor.getValue().isPresent());

        assertEquals(Optional.of(FilterOperator.REGEX), secondAccessor.getOp());
        assertFalse(secondAccessor.getProperty().isPresent());
        assertFalse(secondAccessor.getValue().isPresent());
    }

    @Test
    public void testRepeatedInvocationsReturnConsistentResults() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(ValueSet.ConceptSetFilterOperator.IN);
        component.setProperty("system");
        component.setValue("http://snomed.info/sct");

        ConceptSetFilterComponentAccessorR5 accessor = accessorOf(component);

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(FilterOperator.IN), accessor.getOp());
            assertEquals(Optional.of("system"), accessor.getProperty());
            assertEquals(Optional.of("http://snomed.info/sct"), accessor.getValue());
        }
    }

    // ------------------------------------------------------------------
    // 6) edge cases / exception scenarios
    // ------------------------------------------------------------------

    @Test
    public void testGettersDoNotThrowWhenNothingIsSet() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = accessorOf(component);

        assertNotNull(accessor.getOp());
        assertNotNull(accessor.getProperty());
        assertNotNull(accessor.getValue());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedOptionalCannotBeModified() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty("code");

        accessorOf(component).getProperty().remove();
    }

    @Test
    public void testEqualsAndHashcodeContract() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(ValueSet.ConceptSetFilterOperator.ISNOTA);
        ConceptSetFilterComponentAccessorR5 accessor = accessorOf(component);

        int firstHash = accessor.hashCode();

        assertEquals(accessor, accessor);
        assertEquals(firstHash, accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertNotEquals(new Object(), accessor);
    }

    @Test
    public void testToStringIsAvailableForWrappedComponent() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(ValueSet.ConceptSetFilterOperator.GENERALIZES);

        String representation = accessorOf(component).toString();

        assertNotNull(representation);
    }

    @Test
    public void testChildrenAreAvailableThroughBaseAccessorApi() {
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty("code");

        ImmutableList<IPropertyAccessor> children = accessorOf(component).children();

        assertNotNull(children);
    }
}
