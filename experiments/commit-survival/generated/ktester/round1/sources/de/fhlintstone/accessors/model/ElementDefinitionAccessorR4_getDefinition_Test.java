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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getDefinition_Test {

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped object that is accessed by the target class.
     */
    @Mock
    private ElementDefinition wrapped;

    /**
     * The test subject.
     */
    private ElementDefinitionAccessorR4 accessor;

    /**
     * A representative FHIR definition used by several test cases.
     */
    private static final String DEFINITION = "The name of the patient following FHIR naming rules";

    @BeforeEach
    void setupBeforeEach() {
        // given: build the test subject with its mocked dependencies
        accessor = new ElementDefinitionAccessorR4(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must not be null.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references of the current test case so that no state leaks into
        // the following ones.
        reset(wrapped, cache);
        accessor = null;
    }

    /**
     * Builds a fresh accessor around a genuine (non-mocked) FHIR model.
     * Re-initialising the subject inside a test case allows us to work with real
     * {@link ElementDefinition} instances instead of the shared mock that is created
     * in {@link #setupBeforeEach()}.
     */
    private ElementDefinitionAccessorR4 accessorFor(final ElementDefinition model) {
        return new ElementDefinitionAccessorR4(cache, model);
    }

    /**
     * Definitions that HAPI reports as "present" ({@code hasDefinition() == true}).
     */
    static Stream<String> presentDefinitionValues() {
        return Stream.of(// normal, meaningful definition
        DEFINITION, // boundary: an explicitly set empty string is still "present"
        "", // raw content with quotes / markup / umlauts must survive verbatim
        "Definition with special characters: <>&\"' \u00e4\u00f6\u00fc", // used by the idempotency test below as well
        "Repeated call check");
    }

    /**
     * Model variants for which {@code hasDefinition()} evaluates to {@code false}.
     */
    static Stream<Arguments> absentDefinitionModels() {
        return Stream.of(Arguments.of("fresh ElementDefinition carrying only a path", (Supplier<ElementDefinition>) () -> new ElementDefinition().setPath("Patient.name")), Arguments.of("definition explicitly set to null", (Supplier<ElementDefinition>) () -> new ElementDefinition().setDefinition(null)), Arguments.of("definition removed again after having been set", (Supplier<ElementDefinition>) () -> new ElementDefinition().setDefinition("temporary").setDefinition(null)), Arguments.of("completely empty ElementDefinition", (Supplier<ElementDefinition>) () -> new ElementDefinition()));
    }

    /**
     * Blank, control-character, emoji and markup-like definitions.
     */
    static Stream<String> rawDefinitionValues() {
        // built programmatically to avoid any source-encoding problems
        final String emoji = new String(Character.toChars(0x1F600));
        return Stream.of(// whitespace-only but non-null => still "present"
        "   ", // leading/trailing newline, tab and carriage return must be preserved
        "\n\t definition surrounded by control characters \r\n", // non-BMP character (surrogate pair) must not be corrupted
        "A definition with an emoji: " + emoji + " and a surrogate pair", // template/markup-like characters must not be interpreted or removed
        "Definition containing {braces}, $variables, | pipes and ; semicolons");
    }

    @Test
    void test_GetDefinition_WithoutValue() {
        // given
        when(wrapped.hasDefinition()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getDefinition();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetDefinition_WithValue() {
        // given
        when(wrapped.hasDefinition()).thenReturn(true);
        when(wrapped.getDefinition()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getDefinition();
        // then
        assertThat(result).contains("Lorem ipsum");
    }

    /**
     * Covers the TRUE branch of {@code if (this.elementDefinition.hasDefinition())}:
     * whenever the underlying model carries a non-null definition the accessor must wrap
     * it into a present {@link Optional} and must not alter the source model.
     */
    @ParameterizedTest(name = "[{index}] definition = ''{0}''")
    @MethodSource("presentDefinitionValues")
    void test_GetDefinition_DefinitionIsPresent(final String definition) {
        // given
        final ElementDefinition model = new ElementDefinition().setPath("Patient.name").setDefinition(definition);
        final ElementDefinitionAccessorR4 subject = accessorFor(model);
        // when
        final Optional<String> result = subject.getDefinition();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(definition);
        // no side effects on the wrapped model
        assertThat(model.getDefinition()).isEqualTo(definition);
    }

    /**
     * Verifies that the TRUE branch is stateless/idempotent: repeated invocations return
     * equal present Optionals and nothing is consumed or mutated in between.
     */
    @Test
    void test_GetDefinition_RepeatedInvocationsAreIdempotent() {
        // given
        final ElementDefinitionAccessorR4 subject = accessorFor(new ElementDefinition().setDefinition("Repeated call check"));
        // when
        final Optional<String> first = subject.getDefinition();
        final Optional<String> second = subject.getDefinition();
        // then
        assertThat(first).contains("Repeated call check");
        assertThat(second).contains("Repeated call check");
        assertThat(first).isEqualTo(second);
    }

    /**
     * Covers the FALSE branch ({@code else}): every model variant without a definition
     * must yield {@link Optional#empty()} instead of {@code null} or an exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentDefinitionModels")
    void test_GetDefinition_DefinitionIsAbsent(final String description, final Supplier<ElementDefinition> modelSupplier) {
        // given
        final ElementDefinition model = modelSupplier.get();
        final ElementDefinitionAccessorR4 subject = accessorFor(model);
        // when
        final Optional<String> result = subject.getDefinition();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }

    /**
     * FALSE branch on a completely empty model: the standard {@link Optional} contract
     * is honoured, i.e. retrieving a value throws {@link NoSuchElementException}.
     */
    @Test
    void test_GetDefinition_EmptyResultRejectsValueRetrieval() {
        // given
        final ElementDefinitionAccessorR4 subject = accessorFor(new ElementDefinition());
        // when
        final Optional<String> result = subject.getDefinition();
        // then
        assertThat(result).isEmpty();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Ensures the accessor delegates to the wrapped model correctly and never alters the
     * source model (also checked against a defensive copy of the model).
     */
    @Test
    void test_GetDefinition_IsConsistentWithWrappedModel() {
        // given
        final ElementDefinition model = new ElementDefinition().setPath("Encounter.status").setDefinition("current").copy();
        final ElementDefinitionAccessorR4 subject = accessorFor(model);
        // when
        final Optional<String> result = subject.getDefinition();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("current");
        assertThat(result.get()).isEqualTo(model.getDefinition());
    }

    /**
     * Unrelated properties (here: a type component) must not influence the result.
     */
//     @Test
//     void test_GetDefinition_UnrelatedPropertiesDoNotInfluenceResult() {
//         // given
//         final ElementDefinition model = new ElementDefinition().setType(new ElementDefinition.ElementDefinitionTypeComponent().setCode("BackboneElement"));
//         final ElementDefinitionAccessorR4 subject = accessorFor(model);
//         // when
//         final Optional<String> result = subject.getDefinition();
//         // then
//         assertThat(result).isEmpty();
//     }

    /**
     * General contract: {@code getDefinition()} never returns {@code null}.
     */
    @Test
    void test_GetDefinition_NeverReturnsNull() {
        // given
        final ElementDefinitionAccessorR4 withValue = accessorFor(new ElementDefinition().setDefinition("current"));
        final ElementDefinitionAccessorR4 withoutValue = accessorFor(new ElementDefinition());
        // when / then
        assertThatCode(() -> {
            assertThat(withValue.getDefinition()).isNotNull().isPresent();
            assertThat(withoutValue.getDefinition()).isNotNull().isEmpty();
            // chained Optional operations must be safe
            assertThat(withValue.getDefinition().map(String::trim).orElse("-")).isEqualTo("current");
            assertThat(withoutValue.getDefinition().map(String::trim).orElse("-")).isEqualTo("-");
        }).doesNotThrowAnyException();
    }

    /**
     * The accessor must delegate exactly to {@code hasDefinition()} of the wrapped model.
     */
    @Test
    void test_GetDefinition_DelegatesToWrappedElementDefinition() {
        // given
        when(wrapped.hasDefinition()).thenReturn(false);
        // when
        accessor.getDefinition();
        // then: the predicate is evaluated and the getter is not touched when absent
        verify(wrapped).hasDefinition();
        verify(wrapped, never()).getDefinition();
    }

    /**
     * The TRUE branch performs no normalisation whatsoever: no trimming, no escaping and
     * no stripping of control characters or supplementary Unicode characters.
     */
    @ParameterizedTest(name = "[{index}] raw content is preserved")
    @MethodSource("rawDefinitionValues")
    void test_GetDefinition_DoesNotNormaliseOrEscapeContent(final String definition) {
        // given
        final ElementDefinition model = new ElementDefinition().setDefinition(definition);
        final ElementDefinitionAccessorR4 subject = accessorFor(model);
        // when
        final Optional<String> result = subject.getDefinition();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(definition);
        // identical length guarantees that surrogate pairs are kept intact
        assertThat(result.get()).hasSameSizeAs(definition);
    }

    /**
     * Primary exception scenario: the conditional dereferences the private final field
     * {@code elementDefinition}. A null model can therefore never be evaluated and must
     * fail fast - it must NOT silently return {@code null} or {@link Optional#empty()}.
     */
    @Test
    void test_GetDefinition_WithNullModelFailsFast() {
        // when
        final Throwable thrown = catchThrowable(() -> {
            final ElementDefinitionAccessorR4 subject = new ElementDefinitionAccessorR4(cache, null);
            subject.getDefinition();
        });
        // then
        assertThat(thrown).as("a null model must fail fast instead of returning an empty/present Optional").isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    /**
     * Simulates an accessor that bypassed constructor validation (reflection,
     * deserialization, mocking frameworks): the internal model reference is {@code null},
     * so the dereference inside {@code getDefinition()} must surface a NPE.
     */
    @Test
    void test_GetDefinition_WithUninitialisedInternalFieldThrowsNullPointerException() throws Exception {
        // given: a properly constructed accessor whose internal state is wiped out
        final ElementDefinitionAccessorR4 subject = accessorFor(new ElementDefinition().setDefinition("will be wiped out"));
        final Field field = ElementDefinitionAccessorR4.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(subject, null);
        // when / then
        assertThatThrownBy(subject::getDefinition).isInstanceOf(NullPointerException.class);
    }

    /**
     * Exception transparency: if the delegated HAPI getter throws, the accessor must not
     * catch, wrap or convert the failure - the caller sees the original exception.
     */
    @Test
    void test_GetDefinition_PropagatesExceptionOfUnderlyingModel() {
        // given: a "corrupted" model pretending to own a definition
        final ElementDefinition corrupted = new ElementDefinition() {

            @Override
            public boolean hasDefinition() {
                // force the TRUE branch so that getDefinition() is really invoked
                return true;
            }

            @Override
            public String getDefinition() {
                throw new IllegalStateException("corrupted FHIR model");
            }
        };
        // when / then: type and message must be propagated unchanged
        assertThatThrownBy(() -> accessorFor(corrupted).getDefinition()).isInstanceOf(IllegalStateException.class).hasMessage("corrupted FHIR model");
    }
}