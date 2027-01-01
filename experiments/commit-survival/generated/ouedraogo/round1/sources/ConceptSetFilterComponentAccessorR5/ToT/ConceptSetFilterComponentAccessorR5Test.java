package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;

/**
 * Unit tests for {@link ConceptSetFilterComponentAccessorR5}.
 *
 * <p>The class under test is {@code final}, therefore it is always instantiated for real.
 * Only the surrounding {@link IAccessorCache} collaborator is replaced (it is never consulted
 * by the methods under test), and the wrapped FHIR object is always a genuine
 * {@link ConceptSetFilterComponent} so that the {@code hasXxx()} guards are exercised
 * with authentic HAPI semantics.</p>
 */
public class ConceptSetFilterComponentAccessorR5Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    private ConceptSetFilterComponentAccessorR5 accessorFor(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR5(this.cache, filter);
    }

    private ConceptSetFilterComponent filterWithOp(ConceptSetFilterComponent.FilterOperator op) {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(op);
        return filter;
    }

    private void assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator hapiOp,
                                          FilterOperator expected) {
        ConceptSetFilterComponent filter = filterWithOp(hapiOp);
        assertTrue("precondition failed: hasOp() must be true for " + hapiOp, filter.hasOp());
        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);
        assertEquals(Optional.of(expected), accessor.getOp());
    }

    /* ------------------------------------------------------------------ */
    /* constructor                                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void constructorWrapsTheGivenComponent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.DESCENDENTOF);
        filter.setProperty("code");
        filter.setValue("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP");

        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        assertNotNull(accessor);
        // the freshly created wrapper must immediately expose the wrapped state
        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertEquals(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP"),
                accessor.getValue());
    }

    @Test
    public void constructorCreatesAnInstanceOfTheDocumentedInterfaces() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();

        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
    }

    @Test
    public void accessorsAreUsableThroughTheInterfaceOnly() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.REGEX);
        filter.setProperty("system");

        IConceptSetFilterComponentAccessor accessor = accessorFor(filter);

        assertEquals(Optional.of(FilterOperator.REGEX), accessor.getOp());
        assertEquals(Optional.of("system"), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void accessorsWrapTheirOwnComponentIndependently() {
        ConceptSetFilterComponent first = new ConceptSetFilterComponent();
        first.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);
        first.setProperty("code");

        ConceptSetFilterComponent second = new ConceptSetFilterComponent();
        second.setProperty("value");

        ConceptSetFilterComponentAccessorR5 firstAccessor = accessorFor(first);
        ConceptSetFilterComponentAccessorR5 secondAccessor = accessorFor(second);

        assertNotSame(firstAccessor, secondAccessor);

        assertEquals(Optional.of(FilterOperator.EQUAL), firstAccessor.getOp());
        assertEquals(Optional.empty(), secondAccessor.getOp());
        assertEquals(Optional.of("code"), firstAccessor.getProperty());
        assertEquals(Optional.of("value"), secondAccessor.getProperty());
        assertEquals(Optional.empty(), firstAccessor.getValue());
        assertEquals(Optional.empty(), secondAccessor.getValue());
    }

    /* ------------------------------------------------------------------ */
    /* getOp()                                                            */
    /* ------------------------------------------------------------------ */

    @Test
    public void getOpReturnsEmptyOptionalWhenNoOperatorIsSet() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("precondition failed: a fresh component must not carry an op",
                filter.hasOp());

        Optional<FilterOperator> op = accessorFor(filter).getOp();

        assertNotNull("getOp() must never return null", op);
        assertFalse(op.isPresent());
        assertEquals(Optional.empty(), op);
    }

    @Test
    public void getOpTranslatesEveryDefinedFhirOperator() {
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.EQUAL,
                FilterOperator.EQUAL);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.ISA,
                FilterOperator.ISA);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.DESCENDENTOF,
                FilterOperator.DESCENDENTOF);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.ISNOTA,
                FilterOperator.ISNOTA);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.REGEX,
                FilterOperator.REGEX);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.IN,
                FilterOperator.IN);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.NOTIN,
                FilterOperator.NOTIN);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.GENERALIZES,
                FilterOperator.GENERALIZES);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.EXISTS,
                FilterOperator.EXISTS);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.CHILDOF,
                FilterOperator.CHILDOF);
        assertOpIsTranslatedFrom(ConceptSetFilterComponent.FilterOperator.DESCENDENTLEAF,
                FilterOperator.DESCENDENTLEAF);
    }

    /**
     * Guard test: whenever the upstream HAPI enum grows a new meaningful constant,
     * this test fails and forces the mapping to be extended.
     */
    @Test
    public void getOpCoversEveryMeaningfulHapiOperatorConstant() {
        for (ConceptSetFilterComponent.FilterOperator hapiOp
                : ConceptSetFilterComponent.FilterOperator.values()) {
            if (hapiOp == ConceptSetFilterComponent.FilterOperator.NULL) {
                continue; // covered by getOpIsEmptyForTheNullOperatorConstant
            }
            ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filterWithOp(hapiOp));
            assertTrue("no FilterOperator translation for " + hapiOp,
                    accessor.getOp().isPresent());
        }
    }

    @Test
    public void getOpIsEmptyForTheNullOperatorConstant() {
        ConceptSetFilterComponent filter = filterWithOp(ConceptSetFilterComponent.FilterOperator.NULL);

        Optional<FilterOperator> op = accessorFor(filter).getOp();

        assertNotNull(op);
        assertFalse("the placeholder operator must not leak out as a FilterOperator",
                op.isPresent());
        assertEquals(Optional.empty(), op);
    }

    @Test
    public void getOpReflectsOperatorsAppliedAfterConstruction() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getOp());

        filter.setOp(ConceptSetFilterComponent.FilterOperator.ISNOTA);
        assertEquals(Optional.of(FilterOperator.ISNOTA), accessor.getOp());

        filter.setOp(ConceptSetFilterComponent.FilterOperator.DESCENDENTLEAF);
        assertEquals(Optional.of(FilterOperator.DESCENDENTLEAF), accessor.getOp());
    }

    @Test
    public void getOpIsRepeatableAndSideEffectFree() {
        ConceptSetFilterComponent filter = filterWithOp(ConceptSetFilterComponent.FilterOperator.GENERALIZES);
        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        Optional<FilterOperator> first = accessor.getOp();
        Optional<FilterOperator> second = accessor.getOp();

        assertEquals(first, second);
        assertEquals(Optional.of(FilterOperator.GENERALIZES), second);
        // reading the operator must not modify the wrapped component
        assertTrue(filter.hasOp());
        assertEquals(ConceptSetFilterComponent.FilterOperator.GENERALIZES, filter.getOp());
    }

    /* ------------------------------------------------------------------ */
    /* getProperty()                                                      */
    /* ------------------------------------------------------------------ */

    @Test
    public void getPropertyReturnsTheWrappedValueWhenPresent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        Optional<String> property = accessorFor(filter).getProperty();

        assertNotNull(property);
        assertTrue(property.isPresent());
        assertEquals("code", property.get());
        assertEquals(Optional.of("code"), property);
    }

    @Test
    public void getPropertyPreservesAwkwardCharacters() {
        String value = " code-system/ v3-ActCode#IMP \"&<>\\ é \t";
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty(value);

        assertEquals(Optional.of(value), accessorFor(filter).getProperty());
    }

    @Test
    public void getPropertyReturnsEmptyOptionalWhenAbsent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("precondition failed: a fresh component must not carry a property",
                filter.hasProperty());

        Optional<String> property = accessorFor(filter).getProperty();

        assertNotNull(property);
        assertFalse(property.isPresent());
        assertEquals(Optional.empty(), property);
    }

    @Test
    public void getPropertyStaysConsistentWithTheModelForEmptyStrings() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("");

        Optional<String> property = accessorFor(filter).getProperty();

        assertNotNull(property);
        // the accessor must mirror the FHIR model's notion of presence ...
        assertEquals(filter.hasProperty(), property.isPresent());
        // ... and hand out the untouched string whenever the model reports presence
        if (property.isPresent()) {
            assertEquals("", property.get());
        }
    }

    @Test
    public void getPropertyReflectsChangesAppliedAfterConstruction() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getProperty());

        filter.setProperty("value");
        assertEquals(Optional.of("value"), accessor.getProperty());
        assertEquals(Optional.of("value"), accessor.getProperty());
    }

    /* ------------------------------------------------------------------ */
    /* getValue()                                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void getValueReturnsTheWrappedValueWhenPresent() {
        String value = "urn:oid:1.2.276.0.76";
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(value);

        Optional<String> actual = accessorFor(filter).getValue();

        assertNotNull(actual);
        assertTrue(actual.isPresent());
        assertEquals(value, actual.get());
        assertEquals(Optional.of(value), actual);
    }

    @Test
    public void getValueReturnsEmptyOptionalWhenAbsent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("precondition failed: a fresh component must not carry a value",
                filter.hasValue());

        Optional<String> value = accessorFor(filter).getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void getValueStaysConsistentWithTheModelForEmptyStrings() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("");

        Optional<String> value = accessorFor(filter).getValue();

        assertNotNull(value);
        assertEquals(filter.hasValue(), value.isPresent());
        if (value.isPresent()) {
            assertEquals("", value.get());
        }
    }

    @Test
    public void getValueReflectsChangesAppliedAfterConstruction() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getValue());

        filter.setValue("#inactive");
        assertEquals(Optional.of("#inactive"), accessor.getValue());
    }

    /* ------------------------------------------------------------------ */
    /* combined / integration-ish scenarios                               */
    /* ------------------------------------------------------------------ */

    @Test
    public void allThreeAccessorsReadTheSameFullyPopulatedComponent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.IN);
        filter.setProperty("http://hl7.org/fhir/concept-properties#status");
        filter.setValue("deprecated");

        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        assertEquals(Optional.of(FilterOperator.IN), accessor.getOp());
        assertEquals(Optional.of("http://hl7.org/fhir/concept-properties#status"),
                accessor.getProperty());
        assertEquals(Optional.of("deprecated"), accessor.getValue());

        // reading everything must not alter the wrapped component
        assertTrue(filter.hasOp());
        assertTrue(filter.hasProperty());
        assertTrue(filter.hasValue());
        assertEquals(ConceptSetFilterComponent.FilterOperator.IN, filter.getOp());
        assertEquals("http://hl7.org/fhir/concept-properties#status", filter.getProperty());
        assertEquals("deprecated", filter.getValue());
    }

    @Test
    public void partiallyPopulatedComponentOnlyReportsWhatIsReallyThere() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code"); // no op, no value

        ConceptSetFilterComponentAccessorR5 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());
    }
}
