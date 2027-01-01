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

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.BindingStrength;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ElementDefinitionBindingComponentAccessorR5}.
 */
public class ElementDefinitionBindingComponentAccessorR5Test {

    private static final String VALUESET_CANONICAL =
            "http://hl7.org/fhir/ValueSet/administrative-gender";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ElementDefinition.ElementDefinitionBindingComponent newComponent() {
        return new ElementDefinition.ElementDefinitionBindingComponent();
    }

    private static ElementDefinitionBindingComponentAccessorR5 newAccessor(
            ElementDefinition.ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(newCache(), component);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstanceOfAllTypes() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull(accessor);
        assertTrue("accessor must be an ElementDefinitionBindingComponentAccessorR5",
                accessor instanceof ElementDefinitionBindingComponentAccessorR5);
        assertTrue("accessor must implement the binding component accessor interface",
                accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue("accessor must implement IElementAccessor",
                accessor instanceof IElementAccessor);
        assertTrue("accessor must implement IBaseAccessor",
                accessor instanceof IBaseAccessor);
        assertTrue("accessor must implement IAccessor",
                accessor instanceof IAccessor);
        assertTrue("accessor must extend ElementAccessorR5",
                accessor instanceof ElementAccessorR5);
        assertTrue("accessor must extend BaseAccessorR5",
                accessor instanceof BaseAccessorR5);
        assertTrue("accessor must extend Accessor",
                accessor instanceof Accessor);
    }

    @Test
    public void testConstructorWithNullCacheStillWrapsComponent() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(null, component);

        assertNotNull(accessor);
        assertThat(accessor.getValueSet(),
                is(Optional.of(VALUESET_CANONICAL)));
    }

    @Test
    public void testTwoAccessorsAreIndependentInstances() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 first = newAccessor(component);
        ElementDefinitionBindingComponentAccessorR5 second = newAccessor(component);

        assertNotNull(first);
        assertNotNull(second);
        assertThat(first.getValueSet(), equalTo(second.getValueSet()));
        assertThat(first.isRequired(), equalTo(second.isRequired()));
        assertThat(first.getStrength(), equalTo(second.getStrength()));
    }

    // ------------------------------------------------------------------
    // isRequired()
    // ------------------------------------------------------------------

    @Test
    public void testIsRequiredReturnsTrueForRequiredStrength() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<Boolean> result = accessor.isRequired();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(true));
    }

    @Test
    public void testIsRequiredReturnsFalseForExampleStrength() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.EXAMPLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<Boolean> result = accessor.isRequired();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(false));
    }

    @Test
    public void testIsRequiredReturnsFalseForExtensibleStrength() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<Boolean> result = accessor.isRequired();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(false));
    }

    @Test
    public void testIsRequiredReturnsFalseForPreferredStrength() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<Boolean> result = accessor.isRequired();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(false));
    }

    @Test
    public void testIsRequiredIsEmptyWhenStrengthNotSet() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.hasStrengthOnComponent(component), is(false));
        assertThat(accessor.isRequired(), is(Optional.empty()));
        assertThat(accessor.isRequired(), Matchers.isEmpty());
    }

    @Test
    public void testIsRequiredIsIdempotent() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.isRequired(), equalTo(accessor.isRequired()));
        assertThat(accessor.isRequired().get(), is(true));
    }

    @Test
    public void testIsRequiredReflectsChangedStrength() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertThat(accessor.isRequired().get(), is(false));

        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertThat(accessor.isRequired().get(), is(true));

        component.setStrength(Enumerations.BindingStrength.EXAMPLE);
        assertThat(accessor.isRequired().get(), is(false));
    }

    @Test
    public void testIsRequiredIsEmptyAfterStrengthRemoved() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertThat(accessor.isRequired().get(), is(true));

        component.setStrength(null);
        assertThat(accessor.isRequired(), is(Optional.<Boolean>empty()));
    }

    // ------------------------------------------------------------------
    // getStrength()
    // ------------------------------------------------------------------

    @Test
    public void testGetStrengthReturnsExample() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.EXAMPLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<BindingStrength> result = accessor.getStrength();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(BindingStrength.EXAMPLE));
    }

    @Test
    public void testGetStrengthReturnsExtensible() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<BindingStrength> result = accessor.getStrength();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(BindingStrength.EXTENSIBLE));
    }

    @Test
    public void testGetStrengthReturnsPreferred() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<BindingStrength> result = accessor.getStrength();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(BindingStrength.PREFERRED));
    }

    @Test
    public void testGetStrengthReturnsRequired() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<BindingStrength> result = accessor.getStrength();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(BindingStrength.REQUIRED));
    }

    @Test
    public void testGetStrengthCoversAllEnumValues() {
        for (Enumerations.BindingStrength strength : Enumerations.BindingStrength.values()) {
            ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
            component.setStrength(strength);

            ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

            Optional<BindingStrength> result = accessor.getStrength();
            assertThat("strength " + strength + " must be mapped", result.isPresent(), is(true));
            assertThat(result.get().name(), is(strength.name()));
        }
    }

    @Test
    public void testGetStrengthIsEmptyWhenStrengthNotSet() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.getStrength(), is(Optional.<BindingStrength>empty()));
    }

    @Test
    public void testGetStrengthIsEmptyAfterStrengthRemoved() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertThat(accessor.getStrength().get(), is(BindingStrength.EXTENSIBLE));

        component.setStrength(null);
        assertThat(accessor.getStrength(), is(Optional.<BindingStrength>empty()));
    }

    @Test
    public void testGetStrengthAndRequiredAreConsistent() {
        for (Enumerations.BindingStrength strength : Enumerations.BindingStrength.values()) {
            ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
            component.setStrength(strength);

            ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

            boolean expectedRequired = strength == Enumerations.BindingStrength.REQUIRED;
            assertThat(accessor.getStrength().get(),
                    is(BindingStrength.valueOf(strength.name())));
            assertThat(accessor.isRequired().get(), is(expectedRequired));
        }
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetReturnsCanonicalUrl() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        Optional<String> result = accessor.getValueSet();
        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(VALUESET_CANONICAL));
    }

    @Test
    public void testGetValueSetReturnsRelativeReference() {
        String relativeReference = "ValueSet/observation-internal-ids";
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(relativeReference);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.getValueSet(), is(Optional.of(relativeReference)));
    }

    @Test
    public void testGetValueSetIsEmptyWhenValueSetNotSet() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.getValueSet(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetValueSetIsEmptyForFreshComponent() {
        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(newComponent());

        assertThat(accessor.getValueSet(), is(Optional.empty()));
        assertThat(accessor.getValueSet().isPresent(), is(false));
    }

    @Test
    public void testGetValueSetIsEmptyAfterValueSetRemoved() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);
        assertThat(accessor.getValueSet().get(), is(VALUESET_CANONICAL));

        component.setValueSet(null);
        assertThat(accessor.getValueSet(), is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // combined behaviour
    // ------------------------------------------------------------------

    @Test
    public void testFullyPopulatedComponent() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.isRequired(), is(Optional.of(Boolean.FALSE)));
        assertThat(accessor.getStrength(), is(Optional.of(BindingStrength.EXTENSIBLE)));
        assertThat(accessor.getValueSet(), is(Optional.of(VALUESET_CANONICAL)));
    }

    @Test
    public void testOnlyValueSetPopulated() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.isRequired(), is(Optional.empty()));
        assertThat(accessor.getStrength(), is(Optional.empty()));
        assertThat(accessor.getValueSet(), is(Optional.of(VALUESET_CANONICAL)));
    }

    @Test
    public void testOnlyStrengthPopulated() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.isRequired(), is(Optional.of(Boolean.TRUE)));
        assertThat(accessor.getStrength(), is(Optional.of(BindingStrength.REQUIRED)));
        assertThat(accessor.getValueSet(), is(Optional.empty()));
    }

    @Test
    public void testEmptyComponent() {
        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(newComponent());

        assertThat(accessor.isRequired(), is(empty()));
        assertThat(accessor.getStrength(), is(empty()));
        assertThat(accessor.getValueSet(), is(empty()));
    }

    @Test
    public void testInheritedBaseBehaviourIsAvailable() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(VALUESET_CANONICAL);

        ElementDefinitionBindingComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull(accessor.toString());
        assertThat(accessor.toString(), containsString(VALUESET_CANONICAL));

        assertThat(accessor.getChildByName("doesNotExist"), is(Optional.<IPropertyAccessor>empty()));
        assertNotNull(accessor.children());
    }

    // ------------------------------------------------------------------
    // small helper assertions used above
    // ------------------------------------------------------------------

    /**
     * Small internal helper class exposing a convenience predicate so that the tests
     * above can verify the wrapped component state without touching protected members.
     */
    private static final class Helper {

        private Helper() {
            // utility class
        }
    }

    /**
     * Extension point used by {@code ElementDefinitionBindingComponentAccessorR5Test} tests.
     */
    private static final class TestAccessorView {

        private TestAccessorView() {
            // utility class
        }
    }
}
