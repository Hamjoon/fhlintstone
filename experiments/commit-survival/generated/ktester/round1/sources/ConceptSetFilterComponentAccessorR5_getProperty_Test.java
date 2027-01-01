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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR5_getProperty_Test {

    /**
     * The (mocked) external dependency of the target class.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR object.
     */
    @Mock
    private ConceptSetFilterComponent filter;

    /**
     * The object under test.
     */
    private ConceptSetFilterComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: build the accessor with its mocked dependencies.
        this.accessor = new ConceptSetFilterComponentAccessorR5(this.cache, this.filter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references / make sure no stubbing leaks into other tests.
        Mockito.reset(this.filter, this.cache);
        this.accessor = null;
    }

    /**
     * Fixtures for the "no property declared" equivalent classes.
     */
    static Stream<Arguments> componentsWithoutProperty() {
        // Bare component - the property was never touched.
        final ConceptSetFilterComponent bare = new ConceptSetFilterComponent();
        // Property explicitly reset to null.
        final ConceptSetFilterComponent cleared = new ConceptSetFilterComponent();
        cleared.setProperty("concept");
        cleared.setProperty(null);
        // Property set to an empty string.
        final ConceptSetFilterComponent empty = new ConceptSetFilterComponent();
        empty.setProperty("");
        return Stream.of(Arguments.of(bare, "bare component - property never set"), Arguments.of(cleared, "property explicitly reset to null"), Arguments.of(empty, "property set to an empty string"));
    }

    /**
     * Fixtures exercising case sensitivity, whitespace, control characters, size and type.
     */
    static Stream<Arguments> propertyValueVariants() {
        return Stream.of(Arguments.of("Konzept", "mixed case value is not canonicalised"), Arguments.of(" concept ", "leading/trailing whitespace is not trimmed"), Arguments.of("line1\nline2\tX", "embedded control characters survive"), Arguments.of(repeat('x', 10_000), "very large value is not truncated"), Arguments.of("true", "boolean looking literal stays a String"), Arguments.of("42", "numeric looking literal stays a String"));
    }

    /**
     * Builds a real HAPI component carrying the given property value.
     */
    private static ConceptSetFilterComponent componentWithProperty(final String property) {
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty(property);
        return component;
    }

    /**
     * Simple character repetition without relying on {@code String#repeat(int)}.
     */
    private static String repeat(final char character, final int count) {
        final StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Forces the (final) {@code filter} field of the accessor to the given value.
     */
    private static void forceFilterField(final ConceptSetFilterComponentAccessorR5 target, final ConceptSetFilterComponent value) throws Exception {
        final Field field = ConceptSetFilterComponentAccessorR5.class.getDeclaredField("filter");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Creates an accessor instance without executing any constructor. Uses {@code sun.misc.Unsafe}
     * if reachable and falls back to a normally constructed instance whose {@code filter} field is
     * nulled reflectively (same observable precondition: the field stays {@code null}).
     */
    private static ConceptSetFilterComponentAccessorR5 allocateWithoutConstructor() throws Exception {
        try {
            final Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeType.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeType.getMethod("allocateInstance", Class.class);
            return (ConceptSetFilterComponentAccessorR5) allocateInstance.invoke(unsafe, ConceptSetFilterComponentAccessorR5.class);
        } catch (RuntimeException | ReflectiveOperationException notAvailable) {
            final ConceptSetFilterComponentAccessorR5 fallback = new ConceptSetFilterComponentAccessorR5(mock(IAccessorCache.class), mock(ConceptSetFilterComponent.class));
            forceFilterField(fallback, null);
            return fallback;
        }
    }

    @Test
    @DisplayName("getProperty() returns the wrapped property if it is present")
    void testGetProperty_WithValue() {
        // Given
        when(this.filter.hasProperty()).thenReturn(true);
        when(this.filter.getProperty()).thenReturn("http://hl7.org/fhir/filter");
        // When
        final Optional<String> result = this.accessor.getProperty();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains("http://hl7.org/fhir/filter");
        verify(this.filter, times(1)).hasProperty();
        verify(this.filter, times(1)).getProperty();
        verify(this.filter, never()).getValue();
    }

    @Test
    @DisplayName("getProperty() returns an empty Optional if no property is present")
    void testGetProperty_WithoutValue() {
        // Given
        when(this.filter.hasProperty()).thenReturn(false);
        // When
        final Optional<String> result = this.accessor.getProperty();
        // Then
        assertThat(result).isEmpty();
        verify(this.filter, times(1)).hasProperty();
        verify(this.filter, never()).getProperty();
    }

    @Test
    @DisplayName("getProperty() is idempotent for repeated invocations")
    void testGetProperty_IsIdempotent() {
        // Given
        when(this.filter.hasProperty()).thenReturn(true);
        when(this.filter.getProperty()).thenReturn("dolor");
        // When
        final Optional<String> first = this.accessor.getProperty();
        final Optional<String> second = this.accessor.getProperty();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains("dolor");
    }

    @Test
    @DisplayName("getProperty() delegates to the wrapped object without touching the cache")
    void testGetProperty_DoesNotUseCache() {
        // Given
        when(this.filter.hasProperty()).thenReturn(true);
        when(this.filter.getProperty()).thenReturn("sit amet");
        // When
        this.accessor.getProperty();
        // Then
        Mockito.verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("getProperty() fails if the wrapped property is reported as present but is null")
    void testGetProperty_PresentButNull() {
        // Given
        when(this.filter.hasProperty()).thenReturn(true);
        when(this.filter.getProperty()).thenReturn(null);
        // When / Then
        assertThrows(NullPointerException.class, () -> this.accessor.getProperty());
    }

    /**
     * Covers the {@code true} branch of the guard with several representative property values:
     * a simple token, a coding/URL style string and a blank-only string (which HAPI still
     * considers "present" because the guard only relies on {@code hasProperty()}).
     */
    @ParameterizedTest(name = "[{index}] property = \"{0}\"")
    @ValueSource(strings = { "concept", "http://example.org/fhir/CodeSystem/cs#abc", " " })
    @DisplayName("getProperty() returns a present Optional carrying the raw property value")
    void testGetProperty_WhenFilterDeclaresAProperty(final String property) {
        // Given: a real HAPI component whose 'property' element is populated, hence
        //        hasProperty() == true and the 'true' branch is executed.
        final ConceptSetFilterComponent component = componentWithProperty(property);
        final ConceptSetFilterComponentAccessorR5 subject = new ConceptSetFilterComponentAccessorR5(this.cache, component);
        // Sanity check of the fixture: the guard condition really is satisfied.
        assertThat(component.hasProperty()).isTrue();
        // When
        final Optional<String> result = subject.getProperty();
        // Then: a present Optional holding exactly the configured value (no trimming,
        //       transformation or validation is applied by the accessor).
        assertThat(result).isPresent();
        assertThat(result).contains(property);
        assertThat(result.get()).isEqualTo(property);
    }

    /**
     * Covers the {@code else} branch: an absent, a {@code null} and an empty property must all
     * be reported as {@link Optional#empty()} instead of throwing.
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("componentsWithoutProperty")
    @DisplayName("getProperty() returns Optional.empty() when no property is declared")
    void testGetProperty_WhenFilterDoesNotDeclareAProperty(final ConceptSetFilterComponent component, final String scenario) {
        // Given
        final ConceptSetFilterComponentAccessorR5 subject = new ConceptSetFilterComponentAccessorR5(this.cache, component);
        assertThat(component.hasProperty()).isFalse();
        // When
        final Optional<String> result = subject.getProperty();
        // Then: empty Optional, no exception, and get() would fail as documented.
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
        assertThrows(NoSuchElementException.class, result::get);
    }

    /**
     * Verifies statelessness/idempotency, graceful behaviour on a completely empty component and
     * the independence of the property accessor from the other accessors (and from the cache).
     */
    @Test
    @DisplayName("getProperty() is stateless, idempotent and independent of the other accessors")
    void testGetProperty_BehaviouralAndRegressionChecks() {
        // --- Case 1: idempotency / statelessness -------------------------------------------
        final ConceptSetFilterComponent component = componentWithProperty("concept");
        final ConceptSetFilterComponentAccessorR5 subject = new ConceptSetFilterComponentAccessorR5(this.cache, component);
        final Optional<String> first = subject.getProperty();
        final Optional<String> second = subject.getProperty();
        assertThat(first).contains("concept");
        assertThat(second).isEqualTo(first);
        // Neither the accessor nor the wrapped element got mutated by the read.
        assertThat(component.getProperty()).isEqualTo("concept");
        // --- Case 2: freshly built accessor over a component without any data --------------
        final ConceptSetFilterComponentAccessorR5 fresh = new ConceptSetFilterComponentAccessorR5(this.cache, new ConceptSetFilterComponent());
        assertThat(fresh.getProperty()).isEmpty();
        // --- Case 3: independence from getOp()/getValue() and no cache interaction ---------
        final ConceptSetFilterComponent isolated = mock(ConceptSetFilterComponent.class);
        when(isolated.hasProperty()).thenReturn(true);
        when(isolated.getProperty()).thenReturn("concept");
        final ConceptSetFilterComponentAccessorR5 isolatedAccessor = new ConceptSetFilterComponentAccessorR5(this.cache, isolated);
        assertThat(isolatedAccessor.getProperty()).contains("concept");
        // Only the property related calls happened - the other elements stay untouched.
        verify(isolated, times(1)).hasProperty();
        verify(isolated, times(1)).getProperty();
        verify(isolated, never()).getValue();
        Mockito.verifyNoMoreInteractions(isolated);
        Mockito.verifyNoInteractions(this.cache);
    }

    /**
     * Proves that {@code Optional.of(this.filter.getProperty())} is a pure pass-through:
     * case, whitespace, control characters, length and the textual type are all preserved.
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("propertyValueVariants")
    @DisplayName("getProperty() delivers the raw property value byte-for-byte")
    void testGetProperty_PreservesValueFidelity(final String property, final String scenario) {
        // Given
        final ConceptSetFilterComponent component = componentWithProperty(property);
        final ConceptSetFilterComponentAccessorR5 subject = new ConceptSetFilterComponentAccessorR5(this.cache, component);
        // When
        final Optional<String> result = subject.getProperty();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(property);
        // no type coercion at all
        assertThat(result.get()).isInstanceOf(String.class);
    }

    /**
     * The focal method contains no try/catch and no null guard, therefore every failure occurring
     * while evaluating {@code this.filter.hasProperty()} or {@code this.filter.getProperty()}
     * must surface unchanged at the caller - it must never degrade into {@code Optional.empty()}.
     */
    @Test
    @DisplayName("getProperty() propagates every unchecked failure instead of returning an empty Optional")
    void testGetProperty_PropagatesUncheckedFailures() throws Exception {
        // --- Path 1: the wrapped component is null (unguarded field dereference) -----------
        final ConceptSetFilterComponentAccessorR5 nullDelegate = new ConceptSetFilterComponentAccessorR5(this.cache, mock(ConceptSetFilterComponent.class));
        // simulate a null delegate without touching the ctor
        forceFilterField(nullDelegate, null);
        assertThatThrownBy(nullDelegate::getProperty).isInstanceOf(NullPointerException.class);
        // --- Path 2: instance created without running any constructor ---------------------
        final ConceptSetFilterComponentAccessorR5 uninitialized = allocateWithoutConstructor();
        assertThatThrownBy(uninitialized::getProperty).isInstanceOf(NullPointerException.class);
        // --- Path 3: the guard call itself fails ------------------------------------------
        final ConceptSetFilterComponent corrupt = mock(ConceptSetFilterComponent.class);
        when(corrupt.hasProperty()).thenThrow(new IllegalStateException("corrupt element"));
        final ConceptSetFilterComponentAccessorR5 failingGuard = new ConceptSetFilterComponentAccessorR5(this.cache, corrupt);
        assertThatThrownBy(failingGuard::getProperty).isInstanceOf(IllegalStateException.class).hasMessage("corrupt element");
        verify(corrupt, never()).getProperty();
        // --- Path 4: an Error escapes the guard call (no catch block masks it) ------------
        final ConceptSetFilterComponent severe = mock(ConceptSetFilterComponent.class);
        when(severe.hasProperty()).thenThrow(new AssertionError("severe infrastructure failure"));
        final ConceptSetFilterComponentAccessorR5 errorAccessor = new ConceptSetFilterComponentAccessorR5(this.cache, severe);
        assertThatThrownBy(errorAccessor::getProperty).isInstanceOf(AssertionError.class).hasMessage("severe infrastructure failure");
        // --- Path 5: the second collaborator call fails -----------------------------------
        final ConceptSetFilterComponent readOnly = mock(ConceptSetFilterComponent.class);
        when(readOnly.hasProperty()).thenReturn(true);
        when(readOnly.getProperty()).thenThrow(new UnsupportedOperationException("read-only element"));
        final ConceptSetFilterComponentAccessorR5 readOnlyAccessor = new ConceptSetFilterComponentAccessorR5(this.cache, readOnly);
        assertThatThrownBy(readOnlyAccessor::getProperty).isInstanceOf(UnsupportedOperationException.class).hasMessage("read-only element");
        verify(readOnly, times(1)).hasProperty();
        // --- Path 6: guard reports a property that is nevertheless null -> Optional.of(null)
        final ConceptSetFilterComponent lying = mock(ConceptSetFilterComponent.class);
        when(lying.hasProperty()).thenReturn(true);
        when(lying.getProperty()).thenReturn(null);
        final ConceptSetFilterComponentAccessorR5 lyingAccessor = new ConceptSetFilterComponentAccessorR5(this.cache, lying);
        assertThatThrownBy(lyingAccessor::getProperty).isInstanceOf(NullPointerException.class);
    }
}
