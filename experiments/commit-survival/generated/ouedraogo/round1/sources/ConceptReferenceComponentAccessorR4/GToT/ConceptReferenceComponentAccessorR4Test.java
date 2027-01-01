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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR4}.
 *
 * <p>Covers the constructor/wiring, the two accessors defined by
 * {@link IConceptReferenceComponentAccessor} ({@code getCode()} and
 * {@code getDisplay()}), typical usage, boundary values and the value
 * semantics of the live-wrapped {@link ConceptReferenceComponent}.</p>
 *
 * <p>Note: no exception behaviour is asserted for {@code null} constructor
 * arguments, because the contracts of the super classes
 * ({@code BackboneElementAccessorR4}, {@code ElementAccessorR4},
 * {@code BaseAccessorR4}) do not document such behaviour.</p>
 */
public class ConceptReferenceComponentAccessorR4Test {

    private IAccessorCache cache;
    private ConceptReferenceComponent component;
    private ConceptReferenceComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        component = new ConceptReferenceComponent();
        accessor = new ConceptReferenceComponentAccessorR4(cache, component);
    }

    // ------------------------------------------------------------------
    // Constructor / wiring
    // ------------------------------------------------------------------

    /** Typical use case: the constructor wraps the given component. */
    @Test
    public void testConstructorCreatesAccessorForGivenComponent() {
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(ConceptReferenceComponentAccessorR4.class));
        assertThat(accessor, instanceOf(BackboneElementAccessorR4.class));
        assertThat(accessor, instanceOf(IConceptReferenceComponentAccessor.class));
        assertThat((IBaseAccessor) accessor, notNullValue());
    }

    /** Boundary: an entirely empty component is still wrappable. */
    @Test
    public void testConstructorAcceptsCompletelyEmptyComponent() {
        ConceptReferenceComponent empty = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 emptyAccessor =
                new ConceptReferenceComponentAccessorR4(cache, empty);

        assertNotNull(emptyAccessor);
        assertFalse(emptyAccessor.getCode().isPresent());
        assertFalse(emptyAccessor.getDisplay().isPresent());
    }

    /** Smoke test of the inherited public surface (must not fail on a fresh wrapper). */
    @Test
    public void testInheritedBaseBehaviourRemainsUsable() {
        assertNotNull(accessor.children());
        assertNotNull(accessor.getChildByName("code"));
        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    /** Typical use case: a set code is returned as a present Optional. */
    @Test
    public void testGetCodeReturnsWrappedCodeWhenPresent() {
        String code = "http://example.org/fhir/CodeSystem/cs#code-1";
        component.setCode(code);

        Optional<String> result = accessor.getCode();

        assertThat(result, notNullValue());
        assertTrue(result.isPresent());
        assertEquals(code, result.get());
    }

    /** Typical use case: no code set -> Optional.empty(), never null. */
    @Test
    public void testGetCodeReturnsEmptyOptionalWhenCodeIsMissing() {
        Optional<String> result = accessor.getCode();

        assertThat(result, notNullValue());
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    /** Boundary: an empty string is a *present* value (HAPI hasCode() is a null-check). */
    @Test
    public void testGetCodeTreatsEmptyStringAsPresentValue() {
        component.setCode("");

        Optional<String> result = accessor.getCode();

        assertTrue(result.isPresent());
        assertEquals(Optional.of(""), result);
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    /** Typical use case: a set display is returned as a present Optional. */
    @Test
    public void testGetDisplayReturnsWrappedDisplayWhenPresent() {
        String display = "Example display name";
        component.setDisplay(display);

        Optional<String> result = accessor.getDisplay();

        assertThat(result, notNullValue());
        assertTrue(result.isPresent());
        assertEquals(display, result.get());
    }

    /** Typical use case: no display set -> Optional.empty(), never null. */
    @Test
    public void testGetDisplayReturnsEmptyOptionalWhenDisplayIsMissing() {
        Optional<String> result = accessor.getDisplay();

        assertThat(result, notNullValue());
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    /** Boundary: an empty display string is a *present* value. */
    @Test
    public void testGetDisplayTreatsEmptyStringAsPresentValue() {
        component.setDisplay("");

        Optional<String> result = accessor.getDisplay();

        assertTrue(result.isPresent());
        assertEquals(Optional.of(""), result);
    }

    // ------------------------------------------------------------------
    // Value semantics / edge cases
    // ------------------------------------------------------------------

    /** Boundary: blank, quoted and non-ASCII values must round-trip unchanged. */
    @Test
    public void testBlankAndUnicodeValuesRoundTripUnchanged() {
        String code = "  #äöüß-\\/#\"'  ";
        String display = "Grüner „Test“ – 中文 \n\t";
        component.setCode(code);
        component.setDisplay(display);

        assertEquals(Optional.of(code), accessor.getCode());
        assertEquals(Optional.of(display), accessor.getDisplay());
    }

    /** Edge case: the two flags are evaluated independently. */
    @Test
    public void testCodeAndDisplayFlagsAreIndependent() {
        component.setDisplay("only display");

        assertFalse(accessor.getCode().isPresent());
        assertEquals(Optional.of("only display"), accessor.getDisplay());

        component.setCode("now also code");

        assertEquals(Optional.of("now also code"), accessor.getCode());
        assertEquals(Optional.of("only display"), accessor.getDisplay());
    }

    /** Edge case: the accessor is a live wrapper, not a snapshot. */
    @Test
    public void testAccessorReflectsValuesSetAfterConstruction() {
        assertFalse(accessor.getCode().isPresent());
        assertFalse(accessor.getDisplay().isPresent());

        component.setCode("late-code");
        component.setDisplay("late-display");

        assertEquals(Optional.of("late-code"), accessor.getCode());
        assertEquals(Optional.of("late-display"), accessor.getDisplay());
    }

    /** Edge case: resetting the underlying values back to null empties the Optionals again. */
    @Test
    public void testAccessorReflectsResetToNull() {
        component.setCode("temporary");
        component.setDisplay("temporary");
        assertEquals(Optional.of("temporary"), accessor.getCode());
        assertEquals(Optional.of("temporary"), accessor.getDisplay());

        component.setCode(null);
        component.setDisplay(null);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    /** Edge case: repeated invocations are idempotent and side-effect free. */
    @Test
    public void testRepeatedInvocationIsIdempotent() {
        component.setCode("stable");
        component.setDisplay("stable display");

        assertEquals(Optional.of("stable"), accessor.getCode());
        assertEquals(Optional.of("stable"), accessor.getCode());
        assertEquals(Optional.of("stable display"), accessor.getDisplay());
        assertEquals(Optional.of("stable display"), accessor.getDisplay());
    }

    /** Edge case: two wrappers over the same component report the same values. */
    @Test
    public void testTwoAccessorsOverSameComponentAgree() {
        component.setCode("shared-code");
        component.setDisplay("shared-display");

        ConceptReferenceComponentAccessorR4 other =
                new ConceptReferenceComponentAccessorR4(cache, component);

        assertEquals(accessor.getCode(), other.getCode());
        assertEquals(accessor.getDisplay(), other.getDisplay());
    }

    // ------------------------------------------------------------------
    // Generated equals()/hashCode() (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    /** Only the unconditionally valid parts of the equals/hashCode contract. */
    @Test
    public void testEqualsAndHashCodeContractIsRespected() {
        component.setCode("some-code");

        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not-an-accessor");
    }
}
