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
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.Extension;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptReferenceComponentAccessorR4B_getDisplay_Test {

    /**
     * Display value used by the wrapped component in the "given" phase.
     */
    private static final String DISPLAY_VALUE = "Lorem ipsum";

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped object of the target class.
     */
    @Mock
    private ConceptReferenceComponent component;

    /**
     * The object under test.
     */
    private ConceptReferenceComponentAccessorR4B accessor;

    @Nested
    @DisplayName("Branch coverage with a mocked ConceptReferenceComponent")
    class MockedComponentScenarios {

        @Test
        @DisplayName("getDisplay() returns an empty Optional if the wrapped component has no display.")
        void test_GetDisplay_WithoutValue() {
            // given
            when(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component.hasDisplay()).thenReturn(false);
            // when
            final Optional<String> display = ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.accessor.getDisplay();
            // then
            assertThat(display).isNotNull().isEmpty();
            verify(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component).hasDisplay();
            verify(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component, never()).getDisplay();
        }

        @Test
        @DisplayName("getDisplay() returns the display of the wrapped component if present.")
        void test_GetDisplay_WithValue() {
            // given
            when(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component.hasDisplay()).thenReturn(true);
            when(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component.getDisplay()).thenReturn(DISPLAY_VALUE);
            // when
            final Optional<String> display = ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.accessor.getDisplay();
            // then
            assertThat(display).isPresent();
            assertThat(display).get().isEqualTo(DISPLAY_VALUE);
            verify(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component).hasDisplay();
            verify(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component).getDisplay();
        }

        @Test
        @DisplayName("getDisplay() returns an Optional containing an empty string if the display is empty but set.")
        void test_GetDisplay_WithEmptyString() {
            // given
            when(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component.hasDisplay()).thenReturn(true);
            when(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component.getDisplay()).thenReturn("");
            // when
            final Optional<String> display = ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.accessor.getDisplay();
            // then
            assertThat(display).contains("");
        }

        @Test
        @DisplayName("getDisplay() falls back to an empty Optional if the wrapped component reports no display later on.")
        void test_GetDisplay_StateChangeIsReflected() {
            // given
            when(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component.hasDisplay()).thenReturn(true).thenReturn(false);
            when(ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.component.getDisplay()).thenReturn(DISPLAY_VALUE);
            // when
            final Optional<String> before = ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.accessor.getDisplay();
            final Optional<String> after = ConceptReferenceComponentAccessorR4B_getDisplay_Test.this.accessor.getDisplay();
            // then
            assertThat(before).contains(DISPLAY_VALUE);
            assertThat(after).isEmpty();
        }
    }

    @Nested
    @DisplayName("Behaviour with real (non mocked) ConceptReferenceComponents")
    class RealComponentScenarios {

        /**
         * All display values that have to be handed back byte-for-byte by {@code getDisplay()}.
         * Covers the <em>true</em> branch with typical, boundary and exotic values.
         */
        static Stream<Arguments> verbatimDisplayValues() {
            return // typical, plain value
            Stream.// typical, plain value
            of(// value containing spaces and special characters
            arguments("Type"), // boundary: element explicitly set to an empty string -> HAPI only checks for null
            arguments("Blood Group O+"), // minimum non-empty value
            arguments(""), // whitespace only: must NOT be treated as absent and must NOT be trimmed
            arguments("A"), // leading/trailing blanks must be preserved
            arguments("   "), // non ASCII characters must not be transliterated or normalized
            arguments(" Type "), // astral plane character (surrogate pair) must survive untouched
            arguments("Blutgruppe Ü+ ÄÖ"), // embedded control characters must stay intact
            arguments("Typ \uD83E\uDE78 A"), // raw markup/entities must neither be escaped nor sanitized
            arguments("Line1\nLine2\tTabbed"), // very long value must not be truncated
            arguments("<b>Low</b> &amp; normal"), arguments(repeat('X', 10000)));
        }

        @ParameterizedTest(name = "[{index}] the configured display value is returned verbatim")
        @MethodSource("de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B_getDisplay_Test#verbatimDisplayValues")
        @DisplayName("getDisplay() returns the configured display value verbatim (true branch).")
        void test_GetDisplay_ReturnsConfiguredValueVerbatim(final String display) {
            // given
            final ConceptReferenceComponent realComponent = componentWithDisplay(display);
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(realComponent);
            // when
            final Optional<String> result = underTest.getDisplay();
            // then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(display);
            assertThat(result.get().length()).isEqualTo(display.length());
            // the accessor must not modify the wrapped element
            assertThat(realComponent.getDisplay()).isEqualTo(display);
            assertThat(realComponent.hasDisplay()).isTrue();
        }

        @Test
        @DisplayName("getDisplay() returns an empty Optional for a freshly created component (false branch).")
        void test_GetDisplay_FreshComponentWithoutDisplay() {
            // given
            final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(realComponent);
            // when
            final Optional<String> display = underTest.getDisplay();
            // then
            assertThat(display).isNotNull().isEmpty();
            assertThat(display.isPresent()).isFalse();
            assertThat(display.orElse(null)).isNull();
        }

        @Test
        @DisplayName("getDisplay() returns an empty Optional if the display element is explicitly set to null.")
        void test_GetDisplay_ExplicitlyNullDisplay() {
            // given
            final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
            realComponent.setDisplay(null);
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(realComponent);
            // when
            final Optional<String> display = underTest.getDisplay();
            // then
            assertThat(display).isEmpty();
        }

        @Test
        @DisplayName("getDisplay() is unaffected by other, unrelated BackboneElement data (id/extensions).")
        void test_GetDisplay_IgnoresUnrelatedBackboneElementData() {
            // given
            final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
            realComponent.setId("concept-reference-component-1");
            final Extension extension = new Extension();
            extension.setUrl("http://example.org/fhir/StructureDefinition/example-extension");
            realComponent.addExtension(extension);
            realComponent.setDisplay("Type");
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(realComponent);
            // when
            final Optional<String> display = underTest.getDisplay();
            // then
            assertThat(display).contains("Type");
            // the unrelated data is neither removed nor altered
            assertThat(realComponent.getId()).isEqualTo("concept-reference-component-1");
            assertThat(realComponent.getExtension()).hasSize(1);
        }

        @Test
        @DisplayName("getDisplay() delivers a stable result for repeated invocations and leaves the component untouched.")
        void test_GetDisplay_IsRepeatableAndSideEffectFree() {
            // given
            final ConceptReferenceComponent realComponent = componentWithDisplay("Type");
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(realComponent);
            // when
            final Optional<String> first = underTest.getDisplay();
            final Optional<String> second = underTest.getDisplay();
            // then
            assertThat(first).isPresent();
            assertThat(second).isPresent();
            assertThat(first).isEqualTo(second);
            assertThat(second).contains("Type");
            // no side effect on the wrapped component
            assertThat(realComponent.getDisplay()).isEqualTo("Type");
            assertThat(realComponent.hasDisplay()).isTrue();
        }

        @Test
        @DisplayName("getDisplay() always reflects the live state of the wrapped component (absent <-> present).")
        void test_GetDisplay_ReflectsLiveStateOfWrappedComponent() {
            // given: a component without display
            final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(realComponent);
            // when/then: nothing cached, therefore empty
            assertThat(underTest.getDisplay()).isEmpty();
            // given: the display element is populated afterwards
            realComponent.setDisplay("Type");
            // when
            final Optional<String> afterSet = underTest.getDisplay();
            // then
            assertThat(afterSet).contains("Type");
            // when: the display element is reset to null again
            realComponent.setDisplay(null);
            // then
            assertThat(underTest.getDisplay()).isEmpty();
        }

        @Test
        @DisplayName("Reading the display does not break the equals()/hashCode() contract of the accessor.")
        void test_GetDisplay_DoesNotBreakEqualsHashCodeContract() {
            // given
            final ConceptReferenceComponent realComponent = componentWithDisplay(DISPLAY_VALUE);
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(realComponent);
            final int hashCodeBefore = underTest.hashCode();
            // when
            final Optional<String> display = underTest.getDisplay();
            // then: reading the display is side-effect free, hence the value based contract stays intact
            assertThat(display).contains(DISPLAY_VALUE);
            assertThat(underTest).isEqualTo(underTest);
            assertThat(underTest.hashCode()).isEqualTo(hashCodeBefore);
        }

        @Test
        @DisplayName("Two accessors sharing one component deliver equal results and observe mutations immediately.")
        void test_GetDisplay_SharedComponentAcrossAccessors() {
            // given
            final ConceptReferenceComponent sharedComponent = componentWithDisplay("Type");
            final ConceptReferenceComponentAccessorR4B first = accessorWrapping(sharedComponent);
            final ConceptReferenceComponentAccessorR4B second = accessorWrapping(sharedComponent);
            // when
            final Optional<String> firstResult = first.getDisplay();
            final Optional<String> secondResult = second.getDisplay();
            // then: the accessor is a thin, stateless view
            assertThat(firstResult).contains("Type");
            assertThat(secondResult).contains("Type");
            assertThat(firstResult).isEqualTo(secondResult);
            // when: the shared component is mutated through its owner
            sharedComponent.setDisplay("High");
            // then: no internal snapshot/caching exists
            assertThat(first.getDisplay()).contains("High");
            assertThat(second.getDisplay()).contains("High");
        }
    }

    @Nested
    @DisplayName("Optional API semantics of the returned value")
    class OptionalSemantics {

        @Test
        @DisplayName("Present branch: orElse() returns the carried value, the fallback is never used.")
        void test_GetDisplay_OrElseReturnsCarriedValue() {
            // given
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(componentWithDisplay("Type"));
            // when
            final String result = underTest.getDisplay().orElse("fallback");
            // then
            assertThat(result).isEqualTo("Type");
        }

        @Test
        @DisplayName("Present branch: map() makes the value available through the Optional pipeline.")
        void test_GetDisplay_MapTransformsPresentValue() {
            // given
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(componentWithDisplay("Type"));
            // when
            final Optional<String> upperCased = underTest.getDisplay().map(String::toUpperCase);
            // then
            assertThat(upperCased).isPresent().contains("TYPE");
        }

        @Test
        @DisplayName("Present branch: ifPresent() consumes the value exactly once.")
        void test_GetDisplay_IfPresentInvokedExactlyOnce() {
            // given
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(componentWithDisplay("Type"));
            final AtomicInteger invocations = new AtomicInteger();
            final AtomicReference<String> captured = new AtomicReference<>();
            // when
            underTest.getDisplay().ifPresent(value -> {
                invocations.incrementAndGet();
                captured.set(value);
            });
            // then
            assertThat(invocations.get()).isEqualTo(1);
            assertThat(captured.get()).isEqualTo("Type");
        }

        @Test
        @DisplayName("Empty branch: orElse() delivers the supplied fallback.")
        void test_GetDisplay_OrElseReturnsFallback() {
            // given
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(new ConceptReferenceComponent());
            // when
            final String result = underTest.getDisplay().orElse("fallback");
            // then
            assertThat(result).isEqualTo("fallback");
            assertThat(underTest.getDisplay().isPresent()).isFalse();
        }

        @Test
        @DisplayName("Empty branch: downstream Optional operations short-circuit.")
        void test_GetDisplay_EmptyOptionalShortCircuits() {
            // given
            final ConceptReferenceComponentAccessorR4B underTest = accessorWrapping(new ConceptReferenceComponent());
            final Optional<String> display = underTest.getDisplay();
            final AtomicInteger invocations = new AtomicInteger();
            // when
            display.ifPresent(value -> invocations.incrementAndGet());
            // then
            assertThat(display).isEmpty();
            assertThat(invocations.get()).isZero();
            assertThat(display.map(String::toUpperCase)).isEmpty();
            assertThat(display.filter(value -> value.startsWith("T"))).isEmpty();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor wraps the (mocked) ConceptReferenceComponent
        this.accessor = new ConceptReferenceComponentAccessorR4B(this.cache, this.component);
        assertNotNull(this.accessor, "The accessor under test must not be null.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test.
        this.accessor = null;
    }

    /**
     * Creates an accessor that wraps the given (real) component.
     */
    private ConceptReferenceComponentAccessorR4B accessorWrapping(final ConceptReferenceComponent wrapped) {
        return new ConceptReferenceComponentAccessorR4B(this.cache, wrapped);
    }

    /**
     * Creates a real component whose display element carries the given value.
     */
    private static ConceptReferenceComponent componentWithDisplay(final String display) {
        final ConceptReferenceComponent result = new ConceptReferenceComponent();
        result.setDisplay(display);
        return result;
    }

    /**
     * Small helper to build long boundary values.
     */
    private static String repeat(final char character, final int count) {
        final StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    @Test
    @DisplayName("getDisplay() returns an empty Optional if the wrapped component has no display.")
    void test_GetDisplay_WithoutValue() {
        // given
        when(this.component.hasDisplay()).thenReturn(false);
        // when
        final Optional<String> display = this.accessor.getDisplay();
        // then
        assertThat(display).isNotNull().isEmpty();
        verify(this.component).hasDisplay();
        verify(this.component, never()).getDisplay();
    }

    @Test
    @DisplayName("getDisplay() returns the display of the wrapped component if present.")
    void test_GetDisplay_WithValue() {
        // given
        when(this.component.hasDisplay()).thenReturn(true);
        when(this.component.getDisplay()).thenReturn(DISPLAY_VALUE);
        // when
        final Optional<String> display = this.accessor.getDisplay();
        // then
        assertThat(display).isPresent();
        assertThat(display).get().isEqualTo(DISPLAY_VALUE);
        verify(this.component).hasDisplay();
        verify(this.component).getDisplay();
    }

    @Test
    @DisplayName("getDisplay() returns an Optional containing an empty string if the display is empty but set.")
    void test_GetDisplay_WithEmptyString() {
        // given
        when(this.component.hasDisplay()).thenReturn(true);
        when(this.component.getDisplay()).thenReturn("");
        // when
        final Optional<String> display = this.accessor.getDisplay();
        // then
        assertThat(display).contains("");
    }

    @Test
    @DisplayName("getDisplay() delivers a stable result for repeated invocations.")
    void test_GetDisplay_IsRepeatable() {
        // given
        when(this.component.hasDisplay()).thenReturn(true);
        when(this.component.getDisplay()).thenReturn(DISPLAY_VALUE);
        // when
        final Optional<String> first = this.accessor.getDisplay();
        final Optional<String> second = this.accessor.getDisplay();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains(DISPLAY_VALUE);
    }

    @Test
    @DisplayName("getDisplay() falls back to an empty Optional if the wrapped component reports no display later on.")
    void test_GetDisplay_StateChangeIsReflected() {
        // given
        when(this.component.hasDisplay()).thenReturn(true).thenReturn(false);
        when(this.component.getDisplay()).thenReturn(DISPLAY_VALUE);
        // when
        final Optional<String> before = this.accessor.getDisplay();
        final Optional<String> after = this.accessor.getDisplay();
        // then
        assertThat(before).contains(DISPLAY_VALUE);
        assertThat(after).isEmpty();
    }

    @Test
    @DisplayName("getDisplay() works with a real (non mocked) ConceptReferenceComponent without display.")
    void test_GetDisplay_WithRealComponentWithoutDisplay() {
        // given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR4B realAccessor = new ConceptReferenceComponentAccessorR4B(mock(IAccessorCache.class), realComponent);
        // when
        final Optional<String> display = realAccessor.getDisplay();
        // then
        assertThat(display).isEmpty();
    }

    @Test
    @DisplayName("getDisplay() works with a real (non mocked) ConceptReferenceComponent carrying a display.")
    void test_GetDisplay_WithRealComponentWithDisplay() {
        // given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        realComponent.setDisplay(DISPLAY_VALUE);
        final ConceptReferenceComponentAccessorR4B realAccessor = new ConceptReferenceComponentAccessorR4B(mock(IAccessorCache.class), realComponent);
        // when
        final Optional<String> display = realAccessor.getDisplay();
        // then
        assertThat(display).contains(DISPLAY_VALUE);
    }

    @Test
    @DisplayName("getDisplay() fails fast with a NullPointerException if the wrapped component is null.")
    void test_GetDisplay_NullWrappedComponentThrowsNullPointerException() {
        // when/then: dereferencing the null component must fail fast instead of silently
        // returning Optional.empty() - documents the contract for an invalid wrapped element.
        assertThatThrownBy(() -> accessorWrapping(null).getDisplay()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getDisplay() falls back to an empty Optional if the wrapped component reports no display later on.")
    void test_GetDisplay_StateChangeIsReflectedInOuterScope() {
        // given
        when(this.component.hasDisplay()).thenReturn(true).thenReturn(false);
        when(this.component.getDisplay()).thenReturn(DISPLAY_VALUE);
        // when
        final Optional<String> before = this.accessor.getDisplay();
        final Optional<String> after = this.accessor.getDisplay();
        // then
        assertThat(before).contains(DISPLAY_VALUE);
        assertThat(after).isEmpty();
    }
}
