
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
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR5}.
 *
 * <p>Only real HAPI R5 model objects ({@link ValueSet.ConceptReferenceComponent}) are used.
 * The single collaborator of the class under test, {@link IAccessorCache}, has no publicly
 * available implementation, therefore a test double is supplied for it. No class of the
 * library under test is mocked or subclassed.</p>
 */
public class ConceptReferenceComponentAccessorR5Test {

    private static final String CODE = "code-1";
    private static final String DISPLAY = "Display one";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates a fresh (unstubbed) cache test double.
     */
    private static IAccessorCache cache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /**
     * Creates a real, empty R5 {@code ConceptReferenceComponent}.
     */
    private static ValueSet.ConceptReferenceComponent newComponent() {
        return new ValueSet.ConceptReferenceComponent();
    }

    private static ConceptReferenceComponentAccessorR5 newAccessor(
            final ValueSet.ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR5(cache(), component);
    }

    private static String repeat(final char c, final int times) {
        final StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(c);
        }
        return builder.toString();
    }

    // ------------------------------------------------------------------
    // constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapperForGivenComponent() {
        final ValueSet.ConceptReferenceComponent component = newComponent();

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull("the constructor must produce a usable accessor", accessor);
        assertTrue("must implement IConceptReferenceComponentAccessor",
                accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue("must implement IBackboneElementAccessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must implement IElementAccessor", accessor instanceof IElementAccessor);
        assertTrue("must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("must implement IAccessor", accessor instanceof IAccessor);
        assertTrue("must be an Accessor", accessor instanceof Accessor);
        assertTrue("must extend BackboneElementAccessorR5",
                accessor instanceof BackboneElementAccessorR5);
        assertTrue("must extend ElementAccessorR5", accessor instanceof ElementAccessorR5);
    }

    @Test
    public void testTwoAccessorsForTheSameComponentAgree() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);
        component.setDisplay(DISPLAY);

        final ConceptReferenceComponentAccessorR5 first = newAccessor(component);
        final ConceptReferenceComponentAccessorR5 second = newAccessor(component);

        assertNotSame("each construction creates a new wrapper", first, second);
        assertEquals("both wrappers must read the same code", first.getCode(), second.getCode());
        assertEquals("both wrappers must read the same display", first.getDisplay(),
                second.getDisplay());
        assertThat(first.getCode(), is(Optional.of(CODE)));
        assertThat(second.getDisplay(), is(Optional.of(DISPLAY)));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeIsEmptyWhenComponentHasNoCode() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        assertFalse("precondition: a fresh component carries no code", component.hasCode());

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> code = accessor.getCode();
        assertNotNull("getCode() must never return null", code);
        assertFalse("a component without code must yield an empty Optional", code.isPresent());
        assertEquals(Optional.empty(), code);
        assertThat(code, is(Optional.<String>empty()));
    }

    @Test
    public void testGetCodeReturnsSetValue() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);
        assertTrue("precondition: the component now has a code", component.hasCode());

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> code = accessor.getCode();
        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, is(Optional.of(CODE)));
    }

    @Test
    public void testGetCodeReflectsComponentChangedAfterConstruction() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals("no code yet", Optional.empty(), accessor.getCode());

        component.setCode("late-code");
        assertThat(accessor.getCode(), is(Optional.of("late-code")));

        component.setCode("another-code");
        assertThat("the last written value wins", accessor.getCode(),
                is(Optional.of("another-code")));
    }

    @Test
    public void testGetCodeIsIdempotent() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(accessor.getCode(), accessor.getCode());
        assertEquals(accessor.getCode(), accessor.getCode());
        assertThat(accessor.getCode(), is(Optional.of(CODE)));

        final ConceptReferenceComponentAccessorR5 emptyAccessor = newAccessor(newComponent());
        assertEquals(Optional.empty(), emptyAccessor.getCode());
        assertEquals(Optional.empty(), emptyAccessor.getCode());
    }

    @Test
    public void testGetCodeReturnsVerbatimValuesIncludingSpecialCharacters() {
        final String[] values = new String[] {
            "urn:oid:1.2.3.4.5",
            "  leading and trailing whitespace  ",
            "with \"quotes\" and <angle brackets> / \\ backslash",
            "umlaut ä ö ü and emoji \uD83D\uDE00",
            "new\nline\tand\ttabs",
            repeat('x', 5000)
        };

        for (final String value : values) {
            final ValueSet.ConceptReferenceComponent component = newComponent();
            component.setCode(value);
            final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

            assertThat("value must be returned unchanged", accessor.getCode(),
                    is(Optional.of(value)));
            assertEquals(value, accessor.getCode().get());
        }
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayIsEmptyWhenComponentHasNoDisplay() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        assertFalse("precondition: a fresh component carries no display",
                component.hasDisplay());

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> display = accessor.getDisplay();
        assertNotNull("getDisplay() must never return null", display);
        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
        assertThat(display, is(Optional.<String>empty()));
    }

    @Test
    public void testGetDisplayReturnsSetValue() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        component.setDisplay(DISPLAY);
        assertTrue("precondition: the component now has a display", component.hasDisplay());

        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        final Optional<String> display = accessor.getDisplay();
        assertNotNull(display);
        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertThat(display, is(Optional.of(DISPLAY)));
    }

    @Test
    public void testGetDisplayReflectsComponentChangedAfterConstruction() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setDisplay("late-display");
        assertThat(accessor.getDisplay(), is(Optional.of("late-display")));

        component.setDisplay("another-display");
        assertThat(accessor.getDisplay(), is(Optional.of("another-display")));
    }

    @Test
    public void testGetDisplayIsIdempotent() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        component.setDisplay(DISPLAY);
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(accessor.getDisplay(), accessor.getDisplay());
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));

        final ConceptReferenceComponentAccessorR5 emptyAccessor = newAccessor(newComponent());
        assertEquals(Optional.empty(), emptyAccessor.getDisplay());
        assertEquals(Optional.empty(), emptyAccessor.getDisplay());
    }

    @Test
    public void testGetDisplayReturnsVerbatimValuesIncludingSpecialCharacters() {
        final String[] values = new String[] {
            "Simple display",
            "  padded display  ",
            "tab\tseparated\ndisplay",
            "äöü ß éè ê — \uD83D\uDE00",
            "a=b&c<d>e\"f'g",
            repeat('y', 5000)
        };

        for (final String value : values) {
            final ValueSet.ConceptReferenceComponent component = newComponent();
            component.setDisplay(value);
            final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);

            assertThat("display must be returned unchanged", accessor.getDisplay(),
                    is(Optional.of(value)));
            assertEquals(value, accessor.getDisplay().get());
        }
    }

    // ------------------------------------------------------------------
    // interaction of both accessors
    // ------------------------------------------------------------------

    @Test
    public void testCodeAndDisplayAreIndependent() {
        final ValueSet.ConceptReferenceComponent onlyCode = newComponent();
        onlyCode.setCode(CODE);
        final ConceptReferenceComponentAccessorR5 codeAccessor = newAccessor(onlyCode);
        assertThat(codeAccessor.getCode(), is(Optional.of(CODE)));
        assertEquals("display must stay empty", Optional.empty(), codeAccessor.getDisplay());

        final ValueSet.ConceptReferenceComponent onlyDisplay = newComponent();
        onlyDisplay.setDisplay(DISPLAY);
        final ConceptReferenceComponentAccessorR5 displayAccessor = newAccessor(onlyDisplay);
        assertEquals("code must stay empty", Optional.empty(), displayAccessor.getCode());
        assertThat(displayAccessor.getDisplay(), is(Optional.of(DISPLAY)));

        final ValueSet.ConceptReferenceComponent both = newComponent();
        both.setCode(CODE);
        both.setDisplay(DISPLAY);
        final ConceptReferenceComponentAccessorR5 bothAccessor = newAccessor(both);
        assertThat(bothAccessor.getCode(), is(Optional.of(CODE)));
        assertThat(bothAccessor.getDisplay(), is(Optional.of(DISPLAY)));
    }

    @Test
    public void testSettingValuesToNullRestoresEmptyOptionals() {
        final ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);
        component.setDisplay(DISPLAY);
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(component);
        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());

        component.setCode(null);
        component.setDisplay(null);

        assertEquals("a nulled code must be reported as absent", Optional.empty(),
                accessor.getCode());
        assertEquals("a nulled display must be reported as absent", Optional.empty(),
                accessor.getDisplay());

        // and can be filled again afterwards
        component.setCode(CODE);
        component.setDisplay(DISPLAY);
        assertThat(accessor.getCode(), is(Optional.of(CODE)));
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));
    }

    // ------------------------------------------------------------------
    // generated equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndRejectsForeignObjects() {
        final ConceptReferenceComponentAccessorR5 accessor = newAccessor(newComponent());

        assertEquals("equals must be reflexive", accessor, accessor);
        assertFalse("null must not be equal", accessor.equals(null));
        assertFalse("a String is not an accessor", accessor.equals("not an accessor"));
        assertFalse("the wrapped model object is not an accessor",
                accessor.equals(newComponent()));

        final int firstHash = accessor.hashCode();
        assertEquals("hashCode must be stable", firstHash, accessor.hashCode());
    }
}

