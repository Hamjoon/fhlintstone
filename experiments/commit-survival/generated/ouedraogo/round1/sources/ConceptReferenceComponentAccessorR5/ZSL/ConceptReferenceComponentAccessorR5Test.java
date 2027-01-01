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
import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR5}.
 */
public class ConceptReferenceComponentAccessorR5Test {

    /**
     * Creates a new (real) {@link ConceptReferenceComponent} with the given code and display.
     * A {@code null} argument means "not set".
     */
    private static ConceptReferenceComponent newComponent(final String code, final String display) {
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        if (code != null) {
            component.setCode(code);
        }
        if (display != null) {
            component.setDisplay(display);
        }
        return component;
    }

    /**
     * Creates a new accessor wrapping a freshly created component.
     */
    private static ConceptReferenceComponentAccessorR5 newAccessor(final String code, final String display) {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        return new ConceptReferenceComponentAccessorR5(cache, newComponent(code, display));
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ConceptReferenceComponent component = newComponent("code", "display");

        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        assertThat(accessor, Matchers.notNullValue());
    }

    @Test
    public void testAccessorIsInstanceOfExpectedTypes() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("a-code", "a-display");

        assertThat(accessor, Matchers.instanceOf(Accessor.class));
        assertThat(accessor, Matchers.instanceOf(BaseAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(ElementAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(BackboneElementAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(IConceptReferenceComponentAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBaseAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IAccessor.class));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsEmptyIfCodeNotSet() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(null, "only-display");

        final Optional<String> code = accessor.getCode();

        assertThat(code, Matchers.notNullValue());
        assertThat(code.isPresent(), Matchers.is(false));
        assertThat(code, Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetCodeReturnsEmptyOnFreshComponent() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        assertThat(component.hasCode(), Matchers.is(false));
        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetCodeReturnsSetValue() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("some-code", "some-display");

        final Optional<String> code = accessor.getCode();

        assertThat(code.isPresent(), Matchers.is(true));
        assertThat(code.get(), Matchers.is("some-code"));
        assertThat(code, Matchers.is(Optional.of("some-code")));
    }

    @Test
    public void testGetCodeReturnsSetCodeEvenWithoutDisplay() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("just-a-code", null);

        assertThat(accessor.getCode(), Matchers.is(Optional.of("just-a-code")));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetCodeReflectsChangesOfWrappedComponent() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));

        component.setCode("later-code");

        assertThat(accessor.getCode(), Matchers.is(Optional.of("later-code")));
    }

    @Test
    public void testGetCodeIsIdempotent() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("stable-code", "stable-display");

        assertThat(accessor.getCode(), Matchers.is(accessor.getCode()));
        assertThat(accessor.getCode(), Matchers.is(Optional.of("stable-code")));
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsEmptyIfDisplayNotSet() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("only-code", null);

        final Optional<String> display = accessor.getDisplay();

        assertThat(display, Matchers.notNullValue());
        assertThat(display.isPresent(), Matchers.is(false));
        assertThat(display, Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetDisplayReturnsEmptyOnFreshComponent() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        assertThat(component.hasDisplay(), Matchers.is(false));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetDisplayReturnsSetValue() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("some-code", "some-display");

        final Optional<String> display = accessor.getDisplay();

        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.is("some-display"));
        assertThat(display, Matchers.is(Optional.of("some-display")));
    }

    @Test
    public void testGetDisplayReturnsSetDisplayEvenWithoutCode() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(null, "just-a-display");

        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("just-a-display")));
        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetDisplayReflectsChangesOfWrappedComponent() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        assertThat(accessor.getDisplay(), Matchers.is(Optional.empty()));

        component.setDisplay("later-display");

        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("later-display")));
    }

    @Test
    public void testGetDisplayIsIdempotent() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("stable-code", "stable-display");

        assertThat(accessor.getDisplay(), Matchers.is(accessor.getDisplay()));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("stable-display")));
    }

    // ------------------------------------------------------------------
    // combinations
    // ------------------------------------------------------------------

    @Test
    public void testCodeAndDisplayAreIndependent() {
        final ConceptReferenceComponentAccessorR5 both = newAccessor("c", "d");
        assertThat(both.getCode(), Matchers.is(Optional.of("c")));
        assertThat(both.getDisplay(), Matchers.is(Optional.of("d")));

        final ConceptReferenceComponentAccessorR5 neither = newAccessor(null, null);
        assertThat(neither.getCode(), Matchers.is(Optional.empty()));
        assertThat(neither.getDisplay(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testSpecialCharactersInCodeAndDisplay() {
        final String code = "urn:oid:1.2.3.4#special-char";
        final String display = "umlaut: äöü ß - symbol: %&/()=";

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(code, display);

        assertThat(accessor.getCode().isPresent(), Matchers.is(true));
        assertThat(accessor.getDisplay().isPresent(), Matchers.is(true));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("c", "d");

        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsWithNullIsFalse() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("c", "d");

        assertFalse(accessor.equals(null));
    }

    @Test
    public void testEqualsWithOtherTypeIsFalse() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("c", "d");

        assertFalse(accessor.equals("a string"));
        assertFalse(accessor.equals(new ConceptReferenceComponent()));
    }

    @Test
    public void testAccessorsWrappingDifferentComponentsAreNotEqual() {
        final ConceptReferenceComponentAccessorR5 one = newAccessor("code-one", "display-one");
        final ConceptReferenceComponentAccessorR5 other = newAccessor("code-two", "display-two");

        assertFalse(one.equals(other));
        assertFalse(other.equals(one));
    }

    @Test
    public void testHashCodeIsStable() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("c", "d");

        final int first = accessor.hashCode();
        assertEquals(first, accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // inherited structure access (smoke tests)
    // ------------------------------------------------------------------

    @Test
    public void testChildrenIsAvailable() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("c", "d");

        assertThat(accessor.children(), Matchers.notNullValue());
    }

    @Test
    public void testGetChildByNameIsAvailable() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("c", "d");

        assertThat(accessor.getChildByName("does-not-exist"), Matchers.notNullValue());
        assertThat(accessor.getChildByName("does-not-exist").isPresent(), Matchers.is(false));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testChildrenListIsImmutable() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor("c", "d");

        final java.util.List<IPropertyAccessor> children = accessor.children();
        children.clear();
    }
}
