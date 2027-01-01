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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r5.model.MarkdownType;
import org.hl7.fhir.r5.model.StringType;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getDefinition_Test {

    /**
     * Shared dependency of the class under test (accessor cache / factory).
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R5 model object.
     */
    private ElementDefinition wrapped;

    /**
     * The class under test.
     */
    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator; it is created once per class.
        cache = mock(IAccessorCache.class);
        assertNotNull(cache, "The accessor cache mock must be initialized.");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked wrapped ElementDefinition and the accessor built around it.
        wrapped = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must be initialized.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the per-test references.
        accessor = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared dependency reference.
        cache = null;
    }

    /**
     * Builds a fresh accessor around a <b>real</b> (non mocked) FHIR R5 model instance.
     * <p>
     * Some scenarios need genuine HAPI model semantics (e.g. {@code hasDefinition()}), therefore the
     * accessor is re-created locally instead of re-using the one prepared in {@code @BeforeEach}.
     */
    private ElementDefinitionAccessorR5 accessorFor(final ElementDefinition model) {
        return new ElementDefinitionAccessorR5(cache, model);
    }

    /**
     * All model states in which the wrapped {@link ElementDefinition} carries a usable definition.
     */
    static Stream<Arguments> definitionPresentScenarios() {
        final String uiDefinition = "The unique item identifier (UI) assigned to the device by the manufacturer.";
        final String unicodeDefinition = "a very long definition text containing unicode characters: äöü ñ 中文 \n tab\t";
        // Covers the plain 'true' branch. Other populated properties must not influence the result.
        return Stream.of(// Boundary/content test: no truncation, escaping or transformation whatsoever.
        Arguments.of("plain definition text", new ElementDefinition().setDefinition(uiDefinition), uiDefinition), // Edge case: no trimming / whitespace normalization is applied.
        Arguments.of("definition next to other populated properties", new ElementDefinition().setPath("Device.identifier").setDefinition("Single-character value"), "Single-character value"), Arguments.of("long definition with unicode, line break and tab", new ElementDefinition().setDefinition(unicodeDefinition), unicodeDefinition), Arguments.of("whitespace-only definition is preserved verbatim", new ElementDefinition().setDefinition(" "), " "));
    }

    /**
     * All model states in which no definition is available.
     */
    static Stream<Arguments> definitionAbsentScenarios() {
        // Freshly created element definition => definition is null.
        // Unrelated properties must not influence the result.
        return Stream.of(// State transition: resetting the definition to null flips hasDefinition() to false.
        Arguments.of("freshly created element definition", new ElementDefinition()), Arguments.of("unrelated properties populated", new ElementDefinition().setPath("Patient.name").setMin(0).setMax("1")), Arguments.of("definition explicitly reset to null", new ElementDefinition().setDefinition("temp value").setDefinition((String) null)));
    }

    @Test
    void test_GetDefinition_WithoutValue() {
        // Given
        when(wrapped.hasDefinition()).thenReturn(false);
        // When
        final Optional<String> definition = accessor.getDefinition();
        // Then
        assertThat(definition).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetDefinition_WithValue() {
        // Given
        when(wrapped.hasDefinition()).thenReturn(true);
        when(wrapped.getDefinition()).thenReturn("Lorem ipsum");
        // When
        final Optional<String> definition = accessor.getDefinition();
        // Then
        assertThat(definition).isPresent();
        assertThat(definition).contains("Lorem ipsum");
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetDefinition_WithEmptyStringValue() {
        // Given
        when(wrapped.hasDefinition()).thenReturn(true);
        when(wrapped.getDefinition()).thenReturn("");
        // When
        final Optional<String> definition = accessor.getDefinition();
        // Then
        assertThat(definition).contains("");
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("definitionPresentScenarios")
    @DisplayName("A present definition is handed out unchanged inside a present Optional")
    void test_GetDefinition_WhenDefinitionIsPresent(final String scenario, final ElementDefinition model, final String expected) {
        // Given: an accessor wrapping a real model that carries a definition.
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then: the 'if' branch is taken and the exact value is returned.
        assertThat(definition).isPresent();
        assertThat(definition).contains(expected);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("An empty (but non-null) definition string is still wrapped into a present Optional")
    void test_GetDefinition_WithEmptyDefinitionString_ValueIsPreserved() {
        // Given: HAPI distinguishes only "present" vs. "absent" - blankness is NOT treated as
        //        absence by the accessor, so an empty value must survive the Optional wrapping.
        final ElementDefinition emptyDefinitionModel = mock(ElementDefinition.class);
        when(emptyDefinitionModel.hasDefinition()).thenReturn(true);
        when(emptyDefinitionModel.getDefinition()).thenReturn("");
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(emptyDefinitionModel);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then
        assertThat(definition).isPresent();
        assertThat(definition).contains("");
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("definitionAbsentScenarios")
    @DisplayName("A missing definition yields an empty Optional instead of throwing")
    void test_GetDefinition_WhenDefinitionIsAbsent(final String scenario, final ElementDefinition model) {
        // Given
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then: the 'else' branch is taken.
        // the Optional instance itself is never null
        assertThat(definition).isNotEmpty();
        // ... but carries no value
        assertThat(definition).isEmpty();
        assertThat(definition.isPresent()).isFalse();
        assertThat(definition.orElse(null)).isNull();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Repeated invocations are stable and side-effect free when the definition is absent")
    void test_GetDefinition_IsRepeatable_WhenDefinitionIsAbsent() {
        // Given
        final ElementDefinition model = new ElementDefinition();
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When: the accessor is queried twice
        final Optional<String> first = localAccessor.getDefinition();
        final Optional<String> second = localAccessor.getDefinition();
        // Then: two distinct-but-equal empty Optionals, no exception, no state change.
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
        assertThat(first).isEqualTo(Optional.empty());
        assertThat(Optional.empty()).isEqualTo(first);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("The accessor is a read-only view: the wrapped model is never mutated")
    void test_GetDefinition_DoesNotMutateWrappedModel() {
        // Given
        final ElementDefinition model = new ElementDefinition().setDefinition("Definition A");
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then
        assertThat(definition).contains("Definition A");
        // The underlying model is untouched - neither mutated nor cleared.
        assertThat(model.getDefinition()).isEqualTo("Definition A");
        assertThat(model.hasDefinition()).isTrue();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("The returned Optional supports standard Optional operations safely")
    void test_GetDefinition_ReturnedOptionalSupportsStandardOperations() {
        // Given
        final ElementDefinition model = new ElementDefinition().setDefinition("Definition B");
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then
        assertThat(definition).isNotNull();
        assertThat(definition.map(String::length).orElse(-1)).isEqualTo("Definition B".length());
        assertThat(definition.filter(s -> s.startsWith("Definition"))).isPresent();
        assertThat(definition.filter(s -> s.startsWith("Nope"))).isEmpty();
        assertThat(definition.orElse("fallback")).isEqualTo("Definition B");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Repeated invocations are stable when the definition is present")
    void test_GetDefinition_IsRepeatable_WhenDefinitionIsPresent() {
        // Given
        final ElementDefinition model = new ElementDefinition().setDefinition("Stable value");
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> first = localAccessor.getDefinition();
        final Optional<String> second = localAccessor.getDefinition();
        // Then
        assertThat(first).contains("Stable value");
        assertThat(second).contains("Stable value");
        assertThat(first).isEqualTo(second);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Building the accessor with a null model fails fast instead of deferring the error")
    void test_Constructor_WithNullElementDefinition_FailsFast() {
        // When / Then: a null model is unsupported - the failure must surface immediately (constructor)
        //              or at the latest on first use, but it must never be swallowed silently.
        final Throwable failure = catchThrowable(() -> {
            final ElementDefinitionAccessorR5 nullModelAccessor = new ElementDefinitionAccessorR5(cache, (ElementDefinition) null);
            nullModelAccessor.getDefinition();
        });
        assertThat(failure).as("A null model must not produce an accessor that silently reports 'no definition'.").isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    @Test
    @DisplayName("A definition written through the primitive element is read back identically")
    void test_GetDefinition_ReadsDefinitionSuppliedThroughPrimitiveElement() {
        // Given: the value was populated via setDefinitionElement(...) instead of setDefinition(String)
        final ElementDefinition model = new ElementDefinition().setDefinitionElement(new MarkdownType("Definition supplied through the primitive element"));
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then: the accessor does not care how the value was written.
        assertThat(definition).contains("Definition supplied through the primitive element");
        verifyNoInteractions(cache);
    }

//     @Test
//     @DisplayName("The value of the wrapped StringType is unwrapped into the Optional")
//     void test_GetDefinition_UnwrapsStringTypeValue() {
//         // Given: the primitive element carries the value directly
//         final StringType primitive = new StringType("Definition supplied as a StringType object");
//         final ElementDefinition model = new ElementDefinition().setDefinitionElement(primitive);
//         final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
//         // When
//         final Optional<String> definition = localAccessor.getDefinition();
//         // Then: only the plain string value is exposed - never the DataType itself.
//         assertThat(definition).contains("Definition supplied as a StringType object");
//         assertThat(definition.get()).isSameAs(primitive.getValue());
//         verifyNoInteractions(cache);
//     }

    @Test
    @DisplayName("An empty (non-null) primitive element never results in an Optional holding null")
    void test_GetDefinition_WithEmptyPrimitiveElement_NeverWrapsNull() {
        // Given: a MarkdownType element that carries no value at all - the only model state that could
        //        make hasDefinition() true while getDefinition() returns null.
        final ElementDefinition model = new ElementDefinition().setDefinitionElement(new MarkdownType());
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then: HAPI reports an empty primitive as absent, hence the 'else' branch is taken.
        //       Should a future HAPI version report it as present, Optional.of(null) would fail loudly -
        //       the invariant "an Optional never contains null" holds either way.
        if (definition.isPresent()) {
            assertThat(definition.get()).isNotNull();
        } else {
            assertThat(model.hasDefinition()).isFalse();
        }
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Id and extensions attached to the definition primitive are ignored")
    void test_GetDefinition_IgnoresMetadataOfPrimitiveElement() {
        // Given: metadata (element id + extension) is attached to the definition primitive
        final MarkdownType primitive = new MarkdownType("Value with extension");
        primitive.setId("def-1");
        primitive.addExtension("http://example.org/StructureDefinition/ext", new MarkdownType("meta"));
        final ElementDefinition model = new ElementDefinition().setDefinitionElement(primitive);
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then: only the string value is returned - metadata does not leak into the result.
        assertThat(definition).contains("Value with extension");
        assertThat(definition.get()).doesNotContain("def-1");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("The value of the wrapped MarkdownType is unwrapped into the Optional")
    void test_GetDefinition_UnwrapsPrimitiveElementValue() {
        // Given: the primitive element carries the value directly
        final MarkdownType primitive = new MarkdownType("Definition supplied as a MarkdownType object");
        final ElementDefinition model = new ElementDefinition().setDefinitionElement(primitive);
        final ElementDefinitionAccessorR5 localAccessor = accessorFor(model);
        // When
        final Optional<String> definition = localAccessor.getDefinition();
        // Then: only the plain string value is exposed - never the DataType itself.
        assertThat(definition).contains("Definition supplied as a MarkdownType object");
        assertThat(definition.get()).isSameAs(primitive.getValue());
        verifyNoInteractions(cache);
    }
}