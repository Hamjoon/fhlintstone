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

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BindingStrength;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.Enumerations;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ElementDefinitionBindingComponentAccessorR4}.
 *
 * <p>Covers the constructor / interface contract plus all three accessor methods
 * ({@code isRequired()}, {@code getStrength()}, {@code getValueSet()}) including the
 * "nothing configured" and "configured but unsupported" boundaries.</p>
 */
public class ElementDefinitionBindingComponentAccessorR4Test {

    private static final String VALUE_SET_URI = "http://hl7.org/fhir/ValueSet/administrative-gender";
    private static final String OTHER_VALUE_SET_URI = "http://example.org/fhir/ValueSet/other-codes";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        // IAccessorCache has no public implementation in the API surface under test, so a
        // plain stub collaborator is injected. None of the tested methods consult the cache.
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------ helpers

    private ElementDefinitionBindingComponentAccessorR4 newAccessor(
            ElementDefinitionBindingComponent bindingComponent) {
        return new ElementDefinitionBindingComponentAccessorR4(this.cache, bindingComponent);
    }

    private static ElementDefinitionBindingComponent emptyComponent() {
        return new ElementDefinitionBindingComponent();
    }

    private static ElementDefinitionBindingComponent componentWithStrength(
            Enumerations.BindingStrength strength) throws Exception {
        ElementDefinitionBindingComponent component = emptyComponent();
        component.setStrength(strength);
        return component;
    }

    private static ElementDefinitionBindingComponent componentWithValueSet(String uri) {
        ElementDefinitionBindingComponent component = emptyComponent();
        component.setValueSet(uri);
        return component;
    }

    // ------------------------------------------------------- constructor / contract

    @Test
    public void constructorProducesAccessorForTheWholeInterfaceHierarchy() {
        ElementDefinitionBindingComponent component = emptyComponent();

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertNotNull(accessor.toString());

        // a pristine component carries no binding information whatsoever
        assertFalse(component.hasStrength());
        assertFalse(component.hasValueSet());
        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    // ---------------------------------------------------------------- isRequired()

    @Test
    public void isRequiredIsTrueForRequiredStrength() throws Exception {
        ElementDefinitionBindingComponent component =
                componentWithStrength(Enumerations.BindingStrength.REQUIRED);
        assertTrue(component.hasStrength());

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        Optional<Boolean> result = accessor.isRequired();
        assertTrue("isRequired() must be answered for a known strength", result.isPresent());
        assertTrue(result.get().booleanValue());
        assertEquals(Optional.of(Boolean.TRUE), result);
    }

    @Test
    public void isRequiredIsFalseForEveryNonRequiredStrength() throws Exception {
        Enumerations.BindingStrength[] nonRequired = {
            Enumerations.BindingStrength.EXAMPLE,
            Enumerations.BindingStrength.EXTENSIBLE,
            Enumerations.BindingStrength.PREFERRED
        };

        for (Enumerations.BindingStrength strength : nonRequired) {
            ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(componentWithStrength(strength));
            assertEquals("unexpected isRequired() for " + strength,
                    Optional.of(Boolean.FALSE), accessor.isRequired());
        }
    }

    @Test
    public void isRequiredIsFalseForStoredButUnsupportedStrengthConstant() throws Exception {
        // NULL is a stored value, so hasStrength() is true and isRequired() must answer false
        // (it is not REQUIRED) - while getStrength() cannot translate it (see below).
        ElementDefinitionBindingComponent component = componentWithStrength(Enumerations.BindingStrength.NULL);
        assertTrue("NULL is still a stored strength value", component.hasStrength());

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
    }

    @Test
    public void isRequiredIsEmptyWhenNoStrengthIsConfigured() {
        ElementDefinitionBindingComponent component = emptyComponent();
        assertFalse(component.hasStrength());

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.isRequired());
    }

    // --------------------------------------------------------------- getStrength()

    @Test
    public void getStrengthTranslatesEverySupportedModelValue() throws Exception {
        Map<Enumerations.BindingStrength, BindingStrength> expectedMappings = new LinkedHashMap<>();
        expectedMappings.put(Enumerations.BindingStrength.EXAMPLE, BindingStrength.EXAMPLE);
        expectedMappings.put(Enumerations.BindingStrength.EXTENSIBLE, BindingStrength.EXTENSIBLE);
        expectedMappings.put(Enumerations.BindingStrength.PREFERRED, BindingStrength.PREFERRED);
        expectedMappings.put(Enumerations.BindingStrength.REQUIRED, BindingStrength.REQUIRED);

        for (Map.Entry<Enumerations.BindingStrength, BindingStrength> mapping : expectedMappings.entrySet()) {
            ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(componentWithStrength(mapping.getKey()));

            Optional<BindingStrength> actual = accessor.getStrength();

            assertTrue("no strength reported for " + mapping.getKey(), actual.isPresent());
            assertEquals("wrong translation for " + mapping.getKey(), mapping.getValue(), actual.get());
            // the translated value must agree with isRequired()
            assertEquals(mapping.getKey() == Enumerations.BindingStrength.REQUIRED,
                    accessor.isRequired().get().booleanValue());
        }
    }

    @Test
    public void getStrengthIsEmptyForStoredButUnsupportedStrengthConstant() throws Exception {
        ElementDefinitionBindingComponent component = componentWithStrength(Enumerations.BindingStrength.NULL);
        assertTrue(component.hasStrength());

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        // falls through the switch default branch
        assertEquals(Optional.empty(), accessor.getStrength());
    }

    @Test
    public void getStrengthIsEmptyWhenNoStrengthIsConfigured() {
        ElementDefinitionBindingComponent component = emptyComponent();
        assertFalse(component.hasStrength());

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getStrength());
    }

    // -------------------------------------------------------------- getValueSet()

    @Test
    public void getValueSetReturnsTheConfiguredUri() {
        ElementDefinitionBindingComponent component = componentWithValueSet(VALUE_SET_URI);
        assertTrue(component.hasValueSet());

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.of(VALUE_SET_URI), accessor.getValueSet());
        // repeated reads must not consume or alter the wrapped component
        assertEquals(Optional.of(VALUE_SET_URI), accessor.getValueSet());
    }

    @Test
    public void getValueSetIsEmptyWhenNoUriIsConfigured() {
        ElementDefinitionBindingComponent component = emptyComponent();
        assertFalse(component.hasValueSet());

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    // ------------------------------------------- live view on the wrapped component

    @Test
    public void accessorsReflectLaterChangesOfTheWrappedComponent() throws Exception {
        ElementDefinitionBindingComponent component = componentWithValueSet(VALUE_SET_URI);
        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.of(VALUE_SET_URI), accessor.getValueSet());
        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.isRequired());

        component.setValueSet(OTHER_VALUE_SET_URI);
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        assertEquals(Optional.of(OTHER_VALUE_SET_URI), accessor.getValueSet());
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
    }

    @Test
    public void allThreeAccessorsAgreeOnTheSameWrappedComponent() throws Exception {
        ElementDefinitionBindingComponent component = componentWithValueSet(VALUE_SET_URI);
        component.setStrength(Enumerations.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(VALUE_SET_URI), accessor.getValueSet());
    }
}
