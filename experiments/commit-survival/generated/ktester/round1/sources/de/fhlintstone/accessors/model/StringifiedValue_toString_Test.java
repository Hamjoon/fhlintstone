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

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class StringifiedValue_toString_Test {

    /**
     * A constant used as the "value" part of a StringifiedValue.
     */
    private static final String TEST_VALUE = "42";

    /**
     * Another value used to verify that the actual value is rendered.
     */
    private static final String OTHER_VALUE = "some string value";

    /**
     * A datatype that is guaranteed to exist (taken from the enum constants),
     * so that this test does not depend on a concrete constant name.
     */
    private static PrimitiveDatatype datatype;

    /**
     * The object under test.
     */
    private StringifiedValue stringifiedValue;

    /**
     * Fixed literals of the documented output format.
     */
    private static final String PREFIX = "StringifiedValue [datatype=";

    private static final String SEPARATOR = ", value=";

    private static final String SUFFIX = "]";

    @BeforeAll
    static void setupBeforeAll() {
        // Pick the first available enum constant of PrimitiveDatatype (may be null
        // if the enum is empty - the assertions below still hold in that case).
        PrimitiveDatatype[] constants = PrimitiveDatatype.values();
        datatype = (constants != null && constants.length > 0) ? constants[0] : null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a StringifiedValue with a datatype and a value
        stringifiedValue = StringifiedValue.builder().withDatatype(datatype).withValue(TEST_VALUE).build();
    }

    @AfterEach
    void teardownAfterEach() {
        stringifiedValue = null;
    }

    /**
     * @return all constants of {@link PrimitiveDatatype} (never {@code null}).
     */
    private static PrimitiveDatatype[] allDatatypes() {
        PrimitiveDatatype[] constants = PrimitiveDatatype.values();
        return constants == null ? new PrimitiveDatatype[0] : constants;
    }

    /**
     * Builds a fresh instance using the Lombok builder ({@code setterPrefix = "with"}).
     */
    private static StringifiedValue newValue(PrimitiveDatatype dt, String value) {
        return StringifiedValue.builder().withDatatype(dt).withValue(value).build();
    }

    /**
     * Independently recomputes the expected representation from the documented format.
     */
    private static String expectedRepresentation(PrimitiveDatatype dt, String value) {
        return PREFIX + dt + SEPARATOR + value + SUFFIX;
    }

    /**
     * Extracts the "datatype=" segment of a rendered string (everything between the
     * fixed prefix and the first occurrence of the key/value separator).
     */
    private static String datatypeSegmentOf(String rendered) {
        int from = PREFIX.length();
        int to = rendered.indexOf(SEPARATOR);
        return rendered.substring(from, to);
    }

    /**
     * Small helper to build long payloads without relying on newer JDK APIs.
     */
    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    @Test
    void test_toString_returnsCompleteRepresentation() {
        // given
        StringifiedValue sut = StringifiedValue.builder().withDatatype(datatype).withValue(TEST_VALUE).build();
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=" + TEST_VALUE + "]", result);
    }

    @Test
    void test_toString_containsClassPrefix() {
        // when
        String result = stringifiedValue.toString();
        // then
        assertTrue(result.startsWith("StringifiedValue [datatype="), "toString() must start with the class prefix, but was: " + result);
        assertTrue(result.endsWith("]"), "toString() must end with a closing bracket, but was: " + result);
    }

    @Test
    void test_toString_containsDatatype() {
        // when
        String result = stringifiedValue.toString();
        // then
        assertTrue(result.contains("datatype=" + datatype), "toString() must contain the datatype, but was: " + result);
    }

    @Test
    void test_toString_containsValue() {
        // when
        String result = stringifiedValue.toString();
        // then
        assertTrue(result.contains("value=" + TEST_VALUE), "toString() must contain the value, but was: " + result);
    }

    @Test
    void test_toString_withOtherValue() {
        // given
        StringifiedValue sut = StringifiedValue.builder().withDatatype(datatype).withValue(OTHER_VALUE).build();
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=" + OTHER_VALUE + "]", result);
    }

    @Test
    void test_toString_withNullValue() {
        // given
        StringifiedValue sut = StringifiedValue.builder().withDatatype(datatype).withValue(null).build();
        // when
        String result = assertDoesNotThrow(sut::toString);
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=null]", result);
    }

    @Test
    void test_toString_withNullDatatype() {
        // given
        StringifiedValue sut = StringifiedValue.builder().withDatatype(null).withValue("someValue").build();
        // when
        String result = assertDoesNotThrow(sut::toString);
        // then
        assertEquals("StringifiedValue [datatype=null, value=someValue]", result);
    }

    @Test
    void test_toString_withNullDatatypeAndNullValue() {
        // given
        StringifiedValue sut = StringifiedValue.builder().withDatatype(null).withValue(null).build();
        // when
        String result = assertDoesNotThrow(sut::toString);
        // then
        assertEquals("StringifiedValue [datatype=null, value=null]", result);
    }

    @Test
    void test_toString_withEmptyValue() {
        // given
        StringifiedValue sut = StringifiedValue.builder().withDatatype(datatype).withValue("").build();
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=]", result);
    }

    @Test
    void test_toString_matchesExpectedFormat() {
        // when
        String result = stringifiedValue.toString();
        // then
        assertTrue(result.matches("StringifiedValue \\[datatype=.*, value=.*\\]"), "toString() does not match the expected format: " + result);
        assertTrue(Pattern.compile("^StringifiedValue \\[datatype=[^\\]]*$").matcher(result).matches(), "unexpected structure: " + result);
        assertTrue(result.contains(", value="), "the key/value separator is missing: " + result);
    }

    @Test
    void test_toString_isNotNull() {
        // when
        String result = stringifiedValue.toString();
        // then
        assertNotNull(result, "toString() must never return null");
    }

    @Test
    void test_toString_isStableAndDoesNotModifyState() {
        // given
        String first = stringifiedValue.toString();
        // when
        String second = stringifiedValue.toString();
        // then
        assertEquals(first, second, "toString() must be stable for repeated invocations");
        assertEquals(datatype, stringifiedValue.getDatatype());
        assertEquals(TEST_VALUE, stringifiedValue.getValue());
    }

    /**
     * Scenario: a "real world" payload ("hello") is rendered verbatim together with
     * prefix, separator and closing bracket.
     */
    @Test
    void test_toString_fullyPopulated_usesDocumentedPrefixSeparatorAndSuffix() {
        // given
        String payload = "hello";
        StringifiedValue sut = newValue(datatype, payload);
        // when
        String result = sut.toString();
        // then
        assertEquals(PREFIX + datatype + SEPARATOR + payload + SUFFIX, result);
        assertTrue(result.startsWith(PREFIX));
        assertTrue(result.contains(SEPARATOR));
        assertTrue(result.endsWith(SUFFIX));
    }

    /**
     * Scenario: a numeric looking value is emitted verbatim - no parsing, formatting,
     * trimming or normalisation happens ("0042" stays "0042").
     */
    @Test
    void test_toString_numericLookingValue_isEmittedVerbatim() {
        // given
        String numericText = "0042";
        StringifiedValue sut = newValue(datatype, numericText);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=0042]", result);
        assertTrue(result.contains("value=0042"), "numeric text must not be reformatted: " + result);
    }

    /**
     * Scenario: repeated invocations return the very same string (idempotent, no side effects).
     */
    @Test
    void test_toString_repeatedInvocations_returnIdenticalResult() {
        // given
        StringifiedValue sut = newValue(datatype, "true");
        // when
        String first = sut.toString();
        String second = sut.toString();
        String third = sut.toString();
        // then
        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=true]", first);
    }

    /**
     * Scenario: whitespace-only payload is neither trimmed nor normalised.
     */
    @Test
    void test_toString_whitespaceValue_isNotTrimmed() {
        // given
        String whitespace = "   ";
        StringifiedValue sut = newValue(datatype, whitespace);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=   ]", result);
        assertTrue(result.endsWith("   ]"), "whitespace must be preserved: " + result);
    }

    /**
     * Scenario: payload containing the format separators (comma, "value=") is emitted unchanged.
     */
    @Test
    void test_toString_valueContainingSeparators_isEmittedUnchanged() {
        // given
        String payload = "a,b=c";
        StringifiedValue sut = newValue(datatype, payload);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=a,b=c]", result);
        assertTrue(result.endsWith("a,b=c]"));
    }

    /**
     * Scenario: unicode letters and control/escape characters are written raw (unescaped).
     */
    @Test
    void test_toString_specialCharacters_areRenderedRaw() {
        // given: äöü, newline, tab, double quote and backslash
        String payload = "\u00e4\u00f6\u00fc\n\t\"\\\\";
        StringifiedValue sut = newValue(datatype, payload);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=" + payload + "]", result);
        assertTrue(result.contains("\u00e4\u00f6\u00fc"), "unicode characters must appear literally");
        assertTrue(result.contains("\n\t"), "control characters must not be escaped");
        assertFalse(result.contains("\\n"), "newline must not be rendered as the escape sequence '\\n'");
    }

    /**
     * Scenario: a very long payload is concatenated completely (no truncation).
     */
    @Test
    void test_toString_veryLongValue_isNotTruncated() {
        // given
        String longValue = repeat('x', 5000);
        StringifiedValue sut = newValue(datatype, longValue);
        // when
        String result = sut.toString();
        // then
        int expectedLength = PREFIX.length() + String.valueOf(datatype).length() + SEPARATOR.length() + longValue.length() + SUFFIX.length();
        assertEquals(expectedLength, result.length(), "the whole payload must be included");
        assertTrue(result.startsWith(PREFIX + datatype + SEPARATOR));
        assertTrue(result.endsWith(longValue + SUFFIX));
    }

    /**
     * Scenario: two separately built instances with identical state produce identical
     * strings and are considered equal (consistent with @EqualsAndHashCode).
     */
    @Test
    void test_toString_equalInstances_produceIdenticalStrings() {
        // given
        StringifiedValue first = newValue(datatype, "abc");
        StringifiedValue second = newValue(datatype, "abc");
        // when
        String firstRendering = first.toString();
        String secondRendering = second.toString();
        // then
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(firstRendering, secondRendering);
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=abc]", firstRendering);
    }

    /**
     * Scenario: instances differing only in the value are distinguishable in the rendering.
     */
    @Test
    void test_toString_instancesDifferingOnlyInValue_differInValueSegment() {
        // given
        StringifiedValue first = newValue(datatype, "abc");
        StringifiedValue second = newValue(datatype, "abd");
        // when
        String firstRendering = first.toString();
        String secondRendering = second.toString();
        // then
        assertNotEquals(first, second);
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=abc]", firstRendering);
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=abd]", secondRendering);
        // the difference is located exactly in the value segment
        String sharedPrefix = PREFIX + datatype + SEPARATOR;
        assertTrue(firstRendering.startsWith(sharedPrefix));
        assertTrue(secondRendering.startsWith(sharedPrefix));
        assertEquals('c', firstRendering.charAt(sharedPrefix.length()));
        assertEquals('d', secondRendering.charAt(sharedPrefix.length()));
    }

    /**
     * Scenario: instances differing only in the datatype are distinguishable in the rendering.
     */
    @Test
    void test_toString_instancesDifferingOnlyInDatatype_differInDatatypeSegment() {
        // given
        PrimitiveDatatype[] all = allDatatypes();
        assumeTrue(all.length >= 2, "at least two PrimitiveDatatype constants are needed here");
        StringifiedValue first = newValue(all[0], "1");
        StringifiedValue second = newValue(all[1], "1");
        // when
        String firstRendering = first.toString();
        String secondRendering = second.toString();
        // then
        assertNotEquals(first, second);
        assertEquals("StringifiedValue [datatype=" + all[0] + ", value=1]", firstRendering);
        assertEquals("StringifiedValue [datatype=" + all[1] + ", value=1]", secondRendering);
        assertNotEquals(firstRendering, secondRendering);
    }

    /**
     * Parameterised-style coverage: one dynamic test per enum constant proves that the
     * datatype segment is always derived from the constant's textual representation.
     */
    @TestFactory
    Iterable<DynamicTest> test_everyPrimitiveDatatype_isRenderedByItsTextualRepresentation() {
        List<DynamicTest> tests = new ArrayList<>();
        PrimitiveDatatype[] all = allDatatypes();
        if (all.length == 0) {
            // defensive fallback so that the factory never produces an empty test set
            tests.add(DynamicTest.dynamicTest("PrimitiveDatatype has no constants - nothing to verify", () -> assertEquals(0, allDatatypes().length)));
            return tests;
        }
        for (PrimitiveDatatype dt : all) {
            tests.add(DynamicTest.dynamicTest("datatype '" + dt + "' is rendered by its textual representation", () -> {
                String rendered = newValue(dt, "v").toString();
                assertEquals("StringifiedValue [datatype=" + dt + ", value=v]", rendered);
                assertEquals(String.valueOf(dt), datatypeSegmentOf(rendered));
                if (dt.name().equals(String.valueOf(dt))) {
                    assertEquals("StringifiedValue [datatype=" + dt.name() + ", value=v]", rendered);
                }
            }));
        }
        return tests;
    }

    /**
     * Every datatype constant contributes a distinct rendering (same payload "v").
     */
    @Test
    void test_everyDatatypeContributesADistinctRepresentation() {
        // given
        PrimitiveDatatype[] all = allDatatypes();
        assumeTrue(all.length > 0, "requires at least one PrimitiveDatatype constant");
        // when
        Set<String> renderings = new HashSet<>();
        for (PrimitiveDatatype dt : all) {
            renderings.add(newValue(dt, "v").toString());
        }
        // then
        assertEquals(all.length, renderings.size(), "each datatype constant must lead to a unique textual representation");
    }

    /**
     * Documents which representation the concatenation relies on: {@code name()} versus a
     * potentially overridden {@code toString()} of the enum.
     */
    @Test
    void test_datatypeSegment_followsStringConversionOfTheEnum() {
        // given
        PrimitiveDatatype[] all = allDatatypes();
        assumeTrue(all.length > 0, "requires at least one PrimitiveDatatype constant");
        for (PrimitiveDatatype dt : all) {
            // when
            String rendered = newValue(dt, "v").toString();
            // then: the concatenation uses String.valueOf(datatype), i.e. the enum's toString()
            assertEquals(String.valueOf(dt), datatypeSegmentOf(rendered), "datatype segment must equal String.valueOf(datatype)");
            assertNotNull(dt.name());
            if (!dt.name().equals(String.valueOf(dt))) {
                assertNotEquals(dt.name(), datatypeSegmentOf(rendered), "PrimitiveDatatype overrides toString(); the rendered segment follows the override");
            }
        }
    }

    /**
     * The delimiters are unconditional parts of the format for every combination,
     * including null fields.
     */
    @Test
    void test_formatDelimiters_arePresentForEveryCombinationIncludingNulls() {
        // given
        List<StringifiedValue> instances = Arrays.asList(newValue(datatype, TEST_VALUE), newValue(null, TEST_VALUE), newValue(datatype, null), newValue(null, null));
        for (StringifiedValue sut : instances) {
            // when
            String result = sut.toString();
            // then
            assertTrue(result.startsWith(PREFIX), "missing prefix in: " + result);
            assertTrue(result.contains(SEPARATOR), "missing separator in: " + result);
            assertTrue(result.endsWith(SUFFIX), "missing suffix in: " + result);
        }
    }

    /**
     * Regression guard: the hand-written override replaced Object.toString(), therefore
     * the JVM identity representation ('fully.qualified.Name@<hex>') must never appear.
     */
    @Test
    void test_toString_doesNotUseIdentityHashCodeRepresentation() {
        // given
        List<StringifiedValue> instances = Arrays.asList(newValue(datatype, OTHER_VALUE), newValue(null, TEST_VALUE), newValue(datatype, null));
        for (StringifiedValue sut : instances) {
            // when
            String result = sut.toString();
            // then
            assertFalse(result.contains("StringifiedValue@"), "identity hash code representation detected: " + result);
            assertFalse(Pattern.compile("@[0-9a-fA-F]{4,}").matcher(result).find(), "hexadecimal hash code detected: " + result);
        }
    }

    /**
     * Pure concatenation proof: the character count is exactly the sum of the fixed
     * literals plus the raw field representations - nothing is added, escaped or removed.
     */
    @Test
    void test_toString_lengthIsExactSumOfLiteralsAndFieldRepresentations() {
        // given
        String[] values = { null, "", "abc", OTHER_VALUE };
        PrimitiveDatatype[] datatypes = new PrimitiveDatatype[allDatatypes().length + 1];
        datatypes[0] = null;
        for (int i = 0; i < allDatatypes().length; i++) {
            datatypes[i + 1] = allDatatypes()[i];
        }
        for (PrimitiveDatatype dt : datatypes) {
            for (String value : values) {
                StringifiedValue sut = newValue(dt, value);
                // when
                String result = sut.toString();
                // then
                int expectedLength = PREFIX.length() + String.valueOf(dt).length() + SEPARATOR.length() + String.valueOf(value).length() + SUFFIX.length();
                assertEquals(expectedLength, result.length(), "unexpected length for datatype=" + dt + ", value=" + value);
            }
        }
    }

    /**
     * Payload "]" is emitted verbatim while the real terminator is still appended
     * (resulting in a doubled bracket).
     */
    @Test
    void test_toString_closingBracketPayload_isEmittedVerbatim() {
        // given
        StringifiedValue sut = newValue(datatype, "]");
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=]]", result);
    }

    /**
     * Payload "[" is emitted verbatim - no balancing or escaping logic exists.
     */
    @Test
    void test_toString_openingBracketPayload_isEmittedVerbatim() {
        // given
        StringifiedValue sut = newValue(datatype, "[");
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=[]]", result);
    }

    /**
     * Payload equal to the internal key separator is reproduced unchanged.
     */
    @Test
    void test_toString_payloadEqualToKeyValueSeparator_isReproduced() {
        // given
        StringifiedValue sut = newValue(datatype, "value=");
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=value=]", result);
    }

    /**
     * Self-similar payload: an embedded copy of the very same output format is neither
     * parsed nor re-formatted.
     */
    @Test
    void test_toString_nestedRenderingPayload_isNotReformatted() {
        // given
        String nested = "StringifiedValue [datatype=" + datatype + ", value=42]";
        StringifiedValue sut = newValue(datatype, nested);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=" + nested + "]", result);
        assertTrue(result.endsWith(nested + "]]"), "nested payload must stay intact: " + result);
    }

    /**
     * Repeating the datatype key/value pair is not de-duplicated or collapsed.
     */
    @Test
    void test_toString_repeatedDatatypeKeyPayload_isNotCollapsed() {
        // given
        StringifiedValue sut = newValue(datatype, "datatype=" + datatype);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=datatype=" + datatype + "]", result);
    }

    /**
     * Documents the known ambiguity: an explicit "null" string is indistinguishable
     * from an unset value in the textual representation.
     */
    @Test
    void test_toString_literalNullText_isIndistinguishableFromUnsetValue() {
        // given
        StringifiedValue explicitNullText = newValue(datatype, "null");
        StringifiedValue unsetValue = newValue(datatype, null);
        // when
        String explicitRendering = explicitNullText.toString();
        String unsetRendering = unsetValue.toString();
        // then
        assertEquals(unsetRendering, explicitRendering);
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=null]", explicitRendering);
    }

    /**
     * Mixed boundary case: null datatype combined with an empty-string value.
     */
    @Test
    void test_toString_nullDatatypeWithEmptyValue() {
        // given
        StringifiedValue sut = newValue(null, "");
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=null, value=]", result);
    }

    /**
     * Two independently built, completely unset instances yield identical strings
     * (matching the @EqualsAndHashCode behaviour).
     */
    @Test
    void test_toString_twoIndependentlyBuiltEmptyInstances_areIdentical() {
        // given
        StringifiedValue first = newValue(null, null);
        StringifiedValue second = newValue(null, null);
        // when
        String firstRendering = first.toString();
        String secondRendering = second.toString();
        // then
        assertEquals(first, second);
        assertEquals(firstRendering, secondRendering);
        assertEquals("StringifiedValue [datatype=null, value=null]", firstRendering);
        assertEquals(firstRendering, first.toString(), "rendering must be stable");
    }

    /**
     * No String.format / message-format processing is applied to the payload.
     */
    @Test
    void test_toString_placeholdersAreNotInterpreted() {
        // given
        String payload = "%s %d {} ${x}";
        StringifiedValue sut = newValue(datatype, payload);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=%s %d {} ${x}]", result);
    }

    /**
     * Windows style line breaks are written as actual control characters, which matters
     * for multi-line log files.
     */
    @Test
    void test_toString_carriageReturnAndLineFeed_areRawControlCharacters() {
        // given
        String payload = "line1\r\nline2";
        StringifiedValue sut = newValue(datatype, payload);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=line1\r\nline2]", result);
        assertTrue(result.contains("\r\n"), "raw CRLF characters must be present");
        assertFalse(result.contains("\\r\\n"), "CRLF must not be escaped");
    }

    /**
     * Zero-width / control characters embedded in the middle of the payload keep their
     * position - no sanitisation, filtering or repositioning occurs.
     */
    @Test
    void test_toString_invisibleCharactersKeepTheirPositions() {
        // given
        String payload = "a\u200B\u0000b";
        StringifiedValue sut = newValue(datatype, payload);
        // when
        String result = sut.toString();
        // then
        assertEquals("StringifiedValue [datatype=" + datatype + ", value=a\u200B\u0000b]", result);
        int index = result.indexOf("a\u200B\u0000b");
        assertTrue(index > PREFIX.length(), "invisible characters must stay inside the payload");
        assertEquals(payload, sut.getValue(), "stored value must be untouched");
    }

    /**
     * toString() is a pure read operation: the immutable fields keep their references.
     */
    @Test
    void test_toString_containsDatatype_andDoesNotMutateState() {
        // given
        StringifiedValue sut = newValue(datatype, TEST_VALUE);
        // when
        String result = sut.toString();
        // then
        assertTrue(result.contains("datatype=" + datatype), "toString() must contain the datatype, but was: " + result);
        assertSame(datatype, sut.getDatatype(), "datatype reference must be unchanged");
        assertSame(TEST_VALUE, sut.getValue(), "value reference must be unchanged");
    }

    /**
     * The manual toString() override must not interfere with the generated
     * @EqualsAndHashCode members.
     */
    @Test
    void test_toString_doesNotAffectHashCodeAndEquals() {
        // given
        StringifiedValue sut = newValue(datatype, TEST_VALUE);
        StringifiedValue twin = newValue(datatype, TEST_VALUE);
        int hashBefore = sut.hashCode();
        boolean equalsBefore = sut.equals(twin);
        // when
        sut.toString();
        // then
        assertEquals(hashBefore, sut.hashCode(), "hashCode() must be unaffected by toString()");
        assertEquals(equalsBefore, sut.equals(twin), "equals() must be unaffected by toString()");
    }

    /**
     * Typical usage simulation: storing the instance and logging it via implicit string
     * concatenation yields the documented representation (verified with a Mockito mock).
     */
    @Test
    @SuppressWarnings("unchecked")
    void test_toString_implicitInvocationDuringLogging() {
        // given
        Map<String, StringifiedValue> registry = new HashMap<>();
        registry.put("attribute", newValue(datatype, TEST_VALUE));
        Consumer<String> logSink = mock(Consumer.class);
        // when: implicit toString() invocation through string concatenation
        registry.values().forEach(entry -> logSink.accept("attribute value: " + entry));
        // then
        verify(logSink).accept("attribute value: " + expectedRepresentation(datatype, TEST_VALUE));
    }

    /**
     * Direct invocation on a null reference: the NPE originates from dispatch, not from
     * the string building logic.
     */
    @Test
    void test_toString_nullReceiver_throwsNullPointerException() {
        // given
        StringifiedValue receiver = null;
        // when / then
        assertThrows(NullPointerException.class, () -> receiver.toString());
    }

    /**
     * Contrast case: String.valueOf(Object) performs its own null guard, so callers using
     * it never see a NullPointerException.
     */
    @Test
    void test_stringValueOf_nullInstance_returnsLiteralNull() {
        // when
        String result = assertDoesNotThrow(() -> String.valueOf((StringifiedValue) null));
        // then
        assertEquals("null", result);
    }

    /**
     * Reflective invocation with a null target: the underlying NullPointerException is
     * either propagated directly by the reflection layer or wrapped in an
     * InvocationTargetException - it is never swallowed or replaced.
     */
    @Test
    void test_reflectiveInvocation_withNullTarget_reportsNullPointerException() throws Exception {
        // given
        Method toStringMethod = StringifiedValue.class.getMethod("toString");
        // when
        Throwable thrown = assertThrows(Exception.class, () -> toStringMethod.invoke(null, new Object[0]));
        // then
        boolean isDispatchNpe = thrown instanceof NullPointerException;
        boolean isWrappedNpe = thrown instanceof InvocationTargetException && thrown.getCause() instanceof NullPointerException;
        assertTrue(isDispatchNpe || isWrappedNpe, "expected a NullPointerException (directly or wrapped), but got: " + thrown);
    }

    /**
     * Batch rendering of a heterogeneous list containing a null entry: the null element
     * renders as "null" while populated elements render the full representation.
     */
    @Test
    void test_collectionWithNullElement_rendersMixedResultsWithoutException() {
        // given
        StringifiedValue populated = newValue(datatype, TEST_VALUE);
        List<StringifiedValue> entries = Arrays.asList(populated, null, populated);
        // when
        List<String> rendered = assertDoesNotThrow(() -> entries.stream().map(Objects::toString).collect(Collectors.toList()));
        // then
        assertEquals(Arrays.asList(expectedRepresentation(datatype, TEST_VALUE), "null", expectedRepresentation(datatype, TEST_VALUE)), rendered);
    }
}
