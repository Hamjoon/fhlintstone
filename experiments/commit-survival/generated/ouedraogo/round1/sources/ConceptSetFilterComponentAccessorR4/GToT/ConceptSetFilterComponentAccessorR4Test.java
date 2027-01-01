
package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link ConceptSetFilterComponentAccessorR4}.
 *
 * <p>The accessor is a thin, read-only view onto a HAPI FHIR R4
 * {@link ConceptSetFilterComponent}: every attribute is reported through an {@link Optional}
 * that is empty whenever the underlying model reports the attribute as "not present".
 *
 * <p>{@link IAccessorCache} has no publicly constructible implementation in the API surface
 * under test and is never used by the methods exercised here, therefore a Mockito stub is used
 * purely to satisfy the constructor contract. All model objects are real instances.
 */
public class ConceptSetFilterComponentAccessorR4Test {

    /**
     * Every operator known to the R4 model that the accessor maps onto a
     * {@link FilterOperator}. The accessor's switch statement additionally handles the
     * {@code NULL} sentinel, which is covered separately.
     */
    private static final ConceptSetFilterComponent.FilterOperator[] MAPPED_OPERATORS = {
            ConceptSetFilterComponent.FilterOperator.EQUAL,
            ConceptSetFilterComponent.FilterOperator.ISA,
            ConceptSetFilterComponent.FilterOperator.DESCENDENTOF,
            ConceptSetFilterComponent.FilterOperator.ISNOTA,
            ConceptSetFilterComponent.FilterOperator.REGEX,
            ConceptSetFilterComponent.FilterOperator.IN,
            ConceptSetFilterComponent.FilterOperator.NOTIN,
            ConceptSetFilterComponent.FilterOperator.GENERALIZES,
            ConceptSetFilterComponent.FilterOperator.EXISTS};

    private IAccessorCache cache;
    private ConceptSetFilterComponent filter;
    private ConceptSetFilterComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.filter = new ConceptSetFilterComponent();
        this.accessor = new ConceptSetFilterComponentAccessorR4(this.cache, this.filter);
    }

    /**
     * Builds a real accessor around a real model object; {@code null} arguments simply leave the
     * corresponding attribute unset in the model.
     */
    private static ConceptSetFilterComponentAccessorR4 accessorFor(
            final ConceptSetFilterComponent.FilterOperator op, final String property, final String value) {
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setOp(op);
        component.setProperty(property);
        component.setValue(value);
        return new ConceptSetFilterComponentAccessorR4(Mockito.mock(IAccessorCache.class), component);
    }

    // -----------------------------------------------------------------------------------------
    // constructor
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorWrapsFilterAndImplementsTheAccessorContracts() {
        assertNotNull(this.accessor);
        assertTrue(this.accessor instanceof ConceptSetFilterComponentAccessorR4);
        assertTrue(this.accessor instanceof BackboneElementAccessorR4);
        assertTrue(this.accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IAccessor);

        // a freshly created model carries none of the three attributes
        final IConceptSetFilterComponentAccessor typed = this.accessor;
        assertEquals(Optional.empty(), typed.getOp());
        assertEquals(Optional.empty(), typed.getProperty());
        assertEquals(Optional.empty(), typed.getValue());
    }

    // -----------------------------------------------------------------------------------------
    // getOp()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetOpMapsEverySupportedOperatorOntoItsCounterpart() {
        final Map<ConceptSetFilterComponent.FilterOperator, FilterOperator> expected =
                new LinkedHashMap<>();
        expected.put(ConceptSetFilterComponent.FilterOperator.EQUAL, FilterOperator.EQUAL);
        expected.put(ConceptSetFilterComponent.FilterOperator.ISA, FilterOperator.ISA);
        expected.put(ConceptSetFilterComponent.FilterOperator.DESCENDENTOF, FilterOperator.DESCENDENTOF);
        expected.put(ConceptSetFilterComponent.FilterOperator.ISNOTA, FilterOperator.ISNOTA);
        expected.put(ConceptSetFilterComponent.FilterOperator.REGEX, FilterOperator.REGEX);
        expected.put(ConceptSetFilterComponent.FilterOperator.IN, FilterOperator.IN);
        expected.put(ConceptSetFilterComponent.FilterOperator.NOTIN, FilterOperator.NOTIN);
        expected.put(ConceptSetFilterComponent.FilterOperator.GENERALIZES, FilterOperator.GENERALIZES);
        expected.put(ConceptSetFilterComponent.FilterOperator.EXISTS, FilterOperator.EXISTS);

        assertEquals(MAPPED_OPERATORS.length, expected.size());

        for (final Map.Entry<ConceptSetFilterComponent.FilterOperator, FilterOperator> entry
                : expected.entrySet()) {
            final ConceptSetFilterComponentAccessorR4 underTest =
                    accessorFor(entry.getKey(), null, null);
            assertEquals("wrong mapping for operator " + entry.getKey(),
                    Optional.of(entry.getValue()), underTest.getOp());
        }
    }

    @Test
    public void testGetOpIsEmptyWhenNoOperatorIsPresent() {
        assertEquals(Optional.empty(), this.accessor.getOp());

        this.filter.setOp(ConceptSetFilterComponent.FilterOperator.IN);
        assertEquals(Optional.of(FilterOperator.IN), this.accessor.getOp());

        this.filter.setOp(null); // reset the model -> the view follows
        assertEquals(Optional.empty(), this.accessor.getOp());
    }

    @Test
    public void testGetOpIsSafeWithTheNullSentinelOperator() {
        // Whether the model stores the sentinel (hasOp() == true, "case NULL") or normalises it
        // away (hasOp() == false), the accessor must report "no operator".
        this.filter.setOp(ConceptSetFilterComponent.FilterOperator.NULL);
        assertEquals(Optional.empty(), this.accessor.getOp());
    }

    @Test
    public void testGetOpNeverLeaksOperatorsThatHaveNoMapping() {
        for (final ConceptSetFilterComponent.FilterOperator op : MAPPED_OPERATORS) {
            final Optional<FilterOperator> result = accessorFor(op, null, null).getOp();
            assertTrue("operator " + op + " must be mapped", result.isPresent());
            assertNotEquals(FilterOperator.CHILDOF, result.get());
            assertNotEquals(FilterOperator.DESCENDENTLEAF, result.get());
        }
    }

    // -----------------------------------------------------------------------------------------
    // getProperty()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetPropertyReturnsTheWrappedValueWhenPresent() {
        this.filter.setProperty("code");
        assertEquals(Optional.of("code"), this.accessor.getProperty());

        this.filter.setProperty("http://hl7.org/fhir/concept-properties#status");
        assertEquals(Optional.of("http://hl7.org/fhir/concept-properties#status"),
                this.accessor.getProperty());
    }

    @Test
    public void testGetPropertyIsEmptyWhenAbsentBlankOrReset() {
        assertEquals(Optional.empty(), this.accessor.getProperty());   // never set at all

        this.filter.setProperty("");                                   // blank is "not present"
        assertEquals(Optional.empty(), this.accessor.getProperty());

        this.filter.setProperty("code");
        assertEquals(Optional.of("code"), this.accessor.getProperty());

        this.filter.setProperty(null);                                 // reset
        assertEquals(Optional.empty(), this.accessor.getProperty());
    }

    // -----------------------------------------------------------------------------------------
    // getValue()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetValueReturnsTheWrappedValueVerbatim() {
        final String spaced = " http://terminology.hl7.org/CodeSystem/v3-ActCode | AMB ";
        this.filter.setValue(spaced);
        assertEquals(Optional.of(spaced), this.accessor.getValue());

        this.filter.setValue("[A-Z]{3}");                              // regex metacharacters
        assertEquals(Optional.of("[A-Z]{3}"), this.accessor.getValue());

        this.filter.setValue("\u00e4\u00f6\u00fc\u00df");                 // non ASCII
        assertEquals(Optional.of("\u00e4\u00f6\u00fc\u00df"), this.accessor.getValue());
    }

    @Test
    public void testGetValueIsEmptyWhenAbsentBlankOrReset() {
        assertEquals(Optional.empty(), this.accessor.getValue());      // never set at all

        this.filter.setValue("");                                      // blank is "not present"
        assertEquals(Optional.empty(), this.accessor.getValue());

        this.filter.setValue("Patient");
        assertEquals(Optional.of("Patient"), this.accessor.getValue());

        this.filter.setValue(null);                                    // reset
        assertEquals(Optional.empty(), this.accessor.getValue());
    }

    // -----------------------------------------------------------------------------------------
    // interaction between the three getters
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGettersDoNotInfluenceEachOther() {
        this.filter.setOp(ConceptSetFilterComponent.FilterOperator.ISA);
        assertEquals(Optional.of(FilterOperator.ISA), this.accessor.getOp());
        assertEquals(Optional.empty(), this.accessor.getProperty());
        assertEquals(Optional.empty(), this.accessor.getValue());

        this.filter.setValue("urn:oid:2.16.756.5.309.1160_12_1_2_7158_1");
        assertEquals(Optional.of("urn:oid:2.16.756.5.309.1160_12_1_2_7158_1"), this.accessor.getValue());
        assertEquals(Optional.empty(), this.accessor.getProperty());
        assertEquals(Optional.of(FilterOperator.ISA), this.accessor.getOp());
    }

    @Test
    public void testRealisticFilterIsReadCompletely() {
        final ConceptSetFilterComponentAccessorR4 underTest = accessorFor(
                ConceptSetFilterComponent.FilterOperator.IN,
                "code",
                "http://fhir.de/CodeSystem/bfarm/icpc-2-chir#1234");

        assertEquals(Optional.of(FilterOperator.IN), underTest.getOp());
        assertEquals(Optional.of("code"), underTest.getProperty());
        assertEquals(Optional.of("http://fhir.de/CodeSystem/bfarm/icpc-2-chir#1234"),
                underTest.getValue());
    }

    // -----------------------------------------------------------------------------------------
    // view semantics / aliasing
    // -----------------------------------------------------------------------------------------

    @Test
    public void testAccessorIsALiveViewOntoTheWrappedModelObject() {
        assertEquals(Optional.empty(), this.accessor.getOp());

        this.filter.setOp(ConceptSetFilterComponent.FilterOperator.DESCENDENTOF);
        this.filter.setProperty("concept");
        this.filter.setValue("Patient");
        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), this.accessor.getOp());
        assertEquals(Optional.of("concept"), this.accessor.getProperty());
        assertEquals(Optional.of("Patient"), this.accessor.getValue());

        this.filter.setOp(null);
        this.filter.setProperty(null);
        this.filter.setValue(null);
        assertEquals(Optional.empty(), this.accessor.getOp());
        assertEquals(Optional.empty(), this.accessor.getProperty());
        assertEquals(Optional.empty(), this.accessor.getValue());
    }

    @Test
    public void testTwoAccessorsOnOneFilterShareStateWhileSeparateFiltersStayIsolated() {
        final ConceptSetFilterComponentAccessorR4 sibling =
                new ConceptSetFilterComponentAccessorR4(this.cache, this.filter);

        this.filter.setOp(ConceptSetFilterComponent.FilterOperator.REGEX);
        assertEquals(Optional.of(FilterOperator.REGEX), this.accessor.getOp());
        assertEquals(Optional.of(FilterOperator.REGEX), sibling.getOp());

        final ConceptSetFilterComponent other = new ConceptSetFilterComponent();
        other.setOp(ConceptSetFilterComponent.FilterOperator.EXISTS);
        final ConceptSetFilterComponentAccessorR4 otherAccessor =
                new ConceptSetFilterComponentAccessorR4(this.cache, other);

        assertEquals(Optional.of(FilterOperator.EXISTS), otherAccessor.getOp());
        assertEquals(Optional.of(FilterOperator.REGEX), this.accessor.getOp());
        assertEquals(Optional.empty(), otherAccessor.getProperty());
        assertEquals(Optional.empty(), this.accessor.getProperty());
    }

    // -----------------------------------------------------------------------------------------
    // inherited object behaviour
    // -----------------------------------------------------------------------------------------

    @Test
    public void testInheritedObjectBehaviourStaysSane() {
        assertNotNull(this.accessor.toString());
        assertEquals(this.accessor, this.accessor);
        assertNotEquals(this.accessor, null);
        final int firstHash = this.accessor.hashCode();
        assertEquals(firstHash, this.accessor.hashCode());
    }
}

