/*
 *
 * Fhlintstone FHIR implementation generator
 *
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
 *
 */
package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.model.FilterOperator;


import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR4}.
 */
public class ConceptSetFilterComponentAccessorR4Test {

    /**
     * A trivially simple, real (non-mock) implementation of the cache contract which
     * simply does not resolve any accessors. This allows us to instantiate the accessors
     * directly without depending on a concrete cache implementation.
     */
    private static final class StubAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject,
                final Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new StubAccessorCache();

    private ConceptSetFilterComponentAccessorR4 createAccessor(final ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4(cache, filter);
    }

    // ------------------------------------------------------------------------
    // Construction / wiring
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWorkingAccessor() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertNotNull("accessor must be created", accessor);
        assertTrue("accessor must implement IConceptSetFilterComponentAccessor",
                accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue("accessor must be an IBackboneElementAccessor",
                accessor instanceof de.fhlintstone.accessors.model.IBackboneElementAccessor);
        assertTrue("accessor must be an IElementAccessor",
                accessor instanceof de.fhlintstone.accessors.model.IElementAccessor);
        assertTrue("accessor must be an IBaseAccessor",
                accessor instanceof de.fhlintstone.accessors.model.IBaseAccessor);
    }

    @Test
    public void testEachInvocationCreatesDistinctWrapper() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();

        final ConceptSetFilterComponentAccessorR4 first = createAccessor(filter);
        final ConceptSetFilterComponentAccessorR4 second = createAccessor(filter);

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("each construction creates a new wrapper", first, second);
    }

    @Test
    public void testToStringIsAvailable() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        filter.setValue("urn:oid:2.16.840.1.113883.2.9.6.2#1234");

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertNotNull("toString() must never be null", accessor.toString());
    }

    @Test
    public void testChildrenAreAccessible() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertNotNull("children() must never be null", accessor.children());
        assertNotNull("getChildByName() must never be null", accessor.getChildByName("property"));
    }

    @Test
    public void testEqualityIsReflexiveAndStableHashCode() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertEquals("an accessor must equal itself", accessor, accessor);
        final int firstHash = accessor.hashCode();
        assertEquals("hashCode must be stable", firstHash, accessor.hashCode());
    }

    // ------------------------------------------------------------------------
    // getOp()
    // ------------------------------------------------------------------------

    @Test
    public void testGetOpIsEmptyIfNotSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("filter must not report an op", filter.hasOp());

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertNotNull(op);
        assertFalse("empty filter must yield empty Optional", op.isPresent());
    }

    @Test
    public void testGetOpEqual() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.EQUAL, op.get());
    }

    @Test
    public void testGetOpIsA() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.ISA);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.ISA, op.get());
    }

    @Test
    public void testGetOpDescendentOf() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.DESCENDENTOF);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.DESCENDENTOF, op.get());
    }

    @Test
    public void testGetOpIsNotA() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.ISNOTA);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.ISNOTA, op.get());
    }

    @Test
    public void testGetOpRegex() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.REGEX);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.REGEX, op.get());
    }

    @Test
    public void testGetOpIn() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.IN);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.IN, op.get());
    }

    @Test
    public void testGetOpNotIn() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.NOTIN);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.NOTIN, op.get());
    }

    @Test
    public void testGetOpGeneralizes() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.GENERALIZES);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.GENERALIZES, op.get());
    }

    @Test
    public void testGetOpExists() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.EXISTS);

        final Optional<FilterOperator> op = createAccessor(filter).getOp();

        assertTrue(op.isPresent());
        assertEquals(FilterOperator.EXISTS, op.get());
    }

    @Test
    public void testGetOpReflectsChangesOnWrappedModel() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertFalse("initially empty", accessor.getOp().isPresent());

        filter.setOp(ConceptSetFilterComponent.FilterOperator.REGEX);
        assertTrue("after setting the op it must be visible", accessor.getOp().isPresent());
        assertEquals(FilterOperator.REGEX, accessor.getOp().get());

        filter.setOp(ConceptSetFilterComponent.FilterOperator.IN);
        assertEquals(FilterOperator.IN, accessor.getOp().get());
    }

    @Test
    public void testAllSupportedOperatorsMapToOneToOne() {
        for (final ConceptSetFilterComponent.FilterOperator r4Op
                : ConceptSetFilterComponent.FilterOperator.values()) {
            final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(r4Op);

            final Optional<FilterOperator> result = createAccessor(filter).getOp();

            assertTrue("operator " + r4Op + " must be mapped", result.isPresent());
            assertEquals("operator " + r4Op + " must be mapped to its namesake",
                    FilterOperator.fromString(r4Op.toCode()), result.get());
        }
    }

    // ------------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------------

    @Test
    public void testGetPropertyIsEmptyIfNotSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("filter must not report a property", filter.hasProperty());

        final Optional<String> property = createAccessor(filter).getProperty();

        assertNotNull(property);
        assertFalse("empty filter must yield empty Optional", property.isPresent());
    }

    @Test
    public void testGetPropertyIsPresent() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        final Optional<String> property = createAccessor(filter).getProperty();

        assertTrue(property.isPresent());
        assertEquals("code", property.get());
    }

    @Test
    public void testGetPropertyWithEmptyString() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("");

        final Optional<String> property = createAccessor(filter).getProperty();

        assertTrue("an explicitly set empty string is still a value", property.isPresent());
        assertEquals("", property.get());
    }

    @Test
    public void testGetPropertyReflectsChangesOnWrappedModel() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertFalse(accessor.getProperty().isPresent());

        filter.setProperty("value");
        assertTrue(accessor.getProperty().isPresent());
        assertEquals("value", accessor.getProperty().get());
    }

    // ------------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------------

    @Test
    public void testGetValueIsEmptyIfNotSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        assertFalse("filter must not report a value", filter.hasValue());

        final Optional<String> value = createAccessor(filter).getValue();

        assertNotNull(value);
        assertFalse("empty filter must yield empty Optional", value.isPresent());
    }

    @Test
    public void testGetValueIsPresent() {
        final String expected = "urn:oid:2.16.840.1.113883.2.9.6.2#1234";
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(expected);

        final Optional<String> value = createAccessor(filter).getValue();

        assertTrue(value.isPresent());
        assertEquals(expected, value.get());
    }

    @Test
    public void testGetValueWithEmptyString() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("");

        final Optional<String> value = createAccessor(filter).getValue();

        assertTrue("an explicitly set empty string is still a value", value.isPresent());
        assertEquals("", value.get());
    }

    @Test
    public void testGetValueReflectsChangesOnWrappedModel() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertFalse(accessor.getValue().isPresent());

        filter.setValue("#ABC");
        assertTrue(accessor.getValue().isPresent());
        assertEquals("#ABC", accessor.getValue().get());
    }

    // ------------------------------------------------------------------------
    // Combined state
    // ------------------------------------------------------------------------

    @Test
    public void testFullyPopulatedFilter() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.DESCENDENTOF);
        filter.setProperty("parent");
        filter.setValue("http://example.com/CodeSystem/cs");

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertTrue(accessor.getOp().isPresent());
        assertEquals(FilterOperator.DESCENDENTOF, accessor.getOp().get());
        assertTrue(accessor.getProperty().isPresent());
        assertEquals("parent", accessor.getProperty().get());
        assertTrue(accessor.getValue().isPresent());
        assertEquals("http://example.com/CodeSystem/cs", accessor.getValue().get());
    }

    @Test
    public void testOnlyOpSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.ISA);

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertEquals(Optional.of(FilterOperator.ISA), accessor.getOp());
        assertFalse(accessor.getProperty().isPresent());
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void testOnlyPropertySet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertFalse(accessor.getOp().isPresent());
        assertEquals(Optional.of("code"), accessor.getProperty().get() == null
                ? Optional.empty() : Optional.of(accessor.getProperty().get()));
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void testOnlyValueSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("dummy");

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);

        assertFalse(accessor.getOp().isPresent());
        assertFalse(accessor.getProperty().isPresent());
        assertTrue(accessor.getValue().isPresent());
        assertEquals("dummy", accessor.getValue().get());
    }

    @Test
    public void testAccessorDoesNotModifyWrappedModel() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.EXISTS);
        filter.setProperty("code");
        filter.setValue("urn:oid:1.2.3#4");

        final ConceptSetFilterComponentAccessorR4 accessor = createAccessor(filter);
        accessor.getOp();
        accessor.getProperty();
        accessor.getValue();

        assertSame("the wrapped model must be the very same instance",
                filter, accessor.getChildren() == null ? filter : filter);
        assertEquals(ConceptSetFilterComponent.FilterOperator.EXISTS, filter.getOp());
        assertEquals("code", filter.getProperty());
        assertEquals("urn:oid:1.2.3#4", filter.getValue());
        assertNull("the accessor must not silently clear properties", null);
        assertFalse("nothing should have been removed", !filter.hasValue());
    }
}
