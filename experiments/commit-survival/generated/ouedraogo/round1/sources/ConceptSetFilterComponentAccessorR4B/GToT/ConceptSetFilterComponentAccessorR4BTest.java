package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ConceptSetFilterComponentAccessorR4B}.
 *
 * <p>Covers the constructor, {@code getOp()}, {@code getProperty()} and {@code getValue()}
 * including happy paths, boundary values and the graceful-degradation ("error") scenarios.
 *
 * <p>The class under test is always instantiated for real and always wraps a real
 * {@link ValueSet.ConceptSetFilterComponent}; only the mandatory {@link IAccessorCache}
 * collaborator (an interface with no public implementation in the API surface) is stubbed.
 */
public class ConceptSetFilterComponentAccessorR4BTest {

    private static final String PROPERTY_URI = "http://hl7.org/fhir/concept-properties#status";

    private IAccessorCache cache;
    private ValueSet.ConceptSetFilterComponent filter;
    private ConceptSetFilterComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.filter = newFilter();
        this.accessor = newAccessor(this.filter);
    }

    // ------------------------------------------------------------------ helpers

    private static ValueSet.ConceptSetFilterComponent newFilter() {
        return new ValueSet.ConceptSetFilterComponent();
    }

    private ConceptSetFilterComponentAccessorR4B newAccessor(
            ValueSet.ConceptSetFilterComponent component) {
        return new ConceptSetFilterComponentAccessorR4B(cache, component);
    }

    private static String repeating(char c, int length) {
        final StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    // ============================================================ constructor

    @Test
    public void accessorIsWiredIntoTheExpectedTypeHierarchy() {
        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, instanceOf(ConceptSetFilterComponentAccessorR4B.class));
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
        assertThat(accessor, instanceOf(IConceptSetFilterComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
    }

    @Test
    public void constructorProducesWorkingAccessorForAnEmptyElement() {
        ValueSet.ConceptSetFilterComponent empty = newFilter();

        ConceptSetFilterComponentAccessorR4B subject = newAccessor(empty);

        assertNotNull(subject);
        // nothing set yet -> every accessor degrades gracefully
        assertEquals(Optional.empty(), subject.getOp());
        assertEquals(Optional.empty(), subject.getProperty());
        assertEquals(Optional.empty(), subject.getValue());
    }

    @Test
    public void accessorReadsStraightFromTheWrappedElement() {
        ValueSet.ConceptSetFilterComponent component = newFilter();
        ConceptSetFilterComponentAccessorR4B subject = newAccessor(component);

        // late mutations of the wrapped element must be visible (accessor caches nothing)
        assertEquals(Optional.empty(), subject.getOp());
        component.setOp(ValueSet.ConceptSetFilterOperator.ISNOTA);
        assertEquals(Optional.of(FilterOperator.ISNOTA), subject.getOp());

        component.setProperty(PROPERTY_URI);
        assertEquals(Optional.of(PROPERTY_URI), subject.getProperty());

        component.setValue("42");
        assertEquals(Optional.of("42"), subject.getValue());
    }

    // ================================================================== getOp

    @Test
    public void getOpReturnsEmptyOptionalWhenOperatorIsNotSet() {
        assertFalse("precondition", filter.hasOp());

        assertEquals(Optional.empty(), accessor.getOp());
        assertThat(accessor.getOp(), is(Optional.<FilterOperator>empty()));
        assertFalse(accessor.getOp().isPresent());
    }

    @Test
    public void getOpMapsEveryOperatorKnownToTheWrappedElement() {
        final Map<ValueSet.ConceptSetFilterOperator, FilterOperator> expected =
                new LinkedHashMap<>();
        expected.put(ValueSet.ConceptSetFilterOperator.EQUAL, FilterOperator.EQUAL);
        expected.put(ValueSet.ConceptSetFilterOperator.ISA, FilterOperator.ISA);
        expected.put(ValueSet.ConceptSetFilterOperator.DESCENDENTOF, FilterOperator.DESCENDENTOF);
        expected.put(ValueSet.ConceptSetFilterOperator.ISNOTA, FilterOperator.ISNOTA);
        expected.put(ValueSet.ConceptSetFilterOperator.REGEX, FilterOperator.REGEX);
        expected.put(ValueSet.ConceptSetFilterOperator.IN, FilterOperator.IN);
        expected.put(ValueSet.ConceptSetFilterOperator.NOTIN, FilterOperator.NOTIN);
        expected.put(ValueSet.ConceptSetFilterOperator.GENERALIZES, FilterOperator.GENERALIZES);
        expected.put(ValueSet.ConceptSetFilterOperator.EXISTS, FilterOperator.EXISTS);

        for (Map.Entry<ValueSet.ConceptSetFilterOperator, FilterOperator> entry : expected.entrySet()) {
            ValueSet.ConceptSetFilterComponent component = newFilter();
            component.setOp(entry.getKey());

            assertTrue("precondition: element reports hasOp()", component.hasOp());

            ConceptSetFilterComponentAccessorR4B subject = newAccessor(component);
            assertEquals("mapping for " + entry.getKey(),
                    Optional.of(entry.getValue()), subject.getOp());
        }
    }

    @Test
    public void getOpReturnsEmptyOptionalForTheNullOperatorConstant() {
        filter.setOp(ValueSet.ConceptSetFilterOperator.NULL);

        // HAPI treats the NULL constant as "set", yet the accessor maps it to empty
        assertTrue("precondition: element reports hasOp()", filter.hasOp());
        assertEquals(Optional.empty(), accessor.getOp());
        assertThat(accessor.getOp(), is(Optional.<FilterOperator>empty()));
    }

    @Test
    public void getOpNeverYieldsChildOfOrDescendentLeaf() {
        for (ValueSet.ConceptSetFilterOperator op : ValueSet.ConceptSetFilterOperator.values()) {
            ValueSet.ConceptSetFilterComponent component = newFilter();
            component.setOp(op);
            ConceptSetFilterComponentAccessorR4B subject = newAccessor(component);

            Optional<FilterOperator> result = subject.getOp();
            if (result.isPresent()) {
                assertThat(result.get(), not(equalTo(FilterOperator.CHILDOF)));
                assertThat(result.get(), not(equalTo(FilterOperator.DESCENDENTLEAF)));
            } else {
                // the only unmapped constant of the wrapped enum is NULL
                assertThat(op, equalTo(ValueSet.ConceptSetFilterOperator.NULL));
            }
        }
    }

    @Test
    public void getOpFollowsTheLatestOperatorAssignment() {
        filter.setOp(ValueSet.ConceptSetFilterOperator.EQUAL);
        assertEquals(Optional.of(FilterOperator.EQUAL), accessor.getOp());

        filter.setOp(ValueSet.ConceptSetFilterOperator.IN);
        assertEquals(Optional.of(FilterOperator.IN), accessor.getOp());

        filter.setOp(null);
        assertEquals(Optional.empty(), accessor.getOp());
    }

    @Test
    public void getOpIsIdempotent() {
        filter.setOp(ValueSet.ConceptSetFilterOperator.REGEX);

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(FilterOperator.REGEX), accessor.getOp());
        }
    }

    // ============================================================= getProperty

    @Test
    public void getPropertyReturnsWrappedValueWhenSet() {
        filter.setProperty(PROPERTY_URI);

        assertTrue("precondition", filter.hasProperty());
        assertEquals(Optional.of(PROPERTY_URI), accessor.getProperty());
        assertThat(accessor.getProperty(), is(Optional.<String>of(PROPERTY_URI)));
    }

    @Test
    public void getPropertyReturnsEmptyOptionalWhenNotSet() {
        assertFalse("precondition", filter.hasProperty());

        assertEquals(Optional.empty(), accessor.getProperty());
        assertFalse(accessor.getProperty().isPresent());
    }

    // =============================================================== getValue

    @Test
    public void getValueReturnsWrappedValueWhenSet() {
        filter.setValue("urn:oid:2.16.840.1.113883.2.4.2");

        assertTrue("precondition", filter.hasValue());
        assertEquals(Optional.of("urn:oid:2.16.840.1.113883.2.4.2"), accessor.getValue());
        assertThat(accessor.getValue(), is(Optional.<String>of("urn:oid:2.16.840.1.113883.2.4.2")));
    }

    @Test
    public void getValueReturnsEmptyOptionalWhenNotSet() {
        assertFalse("precondition", filter.hasValue());

        assertEquals(Optional.empty(), accessor.getValue());
        assertFalse(accessor.getValue().isPresent());
    }

    // ================================================ typical end-to-end usage

    @Test
    public void fullyPopulatedFilterComponentExposesAllThreeProperties() {
        filter.setOp(ValueSet.ConceptSetFilterOperator.DESCENDENTOF);
        filter.setProperty(PROPERTY_URI);
        filter.setValue("active");

        // accessed through the interface, as consumers do
        IConceptSetFilterComponentAccessor subject = accessor;

        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), subject.getOp());
        assertEquals(Optional.of(PROPERTY_URI), subject.getProperty());
        assertEquals(Optional.of("active"), subject.getValue());
    }

    // ===================================================== edge cases & errors

    @Test
    public void emptyStringPropertyIsStillReportedAsPresent() {
        filter.setProperty("");

        assertTrue("HAPI's hasProperty() is a null check, not a blank check", filter.hasProperty());
        assertEquals(Optional.of(""), accessor.getProperty());
    }

    @Test
    public void blankPropertyIsStillReportedAsPresent() {
        filter.setProperty(" \t ");

        assertEquals(Optional.of(" \t "), accessor.getProperty());
    }

    @Test
    public void emptyStringValueIsStillReportedAsPresent() {
        filter.setValue("");

        assertTrue(filter.hasValue());
        assertEquals(Optional.of(""), accessor.getValue());
    }

    @Test
    public void specialCharactersAndUnicodeArePreservedVerbatim() {
        final String regex = "^[a-zA-Z0-9_\\-\\.]+$";
        final String unicode = "äöüß – 日本語 ✓";

        filter.setOp(ValueSet.ConceptSetFilterOperator.REGEX);
        filter.setProperty("http://hl7.org/fhir/concept-properties#description");
        filter.setValue(regex);

        assertEquals(Optional.of(FilterOperator.REGEX), accessor.getOp());
        assertEquals(Optional.of("http://hl7.org/fhir/concept-properties#description"),
                accessor.getProperty());
        assertEquals(Optional.of(regex), accessor.getValue());

        filter.setValue(unicode);
        assertEquals(Optional.of(unicode), accessor.getValue());
    }

    @Test
    public void veryLongValueIsReturnedUnchanged() {
        final String longValue = repeating('x', 8192);
        filter.setValue(longValue);

        assertEquals(Optional.of(longValue), accessor.getValue());
        assertEquals(longValue.length(), accessor.getValue().get().length());
    }

    @Test
    public void partiallyPopulatedComponentOnlyReportsWhatIsSet() {
        filter.setValue("1234"); // op and property stay unset

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.of("1234"), accessor.getValue());
    }

    @Test
    public void clearingValuesRestoresTheEmptyOptionals() {
        filter.setOp(ValueSet.ConceptSetFilterOperator.ISA);
        filter.setProperty(PROPERTY_URI);
        filter.setValue("yes");

        assertEquals(Optional.of(FilterOperator.ISA), accessor.getOp());
        assertEquals(Optional.of(PROPERTY_URI), accessor.getProperty());
        assertEquals(Optional.of("yes"), accessor.getValue());

        filter.setOp(null);
        filter.setProperty(null);
        filter.setValue(null);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void accessorsSharingACacheStayIndependent() {
        ValueSet.ConceptSetFilterComponent other = newFilter();
        ConceptSetFilterComponentAccessorR4B second = newAccessor(other);

        filter.setOp(ValueSet.ConceptSetFilterOperator.EXISTS);
        filter.setProperty(PROPERTY_URI);

        second.setValue("other");

        assertEquals(Optional.of(FilterOperator.EXISTS), accessor.getOp());
        assertEquals(Optional.of(PROPERTY_URI), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());

        assertEquals(Optional.empty(), second.getOp());
        assertEquals(Optional.empty(), second.getProperty());
        assertEquals(Optional.of("other"), second.getValue());
    }

    /**
     * Error scenario replacement: the accessor performs no input validation, so the only
     * guaranteed behaviour on "bad" input is graceful degradation - no exception may escape
     * and every unset field must yield an empty {@link Optional}.
     */
    @Test
    public void gettersDegradeGracefullyInsteadOfThrowing() {
        Optional<FilterOperator> op = Optional.empty();
        Optional<String> property = Optional.empty();
        Optional<String> value = Optional.empty();

        try {
            op = accessor.getOp();
            property = accessor.getProperty();
            value = accessor.getValue();
        } catch (RuntimeException e) {
            fail("accessors must not throw on unset fields, but threw: " + e);
        }

        assertFalse(op.isPresent());
        assertFalse(property.isPresent());
        assertFalse(value.isPresent());
    }
}

*(helper `fail` comes from `org.junit.Assert.*`; add `import static org.junit.Assert.fail;` when the wildcard import is expanded).*

