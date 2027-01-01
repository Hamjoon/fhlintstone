/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 */
package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR4B}.
 *
 * <p>The accessor is a thin, delegating wrapper around a
 * {@link ConceptSetFilterComponent}; therefore every test builds a <b>real</b> model object
 * and asserts that the accessor mirrors exactly what the wrapped component reports.
 * The {@link IAccessorCache} is only a mandatory constructor collaborator and is never
 * stubbed nor verified - it is a bare instance used to satisfy the constructor contract.</p>
 */
public class ConceptSetFilterComponentAccessorR4BTest {

    private static final String PROPERTY = "code";
    private static final String VALUE = "urn:oid:1.2.3.4.5.6789";

    // ------------------------------------------------------------------ fixtures

    /**
     * {@link IAccessorCache} is an interface of the library under test, hence it cannot be
     * instantiated directly and must neither be implemented nor subclassed here. An
     * un-stubbed instance is used purely to fulfil the constructor requirement.
     */
    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ConceptSetFilterComponent newFilter() {
        return new ConceptSetFilterComponent();
    }

    private static ConceptSetFilterComponentAccessorR4B newAccessor(ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4B(newCache(), filter);
    }

    // ------------------------------------------------------- construction / typing

    @Test
    public void constructorWrapsGivenComponentAndImplementsAllContracts() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(newCache(), filter);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(IConceptSetFilterComponentAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));
        assertThat(accessor.toString(), Matchers.notNullValue());

        // the wrapped component is reachable through the accessors immediately
        assertEquals(Optional.of(PROPERTY), accessor.getProperty());
    }

    @Test
    public void equalsAndHashCodeAreConsistentForTheSameWrapper() {
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(newFilter());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }

    // -------------------------------------------------------------------- getOp()

    @Test
    public void getOpIsEmptyWhenNoOperatorIsDefined() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse("precondition: no operator defined", filter.hasOp());

        Optional<FilterOperator> op = accessor.getOp();
        assertThat(op, Matchers.notNullValue());
        assertFalse(op.isPresent());

        // repeated reads stay stable and never invent a value
        assertFalse(accessor.getOp().isPresent());
    }

    @Test
    public void getOpMapsEveryOperatorCodeOfTheWrappedComponent() {
        for (ValueSet.ConceptSetFilterComponent.FilterOperator code
                : ValueSet.ConceptSetFilterComponent.FilterOperator.values()) {

            ConceptSetFilterComponent filter = newFilter();
            filter.setOp(code);
            ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

            Optional<FilterOperator> actual = accessor.getOp();
            assertThat(actual, Matchers.notNullValue());

            switch (code) {
                case EQUAL:
                    assertEquals(Optional.of(FilterOperator.EQUAL), actual);
                    break;
                case ISA:
                    assertEquals(Optional.of(FilterOperator.ISA), actual);
                    break;
                case DESCENDENTOF:
                    assertEquals(Optional.of(FilterOperator.DESCENDENTOF), actual);
                    break;
                case ISNOTA:
                    assertEquals(Optional.of(FilterOperator.ISNOTA), actual);
                    break;
                case REGEX:
                    assertEquals(Optional.of(FilterOperator.REGEX), actual);
                    break;
                case IN:
                    assertEquals(Optional.of(FilterOperator.IN), actual);
                    break;
                case NOTIN:
                    assertEquals(Optional.of(FilterOperator.NOTIN), actual);
                    break;
                case GENERALIZES:
                    assertEquals(Optional.of(FilterOperator.GENERALIZES), actual);
                    break;
                case EXISTS:
                    assertEquals(Optional.of(FilterOperator.EXISTS), actual);
                    break;
                case NULL:
                    // the model reports the operator as present, but there is no
                    // counterpart in the accessor vocabulary
                    assertEquals(Optional.empty(), actual);
                    break;
                default:
                    fail("unexpected operator code: " + code);
            }
        }
    }

    @Test
    public void getOpIsEmptyForTheExplicitNullOperatorCode() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperator.NULL);
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getOp());

        // the mapping must not modify the wrapped component
        assertEquals(ValueSet.ConceptSetFilterComponent.FilterOperator.NULL, filter.getOp());
    }

    @Test
    public void getOpIsIdempotentAndDoesNotModifyTheWrappedComponent() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperator.DESCENDENTOF);
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertTrue("precondition: operator is present", filter.hasOp());
        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());
        assertEquals(Optional.of(FilterOperator.DESCENDENTOF), accessor.getOp());
        assertTrue(filter.hasOp());
        assertEquals(ValueSet.ConceptSetFilterComponent.FilterOperator.DESCENDENTOF, filter.getOp());
    }

    // ------------------------------------------------------------- getProperty()

    @Test
    public void getPropertyReturnsTheWrappedValueWhenItIsDefined() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertTrue("precondition", filter.hasProperty());

        Optional<String> property = accessor.getProperty();
        assertThat(property, Matchers.notNullValue());
        assertEquals(Optional.of(PROPERTY), property);
        assertEquals(PROPERTY, property.get());
    }

    @Test
    public void getPropertyIsEmptyWhenNoPropertyIsDefined() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setValue(VALUE); // only a sibling element is filled
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse("precondition: no property defined", filter.hasProperty());
        assertFalse(accessor.getProperty().isPresent());
    }

    @Test
    public void getPropertyPreservesWhitespaceAndSpecialCharacters() {
        String tricky = " \t code-with_\"quotes\" & <symbols> äöü ";
        ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(tricky);
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(Optional.of(tricky), accessor.getProperty());
        assertEquals(tricky, accessor.getProperty().get());
    }

    // ----------------------------------------------------------------- getValue()

    @Test
    public void getValueReturnsTheWrappedValueWhenItIsDefined() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setValue(VALUE);
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertTrue("precondition", filter.hasValue());

        Optional<String> value = accessor.getValue();
        assertThat(value, Matchers.notNullValue());
        assertEquals(Optional.of(VALUE), value);
        assertEquals(VALUE, value.get());
    }

    @Test
    public void getValueIsEmptyWhenNoValueIsDefined() {
        ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY); // only a sibling element is filled
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse("precondition: no value defined", filter.hasValue());
        assertFalse(accessor.getValue().isPresent());
    }

    // --------------------------------------------------------- cross-cutting cases

    @Test
    public void eachElementIsReportedIndependently() {
        ConceptSetFilterComponent onlyProperty = newFilter();
        onlyProperty.setProperty(PROPERTY);
        ConceptSetFilterComponentAccessorR4B propertyOnly = newAccessor(onlyProperty);
        assertEquals(Optional.of(PROPERTY), propertyOnly.getProperty());
        assertFalse(propertyOnly.getValue().isPresent());
        assertFalse(propertyOnly.getOp().isPresent());

        ConceptSetFilterComponent onlyValue = newFilter();
        onlyValue.setValue(VALUE);
        ConceptSetFilterComponentAccessorR4B valueOnly = newAccessor(onlyValue);
        assertEquals(Optional.of(VALUE), valueOnly.getValue());
        assertFalse(valueOnly.getProperty().isPresent());
        assertFalse(valueOnly.getOp().isPresent());

        ConceptSetFilterComponent onlyOp = newFilter();
        onlyOp.setOp(ValueSet.ConceptSetFilterComponent.FilterOperator.REGEX);
        ConceptSetFilterComponentAccessorR4B opOnly = newAccessor(onlyOp);
        assertEquals(Optional.of(FilterOperator.REGEX), opOnly.getOp());
        assertFalse(opOnly.getProperty().isPresent());
        assertFalse(opOnly.getValue().isPresent());
    }

    @Test
    public void accessorsAlwaysMirrorThePresenceFlagsOfTheWrappedComponent() {
        // Whether "" counts as "present" is decided by the model - the accessor must
        // only mirror that decision, never re-interpret it.
        ConceptSetFilterComponent filter = newFilter();
        filter.setProperty("");
        filter.setValue("");
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertEquals(filter.hasProperty(), accessor.getProperty().isPresent());
        assertEquals(filter.hasValue(), accessor.getValue().isPresent());

        if (filter.hasProperty()) {
            assertEquals("", accessor.getProperty().get());
        }
        if (filter.hasValue()) {
            assertEquals("", accessor.getValue().get());
        }
    }

    @Test
    public void accessorsObserveLaterChangesOfTheWrappedComponent() {
        ConceptSetFilterComponent filter = newFilter();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse(accessor.getProperty().isPresent());
        assertFalse(accessor.getValue().isPresent());
        assertFalse(accessor.getOp().isPresent());

        filter.setProperty("system");
        filter.setValue("http://example.com/fhir/CodeSystem/x");
        filter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperator.IN);

        assertEquals(Optional.of("system"), accessor.getProperty());
        assertEquals(Optional.of("http://example.com/fhir/CodeSystem/x"), accessor.getValue());
        assertEquals(Optional.of(FilterOperator.IN), accessor.getOp());
    }

    @Test
    public void completelyEmptyComponentIsHandledWithoutErrors() {
        ConceptSetFilterComponent filter = newFilter();
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertFalse(filter.hasOp());
        assertFalse(filter.hasProperty());
        assertFalse(filter.hasValue());

        assertThat(accessor.getOp(), Matchers.notNullValue());
        assertThat(accessor.getProperty(), Matchers.notNullValue());
        assertThat(accessor.getValue(), Matchers.notNullValue());

        assertFalse(accessor.getOp().isPresent());
        assertFalse(accessor.getProperty().isPresent());
        assertFalse(accessor.getValue().isPresent());
    }
}
