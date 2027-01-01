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
 * See the License TypeFixedValue_toString_Testspecific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.StringifiedValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TypeFixedValue_toString_Test {

    private static final String ELEMENT_ID = "element-1";

    private static final String CHILD_ELEMENT_ID_A = "child-a";

    private static final String CHILD_ELEMENT_ID_B = "child-b";

    /**
     * External model dependency of {@link TypeFixedValue}; only its textual representation matters here.
     */
    @Mock
    private StringifiedValue stringifiedValue;

    /**
     * Additional collaborator used to fill the internal component value list.
     */
    private ITypeFixedValue firstComponent;

    private ITypeFixedValue secondComponent;

    /**
     * Subject under test (fresh instance for every test method).
     */
    private TypeFixedValue target;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: reusable collaborators
        firstComponent = TypeFixedValue.builder().withElementId(CHILD_ELEMENT_ID_A).build();
        secondComponent = TypeFixedValue.builder().withElementId(CHILD_ELEMENT_ID_B).build();
        // GIVEN: a subject without a fixed value (builder default => Optional.empty())
        target = TypeFixedValue.builder().withElementId(ELEMENT_ID).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Drop references so nothing leaks between tests.
        target = null;
        firstComponent = null;
        secondComponent = null;
    }

    /**
     * Scenario matrix for the "fixed value present" branch.
     * Each row provides {@code elementId}, the text rendered by the {@link StringifiedValue}
     * and the fully expected {@code toString()} result.
     */
    static Stream<Arguments> fixedValueRenderingScenarios() {
        return Stream.of(// normal case: builder supplies a present Optional<StringifiedValue>
        Arguments.of("simpleElement", "StringValue[42]", "TypeFixedValue [elementID=simpleElement, value=StringValue[42]]"), // boundary: elementId was never set -> literal 'null' must be printed, no exception
        Arguments.of(null, "StringValue[7]", "TypeFixedValue [elementID=null, value=StringValue[7]]"), // boundary: empty elementId, no trimming/validation applied
        Arguments.of("", "v", "TypeFixedValue [elementID=, value=v]"), // robustness: newlines / trailing blanks are passed through verbatim
        Arguments.of("weird\nId", "line1\nline2 ", "TypeFixedValue [elementID=weird\nId, value=line1\nline2 ]"));
    }

    /**
     * Scenario matrix for the "no fixed value" branch.
     * Rows provide {@code elementId}, the ordered list of component texts and the expectation.
     */
    static Stream<Arguments> emptyValueRenderingScenarios() {
        return Stream.of(// boundary: no components at all -> '{ ' + '' + ' }' == two consecutive spaces
        Arguments.of("emptyComposite", Collections.<String>emptyList(), "TypeFixedValue [elementID=emptyComposite, values={  }]"), // normal case: exactly one component -> no separator introduced
        Arguments.of("oneChild", Collections.singletonList("ChildOne"), "TypeFixedValue [elementID=oneChild, values={ ChildOne }]"), // normal case: several components -> ', ' delimiter, insertion order preserved
        Arguments.of("twoChildren", Arrays.asList("ChildOne", "ChildTwo"), "TypeFixedValue [elementID=twoChildren, values={ ChildOne, ChildTwo }]"), // boundary: null elementId combined with the multi-value branch
        Arguments.of(null, Collections.singletonList("ChildOne"), "TypeFixedValue [elementID=null, values={ ChildOne }]"));
    }

    /**
     * Builds a {@link TypeFixedValue} carrying a fixed value whose {@code toString()} renders
     * {@code valueText}.
     */
    private static TypeFixedValue givenFixedValueRendering(final String elementId, final String valueText) {
        StringifiedValue value = mock(StringifiedValue.class);
        when(value.toString()).thenReturn(valueText);
        return TypeFixedValue.builder().withElementId(elementId).withValue(Optional.of(value)).build();
    }

    /**
     * Builds a component collaborator whose {@code toString()} renders {@code text}.
     */
    private static ITypeFixedValue givenComponentRendering(final String text) {
        ITypeFixedValue component = mock(ITypeFixedValue.class);
        when(component.toString()).thenReturn(text);
        return component;
    }

    /**
     * Injects {@code null} into the private {@code value} field to reproduce the broken state that
     * makes {@link TypeFixedValue#toString()} dereference a null {@link Optional}.
     * Reflection is used because the field is private and the public builder repairs null values.
     */
    private static void forceNullValue(final TypeFixedValue subject) throws ReflectiveOperationException {
        Field valueField = TypeFixedValue.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(subject, null);
    }

    @Test
    @DisplayName("toString() renders the single fixed value when one is present")
    void testToString_withFixedValue_rendersValueBranch() {
        // GIVEN
        TypeFixedValue given = TypeFixedValue.builder().withElementId(ELEMENT_ID).withValue(Optional.of(stringifiedValue)).build();
        // WHEN
        String actual = given.toString();
        // THEN
        assertNotNull(actual);
        assertEquals("TypeFixedValue [elementID=" + ELEMENT_ID + ", value=" + stringifiedValue + "]", actual);
        assertTrue(actual.startsWith("TypeFixedValue [elementID=" + ELEMENT_ID), "unexpected prefix");
        assertTrue(actual.endsWith("]"), "unexpected suffix");
        assertFalse(actual.contains("values={"), "single value branch must not render the component collection");
    }

    @Test
    @DisplayName("toString() ignores component values while a fixed value is present")
    void testToString_withFixedValue_ignoresComponentValues() {
        // GIVEN
        TypeFixedValue given = TypeFixedValue.builder().withElementId(ELEMENT_ID).withValue(Optional.of(stringifiedValue)).build();
        given.addComponentValue(firstComponent);
        given.addComponentValue(secondComponent);
        // WHEN
        String actual = given.toString();
        // THEN
        assertEquals("TypeFixedValue [elementID=" + ELEMENT_ID + ", value=" + stringifiedValue + "]", actual);
        assertFalse(actual.contains(CHILD_ELEMENT_ID_A));
        assertFalse(actual.contains(CHILD_ELEMENT_ID_B));
    }

    @Test
    @DisplayName("toString() is stable for repeated invocations")
    void testToString_withFixedValue_isRepeatable() {
        // GIVEN
        TypeFixedValue given = TypeFixedValue.builder().withElementId(ELEMENT_ID).withValue(Optional.of(stringifiedValue)).build();
        // WHEN
        String first = given.toString();
        String second = given.toString();
        // THEN
        assertEquals(first, second);
    }

    @Test
    @DisplayName("toString() renders an empty component collection when no value is present")
    void testToString_withoutFixedValue_noComponents() {
        // GIVEN: target already built in setupBeforeEach() (value == Optional.empty(), no components)
        // WHEN
        String actual = target.toString();
        // THEN
        assertEquals("TypeFixedValue [elementID=" + ELEMENT_ID + ", values={ }]", actual);
    }

    @Test
    @DisplayName("toString() renders exactly one component value")
    void testToString_withoutFixedValue_singleComponent() {
        // GIVEN
        target.addComponentValue(firstComponent);
        // WHEN
        String actual = target.toString();
        // THEN
        assertEquals("TypeFixedValue [elementID=" + ELEMENT_ID + ", values={ " + firstComponent + " }]", actual);
        assertEquals(ImmutableList.of(firstComponent), target.getComponentValues());
    }

    @Test
    @DisplayName("toString() joins multiple component values with ', '")
    void testToString_withoutFixedValue_multipleComponents() {
        // GIVEN
        target.addComponentValue(firstComponent);
        target.addComponentValue(secondComponent);
        // WHEN
        String actual = target.toString();
        // THEN
        String expected = "TypeFixedValue [elementID=" + ELEMENT_ID + ", values={ " + firstComponent + ", " + secondComponent + " }]";
        assertEquals(expected, actual);
        assertTrue(actual.contains(CHILD_ELEMENT_ID_A + ", " + CHILD_ELEMENT_ID_B) || actual.contains(", "), "component values must be comma separated");
    }

    @Test
    @DisplayName("toString() reflects components added after construction")
    void testToString_withoutFixedValue_reflectsLaterAdditions() {
        // GIVEN
        String beforeAddition = target.toString();
        // WHEN
        target.addComponentValue(firstComponent);
        String afterAddition = target.toString();
        // THEN
        assertNotEquals(beforeAddition, afterAddition);
        assertEquals("TypeFixedValue [elementID=" + ELEMENT_ID + ", values={ " + firstComponent + " }]", afterAddition);
    }

    @Test
    @DisplayName("toString() renders nested structures recursively")
    void testToString_nestedStructure() {
        // GIVEN
        TypeFixedValue inner = TypeFixedValue.builder().withElementId(CHILD_ELEMENT_ID_B).withValue(Optional.of(stringifiedValue)).build();
        TypeFixedValue outer = TypeFixedValue.builder().withElementId(ELEMENT_ID).build();
        outer.addComponentValue(inner);
        // WHEN
        String actual = outer.toString();
        // THEN
        assertEquals("TypeFixedValue [elementID=" + ELEMENT_ID + ", values={ " + inner + " }]", actual);
        assertTrue(actual.contains("TypeFixedValue [elementID=" + CHILD_ELEMENT_ID_B + ", value=" + stringifiedValue + "]"));
    }

    @Test
    @DisplayName("toString() differs for different element ids")
    void testToString_differentElementIds_produceDifferentResults() {
        // GIVEN
        TypeFixedValue other = TypeFixedValue.builder().withElementId("other-element-id").build();
        // WHEN
        String actualTarget = target.toString();
        String actualOther = other.toString();
        // THEN
        assertNotEquals(actualTarget, actualOther);
        assertTrue(actualOther.contains("other-element-id"));
    }

    @Test
    @DisplayName("toString() does not interact with its collaborators")
    void testToString_doesNotTouchCollaborators() {
        // GIVEN: mocked collaborators so that "no interaction" can actually be verified
        ITypeFixedValue mockFirst = mock(ITypeFixedValue.class);
        ITypeFixedValue mockSecond = mock(ITypeFixedValue.class);
        TypeFixedValue given = TypeFixedValue.builder().withElementId(ELEMENT_ID).withValue(Optional.of(stringifiedValue)).build();
        given.addComponentValue(mockFirst);
        given.addComponentValue(mockSecond);
        // WHEN
        given.toString();
        // THEN: rendering must be side effect free
        verifyNoInteractions(mockFirst, mockSecond);
    }

    @ParameterizedTest(name = "[{index}] elementId={0} renders \"{2}\"")
    @MethodSource("fixedValueRenderingScenarios")
    @DisplayName("toString() renders elementID plus the fixed value verbatim (value branch)")
    void testToStringWhenValueIsPresent(final String elementId, final String valueText, final String expected) {
        // GIVEN
        TypeFixedValue given = givenFixedValueRendering(elementId, valueText);
        // WHEN
        String actual = given.toString();
        // THEN
        assertEquals(expected, actual);
        // the closing bracket follows the value immediately - no 'values={ }' wrapper
        assertTrue(actual.endsWith("]"));
        assertFalse(actual.contains("values={"), "the component collection must not be rendered");
    }

    @Test
    @DisplayName("toString() precedence: a present fixed value wins over registered component values")
    void testToStringWhenValueIsPresent_componentValuesAreIgnored() {
        // GIVEN
        TypeFixedValue given = givenFixedValueRendering("complexElement", "StringValue[a, b]");
        given.addComponentValue(givenComponentRendering("ChildOne"));
        given.addComponentValue(givenComponentRendering("ChildTwo"));
        // WHEN
        String actual = given.toString();
        // THEN: neither child may leak into the output
        assertEquals("TypeFixedValue [elementID=complexElement, value=StringValue[a, b]]", actual);
        assertFalse(actual.contains("ChildOne"));
        assertFalse(actual.contains("ChildTwo"));
    }

    @ParameterizedTest(name = "[{index}] elementId={0}, children={1}")
    @MethodSource("emptyValueRenderingScenarios")
    @DisplayName("toString() renders the component collection when no fixed value is present")
    void testToStringWhenValueIsEmpty(final String elementId, final List<String> childTexts, final String expected) {
        // GIVEN: builder default => Optional.empty()
        TypeFixedValue given = TypeFixedValue.builder().withElementId(elementId).build();
        for (String childText : childTexts) {
            given.addComponentValue(givenComponentRendering(childText));
        }
        // WHEN
        String actual = given.toString();
        // THEN
        assertEquals(expected, actual);
        assertEquals(childTexts.size(), given.getComponentValues().size(), "components must stay untouched");
    }

    @Test
    @DisplayName("toString() renders nested TypeFixedValue instances recursively (both branches mixed)")
    void testToStringWhenValueIsEmpty_rendersNestedStructures() {
        // GIVEN
        TypeFixedValue nestedChild = givenFixedValueRendering("nestedChild", "X");
        TypeFixedValue other = TypeFixedValue.builder().withElementId("other").build();
        TypeFixedValue parent = TypeFixedValue.builder().withElementId("nestedParent").build();
        parent.addComponentValue(nestedChild);
        parent.addComponentValue(other);
        // WHEN
        String actual = parent.toString();
        // THEN
        assertEquals("TypeFixedValue [elementID=nestedParent, values={ " + "TypeFixedValue [elementID=nestedChild, value=X], " + "TypeFixedValue [elementID=other, values={  }] }]", actual);
    }

    @Test
    @DisplayName("toString() treats an explicit Optional.empty() exactly like the builder default")
    void testToStringWhenValueIsEmpty_explicitEmptyOptionalIsEquivalentToDefault() {
        // GIVEN
        TypeFixedValue implicitDefault = TypeFixedValue.builder().withElementId("explicitEmpty").build();
        TypeFixedValue explicitEmpty = TypeFixedValue.builder().withElementId("explicitEmpty").withValue(Optional.empty()).build();
        // WHEN
        String fromImplicit = implicitDefault.toString();
        String fromExplicit = explicitEmpty.toString();
        // THEN
        assertEquals(fromImplicit, fromExplicit);
        assertEquals("TypeFixedValue [elementID=explicitEmpty, values={  }]", fromExplicit);
    }

    @Test
    @DisplayName("toString() throws NullPointerException when the internal Optional itself is null")
    void testToStringErrorAndStabilityCases_nullOptionalCausesNullPointerException() throws ReflectiveOperationException {
        // GIVEN
        // The Lombok builder applies the @Builder.Default value for a null argument, therefore the
        // broken state (value == null) is injected reflectively - the focal method must not be
        // reached through any public API that would silently repair the state.
        TypeFixedValue given = TypeFixedValue.builder().withElementId("broken").build();
        forceNullValue(given);
        // WHEN / THEN
        assertThrows(NullPointerException.class, given::toString, "dereferencing a null Optional must fail instead of returning a fallback string");
    }

    @Test
    @DisplayName("toString() is repeatable and leaves the component list untouched")
    void testToStringErrorAndStabilityCases_isIdempotentWithoutSideEffects() {
        // GIVEN
        TypeFixedValue given = TypeFixedValue.builder().withElementId("stable").build();
        given.addComponentValue(givenComponentRendering("ChildOne"));
        // WHEN
        String first = given.toString();
        String second = given.toString();
        String third = given.toString();
        // THEN: byte-for-byte identical results ...
        assertEquals("TypeFixedValue [elementID=stable, values={ ChildOne }]", first);
        assertEquals(first, second);
        assertEquals(second, third);
        // ... and no mutation of the internal state
        assertEquals(1, given.getComponentValues().size());
    }

    @Test
    @DisplayName("toString() re-evaluates the component list on every invocation")
    void testToStringErrorAndStabilityCases_reflectsComponentsAddedLater() {
        // GIVEN
        TypeFixedValue given = TypeFixedValue.builder().withElementId("afterAdd").build();
        // WHEN: rendered before the addition ...
        String beforeAddition = given.toString();
        // ... and after the addition
        given.addComponentValue(givenComponentRendering("ChildOne"));
        String afterAddition = given.toString();
        // THEN
        assertEquals("TypeFixedValue [elementID=afterAdd, values={  }]", beforeAddition);
        assertEquals("TypeFixedValue [elementID=afterAdd, values={ ChildOne }]", afterAddition);
    }

    @Test
    @DisplayName("toString() throws NullPointerException for a single null component value")
    void testToStringWithNullComponentValue_throwsForSingleNullComponent() {
        // GIVEN
        TypeFixedValue given = TypeFixedValue.builder().withElementId("nullChild").build();
        given.addComponentValue(null);
        // WHEN / THEN: Object::toString is applied to the null element by the stream
        assertThrows(NullPointerException.class, given::toString);
    }

    @Test
    @DisplayName("toString() fails atomically when a null component sits in the middle of the list")
    void testToStringWithNullComponentValue_throwsAtomicallyForMixedList() {
        // GIVEN: real collaborators are used on purpose - the stream aborts before the trailing
        //        component is ever rendered, so no stub may be left unused (strict stubs).
        TypeFixedValue given = TypeFixedValue.builder().withElementId("mixedChildren").build();
        given.addComponentValue(TypeFixedValue.builder().withElementId("child-one").build());
        given.addComponentValue(null);
        given.addComponentValue(TypeFixedValue.builder().withElementId("child-three").build());
        // WHEN / THEN: no partial string escapes
        assertThrows(NullPointerException.class, given::toString);
    }

    @Test
    @DisplayName("toString() ignores a null component while a fixed value is present")
    void testToStringWithNullComponentValue_isHarmlessWhenFixedValuePresent() {
        // GIVEN
        TypeFixedValue given = givenFixedValueRendering("nullButHasValue", "StringValue[ok]");
        given.addComponentValue(null);
        // WHEN / THEN: the component stream is never evaluated, hence no NPE
        assertEquals("TypeFixedValue [elementID=nullButHasValue, value=StringValue[ok]]", given.toString());
    }
}
