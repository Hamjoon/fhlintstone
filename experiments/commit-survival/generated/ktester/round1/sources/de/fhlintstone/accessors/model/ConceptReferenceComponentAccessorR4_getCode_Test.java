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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.hl7.fhir.r4.model.CodeType;

@ExtendWith(MockitoExtension.class)
class ConceptReferenceComponentAccessorR4_getCode_Test {

    /**
     * Mock of the accessor cache (accessor factory) handed to the constructor.
     */
    private IAccessorCache cache;

    /**
     * Mock of the wrapped HAPI FHIR R4 element.
     */
    private ConceptReferenceComponent wrapped;

    /**
     * The object under test.
     */
    private ConceptReferenceComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked cache and a mocked wrapped component ...
        this.cache = mock(IAccessorCache.class);
        this.wrapped = mock(ConceptReferenceComponent.class);
        // ... which are combined into the accessor under test.
        this.accessor = new ConceptReferenceComponentAccessorR4(this.cache, this.wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references so that no mock survives between test cases.
        this.accessor = null;
        this.wrapped = null;
        this.cache = null;
    }

    /**
     * Builds a fresh accessor around a <em>real</em> (non mocked) {@link ConceptReferenceComponent}.
     * Used whenever the mocked delegate cannot express the required state (e.g. primitive element
     * manipulation, copying, unicode values).
     *
     * @param component the component to wrap - never {@code null} for the happy path tests
     * @return a new accessor instance sharing the mocked cache of this test
     */
    private ConceptReferenceComponentAccessorR4 accessorWrapping(final ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR4(this.cache, component);
    }

    @Test
    void test_GetCode_WithoutValue() {
        // Given
        when(this.wrapped.hasCode()).thenReturn(false);
        // When
        final Optional<String> code = assertDoesNotThrow(() -> this.accessor.getCode());
        // Then
        assertNotNull(code, "The returned Optional must never be null.");
        assertTrue(code.isEmpty(), "An absent code must be mapped to an empty Optional.");
        assertThat(code).isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetCode_WithValue() {
        // Given
        when(this.wrapped.hasCode()).thenReturn(true);
        when(this.wrapped.getCode()).thenReturn("Lorem ipsum");
        // When
        final Optional<String> code = assertDoesNotThrow(() -> this.accessor.getCode());
        // Then
        assertNotNull(code, "The returned Optional must never be null.");
        assertThat(code).contains("Lorem ipsum");
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetCode_IsRepeatable() {
        // Given
        when(this.wrapped.hasCode()).thenReturn(true);
        when(this.wrapped.getCode()).thenReturn("http://fhir.de/CodeSystem/ask/geschlecht#1");
        // When / Then: repeated invocation yields the same result.
        assertThat(this.accessor.getCode()).contains("http://fhir.de/CodeSystem/ask/geschlecht#1");
        assertThat(this.accessor.getCode()).contains("http://fhir.de/CodeSystem/ask/geschlecht#1");
    }

    /**
     * Happy path over a variety of realistic code values: the accessor must return a present
     * {@link Optional} carrying exactly the value stored in the underlying component.
     */
    @ParameterizedTest(name = "code = \"{0}\"")
    @ValueSource(strings = { "http://terminology.hl7.org/CodeSystem/v3-ActCode|ABC", "urn:oid:2.16.840.1.113883.2.9.10.1.100.1.2", "a", "http://fhir.de/CodeSystem/ask/geschlecht#1" })
    void test_GetCode_ReturnsStoredCode_ForArbitraryValues(final String code) {
        // Given: a real component whose 'code' element was set via the convenience setter
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(code);
        assertTrue(component.hasCode(), "Precondition: the component must report a present code.");
        // When
        final Optional<String> result = assertDoesNotThrow(() -> accessorWrapping(component).getCode());
        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(code, result.get(), "The accessor must return the code verbatim.");
    }

    /**
     * Sibling elements (here: {@code display}) must not influence the result of {@code getCode()} -
     * the returned value depends on the {@code code} element only.
     */
    @Test
    void test_GetCode_IgnoresPopulatedSiblingElements() {
        // Given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("urn:oid:2.16.840.1.113883.2.9.10.1.100.1.2");
        component.setDisplay("Some Display");
        // When
        final Optional<String> code = accessorWrapping(component).getCode();
        // Then
        assertThat(code).contains("urn:oid:2.16.840.1.113883.2.9.10.1.100.1.2");
    }

    /**
     * Idempotency / statelessness check on a real component: repeated calls must consistently take
     * the true branch, deliver equal results and leave the wrapped component untouched.
     */
    @Test
    void test_GetCode_RepeatedCallsAreStableAndDoNotMutateTheWrappedComponent() {
        // Given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("a");
        final ConceptReferenceComponentAccessorR4 accessorUnderTest = accessorWrapping(component);
        // When
        final Optional<String> first = accessorUnderTest.getCode();
        final Optional<String> second = accessorUnderTest.getCode();
        // Then
        assertThat(first).contains("a");
        assertThat(second).contains("a");
        assertEquals(first, second, "Repeated invocations must deliver equal results.");
        assertEquals("a", component.getCode(), "The underlying component must not be modified.");
    }

    /**
     * Boundary case: the code element is explicitly cleared by assigning {@code null}.
     * {@code hasCode()} must become {@code false} and the empty-Optional branch must be taken.
     */
    @Test
    void test_GetCode_AfterExplicitlyClearingTheCode() {
        // Given: a component that initially carries a code ...
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("temporarily-present");
        assertTrue(component.hasCode(), "Precondition: the code must be present before clearing.");
        // ... which is then explicitly set to null.
        component.setCode(null);
        assertFalse(component.hasCode(), "After setCode(null) the component must not report a code.");
        // When
        final Optional<String> code = assertDoesNotThrow(() -> accessorWrapping(component).getCode());
        // Then
        assertThat(code).isEmpty();
        assertNull(code.orElse(null), "An absent code must map to null when unwrapped.");
    }

    /**
     * Populating only the {@code display} element must not turn {@code hasCode()} into {@code true};
     * the accessor still has to return an empty {@link Optional}.
     */
    @Test
    void test_GetCode_OnlyDisplayIsPopulated() {
        // Given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Only Display Set");
        assertFalse(component.hasCode(), "Precondition: a display-only component has no code.");
        // When
        final Optional<String> code = accessorWrapping(component).getCode();
        // Then
        assertThat(code).isEmpty();
    }

    /**
     * Edge cases of the stored value. The value is written through the primitive element API
     * ({@code getCodeElement().setValue(...)}) so that the raw string reaches the model unchanged
     * (the convenience setter {@code setCode(String)} discards blank values in HAPI).
     *
     * <ul>
     *   <li>{@code ""} - present but empty: {@code Optional.of("")} (NOT an empty Optional)</li>
     *   <li>{@code "   "} - no trimming/validation is performed</li>
     *   <li>unicode / special characters - transported byte-for-byte</li>
     * </ul>
     */
    @ParameterizedTest(name = "boundary value = \"{0}\"")
    @ValueSource(strings = { "", "   ", "\u00e4\u00f6\u00fc\u4e2d\u6587\uD83D\uDE00" })
    void test_GetCode_BoundaryValues(final String boundaryValue) {
        // Given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.getCodeElement().setValue(boundaryValue);
        assertTrue(component.hasCode(), "A non-null (even empty) primitive value must be reported as present.");
        // When
        final Optional<String> code = accessorWrapping(component).getCode();
        // Then
        assertNotNull(code);
        assertTrue(code.isPresent(), "A present-but-empty value must NOT be collapsed into an empty Optional.");
        assertEquals(boundaryValue, code.get(), "The raw value must be returned untrimmed/unvalidated.");
        assertEquals(boundaryValue.length(), code.get().length(), "The character sequence must be transported unchanged.");
    }

    /**
     * Explicit documentation of the difference between "absent" and "present but empty":
     * the accessor distinguishes both states purely via {@code hasCode()}.
     */
    @Test
    void test_GetCode_PresentEmptyValueDiffersFromAbsentValue() {
        // Given
        when(this.wrapped.hasCode()).thenReturn(true);
        when(this.wrapped.getCode()).thenReturn("");
        // When
        final Optional<String> presentButEmpty = this.accessor.getCode();
        // Then
        assertTrue(presentButEmpty.isPresent());
        assertTrue(presentButEmpty.get().isEmpty());
        // AssertJ: the Optional itself is present
        assertThat(presentButEmpty).isNotEmpty();
    }

    /**
     * A code written directly through the primitive element API must be detected exactly like a
     * code written through the convenience setter.
     */
    @Test
    void test_GetCode_ValueWrittenThroughPrimitiveElementApi() {
        // Given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.getCodeElement().setValue("sys|local");
        assertTrue(component.hasCode(), "Precondition: the primitive element now carries a value.");
        // When
        final Optional<String> code = accessorWrapping(component).getCode();
        // Then
        assertThat(code).contains("sys|local");
    }

    /**
     * Replacing the whole code element object must be recognised by {@code hasCode()} and the new
     * element's content must be returned.
     */
    @Test
    void test_GetCode_ReplacedCodeElementInstance() {
        // Given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCodeElement(new CodeType("composed"));
        // When
        final Optional<String> code = accessorWrapping(component).getCode();
        // Then
        assertThat(code).contains("composed");
    }

    /**
     * A second component that received the very same code value (as produced by HAPI's
     * copy()/copyValues() machinery, which transfers the code element) must lead to an identical
     * present {@link Optional}.
     */
    @Test
    void test_GetCode_CodeTransferredToSecondComponent() {
        // Given: a source component carrying a code ...
        final ConceptReferenceComponent source = new ConceptReferenceComponent();
        source.setCode("copied|code");
        // ... and a target component holding an equal code element (copy semantics).
        final ConceptReferenceComponent target = new ConceptReferenceComponent();
        target.setCode(source.getCode());
        // When
        final Optional<String> fromSource = accessorWrapping(source).getCode();
        final Optional<String> fromTarget = accessorWrapping(target).getCode();
        // Then
        assertThat(fromSource).contains("copied|code");
        assertThat(fromTarget).contains("copied|code");
        assertEquals(fromSource, fromTarget, "Both accessors must deliver equal results.");
    }

    /**
     * Invalid input: the accessor is instantiated with a {@code null} delegate. Because
     * {@code getCode()} dereferences the stored field without a null guard, the call has to fail
     * fast with a {@link NullPointerException} (either from the constructor's precondition check or
     * from the dereference) instead of silently returning an empty {@link Optional}.
     */
    @Test
    void test_GetCode_NullDelegate_FailsFastWithNullPointerException() {
        // When / Then
        assertThrows(NullPointerException.class, () -> {
            final ConceptReferenceComponentAccessorR4 brokenAccessor = new ConceptReferenceComponentAccessorR4(this.cache, null);
            brokenAccessor.getCode();
        }, "A null delegate must never be masked by an empty Optional.");
    }

    /**
     * Any runtime failure raised while evaluating the presence condition must bubble up untouched -
     * the accessor performs no try/catch and no conversion into an {@link Optional}.
     */
    @Test
    void test_GetCode_FailingPresenceCheck_PropagatesExceptionUnchanged() {
        // Given
        final IllegalStateException failure = new IllegalStateException("broken model");
        when(this.wrapped.hasCode()).thenThrow(failure);
        // When
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.accessor.getCode());
        // Then: same instance, same type, same message - nothing swallowed nor wrapped.
        assertSame(failure, thrown);
        assertEquals("broken model", thrown.getMessage());
    }

    /**
     * Boundary exception scenario of the true branch: the implementation uses {@code Optional.of}
     * (not {@code Optional.ofNullable}), therefore a present-but-null code violates the Optional
     * contract and must raise a {@link NullPointerException}.
     */
    @Test
    void test_GetCode_PresentButNullValue_ThrowsNullPointerException() {
        // Given
        when(this.wrapped.hasCode()).thenReturn(true);
        when(this.wrapped.getCode()).thenReturn(null);
        // When / Then
        assertThrows(NullPointerException.class, () -> this.accessor.getCode(), "Optional.of(null) must raise a NullPointerException instead of returning empty.");
    }
}
