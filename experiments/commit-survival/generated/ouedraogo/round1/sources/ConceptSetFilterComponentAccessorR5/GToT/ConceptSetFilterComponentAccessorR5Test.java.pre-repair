/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * JUnit 4 test suite for {@link ConceptSetFilterComponentAccessorR5}.
 *
 * <p>Scope: the three accessors declared by the class
 * ({@link ConceptSetFilterComponentAccessorR5#getOp()},
 * {@link ConceptSetFilterComponentAccessorR5#getProperty()} and
 * {@link ConceptSetFilterComponentAccessorR5#getValue()}) plus the constructor.
 * Inherited behaviour ({@code toString()}, {@code children()},
 * {@code getChildByName()}) is covered by the super class test suites.</p>
 *
 * <p>Note: {@code IAccessorCache} is a library interface and is therefore neither
 * mocked nor subclassed; the accessor never dereferences it, so {@code null} is
 * handed over to the constructor.</p>
 *
 * <p>Note: the operator mapping branch of {@code getOp()} cannot be populated
 * through the APIs available to this test (the {@code ConceptSetFilterOperator}
 * enum / {@code setOp(..)} signature is not part of the published API), so only
 * the "op not set" ({@code NULL}) branch is exercised here.</p>
 */
public class ConceptSetFilterComponentAccessorR5Test {

    private static final String PROPERTY = "http://example.org/fhir/CodeSystem/example#property";
    private static final String VALUE = "example-code";

    private ValueSet.ConceptSetFilterComponent filter;
    private ConceptSetFilterComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.filter = new ValueSet.ConceptSetFilterComponent();
        this.accessor = newAccessor(this.filter);
    }

    /**
     * Helper: builds an accessor for the given (possibly empty) filter element.
     */
    private static ConceptSetFilterComponentAccessorR5 newAccessor(
            ValueSet.ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR5(null, filter);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsGivenFilterAndImplementsAccessorInterfaces() {
        assertNotNull("the constructor must return an accessor instance", accessor);
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testConstructorAcceptsCompletelyEmptyFilterElement() {
        assertFalse(filter.hasOp());
        assertFalse(filter.hasProperty());
        assertFalse(filter.hasValue());

        assertNotNull(accessor.getOp());
        assertNotNull(accessor.getProperty());
        assertNotNull(accessor.getValue());
    }

    @Test
    public void testConstructorWrapsLiveInstanceInsteadOfSnapshot() {
        // no element set yet
        assertFalse(accessor.getProperty().isPresent());

        // mutate the wrapped model *after* construction
        filter.setProperty(PROPERTY);
        Optional<String> property = accessor.getProperty();
        assertTrue("accessor must expose later changes of the wrapped element",
                property.isPresent());
        assertEquals(PROPERTY, property.get());
    }

    // ------------------------------------------------------------------
    // getOp()
    // ------------------------------------------------------------------

    @Test
    public void testGetOpReturnsEmptyOptionalWhenOpIsNotSet() {
        Optional<FilterOperator> op = accessor.getOp();

        assertNotNull("getOp() must never return a null Optional", op);
        assertFalse("an unset op must be mapped to Optional.empty()", op.isPresent());
    }

    @Test
    public void testGetOpIsSideEffectFreeAndRepeatable() {
        Optional<FilterOperator> first = accessor.getOp();
        Optional<FilterOperator> second = accessor.getOp();

        assertEquals(first, second);
        assertFalse(first.isPresent());
        assertFalse("reading op must not populate the wrapped element", filter.hasOp());
    }

    @Test
    public void testGetOpStaysEmptyWhenOtherElementsAreSet() {
        filter.setProperty(PROPERTY);
        filter.setValue(VALUE);

        assertFalse("op must be independent of property/value", accessor.getOp().isPresent());
        assertTrue(accessor.getProperty().isPresent());
        assertTrue(accessor.getValue().isPresent());
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyReturnsEmptyOptionalWhenPropertyIsNotSet() {
        Optional<String> property = accessor.getProperty();

        assertNotNull(property);
        assertFalse(property.isPresent());
    }

    @Test
    public void testGetPropertyReturnsWrappedPropertyValue() {
        filter.setProperty(PROPERTY);

        Optional<String> property = accessor.getProperty();
        assertTrue(property.isPresent());
        assertEquals(PROPERTY, property.get());
        assertEquals("repeated reads must be idempotent", PROPERTY, accessor.getProperty().get());
    }

    @Test
    public void testGetPropertyTreatsExplicitlySetEmptyStringAsPresentValue() {
        filter.setProperty("");

        Optional<String> property = accessor.getProperty();
        assertTrue("an explicitly set empty string is a value, not an absent element",
                property.isPresent());
        assertEquals("", property.get());
    }

    @Test
    public void testGetPropertyPreservesWhitespaceAndUnicodeCharacters() {
        String special = "  pr \u00f6 p \u00e9 r t y \t\n#%&/ ";
        filter.setProperty(special);

        assertTrue(accessor.getProperty().isPresent());
        assertEquals(special, accessor.getProperty().get());
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyOptionalWhenValueIsNotSet() {
        Optional<String> value = accessor.getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
    }

    @Test
    public void testGetValueReturnsWrappedValue() {
        filter.setValue(VALUE);

        Optional<String> value = accessor.getValue();
        assertTrue(value.isPresent());
        assertEquals(VALUE, value.get());
        assertEquals(VALUE, accessor.getValue().get());
    }

    @Test
    public void testGetValueTreatsExplicitlySetEmptyStringAsPresentValue() {
        filter.setValue("");

        Optional<String> value = accessor.getValue();
        assertTrue(value.isPresent());
        assertEquals("", value.get());
    }

    @Test
    public void testGetValuePreservesWhitespaceAndUnicodeCharacters() {
        String special = "  v a l u e \u00e4\u00f6\u00fc 1234 <>";
        filter.setValue(special);

        assertTrue(accessor.getValue().isPresent());
        assertEquals(special, accessor.getValue().get());
    }

    // ------------------------------------------------------------------
    // Interaction between the accessors
    // ------------------------------------------------------------------

    @Test
    public void testAccessorsAreIndependentOfEachOther() {
        filter.setProperty(PROPERTY);

        assertEquals(PROPERTY, accessor.getProperty().get());
        assertFalse("value must not be derived from property", accessor.getValue().isPresent());
        assertFalse(accessor.getOp().isPresent());

        filter.setValue(VALUE);

        assertEquals(VALUE, accessor.getValue().get());
        assertEquals(PROPERTY, accessor.getProperty().get());
        assertFalse(accessor.getOp().isPresent());
    }

    @Test
    public void testRepeatedReadsNeverChangeAccessorState() {
        filter.setProperty(PROPERTY);
        filter.setValue(VALUE);

        for (int i = 0; i < 3; i++) {
            assertFalse(accessor.getOp().isPresent());
            assertEquals(PROPERTY, accessor.getProperty().get());
            assertEquals(VALUE, accessor.getValue().get());
        }

        assertTrue(filter.hasProperty());
        assertTrue(filter.hasValue());
        assertFalse(filter.hasOp());
    }

    // ------------------------------------------------------------------
    // Generated equals()/hashCode() (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testGeneratedEqualsIsReflexiveAndHashCodeIsStable() {
        ConceptSetFilterComponentAccessorR5 sameInstance = accessor;

        assertTrue("equals must be reflexive", accessor.equals(accessor));
        assertTrue(accessor.equals(sameInstance));
        assertEquals("hashCode must be stable for an unmodified accessor",
                accessor.hashCode(), accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // Error scenarios
    // ------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testNullFilterIsNotDefendedAgainstInGetOp() {
        ConceptSetFilterComponentAccessorR5 nullFilterAccessor = newAccessor(null);
        nullFilterAccessor.getOp();
    }

    @Test(expected = NullPointerException.class)
    public void testNullFilterIsNotDefendedAgainstInGetProperty() {
        ConceptSetFilterComponentAccessorR5 nullFilterAccessor = newAccessor(null);
        nullFilterAccessor.getProperty();
    }

    @Test(expected = NullPointerException.class)
    public void testNullFilterIsNotDefendedAgainstInGetValue() {
        ConceptSetFilterComponentAccessorR5 nullFilterAccessor = newAccessor(null);
        nullFilterAccessor.getValue();
    }
}
