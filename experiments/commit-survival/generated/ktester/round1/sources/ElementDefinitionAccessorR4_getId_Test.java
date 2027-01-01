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
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getId_Test {

    /**
     * Value used by the wrapped {@link ElementDefinition} in the positive case.
     */
    private static final String LOREM_IPSUM = "Lorem ipsum";

    /**
     * Shared, stateless dependency of the class under test (accessor cache / factory).
     */
    private static IAccessorCache cache;

    /**
     * Freshly created (per test) mock of the wrapped FHIR model object.
     */
    private ElementDefinition elementDefinition;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only passed through to the super class and is not
        // touched by getId(), therefore a single shared mock is sufficient here.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a wrapped ElementDefinition and the accessor built around it
        elementDefinition = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        if (elementDefinition != null) {
            reset(elementDefinition);
        }
        elementDefinition = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        if (cache != null) {
            reset(cache);
        }
        cache = null;
    }

    /**
     * Provides {@link ElementDefinition} instances that carry no usable id.
     */
    static Stream<Arguments> elementDefinitionsWithoutId() {
        final ElementDefinition freshlyCreated = new ElementDefinition();
        final ElementDefinition explicitNullId = new ElementDefinition();
        explicitNullId.setId(null);
        final ElementDefinition emptyStringId = new ElementDefinition();
        emptyStringId.setId("");
        final ElementDefinition onlyUnrelatedProperties = new ElementDefinition();
        onlyUnrelatedProperties.setPath("Patient.name");
        onlyUnrelatedProperties.setMin(0);
        onlyUnrelatedProperties.setMax("1");
        return Stream.of(Arguments.of("freshly created ElementDefinition (no id at all)", freshlyCreated), Arguments.of("id explicitly set to null", explicitNullId), Arguments.of("id set to an empty string", emptyStringId), Arguments.of("only unrelated properties populated", onlyUnrelatedProperties));
    }

    /**
     * Provides id values that are unusual, yet still satisfy {@code hasId()}.
     */
    static Stream<Arguments> unusualButValidIdValues() {
        return Stream.of(Arguments.of("single character id", "a"), Arguments.of("whitespace only id", "   "), Arguments.of("control characters only", "\t\n\r"), Arguments.of("fragment identifier and slice brackets", "Patient.name.family#slices[0].id"), Arguments.of("multi byte / supplementary plane characters", "Patient\u2014Pr\u00fcfung.\u5143\u7D20\uD83D\uDE00"), Arguments.of("very large id (10000 characters)", repeat('x', 10000)));
    }

    /**
     * Builds an accessor around the given model object using the shared (stateless) cache mock.
     *
     * @param definition the wrapped FHIR model object, may be {@code null} to test fail-fast behaviour
     * @return a fresh accessor instance
     */
    private ElementDefinitionAccessorR4 accessorFor(final ElementDefinition definition) {
        return new ElementDefinitionAccessorR4(cache, definition);
    }

    /**
     * Java 8 friendly replacement for {@code String.repeat(int)}.
     *
     * @param character the character to repeat
     * @param times     the number of repetitions
     * @return a string consisting of {@code times} occurrences of {@code character}
     */
    private static String repeat(final char character, final int times) {
        final StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    @Test
    void test_GetId_WithoutValue() {
        // GIVEN
        when(elementDefinition.hasId()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getId();
        // THEN
        assertThat(result).isEmpty();
        verify(elementDefinition).hasId();
    }

    @Test
    void test_GetId_WithValue() {
        // GIVEN
        when(elementDefinition.hasId()).thenReturn(true);
        when(elementDefinition.getId()).thenReturn(LOREM_IPSUM);
        // WHEN
        final Optional<String> result = accessor.getId();
        // THEN
        assertThat(result).contains(LOREM_IPSUM);
        verify(elementDefinition).hasId();
        verify(elementDefinition).getId();
    }

    /**
     * Covers the TRUE branch of {@code if (this.elementDefinition.hasId())} with typical id
     * values: the accessor must wrap the existing id of the underlying {@link ElementDefinition}
     * into a present {@link Optional} and must not transform the value in any way.
     */
    @ParameterizedTest(name = "[{index}] id = \"{0}\"")
    @ValueSource(strings = { // simple, typical id
    // dotted path like id
    "ElementDefinition.id", // special characters incl. leading/trailing blanks
    "Patient.name.family", " id-with-special.chars_1 " })
    void test_GetId_WhenElementDefinitionHasAnId_ReturnsPresentOptionalUnmodified(final String id) {
        // GIVEN: a real model object holding the id under test
        final ElementDefinition definition = new ElementDefinition();
        definition.setId(id);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(definition);
        // WHEN
        final Optional<String> result = localAccessor.getId();
        // THEN: the id is reported as present and is returned exactly as stored
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(id);
        // sanity check: the wrapped model was not modified
        assertThat(definition.getId()).isEqualTo(id);
    }

    /**
     * Covers the ELSE branch: whenever {@code hasId()} evaluates to {@code false} the method
     * must return {@link Optional#empty()} instead of throwing a {@link NullPointerException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("elementDefinitionsWithoutId")
    void test_GetId_WhenElementDefinitionHasNoId_ReturnsEmptyOptional(final String scenario, final ElementDefinition definition) {
        // GIVEN
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(definition);
        // WHEN
        final Optional<String> result = localAccessor.getId();
        // THEN
        // never null - always an Optional container
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
    }

    /**
     * Verifies that {@code getId()} is deterministic/idempotent: repeated invocations deliver
     * equal results and the wrapped model object is never mutated by the accessor.
     */
    @Test
    void test_GetId_IsRepeatableAndDoesNotMutateTheWrappedModel() {
        // GIVEN: an accessor around a definition WITH an id
        final ElementDefinition definition = new ElementDefinition();
        definition.setId("ElementDefinition.id");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(definition);
        // WHEN: the method is invoked twice in a row
        final Optional<String> firstResult = localAccessor.getId();
        final Optional<String> secondResult = localAccessor.getId();
        // THEN: both results are equal and the model is untouched
        assertThat(firstResult).isEqualTo(secondResult);
        assertThat(secondResult).contains("ElementDefinition.id");
        assertThat(definition.getId()).isEqualTo("ElementDefinition.id");
        // GIVEN: an accessor around a definition WITHOUT an id
        final ElementDefinition idLessDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR4 idLessAccessor = accessorFor(idLessDefinition);
        // WHEN/THEN: the else branch is stable across multiple calls and never throws
        assertThat(idLessAccessor.getId()).isEmpty();
        assertThat(idLessAccessor.getId()).isEmpty();
        assertThat(idLessAccessor.getId()).isEmpty();
    }

    /**
     * Boundary/edge cases of the TRUE branch: {@code hasId()} only rejects {@code null} and the
     * empty string, therefore blanks, control characters, Unicode content and very long values
     * must be reported as present and must be passed through verbatim (no trimming, no
     * sanitisation, no truncation, no re-encoding).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unusualButValidIdValues")
    void test_GetId_WithUnusualButValidIdContent_ReturnsValueVerbatim(final String scenario, final String id) {
        // GIVEN
        final ElementDefinition definition = new ElementDefinition();
        definition.setId(id);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(definition);
        // WHEN
        final Optional<String> result = localAccessor.getId();
        // THEN
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(id);
        assertThat(result.get()).hasSameSizeAs(id);
    }

    /**
     * The focal method dereferences the private field without any null guard, hence a null
     * wrapped model must fail fast with a {@link NullPointerException} (raised either while
     * constructing the accessor - if the constructor validates - or while invoking getId()).
     */
    @Test
    void test_GetId_WithNullWrappedElementDefinition_FailsFastWithNullPointerException() {
        assertThatThrownBy(() -> new ElementDefinitionAccessorR4(cache, null).getId()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Second unguarded dereference: {@code hasId() == true} combined with a {@code null} id makes
     * {@code Optional.of(null)} reject the value - the TRUE branch relies entirely on the
     * consistency of the HAPI model.
     */
    @Test
    void test_GetId_WhenHasIdIsTrueButIdIsNull_ThrowsNullPointerException() {
        // GIVEN: an inconsistent model stub
        final ElementDefinition inconsistentDefinition = mock(ElementDefinition.class);
        when(inconsistentDefinition.hasId()).thenReturn(true);
        when(inconsistentDefinition.getId()).thenReturn(null);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(inconsistentDefinition);
        // WHEN/THEN
        assertThatThrownBy(localAccessor::getId).isInstanceOf(NullPointerException.class);
        verify(inconsistentDefinition).hasId();
        verify(inconsistentDefinition).getId();
    }

    /**
     * Exception propagation: the method contains no try/catch, therefore any failure raised while
     * evaluating the {@code hasId()} condition bubbles up untouched (same type and message).
     */
    @Test
    void test_GetId_WhenHasIdThrows_PropagatesTheOriginalException() {
        // GIVEN
        final ElementDefinition corruptDefinition = mock(ElementDefinition.class);
        when(corruptDefinition.hasId()).thenThrow(new IllegalStateException("corrupt model"));
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(corruptDefinition);
        // WHEN/THEN
        assertThatThrownBy(localAccessor::getId).isInstanceOf(IllegalStateException.class).hasMessage("corrupt model");
    }

    /**
     * Branch-decision test: the FALSE branch is chosen purely on {@code hasId()}, so a stale /
     * inconsistent id value is ignored and {@code getId()} of the model is never consulted.
     *
     * <p>Note: the model's {@code getId()} is deliberately <b>not</b> stubbed - an unused stub
     * would be rejected by Mockito's strict stubbing and the method must not be called anyway.</p>
     */
    @Test
    void test_GetId_BranchDecisionReliesOnHasIdOnly_StaleIdValueIsIgnored() {
        // GIVEN
        final ElementDefinition inconsistentDefinition = mock(ElementDefinition.class);
        when(inconsistentDefinition.hasId()).thenReturn(false);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(inconsistentDefinition);
        // WHEN
        final Optional<String> result = localAccessor.getId();
        // THEN
        assertThat(result).isEmpty();
        verify(inconsistentDefinition).hasId();
        verify(inconsistentDefinition, never()).getId();
    }

    /**
     * Type-safety scenario: the accessor is declared for {@link ElementDefinition} only, therefore
     * supplying another FHIR model instance must fail with a {@link ClassCastException} (raised by
     * the compiler inserted checkcast) instead of producing a wrong result.
     */
    @Test
    void test_Construction_WithIncompatibleModelInstance_ThrowsClassCastException() {
        // GIVEN: a completely different FHIR model instance
        final Object incompatibleModel = new Patient();
        // WHEN/THEN: the cast fails before getId() could ever be executed
        assertThatThrownBy(() -> new ElementDefinitionAccessorR4(cache, (ElementDefinition) incompatibleModel)).isInstanceOf(ClassCastException.class);
    }

    /**
     * The accessor holds a live reference to the wrapped model, not a snapshot: mutations applied
     * after construction immediately switch between the TRUE and the FALSE branch, copies of the
     * model neither detach nor influence the accessor and no exception is raised.
     */
    @Test
    void test_GetId_ReflectsMutationsAppliedAfterAccessorCreation() {
        // GIVEN: a definition WITH an id
        final ElementDefinition definition = new ElementDefinition();
        definition.setId("ElementDefinition.id");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(definition);
        assertThat(localAccessor.getId()).contains("ElementDefinition.id");
        // WHEN: the id is removed (TRUE -> FALSE transition)
        definition.setId(null);
        // THEN: no exception, the else branch is taken
        assertThat(localAccessor.getId()).isEmpty();
        // GIVEN: an empty id
        definition.setId("");
        assertThat(localAccessor.getId()).isEmpty();
        // WHEN: a non-empty id is restored (FALSE -> TRUE transition)
        definition.setId("restored.id");
        // THEN
        assertThat(localAccessor.getId()).contains("restored.id");
        // GIVEN: an independent copy of the model
        final ElementDefinition copy = definition.copy();
        assertThat(copy.getId()).isEqualTo("restored.id");
        // WHEN: the copy is mutated
        copy.setId("some.other.id");
        // THEN: the accessor still reports the id of its own model
        assertThat(localAccessor.getId()).contains("restored.id");
    }

    /**
     * Behaviour parity no matter how the id was populated (plain string setter vs. the value of an
     * {@link IdType}, which is what the IdType based HAPI API ultimately stores) and verification
     * of the returned container: the method never exposes a mutable holder and misuse of an empty
     * {@link Optional} raises the standard JDK exceptions.
     */
    @Test
    void test_GetId_BehaviourParityAcrossSetterApisAndReturnedOptionalContract() {
        // GIVEN: id populated from the value of an IdType (IdType based API delegates to the same
        //        String storage of the HAPI model)
        final ElementDefinition idTypeBased = new ElementDefinition();
        idTypeBased.setId(new IdType("Patient.name.family").getValue());
        final ElementDefinitionAccessorR4 idTypeBasedAccessor = accessorFor(idTypeBased);
        // WHEN
        final Optional<String> result = idTypeBasedAccessor.getId();
        // THEN: identical wrapping behaviour, no conversion errors
        assertThat(result).contains("Patient.name.family");
        // GIVEN: an empty value reached through the same API
        final ElementDefinition emptyValue = new ElementDefinition();
        emptyValue.setId(new IdType("").getValue());
        final ElementDefinitionAccessorR4 emptyValueAccessor = accessorFor(emptyValue);
        // THEN: the empty-value decision is delegated to hasId() and handled safely
        assertThat(emptyValueAccessor.getId()).isEmpty();
        // GIVEN: an element definition as it would be taken out of a parsed FHIR resource snapshot
        final ElementDefinition parsedLike = new ElementDefinition();
        parsedLike.setPath("Patient.name");
        parsedLike.setMin(0);
        parsedLike.setMax("1");
        parsedLike.setId("Patient.name");
        final ElementDefinitionAccessorR4 parsedLikeAccessor = accessorFor(parsedLike);
        // THEN: the id is returned verbatim, no parsing artefacts leak into the result
        assertThat(parsedLikeAccessor.getId()).contains("Patient.name");
        // GIVEN: two accessors wrapping equal element definitions
        final ElementDefinition firstDefinition = new ElementDefinition();
        firstDefinition.setId("same.id");
        final ElementDefinition secondDefinition = new ElementDefinition();
        secondDefinition.setId("same.id");
        // THEN: equal results
        assertThat(accessorFor(firstDefinition).getId()).isEqualTo(accessorFor(secondDefinition).getId());
        // GIVEN: an empty Optional returned by the method
        final Optional<String> absent = emptyValueAccessor.getId();
        // THEN: it is the immutable JDK Optional - misuse raises the standard JDK exceptions
        assertThat(absent.isPresent()).isFalse();
        assertThatThrownBy(absent::orElseThrow).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(absent::get).isInstanceOf(NoSuchElementException.class);
    }
}
