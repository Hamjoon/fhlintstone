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
 * See the License ElementTypeRefComponentAccessorR4_getCode_Testspecific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import org.hl7.fhir.r4.model.CanonicalType;

@ExtendWith(MockitoExtension.class)
class ElementTypeRefComponentAccessorR4_getCode_Test {

    /**
     * Mocked dependency (accessor cache / accessor factory).
     */
    private IAccessorCache cache;

    /**
     * Mocked wrapped object of the accessor under test.
     */
    private TypeRefComponent typeRefComponent;

    /**
     * The accessor instance which is being tested.
     */
    private ElementTypeRefComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: the dependencies of the accessor under test
        this.cache = mock(IAccessorCache.class);
        this.typeRefComponent = mock(TypeRefComponent.class);
        this.accessor = new ElementTypeRefComponentAccessorR4(this.cache, this.typeRefComponent);
        assertThat(this.accessor).isNotNull();
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.typeRefComponent = null;
        this.cache = null;
    }

    /**
     * Builds a fresh accessor around the given (real or mocked) FHIR model object. The accessors
     * created in {@code setupBeforeEach} are not reused because most scenarios need a dedicated
     * delegate instance.
     *
     * @param component the wrapped {@link TypeRefComponent}, may be {@code null} for negative tests
     * @return a new accessor instance sharing the mocked cache
     */
    private ElementTypeRefComponentAccessorR4 accessorOf(final TypeRefComponent component) {
        return new ElementTypeRefComponentAccessorR4(this.cache, component);
    }

    /**
     * Small helper to build long strings without relying on {@code String.repeat(..)}.
     */
    private static String repeat(final char character, final int count) {
        final StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Scenario data for the happy path: various code values that make {@code hasCode()} return
     * {@code true}.
     */
    static Stream<Arguments> presentCodeValues() {
        return // canonical URL of a resource type
        Stream.// canonical URL of a resource type
        of(// short, plain code without any URL structure
        Arguments.of("http://hl7.org/fhir/resource-types#Patient"), // raw content with blanks and special characters - must stay untouched
        Arguments.of("boolean"), // another canonical URL (used for the idempotency check below)
        Arguments.of("  mixed:Case_With-Special.Chars/1#2  "), Arguments.of("http://hl7.org/fhir/resource-types#Observation"));
    }

    /**
     * Scenario data for the {@code else}-branch: nothing that makes {@code hasCode()} true.
     */
    static Stream<Arguments> absentCodeComponents() {
        return // HAPI treats an empty string as an absent element
        Stream.// HAPI treats an empty string as an absent element
        of(// HAPI treats an empty string as an absent element
        Arguments.of("freshly created TypeRefComponent without any child", new TypeRefComponent()), // HAPI treats an empty string as an absent element
        Arguments.of("code explicitly set to null", new TypeRefComponent().setCode((String) null)), // other children are populated, but the 'code' child is not
        Arguments.of("code set to an empty string", new TypeRefComponent().setCode("")), Arguments.of("only targetProfile populated", new TypeRefComponent().setTargetProfile(Collections.singletonList(new CanonicalType("http://hl7.org/fhir/StructureDefinition/patient"))).setCode((String) null)));
    }

    /**
     * Boundary values which are legal for {@code hasCode()} and must be returned byte-for-byte.
     */
    static Stream<Arguments> boundaryCodeValues() {
        return // HAPI only treats null and "" as absent - not whitespace
        Stream.// HAPI only treats null and "" as absent - not whitespace
        of(// malformed URI characters - no URI/URL validation is performed
        Arguments.of("whitespace only", "   "), // control characters, non-Latin scripts and surrogate pairs
        Arguments.of("malformed URI characters", "#?%<>\\\""), // very large value - no length limit, no truncation
        Arguments.of("unicode and control characters", "\n\t\u00E4\u4E2D\uD83D\uDE00"), // textual representation of null is a normal code, not absence
        Arguments.of("very long value (10000 characters)", repeat('a', 10000)), Arguments.of("literal 'null' sentinel", "null"));
    }

    @Test
    void test_GetCode_WithoutValue() {
        // given
        when(typeRefComponent.hasCode()).thenReturn(false);
        // when
        final Optional<String> code = accessor.getCode();
        // then
        assertThat(code).isEmpty();
    }

    @Test
    void test_GetCode_WithValue() {
        // given
        when(typeRefComponent.hasCode()).thenReturn(true);
        when(typeRefComponent.getCode()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> code = accessor.getCode();
        // then
        assertThat(code).contains("Lorem ipsum");
    }

    /**
     * Happy path: the wrapped {@link TypeRefComponent} carries a populated {@code code} child, hence
     * {@code hasCode()} is {@code true} and the {@code if}-branch must return a present Optional
     * wrapping the exact code string.
     */
    @ParameterizedTest(name = "[{index}] code = \"{0}\"")
    @MethodSource("presentCodeValues")
    void test_GetCode_CodeElementPresent_ReturnsPresentOptional(final String code) {
        // given: a real FHIR model object whose 'code' child is populated
        final TypeRefComponent component = new TypeRefComponent().setCode(code);
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(code);
    }

    /**
     * Idempotency: repeated invocations always take the {@code hasCode() == true} branch and yield
     * the same contained value - the method has no caching and no side effects.
     */
    @Test
    void test_GetCode_RepeatedInvocations_AlwaysReturnTheSameValue() {
        // given
        final TypeRefComponent component = new TypeRefComponent().setCode("http://hl7.org/fhir/resource-types#Observation");
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> first = localAccessor.getCode();
        final Optional<String> second = localAccessor.getCode();
        final Optional<String> third = localAccessor.getCode();
        // then
        assertThat(first).contains("http://hl7.org/fhir/resource-types#Observation");
        assertThat(second).isEqualTo(first);
        assertThat(third).isEqualTo(first);
    }

    /**
     * Else-branch coverage: whenever {@code hasCode()} is {@code false} an empty Optional (never
     * {@code null}) has to be returned.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentCodeComponents")
    void test_GetCode_CodeElementAbsent_ReturnsEmptyOptional(final String scenario, final TypeRefComponent component) {
        // given
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
        assertThat(result).isEqualTo(Optional.empty());
    }

    /**
     * The accessor must not read the value when the presence probe already told that the element is
     * absent.
     */
    @Test
    void test_GetCode_AbsentCode_DoesNotReadTheValue() {
        // given
        final TypeRefComponent component = mock(TypeRefComponent.class);
        when(component.hasCode()).thenReturn(false);
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isEmpty();
        verify(component, never()).getCode();
    }

    /**
     * Contract verification: {@code getCode()} never returns {@code null} - neither for a populated
     * nor for an unpopulated component - so callers can safely chain {@code map}/{@code orElse}.
     */
    @Test
    void test_GetCode_NeverReturnsNull_ForPopulatedAndUnpopulatedComponents() {
        // given
        final ElementTypeRefComponentAccessorR4 populated = accessorOf(new TypeRefComponent().setCode("http://hl7.org/fhir/resource-types#Encounter"));
        final ElementTypeRefComponentAccessorR4 unpopulated = accessorOf(new TypeRefComponent());
        // when
        final Optional<String> populatedResult = populated.getCode();
        final Optional<String> unpopulatedResult = unpopulated.getCode();
        // then
        assertThat(populatedResult).isNotNull().isPresent();
        assertThat(unpopulatedResult).isNotNull().isEmpty();
        // chaining works for both cases
        assertThat(populatedResult.map(String::trim)).isNotEmpty();
        assertThat(unpopulatedResult.map(String::trim)).isEmpty();
        assertThat(unpopulatedResult.orElse("fallback")).isEqualTo("fallback");
    }

    /**
     * Read-only behaviour: {@code getCode()} is a pure query and does not mutate the underlying FHIR
     * model object held by the accessor.
     */
    @Test
    void test_GetCode_DoesNotMutateTheUnderlyingModel() {
        // given
        final TypeRefComponent component = new TypeRefComponent().setCode("http://hl7.org/fhir/resource-types#Encounter");
        final String codeBefore = component.getCode();
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).contains("http://hl7.org/fhir/resource-types#Encounter");
        assertThat(component.getCode()).isEqualTo(codeBefore);
        // the presence probe is still stable afterwards
        assertThat(component.hasCode()).isTrue();
        // no other child element has been touched
        assertThat(component.getTargetProfile()).isNull();
    }

    /**
     * Delegation check: exactly one presence probe ({@code hasCode()}) and - only if present -
     * exactly one value extraction ({@code getCode()}).
     */
    @Test
    void test_GetCode_DelegatesExactlyOnceToTheWrappedComponent() {
        // given
        final TypeRefComponent component = mock(TypeRefComponent.class);
        when(component.hasCode()).thenReturn(true);
        when(component.getCode()).thenReturn("boolean");
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).contains("boolean");
        verify(component, times(1)).hasCode();
        verify(component, times(1)).getCode();
    }

    /**
     * Fail-fast on a de-initialised accessor: a missing delegate must never lead to a misleading
     * (present) Optional. Depending on the constructor implementation the failure surfaces either
     * during construction or during the very first dereference inside {@code getCode()}.
     */
    @Test
    void test_GetCode_NullDelegate_FailsFastWithNullPointer() {
        // given: an accessor that was not properly initialised (null delegate)
        ElementTypeRefComponentAccessorR4 brokenAccessor = null;
        RuntimeException constructionFailure = null;
        try {
            brokenAccessor = accessorOf(null);
        } catch (final RuntimeException ex) {
            constructionFailure = ex;
        }
        // when / then
        if (constructionFailure != null) {
            // the constructor refuses the broken state right away
            assertThat(constructionFailure).isInstanceOf(NullPointerException.class);
        } else {
            // otherwise the first dereference inside getCode() blows up - no Optional is returned
            assertThatThrownBy(brokenAccessor::getCode).isInstanceOf(NullPointerException.class);
        }
    }

    /**
     * Runtime failures raised while probing the model are propagated instead of being masked.
     */
    @Test
    void test_GetCode_HasCodeThrowsIllegalStateException_PropagatesUnchanged() {
        // given
        final TypeRefComponent corrupted = mock(TypeRefComponent.class);
        when(corrupted.hasCode()).thenThrow(new IllegalStateException("corrupted FHIR model"));
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(corrupted);
        // when / then
        assertThatThrownBy(localAccessor::getCode).isInstanceOf(IllegalStateException.class).hasMessage("corrupted FHIR model");
        verify(corrupted, never()).getCode();
    }

    /**
     * A {@code NullPointerException} originating inside {@code hasCode()} surfaces to the caller.
     */
    @Test
    void test_GetCode_HasCodeThrowsNullPointer_PropagatesUnchanged() {
        // given
        final TypeRefComponent corrupted = mock(TypeRefComponent.class);
        when(corrupted.hasCode()).thenThrow(new NullPointerException());
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(corrupted);
        // when / then
        assertThatThrownBy(localAccessor::getCode).isInstanceOf(NullPointerException.class);
    }

    /**
     * Documents the unguarded {@code Optional.of()} call: a delegate reporting {@code hasCode() ==
     * true} but returning {@code null} makes the accessor blow up instead of returning an empty
     * Optional (deliberate difference to {@code Optional.ofNullable()}).
     */
    @Test
    void test_GetCode_HasCodeTrueButNullValue_ThrowsNullPointerFromOptionalOf() {
        // given: a model object whose inherited hasCode() stays true while getCode() is overridden
        final TypeRefComponent lyingComponent = new TypeRefComponent() {

            @Override
            public String getCode() {
                return null;
            }
        };
        lyingComponent.setCode("http://hl7.org/fhir/resource-types#Observation");
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(lyingComponent);
        // when / then
        assertThatThrownBy(localAccessor::getCode).isInstanceOf(NullPointerException.class);
    }

    /**
     * Same contract violation reproduced with a stubbed delegate.
     */
    @Test
    void test_GetCode_MockHasCodeTrueAndNullCode_ThrowsNullPointer() {
        // given
        final TypeRefComponent component = mock(TypeRefComponent.class);
        when(component.hasCode()).thenReturn(true);
        when(component.getCode()).thenReturn(null);
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when / then: Optional.of(null) throws, isPresent() is never evaluated
        assertThatThrownBy(localAccessor::getCode).isInstanceOf(NullPointerException.class);
    }

    /**
     * Exceptions raised inside the then-branch (value extraction) are propagated verbatim.
     */
    @Test
    void test_GetCode_GetCodeThrowsIllegalStateException_PropagatesUnchanged() {
        // given
        final TypeRefComponent component = mock(TypeRefComponent.class);
        when(component.hasCode()).thenReturn(true);
        when(component.getCode()).thenThrow(new IllegalStateException("read failed"));
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when / then
        assertThatThrownBy(localAccessor::getCode).isInstanceOf(IllegalStateException.class).hasMessage("read failed");
    }

    /**
     * The accessor is a plain getter: it neither trims, escapes, normalises, validates nor limits
     * the returned value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryCodeValues")
    void test_GetCode_BoundaryValues_AreReturnedVerbatim(final String scenario, final String code) {
        // given
        final TypeRefComponent component = new TypeRefComponent().setCode(code);
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(code);
        // no defensive copy / transformation
        assertThat(result.get()).isSameAs(code);
    }

    /**
     * Live-view test: {@code hasCode()} is re-evaluated on every call, so adding, clearing and
     * re-setting the code switches between the if- and the else-branch without any caching.
     */
    @Test
    void test_GetCode_LiveView_ReflectsMutationsBetweenInvocations() {
        // given
        final TypeRefComponent component = new TypeRefComponent();
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when / then: adding a code switches to the 'if' branch
        component.setCode("http://hl7.org/fhir/resource-types#Patient");
        assertThat(localAccessor.getCode()).contains("http://hl7.org/fhir/resource-types#Patient");
        // clearing the code switches back to the 'else' branch
        component.setCode((String) null);
        assertThat(localAccessor.getCode()).isEmpty();
        // setting a new value switches to the 'if' branch again
        component.setCode("boolean");
        assertThat(localAccessor.getCode()).contains("boolean");
    }

    /**
     * Element-level removal: clearing the whole {@code code} element (instead of only its value)
     * behaves like the null-value path and takes the else-branch without raising a NPE.
     */
    @Test
    void test_GetCode_CodeElementRemovedAgain_ReturnsEmptyOptional() {
        // given
        final TypeRefComponent component = new TypeRefComponent().setCode("http://hl7.org/fhir/resource-types#Encounter");
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        assertThat(localAccessor.getCode()).isPresent();
        // when: the code element is removed from the wrapped model object
        component.setCode((String) null);
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    /**
     * Copy isolation: mutations applied to a detached copy of the component must not influence the
     * accessor result, while mutations on the wrapped instance are immediately visible.
     */
    @Test
    void test_GetCode_MutationsOnADetachedCopyAreInvisible() {
        // given
        final TypeRefComponent original = new TypeRefComponent().setCode("http://hl7.org/fhir/resource-types#Patient");
        final TypeRefComponent copy = original.copy();
        copy.setCode("http://hl7.org/fhir/resource-types#Observation");
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(original);
        // then: the detached copy has no influence
        assertThat(localAccessor.getCode()).contains("http://hl7.org/fhir/resource-types#Patient");
        // when: the wrapped instance itself is mutated
        original.setCode("boolean");
        // then: the change becomes immediately visible
        assertThat(localAccessor.getCode()).contains("boolean");
    }

    /**
     * Discriminator test: a complex-type reference populated only through {@code expression} /
     * {@code profile} must still take the else-branch, confirming that {@code getCode()} looks
     * exclusively at the {@code code} child.
     */
    @Test
    void test_GetCode_ComplexTypeRepresentedByExpressionOnly_ReturnsEmptyOptional() {
        // given
        final TypeRefComponent component = new TypeRefComponent();
        component.setTargetProfile(Collections.singletonList(new CanonicalType("http://hl7.org/fhir/StructureDefinition/questionnaire-itemcontrol")));
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Combined-population test: with both the code and additional children (expression, extensions)
     * present, the then-branch is taken and the exact code string is returned without interference.
     */
    @Test
    void test_GetCode_CodeTogetherWithOtherChildren_ReturnsExactCode() {
        // given
        final TypeRefComponent component = new TypeRefComponent();
        component.setTargetProfile(Collections.singletonList(new CanonicalType("http://hl7.org/fhir/StructureDefinition/questionnaire-itemcontrol")));
        component.addExtension(new Extension("http://hl7.org/fhir/StructureDefinition/originalText").setValue(new StringType("opt")));
        component.setCode("http://hl7.org/fhir/resource-types#Questionnaire");
        final ElementTypeRefComponentAccessorR4 localAccessor = accessorOf(component);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("http://hl7.org/fhir/resource-types#Questionnaire");
    }
}
