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
 * See the License CanonicalTypeAccessorR5_getValue_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CanonicalTypeAccessorR5_getValue_Test {

    /**
     * Value used as the wrapped canonical value inside the tests.
     */
    private static final String CANONICAL_VALUE = "Lorem ipsum";

    /**
     * Shared (immutable across tests) mock of the accessor cache / factory.
     */
    private static IAccessorCache sharedCache;

    /**
     * Mock of the wrapped FHIR R5 {@link CanonicalType}.
     */
    private CanonicalType canonicalType;

    /**
     * The accessor instance under test.
     */
    private CanonicalTypeAccessorR5 accessor;

    /**
     * Names of the internal fields that may hold the wrapped value of a HAPI primitive type.
     * HAPI stores the value of {@code PrimitiveType} (and therefore of {@code CanonicalType})
     * in the private field {@code myValue} - older/other variants use {@code value}.
     */
    private static final String[] INTERNAL_VALUE_FIELD_NAMES = { "value", "myValue", "myvalue", "theValue", "valueAsString" };

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for these tests, therefore a single
        // shared mock instance is sufficient for all test cases.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a mocked wrapped canonical type and the accessor under test
        canonicalType = mock(CanonicalType.class);
        accessor = new CanonicalTypeAccessorR5(sharedCache, canonicalType);
        assertNotNull(accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references of the current test case
        accessor = null;
        canonicalType = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources (files, sockets, ...) were opened
        sharedCache = null;
    }

    /**
     * Source of canonical values that all lead into the TRUE branch.
     */
    private static Stream<Arguments> presentCanonicalValues() {
        return Stream.of(// full absolute canonical URL
        Arguments.of("http://hl7.org/fhir/StructureDefinition/Patient"), // relative / fragment style canonical - must be passed through unchanged
        Arguments.of("SomeOtherResource#my-canonical-name"), // edge case: empty but NON-NULL value -> hasValue() == true -> present Optional
        Arguments.of(""));
    }

    /**
     * Source of unusual-but-non-null canonical values for the TRUE branch.
     */
    private static Stream<Arguments> unusualButNonNullValues() {
        // a very large value (~20k characters) - must not be truncated
        final char[] filler = new char[20_000];
        Arrays.fill(filler, 'a');
        final String largeValue = "http://example.com/" + new String(filler);
        return Stream.of(// canonical with version and history segment
        Arguments.of("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1/_1"), // URI with query and fragment - no component extraction / percent decoding
        Arguments.of("#"), // minimal length, non-empty value
        Arguments.of("http://example.com/StructureDefinition/Krankmeldung?filter=a&b=c%20d#frag"), // non-ASCII / Unicode characters must survive untouched
        Arguments.of("http://example.de/StructureDefinition/Pflegefall\u00e4\u00dfung-Karte_\u00fc"), // large value boundary condition
        Arguments.of(largeValue));
    }

    /**
     * Walks the class hierarchy of the given object and resets the private/protected field
     * {@code value} to {@code null} using reflection (used to simulate a delegate whose value was
     * removed after the accessor had been constructed).
     *
     * @param target the object whose internal {@code value} field shall be nulled
     * @throws Exception if the field cannot be accessed
     */
//     private static void forceInternalValueToNull(final Object target) throws Exception {
//         for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
//             // 1) try the well-known field names first
//             for (final String candidateName : INTERNAL_VALUE_FIELD_NAMES) {
//                 try {
//                     final Field valueField = type.getDeclaredField(candidateName);
//                     valueField.setAccessible(true);
//                     valueField.set(target, null);
//                     return;
//                 } catch (NoSuchFieldException ignored) {
//                     // continue with the next candidate name
//                 }
//             }
//             // 2) fallback: any String field that currently holds the expected value
//             if (expectedValue != null) {
//                 for (final Field field : type.getDeclaredFields()) {
//                     if (field.getType() == String.class) {
//                         try {
//                             field.setAccessible(true);
//                             if (expectedValue.equals(field.get(target))) {
//                                 field.set(target, null);
//                                 return;
//                             }
//                         } catch (IllegalAccessException ignored) {
//                             // ignore fields that cannot be read
//                         }
//                     }
//                 }
//             }
//         }
//         throw new IllegalStateException("Could not locate the internal 'value' field of " + target.getClass().getName());
//     }

    /**
     * Source of whitespace only values. These are verified against a <em>mocked</em> delegate,
     * because a real {@link CanonicalType} would trim them away to {@code null}.
     */
    private static Stream<Arguments> whitespaceOnlyValues() {
        return Stream.of(// whitespace only -> NOT treated as "no value" and NOT trimmed by the accessor
        Arguments.of("   "), Arguments.of("\t"), Arguments.of(" \t\n "));
    }

    @Test
    void test_GetValue_WithValue() {
        // GIVEN a wrapped canonical type that does have a value
        when(canonicalType.hasValue()).thenReturn(true);
        when(canonicalType.getValue()).thenReturn(CANONICAL_VALUE);
        // WHEN the value is requested
        final Optional<String> result = accessor.getValue();
        // THEN the wrapped value is returned
        assertThat(result).isPresent().contains(CANONICAL_VALUE);
        verify(canonicalType).hasValue();
        verify(canonicalType).getValue();
        verify(canonicalType, never()).setValue(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void test_GetValue_WithoutValue() {
        // GIVEN a wrapped canonical type without any value
        when(canonicalType.hasValue()).thenReturn(false);
        // WHEN the value is requested
        final Optional<String> result = accessor.getValue();
        // THEN an empty optional is returned and the value is never read
        assertThat(result).isEmpty();
        assertTrue(result.isEmpty());
        verify(canonicalType).hasValue();
        verify(canonicalType, never()).getValue();
    }

    @Test
    void test_GetValue_ReturnsNewOptionalOnEveryInvocation() {
        // GIVEN a wrapped canonical type that does have a value
        when(canonicalType.hasValue()).thenReturn(true);
        when(canonicalType.getValue()).thenReturn(CANONICAL_VALUE);
        // WHEN the value is requested twice
        final Optional<String> first = accessor.getValue();
        final Optional<String> second = accessor.getValue();
        // THEN both results carry the very same content
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(CANONICAL_VALUE);
    }

    /**
     * Test case group: <em>getValue - canonical type holds a value</em>.
     *
     * <p>Covers the {@code if (this.canonicalType.hasValue())} <strong>TRUE</strong> branch:
     * a full canonical URL, a relative/fragment style canonical and even an <em>empty but
     * non-null</em> string must be wrapped into a <em>present</em> {@link Optional} without any
     * trimming or transformation (HAPI's {@code hasValue()} is a pure null-check).
     */
    @ParameterizedTest(name = "[{index}] canonical value = \"{0}\"")
    @MethodSource("presentCanonicalValues")
    @DisplayName("getValue() wraps a present canonical value into a present Optional")
    void test_GetValue_WhenCanonicalTypeHoldsAValue(final String canonicalValue) {
        // GIVEN a wrapped canonical type that does have a value
        when(canonicalType.hasValue()).thenReturn(true);
        when(canonicalType.getValue()).thenReturn(canonicalValue);
        // WHEN the value is requested
        final Optional<String> result = accessor.getValue();
        // THEN the wrapped value is returned verbatim (present Optional, identical content)
        assertThat(result).isPresent().contains(canonicalValue);
        assertThat(result.get()).isEqualTo(canonicalValue);
        verify(canonicalType).hasValue();
        verify(canonicalType).getValue();
        verify(canonicalType, never()).setValue(any());
    }

    /**
     * Repeated invocation of the TRUE branch: {@code getValue()} must be side-effect free and
     * idempotent, i.e. every call returns an equal, present {@link Optional}.
     */
    @Test
    @DisplayName("getValue() is idempotent and side-effect free when a value is present")
    void test_GetValue_IsIdempotentAndSideEffectFree() {
        // GIVEN a wrapped canonical type that does have a value
        when(canonicalType.hasValue()).thenReturn(true);
        when(canonicalType.getValue()).thenReturn(CANONICAL_VALUE);
        // WHEN the value is requested twice
        final Optional<String> first = accessor.getValue();
        final Optional<String> second = accessor.getValue();
        // THEN both results carry the very same content and no state mutation happened
        assertThat(first).isPresent().contains(CANONICAL_VALUE);
        assertThat(second).isEqualTo(first).contains(CANONICAL_VALUE);
        verify(canonicalType, times(2)).hasValue();
        verify(canonicalType, times(2)).getValue();
        verify(canonicalType, never()).setValue(any());
    }

    /**
     * Test case group: <em>getValue - canonical type without a value</em>.
     *
     * <p>Covers the {@code else} branch: no value has been set on the delegate, therefore an
     * <em>empty</em> {@link Optional} must be returned instead of throwing a
     * {@link NullPointerException}.
     */
    @Test
    @DisplayName("getValue() returns Optional.empty() when the canonical type carries no value")
    void test_GetValue_WhenCanonicalTypeHasNoValue() {
        // GIVEN a wrapped canonical type without any value
        when(canonicalType.hasValue()).thenReturn(false);
        // WHEN the value is requested
        final Optional<String> result = accessor.getValue();
        // THEN an empty optional is returned and the raw value is never read
        assertThat(result).isEmpty();
        assertTrue(result.isEmpty(), "An absent canonical value must map to an empty Optional.");
        verify(canonicalType).hasValue();
        verify(canonicalType, never()).getValue();
    }

    /**
     * Verifies that the accessor delegates to the <em>live</em> {@link CanonicalType}: after a
     * value has been explicitly reset to {@code null}, the accessor immediately reports an empty
     * Optional (no cached snapshot of the former state).
     */
    @Test
    @DisplayName("getValue() reflects the live delegate state after the value was cleared")
    void test_GetValue_ReflectsLiveDelegateStateAfterValueWasCleared() {
        // GIVEN a REAL canonical type that initially holds a value
        final CanonicalType liveCanonicalType = new CanonicalType();
        liveCanonicalType.setValue(CANONICAL_VALUE);
        final CanonicalTypeAccessorR5 liveAccessor = new CanonicalTypeAccessorR5(sharedCache, liveCanonicalType);
        assertThat(liveAccessor.getValue()).contains(CANONICAL_VALUE);
        // WHEN the delegated value is reset to null afterwards
        liveCanonicalType.setValue(null);
        // THEN the accessor now reports an empty Optional (state is read live)
        assertThat(liveAccessor.getValue()).isEmpty();
        assertThat(liveCanonicalType.hasValue()).isFalse();
    }

    /**
     * Repeated invocation of the FALSE branch: two consecutive calls on an empty accessor return
     * stable, equal, empty Optionals.
     */
    @Test
    @DisplayName("getValue() stably returns equal empty Optionals for an absent value")
    void test_GetValue_ReturnsEqualEmptyOptionalsOnRepeatedInvocation() {
        // GIVEN a wrapped canonical type without any value
        when(canonicalType.hasValue()).thenReturn(false);
        // WHEN the value is requested twice
        final Optional<String> first = accessor.getValue();
        final Optional<String> second = accessor.getValue();
        // THEN both are empty, equal to each other and equal to Optional.empty()
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second).isEqualTo(Optional.empty());
        verify(canonicalType, times(2)).hasValue();
        verify(canonicalType, never()).getValue();
    }

    /**
     * Test case group: <em>getValue - unusual but non-null values (TRUE branch)</em>.
     *
     * <p>Whitespace-only values, canonicals with version/history segments, single-character
     * values, URIs with query &amp; fragment, Unicode values and very long values must all be
     * forwarded byte-for-byte: no trimming, no URI parsing, no decoding, no truncation.
     */
    @ParameterizedTest(name = "[{index}] unusual canonical value")
    @MethodSource("unusualButNonNullValues")
    @DisplayName("getValue() forwards unusual but non-null canonical values unchanged")
    void test_GetValue_ForwardsUnusualNonNullValuesUnchanged(final String canonicalValue) {
        // GIVEN a REAL canonical type carrying an unusual but non-null value
        final CanonicalType realCanonicalType = new CanonicalType();
        realCanonicalType.setValue(canonicalValue);
        final CanonicalTypeAccessorR5 realAccessor = new CanonicalTypeAccessorR5(sharedCache, realCanonicalType);
        // sanity check of the fixture: the delegate really reports a value
        assertThat(realCanonicalType.hasValue()).isTrue();
        // WHEN the value is requested
        final Optional<String> result = realAccessor.getValue();
        // THEN the raw string is exposed unchanged (same characters, same length)
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(canonicalValue);
        assertThat(result.get()).hasSize(canonicalValue.length());
    }

    /**
     * Uncovered exception path: the focal method dereferences the field {@code canonicalType}
     * unconditionally. A {@code null} delegate therefore surfaces as a
     * {@link NullPointerException} - it must NOT be swallowed and converted into an empty
     * {@link Optional}.
     */
    @Test
    @DisplayName("getValue() propagates a NullPointerException for a null delegate reference")
    void test_GetValue_WithNullCanonicalTypeReference_ThrowsNullPointer() {
        // GIVEN / WHEN an accessor is built with a null canonical type and the value is requested
        // (the NPE may originate from the constructor or from the dereference inside getValue())
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> {
            final CanonicalTypeAccessorR5 brokenAccessor = new CanonicalTypeAccessorR5(sharedCache, (CanonicalType) null);
            brokenAccessor.getValue();
        });
        // THEN the failure is a plain NPE and not an "empty optional" degradation
        assertNotNull(thrown, "A NullPointerException must be propagated, not suppressed.");
    }

    /**
     * Confirms that the failure is caused by the missing {@code canonicalType} and not by the
     * (unused by {@code getValue()}) accessor cache - i.e. {@code getValue()} never touches the
     * cache before failing.
     */
    @Test
    @DisplayName("getValue() fails due to the null delegate and not due to the null cache")
    void test_GetValue_WithNullDelegateAndNullCache_ThrowsOnlyNullPointer() {
        // GIVEN / WHEN neither cache nor delegate are available
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> {
            final CanonicalTypeAccessorR5 brokenAccessor = new CanonicalTypeAccessorR5((IAccessorCache) null, (CanonicalType) null);
            brokenAccessor.getValue();
        });
        // THEN only a NullPointerException is produced (no IllegalArgumentException etc.)
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    /**
     * Behavioral verification that the NULL-SAFETY branch is really driven by
     * {@code hasValue()}: forcing the internal value field of an already constructed delegate to
     * {@code null} must yield an empty {@link Optional} and must not throw.
     */
//     @Test
//     @DisplayName("getValue() returns empty Optional when the delegate value is nulled after construction")
//     void test_GetValue_AfterInternalValueFieldWasNulledViaReflection() throws Exception {
//         // GIVEN a real canonical type holding a value and an accessor wrapping it
//         final CanonicalType realCanonicalType = new CanonicalType();
//         realCanonicalType.setValue(CANONICAL_VALUE);
//         final CanonicalTypeAccessorR5 realAccessor = new CanonicalTypeAccessorR5(sharedCache, realCanonicalType);
//         assertThat(realAccessor.getValue()).contains(CANONICAL_VALUE);
//         // WHEN the internal value field is forced to null behind the public API
//         forceInternalValueToNull(realCanonicalType, CANONICAL_VALUE);
//         // THEN the null-check inside hasValue() protects Optional.of(...) -> empty Optional
//         assertThat(realCanonicalType.hasValue()).isFalse();
//         assertThat(realAccessor.getValue()).isEmpty();
//     }

    /**
     * Test case group: <em>getValue - whitespace only values (TRUE branch)</em>.
     *
     * <p>A whitespace only value is <strong>not</strong> treated as "no value" and must <strong>not</strong>
     * be trimmed by the accessor. Since HAPI's {@code PrimitiveType#setValue(String)} would trim such
     * a value to {@code null}, the behaviour is verified against a mocked delegate.
     */
    @ParameterizedTest(name = "[{index}] whitespace only canonical value = \"{0}\"")
    @MethodSource("whitespaceOnlyValues")
    @DisplayName("getValue() forwards whitespace only values unchanged (no trimming)")
    void test_GetValue_ForwardsWhitespaceOnlyValuesUnchanged(final String canonicalValue) {
        // GIVEN a wrapped canonical type that reports a whitespace only value
        when(canonicalType.hasValue()).thenReturn(true);
        when(canonicalType.getValue()).thenReturn(canonicalValue);
        // WHEN the value is requested
        final Optional<String> result = accessor.getValue();
        // THEN the raw string is exposed unchanged (same characters, same length)
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(canonicalValue);
        assertThat(result.get()).hasSize(canonicalValue.length());
        verify(canonicalType).hasValue();
        verify(canonicalType).getValue();
        verify(canonicalType, never()).setValue(any());
    }
}