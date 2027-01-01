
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

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BindingStrength;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ElementDefinitionBindingComponentAccessorR4}.
 */
public class ElementDefinitionBindingComponentAccessorR4Test {

    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";
    private static final String OTHER_VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/name-use";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IAccessorCache newCache() {
        // the cache is a pure collaborator of the accessor - no behaviour is verified here
        return Mockito.mock(IAccessorCache.class);
    }

    private static ElementDefinitionBindingComponentAccessorR4 newAccessor(
            final ElementDefinitionBindingComponent bindingComponent) {
        return new ElementDefinitionBindingComponentAccessorR4(newCache(), bindingComponent);
    }

    private static ElementDefinitionBindingComponent component(final org.hl7.fhir.r4.model.Enumerations.BindingStrength strength) {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(strength);
        return component;
    }

    private static ElementDefinitionBindingComponent component(
            final org.hl7.fhir.r4.model.Enumerations.BindingStrength strength, final String valueSet) {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        if (strength != null) {
            component.setStrength(strength);
        }
        if (valueSet != null) {
            component.setValueSet(valueSet);
        }
        return component;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertNotNull(accessor);
    }

    @Test
    public void testAccessorImplementsExpectedInterfaces() {
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(new ElementDefinitionBindingComponent());

        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof ElementDefinitionBindingComponentAccessorR4);
    }

    @Test
    public void testEachInvocationOfConstructorReturnsDistinctInstance() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        final ElementDefinitionBindingComponentAccessorR4 first = newAccessor(component);
        final ElementDefinitionBindingComponentAccessorR4 second = newAccessor(component);

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    // ------------------------------------------------------------------
    // isRequired()
    // ------------------------------------------------------------------

    @Test
    public void testIsRequiredIsEmptyIfNoStrengthIsSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        final Optional<Boolean> result = newAccessor(component).isRequired();

        assertThat(result, instanceOf(Optional.class));
        assertThat(result.isPresent(), equalTo(false));
        assertThat(result, equalTo(Optional.empty()));
    }

    @Test
    public void testIsRequiredIsEmptyIfOnlyValueSetIsSet() {
        final ElementDefinitionBindingComponent component = component(null, VALUE_SET_URL);

        assertThat(newAccessor(component).isRequired(), equalTo(Optional.<Boolean>empty()));
    }

    @Test
    public void testIsRequiredReturnsTrueForRequiredStrength() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);

        final Optional<Boolean> result = newAccessor(component).isRequired();

        assertThat(result, equalTo(Optional.of(Boolean.TRUE)));
        assertThat(result.get(), equalTo(Boolean.TRUE));
    }

    @Test
    public void testIsRequiredReturnsFalseForExtensibleStrength() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE);

        assertThat(newAccessor(component).isRequired(), equalTo(Optional.of(Boolean.FALSE)));
    }

    @Test
    public void testIsRequiredReturnsFalseForPreferredStrength() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);

        assertThat(newAccessor(component).isRequired(), equalTo(Optional.of(Boolean.FALSE)));
    }

    @Test
    public void testIsRequiredReturnsFalseForExampleStrength() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE);

        assertThat(newAccessor(component).isRequired(), equalTo(Optional.of(Boolean.FALSE)));
    }

    @Test
    public void testIsRequiredReflectsChangesOfStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));

        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));

        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));

        component.setStrength(null);
        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));
    }

    @Test
    public void testIsRequiredIsIndependentOfValueSet() {
        final ElementDefinitionBindingComponent withValueSet =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED, VALUE_SET_URL);
        final ElementDefinitionBindingComponent withoutValueSet =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);

        assertThat(newAccessor(withValueSet).isRequired(), equalTo(newAccessor(withoutValueSet).isRequired()));
        assertThat(newAccessor(withValueSet).isRequired(), equalTo(Optional.of(Boolean.TRUE)));
    }

    // ------------------------------------------------------------------
    // getStrength()
    // ------------------------------------------------------------------

    @Test
    public void testGetStrengthIsEmptyIfNoStrengthIsSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        final Optional<BindingStrength> result = newAccessor(component).getStrength();

        assertThat(result, equalTo(Optional.<BindingStrength>empty()));
        assertThat(result.isPresent(), equalTo(false));
    }

    @Test
    public void testGetStrengthIsEmptyIfOnlyValueSetIsSet() {
        final ElementDefinitionBindingComponent component = component(null, VALUE_SET_URL);

        assertThat(newAccessor(component).getStrength(), equalTo(Optional.<BindingStrength>empty()));
    }

    @Test
    public void testGetStrengthMapsRequired() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);

        final Optional<BindingStrength> result = newAccessor(component).getStrength();

        assertThat(result, equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(result.get(), comparesEqualTo(BindingStrength.REQUIRED));
    }

    @Test
    public void testGetStrengthMapsExtensible() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE);

        assertThat(newAccessor(component).getStrength(), equalTo(Optional.of(BindingStrength.EXTENSIBLE)));
    }

    @Test
    public void testGetStrengthMapsPreferred() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);

        assertThat(newAccessor(component).getStrength(), equalTo(Optional.of(BindingStrength.PREFERRED)));
    }

    @Test
    public void testGetStrengthMapsExample() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE);

        assertThat(newAccessor(component).getStrength(), equalTo(Optional.of(BindingStrength.EXAMPLE)));
    }

    @Test
    public void testGetStrengthNeverMapsToNullConstant() {
        final ElementDefinitionBindingComponent required =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponent extensible =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE);
        final ElementDefinitionBindingComponent preferred =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);
        final ElementDefinitionBindingComponent example =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE);

        assertThat(newAccessor(required).getStrength().orElse(BindingStrength.NULL),
                not(equalTo(BindingStrength.NULL)));
        assertThat(newAccessor(extensible).getStrength().orElse(BindingStrength.NULL),
                not(equalTo(BindingStrength.NULL)));
        assertThat(newAccessor(preferred).getStrength().orElse(BindingStrength.NULL),
                not(equalTo(BindingStrength.NULL)));
        assertThat(newAccessor(example).getStrength().orElse(BindingStrength.NULL),
                not(equalTo(BindingStrength.NULL)));
    }

    @Test
    public void testGetStrengthIsConsistentWithIsRequired() {
        final org.hl7.fhir.r4.model.Enumerations.BindingStrength[] strengths = new org.hl7.fhir.r4.model.Enumerations.BindingStrength[] {
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED,
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE,
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED,
                org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE };

        for (final org.hl7.fhir.r4.model.Enumerations.BindingStrength strength : strengths) {
            final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component(strength));

            final Optional<BindingStrength> mappedStrength = accessor.getStrength();
            final Optional<Boolean> required = accessor.isRequired();

            assertTrue("strength must be mapped: " + strength, mappedStrength.isPresent());
            assertTrue("required must be present: " + strength, required.isPresent());
            assertEquals("required flag must match strength " + strength,
                    Boolean.valueOf(mappedStrength.get() == BindingStrength.REQUIRED), required.get());
        }
    }

    @Test
    public void testGetStrengthReflectsChangesOfStrength() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));

        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE);
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.EXAMPLE)));

        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE);
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.EXTENSIBLE)));

        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));

        component.setStrength(null);
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetIsEmptyIfNoValueSetIsSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        final Optional<String> result = newAccessor(component).getValueSet();

        assertThat(result, equalTo(Optional.<String>empty()));
        assertThat(result.isPresent(), equalTo(false));
    }

    @Test
    public void testGetValueSetIsEmptyIfOnlyStrengthIsSet() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);

        assertThat(newAccessor(component).getValueSet(), equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetValueSetReturnsConfiguredValueSet() {
        final ElementDefinitionBindingComponent component = component(null, VALUE_SET_URL);

        final Optional<String> result = newAccessor(component).getValueSet();

        assertThat(result, equalTo(Optional.of(VALUE_SET_URL)));
        assertThat(result.get(), equalTo(VALUE_SET_URL));
    }

    @Test
    public void testGetValueSetReturnsValueSetTogetherWithStrength() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED, OTHER_VALUE_SET_URL);

        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertThat(accessor.getValueSet(), equalTo(Optional.of(OTHER_VALUE_SET_URL)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.PREFERRED)));
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));
    }

    @Test
    public void testGetValueSetReflectsChangesOfValueSet() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertThat(accessor.getValueSet(), equalTo(Optional.<String>empty()));

        component.setValueSet(VALUE_SET_URL);
        assertThat(accessor.getValueSet(), equalTo(Optional.of(VALUE_SET_URL)));

        component.setValueSet(OTHER_VALUE_SET_URL);
        assertThat(accessor.getValueSet(), equalTo(Optional.of(OTHER_VALUE_SET_URL)));

        component.setValueSet(null);
        assertThat(accessor.getValueSet(), equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetValueSetKeepsExactCanonicalUrl() {
        final String canonical = "http://hl7.org/fhir/ValueSet/administrative-gender|4.3.0";
        final ElementDefinitionBindingComponent component = component(null, canonical);

        final Optional<String> result = newAccessor(component).getValueSet();

        assertThat(result, equalTo(Optional.of(canonical)));
        assertFalse(result.get().contains("|") == false && result.get().length() == 0);
    }

    // ------------------------------------------------------------------
    // combined / regression scenarios
    // ------------------------------------------------------------------

    @Test
    public void testFullyPopulatedBindingComponent() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED, VALUE_SET_URL);

        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(accessor.getValueSet(), equalTo(Optional.of(VALUE_SET_URL)));
    }

    @Test
    public void testCompletelyEmptyBindingComponent() {
        final ElementDefinitionBindingComponentAccessorR4 accessor =
                newAccessor(new ElementDefinitionBindingComponent());

        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
        assertThat(accessor.getValueSet(), equalTo(Optional.<String>empty()));
    }

    @Test
    public void testRepeatedCallsReturnStableResults() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE, VALUE_SET_URL);
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        final Optional<Boolean> firstRequired = accessor.isRequired();
        final Optional<BindingStrength> firstStrength = accessor.getStrength();
        final Optional<String> firstValueSet = accessor.getValueSet();

        assertThat(accessor.isRequired(), comparesEqualTo(firstRequired));
        assertThat(accessor.getStrength(), comparesEqualTo(firstStrength));
        assertThat(accessor.getValueSet(), comparesEqualTo(firstValueSet));

        assertThat(firstRequired, hasItem(Boolean.FALSE));
    }

    @Test
    public void testTwoAccessorsWrapDifferentComponentsIndependently() {
        final ElementDefinitionBindingComponent requiredComponent =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED, VALUE_SET_URL);
        final ElementDefinitionBindingComponent emptyComponent = new ElementDefinitionBindingComponent();

        final ElementDefinitionBindingComponentAccessorR4 requiredAccessor = newAccessor(requiredComponent);
        final ElementDefinitionBindingComponentAccessorR4 emptyAccessor = newAccessor(emptyComponent);

        assertThat(requiredAccessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));
        assertThat(emptyAccessor.isRequired(), equalTo(Optional.<Boolean>empty()));

        assertThat(requiredAccessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(emptyAccessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));

        assertThat(requiredAccessor.getValueSet(), equalTo(Optional.of(VALUE_SET_URL)));
        assertThat(emptyAccessor.getValueSet(), equalTo(Optional.<String>empty()));
    }

    @Test
    public void testAccessorCanBeUsedThroughItsInterface() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE, OTHER_VALUE_SET_URL);

        final IElementDefinitionBindingComponentAccessor accessor = newAccessor(component);

        assertThat(accessor, instanceOf(IElementDefinitionBindingComponentAccessor.class));
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.EXAMPLE)));
        assertThat(accessor.getValueSet(), equalTo(Optional.of(OTHER_VALUE_SET_URL)));
    }

    @Test
    public void testSelfEqualityOfAccessor() {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(accessor, accessor);
        assertNotNull(accessor.toString());
    }

    @Test
    public void testWrappedComponentIsNotModifiedByAccessors() {
        final ElementDefinitionBindingComponent component =
                component(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED, VALUE_SET_URL);
        final ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        accessor.isRequired();
        accessor.getStrength();
        accessor.getValueSet();

        assertTrue(component.hasStrength());
        assertEquals(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED, component.getStrength());
        assertTrue(component.hasValueSet());
        assertThat(component.getValueSet(), equalTo(VALUE_SET_URL));
        assertThat(accessor.getValueSet().orElse(null), not(nullValue()));
        assertThat(accessor.getValueSet().get(), sameInstance(component.getValueSet()));
    }
}
