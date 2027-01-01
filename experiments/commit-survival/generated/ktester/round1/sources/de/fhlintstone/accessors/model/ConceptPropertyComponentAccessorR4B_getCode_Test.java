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
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.CodeType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptPropertyComponentAccessorR4B_getCode_Test {

    /**
     * Sample code value used within the wrapped {@link ConceptPropertyComponent}.
     */
    private static final String SAMPLE_CODE = "Lorem ipsum";

    /**
     * Dependency of the target class: the accessor cache / factory.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR object handed over to the target class.
     */
    @Mock
    private ConceptPropertyComponent property;

    /**
     * The test subject under test.
     */
    private ConceptPropertyComponentAccessorR4B accessor;

    /**
     * Fully qualified code-system reference used for the happy-path scenario.
     */
    private static final String FULLY_QUALIFIED_CODE = "http://terminology.hl7.org/CodeSystem/concept-property#display";

    @BeforeEach
    void setupBeforeEach() {
        // given: wire the mocked dependency and the wrapped object into the target class
        accessor = new ConceptPropertyComponentAccessorR4B(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        // release the reference to the test subject so nothing leaks between tests
        accessor = null;
    }

    // ---------------------------------------------------------------------------------------------
    private ConceptPropertyComponentAccessorR4B accessorWrapping(final ConceptPropertyComponent component) {
        return new ConceptPropertyComponentAccessorR4B(cache, component);
    }

    /**
     * Test data provider for {@link #test_GetCode_WhenCodeIsAbsentInAnyFlavour_ReturnsEmptyOptional(String, Consumer)}.
     */
    static Stream<Arguments> absentCodeVariants() {
        return Stream.of(Arguments.of("empty String set via setCode(\"\")", (Consumer<ConceptPropertyComponent>) component -> component.setCode("")), Arguments.of("explicit null set via setCode(null)", (Consumer<ConceptPropertyComponent>) component -> component.setCode(null)), Arguments.of("element attached but value-less via setCodeElement(new CodeType())", (Consumer<ConceptPropertyComponent>) component -> component.setCodeElement(new CodeType())));
    }

    @Test
    void test_GetCode_WithoutValue() {
        // given: the presence check reports absence -> false branch
        when(property.hasCode()).thenReturn(false);
        // when
        final Optional<String> code = accessor.getCode();
        // then
        assertThat(code).isEmpty();
        verify(property).hasCode();
        verify(property, never()).getCode();
        // the accessor must not touch its cache dependency while reading the code
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetCode_WithValue() {
        // given: the presence check reports a value -> true branch
        when(property.hasCode()).thenReturn(true);
        when(property.getCode()).thenReturn(SAMPLE_CODE);
        // when
        final Optional<String> code = accessor.getCode();
        // then
        assertThat(code).isPresent().contains(SAMPLE_CODE);
        verify(property).hasCode();
        verify(property).getCode();
    }

    @Test
    void test_GetCode_IsRepeatableAndConsistent() {
        // given
        when(property.hasCode()).thenReturn(true);
        when(property.getCode()).thenReturn(SAMPLE_CODE);
        // when
        final Optional<String> first = accessor.getCode();
        final Optional<String> second = accessor.getCode();
        // then
        assertThat(first).isEqualTo(second).contains(SAMPLE_CODE);
        verify(property, times(2)).hasCode();
        verify(property, times(2)).getCode();
    }

    /**
     * Happy path of the {@code if (this.property.hasCode())} branch: the backing
     * {@link ConceptPropertyComponent} was populated through the convenience setter
     * {@code setCode(String)} with a fully qualified code-system reference.
     */
    @Test
    void test_GetCode_WithPopulatedCode_ReturnsPresentOptionalCarryingTheSameString() {
        // given
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(FULLY_QUALIFIED_CODE);
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // when
        final Optional<String> code = subject.getCode();
        // then
        assertThat(code).isPresent();
        assertThat(code.get()).isEqualTo(FULLY_QUALIFIED_CODE);
        assertThat(code).contains(FULLY_QUALIFIED_CODE);
        // the wrapped FHIR object stays untouched
        assertThat(component.hasCode()).isTrue();
        assertThat(component.getCode()).isEqualTo(FULLY_QUALIFIED_CODE);
    }

    /**
     * Same true branch, but the value is assigned through the element setter
     * {@code setCodeElement(CodeType)}. The accessor must unwrap the primitive value
     * and must not expose the wrapper object.
     */
    @Test
    void test_GetCode_WithCodeAssignedViaCodeTypeElement_ReturnsPrimitiveValueOnly() {
        // given
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        final CodeType codeType = new CodeType();
        codeType.setValue("simple-code");
        component.setCodeElement(codeType);
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // when
        final Optional<String> code = subject.getCode();
        // then
        assertThat(code).isPresent().contains("simple-code");
        // the element wrapper is still owned by the FHIR object (no side effect)
        assertThat(component.getCodeElement()).isSameAs(codeType);
    }

    /**
     * Boundary of the presence check: the code consists of non-empty content surrounded by
     * whitespace, hence {@code hasCode()} is {@code true}. The accessor performs no trimming
     * or normalization whatsoever.
     */
    @Test
    void test_GetCode_WithSurroundingWhitespace_DoesNotNormalizeTheValue() {
        // given
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(" spaced code ");
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // when
        final Optional<String> code = subject.getCode();
        // then
        assertThat(code).isPresent().contains(" spaced code ");
        assertThat(code.get()).isNotEqualTo("spaced code");
    }

    /**
     * The true branch is exercised with a variety of legal code values; each value must be
     * returned verbatim.
     */
    @ParameterizedTest(name = "code = \"{0}\"")
    @ValueSource(strings = { "a", "display", "http://terminology.hl7.org/CodeSystem/concept-property#display", " spaced code ", "code-with-dashes_and_underscores.123" })
    void test_GetCode_ForVariousCodeValues_ReturnsExactlyTheGivenString(final String codeValue) {
        // given
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(codeValue);
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // when
        final Optional<String> code = subject.getCode();
        // then
        assertThat(code).isPresent().contains(codeValue);
    }

    /**
     * Idempotency / no-side-effect test for the true branch: repeated invocations always take
     * the true branch and return equal results without mutating the wrapped FHIR object.
     */
    @Test
    void test_GetCode_RepeatedCalls_AreEqualAndLeaveTheWrappedObjectUnchanged() {
        // given
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(SAMPLE_CODE);
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // when
        final Optional<String> first = subject.getCode();
        final Optional<String> second = subject.getCode();
        final Optional<String> third = subject.getCode();
        // then
        assertThat(first).isPresent().contains(SAMPLE_CODE);
        assertThat(second).isEqualTo(first).contains(SAMPLE_CODE);
        assertThat(third).isEqualTo(first);
        assertThat(first.equals(second)).isTrue();
        // the source object has not been modified by the read operation
        assertThat(component.hasCode()).isTrue();
        assertThat(component.getCode()).isEqualTo(SAMPLE_CODE);
    }

    /**
     * False branch of the presence check: a freshly created, completely untouched
     * {@link ConceptPropertyComponent} (no id, no extension, no code, no value).
     */
    @Test
    void test_GetCode_OnUntouchedComponent_ReturnsEmptyOptional() {
        // given
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // when
        final Optional<String> code = subject.getCode();
        // then: no exception, but an empty Optional
        assertThat(code).isEmpty();
        assertThat(code.isPresent()).isFalse();
        assertThat(code.orElse(null)).isNull();
        assertThatThrownBy(code::get).isInstanceOf(NoSuchElementException.class);
        // the accessor did not lazily create any element
        assertThat(component.hasCode()).isFalse();
        assertThat(component.getCodeElement()).isNull();
    }

    /**
     * All flavours of "absence" must lead to {@link Optional#empty()}:
     * <ul>
     *   <li>empty String value,</li>
     *   <li>explicit {@code null} assignment,</li>
     *   <li>attached but value-less {@link CodeType} element.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("absentCodeVariants")
    void test_GetCode_WhenCodeIsAbsentInAnyFlavour_ReturnsEmptyOptional(final String scenario, final Consumer<ConceptPropertyComponent> codeApplier) {
        // given
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        codeApplier.accept(component);
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // precondition: the semantic presence check must be false for every variant
        assertThat(component.hasCode()).as("scenario '%s'", scenario).isFalse();
        // when
        final Optional<String> code = subject.getCode();
        // then
        assertThat(code).as("scenario '%s'", scenario).isEmpty();
        assertThatThrownBy(code::get).as("scenario '%s'", scenario).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Idempotency / no-side-effect test for the false branch: repeated invocations consistently
     * return equal empty Optionals and leave the wrapped FHIR object untouched.
     */
    @Test
    void test_GetCode_RepeatedCallsOnAbsentCode_AlwaysReturnEqualEmptyOptionals() {
        // given: a component whose code element holds an empty value
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode("");
        final ConceptPropertyComponentAccessorR4B subject = accessorWrapping(component);
        // when
        final Optional<String> first = subject.getCode();
        final Optional<String> second = subject.getCode();
        final Optional<String> third = subject.getCode();
        // then
        assertThat(first).isEmpty();
        assertThat(second).isEqualTo(Optional.empty());
        assertThat(third).isEqualTo(first);
        assertThat(first.equals(second)).isTrue();
        // the read operation must not mutate the wrapped object
        assertThat(component.hasCode()).isFalse();
        assertThat(component.getCode()).isEmpty();
    }
}
