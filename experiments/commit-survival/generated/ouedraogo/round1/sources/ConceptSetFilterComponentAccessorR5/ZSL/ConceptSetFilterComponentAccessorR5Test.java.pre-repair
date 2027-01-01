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

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR5}.
 */
public class ConceptSetFilterComponentAccessorR5Test {

    /**
     * Minimal, non-mocking implementation of the accessor cache used by the
     * accessors under test. It simply does not know about any accessors.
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

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = new TestAccessorCache();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ConceptSetFilterComponentAccessorR5 newAccessor(final ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR5(this.cache, filter);
    }

    private ConceptSetFilterComponent newFilter() {
        return new ConceptSetFilterComponent();
    }

    // ------------------------------------------------------------------
    // construction / typing
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        final ConceptSetFilterComponent filter = newFilter();
        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testConstructorWrapsGivenFilter() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setValue("urn:oid:1.2.3");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        // the wrapped element is reachable through the inherited API
        assertThat(accessor.getValue(), is(Optional.of("urn:oid:1.2.3")));
    }

    // ------------------------------------------------------------------
    // getOp()
    // ------------------------------------------------------------------

    @Test
    public void testGetOpReturnsEmptyIfOpNotSet() {
        final ConceptSetFilterComponent filter = newFilter();

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.empty()));
        assertThat(accessor.getOp().get(), is(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    public void testGetOpReturnsEmptyIfOpExplicitlySetToNull() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp((org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType) null);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.<FilterOperator>empty()));
    }

    @Test
    public void testGetOpReturnsEqual() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.EQUAL);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.EQUAL)));
    }

    @Test
    public void testGetOpReturnsIsa() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.ISA);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.ISA)));
    }

    @Test
    public void testGetOpReturnsDescendentof() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.DESCENDENTOF);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.DESCENDENTOF)));
    }

    @Test
    public void testGetOpReturnsIsnota() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.ISNOTA);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.ISNOTA)));
    }

    @Test
    public void testGetOpReturnsRegex() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.REGEX);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.REGEX)));
    }

    @Test
    public void testGetOpReturnsIn() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.IN);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.IN)));
    }

    @Test
    public void testGetOpReturnsNotin() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.NOTIN);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.NOTIN)));
    }

    @Test
    public void testGetOpReturnsGeneralizes() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.GENERALIZES);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.GENERALIZES)));
    }

    @Test
    public void testGetOpReturnsExists() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.EXISTS);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.EXISTS)));
    }

    @Test
    public void testGetOpReturnsChildof() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.CHILDOF);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.CHILDOF)));
    }

    @Test
    public void testGetOpReturnsDescendentleaf() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.DESCENDENTLEAF);

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.DESCENDENTLEAF)));
    }

    @Test
    public void testGetOpMapsEveryKnownOperator() {
        final org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType[] operators =
                org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.values();

        for (final org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType operator : operators) {
            final ConceptSetFilterComponent filter = newFilter();
            filter.setOp(operator);

            final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);
            final Optional<FilterOperator> result = accessor.getOp();

            if (operator == org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.NULL) {
                assertThat(result, is(Optional.<FilterOperator>empty()));
            } else {
                assertThat(result.isPresent(), is(true));
                assertThat(result.get(), is(FilterOperator.fromString(operator.toCode())));
            }
        }
    }

    @Test
    public void testGetOpReflectsChangesOnWrappedElement() {
        final ConceptSetFilterComponent filter = newFilter();
        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.<FilterOperator>empty()));

        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.REGEX);
        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.REGEX)));

        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.NOTIN);
        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.NOTIN)));
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyReturnsEmptyIfNotSet() {
        final ConceptSetFilterComponent filter = newFilter();

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getProperty(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetPropertyReturnsValue() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getProperty(), is(Optional.of("code")));
    }

    @Test
    public void testGetPropertyReturnsEmptyString() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setProperty("");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getProperty(), is(Optional.of("")));
    }

    @Test
    public void testGetPropertyIsImmutableCopySemantics() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setProperty("system");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);
        final Optional<String> first = accessor.getProperty();
        final Optional<String> second = accessor.getProperty();

        assertThat(first, is(second));
        assertThat(first.get(), is("system"));
    }

    @Test
    public void testGetPropertyReflectsChangesOnWrappedElement() {
        final ConceptSetFilterComponent filter = newFilter();
        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getProperty(), is(Optional.<String>empty()));

        filter.setProperty("value");
        assertThat(accessor.getProperty(), is(Optional.of("value")));

        filter.setProperty(null);
        assertThat(accessor.getProperty(), is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyIfNotSet() {
        final ConceptSetFilterComponent filter = newFilter();

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getValue(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetValueReturnsValue() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setValue("http://example.com/codeSystem");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getValue(), is(Optional.of("http://example.com/codeSystem")));
    }

    @Test
    public void testGetValueReturnsEmptyString() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setValue("");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getValue(), is(Optional.of("")));
    }

    @Test
    public void testGetValueReflectsChangesOnWrappedElement() {
        final ConceptSetFilterComponent filter = newFilter();
        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getValue(), is(Optional.<String>empty()));

        filter.setValue("#1234");
        assertThat(accessor.getValue(), is(Optional.of("#1234")));

        filter.setValue(null);
        assertThat(accessor.getValue(), is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // combined usage
    // ------------------------------------------------------------------

    @Test
    public void testCompleteFilterComponent() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setOp(org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent.FilterOperatorType.ISA);
        filter.setProperty("http://hl7.org/fhir/concept-properties#parent");
        filter.setValue("urn:oid:2.16.840.1.113883.6.96");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.of(FilterOperator.ISA)));
        assertThat(accessor.getProperty(),
                is(Optional.of("http://hl7.org/fhir/concept-properties#parent")));
        assertThat(accessor.getValue(), is(Optional.of("urn:oid:2.16.840.1.113883.6.96")));
    }

    @Test
    public void testOnlyValueSet() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setValue("abc");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.<FilterOperator>empty()));
        assertThat(accessor.getProperty(), is(Optional.<String>empty()));
        assertThat(accessor.getValue(), is(Optional.of("abc")));
    }

    @Test
    public void testOnlyPropertySet() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setProperty("status");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertThat(accessor.getOp(), is(Optional.<FilterOperator>empty()));
        assertThat(accessor.getProperty(), is(Optional.of("status")));
        assertThat(accessor.getValue(), is(Optional.<String>empty()));
    }

    @Test
    public void testToStringIsNotNull() {
        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(newFilter());

        assertThat(accessor.toString(), is(notNullValue()));
    }

    @Test
    public void testChildrenAreAvailable() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);

        assertNotNull(accessor.children());
        assertThat(accessor.children().isEmpty(), is(false));
    }

    @Test
    public void testGetChildByNameForProperty() {
        final ConceptSetFilterComponent filter = newFilter();
        filter.setProperty("code");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);
        final Optional<IPropertyAccessor> child = accessor.getChildByName("property");

        assertThat(child.isPresent(), is(true));
        assertThat(child.get(), is(instanceOf(IPropertyAccessor.class)));
    }

    @Test
    public void testGetChildByNameForUnknownName() {
        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(newFilter());

        assertThat(accessor.getChildByName("this-element-does-not-exist").isPresent(), is(false));
    }

    @Test
    public void testTwoAccessorsWrapIndependentElements() {
        final ConceptSetFilterComponent firstFilter = newFilter();
        firstFilter.setValue("first");
        final ConceptSetFilterComponent secondFilter = newFilter();
        secondFilter.setValue("second");

        final ConceptSetFilterComponentAccessorR5 firstAccessor = newAccessor(firstFilter);
        final ConceptSetFilterComponentAccessorR5 secondAccessor = newAccessor(secondFilter);

        assertSame(firstFilter, ((ConceptSetFilterComponent) firstAccessor.getValue().get()));
        assertThat(firstAccessor.getValue(), is(Optional.of("first")));
        assertThat(secondAccessor.getValue(), is(Optional.of("second")));
    }
}
