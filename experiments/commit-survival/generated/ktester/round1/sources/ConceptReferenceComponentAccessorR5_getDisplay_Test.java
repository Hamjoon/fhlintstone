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
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptReferenceComponentAccessorR5_getDisplay_Test {

    /**
     * Dependency of the class under test (accessor cache / accessor factory).
     */
    private IAccessorCache cache;

    /**
     * Wrapped (external) resource of the class under test.
     */
    private ConceptReferenceComponent component;

    /**
     * Instance under test.
     */
    private ConceptReferenceComponentAccessorR5 accessor;

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IAccessorCache mockCache;

    @Mock(strictness = Mock.Strictness.LENIENT)
    private ConceptReferenceComponent mockComponent;

    /**
     * Per-test setup: create the dependencies (mocks) and the instance under test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // given: the external resources used by the target class
        cache = mock(IAccessorCache.class);
        component = mock(ConceptReferenceComponent.class);
        // given: the instance under test
        accessor = new ConceptReferenceComponentAccessorR5(cache, component);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    /**
     * Per-test cleanup.
     */
    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        component = null;
        cache = null;
    }

    /**
     * Builds a <b>real</b> (non-mocked) {@link ConceptReferenceComponent} carrying the mandatory
     * {@code code} child and - optionally - the {@code display} child.
     *
     * @param display the display value to assign, or {@literal null} to leave it unset
     * @return a freshly instantiated component
     */
    private static ConceptReferenceComponent realComponentWithDisplay(final String display) {
        final ConceptReferenceComponent real = new ConceptReferenceComponent();
        // 'code' is the mandatory child of a ConceptReferenceComponent (a FHIR path, i.e. a String)
        real.setCode("urn:test:code");
        if (display != null) {
            real.setDisplay(display);
        }
        return real;
    }

    /**
     * Creates a small utility string of the requested length (avoids {@code String.repeat},
     * which is only available from Java 11 on).
     */
    private static String textOfLength(final char character, final int length) {
        final char[] buffer = new char[length];
        Arrays.fill(buffer, character);
        return new String(buffer);
    }

    /**
     * Data provider for the "display is present" scenarios. Every value must be returned
     * <i>verbatim</i> (no trimming, escaping, sanitizing or truncation).
     */
    static Stream<Arguments> displayValuesPassedThroughVerbatim() {
        final String longText = textOfLength('x', 10_000);
        return Stream.of(Arguments.of("Punctuation is preserved", "ACME Corp."), Arguments.of("Unicode / multi-byte characters", "\u00c4rger & Schmerz \u2013 \u00dcmlaut \u2713"), Arguments.of("HTML/XML-like markup and quotes", "<b>Bold</b> &amp; \"quoted\""), Arguments.of("Whitespace-only value", " "), Arguments.of("Very long value (10000 chars)", longText));
    }

    @Test
    void test_GetDisplay_WithoutValue() {
        // given
        when(component.hasDisplay()).thenReturn(false);
        // when
        final Optional<String> display = accessor.getDisplay();
        // then
        assertThat(display).isNotNull().isEmpty();
        verify(component).hasDisplay();
        verify(component, never()).getDisplay();
    }

    @Test
    void test_GetDisplay_WithValue() {
        // given
        when(component.hasDisplay()).thenReturn(true);
        when(component.getDisplay()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> display = accessor.getDisplay();
        // then
        assertThat(display).contains("Lorem ipsum");
        verify(component).hasDisplay();
        verify(component).getDisplay();
    }

    @Test
    void test_GetDisplay_WithEmptyStringValue() {
        // given
        when(component.hasDisplay()).thenReturn(true);
        when(component.getDisplay()).thenReturn("");
        // when
        final Optional<String> display = accessor.getDisplay();
        // then
        assertThat(display).isPresent().hasValue("");
    }

    /**
     * Happy path with a <b>real</b> HAPI R5 component: a code (mandatory child) is set and the
     * display is set to "Heart failure". The accessor must report presence and expose the raw value.
     */
    @Test
    void test_GetDisplay_WhenDisplayIsPresent_ReturnsPresentOptionalWithRawValue() {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay("Heart failure");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> display = underTest.getDisplay();
        // then
        assertThat(display).isNotNull().isPresent().hasValue("Heart failure");
        assertThat(display.get()).isEqualTo("Heart failure");
    }

    /**
     * Pass-through scenarios: punctuation, unicode/multi-byte characters, HTML/XML markup with
     * quotes, whitespace-only values and very long texts must all be returned unchanged.
     */
    @ParameterizedTest(name = "case [{index}]: {0}")
    @MethodSource("displayValuesPassedThroughVerbatim")
    void test_GetDisplay_WhenDisplayIsPresent_ReturnsValueVerbatim(final String scenario, final String displayValue) {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay(displayValue);
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> display = underTest.getDisplay();
        // then
        assertThat(display).as("Scenario '%s' must be reported as present", scenario).isPresent();
        assertThat(display.get()).as("Scenario '%s' must be returned verbatim", scenario).isEqualTo(displayValue);
        assertThat(display.get().length()).as("Scenario '%s' must not be truncated", scenario).isEqualTo(displayValue.length());
    }

    /**
     * Delegation check on the mock: every invocation re-reads the wrapped component, therefore
     * {@code hasDisplay()} is consulted exactly once per call and the accessor writes nothing.
     */
    @Test
    void test_GetDisplay_WhenDisplayIsPresent_DelegatesToWrappedComponent() {
        // given
        when(mockComponent.hasDisplay()).thenReturn(true);
        when(mockComponent.getDisplay()).thenReturn("Mocked display");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(mockCache, mockComponent);
        // when
        final Optional<String> first = underTest.getDisplay();
        final Optional<String> second = underTest.getDisplay();
        // then
        assertThat(first).contains("Mocked display");
        assertThat(second).contains("Mocked display");
        verify(mockComponent, times(2)).hasDisplay();
        verify(mockComponent, times(2)).getDisplay();
    }

    /**
     * A freshly created component whose {@code display} was never assigned must yield an empty
     * {@link Optional} instead of throwing a {@link NullPointerException}.
     */
    @Test
    void test_GetDisplay_WhenDisplayIsAbsent_ReturnsEmptyOptional() {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay(null);
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> display = underTest.getDisplay();
        // then
        assertThat(display).isNotNull().isEmpty();
        assertThat(real.hasDisplay()).isFalse();
    }

    /**
     * Explicitly resetting the display with {@code null} clears the presence flag, hence the
     * accessor switches back to {@link Optional#empty()}.
     */
    @Test
    void test_GetDisplay_AfterResettingDisplayToNull_ReturnsEmptyOptional() {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay("Temporary value");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        assertThat(underTest.getDisplay()).contains("Temporary value");
        // when
        real.setDisplay(null);
        final Optional<String> display = underTest.getDisplay();
        // then
        assertThat(display).isEmpty();
    }

    /**
     * The presence of the mandatory {@code code} child must not influence the result: only the
     * optional {@code display} child drives the {@link Optional} state.
     */
    @Test
    void test_GetDisplay_CodePresentButDisplayAbsent_ReturnsEmptyOptional() {
        // given
        final ConceptReferenceComponent real = new ConceptReferenceComponent();
        real.setCode("123-4");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> display = underTest.getDisplay();
        // then
        assertThat(real.hasCode()).isTrue();
        assertThat(display).isEmpty();
    }

    /**
     * Idempotency for the absent case: repeated calls keep returning an empty {@link Optional}
     * and never throw. The underlying component is queried on every call (no caching) and its
     * value getter is never touched.
     */
    @Test
    void test_GetDisplay_RepeatedCallsOnAbsentDisplay_AlwaysReturnEmptyOptional() {
        // given
        when(component.hasDisplay()).thenReturn(false);
        // when
        final Optional<String> first = accessor.getDisplay();
        final Optional<String> second = accessor.getDisplay();
        final Optional<String> third = accessor.getDisplay();
        // then
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(third).isEmpty();
        verify(component, times(3)).hasDisplay();
        verify(component, never()).getDisplay();
    }

    /**
     * Boundary condition: the display is explicitly set to the zero-length string. HAPI's
     * {@code hasDisplay()} treats an empty string as "not present", therefore the accessor must
     * return {@link Optional#empty()} rather than {@code Optional.of("")}.
     */
    @Test
    void test_GetDisplay_EmptyStringIsTreatedAsAbsent_ReturnsEmptyOptional() {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay("");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> display = underTest.getDisplay();
        // then
        assertThat(real.hasDisplay()).isFalse();
        assertThat(display).isEmpty();
    }

    /**
     * Live-view scenario: overwriting the display value between two invocations proves that
     * {@code getDisplay()} always re-reads the wrapped component instead of caching a result.
     */
    @Test
    void test_GetDisplay_LiveView_ReflectsChangedDisplayValue() {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay("Temp");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when / then - first state
        final Optional<String> first = underTest.getDisplay();
        assertThat(first).contains("Temp");
        // when - the wrapped component is mutated afterwards
        real.setDisplay("Final");
        final Optional<String> second = underTest.getDisplay();
        // then - the accessor reflects the current state
        assertThat(second).contains("Final");
        // the previously returned Optional stays untouched
        assertThat(first).contains("Temp");
    }

    /**
     * Repeated-call consistency and absence of side effects: {@code getDisplay()} is a pure read
     * operation - consecutive results are equal and the wrapped component is left unchanged.
     */
    @Test
    void test_GetDisplay_RepeatedCalls_AreConsistentAndHaveNoSideEffects() {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay("Heart failure");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> o1 = underTest.getDisplay();
        final Optional<String> o2 = underTest.getDisplay();
        // then
        assertThat(o1).isEqualTo(o2);
        assertThat(o2).contains("Heart failure");
        assertThat(real.hasDisplay()).isTrue();
        assertThat(real.getDisplay()).isEqualTo("Heart failure");
    }

    /**
     * Contract check on the returned {@link Optional} type: {@code Optional.of(...)} is used, so
     * mutation attempts fail while the value remains readable.
     */
    @Test
    void test_GetDisplay_ReturnedOptional_IsImmutable() {
        // given
        final ConceptReferenceComponent real = realComponentWithDisplay("Immutable value");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> display = underTest.getDisplay();
        // then
        assertThat(display).isPresent().hasValue("Immutable value");
        // mutating the wrapped component must not alter the already returned Optional
        real.setDisplay("Mutated value");
        assertThat(display).isPresent().hasValue("Immutable value");
        assertThat(display.get()).isEqualTo("Immutable value");
    }

    /**
     * Interaction check between accessors: reading the display while it is absent must neither
     * corrupt nor clear the related {@code code} property of the same component.
     */
    @Test
    void test_GetDisplay_EmptyDisplay_DoesNotAffectCode() {
        // given
        final ConceptReferenceComponent real = new ConceptReferenceComponent();
        real.setCode("123-4");
        final ConceptReferenceComponentAccessorR5 underTest = new ConceptReferenceComponentAccessorR5(cache, real);
        // when
        final Optional<String> codeBefore = underTest.getCode();
        final Optional<String> display = underTest.getDisplay();
        final Optional<String> codeAfter = underTest.getCode();
        // then
        assertThat(display).isEmpty();
        assertThat(codeAfter).isEqualTo(codeBefore);
        assertThat(real.hasDisplay()).isFalse();
        assertThat(real.hasCode()).isTrue();
        assertThat(real.getCode()).isNotNull().isEqualTo("123-4");
    }
}
