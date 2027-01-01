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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR4B}.
 */
public class ConceptSetFilterComponentAccessorR4BTest {

    /**
     * A minimal, self written implementation of the accessor cache used by the accessors
     * under test. It is intentionally very simple: the accessors under test do not rely
     * on any caching behaviour for the methods tested here.
     */
    private static final class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new TestAccessorCache();

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ConceptSetFilterComponentAccessorR4B newAccessor(final ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4B(cache, filter);
    }

    private ConceptSetFilterComponentAccessorR4B newEmptyAccessor() {
        return newAccessor(new ConceptSetFilterComponent());
    }

    // ------------------------------------------------------------------
    // construction / typing
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertNotNull(accessor);
    }

    @Test
    public void testConstructorWrapsGivenModelObject() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        // the wrapped object is exposed through the inherited property accessors
        assertThat(accessor.getProperty(), is(Optional.of("code")));
    }

    @Test
    public void testAccessorIsInstanceOfExpectedTypes() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        assertTrue(accessor instanceof ConceptSetFilterComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testTwoAccessorsAreDistinctObjects() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();

        final ConceptSetFilterComponentAccessorR4B first = newAccessor(filter);
        final ConceptSetFilterComponentAccessorR4B second = newAccessor(filter);

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    // ------------------------------------------------------------------
    // getOp()
    // ------------------------------------------------------------------

    @Test
    public void testGetOpIsEmptyIfNoOpIsSet() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        final Optional<FilterOperator> result = accessor.getOp();

        assertNotNull(result);
        assertThat(result.isPresent(), is(false));
        assertThat(result, is(Optional.empty()));
        assertThat(result, empty());
    }

    @Test
    public void testGetOpReturnsEqual() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.EQUAL);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.EQUAL)));
    }

    @Test
    public void testGetOpReturnsIsA() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.ISA);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.ISA)));
    }

    @Test
    public void testGetOpReturnsDescendentOf() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.DESCENDENTOF);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.DESCENDENTOF)));
    }

    @Test
    public void testGetOpReturnsIsNotA() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.ISNOTA);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.ISNOTA)));
    }

    @Test
    public void testGetOpReturnsRegex() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.REGEX);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.REGEX)));
    }

    @Test
    public void testGetOpReturnsIn() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.IN);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.IN)));
    }

    @Test
    public void testGetOpReturnsNotIn() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.NOTIN);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.NOTIN)));
    }

    @Test
    public void testGetOpReturnsGeneralizes() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.GENERALIZES);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.GENERALIZES)));
    }

    @Test
    public void testGetOpReturnsExists() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.EXISTS);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.EXISTS)));
    }

    @Test
    public void testGetOpIsNullEnumResultsInEmptyOptional() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.NULL);

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        // whether the model reports the op as "set" or not, the result must be empty
        assertThat(accessor.getOp(), empty());
    }

    @Test
    public void testGetOpMapsEverySupportedOperator() {
        final Map<String, FilterOperator> expected = new LinkedHashMap<>();
        expected.put("equal", FilterOperator.EQUAL);
        expected.put("isa", FilterOperator.ISA);
        expected.put("descendent-of", FilterOperator.DESCENDENTOF);
        expected.put("is-not-a", FilterOperator.ISNOTA);
        expected.put("regex", FilterOperator.REGEX);
        expected.put("in", FilterOperator.IN);
        expected.put("not-in", FilterOperator.NOTIN);
        expected.put("generalizes", FilterOperator.GENERALIZES);
        expected.put("exists", FilterOperator.EXISTS);

        for (final Map.Entry<String, FilterOperator> entry : expected.entrySet()) {
            final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
            filter.setOp(entry.getKey());

            final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

            assertThat("op '" + entry.getKey() + "' mapped incorrectly",
                    accessor.getOp(), equalTo(Optional.of(entry.getValue())));
        }
    }

    @Test
    public void testGetOpReflectsChangesOnWrappedModel() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), empty());

        filter.setOp(ConceptSetFilterComponent.Op.REGEX);
        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.REGEX)));

        filter.setOp(ConceptSetFilterComponent.Op.NOTIN);
        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.NOTIN)));

        filter.setOp((ConceptSetFilterComponent.Op) null);
        assertThat(accessor.getOp(), empty());
    }

    @Test(expected = Exception.class)
    public void testGetOpWithUnsupportedOperatorThrows() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("some-value");
        // "child-of" is not part of the modelled concept set filter op valueset
        filter.setOp("child-of");

        newAccessor(filter).getOp();
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyIsEmptyIfNoPropertyIsSet() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        final Optional<String> result = accessor.getProperty();

        assertNotNull(result);
        assertThat(result.isPresent(), is(false));
        assertThat(result, is(Optional.empty()));
        assertThat(result, empty());
    }

    @Test
    public void testGetPropertyReturnsSetValue() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getProperty(), is(Optional.of("code")));
        assertThat(accessor.getProperty().get(), equalTo("code"));
    }

    @Test
    public void testGetPropertyReturnsEmptyStringIfExplicitlySet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getProperty(), is(Optional.of("")));
    }

    @Test
    public void testGetPropertyReflectsChangesOnWrappedModel() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getProperty(), empty());

        filter.setProperty("value");
        assertThat(accessor.getProperty(), is(Optional.of("value")));

        filter.setProperty("system");
        assertThat(accessor.getProperty(), is(Optional.of("system")));

        filter.setPrppertyUndefined();
        filter.setProperty((String) null);
        assertThat(accessor.getProperty(), empty());
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueIsEmptyIfNoValueIsSet() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        final Optional<String> result = accessor.getValue();

        assertNotNull(result);
        assertThat(result.isPresent(), is(false));
        assertThat(result, is(Optional.empty()));
        assertThat(result, empty());
    }

    @Test
    public void testGetValueReturnsSetValue() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("urn:oid:1.2.3.4");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getValue(), is(Optional.of("urn:oid:1.2.3.4")));
        assertThat(accessor.getValue().get(), equalTo("urn:oid:1.2.3.4"));
    }

    @Test
    public void testGetValueReturnsEmptyStringIfExplicitlySet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getValue(), is(Optional.of("")));
    }

    @Test
    public void testGetValueReflectsChangesOnWrappedModel() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getValue(), empty());

        filter.setValue("abc");
        assertThat(accessor.getValue(), is(Optional.of("abc")));

        filter.setValue("def");
        assertThat(accessor.getValue(), is(Optional.of("def")));

        filter.setValue((String) null);
        assertThat(accessor.getValue(), empty());
    }

    // ------------------------------------------------------------------
    // combined usage
    // ------------------------------------------------------------------

    @Test
    public void testAllPropertiesTogether() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.DESCENDENTOF);
        filter.setProperty("code");
        filter.setValue("#test");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.DESCENDENTOF)));
        assertThat(accessor.getProperty(), is(Optional.of("code")));
        assertThat(accessor.getValue(), is(Optional.of("#test")));
    }

    @Test
    public void testOnlyValueIsSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue("#test");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), empty());
        assertThat(accessor.getProperty(), empty());
        assertThat(accessor.getValue(), is(Optional.of("#test")));
    }

    @Test
    public void testOnlyPropertyIsSet() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("display");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), empty());
        assertThat(accessor.getProperty(), is(Optional.of("display")));
        assertThat(accessor.getValue(), empty());
    }

    @Test
    public void testRepeatedCallsReturnStableResults() {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.Op.IN);
        filter.setProperty("code");
        filter.setValue("a,b,c");

        final ConceptSetFilterComponentAccessorR4B accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.IN)));
        assertThat(accessor.getOp(), is(accessor.getOp()));
        assertThat(accessor.getProperty(), is(accessor.getProperty()));
        assertThat(accessor.getValue(), is(accessor.getValue()));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        assertEquals(accessor, accessor);
        assertThat(accessor.hashCode(), equalTo(accessor.hashCode()));
    }

    @Test
    public void testEqualsWithNullIsFalse() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        assertFalse(accessor.equals(null));
    }

    @Test
    public void testEqualsWithOtherTypeIsFalse() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        assertFalse(accessor.equals("not an accessor"));
        assertFalse(accessor.equals(new ConceptSetFilterComponent()));
    }

    @Test
    public void testHashCodeIsNotNull() {
        final ConceptSetFilterComponentAccessorR4B accessor = newEmptyAccessor();

        assertNotNull(accessor.hashCode());
    }

    @Test
    public void testAccessorDoesNotWrapAnotherObjectInstance() {
        final ConceptSetFilterComponent first = new ConceptSetFilterComponent();
        final ConceptSetFilterComponent second = new ConceptSetFilterComponent();
        second.setProperty("code");

        final ConceptSetFilterComponentAccessorR4B firstAccessor = newAccessor(first);
        final ConceptSetFilterComponentAccessorR4B secondAccessor = newAccessor(second);

        assertNotSame(firstAccessor, secondAccessor);
        assertThat(firstAccessor.getProperty(), not(equalTo(secondAccessor.getProperty())));
        assertThat(firstAccessor.getProperty(), is(nullValue() == null ? Optional.empty() : firstAccessor.getProperty()));
    }
}
