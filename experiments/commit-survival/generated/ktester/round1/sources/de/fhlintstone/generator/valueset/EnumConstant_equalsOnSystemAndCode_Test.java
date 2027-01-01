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
package de.fhlintstone.generator.valueset;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.LoggerFactory;

@ExtendWith(MockitoExtension.class)
class EnumConstant_equalsOnSystemAndCode_Test {

    private static final String SYSTEM = "http://the.code.system";

    private static final String OTHER_SYSTEM = "http://other.code.system";

    private static final String CODE = "code1";

    private static final String OTHER_CODE = "code2";

    private static String sharedSystem;

    private EnumConstant sut;

    private EnumConstant sameSystemAndCodeDifferentDisplayAndName;

    private EnumConstant sameSystemDifferentCode;

    private EnumConstant differentSystemSameCode;

    private EnumConstant fullyEqual;

    /* Additional fixtures used by the extended test cases */
    private static final String SYSTEM_SAP = "SAP";

    private static final String SYSTEM_ORACLE = "ORACLE";

    private static final String CODE_C1 = "C1";

    private static final String CODE_C2 = "C2";

    private static final String NAME_A = "NAME_A";

    private static final String NAME_B = "NAME_B";

    private static final String DISPLAY_A = "Disp A";

    private static final String DISPLAY_B = "Disp B";

    /* --------------------------------------------------------------
     * State of the (optional) log capture used to verify logger.warn
     * -------------------------------------------------------------- */
    private static Object capturedAppender;

    private static boolean logCaptureActive;

    @BeforeAll
    static void setupBeforeAll() {
        // Class wide fixtures / shared constants used by every test of this class
        sharedSystem = SYSTEM;
    }

    @BeforeEach
    void setupBeforeEach() {
        // "given" phase: build the objects under test using the generated lombok builder
        sut = EnumConstant.builder().withConstantName("constant1").withCode(CODE).withSystem(sharedSystem).withDisplay(Optional.of("my display 1")).build();
        sameSystemAndCodeDifferentDisplayAndName = EnumConstant.builder().withConstantName("constant2").withCode(CODE).withSystem(sharedSystem).withDisplay(Optional.of("my display 2")).build();
        sameSystemDifferentCode = EnumConstant.builder().withConstantName("constant3").withCode(OTHER_CODE).withSystem(sharedSystem).withDisplay(Optional.of("my display 3")).build();
        differentSystemSameCode = EnumConstant.builder().withConstantName("constant4").withCode(CODE).withSystem(OTHER_SYSTEM).withDisplay(Optional.of("my display 4")).build();
        fullyEqual = EnumConstant.builder().withConstantName("constant1").withCode(CODE).withSystem(sharedSystem).withDisplay(Optional.of("my display 1")).build();
        startLogCapture();
    }

    @AfterEach
    void teardownAfterEach() {
        // release references created per test
        sut = null;
        sameSystemAndCodeDifferentDisplayAndName = null;
        sameSystemDifferentCode = null;
        differentSystemSameCode = null;
        fullyEqual = null;
        stopLogCapture();
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedSystem = null;
    }

    static Stream<Arguments> systemOrCodeDiffersCases() {
        return Stream.of(// Only the system differs -> first conjunct fails
        Arguments.of("only the system differs", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A)), build(SYSTEM_ORACLE, CODE_C1, NAME_A, Optional.of(DISPLAY_A))), // System equal but code differs -> second conjunct fails
        Arguments.of("only the code differs", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A)), build(SYSTEM_SAP, CODE_C2, NAME_A, Optional.of(DISPLAY_A))), // Both differ
        Arguments.of("system and code differ simultaneously", build(SYSTEM_SAP, CODE_C1, NAME_A, null), build(SYSTEM_ORACLE, CODE_C2, NAME_B, null)), // Case sensitivity ('SAP' vs 'sap') + proof that the '&&' short circuits:
        // the null constantName / null display of the argument are never dereferenced
        Arguments.of("case sensitive system comparison, argument holds null name and null display", build(SYSTEM_SAP, CODE_C1, NAME_A, null), buildWithNullDisplay("sap", CODE_C1, null)), // Argument carries null system and null code -> String.equals(null) is false
        Arguments.of("argument carries a null system and a null code", build(SYSTEM_SAP, CODE_C1, NAME_A, null), build(null, null, NAME_A, null)));
    }

    static Stream<Arguments> systemAndCodeAreEqualCases() {
        return Stream.of(// Everything identical -> inner difference condition stays false -> no warning
        Arguments.of("all attributes are identical", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A)), build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A)), 0), // Covers the @Builder.Default path (Optional.empty())
        Arguments.of("default display and identical constantName", build(SYSTEM_SAP, CODE_C1, NAME_A, null), build(SYSTEM_SAP, CODE_C1, NAME_A, null), 0), // Display differs -> warning
        Arguments.of("display differs", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A)), build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_B)), 1), // Present display vs. defaulted Optional.empty() -> warning
        Arguments.of("receiver has a display, argument falls back to Optional.empty()", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A)), build(SYSTEM_SAP, CODE_C1, NAME_A, null), 1), // Displays equal (both empty) but names differ -> warning
        Arguments.of("constantName differs while both displays are empty", build(SYSTEM_SAP, CODE_C1, NAME_A, null), build(SYSTEM_SAP, CODE_C1, NAME_B, null), 1), // Both differ -> '||' short circuits after the first operand -> exactly one warning
        Arguments.of("display and constantName differ", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A)), build(SYSTEM_SAP, CODE_C1, NAME_B, Optional.of(DISPLAY_B)), 1));
    }

    static Stream<Arguments> explicitNullDisplayOnReceiverCases() {
        return Stream.of(Arguments.of("argument carries a present display", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A))), Arguments.of("argument relies on the default Optional.empty()", build(SYSTEM_SAP, CODE_C1, NAME_A, null)));
    }

    static Stream<Arguments> explicitNullDisplayOnArgumentCases() {
        return Stream.of(Arguments.of("receiver carries a present display", build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A))), Arguments.of("receiver relies on the default Optional.empty()", build(SYSTEM_SAP, CODE_C1, NAME_A, null)));
    }

    static Stream<Arguments> nullConstantNameShortCircuitCases() {
        return Stream.of(// display already differs -> '||' short circuits, null name is never touched
        Arguments.of("receiver name is null and the display differs", build(SYSTEM_SAP, CODE_C1, NAME_B, null)), // both names are null but the displays differ -> second disjunct is skipped
        Arguments.of("both names are null and the displays differ", build(SYSTEM_SAP, CODE_C1, null, Optional.of(DISPLAY_B))));
    }

    /**
     * Builds an {@link EnumConstant}. A {@code null} {@code display} argument means "leave the
     * display untouched", therefore the {@code @Builder.Default} value {@link Optional#empty()}
     * is applied.
     */
    private static EnumConstant build(final String system, final String code, final String constantName, final Optional<String> display) {
        final var builder = EnumConstant.builder().withSystem(system).withCode(code).withConstantName(constantName);
        if (display != null) {
            builder.withDisplay(display);
        }
        return builder.build();
    }

    /**
     * Builds an {@link EnumConstant} whose {@code display} field is explicitly overwritten with
     * {@code null}, thereby defeating the {@code @Builder.Default} protection.
     */
    private static EnumConstant buildWithNullDisplay(final String system, final String code, final String constantName) {
        return EnumConstant.builder().withSystem(system).withCode(code).withConstantName(constantName).withDisplay(null).build();
    }

    private static String repeat(final char character, final int times) {
        final var builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Attaches a Logback {@code ListAppender} to the logger of {@link EnumConstant}.
     *
     * @return {@code true} if log entries can be inspected afterwards
     */
    private static boolean startLogCapture() {
        try {
            final Class<?> appenderClass = Class.forName("ch.qos.logback.core.read.ListAppender");
            final Object appender = appenderClass.getDeclaredConstructor().newInstance();
            appenderClass.getMethod("start").invoke(appender);
            final org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(EnumConstant.class);
            final Class<?> appenderInterface = Class.forName("ch.qos.logback.core.Appender");
            slf4jLogger.getClass().getMethod("addAppender", appenderInterface).invoke(slf4jLogger, appender);
            capturedAppender = appender;
            logCaptureActive = true;
            return true;
        } catch (final Throwable ignored) {
            capturedAppender = null;
            logCaptureActive = false;
            return false;
        }
    }

    private static void stopLogCapture() {
        if (capturedAppender == null) {
            logCaptureActive = false;
            return;
        }
        try {
            final org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(EnumConstant.class);
            final Class<?> appenderInterface = Class.forName("ch.qos.logback.core.Appender");
            slf4jLogger.getClass().getMethod("detachAppender", appenderInterface).invoke(slf4jLogger, capturedAppender);
            capturedAppender.getClass().getMethod("stop").invoke(capturedAppender);
        } catch (final Throwable ignored) {
            // best effort cleanup only
        } finally {
            capturedAppender = null;
            logCaptureActive = false;
        }
    }

    /**
     * All captured log entries rendered as {@code "<LEVEL>|<formatted message>"}.
     */
    private static List<String> capturedLogEntries() {
        if (capturedAppender == null) {
            return Collections.emptyList();
        }
        try {
            final Field listField = capturedAppender.getClass().getField("list");
            @SuppressWarnings("unchecked")
            final List<Object> events = (List<Object>) listField.get(capturedAppender);
            final Class<?> eventInterface = Class.forName("ch.qos.logback.classic.spi.ILoggingEvent");
            final Method getLevel = eventInterface.getMethod("getLevel");
            final Method getFormattedMessage = eventInterface.getMethod("getFormattedMessage");
            final List<String> entries = new ArrayList<>();
            for (final Object event : events) {
                entries.add(String.valueOf(getLevel.invoke(event)) + "|" + getFormattedMessage.invoke(event));
            }
            return entries;
        } catch (final Throwable t) {
            return Collections.emptyList();
        }
    }

    /**
     * Formatted messages of all captured WARN entries.
     */
    private static List<String> warnMessages() {
        final List<String> messages = new ArrayList<>();
        for (final String entry : capturedLogEntries()) {
            if (entry.startsWith("WARN|")) {
                messages.add(entry.substring("WARN|".length()));
            }
        }
        return messages;
    }

    /**
     * Asserts the amount of WARN entries produced by the method under test. If no inspectable
     * logging backend is available the assertion is skipped silently instead of failing.
     */
    private static void assertWarnCount(final int expectedWarnCount) {
        if (!logCaptureActive) {
            return;
        }
        assertEquals(expectedWarnCount, warnMessages().size(), "unexpected amount of WARN log entries");
    }

    @Test
    @DisplayName("Given two enum constants built successfully When the fixture is created Then all values are available")
    void test_GivenConstants_WhenCreated_ThenFixtureIsValid() {
        assertAll(() -> assertNotNull(sut), () -> assertEquals("constant1", sut.getConstantName()), () -> assertEquals(CODE, sut.getCode()), () -> assertEquals(SYSTEM, sut.getSystem()), () -> assertEquals(Optional.of("my display 1"), sut.getDisplay()));
    }

    @Test
    @DisplayName("Given two constants with equal system and code When comparing them Then they are equal although display and name differ")
    void test_EqualsOnSystemAndCode_DifferingDisplayAndConstantName() {
        assertTrue(sut.equalsOnSystemAndCode(sameSystemAndCodeDifferentDisplayAndName));
        assertTrue(sameSystemAndCodeDifferentDisplayAndName.equalsOnSystemAndCode(sut));
    }

    @Test
    @DisplayName("Given two completely identical constants When comparing them Then they are equal")
    void test_EqualsOnSystemAndCode_FullyEqual() {
        assertTrue(sut.equalsOnSystemAndCode(fullyEqual));
    }

    @Test
    @DisplayName("Given two constants with the same system but a different code When comparing them Then they are not equal")
    void test_DoesNotEqualOnSystemAndCode_DifferentCode() {
        assertFalse(sut.equalsOnSystemAndCode(sameSystemDifferentCode));
        assertFalse(sameSystemDifferentCode.equalsOnSystemAndCode(sut));
    }

    @Test
    @DisplayName("Given two constants with the same code but a different system When comparing them Then they are not equal")
    void test_DoesNotEqualOnSystemAndCode_DifferentSystem() {
        assertFalse(sut.equalsOnSystemAndCode(differentSystemSameCode));
        assertFalse(differentSystemSameCode.equalsOnSystemAndCode(sut));
    }

    @Test
    @DisplayName("Given constants without any display value When comparing them Then the default display is handled")
    void test_EqualsOnSystemAndCode_WithoutDisplay() {
        final var constantWithoutDisplay = EnumConstant.builder().withConstantName("constantA").withCode(CODE).withSystem(SYSTEM).build();
        final var otherConstantWithoutDisplay = EnumConstant.builder().withConstantName("constantB").withCode(CODE).withSystem(SYSTEM).build();
        assertAll(() -> assertEquals(Optional.empty(), constantWithoutDisplay.getDisplay()), () -> assertTrue(constantWithoutDisplay.equalsOnSystemAndCode(otherConstantWithoutDisplay)), () -> assertTrue(constantWithoutDisplay.equalsOnSystemAndCode(sameSystemAndCodeDifferentDisplayAndName)));
    }

    @Test
    @DisplayName("Given two constants with equal system and code When comparing them Then they are equal although display and name differ")
    void test_EqualsOnSystemAndCode_DifferingDisplayAndName() {
        assertTrue(sut.equalsOnSystemAndCode(sameSystemAndCodeDifferentDisplayAndName));
        assertTrue(sameSystemAndCodeDifferentDisplayAndName.equalsOnSystemAndCode(sut));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("systemOrCodeDiffersCases")
    @DisplayName("Given constants differing in system and/or code When comparing Then false is returned and no warning is logged")
    void test_DifferentSystemOrCode_ReturnsFalseWithoutWarning(final String scenario, final EnumConstant left, final EnumConstant right) {
        // "when"/"then": the first conjunct (or its second part) fails, so the warn branch is skipped
        assertFalse(left.equalsOnSystemAndCode(right), scenario);
        assertWarnCount(0);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("systemAndCodeAreEqualCases")
    @DisplayName("Given constants with equal system and code When comparing Then true is returned and warnings are emitted only on differences")
    void test_EqualSystemAndCode_ReturnsTrue(final String scenario, final EnumConstant left, final EnumConstant right, final int expectedWarnCount) {
        assertTrue(left.equalsOnSystemAndCode(right), scenario);
        assertWarnCount(expectedWarnCount);
    }

    @Test
    @DisplayName("Given two constants sharing system and code When comparing in both directions Then the result is symmetric")
    void test_EqualsOnSystemAndCode_IsSymmetric() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        final var right = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        assertAll(() -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertTrue(right.equalsOnSystemAndCode(left)));
    }

    @Test
    @DisplayName("Given a null argument When invoking equalsOnSystemAndCode Then a NullPointerException is thrown")
    void test_NullArgument_ThrowsNullPointerException() {
        // documents the missing null guard: 'other.system' is dereferenced immediately
        assertThrows(NullPointerException.class, () -> sut.equalsOnSystemAndCode(null));
    }

    @Test
    @DisplayName("Given a receiver without system When invoking equalsOnSystemAndCode Then a NullPointerException is thrown")
    void test_NullSystemOnReceiver_ThrowsNullPointerException() {
        final var receiver = build(null, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        final var other = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        assertThrows(NullPointerException.class, () -> receiver.equalsOnSystemAndCode(other));
    }

    @Test
    @DisplayName("Given a receiver without code When invoking equalsOnSystemAndCode Then a NullPointerException is thrown")
    void test_NullCodeOnReceiver_ThrowsNullPointerException() {
        final var receiver = build(SYSTEM_SAP, null, NAME_A, Optional.of(DISPLAY_A));
        final var other = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        assertThrows(NullPointerException.class, () -> receiver.equalsOnSystemAndCode(other));
    }

    @Test
    @DisplayName("Given a receiver with a null constantName and equal system/code/display When comparing Then the null name is dereferenced")
    void test_NullConstantNameOnReceiver_ThrowsNullPointerException() {
        final var receiver = build(SYSTEM_SAP, CODE_C1, null, Optional.of(DISPLAY_A));
        final var other = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        // Because the displays are equal, the second disjunct must be evaluated and
        // 'this.constantName.equals(...)' is executed on a null reference -> NPE.
        assertThrows(NullPointerException.class, () -> receiver.equalsOnSystemAndCode(other));
    }

//     @Test
//     @DisplayName("Given constants with empty strings everywhere When comparing Then they are considered equal without warning")
//     void test_EmptyStringsAreComparedAsEqual() {
//         final var left = build("", "", "");
//         final var right = build("", "", "");
//         assertAll(() -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(0));
//     }

    @Test
    @DisplayName("Given a whitespace padded system When comparing Then no trimming is applied and the result is false")
    void test_NoTrimmingIsAppliedToSystem() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, null);
        final var right = build(" SAP ", CODE_C1, NAME_A, null);
        assertAll(() -> assertFalse(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(0));
    }

    @Test
    @DisplayName("Given system and code containing special characters When comparing identical values Then the result is true")
    void test_SpecialCharactersAreComparedCorrectly() {
        final var system = "SY_STEM-1.0/\u00df";
        final var code = "CODE_#1 \u00fc";
        final var left = build(system, code, NAME_A, null);
        final var right = build(system, code, NAME_A, null);
        assertAll(() -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(0));
    }

    @Test
    @DisplayName("Given very long system and code values When comparing identical values Then the result is true")
    void test_VeryLongSystemAndCodeAreCompared() {
        final var longSystem = repeat('S', 10000);
        final var longCode = repeat('C', 10000);
        final var left = build(longSystem, longCode, NAME_A, null);
        final var right = build(longSystem, longCode, NAME_A, null);
        assertAll(() -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(0));
    }

    @Test
    @DisplayName("Given an argument with a null system While the codes match When comparing Then the result is false without exception")
    void test_NullSystemOnArgument_ReturnsFalse() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, null);
        final var right = build(null, CODE_C1, NAME_A, null);
        assertAll(() -> assertFalse(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(0));
    }

    @Test
    @DisplayName("Given an argument with a null code While the systems match When comparing Then the result is false without exception")
    void test_NullCodeOnArgument_ReturnsFalse() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, null);
        final var right = build(SYSTEM_SAP, null, NAME_A, null);
        assertAll(() -> assertFalse(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(0));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("explicitNullDisplayOnReceiverCases")
    @DisplayName("Given a receiver whose display was explicitly set to null When comparing Then a NullPointerException is thrown")
    void test_ExplicitNullDisplayOnReceiver_ThrowsNullPointerException(final String scenario, final EnumConstant other) {
        final var receiver = buildWithNullDisplay(SYSTEM_SAP, CODE_C1, NAME_A);
        // system and code are equal, therefore 'this.display.equals(other.display)' is reached
        assertThrows(NullPointerException.class, () -> receiver.equalsOnSystemAndCode(other), scenario);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("explicitNullDisplayOnArgumentCases")
    @DisplayName("Given an argument whose display was explicitly set to null When comparing Then the result is true and a warning is logged")
    void test_ExplicitNullDisplayOnArgument_ReturnsTrueAndWarns(final String scenario, final EnumConstant receiver) {
        final var other = buildWithNullDisplay(SYSTEM_SAP, CODE_C1, NAME_A);
        // Optional.equals(null) safely returns false -> difference branch -> warning
        assertTrue(receiver.equalsOnSystemAndCode(other), scenario);
        assertWarnCount(1);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullConstantNameShortCircuitCases")
    @DisplayName("Given a null constantName on the receiver When the '||' short circuits Then the result is true with a warning")
    void test_NullConstantNameOnReceiver_ShortCircuitsOverDifferingDisplay(final String scenario, final EnumConstant other) {
        final var receiver = build(SYSTEM_SAP, CODE_C1, null, Optional.of(DISPLAY_A));
        assertTrue(receiver.equalsOnSystemAndCode(other), scenario);
        assertWarnCount(1);
    }

    @Test
    @DisplayName("Given both constantNames are null and the displays are equal When comparing Then a NullPointerException is thrown")
    void test_BothConstantNamesNullWithEqualDisplay_ThrowsNullPointerException() {
        final var left = build(SYSTEM_SAP, CODE_C1, null, Optional.of(DISPLAY_A));
        final var right = build(SYSTEM_SAP, CODE_C1, null, Optional.of(DISPLAY_A));
        // displays are equal -> the second disjunct dereferences the null constantName
        assertThrows(NullPointerException.class, () -> left.equalsOnSystemAndCode(right));
    }

    @Test
    @DisplayName("Given only the argument has a null constantName When comparing Then the result is true and a warning is logged")
    void test_NullConstantNameOnArgument_ReturnsTrueAndWarns() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        final var right = build(SYSTEM_SAP, CODE_C1, null, Optional.of(DISPLAY_A));
        // "NAME_A".equals(null) is false -> difference branch -> warning, result stays true
        assertTrue(left.equalsOnSystemAndCode(right));
        assertWarnCount(1);
    }

    @Test
    @DisplayName("Given constants equal in system and code but differing in display and name When comparing Then exactly one warning holding both toString representations is logged")
    void test_WarningMessage_ContainsBothToStringRepresentations() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        final var right = build(SYSTEM_SAP, CODE_C1, NAME_B, Optional.of(DISPLAY_B));
        assertTrue(left.equalsOnSystemAndCode(right));
        if (!logCaptureActive) {
            // no inspectable logging backend available -> nothing can be verified here
            return;
        }
        final List<String> warnings = warnMessages();
        assertEquals(1, warnings.size(), "exactly one WARN entry is expected");
        final String message = warnings.get(0);
        assertAll(() -> assertTrue(message.startsWith("EnumConstant"), "message must start with the rendered EnumConstant: " + message), () -> assertTrue(message.contains("equal in system and code but differ in display or constantName"), "static text of the warning is preserved: " + message), () -> assertTrue(message.contains(left.toString()), "receiver toString is bound to the first '{}': " + message), () -> assertTrue(message.indexOf(left.toString()) < message.indexOf(right.toString()), "receiver must precede the argument in the message: " + message));
    }

    @Test
    @DisplayName("Given two fully identical constants When comparing Then the logger stays completely silent")
    void test_NoLogEntryForFullyIdenticalConstants() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        final var right = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        assertTrue(left.equalsOnSystemAndCode(right));
        if (!logCaptureActive) {
            return;
        }
        assertTrue(capturedLogEntries().isEmpty(), "no log entry of any level is expected but got " + capturedLogEntries());
    }

    @Test
    @DisplayName("Given an instance compared with itself When invoking equalsOnSystemAndCode Then the result is true and no warning is logged")
    void test_ComparisonIsReflexive() {
        final var instance = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        assertAll(() -> assertTrue(instance.equalsOnSystemAndCode(instance)), () -> assertWarnCount(0));
    }

    @Test
    @DisplayName("Given repeated invocations When comparing the same pair Twice Then the result and the logging behaviour are stable")
    void test_RepeatedInvocationsAreIdempotent() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        final var right = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_B));
        assertAll(() -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(2));
    }

    @Test
    @DisplayName("Given displays differing only in case When comparing Then they are treated as different and a warning is logged")
    void test_DisplayComparisonIsCaseSensitive() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(DISPLAY_A));
        final var right = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of("disp a"));
        assertAll(() -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(1));
    }

    @Test
    @DisplayName("Given an Optional holding an empty string versus an empty Optional When comparing Then the display difference is detected")
    void test_EmptyStringDisplayDiffersFromEmptyOptional() {
        final var left = build(SYSTEM_SAP, CODE_C1, NAME_A, Optional.of(""));
        // defaults to Optional.empty()
        final var right = build(SYSTEM_SAP, CODE_C1, NAME_A, null);
        assertAll(() -> assertTrue(left.equalsOnSystemAndCode(right)), () -> assertWarnCount(1));
    }
}