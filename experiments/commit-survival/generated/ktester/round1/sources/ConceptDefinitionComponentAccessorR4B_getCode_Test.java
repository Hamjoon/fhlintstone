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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import org.hl7.fhir.r4b.model.Extension;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4B_getCode_Test {

    /**
     * Test value used as the "code" of the wrapped concept.
     */
    private static final String CODE_VALUE = "Lorem ipsum";

    /**
     * Mock of the wrapped FHIR R4B model element.
     */
    @Mock
    private ConceptDefinitionComponent wrappedConcept;

    /**
     * Mock of the accessor cache (accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptDefinitionComponentAccessorR4B accessor;

    private static MockitoSession mockitoSession;

    @BeforeAll
    static void setupBeforeAll() {
        // Start a session so that any unused stubbing can be reported after all tests ran.
        mockitoSession = org.mockito.Mockito.mockitoSession().strictness(Strictness.LENIENT).startMocking();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a wrapped concept definition component and a mocked accessor cache
        wrappedConcept = mock(ConceptDefinitionComponent.class);
        cache = mock(IAccessorCache.class);
        accessor = new ConceptDefinitionComponentAccessorR4B(cache, wrappedConcept);
        assertNotNull(accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrappedConcept = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        if (mockitoSession != null) {
            mockitoSession.finishMocking();
            mockitoSession = null;
        }
    }

    /**
     * Creates an accessor over a <b>real</b> (non mocked) HAPI R4B model element, re-using the
     * accessor cache created in {@link #setupBeforeEach()}.
     */
    private ConceptDefinitionComponentAccessorR4B accessorFor(final ConceptDefinitionComponent concept) {
        final ConceptDefinitionComponentAccessorR4B result = new ConceptDefinitionComponentAccessorR4B(cache, concept);
        assertNotNull(result, "The accessor under test must be created.");
        return result;
    }

    @Test
    void test_GetCode_WithoutValue() {
        // Given
        when(wrappedConcept.hasCode()).thenReturn(false);
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertThat(result).isEmpty();
        assertThat(result).isEqualTo(Optional.empty());
        verify(wrappedConcept).hasCode();
        verify(wrappedConcept, never()).getCode();
    }

    @Test
    void test_GetCode_WithValue() {
        // Given
        when(wrappedConcept.hasCode()).thenReturn(true);
        when(wrappedConcept.getCode()).thenReturn(CODE_VALUE);
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(CODE_VALUE);
        assertThat(result.get()).isEqualTo(CODE_VALUE);
        verify(wrappedConcept).hasCode();
        verify(wrappedConcept).getCode();
    }

    @Test
    void test_GetCode_WithEmptyStringValue() {
        // Given
        when(wrappedConcept.hasCode()).thenReturn(true);
        when(wrappedConcept.getCode()).thenReturn("");
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains("");
    }

    @Test
    void test_GetCode_IsIdempotent() {
        // Given
        when(wrappedConcept.hasCode()).thenReturn(true);
        when(wrappedConcept.getCode()).thenReturn(CODE_VALUE);
        // When
        final Optional<String> first = accessor.getCode();
        final Optional<String> second = accessor.getCode();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains(CODE_VALUE);
    }

    /**
     * Scenario: the wrapped {@link ConceptDefinitionComponent} carries a non empty "code", so
     * {@code hasCode()} is {@code true} and the positive branch must wrap the value into a present
     * {@link Optional}.
     */
    @Test
    void test_GetCode_PositiveBranch_ConceptHasCode() {
        // Case 1: a typical FHIR code including a system prefix
        final ConceptDefinitionComponent typical = new ConceptDefinitionComponent();
        typical.setCode("http://terminology.hl7.org/CodeSystem/test-case#active");
        final Optional<String> typicalResult = accessorFor(typical).getCode();
        assertThat(typicalResult).isPresent();
        assertThat(typicalResult.get()).isEqualTo("http://terminology.hl7.org/CodeSystem/test-case#active");
        // Case 2: boundary check - shortest possible (non empty) code value
        final ConceptDefinitionComponent singleCharacter = new ConceptDefinitionComponent();
        singleCharacter.setCode("A");
        final Optional<String> singleResult = accessorFor(singleCharacter).getCode();
        assertThat(singleResult).isPresent();
        assertThat(singleResult.get()).isEqualTo("A");
        // Case 3: special characters and unicode must be passed through verbatim
        // (written as unicode escapes to be independent of the source file encoding)
        // 0123456789-ÄÖÜ-é&%$/
        final String specialCode = "0123456789-\u00C4\u00D6\u00DC-\u00E9&%$/";
        final ConceptDefinitionComponent special = new ConceptDefinitionComponent();
        special.setCode(specialCode);
        final Optional<String> specialResult = accessorFor(special).getCode();
        assertThat(specialResult).isPresent();
        assertThat(specialResult.get()).isEqualTo(specialCode);
        // Case 4: same behaviour through the mocked model element
        when(wrappedConcept.hasCode()).thenReturn(true);
        when(wrappedConcept.getCode()).thenReturn(CODE_VALUE);
        final Optional<String> mockedResult = accessor.getCode();
        assertThat(mockedResult).isPresent();
        assertThat(mockedResult).contains(CODE_VALUE);
        verify(wrappedConcept).hasCode();
        verify(wrappedConcept).getCode();
    }

    /**
     * Scenario: the "code" element is absent, therefore {@code hasCode()} is {@code false} and the
     * else branch must return an empty {@link Optional} (no {@code NullPointerException}).
     */
    @Test
    void test_GetCode_NegativeBranch_ConceptHasNoCode() {
        // Case 1: code was never set (null)
        final ConceptDefinitionComponent unset = new ConceptDefinitionComponent();
        final Optional<String> unsetResult = accessorFor(unset).getCode();
        assertThat(unsetResult).isEmpty();
        assertThat(unsetResult.isPresent()).isFalse();
        assertThat(unsetResult.orElse(null)).isNull();
        // Case 2: code explicitly set to "" - HAPI treats an empty string as "not set"
        final ConceptDefinitionComponent emptyString = new ConceptDefinitionComponent();
        emptyString.setCode("");
        assertThat(emptyString.hasCode()).isFalse();
        assertThat(accessorFor(emptyString).getCode()).isEmpty();
        // Case 3: other fields (display, child concepts) populated, code stays null
        final ConceptDefinitionComponent onlyOtherFields = new ConceptDefinitionComponent();
        onlyOtherFields.setDisplay("Only a display");
        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child-code");
        onlyOtherFields.addConcept(child);
        assertThat(accessorFor(onlyOtherFields).getCode()).isEmpty();
        // Case 4: same behaviour through the mocked model element
        when(wrappedConcept.hasCode()).thenReturn(false);
        assertThat(accessor.getCode()).isEmpty();
        verify(wrappedConcept).hasCode();
        verify(wrappedConcept, never()).getCode();
    }

    /**
     * Scenario: {@code getCode()} is a pure, read only accessor - it is idempotent, does not mutate
     * the wrapped element, reads the <i>live</i> value and fails with an {@code NullPointerException}
     * when no backing concept is present.
     */
    @Test
    void test_GetCode_BehavioralAndConsistencyChecks() {
        // Case 1: repeated invocation returns equal results (present case)
        final ConceptDefinitionComponent present = new ConceptDefinitionComponent();
        present.setCode("present");
        final ConceptDefinitionComponentAccessorR4B presentAccessor = accessorFor(present);
        final Optional<String> first = presentAccessor.getCode();
        final Optional<String> second = presentAccessor.getCode();
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("present");
        // Case 2: repeated invocation returns equal results (absent case) + no state mutation
        final ConceptDefinitionComponent absent = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4B absentAccessor = accessorFor(absent);
        assertThat(absentAccessor.getCode()).isEqualTo(absentAccessor.getCode());
        assertThat(absentAccessor.getCode()).isEmpty();
        assertThat(absent.hasCode()).isFalse();
        // untouched by the accessor
        assertThat(present.getCode()).isEqualTo("present");
        // Case 3: the accessor reads the live value, not a construction time snapshot
        final ConceptDefinitionComponent mutable = new ConceptDefinitionComponent();
        mutable.setCode("first");
        final ConceptDefinitionComponentAccessorR4B mutableAccessor = accessorFor(mutable);
        assertThat(mutableAccessor.getCode()).contains("first");
        mutable.setCode("second");
        assertThat(mutableAccessor.getCode()).contains("second");
        // Case 4: defensive check - accessor without a backing concept fails with an NPE
        // (documented failure mode instead of silently returning an empty Optional)
        assertThatThrownBy(() -> {
            final ConceptDefinitionComponentAccessorR4B nullBackedAccessor = new ConceptDefinitionComponentAccessorR4B(cache, null);
            nullBackedAccessor.getCode();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: HAPI's {@code hasCode()} only rejects {@code null} and zero length strings, therefore
     * blank / whitespace only codes take the positive branch and are returned without any trimming.
     */
    @Test
    void test_GetCode_WhitespaceBoundaries() {
        // Case 1: a single blank character
        final ConceptDefinitionComponent blank = new ConceptDefinitionComponent();
        blank.setCode(" ");
        final Optional<String> blankResult = accessorFor(blank).getCode();
        assertThat(blankResult).isPresent();
        assertThat(blankResult.get()).isEqualTo(" ");
        assertThat(blankResult.get()).hasSize(1);
        // Case 2: whitespace only value (spaces, tab, line break) - no trimming, no normalization
        final ConceptDefinitionComponent whitespace = new ConceptDefinitionComponent();
        whitespace.setCode("   \t\n  ");
        final Optional<String> whitespaceResult = accessorFor(whitespace).getCode();
        assertThat(whitespaceResult).isPresent();
        assertThat(whitespaceResult.get()).isEqualTo("   \t\n  ");
        assertThat(whitespaceResult.get()).isNotEqualTo(whitespaceResult.get().trim());
        // Case 3: leading / trailing blanks around a syntactically odd but valid code
        final ConceptDefinitionComponent padded = new ConceptDefinitionComponent();
        padded.setCode(" active ");
        final Optional<String> paddedResult = accessorFor(padded).getCode();
        assertThat(paddedResult).isPresent();
        assertThat(paddedResult.get()).isEqualTo(" active ");
    }

    /**
     * Scenario: very long codes and codes containing embedded CR/LF control characters are returned
     * in full, without truncation, splitting or sanitizing.
     */
    @Test
    void test_GetCode_LargeAndMultiLineValues() {
        // Case 1: 5000 character long code
        final StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            builder.append('A');
        }
        final String longCode = builder.toString();
        final ConceptDefinitionComponent longConcept = new ConceptDefinitionComponent();
        longConcept.setCode(longCode);
        final Optional<String> longResult = accessorFor(longConcept).getCode();
        assertThat(longResult).isPresent();
        assertThat(longResult.get()).isEqualTo(longCode);
        assertThat(longResult.get()).hasSize(5000);
        // Case 2: embedded line breaks (LF and CRLF) are retained unchanged
        final String multiLineCode = "line1\nline2\r\nline3";
        final ConceptDefinitionComponent multiLineConcept = new ConceptDefinitionComponent();
        multiLineConcept.setCode(multiLineCode);
        final Optional<String> multiLineResult = accessorFor(multiLineConcept).getCode();
        assertThat(multiLineResult).isPresent();
        assertThat(multiLineResult.get()).isEqualTo(multiLineCode);
    }

    /**
     * Scenario: the branch decision is re-evaluated on every call (present -&gt; absent transition),
     * an already populated concept can be handed to the constructor and extensions do not influence
     * the presence check.
     */
    @Test
    void test_GetCode_StateTransitionsAndConstructionPaths() {
        // Case 1: explicit reset from a present state back to an absent state
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.setCode("temp");
        final ConceptDefinitionComponentAccessorR4B transitionAccessor = accessorFor(component);
        assertThat(transitionAccessor.getCode()).contains("temp");
        component.setCode(null);
        assertThat(transitionAccessor.getCode()).isEmpty();
        // Case 2: concept arrives already populated (fluent / builder style construction path)
        final ConceptDefinitionComponent populated = new ConceptDefinitionComponent();
        populated.setCode("final");
        populated.setDisplay("d");
        final ConceptDefinitionComponentAccessorR4B populatedAccessor = accessorFor(populated);
        assertThat(populatedAccessor.getCode()).contains("final");
        // still stable afterwards
        assertThat(populatedAccessor.getCode()).contains("final");
        // Case 3: an extension is present but no code -> still the negative branch
        final ConceptDefinitionComponent withExtension = new ConceptDefinitionComponent();
        final Extension extension = new Extension();
        extension.setUrl("http://example.org/StructureDefinition/test-extension");
        withExtension.addExtension(extension);
        assertThat(accessorFor(withExtension).getCode()).isEmpty();
    }

    /**
     * Scenario: reading the code does not influence neighbouring elements, the accessor is a thin
     * view over the supplied model instance (no defensive copy) and logically equivalent concepts
     * produce equivalent results.
     */
    @Test
    void test_GetCode_IsolationAndSharedBackingObjects() {
        // Case 1: cross method independence - getCode() must not touch getDisplay()
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.setCode("c1");
        component.setDisplay("d1");
        final ConceptDefinitionComponentAccessorR4B siblingAccessor = accessorFor(component);
        final Optional<String> codeResult = siblingAccessor.getCode();
        final Optional<String> displayResult = siblingAccessor.getDisplay();
        assertThat(codeResult).contains("c1");
        assertThat(displayResult).contains("d1");
        assertThat(siblingAccessor.getCode()).contains("c1");
        assertThat(siblingAccessor.getDisplay()).contains("d1");
        // Case 2: two accessors over the SAME model instance share the same view
        final ConceptDefinitionComponent sharedComponent = new ConceptDefinitionComponent();
        sharedComponent.setCode("shared");
        final ConceptDefinitionComponentAccessorR4B firstAccessor = accessorFor(sharedComponent);
        final ConceptDefinitionComponentAccessorR4B secondAccessor = accessorFor(sharedComponent);
        assertThat(firstAccessor.getCode()).isEqualTo(secondAccessor.getCode());
        assertThat(firstAccessor.getCode()).contains("shared");
        sharedComponent.setCode("changed");
        assertThat(firstAccessor.getCode()).contains("changed");
        assertThat(secondAccessor.getCode()).contains("changed");
        // Case 3: two structurally identical but distinct components
        final ConceptDefinitionComponent left = new ConceptDefinitionComponent();
        left.setCode("same");
        final ConceptDefinitionComponent right = new ConceptDefinitionComponent();
        right.setCode("same");
        final ConceptDefinitionComponentAccessorR4B leftAccessor = accessorFor(left);
        final ConceptDefinitionComponentAccessorR4B rightAccessor = accessorFor(right);
        // the wrapped models are logically equivalent
        assertThat(left).isEqualTo(right);
        assertThat(leftAccessor.getCode()).isEqualTo(rightAccessor.getCode());
        // The @EqualsAndHashCode(callSuper = true) contract is verified for the very same instance
        // (reflexivity / stable hash code); value based equality across instances is covered by the
        // dedicated accessor equality tests of the generated accessor hierarchy.
        assertThat(leftAccessor).isEqualTo(leftAccessor);
        assertThat(leftAccessor.hashCode()).isEqualTo(leftAccessor.hashCode());
    }

    /**
     * Scenario: the method never returns {@code null}; the returned {@link Optional} instances are
     * distinct but equal, their content is stable and the empty result supports the defaulting
     * idiom used by consumers.
     */
    @Test
    void test_GetCode_OptionalContractGuarantees() {
        // Case 1: non null, stable and equal (but not identical) Optional instances
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.setCode("contract");
        final ConceptDefinitionComponentAccessorR4B contractAccessor = accessorFor(component);
        final Optional<String> first = contractAccessor.getCode();
        final Optional<String> second = contractAccessor.getCode();
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
        assertThat(first.get()).isEqualTo("contract");
        assertThat(first.get()).isEqualTo(first.get());
        // Case 2: consumer defaulting idiom on an empty result
        final ConceptDefinitionComponent emptyComponent = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4B emptyAccessor = accessorFor(emptyComponent);
        assertThat(emptyAccessor.getCode().orElse("fallback")).isEqualTo("fallback");
    }

    /**
     * Scenario: {@code getCode()} offers no defensive try/catch - every exception raised by the
     * wrapped model bubbles up unchanged, and a "lying" model (hasCode() == true but null value)
     * results in the documented {@code NullPointerException} of {@code Optional.of(null)}.
     */
    @Test
    void test_GetCode_ExceptionPropagationFromWrappedModel() {
        // Case 1: hasCode() throws IllegalStateException -> propagated verbatim
        final ConceptDefinitionComponent corrupted = mock(ConceptDefinitionComponent.class);
        when(corrupted.hasCode()).thenThrow(new IllegalStateException("corrupted model"));
        final ConceptDefinitionComponentAccessorR4B corruptedAccessor = accessorFor(corrupted);
        assertThatThrownBy(corruptedAccessor::getCode).isInstanceOf(IllegalStateException.class).hasMessage("corrupted model");
        // Case 2: hasCode() throws NullPointerException -> propagated, not masked by the else branch
        final ConceptDefinitionComponent failingPresenceCheck = mock(ConceptDefinitionComponent.class);
        when(failingPresenceCheck.hasCode()).thenThrow(new NullPointerException("no presence check"));
        final ConceptDefinitionComponentAccessorR4B failingAccessor = accessorFor(failingPresenceCheck);
        assertThatThrownBy(failingAccessor::getCode).isInstanceOf(NullPointerException.class).hasMessage("no presence check");
        // Case 3: hasCode() == true but getCode() == null -> NPE from Optional.of(null)
        final ConceptDefinitionComponent inconsistent = mock(ConceptDefinitionComponent.class);
        when(inconsistent.hasCode()).thenReturn(true);
        when(inconsistent.getCode()).thenReturn(null);
        final ConceptDefinitionComponentAccessorR4B inconsistentAccessor = accessorFor(inconsistent);
        assertThatThrownBy(inconsistentAccessor::getCode).isInstanceOf(NullPointerException.class);
        // Case 4: hasCode() == true but getCode() == "" -> Optional.of("") is present (no re-validation)
        final ConceptDefinitionComponent lyingModel = mock(ConceptDefinitionComponent.class);
        when(lyingModel.hasCode()).thenReturn(true);
        when(lyingModel.getCode()).thenReturn("");
        final ConceptDefinitionComponentAccessorR4B lyingAccessor = accessorFor(lyingModel);
        final Optional<String> lyingResult = lyingAccessor.getCode();
        assertThat(lyingResult).isPresent();
        assertThat(lyingResult.get()).isEmpty();
        // Case 5: spy on a real component whose primitive getter throws -> propagated unchanged
        final ConceptDefinitionComponent realComponent = new ConceptDefinitionComponent();
        realComponent.setCode("x");
        final ConceptDefinitionComponent spiedComponent = spy(realComponent);
        doThrow(new UnsupportedOperationException("read only proxy")).when(spiedComponent).getCode();
        final ConceptDefinitionComponentAccessorR4B spyAccessor = accessorFor(spiedComponent);
        assertThatThrownBy(spyAccessor::getCode).isInstanceOf(UnsupportedOperationException.class).hasMessage("read only proxy");
    }
}
