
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
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.Enumerations;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Test suite for {@link ElementDefinitionBindingComponentAccessorR5}.
 *
 * <p>The accessor is a thin, stateless wrapper around a live
 * {@link ElementDefinitionBindingComponent}; therefore the tests exercise
 * <ul>
 *   <li>the "present" branches (strength / value set configured),</li>
 *   <li>the "absent" branches ({@link Optional#empty()} results),</li>
 *   <li>mixed / partially configured components,</li>
 *   <li>the fact that the wrapped component is referenced, not copied.</li>
 * </ul>
 *
 * <p>No mocking framework is used: {@link IAccessorCache} is an interface of the
 * library under test and none of the methods exercised here touches it, so an
 * unused (null) cache instance is passed to the constructor.
 */
public class ElementDefinitionBindingComponentAccessorR5Test {

    /** Cache instance; never dereferenced by the methods under test. */
    private static final IAccessorCache NO_CACHE = null;

    private static final String GENDER_VALUE_SET =
            "http://terminology.hl7.org/ValueSet/administrative-gender";

    private static final String VERSIONED_VALUE_SET =
            "http://hl7.org/fhir/ValueSet/document-shareable|4.0.1";

    private static final String OTHER_VALUE_SET =
            "http://terminology.hl7.org/ValueSet/v3-ActCode";

    // ------------------------------------------------------------------
    // Construction / contract
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenComponentAndImplementsAccessorContracts() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        component.setValueSet(GENDER_VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(NO_CACHE, component);

        assertNotNull("the constructor must always yield a usable accessor", accessor);
        assertThat(accessor, Matchers.instanceOf(IElementDefinitionBindingComponentAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));

        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(accessor.getValueSet(), equalTo(Optional.of(GENDER_VALUE_SET)));
    }

    @Test
    public void twoAccessorsOverTheSameComponentReportIdenticalResults() {
        ElementDefinitionBindingComponent component =
                componentWithStrength(Enumerations.BindingStrength.EXTENSIBLE);
        component.setValueSet(GENDER_VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 first = accessorOf(component);
        ElementDefinitionBindingComponentAccessorR5 second = accessorOf(component);

        assertThat(first.isRequired(), equalTo(second.isRequired()));
        assertThat(first.getStrength(), equalTo(second.getStrength()));
        assertThat(first.getValueSet(), equalTo(second.getValueSet()));
    }

    // ------------------------------------------------------------------
    // isRequired()
    // ------------------------------------------------------------------

    @Test
    public void isRequiredIsTrueForRequiredStrength() {
        ElementDefinitionBindingComponent component =
                componentWithStrength(Enumerations.BindingStrength.REQUIRED);
        assertTrue("precondition: the component reports a strength", component.hasStrength());

        Optional<Boolean> required = accessorOf(component).isRequired();

        assertTrue(required.isPresent());
        assertThat(required, equalTo(Optional.of(Boolean.TRUE)));
    }

    @Test
    public void isRequiredIsFalseForEveryNonRequiredStrength() {
        Enumerations.BindingStrength[] nonRequired = new Enumerations.BindingStrength[] {
            Enumerations.BindingStrength.EXAMPLE,
            Enumerations.BindingStrength.EXTENSIBLE,
            Enumerations.BindingStrength.PREFERRED
        };

        for (Enumerations.BindingStrength strength : nonRequired) {
            ElementDefinitionBindingComponent component = componentWithStrength(strength);
            Optional<Boolean> required = accessorOf(component).isRequired();

            assertThat("strength " + strength + " must not be reported as required",
                    required, equalTo(Optional.of(Boolean.FALSE)));
        }
    }

    @Test
    public void isRequiredIsEmptyWhenNoStrengthIsDefined() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        assertFalse("precondition: a fresh component carries no strength", component.hasStrength());

        assertThat(accessorOf(component).isRequired(), equalTo(Optional.<Boolean>empty()));
    }

    // ------------------------------------------------------------------
    // getStrength()
    // ------------------------------------------------------------------

    @Test
    public void getStrengthMapsEverySupportedR5Strength() {
        assertStrengthMapping(Enumerations.BindingStrength.EXAMPLE, BindingStrength.EXAMPLE);
        assertStrengthMapping(Enumerations.BindingStrength.EXTENSIBLE, BindingStrength.EXTENSIBLE);
        assertStrengthMapping(Enumerations.BindingStrength.PREFERRED, BindingStrength.PREFERRED);
        assertStrengthMapping(Enumerations.BindingStrength.REQUIRED, BindingStrength.REQUIRED);
    }

    @Test
    public void getStrengthIsEmptyWhenNoStrengthIsDefined() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        assertThat(accessorOf(component).getStrength(),
                equalTo(Optional.<BindingStrength>empty()));
    }

    @Test
    public void getStrengthIsEmptyWhenStrengthIsTheNullSentinel() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.NULL);

        // Whether hasStrength() filters the NULL sentinel or not, no meaningful
        // strength can be derived: either the else-branch or the default-branch runs.
        assertThat(accessorOf(component).getStrength(),
                equalTo(Optional.<BindingStrength>empty()));
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void getValueSetReturnsConfiguredCanonicalUrlVerbatim() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet(GENDER_VALUE_SET);

        Optional<String> valueSet = accessorOf(component).getValueSet();

        assertTrue(valueSet.isPresent());
        assertThat(valueSet.get(), equalTo(GENDER_VALUE_SET));
        assertThat(valueSet.get(), containsString("administrative-gender"));
    }

    @Test
    public void getValueSetIsReturnedUnchangedForVersionedCanonicalUrls() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet(VERSIONED_VALUE_SET);

        assertThat(accessorOf(component).getValueSet(),
                equalTo(Optional.of(VERSIONED_VALUE_SET)));
    }

    @Test
    public void getValueSetIsEmptyWhenNoValueSetIsDefined() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();

        assertThat(accessorOf(component).getValueSet(), equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // Mixed / partially configured components
    // ------------------------------------------------------------------

    @Test
    public void requiredStrengthWithoutValueSetIsReportedCorrectly() {
        ElementDefinitionBindingComponent component =
                componentWithStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = accessorOf(component);

        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(accessor.getValueSet(), equalTo(Optional.<String>empty()));
    }

    @Test
    public void valueSetWithoutStrengthYieldsEmptyOptionals() {
        ElementDefinitionBindingComponent component = componentWithValueSet(GENDER_VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor = accessorOf(component);

        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
        assertThat(accessor.getValueSet(), equalTo(Optional.of(GENDER_VALUE_SET)));
    }

    // ------------------------------------------------------------------
    // Live reference semantics, stability and independence
    // ------------------------------------------------------------------

    @Test
    public void accessorReflectsChangesAppliedToWrappedComponentAfterCreation() {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR5 accessor = accessorOf(component);

        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
        assertThat(accessor.getValueSet(), equalTo(Optional.<String>empty()));

        component.setStrength(Enumerations.BindingStrength.PREFERRED);
        component.setValueSet(GENDER_VALUE_SET);

        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.PREFERRED)));
        assertThat(accessor.getValueSet(), equalTo(Optional.of(GENDER_VALUE_SET)));

        component.clearStrength();
        component.clearValueSet();

        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
        assertThat(accessor.getValueSet(), equalTo(Optional.<String>empty()));
    }

    @Test
    public void repeatedCallsAreStableAndDoNotModifyTheWrappedComponent() {
        ElementDefinitionBindingComponent component =
                componentWithStrength(Enumerations.BindingStrength.EXTENSIBLE);
        component.setValueSet(VERSIONED_VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 accessor = accessorOf(component);
        String strengthBefore = component.getStrength().toString();
        String valueSetBefore = component.getValueSet();

        for (int i = 0; i < 3; i++) {
            assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));
            assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.EXTENSIBLE)));
            assertThat(accessor.getValueSet(), equalTo(Optional.of(VERSIONED_VALUE_SET)));
        }

        assertThat(component.getStrength().toString(), equalTo(strengthBefore));
        assertThat(component.getValueSet(), equalTo(valueSetBefore));
    }

    @Test
    public void accessorsForDifferentComponentsStayIndependent() {
        ElementDefinitionBindingComponent required =
                componentWithStrength(Enumerations.BindingStrength.REQUIRED);
        required.setValueSet(GENDER_VALUE_SET);

        ElementDefinitionBindingComponent example =
                componentWithStrength(Enumerations.BindingStrength.EXAMPLE);
        example.setValueSet(OTHER_VALUE_SET);

        ElementDefinitionBindingComponentAccessorR5 requiredAccessor = accessorOf(required);
        ElementDefinitionBindingComponentAccessorR5 exampleAccessor = accessorOf(example);

        assertThat(requiredAccessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));
        assertThat(exampleAccessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));

        assertThat(requiredAccessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(exampleAccessor.getStrength(), equalTo(Optional.of(BindingStrength.EXAMPLE)));

        assertThat(requiredAccessor.getValueSet(), equalTo(Optional.of(GENDER_VALUE_SET)));
        assertThat(exampleAccessor.getValueSet(),
                not(equalTo(Optional.of(GENDER_VALUE_SET))));
        assertThat(exampleAccessor.getValueSet(), equalTo(Optional.of(OTHER_VALUE_SET)));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static void assertStrengthMapping(
            Enumerations.BindingStrength r5Strength, BindingStrength expected) {
        ElementDefinitionBindingComponent component = componentWithStrength(r5Strength);

        assertThat("mapping for " + r5Strength,
                accessorOf(component).getStrength(), equalTo(Optional.of(expected)));
    }

    private static ElementDefinitionBindingComponent componentWithStrength(
            Enumerations.BindingStrength strength) {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(strength);
        return component;
    }

    private static ElementDefinitionBindingComponent componentWithValueSet(String valueSet) {
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet(valueSet);
        return component;
    }

    private static ElementDefinitionBindingComponentAccessorR5 accessorOf(
            ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(NO_CACHE, component);
    }
}
