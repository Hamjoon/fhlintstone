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
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 tests for {@link ElementDefinitionBindingComponentAccessorR4B}.
 *
 * <p>Covers the typical use cases (a fully populated FHIR R4B binding), the boundary cases
 * (missing strength, missing value set, the unmapped {@code NULL} strength hitting the
 * {@code default:} branch of {@code getStrength()}) and the robustness scenarios (a completely
 * empty binding component must degrade gracefully instead of throwing).</p>
 */
public class ElementDefinitionBindingComponentAccessorR4BTest {

    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    /**
     * Hand written stand-in for the accessor cache. The cache is only forwarded to
     * {@code Accessor}; none of the tested methods use it, so a neutral implementation is enough.
     * Written by hand on purpose - library interfaces must not be mocked.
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

    private static ElementDefinition.ElementDefinitionBindingComponent newBindingComponent() {
        return new ElementDefinition.ElementDefinitionBindingComponent();
    }

    private static ElementDefinition.ElementDefinitionBindingComponent newBindingComponent(
            final org.hl7.fhir.r4b.model.Enumerations.BindingStrength strength) {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent();
        component.setStrength(strength);
        return component;
    }

    private static ElementDefinitionBindingComponentAccessorR4B accessorFor(
            final ElementDefinition.ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR4B(new StubAccessorCache(), component);
    }

    // ------------------------------------------------------------------
    // Construction / wiring
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenComponentAndExposesFullAccessorHierarchy() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertNotNull("the factory must never return null", accessor);
        assertTrue("dedicated binding accessor contract",
                accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue("must still be an element accessor", accessor instanceof IElementAccessor);
        assertTrue("must still be a base accessor", accessor instanceof IBaseAccessor);
        assertTrue("must be a managed accessor", accessor instanceof Accessor);
        assertNotNull("inherited toString() must be usable on an empty component",
                accessor.toString());
    }

    // ------------------------------------------------------------------
    // Robustness: completely empty component
    // ------------------------------------------------------------------

    @Test
    public void emptyBindingComponentYieldsEmptyOptionalsForEveryProperty() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        // Preconditions of the "nothing is set" scenario.
        assertFalse(component.hasStrength());
        assertFalse(component.hasValueSet());

        assertThat("isRequired() must be empty without a strength",
                accessor.isRequired(), Matchers.equalTo(Optional.<Boolean>empty()));
        assertThat("getStrength() must be empty without a strength",
                accessor.getStrength(), Matchers.equalTo(Optional.<BindingStrength>empty()));
        assertThat("getValueSet() must be empty without a value set",
                accessor.getValueSet(), Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // isRequired()
    // ------------------------------------------------------------------

    @Test
    public void isRequiredReturnsTrueForRequiredStrength() {
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED));

        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertThat(accessor.isRequired(), Matchers.equalTo(Optional.of(Boolean.TRUE)));
    }

    @Test
    public void isRequiredReturnsFalseForEveryNonRequiredStrength() {
        final org.hl7.fhir.r4b.model.Enumerations.BindingStrength[] nonRequired = {
            org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXTENSIBLE,
            org.hl7.fhir.r4b.model.Enumerations.BindingStrength.PREFERRED,
            org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXAMPLE,
            org.hl7.fhir.r4b.model.Enumerations.BindingStrength.NULL
        };

        for (final org.hl7.fhir.r4b.model.Enumerations.BindingStrength strength : nonRequired) {
            final ElementDefinitionBindingComponentAccessorR4B accessor =
                    accessorFor(newBindingComponent(strength));

            assertEquals("unexpected isRequired() result for strength " + strength,
                    Optional.of(Boolean.FALSE), accessor.isRequired());
        }
    }

    @Test
    public void isRequiredAndStrengthStayEmptyWhenOnlyAValueSetIsPresent() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent();
        component.setValueSet(VALUE_SET_URL);
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertTrue("precondition: only the value set is set",
                component.hasValueSet() && !component.hasStrength());
        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getStrength());
    }

    // ------------------------------------------------------------------
    // getStrength()
    // ------------------------------------------------------------------

    @Test
    public void getStrengthMapsEveryKnownFhirStrength() {
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED))
                .getStrength());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXTENSIBLE))
                .getStrength());
        assertEquals(Optional.of(BindingStrength.PREFERRED), accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.PREFERRED))
                .getStrength());
        assertEquals(Optional.of(BindingStrength.EXAMPLE), accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXAMPLE))
                .getStrength());
    }

    @Test
    public void getStrengthIsEmptyForUnmappedNullStrength() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent(
                org.hl7.fhir.r4b.model.Enumerations.BindingStrength.NULL);
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        // The model still reports a strength - the accessor must fall into its default branch.
        assertTrue("a NULL strength is still a present strength", component.hasStrength());
        assertEquals("unmapped strengths must not be translated",
                Optional.empty(), accessor.getStrength());
        assertEquals("but must not be reported as required either",
                Optional.of(Boolean.FALSE), accessor.isRequired());
    }

    @Test
    public void getStrengthIsEmptyWhenNoStrengthIsSet() {
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(newBindingComponent());

        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.isRequired());
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void getValueSetReturnsCanonicalUrlWhenPresent() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent();
        component.setValueSet(VALUE_SET_URL);
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertTrue(component.hasValueSet());
        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
        assertThat(accessor.getValueSet(), Matchers.equalTo(Optional.of(VALUE_SET_URL)));
    }

    @Test
    public void getValueSetIsEmptyWhenNoValueSetIsPresent() {
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED));

        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    @Test
    public void getValueSetKeepsAnExplicitlyEmptyValueSet() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent();
        component.setValueSet("");
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertTrue("an explicitly set empty string is still a value", component.hasValueSet());
        assertEquals(Optional.of(""), accessor.getValueSet());
    }

    // ------------------------------------------------------------------
    // Wrapper semantics
    // ------------------------------------------------------------------

    @Test
    public void accessorReflectsLaterChangesOfTheWrappedComponent() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.getValueSet());

        component.setStrength(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.PREFERRED);
        component.setValueSet(VALUE_SET_URL);

        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
    }

    @Test
    public void accessorsDoNotShareStateBetweenDifferentComponents() {
        final ElementDefinitionBindingComponentAccessorR4B requiredAccessor = accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED));
        final ElementDefinitionBindingComponentAccessorR4B exampleAccessor = accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.EXAMPLE));

        assertEquals(Optional.of(Boolean.TRUE), requiredAccessor.isRequired());
        assertEquals(Optional.of(Boolean.FALSE), exampleAccessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), requiredAccessor.getStrength());
        assertEquals(Optional.of(BindingStrength.EXAMPLE), exampleAccessor.getStrength());
        assertNotEquals("wrappers around different components must differ",
                requiredAccessor, exampleAccessor);
    }

    @Test
    public void repeatedReadsAreIdempotentAndDoNotModifyTheWrappedComponent() {
        final ElementDefinition.ElementDefinitionBindingComponent component = newBindingComponent(
                org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED);
        component.setValueSet(VALUE_SET_URL);
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
            assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
            assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
        }

        assertTrue("reads must not clear the strength", component.hasStrength());
        assertEquals(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED,
                component.getStrength());
        assertEquals(VALUE_SET_URL, component.getValueSet());
    }

    @Test
    public void accessorIsEqualToItselfAndHasAStableHashCode() {
        final ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(
                newBindingComponent(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED));

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}
