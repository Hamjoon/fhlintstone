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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Base;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import java.io.IOException;
import org.hl7.fhir.r4b.model.Patient;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BaseAccessorR4B_toString_Test {

    private static final String BASE_DESCRIPTION = "a pretty little Base instance";

    private static IAccessorCache cache;

    private Base base;

    private BaseAccessorR4B accessor;

    /**
     * Marker used by a delegate that overrides {@code toString()} with a fixed value.
     */
    private static final String CUSTOM_BASE_MARKER = "CUSTOM_BASE";

    /**
     * Test-local runtime exception used to prove that no exception translation happens while
     * the delegate's failure passes through {@code BaseAccessorR4B#toString()}.
     */
    private static class RenderingFailureException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        RenderingFailureException(String message) {
            super(message);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // the accessor cache is only passed through to the super class and is never
        // touched by toString(), so a simple mock is sufficient
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        base = mock(Base.class);
        when(base.toString()).thenReturn(BASE_DESCRIPTION);
        accessor = new BaseAccessorR4B(cache, base);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        base = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Creates a {@link Patient} resource with a single family/given name pair.
     */
    private static Patient populatedPatient(String family, String given) {
        Patient patient = new Patient();
        patient.addName().setFamily(family).addGiven(given);
        return patient;
    }

    @Test
    void test_toString() {
        assertThat(accessor.toString()).isEqualTo(BASE_DESCRIPTION);
    }

    @Test
    void test_toString_isNotNull() {
        assertNotNull(accessor.toString());
    }

    @Test
    void test_toString_delegatesToWrappedBase() {
        assertThat(accessor.toString()).as("toString() must return the wrapped base's representation").isEqualTo(base.toString());
        assertThat(accessor.toString()).isEqualTo(BASE_DESCRIPTION);
    }

    @Test
    void test_toString_isStable() {
        assertThat(accessor.toString()).as("toString() must return a stable result").isEqualTo(accessor.toString());
    }

    /**
     * Scenario: the wrapped Base is a plain/unpopulated instance (no elements filled in).
     * Expected: the call is forwarded to the delegate and its textual representation is
     * returned verbatim - no exception is thrown and nothing is appended.
     */
    @Test
    void test_toString_withUnpopulatedBase_forwardsDelegateRepresentation() {
        // given - a "plain" Base instance without any populated content
        Base plainBase = mock(Base.class);
        when(plainBase.toString()).thenReturn("<plain base instance without elements>");
        BaseAccessorR4B plainAccessor = new BaseAccessorR4B(cache, plainBase);
        // when / then
        assertThat(plainAccessor.toString()).as("toString() must return exactly the delegate's representation").isEqualTo("<plain base instance without elements>").isEqualTo(plainBase.toString());
    }

    /**
     * Scenario: a concrete {@link Base} subclass ({@link Patient}) with populated elements.
     * Expected: the rendered resource content is returned (not null, not empty), i.e. the
     * debug/serialized representation reflects the underlying resource.
     */
    @Test
    void test_toString_withPopulatedPatient_returnsRenderedResourceContent() {
        // given - a populated Patient resource
        Patient patient = populatedPatient("Smith", "John");
        BaseAccessorR4B patientAccessor = new BaseAccessorR4B(cache, patient);
        // when
        String result = patientAccessor.toString();
        // then
        assertThat(result).as("toString() must forward to the concrete Base subclass").isNotNull().isNotEmpty().isEqualTo(patient.toString());
    }

    /**
     * Scenario: a Base subclass whose {@code toString()} is overridden with a fixed marker.
     * Expected: pure dynamic dispatch - the marker comes back unchanged, proving that the
     * accessor adds no prefix, suffix or formatting of its own.
     */
    @Test
    void test_toString_performsPureDelegation_withoutAddingOwnText() {
        // given - delegate overrides toString() with a fixed marker
        Base customBase = mock(Base.class);
        when(customBase.toString()).thenReturn(CUSTOM_BASE_MARKER);
        BaseAccessorR4B customAccessor = new BaseAccessorR4B(cache, customBase);
        // when / then
        assertThat(customAccessor.toString()).isEqualTo(CUSTOM_BASE_MARKER);
        assertThat(customAccessor.toString()).as("the accessor must not decorate the delegated string").doesNotContain("BaseAccessorR4B");
    }

    /**
     * Scenario: {@code toString()} is called several times on the very same accessor.
     * Expected: identical results every time (idempotent, side-effect free) and the accessor
     * object itself stays intact (its state/hashCode remain stable).
     */
    @ParameterizedTest(name = "toString() invoked {0} time(s) yields identical results")
    @ValueSource(ints = { 2, 3, 5 })
    void test_toString_isIdempotentAndSideEffectFree(int invocations) {
        // when - first rendering plus repeated renderings
        String first = accessor.toString();
        for (int i = 1; i < invocations; i++) {
            assertThat(accessor.toString()).as("toString() must be stable across invocations").isEqualTo(first);
        }
        // then - nothing changed: the accessor object itself remains usable and untouched
        assertThat(accessor.toString()).isEqualTo(BASE_DESCRIPTION);
        assertThat(accessor).isEqualTo(accessor);
        assertThat(accessor.hashCode()).isEqualTo(accessor.hashCode());
    }

    /**
     * Scenario: two accessors wrapping equivalent (but distinct) Base instances.
     * Expected: identical string representations, consistent with the
     * {@code @EqualsAndHashCode(callSuper = true)} semantics derived from the wrapped base.
     */
    @Test
    void test_toString_ofAccessorsWrappingEquivalentBases_isConsistent() {
        // given - two distinct delegates rendering the very same representation
        Base base1 = mock(Base.class);
        when(base1.toString()).thenReturn(BASE_DESCRIPTION);
        Base base2 = mock(Base.class);
        when(base2.toString()).thenReturn(BASE_DESCRIPTION);
        BaseAccessorR4B accessorA = new BaseAccessorR4B(cache, base1);
        BaseAccessorR4B accessorB = new BaseAccessorR4B(cache, base2);
        // when / then
        assertThat(accessorA.toString()).as("equivalent wrapped bases must lead to the same string representation").isEqualTo(accessorB.toString()).isEqualTo(base1.toString()).isEqualTo(base2.toString());
    }

    /**
     * Scenario: the final field {@code base} holds {@code null}.
     * Expected: {@link NullPointerException}, because {@code toString()} unconditionally
     * executes {@code this.base.toString()} without any null guard. This documents the
     * implicit failure branch of the method.
     */
    @Test
    void test_toString_withNullWrappedBase_throwsNullPointerException() {
        // given - an accessor whose delegate is missing
        BaseAccessorR4B accessorWithNullBase = new BaseAccessorR4B(cache, null);
        // when / then
        assertThatThrownBy(accessorWithNullBase::toString).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: the delegate renders {@code null}.
     * Expected: {@code null} is forwarded verbatim - the accessor performs a raw delegation
     * without any null-guarding or fallback text.
     */
    @Test
    void test_toString_whenDelegateRendersNull_forwardsNullVerbatim() {
        // given
        Base nullRenderingBase = mock(Base.class);
        doReturn(null).when(nullRenderingBase).toString();
        BaseAccessorR4B nullRenderingAccessor = new BaseAccessorR4B(cache, nullRenderingBase);
        // when / then
        assertThat(nullRenderingAccessor.toString()).isNull();
    }

    /**
     * Scenario: the delegate renders an empty string or whitespace only.
     * Expected: the exact same characters are returned - no substitution with a class name or
     * "null", no trimming, normalization or padding.
     */
    @ParameterizedTest(name = "delegate rendering \"{0}\" is forwarded verbatim")
    @ValueSource(strings = { "", "   ", "\t \n " })
    void test_toString_forwardsBlankDelegateOutputVerbatim(String rendered) {
        // given
        Base blankBase = mock(Base.class);
        doReturn(rendered).when(blankBase).toString();
        BaseAccessorR4B blankAccessor = new BaseAccessorR4B(cache, blankBase);
        // when
        String result = blankAccessor.toString();
        // then
        assertThat(result).as("the delegate rendering must be forwarded verbatim").isNotNull().isEqualTo(rendered);
        if (rendered.isEmpty()) {
            assertTrue(result.isEmpty(), "an empty delegate rendering must not be replaced by a fallback representation");
        } else {
            // leading/trailing whitespace must be preserved exactly
            assertThat(result).isEqualTo(rendered);
            assertThat(result.trim()).isEmpty();
        }
    }

    /**
     * Scenario: the delegate's {@code toString()} signals an illegal state.
     * Expected: the very same {@link IllegalStateException} bubbles up unwrapped, with the
     * original message and no cause - no try/catch, no fallback string.
     */
    @Test
    void test_toString_propagatesIllegalStateExceptionFromDelegate_unwrapped() {
        // given
        Base failingBase = mock(Base.class);
        doThrow(new IllegalStateException("Cannot render: element is not defined")).when(failingBase).toString();
        BaseAccessorR4B failingAccessor = new BaseAccessorR4B(cache, failingBase);
        // when / then
        assertThatThrownBy(failingAccessor::toString).isInstanceOf(IllegalStateException.class).hasMessage("Cannot render: element is not defined").hasNoCause();
    }

    /**
     * Scenario: the delegate throws a test-local custom runtime exception.
     * Expected: exactly that exception type reaches the caller - no translation into
     * {@code RuntimeException}, {@code IllegalStateException} or any wrapper type.
     */
    @Test
    void test_toString_propagatesCustomRuntimeExceptionWithoutTranslation() {
        // given
        RenderingFailureException failure = new RenderingFailureException("cannot render this element");
        Base failingBase = mock(Base.class);
        doThrow(failure).when(failingBase).toString();
        BaseAccessorR4B failingAccessor = new BaseAccessorR4B(cache, failingBase);
        // when / then
        assertThatThrownBy(failingAccessor::toString).isExactlyInstanceOf(RenderingFailureException.class).isSameAs(failure);
    }

    /**
     * Scenario: the delegate throws an exception that carries a cause.
     * Expected: the cause chain is preserved untouched (same instance, same message).
     */
    @Test
    void test_toString_preservesCauseChainOfDelegateException() {
        // given
        IOException originalIoException = new IOException("io");
        IllegalArgumentException originalException = new IllegalArgumentException("bad element", originalIoException);
        Base failingBase = mock(Base.class);
        doThrow(originalException).when(failingBase).toString();
        BaseAccessorR4B failingAccessor = new BaseAccessorR4B(cache, failingBase);
        // when
        Throwable thrown = catchThrowable(failingAccessor::toString);
        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).isSameAs(originalException);
        assertThat(thrown.getMessage()).isEqualTo("bad element");
        assertThat(thrown.getCause()).isSameAs(originalIoException);
    }

    /**
     * Scenario: the delegate fails statelessly, i.e. on every single invocation.
     * Expected: deterministic, repeatable exceptions and an accessor that is not corrupted by
     * the failing rendering (no cached error state, no partially built string).
     */
    @Test
    void test_toString_failingDelegate_throwsDeterministicallyOnEveryInvocation() {
        // given
        Base failingBase = mock(Base.class);
        doThrow(new IllegalStateException("stateless failure")).when(failingBase).toString();
        BaseAccessorR4B failingAccessor = new BaseAccessorR4B(cache, failingBase);
        // when / then - first invocation
        assertThatThrownBy(failingAccessor::toString).isInstanceOf(IllegalStateException.class).hasMessage("stateless failure");
        // when / then - second invocation behaves identically
        assertThatThrownBy(failingAccessor::toString).isInstanceOf(IllegalStateException.class).hasMessage("stateless failure");
        // the accessor object itself remains usable and untouched
        assertThat(failingAccessor).isEqualTo(failingAccessor);
        assertThat(failingAccessor.hashCode()).isEqualTo(failingAccessor.hashCode());
    }
}
