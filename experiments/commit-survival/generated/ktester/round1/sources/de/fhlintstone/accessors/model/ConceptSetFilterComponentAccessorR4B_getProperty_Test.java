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
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR4B_getProperty_Test {

    /**
     * Mocked external dependency of the target class (accessor cache).
     */
    private static IAccessorCache cache;

    /**
     * Mocked wrapped FHIR object (delegated to by the target class).
     */
    private ConceptSetFilterComponent filter;

    /**
     * The test subject wrapping {@link #filter}.
     */
    private ConceptSetFilterComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Shared, stateless collaborator used by all test cases.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh wrapped object + fresh test subject for every test case.
        filter = mock(ConceptSetFilterComponent.class);
        accessor = new ConceptSetFilterComponentAccessorR4B(cache, filter);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        filter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    private void verifyNoInteractionsOnCache() {
        org.mockito.Mockito.verifyNoInteractions(cache);
    }

    /**
     * Data provider supplying property values with special characters, whitespace and extreme lengths.
     */
    static Stream<Arguments> rawPropertyValues() {
        return Stream.of(Arguments.of("leading and trailing spaces preserved", "  http://example.com/fhir/CodeSystem/cs#leading-and-trailing  "), Arguments.of("unicode / non-ASCII characters", "http://terminology.hl7.org/CodeSystem/property#prüf-öäß-日本"), Arguments.of("XML/HTML sensitive and control characters", "prop<>&\"'\n\t|\\"), Arguments.of("extreme length (10000 chars)", "x".repeat(10000)), Arguments.of("literal \"null\" string", "null"));
    }

    /**
     * Creates a fresh accessor around a real (non-mocked) FHIR model object, reusing the shared cache mock.
     */
    private ConceptSetFilterComponentAccessorR4B newAccessor(final ConceptSetFilterComponent component) {
        return new ConceptSetFilterComponentAccessorR4B(cache, component);
    }

    /**
     * Replaces the private {@code filter} field of the test subject (used to simulate a missing backing model).
     */
    private static void injectFilter(final ConceptSetFilterComponentAccessorR4B target, final ConceptSetFilterComponent value) throws Exception {
        final Field field = ConceptSetFilterComponentAccessorR4B.class.getDeclaredField("filter");
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void test_GetProperty_WithoutValue() {
        // given: the wrapped model reports "no property element"
        when(filter.hasProperty()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getProperty();
        // then: the else-branch is taken -> Optional.empty(), the getter is never touched
        assertThat(result).isEmpty();
        verify(filter).hasProperty();
        verify(filter, never()).getProperty();
    }

    @Test
    void test_GetProperty_WithValue() {
        // given: the wrapped model reports a property element holding a value
        when(filter.hasProperty()).thenReturn(true);
        when(filter.getProperty()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getProperty();
        // then: the if-branch is taken -> Optional.of(value)
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Lorem ipsum");
        verify(filter).hasProperty();
        verify(filter).getProperty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "code", "display", "http://example.com/some#property" })
    void test_GetProperty_ReturnsWrappedValue(final String property) {
        // given
        when(filter.hasProperty()).thenReturn(true);
        when(filter.getProperty()).thenReturn(property);
        // when
        final Optional<String> result = accessor.getProperty();
        // then
        assertThat(result).contains(property);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void test_GetProperty_WithBlankValue(final String property) {
        // given
        when(filter.hasProperty()).thenReturn(true);
        when(filter.getProperty()).thenReturn(property);
        if (property == null) {
            // when / then: the implementation wraps the value with Optional.of(...), which rejects null
            assertThrows(NullPointerException.class, () -> accessor.getProperty());
        } else {
            // when / then: the empty String is wrapped verbatim, no normalisation happens
            assertThat(accessor.getProperty()).contains(property);
        }
    }

    @Test
    void test_GetProperty_IsIdempotent() {
        // given
        when(filter.hasProperty()).thenReturn(true);
        when(filter.getProperty()).thenReturn("dolor");
        // when
        final Optional<String> first = accessor.getProperty();
        final Optional<String> second = accessor.getProperty();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("dolor");
    }

    @Test
    void test_GetProperty_DoesNotUseCache() {
        // given
        when(filter.hasProperty()).thenReturn(false);
        // when
        accessor.getProperty();
        // then: the accessor reads the model directly, the cache collaborator stays untouched
        verify(filter).hasProperty();
        verifyNoInteractionsOnCache();
    }

    @Test
    void test_GetProperty_RealModelWithProperty_ReturnsPresentOptionalWithExactValue() {
        // given: a genuine ConceptSetFilterComponent whose single-valued 'property' is populated
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("http://example.com/fhir/CodeSystem/cs#concept-property");
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        // when
        final Optional<String> result = subject.getProperty();
        // then: hasProperty() == true, so a present Optional wrapping exactly that value is returned
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("http://example.com/fhir/CodeSystem/cs#concept-property");
    }

    @Test
    void test_GetProperty_RealModelWithEmptyStringProperty_StillReturnsPresentOptional() {
        // given: boundary case - the element exists but holds an empty String
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("");
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        // when
        final Optional<String> result = subject.getProperty();
        // then: presence is decided by hasProperty(), NOT by the content -> must stay present
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    @Test
    void test_GetProperty_RealModelWithOverwrittenProperty_ReturnsLastAssignedValue() {
        // given: the single-valued element is assigned twice, last write wins in the model
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("a").setProperty("b");
        // when
        final Optional<String> result = newAccessor(realFilter).getProperty();
        // then: the accessor reflects the current model state and yields exactly one value
        assertThat(result).contains("b");
    }

    @Test
    void test_GetProperty_RealModelRepeatedInvocation_IsSideEffectFree() {
        // given
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("value-1");
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        // when: two consecutive invocations on the very same accessor instance
        final Optional<String> first = subject.getProperty();
        final Optional<String> second = subject.getProperty();
        // then: stateless / idempotent behaviour
        assertThat(first).isEqualTo(second).contains("value-1");
    }

    @Test
    void test_GetProperty_FreshModelWithoutProperty_ReturnsEmptyOptional() {
        // given: a freshly created filter without any property element
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        // when
        final Optional<String> result = subject.getProperty();
        // then: Optional.empty() instead of null; get() therefore blows up
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void test_GetProperty_PropertyRemovedAfterBeingSet_HasPropertyIsReEvaluated() {
        // given: property initially present
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("temp");
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        assertThat(subject.getProperty()).contains("temp");
        // when: the element is removed afterwards
        realFilter.setProperty(null);
        final Optional<String> result = subject.getProperty();
        // then: hasProperty() is evaluated on every call, no stale "present" result is cached
        assertThat(result).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void test_GetProperty_NeverReturnsNull(final boolean hasProperty) {
        // given: drive both branches of the implementation
        when(filter.hasProperty()).thenReturn(hasProperty);
        if (hasProperty) {
            when(filter.getProperty()).thenReturn("some-property");
        }
        // when
        final Optional<String> result = accessor.getProperty();
        // then: the declared Optional<String> contract guarantees a non-null reference
        assertThat(result).isNotNull();
        if (hasProperty) {
            assertThat(result).contains("some-property");
        } else {
            assertThat(result).isEmpty();
        }
    }

    @Test
    void test_GetProperty_MissingBackingModel_ThrowsNullPointerException() throws Exception {
        // given: an accessor whose backing model reference is absent (no null guard in the impl)
        injectFilter(accessor, null);
        // when / then: current documented behaviour - hasProperty() dereferences null
        assertThrows(NullPointerException.class, () -> accessor.getProperty());
    }

    @Test
    void test_GetProperty_IntegratesWithOptionalApi_AndAccessorsOfEqualFiltersAreEqual() {
        // given: two distinct but structurally equal FHIR model instances
        final ConceptSetFilterComponent firstModel = new ConceptSetFilterComponent().setProperty("prop-A");
        final ConceptSetFilterComponent secondModel = new ConceptSetFilterComponent().setProperty("prop-A");
        final ConceptSetFilterComponentAccessorR4B first = newAccessor(firstModel);
        final ConceptSetFilterComponentAccessorR4B second = newAccessor(secondModel);
        // when / then: standard Optional usage patterns work ...
        assertThat(first.getProperty().map(String::toUpperCase).orElse("")).isEqualTo("PROP-A");
        // ... and equality is derived from the wrapped filter (@EqualsAndHashCode(callSuper = true))
        assertThat(first).isEqualTo(second);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("rawPropertyValues")
    void test_GetProperty_ReturnsRawModelValueVerbatim(final String scenario, final String property) {
        // given: a real model carrying the (possibly exotic) property value
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty(property);
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        // when
        final Optional<String> result = subject.getProperty();
        // then: character-for-character equality, no trimming / escaping / truncation
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(property);
        assertThat(result.get()).hasSize(property.length());
    }

    @Test
    void test_GetProperty_WhitespaceOnlyValue_IsNeitherTrimmedNorCollapsed() {
        // given: whitespace-only property element exists -> hasProperty() is true
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("   ");
        // when
        final String value = newAccessor(realFilter).getProperty().orElseThrow(AssertionError::new);
        // then: returned verbatim, i.e. NOT trimmed and NOT collapsed into Optional.empty()
        assertThat(value).isEqualTo("   ");
        assertThat(value.trim()).isNotEqualTo(value);
    }

    @Test
    void test_GetProperty_LiteralNullString_IsTreatedAsRealValue() {
        // given: the four-character literal "null" (a real, non-null element)
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("null");
        // when
        final Optional<String> result = newAccessor(realFilter).getProperty();
        // then: Optional.of("null"), clearly distinguishable from a missing element
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("null");
        assertThat(result).isNotEqualTo(Optional.empty());
    }

    @Test
    void test_GetProperty_PropertyClearedWhileValueIsSet_ReturnsEmptyOptional() {
        // given: another element is populated, but 'property' is explicitly cleared (null)
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setValue("abc").setProperty(null);
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        // when
        final Optional<String> result = subject.getProperty();
        // then: the decision depends solely on hasProperty()
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetProperty_RealModelWithEmptyStringProperty_ReturnsEmptyOptional() {
        // given: boundary case - the element is assigned an empty String
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("");
        final ConceptSetFilterComponentAccessorR4B subject = newAccessor(realFilter);
        // when
        final Optional<String> result = subject.getProperty();
        // then: a real model treats an empty element as absent -> hasProperty() == false -> Optional.empty()
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }

    @Test
    void test_GetProperty_IntegratesWithOptionalApi() {
        // given: two distinct FHIR model instances carrying the same property value
        final ConceptSetFilterComponent firstModel = new ConceptSetFilterComponent().setProperty("prop-A");
        final ConceptSetFilterComponent secondModel = new ConceptSetFilterComponent().setProperty("prop-A");
        final ConceptSetFilterComponentAccessorR4B first = newAccessor(firstModel);
        final ConceptSetFilterComponentAccessorR4B second = newAccessor(secondModel);
        // when / then: standard Optional usage patterns work ...
        assertThat(first.getProperty().map(String::toUpperCase).orElse("")).isEqualTo("PROP-A");
        // ... and both accessors read the very same value from their respective models
        assertThat(second.getProperty()).isEqualTo(first.getProperty());
        assertThat(second.getProperty()).contains("prop-A");
    }

    @Test
    void test_GetProperty_WhitespaceOnlyValue_IsReportedAsAbsent() {
        // given: a whitespace-only property assignment on a real model
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("   ");
        // when
        final Optional<String> result = newAccessor(realFilter).getProperty();
        // then: the model considers a blank element absent -> hasProperty() == false -> Optional.empty()
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }
}
