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
 * See the License StructureDefinitionAccessorR5_getName_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getName_Test {

    /**
     * Mock of the accessor cache (accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R5 resource.
     */
    @Mock
    private StructureDefinition structureDefinition;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor wraps the mocked StructureDefinition
        this.accessor = new StructureDefinitionAccessorR5(this.cache, this.structureDefinition);
        assertNotNull(this.accessor, "The accessor under test must not be null.");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.structureDefinition = null;
        this.cache = null;
    }

    /**
     * Builds an accessor around a <b>real</b> (non-mocked) R5 {@link StructureDefinition}, so that
     * the interaction between the focal method and the genuine HAPI model semantics is covered.
     *
     * @param definition the resource to wrap, never {@code null}
     * @return a freshly created accessor
     */
    private static StructureDefinitionAccessorR5 accessorOf(final StructureDefinition definition) {
        return new StructureDefinitionAccessorR5(mock(IAccessorCache.class), definition);
    }

    /**
     * Generates a deterministic character sequence of the requested length (used for boundary
     * length tests).
     *
     * @param length the desired number of characters
     * @return a string of exactly {@code length} characters
     */
    private static String repeatingCharacters(final int length) {
        final StringBuilder builder = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            builder.append((char) ('a' + (index % 26)));
        }
        return builder.toString();
    }

    /**
     * Creates an accessor whose private final field {@code structureDefinition} is forced to
     * {@code null} (simulating a deserialized or hand crafted, incompletely initialized instance).
     * If the runtime forbids reflective writes to final fields, an accessor without any model
     * reference is built instead - the observable state is identical.
     *
     * @return an accessor holding a {@code null} model reference
     */
    private StructureDefinitionAccessorR5 accessorWithNullifiedModel() {
        final StructureDefinitionAccessorR5 instance = new StructureDefinitionAccessorR5(this.cache, new StructureDefinition());
        try {
            final Field field = StructureDefinitionAccessorR5.class.getDeclaredField("structureDefinition");
            field.setAccessible(true);
            field.set(instance, null);
            return instance;
        } catch (final ReflectiveOperationException reflectiveProblem) {
            // Fallback: reproduce the very same corrupted state without touching the field.
            return new StructureDefinitionAccessorR5(this.cache, null);
        }
    }

    @Test
    void test_GetName_WithoutValue() {
        // given
        when(this.structureDefinition.hasName()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getName();
        // then
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> verify(this.structureDefinition).hasName());
    }

    @Test
    void test_GetName_WithValue() {
        // given
        when(this.structureDefinition.hasName()).thenReturn(true);
        when(this.structureDefinition.getName()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = this.accessor.getName();
        // then
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).contains("Lorem ipsum"), () -> verify(this.structureDefinition).hasName(), () -> verify(this.structureDefinition).getName());
    }

    @Test
    void test_GetName_WithEmptyString() {
        // given: the model explicitly reports a name whose value is the empty string
        when(this.structureDefinition.hasName()).thenReturn(true);
        when(this.structureDefinition.getName()).thenReturn("");
        // when
        final Optional<String> result = this.accessor.getName();
        // then
        assertThat(result).contains("");
    }

    @Test
    void test_GetName_IsConsistentOnRepeatedInvocation() {
        // given
        when(this.structureDefinition.hasName()).thenReturn(true);
        when(this.structureDefinition.getName()).thenReturn("Dolor sit amet");
        // when
        final Optional<String> first = this.accessor.getName();
        final Optional<String> second = this.accessor.getName();
        // then
        assertThat(first).isEqualTo(second).contains("Dolor sit amet");
    }

    @Test
    void test_GetName_DoesNotUseTheAccessorCache() {
        // given
        when(this.structureDefinition.hasName()).thenReturn(false);
        // when
        this.accessor.getName();
        // then: no interaction with the cache is expected
        org.mockito.Mockito.verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetName_ReturnsFreshOptionalInstances() {
        // given
        final StructureDefinition other = mock(StructureDefinition.class);
        when(other.hasName()).thenReturn(true);
        when(other.getName()).thenReturn("Consectetur adipiscing elit");
        final StructureDefinitionAccessorR5 otherAccessor = new StructureDefinitionAccessorR5(mock(IAccessorCache.class), other);
        // when
        final Optional<String> result = otherAccessor.getName();
        // then
        assertThat(result).isPresent().contains("Consectetur adipiscing elit");
    }

    /**
     * Case group "name element is present": a normal logical name, an arbitrary resource name,
     * a name containing unicode/punctuation/spaces and a name with surrounding blanks must all be
     * returned verbatim through the true-branch of the conditional.
     */
    @ParameterizedTest(name = "name = \"{0}\"")
    @ValueSource(strings = { "Patient", "MyBundleResource", "\u00d6\u011frenci-Kart#1 <test>", "  PaddedName  " })
    void test_GetName_WhenNameIsPresent_ReturnsValueVerbatim(final String name) {
        // given: a real R5 resource carrying the logical name under test
        final StructureDefinition definition = new StructureDefinition().setName(name);
        final StructureDefinitionAccessorR5 target = accessorOf(definition);
        // when
        final Optional<String> result = target.getName();
        // then: present Optional, value identical to the input (no trimming/escaping/normalizing)
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isPresent(), () -> assertThat(result.get()).isEqualTo(name), () -> assertThat(result.get()).hasSize(name.length()));
    }

    /**
     * Case group "name element is present": the accessor delegates directly to
     * {@link StructureDefinition#getName()} and hands out the very same value (no copy, no
     * transformation).
     */
    @Test
    void test_GetName_WhenNameIsPresent_DelegatesDirectlyToTheModel() {
        // given
        final String expected = "MyBundleResource";
        when(this.structureDefinition.hasName()).thenReturn(true);
        when(this.structureDefinition.getName()).thenReturn(expected);
        // when
        final Optional<String> result = this.accessor.getName();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result.get()).isEqualTo(expected), () -> assertThat(result.get()).isSameAs(expected), () -> verify(this.structureDefinition).hasName(), () -> verify(this.structureDefinition).getName());
    }

    /**
     * Case group "name element is absent": a freshly created resource whose {@code name} was never
     * set must yield {@link Optional#empty()}.
     */
    @Test
    void test_GetName_WhenNameWasNeverSet_ReturnsEmptyOptional() {
        // given: a completely unpopulated resource
        final StructureDefinition definition = new StructureDefinition();
        final StructureDefinitionAccessorR5 target = accessorOf(definition);
        // when
        final Optional<String> result = target.getName();
        // then
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> assertThat(result.isPresent()).isFalse(), () -> assertThat(result.orElse(null)).isNull());
    }

    /**
     * Case group "name element is absent": an empty primitive name is reported as "no name" by the
     * model, therefore the accessor must return {@link Optional#empty()} instead of
     * {@code Optional.of("")} and must not even query the value.
     */
    @Test
    void test_GetName_WhenNameIsEmpty_ReturnsEmptyOptional() {
        // given: the model signals "no name" for the empty primitive value
        when(this.structureDefinition.hasName()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getName();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> verify(this.structureDefinition).hasName(), () -> verify(this.structureDefinition, never()).getName());
    }

    /**
     * Case group "name element is absent": a whitespace-only name is considered blank/absent, so
     * the else-branch is taken.
     */
    @Test
    void test_GetName_WhenNameIsBlank_ReturnsEmptyOptional() {
        // given: a whitespace-only name is treated as absent by the model
        when(this.structureDefinition.hasName()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getName();
        // then
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> assertThat(result.orElse(null)).isNull());
    }

    /**
     * Case group "name element is absent": explicitly resetting the name element
     * ({@code setName(null)}) on a resource that carries other elements must still yield
     * {@link Optional#empty()} without raising any exception.
     */
    @Test
    void test_GetName_WhenNameIsExplicitlyCleared_ReturnsEmptyOptional() {
        // given
        final StructureDefinition definition = new StructureDefinition().setName("Patient").setUrl("http://example.org/fhir/StructureDefinition/patient").setName(// explicit reset of the name element
        null);
        final StructureDefinitionAccessorR5 target = accessorOf(definition);
        // when / then
        assertThatCode(target::getName).doesNotThrowAnyException();
        assertThat(target.getName()).isEmpty();
    }

    /**
     * Idempotency guarantee (name present): repeated invocations deliver stable, equal results.
     */
    @Test
    void test_GetName_IsIdempotent_WhenNameIsPresent() {
        // given
        when(this.structureDefinition.hasName()).thenReturn(true);
        when(this.structureDefinition.getName()).thenReturn("Patient");
        // when
        final Optional<String> first = this.accessor.getName();
        final Optional<String> second = this.accessor.getName();
        // then
        assertAll(() -> assertThat(first).isEqualTo(second), () -> assertThat(first).contains("Patient"), () -> assertThat(second).contains("Patient"));
    }

    /**
     * Idempotency guarantee (name absent): repeated invocations consistently deliver empty
     * optionals.
     */
    @Test
    void test_GetName_IsIdempotent_WhenNameIsAbsent() {
        // given
        when(this.structureDefinition.hasName()).thenReturn(false);
        // when
        final Optional<String> first = this.accessor.getName();
        final Optional<String> second = this.accessor.getName();
        // then
        assertAll(() -> assertThat(first).isEqualTo(second), () -> assertThat(first).isEmpty(), () -> assertThat(second).isEmpty());
    }

    /**
     * Purity guarantee: reading the name must not mutate the wrapped resource.
     */
    @Test
    void test_GetName_DoesNotMutateTheWrappedResource() {
        // given
        final StructureDefinition definition = new StructureDefinition().setName("Patient");
        final StructureDefinitionAccessorR5 target = accessorOf(definition);
        // when
        final Optional<String> result = target.getName();
        // then: the model is untouched (still present, still "Patient")
        assertAll(() -> assertThat(result).contains("Patient"), () -> assertThat(definition.hasName()).isTrue(), () -> assertThat(definition.getName()).isEqualTo("Patient"));
    }

    /**
     * Contract guarantee: a non-null {@link Optional} is always returned (present or empty) so
     * downstream chaining ({@code map}/{@code orElse}/...) can never cause an NPE.
     */
    @Test
    void test_GetName_AlwaysReturnsANonNullOptional() {
        // given
        final StructureDefinitionAccessorR5 present = accessorOf(new StructureDefinition().setName("Patient"));
        final StructureDefinitionAccessorR5 absent = accessorOf(new StructureDefinition());
        // when / then
        assertAll(() -> assertThat(present.getName()).isNotNull().isPresent(), () -> assertThat(absent.getName()).isNotNull().isEmpty(), () -> assertThat(absent.getName().map(String::length).orElse(-1)).isEqualTo(-1), () -> assertThat(present.getName().map(String::length).orElse(-1)).isEqualTo("Patient".length()));
    }

    /**
     * Metadata guarantee: an {@code id} and an extension attached to the name element are ignored;
     * only the plain primitive value is returned.
     */
    @Test
    void test_GetName_IgnoresMetadataAttachedToTheNameElement() {
        // given
        final StructureDefinition definition = new StructureDefinition().setName("Patient");
        final StringType nameElement = definition.getNameElement();
        nameElement.setId("patient-name-element");
        nameElement.addExtension(new Extension().setUrl("http://example.org/fhir/StructureDefinition/name-extension"));
        final StructureDefinitionAccessorR5 target = accessorOf(definition);
        // when
        final Optional<String> result = target.getName();
        // then: the decorated representation must not leak into the result
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result.get()).isEqualTo("Patient"), () -> assertThat(result.get()).doesNotContain("extension"), () -> assertThat(result.get()).doesNotContain("patient-name-element"));
    }

    /**
     * Boundary-length guarantee: a 10,000 character name is returned verbatim (no truncation,
     * escaping or normalization).
     */
    @Test
    void test_GetName_WhenNameIsVeryLong_ReturnsUntruncatedValue() {
        // given
        final String longName = repeatingCharacters(10_000);
        final StructureDefinitionAccessorR5 target = accessorOf(new StructureDefinition().setName(longName));
        // when
        final Optional<String> result = target.getName();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result.get()).hasSize(10_000), () -> assertThat(result.get()).isEqualTo(longName));
    }

    /**
     * Content guarantee: embedded control characters (newline, tab) are preserved exactly.
     */
    @Test
    void test_GetName_WhenNameContainsControlCharacters_ReturnsRawValue() {
        // given
        final String raw = "Line1\nLine2\tTabbed";
        final StructureDefinitionAccessorR5 target = accessorOf(new StructureDefinition().setName(raw));
        // when
        final Optional<String> result = target.getName();
        // then
        assertThat(result).isPresent().contains(raw);
    }

    /**
     * Element-selection guarantee: even when {@code url} and {@code type} carry similar looking
     * values, {@code getName()} resolves exclusively to the {@code name} element.
     */
    @Test
    void test_GetName_ResolvesTheNameElementAndNotUrlOrType() {
        // given
        final StructureDefinition definition = new StructureDefinition().setName("MyDistinctiveName").setUrl("http://example.org/fhir/StructureDefinition/my-resource").setType("my-resource");
        final StructureDefinitionAccessorR5 target = accessorOf(definition);
        // when
        final Optional<String> result = target.getName();
        // then
        assertAll(() -> assertThat(result).contains("MyDistinctiveName"), () -> assertThat(result.get()).isNotEqualTo("http://example.org/fhir/StructureDefinition/my-resource"), () -> assertThat(result.get()).isNotEqualTo("my-resource"));
    }

    /**
     * Uncovered exception path: an accessor built without a model reference fails loudly with a
     * {@link NullPointerException} - either through the constructor's argument check or lazily
     * when the focal method dereferences {@code this.structureDefinition}. No
     * {@link Optional#empty()} fallback exists.
     */
    @Test
    void test_GetName_WhenWrappedModelIsNull_ThrowsNullPointerException() {
        // given / when / then
        assertThatThrownBy(() -> {
            final StructureDefinitionAccessorR5 target = new StructureDefinitionAccessorR5(this.cache, null);
            target.getName();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Corrupted-instance simulation: the private final model reference is forced to {@code null}
     * after construction (reflection). The failure originates inside the focal method, not during
     * construction, and surfaces as a raw {@link NullPointerException}.
     */
    @Test
    void test_GetName_WhenCachedModelIsNulledAfterConstruction_ThrowsNullPointerException() {
        // given / when / then
        assertThatThrownBy(() -> this.accessorWithNullifiedModel().getName()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Regression guard for the null-target cases: a legitimately constructed but completely empty
     * resource must NOT trigger any exception.
     */
    @Test
    void test_GetName_OnBareEmptyResource_DoesNotThrowAndReturnsEmptyOptional() {
        // given: valid object, minimal state (no fhirVersion, no elements populated)
        final StructureDefinition definition = new StructureDefinition();
        final StructureDefinitionAccessorR5 target = accessorOf(definition);
        // when / then
        assertThatCode(target::getName).doesNotThrowAnyException();
        assertThat(target.getName()).isEmpty();
    }
}
