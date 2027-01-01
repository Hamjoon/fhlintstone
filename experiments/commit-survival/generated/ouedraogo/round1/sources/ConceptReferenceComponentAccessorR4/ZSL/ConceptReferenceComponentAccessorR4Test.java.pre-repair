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
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR4}.
 */
public class ConceptReferenceComponentAccessorR4Test {

    /**
     * Minimal, hand written cache implementation. No behaviour is required by the
     * accessor itself, therefore every lookup simply yields {@code null}.
     */
    private static final class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private static ConceptReferenceComponentAccessorR4 accessorFor(ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR4(new TestAccessorCache(), component);
    }

    // ---------------------------------------------------------------------
    // construction / type hierarchy
    // ---------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        ConceptReferenceComponentAccessorR4 accessor = accessorFor(new ConceptReferenceComponent());
        assertNotNull(accessor);
    }

    @Test
    public void testAccessorExtendsExpectedTypes() {
        ConceptReferenceComponentAccessorR4 accessor = accessorFor(new ConceptReferenceComponent());

        assertTrue(accessor instanceof ConceptReferenceComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
    }

    @Test
    public void testTwoAccessorsWrappingDifferentComponentsAgreeOnEmptiness() {
        ConceptReferenceComponentAccessorR4 first = accessorFor(new ConceptReferenceComponent());
        ConceptReferenceComponentAccessorR4 second = accessorFor(new ConceptReferenceComponent());

        assertThat(first.getCode(), Matchers.is(second.getCode()));
        assertThat(first.getDisplay(), Matchers.is(second.getDisplay()));
    }

    // ---------------------------------------------------------------------
    // getCode()
    // ---------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueIfPresent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("http://terminology.hl7.org/CodeSystem/v3-ActCode#AMB");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("http://terminology.hl7.org/CodeSystem/v3-ActCode#AMB", code.get());
        assertThat(code, Matchers.is(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode#AMB")));
    }

    @Test
    public void testGetCodeReturnsEmptyIfNotPresent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertFalse(component.hasCode());
        Optional<String> code = accessor.getCode();
        assertFalse(code.isPresent());
        assertThat(code, Matchers.is(Optional.empty()));
        assertNull(code.orElse(null));
    }

    @Test
    public void testGetCodeReturnsEmptyStringIfExplicitlySetToEmptyString() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("", code.get());
    }

    @Test
    public void testGetCodeReflectsChangesMadeAfterConstruction() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));

        component.setCode("code-A");
        assertThat(accessor.getCode(), Matchers.is(Optional.of("code-A")));

        component.setCode("code-B");
        assertThat(accessor.getCode(), Matchers.is(Optional.of("code-B")));
    }

    @Test
    public void testGetCodeIsRepeatableAndDoesNotChangeModel() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("stable-code");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getCode(), Matchers.is(Optional.of("stable-code")));
        assertThat(accessor.getCode(), Matchers.is(Optional.of("stable-code")));
        assertThat(accessor.getCode(), Matchers.is(Optional.of("stable-code")));

        assertTrue(component.hasCode());
        assertEquals("stable-code", component.getCode());
    }

    @Test
    public void testGetCodeDoesNotTouchDisplay() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("only-code");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getCode(), Matchers.is(Optional.of("only-code")));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.empty()));
        assertFalse(component.hasDisplay());
    }

    // ---------------------------------------------------------------------
    // getDisplay()
    // ---------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsValueIfPresent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Ambulatory");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent());
        assertEquals("Ambulatory", display.get());
        assertThat(display, Matchers.is(Optional.of("Ambulatory")));
    }

    @Test
    public void testGetDisplayReturnsEmptyIfNotPresent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertFalse(component.hasDisplay());
        Optional<String> display = accessor.getDisplay();
        assertFalse(display.isPresent());
        assertThat(display, Matchers.is(Optional.empty()));
        assertEquals("fallback", display.orElse("fallback"));
    }

    @Test
    public void testGetDisplayReturnsEmptyStringIfExplicitlySetToEmptyString() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent());
        assertEquals("", display.get());
    }

    @Test
    public void testGetDisplayReflectsChangesMadeAfterConstruction() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getDisplay(), Matchers.is(Optional.empty()));

        component.setDisplay("first");
        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("first")));

        component.setDisplay("second");
        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("second")));
    }

    @Test
    public void testGetDisplayIsRepeatableAndDoesNotChangeModel() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("repeatable display");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("repeatable display")));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("repeatable display")));

        assertTrue(component.hasDisplay());
        assertEquals("repeatable display", component.getDisplay());
    }

    @Test
    public void testGetDisplayDoesNotTouchCode() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("only-display");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("only-display")));
        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));
        assertFalse(component.hasCode());
    }

    // ---------------------------------------------------------------------
    // combinations
    // ---------------------------------------------------------------------

    @Test
    public void testBothCodeAndDisplayPresent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("some-code");
        component.setDisplay("Some Display");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getCode(), Matchers.is(Optional.of("some-code")));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("Some Display")));
    }

    @Test
    public void testBothCodeAndDisplayAbsent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testCodePresentButDisplayAbsentAndVice versa() {
        ConceptReferenceComponent first = new ConceptReferenceComponent();
        first.setCode("c1");
        ConceptReferenceComponent second = new ConceptReferenceComponent();
        second.setDisplay("d2");

        ConceptReferenceComponentAccessorR4 firstAccessor = accessorFor(first);
        ConceptReferenceComponentAccessorR4 secondAccessor = accessorFor(second);

        assertThat(firstAccessor.getCode(), Matchers.is(Optional.of("c1")));
        assertThat(firstAccessor.getDisplay(), Matchers.is(Optional.empty()));

        assertThat(secondAccessor.getCode(), Matchers.is(Optional.empty()));
        assertThat(secondAccessor.getDisplay(), Matchers.is(Optional.of("d2")));
    }

    @Test
    public void testUnicodeValuesAreReturnedUnchanged() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("umlaut-\u00E4-\u00F6-\u00FC");
        component.setDisplay("\u00C4rzte \u2013 \u4E2D\u6587 \uD83D\uDE00");

        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertThat(accessor.getCode(), Matchers.is(Optional.of("umlaut-\u00E4-\u00F6-\u00FC")));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.of("\u00C4rzte \u2013 \u4E2D\u6587 \uD83D\uDE00")));
    }

    @Test
    public void testChildrenAndChildLookupDoNotFailForEmptyComponent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor = accessorFor(component);

        assertNotNull(accessor.children());
        assertNotNull(accessor.getChildByName("code"));
        assertNotNull(accessor.getChildByName("display"));
    }
}
