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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.Extension;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CanonicalTypeAccessorR4B_getValue_Test {

    /**
     * Shared (immutable) collaborator used by all tests of this class.
     */
    private static IAccessorCache sharedCache;

    /**
     * Test fixture collaborators.
     */
    private IAccessorCache cache;

    private CanonicalType wrappedCanonicalType;

    /**
     * The object under test.
     */
    private CanonicalTypeAccessorR4B accessor;

    /**
     * Sentinel used by the concurrency test to record an accepted "torn read".
     */
    private static final Object TORN_READ = new Object();

    /**
     * Mock-free model that reports a value while handing out {@code null}.
     * Used to reproduce the {@code Optional.of(null)} contract violation without Mockito.
     */
    private static final class NullReportingCanonicalType extends CanonicalType {

        @Override
        public boolean hasValue() {
            return true;
        }

        @Override
        public String getValue() {
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A single, reusable accessor cache/factory for the whole test class.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: fresh mocks per test so that no state leaks between tests.
        cache = mock(IAccessorCache.class);
        wrappedCanonicalType = mock(CanonicalType.class);
        // Given: the accessor wrapping the mocked CanonicalType.
        accessor = new CanonicalTypeAccessorR4B(cache, wrappedCanonicalType);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to the fixtures (no external resources are held).
        accessor = null;
        wrappedCanonicalType = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Fixtures for the "value present" branch. All of them are non-null strings, therefore
     * HAPI's {@code PrimitiveType#hasValue()} reports {@code true} and the true branch is taken.
     */
    static Stream<Arguments> presentValueFixtures() {
        return // absolute canonical URL
        Stream.// absolute canonical URL
        of(// relative canonical URL - passed through verbatim, no validation
        Arguments.of("http://example.com/fhir/StructureDefinition/patient"), // boundary: empty string is still "a value" (hasValue() is a null-check)
        Arguments.of("Patient"), // oid based canonical
        Arguments.of(""), Arguments.of("urn:oid:1.2.3.4"));
    }

    static Stream<Arguments> passThroughFixtures() {
        return // whitespace only - no trimming, no blank-check
        Stream.// whitespace only - no trimming, no blank-check
        of(// surrounding blanks are preserved byte-for-byte
        Arguments.of("   "), // non-ASCII code points survive untouched
        Arguments.of("  http://example.com/fhir/CodeSystem/cs  "), // reserved URI characters are neither encoded nor decoded
        Arguments.of("http://example.com/fhir/StructureDefinition/patient-datenbank_ünicode"), // the literal text "null" is an ordinary value, not a null reference
        Arguments.of("http://example.com/ValueSet/vs?a=1&b=2#frag%20x"), // shortest possible non-null value
        Arguments.of("null"), Arguments.of("A"));
    }

    /**
     * Builds a canonical URL of exactly the requested length.
     */
    private static String buildLongCanonicalValue(final int length) {
        final String unit = "http://example.com/fhir/CodeSystem/cs/";
        final StringBuilder builder = new StringBuilder(length);
        while (builder.length() < length) {
            builder.append(unit);
        }
        return builder.substring(0, length);
    }

    /**
     * Removes the wrapped model from a constructed accessor (simulates external tampering).
     */
    private static void nullifyWrappedType(final CanonicalTypeAccessorR4B target) throws Exception {
        final Field field = CanonicalTypeAccessorR4B.class.getDeclaredField("canonicalType");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * Locates the Lombok generated private {@code getCanonicalType()} accessor.
     */
    private static Method findPrivateModelGetter() {
        return Arrays.stream(CanonicalTypeAccessorR4B.class.getDeclaredMethods()).filter(candidate -> candidate.getParameterCount() == 0 && CanonicalType.class.equals(candidate.getReturnType())).findFirst().orElse(null);
    }

    @Test
    void test_GetValue_WithoutValue() {
        // Given: the wrapped type carries no value.
        when(wrappedCanonicalType.hasValue()).thenReturn(false);
        // When: the value is requested.
        final Optional<String> result = accessor.getValue();
        // Then: an empty optional is returned.
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetValue_WithValue() {
        // Given: the wrapped type carries a value.
        when(wrappedCanonicalType.hasValue()).thenReturn(true);
        when(wrappedCanonicalType.getValue()).thenReturn("Lorem ipsum");
        // When: the value is requested.
        final Optional<String> result = accessor.getValue();
        // Then: an optional holding the wrapped value is returned.
        assertThat(result).contains("Lorem ipsum");
    }

    @ParameterizedTest(name = "[{index}] canonical value = \"{0}\"")
    @MethodSource("presentValueFixtures")
    void test_GetValue_WithRealCanonicalType_ReturnsPresentOptional(final String canonicalValue) {
        // Given: a real (non-mocked) HAPI CanonicalType carrying the value under test.
        final CanonicalType canonicalType = new CanonicalType(canonicalValue);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When: the value is requested.
        final Optional<String> result = realAccessor.getValue();
        // Then: the true branch is taken and the exact underlying value is returned.
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(canonicalValue);
    }

    @Test
    void test_GetValue_IsIdempotent_ForPresentValue() {
        // Given: an accessor over a valued canonical type.
        final CanonicalType canonicalType = new CanonicalType("urn:oid:1.2.3.4");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When: the value is read repeatedly.
        final Optional<String> first = realAccessor.getValue();
        final Optional<String> second = realAccessor.getValue();
        final Optional<String> third = realAccessor.getValue();
        // Then: the read is side-effect free; the value is neither consumed nor cleared.
        assertThat(first).contains("urn:oid:1.2.3.4");
        assertThat(second).isEqualTo(first);
        assertThat(third).isEqualTo(first);
        assertThat(canonicalType.getValue()).isEqualTo("urn:oid:1.2.3.4");
    }

    @Test
    void test_GetValue_WithAbsentValue_ReturnsEmptyOptional() {
        // Given: a canonical type whose value was never set (internal value is null).
        final CanonicalType canonicalType = new CanonicalType();
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When / Then: the else branch yields Optional.empty() - never null.
        assertThat(realAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_AfterExplicitlyClearingValue_ReturnsEmptyOptional() {
        // Given: a valued canonical type whose value is explicitly cleared again.
        final CanonicalType canonicalType = new CanonicalType("http://example.com/fhir/CodeSystem/cs");
        canonicalType.setValue(null);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When / Then: the accessor switches back to the empty-Optional branch.
        assertThat(realAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_WithAbsentValue_IsStableAcrossInvocations() {
        // Given
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, new CanonicalType());
        // When / Then: repeated reads of a value-less type are stable and exception free.
        assertThat(realAccessor.getValue()).isEmpty();
        assertThat(realAccessor.getValue()).isEmpty();
        assertThat(realAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_WithMissingWrappedModel_FailsLoudly() {
        // A missing model must NOT be silently degraded to Optional.empty(). Whether the
        // NullPointerException is raised by the constructor or by the read path is irrelevant
        // for the contract: the caller has to learn about the broken fixture.
        assertThatThrownBy(() -> new CanonicalTypeAccessorR4B(cache, null).getValue()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetValue_ReadsLiveValue_SetAfterConstruction() {
        // Given: an accessor over a value-less canonical type.
        final CanonicalType canonicalType = new CanonicalType();
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        assertThat(realAccessor.getValue()).isEmpty();
        // When: the model is mutated after construction.
        canonicalType.setValue("http://example.com/ValueSet/vs");
        // Then: the accessor reads the live value - nothing is snapshotted at construction time.
        assertThat(realAccessor.getValue()).contains("http://example.com/ValueSet/vs");
    }

    @ParameterizedTest(name = "[{index}] value = \"{0}\"")
    @MethodSource("passThroughFixtures")
    void test_GetValue_PassesValueThroughUnchanged(final String canonicalValue) {
        // Given
        final CanonicalType canonicalType = new CanonicalType(canonicalValue);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When
        final Optional<String> result = realAccessor.getValue();
        // Then: the value is returned verbatim - no normalization whatsoever.
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(canonicalValue);
    }

    @Test
    void test_GetValue_PassesVeryLongValueThroughUnchanged() {
        // Given: a programmatically generated 10 000 character canonical URL.
        final String longValue = buildLongCanonicalValue(10_000);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, new CanonicalType(longValue));
        // When
        final Optional<String> result = realAccessor.getValue();
        // Then: no truncation or buffering limit is applied.
        assertThat(result).contains(longValue);
        assertThat(result.get()).hasSize(10_000);
    }

    @Test
    void test_GetValue_ForDefensivelyCopiedCanonicalType() {
        // HAPI's generated copy constructor is not visible outside the model package, so the
        // defensive copy is emulated by transferring the value explicitly.
        final CanonicalType source = new CanonicalType("http://example.com/fhir/CapabilityStatement/cs");
        final CanonicalType copy = new CanonicalType();
        copy.setValue(source.getValue());
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, copy);
        assertThat(realAccessor.getValue()).contains("http://example.com/fhir/CapabilityStatement/cs");
    }

    @Test
    void test_GetValue_ForCopyOfValuelessCanonicalType() {
        // A copy of a value-less canonical type keeps the accessor on the false branch.
        final CanonicalType source = new CanonicalType();
        final CanonicalType copy = new CanonicalType();
        // still null
        copy.setValue(source.getValue());
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, copy);
        assertThat(realAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_ForValueSuppliedViaDifferentStringCarrier() {
        // Given: the value is handed over through a StringBuilder carrier.
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(new StringBuilder("http://example.com/fhir/StructureDefinition/x").toString());
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When / Then: whatever String instance is held internally is returned - no identity
        // assumptions are made about the carrier.
        assertThat(realAccessor.getValue()).contains("http://example.com/fhir/StructureDefinition/x");
    }

    @Test
    void test_GetValue_IdAloneDoesNotMakeValuePresent() {
        // Given: only an id is set, no value.
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setId("canonical-id-1");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When / Then: sibling metadata cannot turn the empty Optional into a present one.
        assertThat(realAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_ExtensionsDoNotOverridePresenceDecision() {
        // Given: a canonical type carrying an extension but no value.
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.addExtension(new Extension("http://example.com/StructureDefinition/ext"));
        // HAPI's PrimitiveType#hasValue() may or may not account for extensions - that is model
        // behaviour outside the scope of this accessor. What IS in scope: the accessor mirrors
        // the model's decision 1:1 and never adds its own interpretation.
        Assumptions.assumeFalse(canonicalType.hasValue(), "the model itself reports a value because of the extension - nothing to assert here");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        assertThat(realAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_MetadataDoesNotAlterReturnedContent() {
        // Given: id + extension already attached, then a value is supplied.
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setId("canonical-id-1");
        canonicalType.addExtension(new Extension("http://example.com/StructureDefinition/ext"));
        canonicalType.setValue("http://example.com/ValueSet/vs");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When / Then: the transition empty -> present does not disturb sibling metadata.
        assertThat(realAccessor.getValue()).contains("http://example.com/ValueSet/vs");
        assertThat(realAccessor.getValue().get()).isEqualTo(canonicalType.getValue());
        assertThat(canonicalType.getId()).isEqualTo("canonical-id-1");
        assertThat(canonicalType.getExtension()).isNotEmpty();
    }

    @Test
    void test_GetValue_OptionalSnapshotsValueAtCreationTime() {
        // Given
        final CanonicalType canonicalType = new CanonicalType("http://example.com/fhir/StructureDefinition/first");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When: the Optional is captured and the model is mutated afterwards.
        final Optional<String> captured = realAccessor.getValue();
        canonicalType.setValue("http://example.com/fhir/StructureDefinition/second");
        // Then: the captured Optional is unaffected, a fresh call reflects the new value.
        assertThat(captured).contains("http://example.com/fhir/StructureDefinition/first");
        assertThat(realAccessor.getValue()).contains("http://example.com/fhir/StructureDefinition/second");
    }

    @Test
    void test_GetValue_EmptyStringIsPresentNotEmpty() {
        // Given: the value is downgraded to the empty string (contrast with setValue(null)).
        final CanonicalType canonicalType = new CanonicalType("http://example.com/cs");
        canonicalType.setValue("");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When / Then: the true branch is still taken.
        final Optional<String> result = realAccessor.getValue();
        assertThat(result).isPresent();
        assertThat(result).contains("");
    }

    @Test
    void test_GetValue_FollowsFullStateTransitions() {
        // Given
        final CanonicalType canonicalType = new CanonicalType();
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        // When/Then: empty -> set -> overwrite -> cleared. hasValue() is re-evaluated every time.
        assertThat(realAccessor.getValue()).isEmpty();
        canonicalType.setValue("http://example.com/CodeSystem/a");
        assertThat(realAccessor.getValue()).contains("http://example.com/CodeSystem/a");
        canonicalType.setValue("http://example.com/CodeSystem/b");
        assertThat(realAccessor.getValue()).contains("http://example.com/CodeSystem/b");
        canonicalType.setValue(null);
        assertThat(realAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_DoesNotTouchTheAccessorCache() {
        // Given
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, new CanonicalType("http://example.com/fhir/CodeSystem/cs"));
        // When
        final Optional<String> result = realAccessor.getValue();
        // Then: getValue() is a pure read of the wrapped model.
        assertThat(result).contains("http://example.com/fhir/CodeSystem/cs");
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetValue_WithNullCache_PresentValue() {
        // Given: the collaborator is missing entirely.
        final CanonicalTypeAccessorR4B nullCacheAccessor = new CanonicalTypeAccessorR4B(null, new CanonicalType("http://example.com/Profile/p"));
        // When / Then: the true branch never dereferences the cache.
        assertThat(nullCacheAccessor.getValue()).contains("http://example.com/Profile/p");
    }

    @Test
    void test_GetValue_WithNullCache_AbsentValue() {
        // Given
        final CanonicalTypeAccessorR4B nullCacheAccessor = new CanonicalTypeAccessorR4B(null, new CanonicalType());
        // When / Then: the false branch is equally independent of the cache.
        assertThat(nullCacheAccessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_DispatchedThroughInterfaceContract() {
        // Given
        final CanonicalTypeAccessorR4B concrete = new CanonicalTypeAccessorR4B(cache, new CanonicalType("http://example.com/fhir/StructureDefinition/patient"));
        // The contract is resolved at runtime so that this test does not depend on the
        // compile-time package of the interface type.
        final Class<?> contract = Arrays.stream(concrete.getClass().getInterfaces()).filter(candidate -> "ICanonicalTypeAccessor".equals(candidate.getSimpleName())).findFirst().orElseThrow(() -> new AssertionError("ICanonicalTypeAccessor is not implemented"));
        assertThat(concrete).isInstanceOf(contract);
        // When
        final Optional<String> viaContract = invokeGetValue(contract, concrete);
        // Then: identical behaviour when dispatched through the interface.
        assertThat(viaContract).contains("http://example.com/fhir/StructureDefinition/patient");
    }

    @Test
    void test_GetValue_DispatchedThroughSuperclassSignature() throws Exception {
        // Given
        final CanonicalTypeAccessorR4B concrete = new CanonicalTypeAccessorR4B(cache, new CanonicalType("http://example.com/fhir/StructureDefinition/patient"));
        // When: the inherited signature of the superclass is invoked reflectively.
        final Method inherited = UriTypeAccessorR4B.class.getMethod("getValue");
        final Optional<String> viaSuperclass = invokeGetValue(inherited.getDeclaringClass(), concrete);
        // Then: dynamic dispatch reaches CanonicalTypeAccessorR4B.getValue().
        assertThat(viaSuperclass).contains("http://example.com/fhir/StructureDefinition/patient");
    }

    @Test
    void test_GetValue_TwoAccessorsWithEqualContentAreEqual() {
        // Given: two independently constructed accessors wrapping equal values.
        final CanonicalTypeAccessorR4B first = new CanonicalTypeAccessorR4B(cache, new CanonicalType("http://example.com/fhir/StructureDefinition/patient"));
        final CanonicalTypeAccessorR4B second = new CanonicalTypeAccessorR4B(cache, new CanonicalType("http://example.com/fhir/StructureDefinition/patient"));
        // When
        final Optional<String> firstResult = first.getValue();
        final Optional<String> secondResult = second.getValue();
        // Then: content-based equality (Optional.equals), not identity.
        assertThat(firstResult).isEqualTo(secondResult);
        assertThat(firstResult.get()).isSameAs(secondResult.get());
    }

    @Test
    void test_GetValue_IsStableUnderConcurrentReads() throws Exception {
        // Given: one shared accessor hammered by 8 threads x 1000 iterations.
        final CanonicalType canonicalType = new CanonicalType("http://example.com/fhir/CodeSystem/cs");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        final int threads = 8;
        final int iterations = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        final List<Future<List<Optional<String>>>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threads; t++) {
                futures.add(pool.submit((Callable<List<Optional<String>>>) () -> {
                    final List<Optional<String>> observed = new ArrayList<>(iterations);
                    for (int i = 0; i < iterations; i++) {
                        observed.add(realAccessor.getValue());
                    }
                    return observed;
                }));
            }
            for (Future<List<Optional<String>>> future : futures) {
                for (Optional<String> observed : future.get(60, TimeUnit.SECONDS)) {
                    assertThat(observed).contains("http://example.com/fhir/CodeSystem/cs");
                }
            }
        } finally {
            pool.shutdownNow();
        }
        // The read path must not mutate the model.
        assertThat(canonicalType.getValue()).isEqualTo("http://example.com/fhir/CodeSystem/cs");
    }

    @Test
    void test_GetValue_RepeatedSequentialInvocationsDoNotMutateTheModel() {
        // Given
        final CanonicalType canonicalType = new CanonicalType("http://example.com/fhir/CodeSystem/cs");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        final Optional<String> first = realAccessor.getValue();
        // When: 1000 further sequential reads.
        for (int i = 0; i < 1000; i++) {
            assertThat(realAccessor.getValue()).isEqualTo(first);
        }
        // Then: the model is neither mutated nor cleared by reading.
        assertThat(canonicalType.getValue()).isEqualTo("http://example.com/fhir/CodeSystem/cs");
    }

    @Test
    void test_GetValue_ThrowsWhenModelReportsValueButReturnsNull() {
        // Given: a model that claims to have a value but hands out null. The presence check and
        // the value read are two independent calls, so the guard can be defeated.
        final CanonicalType lying = mock(CanonicalType.class);
        when(lying.hasValue()).thenReturn(true);
        when(lying.getValue()).thenReturn(null);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, lying);
        // When / Then: Optional.of(...) enforces its non-null contract - the accessor does not
        // silently return Optional.empty().
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetValue_ThrowsWhenModelReportsValueButReturnsNull_MockFree() {
        // Given: the very same defect reproduced with a real subclass (no mocking involved).
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, new NullReportingCanonicalType());
        // When / Then
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetValue_ThrowsWhenSpyReportsValueButRealValueIsNull() {
        // Given: only hasValue() is faked, the real (null) value is read.
        final CanonicalType spy = spy(new CanonicalType());
        doReturn(true).when(spy).hasValue();
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, spy);
        // When / Then: the failure happens after the presence check succeeded, i.e. inside
        // Optional.of(...).
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(NullPointerException.class);
        verify(spy, times(1)).hasValue();
    }

    @Test
    void test_GetValue_RecoversAfterFailedRead() {
        // Given
        final CanonicalType lying = mock(CanonicalType.class);
        when(lying.hasValue()).thenReturn(true);
        when(lying.getValue()).thenReturn(null);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, lying);
        // When: the first read fails ...
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(NullPointerException.class);
        // ... and the model is repaired afterwards.
        when(lying.getValue()).thenReturn("http://example.com/CodeSystem/cs");
        // Then: no residual state is cached inside the accessor.
        assertThat(realAccessor.getValue()).contains("http://example.com/CodeSystem/cs");
    }

    @Test
    void test_GetValue_PropagatesHasValueFailure() {
        // Given: the presence check itself fails.
        final CanonicalType failing = mock(CanonicalType.class);
        when(failing.hasValue()).thenThrow(new IllegalStateException("hasValue failure"));
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, failing);
        // When / Then: the exception is surfaced verbatim and the value is never read.
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(IllegalStateException.class).hasMessage("hasValue failure");
        verify(failing, never()).getValue();
    }

    @Test
    void test_GetValue_PropagatesModelPresenceCheckNullPointer() {
        // Given: a NullPointerException raised by the model's presence check.
        final CanonicalType failing = mock(CanonicalType.class);
        final NullPointerException presenceFailure = new NullPointerException("presence check failed");
        when(failing.hasValue()).thenThrow(presenceFailure);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, failing);
        // When / Then: the very same instance propagates. Comparing instances is what allows the
        // two possible NPE sources (presence check vs. Optional.of(null)) to be told apart -
        // the Optional.of(...) one is created inside java.util.Optional and carries no message.
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(NullPointerException.class).isSameAs(presenceFailure);
        verify(failing, never()).getValue();
    }

    @Test
    void test_GetValue_PropagatesValueReadFailure() {
        // Given: presence is reported, but reading the value blows up.
        final CanonicalType failing = mock(CanonicalType.class);
        when(failing.hasValue()).thenReturn(true);
        when(failing.getValue()).thenThrow(new IllegalArgumentException("boom"));
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, failing);
        // When / Then: no try/catch and no defensive fallback exists around the value read.
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(IllegalArgumentException.class).hasMessage("boom");
    }

    @Test
    void test_GetValue_PropagatesUnsupportedOperationFromReadOnlyModel() {
        // Given
        final CanonicalType failing = mock(CanonicalType.class);
        when(failing.hasValue()).thenThrow(new UnsupportedOperationException("read-only model"));
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, failing);
        // When / Then: model-level errors are neither swallowed nor translated.
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(UnsupportedOperationException.class).hasMessage("read-only model").hasNoCause();
    }

    @Test
    void test_GetValue_ThrowsWhenWrappedFieldIsNullified() throws Exception {
        // Given: a valid accessor whose collaborator is removed afterwards (e.g. by a
        // reflection based framework).
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, new CanonicalType("http://example.com/fhir/StructureDefinition/patient"));
        nullifyWrappedType(realAccessor);
        // When / Then: the missing null-guard on the field becomes visible.
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetValue_PrivateGetterToleratesNullFieldWhilePublicReadDoesNot() throws Exception {
        // Given
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, new CanonicalType("http://example.com/fhir/StructureDefinition/patient"));
        nullifyWrappedType(realAccessor);
        // When: the (Lombok generated, private) getter is probed reflectively.
        final Method privateGetter = findPrivateModelGetter();
        Assumptions.assumeTrue(privateGetter != null, "no private zero-arg CanonicalType getter found");
        privateGetter.setAccessible(true);
        // Then: the getter is safe, the public read path is not.
        assertThat(privateGetter.invoke(realAccessor)).isNull();
        assertThatThrownBy(realAccessor::getValue).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetValue_NullModelAndNullCache_FailsOnTheModel() throws Exception {
        // Given: both collaborators are missing.
        final CanonicalTypeAccessorR4B broken = new CanonicalTypeAccessorR4B(null, new CanonicalType("http://example.com/fhir/StructureDefinition/patient"));
        nullifyWrappedType(broken);
        // When / Then: the failure is attributable solely to the null model - the cache is
        // irrelevant on this code path.
        assertThatThrownBy(broken::getValue).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetValue_ToleratesConcurrentClearWhileReading() throws Exception {
        // Given: the check-then-read sequence of getValue() is not atomic.
        final String expected = "http://example.com/fhir/CodeSystem/cs";
        final CanonicalType canonicalType = new CanonicalType(expected);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, canonicalType);
        final AtomicBoolean running = new AtomicBoolean(true);
        final ExecutorService pool = Executors.newFixedThreadPool(5);
        try {
            // One writer toggling between "valued" and "cleared".
            final Future<?> writer = pool.submit(() -> {
                for (int i = 0; i < 5_000; i++) {
                    canonicalType.setValue(i % 2 == 0 ? null : expected);
                }
                running.set(false);
            });
            // Four readers observing whatever they see.
            final List<Future<List<Object>>> readers = new ArrayList<>();
            for (int r = 0; r < 4; r++) {
                readers.add(pool.submit((Callable<List<Object>>) () -> {
                    final List<Object> outcomes = new ArrayList<>();
                    while (running.get()) {
                        try {
                            outcomes.add(realAccessor.getValue());
                        } catch (final NullPointerException tornRead) {
                            // legal: the value was cleared between hasValue() and getValue()
                            outcomes.add(TORN_READ);
                        }
                    }
                    return outcomes;
                }));
            }
            writer.get(60, TimeUnit.SECONDS);
            // When/Then: only three outcomes are legal - the present value, the empty Optional,
            // or the documented torn-read NPE. Anything else means corruption or a deadlock.
            for (Future<List<Object>> reader : readers) {
                for (Object outcome : reader.get(60, TimeUnit.SECONDS)) {
                    if (TORN_READ.equals(outcome)) {
                        continue;
                    }
                    @SuppressWarnings("unchecked")
                    final Optional<String> observed = (Optional<String>) outcome;
                    assertThat(observed).isIn(Optional.of(expected), Optional.empty());
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void test_GetValue_UnstubbedMockBehavesLikeValuelessType() {
        // Given: an unstubbed mock - hasValue() defaults to false.
        final CanonicalType model = mock(CanonicalType.class);
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, model);
        // When / Then: the else branch is exercised through a mock as well.
        assertThat(realAccessor.getValue()).isEmpty();
        verify(model, never()).getValue();
    }

    @Test
    void test_GetValue_EmptyStringValueFromMock() {
        // Given
        final CanonicalType model = mock(CanonicalType.class);
        when(model.hasValue()).thenReturn(true);
        when(model.getValue()).thenReturn("");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, model);
        // When / Then: present but empty-content - the branch decision is driven by hasValue().
        final Optional<String> result = realAccessor.getValue();
        assertThat(result).isPresent();
        assertThat(result).contains("");
    }

    @Test
    void test_GetValue_InteractionContract_OnePresenceCheckAndOneRead() {
        // Given
        final CanonicalType model = mock(CanonicalType.class);
        when(model.hasValue()).thenReturn(true);
        when(model.getValue()).thenReturn("http://example.com/ValueSet/vs");
        final CanonicalTypeAccessorR4B realAccessor = new CanonicalTypeAccessorR4B(cache, model);
        // When: exactly one invocation.
        assertThat(realAccessor.getValue()).contains("http://example.com/ValueSet/vs");
        // Then: exactly one presence check and one value read - pins the call sequence so that
        // future refactors (extra guards, caching, ...) are detected.
        verify(model, times(1)).hasValue();
        verify(model, times(1)).getValue();
    }

    /**
     * Invokes {@code getValue()} reflectively through the given declaring type.
     */
    @SuppressWarnings("unchecked")
    private static Optional<String> invokeGetValue(final Class<?> declaringType, final Object target) {
        try {
            return (Optional<String>) declaringType.getMethod("getValue").invoke(target);
        } catch (final Exception e) {
            throw new AssertionError("getValue() could not be invoked through " + declaringType, e);
        }
    }
}
