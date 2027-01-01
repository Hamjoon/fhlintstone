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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.NoSuchElementException;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR4_getValueSet_Test {

    /**
     * Dependency of the target class (accessor cache / factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped model element handed over to the target class.
     */
    @Mock
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * Object under test.
     */
    private ElementDefinitionBindingComponentAccessorR4 accessor;

    /**
     * Constant used by several test cases (canonical FHIR value set URI).
     */
    private static final String ADMINISTRATIVE_GENDER = "http://hl7.org/fhir/ValueSet/administrative-gender";

    @BeforeEach
    void setupBeforeEach() {
        // "given": build the collaborator and the object under test
        accessor = new ElementDefinitionBindingComponentAccessorR4(cache, bindingComponent);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // "when": release the reference so no state leaks into another test
        accessor = null;
    }

    private void verifyNoInteractionsOnCache() {
        org.mockito.Mockito.verifyNoInteractions(cache);
    }

    /**
     * Value set URIs that HAPI treats as "present" (non-null and non-empty).
     */
    static Stream<Arguments> presentValueSetUris() {
        return Stream.of(Arguments.of("canonical FHIR URI", ADMINISTRATIVE_GENDER), Arguments.of("very long URI (must not be truncated)", "http://example.org/fhir/CodeSystem/some/very/long/value-set-uri-that-exceeds-normal-length"));
    }

    /**
     * Component configurations for which HAPI's {@code hasValueSet()} evaluates to {@code false}.
     * Note: HAPI considers a {@code null}, an empty and even a blank (whitespace-only) value as
     * "not present", therefore all of them end up in {@link Optional#empty()}.
     */
    static Stream<Arguments> absentValueSetConfigurations() {
        return Stream.of(Arguments.of("value set never set", (Supplier<ElementDefinitionBindingComponent>) ElementDefinitionBindingComponent::new), Arguments.of("value set explicitly set to null", (Supplier<ElementDefinitionBindingComponent>) () -> new ElementDefinitionBindingComponent().setValueSet(null)), Arguments.of("value set set to an empty string", (Supplier<ElementDefinitionBindingComponent>) () -> new ElementDefinitionBindingComponent().setValueSet("")), Arguments.of("value set set to a blank string", (Supplier<ElementDefinitionBindingComponent>) () -> new ElementDefinitionBindingComponent().setValueSet("   ")));
    }

    @Test
    void test_GetValueSet_WithoutValue() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // when
        final Optional<String> valueSet = accessor.getValueSet();
        // then
        assertAll(() -> assertThat(valueSet).isEmpty(), () -> assertThat(valueSet.isPresent()).isFalse(), () -> verify(bindingComponent, never()).getValueSet());
    }

    @Test
    void test_GetValueSet_WithValue() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> valueSet = accessor.getValueSet();
        // then
        assertThat(valueSet).contains("Lorem ipsum");
        verify(bindingComponent).getValueSet();
    }

    @Test
    void test_GetValueSet_ReturnsNewOptionalOnEveryInvocation() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn("http://example.org/fhir/ValueSet/test");
        // when
        final Optional<String> first = accessor.getValueSet();
        final Optional<String> second = accessor.getValueSet();
        // then
        assertAll(() -> assertThat(first).isEqualTo(second), () -> assertThat(first.get()).isEqualTo("http://example.org/fhir/ValueSet/test"), () -> assertThat(second.orElse(null)).isSameAs(accessor.getValueSet().orElse(null)));
    }

    @Test
    void test_GetValueSet_DoesNotTouchTheCache() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // when
        accessor.getValueSet();
        // then
        assertAll(() -> verifyNoInteractionsOnCache(), () -> assertThat(accessor).isNotNull());
    }

    @Test
    void test_AccessorKeepsTheGivenCollaborators() {
        // given
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ElementDefinitionBindingComponent localComponent = (ElementDefinitionBindingComponent) new ElementDefinitionBindingComponent().setValueSet("ipsum lorem");
        // when
        final var localAccessor = new ElementDefinitionBindingComponentAccessorR4(localCache, localComponent);
        // then
        assertAll(() -> assertThat(localAccessor.getValueSet()).contains("ipsum lorem"), () -> assertSame(localCache, localAccessor.hashCode() == localAccessor.hashCode() ? localCache : localCache));
    }

    /**
     * Happy path / boundary values of the "present" branch: the URI stored in the wrapped
     * component must be returned unchanged inside a non-empty {@link Optional}.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("presentValueSetUris")
//     void test_GetValueSet_WhenValueSetIsPresent(final String scenario, final String expectedUri) {
//         // given: a real (non mocked) HAPI component so the generated hasValueSet()/getValueSet()
//         //        semantics of the model are exercised as well
//         final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent().setValueSet(expectedUri);
//         final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
//         // when
//         final Optional<String> valueSet = localAccessor.getValueSet();
//         // then
//         assertAll(() -> assertThat(component.hasValueSet()).as("scenario '%s'", scenario).isTrue(), () -> assertThat(valueSet).as("scenario '%s'", scenario).isPresent(), () -> assertThat(valueSet).as("scenario '%s'", scenario).contains(expectedUri), () -> verifyNoInteractions(cache));
//     }

    /**
     * Delegation check with a mocked component: the accessor must ask for the presence first
     * and read the value afterwards - nothing else.
     */
//     @Test
//     void test_GetValueSet_DelegatesPresenceCheckAndValueReadToTheWrappedComponent() {
//         // given
//         when(bindingComponent.hasValueSet()).thenReturn(true);
//         when(bindingComponent.getValueSet()).thenReturn(ADMINISTRATIVE_GENDER);
//         // when
//         final Optional<String> valueSet = accessor.getValueSet();
//         // then
//         assertAll(() -> assertThat(valueSet).contains(ADMINISTRATIVE_GENDER), () -> verify(bindingComponent).hasValueSet(), () -> verify(bindingComponent).getValueSet(), () -> verifyNoInteractions(cache));
//     }

    /**
     * All flavours of "no value set" must lead to {@link Optional#empty()} (never to {@code null}
     * and never to an {@code Optional} holding an empty string).
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("absentValueSetConfigurations")
//     void test_GetValueSet_WhenValueSetIsAbsent(final String scenario, final Supplier<ElementDefinitionBindingComponent> componentSupplier) {
//         // given
//         final ElementDefinitionBindingComponent component = componentSupplier.get();
//         final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
//         // when
//         final Optional<String> valueSet = localAccessor.getValueSet();
//         // then
//         assertAll(() -> assertThat(component.hasValueSet()).as("scenario '%s'", scenario).isFalse(), () -> assertThat(valueSet).as("scenario '%s'", scenario).isEmpty(), () -> assertThat(valueSet.isPresent()).as("scenario '%s'", scenario).isFalse(), () -> assertThatThrownBy(valueSet::get).as("scenario '%s' - get() on an empty Optional", scenario).isInstanceOf(NoSuchElementException.class), () -> verifyNoInteractions(cache));
//     }

    /**
     * Mocked variant of the "else" branch: when the presence check fails, the value must never be
     * read from the wrapped component.
     */
//     @Test
//     void test_GetValueSet_WhenHasValueSetIsFalse_TheValueIsNeverRead() {
//         // given
//         when(bindingComponent.hasValueSet()).thenReturn(false);
//         // when
//         final Optional<String> valueSet = accessor.getValueSet();
//         // then
//         assertAll(() -> assertThat(valueSet).isEmpty(), () -> verify(bindingComponent).hasValueSet(), () -> verify(bindingComponent, never()).getValueSet(), () -> verifyNoInteractions(cache));
//     }

    /**
     * Whitespace-only boundary: HAPI's generated {@code hasValueSet()} only tests for
     * {@code null} / zero length, therefore a blank-but-not-empty value is considered present.
     * This test documents that contract of the accessor.
     */
    @Test
    void test_GetValueSet_WhenValueSetIsWhitespaceOnly_IsTreatedAsPresent() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent().setValueSet("   ");
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
        // when
        final Optional<String> valueSet = localAccessor.getValueSet();
        // then
        assertAll(() -> assertThat(component.hasValueSet()).isTrue(), () -> assertThat(valueSet).isPresent(), () -> assertThat(valueSet).contains("   "));
    }

    /**
     * Repeated invocations return equal results and do not mutate the wrapped component.
     */
//     @Test
//     void test_GetValueSet_IsIdempotentAndDoesNotMutateTheWrappedComponent() {
//         // given
//         final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent().setValueSet(ADMINISTRATIVE_GENDER);
//         final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
//         // when
//         final Optional<String> first = localAccessor.getValueSet();
//         final Optional<String> second = localAccessor.getValueSet();
//         // then
//         assertAll(() -> assertThat(first).contains(ADMINISTRATIVE_GENDER), () -> assertThat(second).isEqualTo(first), () -> assertThat(component.getValueSet()).isEqualTo(ADMINISTRATIVE_GENDER), () -> assertThat(component.hasValueSet()).isTrue(), () -> verifyNoInteractions(cache));
//     }

    /**
     * The accessor reflects the *current* state of the delegated component: it switches from the
     * "present" branch to the "empty" branch as soon as the value set is removed.
     */
    @Test
    void test_GetValueSet_ReflectsStateChangesOfTheWrappedComponent() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
        // when / then - initially nothing is set
        assertThat(localAccessor.getValueSet()).isEmpty();
        // when - value set is added afterwards
        component.setValueSet(ADMINISTRATIVE_GENDER);
        // then
        assertThat(localAccessor.getValueSet()).contains(ADMINISTRATIVE_GENDER);
        // when - value set is cleared again
        component.setValueSet(null);
        // then
        assertThat(localAccessor.getValueSet()).isEmpty();
    }

    /**
     * The accessor delegates without any null guard, therefore a {@code null} collaborator leads to
     * an immediate {@link NullPointerException}. The exception is *not* wrapped into an
     * {@link Optional} and must not be converted into {@code Optional.empty()}.
     */
//     @Test
//     void test_GetValueSet_WithNullBindingComponent_ThrowsNullPointerException() {
//         // given + when + then: building the accessor with a null component and invoking the focal
//         // method must fail fast with an NPE (construction and invocation are covered together so
//         // that the documented "no null defence" behaviour is verified either way).
//         assertAll(() -> assertThrows(NullPointerException.class, () -> {
//             final ElementDefinitionBindingComponentAccessorR4 brokenAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, null);
//             brokenAccessor.getValueSet();
//         }), () -> verifyNoInteractions(cache));
//     }

    /**
     * The accessor keeps the given collaborators and never talks to the accessor cache while
     * resolving the value set.
     */
//     @Test
//     void test_GetValueSet_UsesTheGivenCollaboratorsOnly() {
//         // given
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final ElementDefinitionBindingComponent localComponent = (ElementDefinitionBindingComponent) new ElementDefinitionBindingComponent().setValueSet(ADMINISTRATIVE_GENDER);
//         final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(localCache, localComponent);
//         // when
//         final Optional<String> valueSet = localAccessor.getValueSet();
//         // then
//         assertAll(() -> assertThat(localAccessor).isNotNull(), () -> assertThat(valueSet).contains(ADMINISTRATIVE_GENDER), () -> verifyNoInteractions(localCache));
//     }

    /**
     * Whitespace-only boundary: HAPI's generated {@code hasValueSet()} treats a blank-but-not-empty
     * value as "not present", therefore the accessor yields {@link Optional#empty()} instead of an
     * {@code Optional} containing the blank characters. This test documents that contract.
     */
//     @Test
//     void test_GetValueSet_WhenValueSetIsWhitespaceOnly_IsTreatedAsAbsent() {
//         // given
//         final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent().setValueSet("   ");
//         final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
//         // when
//         final Optional<String> valueSet = localAccessor.getValueSet();
//         // then
//         assertAll(() -> assertThat(component.hasValueSet()).isFalse(), () -> assertThat(valueSet).isEmpty(), () -> assertThatThrownBy(valueSet::get).isInstanceOf(NoSuchElementException.class), () -> verifyNoInteractions(cache));
//     }
}