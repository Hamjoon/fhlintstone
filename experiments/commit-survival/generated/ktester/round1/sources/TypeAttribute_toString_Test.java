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
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// Add other imports if necessary
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
class TypeAttribute_toString_Test {

    /**
     * Constants used as "given" values inside the tests.
     */
    private static final String JAVA_NAME = "MyJavaTypeName";

    private static final String FHIR_NAME = "MyFhirTypeName";

    private static final String DEFINITION = "A short human readable definition.";

    /**
     * The object under test.
     */
    private TypeAttribute underTest;

    @BeforeEach
    void setupBeforeEach() {
        // given: a fully populated TypeAttribute (all attributes present)
        underTest = TypeAttribute.builder().withJavaName(JAVA_NAME).withFhirName(FHIR_NAME).withDefinition(Optional.of(DEFINITION)).build();
    }

    @AfterEach
    void teardownAfterEach() {
        underTest = null;
    }

    /**
     * Provides fully populated instances: the definition is present in all cases, only the
     * concrete values differ (including the case where both names are identical).
     */
    static Stream<Arguments> fullyPopulatedAttributeProvider() {
        return Stream.of(Arguments.of("name", "fhir-name", "The patient's legal name.", "TypeAttribute [javaName=name, fhirName=fhir-name, definition=Optional[The patient's legal name.]]"), Arguments.of("active", "active", "Whether the record is active.", "TypeAttribute [javaName=active, fhirName=active, definition=Optional[Whether the record is active.]]"));
    }

    static Stream<Arguments> nullNameProvider() {
        return Stream.of(Arguments.of(null, "fhir-name", "TypeAttribute [javaName=null, fhirName=fhir-name, definition=Optional.empty]"), Arguments.of("name", null, "TypeAttribute [javaName=name, fhirName=null, definition=Optional.empty]"), Arguments.of(null, null, "TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]"));
    }

    static Stream<Arguments> nullDefinitionProvider() {
        return Stream.of(Arguments.of("name", "fhir-name", "TypeAttribute [javaName=name, fhirName=fhir-name, definition=null]"), Arguments.of(null, null, "TypeAttribute [javaName=null, fhirName=null, definition=null]"));
    }

    static Stream<Arguments> emptyAndWhitespaceProvider() {
        return Stream.of(Arguments.of("", "", "", "TypeAttribute [javaName=, fhirName=, definition=Optional[]]"), Arguments.of("  ", " ", "   ", "TypeAttribute [javaName=  , fhirName= , definition=Optional[   ]]"));
    }

    /**
     * Builds a string consisting of {@code times} repetitions of {@code character}.
     *
     * @param character the character to repeat
     * @param times     the number of repetitions
     * @return the repeated characters
     */
    private static String repeat(char character, int times) {
        StringBuilder builder = new StringBuilder(Math.max(times, 0));
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    @Test
    @DisplayName("toString() renders java name, fhir name and definition")
    void test_toString_whenAllAttributesAreSet() {
        // when
        String result = underTest.toString();
        // then
        assertEquals("TypeAttribute [javaName=" + JAVA_NAME + ", fhirName=" + FHIR_NAME + ", definition=" + Optional.of(DEFINITION) + "]", result);
    }

    @Test
    @DisplayName("toString() starts with the simple class name and ends with a closing bracket")
    void test_toString_hasExpectedStructure() {
        // when
        String result = underTest.toString();
        // then
        assertNotNull(result);
        assertTrue(result.startsWith("TypeAttribute [javaName="), () -> "Unexpected prefix in: " + result);
        assertTrue(result.endsWith("]"), () -> "Unexpected suffix in: " + result);
        assertTrue(result.contains(", fhirName=" + FHIR_NAME), () -> "Missing fhir name part in: " + result);
        assertTrue(result.contains(", definition="), () -> "Missing definition part in: " + result);
    }

    @Test
    @DisplayName("toString() shows Optional.empty when no definition was provided")
    void test_toString_whenDefinitionIsNotSet() {
        // given
        TypeAttribute withoutDefinition = TypeAttribute.builder().withJavaName(JAVA_NAME).withFhirName(FHIR_NAME).build();
        // when
        String result = withoutDefinition.toString();
        // then
        assertEquals("TypeAttribute [javaName=" + JAVA_NAME + ", fhirName=" + FHIR_NAME + ", definition=" + Optional.empty() + "]", result);
    }

    @Test
    @DisplayName("toString() shows Optional.empty when an empty definition is provided")
    void test_toString_whenDefinitionIsEmptyOptional() {
        // given
        TypeAttribute emptyDefinition = TypeAttribute.builder().withJavaName(JAVA_NAME).withFhirName(FHIR_NAME).withDefinition(Optional.empty()).build();
        // when
        String result = emptyDefinition.toString();
        // then
        assertEquals("TypeAttribute [javaName=" + JAVA_NAME + ", fhirName=" + FHIR_NAME + ", definition=Optional.empty]", result);
    }

    @Test
    @DisplayName("toString() handles null attribute values gracefully")
    void test_toString_whenAttributesAreNull() {
        // given
        TypeAttribute nullAttributes = TypeAttribute.builder().build();
        // when
        String result = nullAttributes.toString();
        // then
        assertEquals("TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]", result);
    }

    @Test
    @DisplayName("toString() is stable and does not change between invocations")
    void test_toString_isIdempotent() {
        // given
        String firstInvocation = underTest.toString();
        // when
        String secondInvocation = underTest.toString();
        // then
        assertEquals(firstInvocation, secondInvocation);
    }

    @ParameterizedTest(name = "[{index}] javaName={0}, fhirName={1}, definition={2}")
    @MethodSource("fullyPopulatedAttributeProvider")
    @DisplayName("toString() concatenates javaName, fhirName and the Optional-wrapped definition")
    void test_toString_whenAllAttributesArePopulated(String javaName, String fhirName, String definition, String expected) {
        // given: an instance with all three fields populated
        TypeAttribute attribute = TypeAttribute.builder().withJavaName(javaName).withFhirName(fhirName).withDefinition(Optional.of(definition)).build();
        // when
        String result = attribute.toString();
        // then: the exact expected template is produced (no branch/short-circuiting)
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() renders the @Builder.Default Optional.empty() when no definition was set")
    void test_toString_whenDefinitionIsNeverSet() {
        // given: withDefinition(...) is never called -> the builder default is used
        TypeAttribute attribute = TypeAttribute.builder().withJavaName("name").withFhirName("Patient.name").build();
        // when: calling toString() must not throw
        String result = attribute.toString();
        // then
        assertEquals("TypeAttribute [javaName=name, fhirName=Patient.name, definition=Optional.empty]", result);
    }

    @Test
    @DisplayName("toString() renders Optional.empty when an empty Optional is supplied explicitly")
    void test_toString_whenExplicitEmptyOptionalIsProvided() {
        // given: the empty Optional is passed explicitly instead of relying on the default
        TypeAttribute attribute = TypeAttribute.builder().withJavaName("gender").withFhirName("gender").withDefinition(Optional.<String>empty()).build();
        // when
        String result = attribute.toString();
        // then: identical rendering as the default, no "Optional[...]" wrapper appears
        assertEquals("TypeAttribute [javaName=gender, fhirName=gender, definition=Optional.empty]", result);
    }

    @Test
    @DisplayName("toString() renders 'null' when the definition is explicitly set to null")
    void test_toString_whenDefinitionIsSetToNull() {
        // given: the setter overrides the @Builder.Default value with a literal null
        TypeAttribute attribute = TypeAttribute.builder().withJavaName("birthDate").withFhirName("Patient.birthDate").withDefinition((Optional<String>) null).build();
        // when: no NullPointerException may be raised
        String result = attribute.toString();
        // then
        assertEquals("TypeAttribute [javaName=birthDate, fhirName=Patient.birthDate, definition=null]", result);
    }

    @ParameterizedTest(name = "[{index}] javaName={0}, fhirName={1}")
    @MethodSource("nullNameProvider")
    @DisplayName("toString() tolerates null javaName and/or fhirName and prints 'null'")
    void test_toString_whenNameFieldsAreNull(String javaName, String fhirName, String expected) {
        // given
        TypeAttribute attribute = TypeAttribute.builder().withJavaName(javaName).withFhirName(fhirName).build();
        // when: the concatenation chain must not dereference the null values
        String result = attribute.toString();
        // then
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() works on a completely unpopulated instance created by an empty builder")
    void test_toString_whenBuilderIsUsedWithoutAnySetter() {
        // given: no setter call at all (the class has no @NonNull constraints)
        TypeAttribute attribute = TypeAttribute.builder().build();
        // when
        String result = attribute.toString();
        // then: no IllegalStateException / NullPointerException is raised
        assertEquals("TypeAttribute [javaName=null, fhirName=null, definition=Optional.empty]", result);
    }

    @ParameterizedTest(name = "[{index}] javaName={0}, fhirName={1}")
    @MethodSource("nullDefinitionProvider")
    @DisplayName("toString() replaces the builder default with a raw null reference")
    void test_toString_whenDefinitionIsOverriddenWithNull(String javaName, String fhirName, String expected) {
        // given: withDefinition(null) overrides @Builder.Default Optional.empty()
        TypeAttribute attribute = TypeAttribute.builder().withJavaName(javaName).withFhirName(fhirName).withDefinition((Optional<String>) null).build();
        // when
        String result = attribute.toString();
        // then: 'null' is rendered as text and no toString() is called on a null Optional
        assertEquals(expected, result);
        assertTrue(result.endsWith(", definition=null]"), () -> "Unexpected definition segment in: " + result);
        assertFalse(result.contains("Optional"), () -> "A null definition must not be rendered as an Optional: " + result);
    }

    @Test
    @DisplayName("Optional.of(null) fails while creating the argument, so toString() can never see it")
    void test_toString_whenOptionalOfNullIsUsed() {
        // given/when/then: Optional.of(null) already throws before any TypeAttribute exists,
        // therefore the 'definition=' segment can only ever be 'Optional[<non-null>]',
        // 'Optional.empty' or 'null'.
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> TypeAttribute.builder().withJavaName("name").withFhirName("fhir-name").withDefinition(Optional.of(null)).build());
        assertNotNull(thrown);
    }

    @Test
    @DisplayName("Optional.ofNullable(null) renders exactly like the builder default")
    void test_toString_whenOptionalOfNullableWithNullIsUsed() {
        // given: the null tolerant factory yields Optional.empty
        TypeAttribute attribute = TypeAttribute.builder().withJavaName("name").withFhirName("fhir-name").withDefinition(Optional.<String>ofNullable(null)).build();
        // when
        String result = attribute.toString();
        // then: no exception is thrown and the empty Optional is rendered
        assertEquals("TypeAttribute [javaName=name, fhirName=fhir-name, definition=Optional.empty]", result);
    }

    @ParameterizedTest(name = "[{index}] javaName='{0}', fhirName='{1}'")
    @MethodSource("emptyAndWhitespaceProvider")
    @DisplayName("toString() neither trims nor collapses empty or whitespace-only values")
    void test_toString_whenValuesAreEmptyOrWhitespaceOnly(String javaName, String fhirName, String definition, String expected) {
        // given
        TypeAttribute attribute = TypeAttribute.builder().withJavaName(javaName).withFhirName(fhirName).withDefinition(Optional.of(definition)).build();
        // when
        String result = attribute.toString();
        // then: the output is byte-for-byte identical to the input between the separators
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() performs plain concatenation only: no escaping and no format interpretation")
    void test_toString_whenValuesContainSpecialCharacters() {
        // given: raw quotes, backslashes, control characters and format-like tokens
        String javaName = "na\"me\"\\\\";
        String fhirName = "Patient.name\n[second]";
        String definition = "Line1\nLine2\ttab \"quoted\" \\ backslash %s %n {}";
        TypeAttribute attribute = TypeAttribute.builder().withJavaName(javaName).withFhirName(fhirName).withDefinition(Optional.of(definition)).build();
        // when
        String result = attribute.toString();
        // then: the values appear verbatim inside the fixed template
        assertEquals("TypeAttribute [javaName=" + javaName + ", fhirName=" + fhirName + ", definition=Optional[" + definition + "]]", result);
        // the raw control characters are part of the output ...
        assertTrue(result.contains("\n"), "Newline must be preserved verbatim");
        assertTrue(result.contains("\t"), "Tab must be preserved verbatim");
        // ... and the format tokens are not interpreted by any formatting engine
        assertTrue(result.contains("%s"), "'%s' must not be interpreted");
        assertTrue(result.contains("%n"), "'%n' must not be interpreted");
        assertTrue(result.contains("{}"), "'{}' must not be interpreted");
    }

    @Test
    @DisplayName("toString() preserves non-ASCII characters unchanged")
    void test_toString_whenValuesContainUnicodeCharacters() {
        // given
        String javaName = "äöüß_日本語_\u00e9";
        String fhirName = "Patient.name.äöü";
        String definition = "Unicode definition: äöü 日本語 emoji\u2705";
        TypeAttribute attribute = TypeAttribute.builder().withJavaName(javaName).withFhirName(fhirName).withDefinition(Optional.of(definition)).build();
        // when
        String result = attribute.toString();
        // then: no mojibake and no replacement characters
        assertEquals("TypeAttribute [javaName=" + javaName + ", fhirName=" + fhirName + ", definition=Optional[" + definition + "]]", result);
        assertTrue(result.contains(javaName));
        assertTrue(result.contains(fhirName));
        assertTrue(result.contains(definition));
        assertFalse(result.contains("\uFFFD"), "No replacement character may appear");
    }

    @Test
    @DisplayName("toString() handles very long field values without truncation")
    void test_toString_whenFieldValuesAreVeryLarge() {
        // given: 3 x 10 000 characters
        String longJavaName = repeat('a', 10_000);
        String longFhirName = repeat('b', 10_000);
        String longDefinition = repeat('c', 10_000);
        TypeAttribute attribute = TypeAttribute.builder().withJavaName(longJavaName).withFhirName(longFhirName).withDefinition(Optional.of(longDefinition)).build();
        // when
        String result = attribute.toString();
        // then: the complete string is produced (no truncation, no index errors)
        String expected = "TypeAttribute [javaName=" + longJavaName + ", fhirName=" + longFhirName + ", definition=Optional[" + longDefinition + "]]";
        assertEquals(expected, result);
        assertTrue(result.contains(longJavaName));
        assertTrue(result.contains(longFhirName));
        assertTrue(result.contains(longDefinition));
    }

    @Test
    @DisplayName("toString() is pure: repeated calls are stable and the getters are unaffected")
    void test_toString_isPureAndDoesNotMutateTheInstance() {
        // given
        TypeAttribute attribute = TypeAttribute.builder().withJavaName("name").withFhirName("fhir-name").withDefinition(Optional.of("The patient's legal name.")).build();
        // when
        String firstInvocation = attribute.toString();
        String secondInvocation = attribute.toString();
        // then: identical results and unchanged state
        assertEquals(firstInvocation, secondInvocation);
        assertEquals("name", attribute.getJavaName());
        assertEquals("fhir-name", attribute.getFhirName());
        assertEquals(Optional.of("The patient's legal name."), attribute.getDefinition());
    }

    @Test
    @DisplayName("toString() follows the fixed template and is not the default Object.toString()")
    void test_toString_matchesFixedTemplate() {
        // given
        TypeAttribute attribute = TypeAttribute.builder().withJavaName("name").withFhirName("fhir-name").withDefinition(Optional.of("The patient's legal name.")).build();
        // when
        String result = attribute.toString();
        // then: class-name prefix, exact separator ordering and closing bracket
        assertTrue(result.startsWith("TypeAttribute [javaName="), () -> "Unexpected prefix in: " + result);
        assertTrue(result.endsWith("]"), () -> "Unexpected suffix in: " + result);
        assertTrue(result.contains(", fhirName=fhir-name"), () -> "Missing fhir name segment in: " + result);
        assertTrue(result.contains(", definition=Optional[The patient's legal name.]"), () -> "Missing definition segment in: " + result);
        // distinguishes the output from a generic identity hash rendering
        assertFalse(result.contains("TypeAttribute@"), () -> "toString() must not fall back to Object.toString(): " + result);
    }
}
