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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR4_getSystem_Test {

    /**
     * Mocked dependency: accessor cache / factory.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mocked dependency: the wrapped FHIR R4 element.
     */
    @Mock
    private ConceptSetComponent wrapped;

    /**
     * The object under test.
     */
    private ConceptSetComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: the accessor wrapping the mocked component, using the mocked cache.
        accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * System values that HAPI reports as present (TRUE branch).
     */
    static Stream<String> presentSystemValues() {
        return Stream.of("http://terminology.hl7.org/CodeSystem/v3-ActCode", "urn:oid:2.16.840.1.113883.6.1", " ", "http://example.org/cs");
    }

    /**
     * Components whose {@code system} element is considered absent (FALSE branch).
     */
//     static Stream<Arguments> absentSystemScenarios() {
//         final ConceptSetComponent siblingsOnly = new ConceptSetComponent();
//         siblingsOnly.setCode("abc");
//         siblingsOnly.setDisplay("Example");
//         final ConceptSetComponent extensionOnly = new ConceptSetComponent();
//         final Extension extension = new Extension();
//         extension.setUrl("http://example.org/ext");
//         extension.setValue(new StringType("v"));
//         extensionOnly.addExtension(extension);
//         return Stream.of(Arguments.of("fresh component without any populated element", new ConceptSetComponent()), Arguments.of("system explicitly assigned an empty string", componentWithSystem("")), Arguments.of("system explicitly assigned null", componentWithSystem(null)), Arguments.of("only sibling elements (code/display) populated", siblingsOnly), Arguments.of("component carrying extensions only", extensionOnly));
//     }

    /**
     * Unusual but perfectly valid system values (TRUE branch).
     */
    static Stream<Arguments> unusualButValidSystemValues() {
        return Stream.of(Arguments.of("surrounding whitespace is preserved (no trimming)", "  http://example.org/cs  "), Arguments.of("special characters and non-ASCII letters", "http://example.org/cs#umlaut&query=1?x\u00fcmlaut"), Arguments.of("canonical with version segment is not split off", "http://example.org/cs|1.0.0"), Arguments.of("very long value (~10k characters) is not truncated", longSystemValue()), Arguments.of("scheme-less relative reference is not validated away", "example/system"));
    }

    /**
     * Components whose {@code system} element exists but carries no usable value.
     */
    static Stream<Arguments> nulledSystemElements() {
        final ConceptSetComponent removedElement = new ConceptSetComponent();
        removedElement.setSystemElement(null);
        final ConceptSetComponent clearedValue = new ConceptSetComponent();
        clearedValue.setSystem("http://example.org/cs");
        clearedValue.getSystemElement().setValue(null);
        return Stream.of(Arguments.of("system element completely removed via setSystemElement(null)", removedElement), Arguments.of("previously present value cleared in place", clearedValue));
    }

    /**
     * Convenience fixture: a component carrying the given system value.
     */
    private static ConceptSetComponent componentWithSystem(final String system) {
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(system);
        return component;
    }

    /**
     * Builds a ~10k character long system value ("http://example.org/" + 10000 'a').
     */
    private static String longSystemValue() {
        final char[] filler = new char[10_000];
        Arrays.fill(filler, 'a');
        return "http://example.org/" + new String(filler);
    }

    /**
     * Replaces the private final {@code component} reference of the accessor via reflection,
     * because the focal method accesses that field directly and no public API allows mutation.
     */
    private static void setComponentField(final ConceptSetComponentAccessorR4 target, final ConceptSetComponent value) {
        try {
            final Field field = ConceptSetComponentAccessorR4.class.getDeclaredField("component");
            field.setAccessible(true);
            field.set(target, value);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Could not replace the wrapped component reference", e);
        }
    }

    @Test
    void test_Constructor_CreatesInstance() {
        assertNotNull(accessor);
        assertDoesNotThrow(() -> new ConceptSetComponentAccessorR4(cache, wrapped));
    }

    @Test
    void test_GetSystem_WithoutValue() {
        // Given: the wrapped component does not provide a system.
        when(wrapped.hasSystem()).thenReturn(false);
        // When: the focal method is invoked.
        final Optional<String> result = accessor.getSystem();
        // Then: an empty optional is returned and the value is never read.
        assertThat(result).isEmpty();
        verify(wrapped).hasSystem();
        verify(wrapped, never()).getSystem();
    }

    @Test
    void test_GetSystem_WithValue() {
        // Given: the wrapped component provides a system.
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn("Lorem ipsum");
        // When: the focal method is invoked.
        final Optional<String> result = accessor.getSystem();
        // Then: the optional contains the provided system.
        assertThat(result).isPresent().contains("Lorem ipsum");
        verify(wrapped).hasSystem();
        verify(wrapped).getSystem();
    }

    @Test
    void test_GetSystem_WithEmptyStringValue() {
        // Given: the wrapped component provides an empty system string.
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn("");
        // When: the focal method is invoked.
        final Optional<String> result = accessor.getSystem();
        // Then: the optional is present but empty in content.
        assertThat(result).isPresent().contains("");
        verify(wrapped).hasSystem();
        verify(wrapped).getSystem();
    }

    /**
     * Group 1 - TRUE branch of {@code if (this.component.hasSystem())}.
     *
     * <p>A real {@link ConceptSetComponent} carrying a system value must yield a present
     * {@code Optional<String>} whose content is byte-for-byte identical to the model value
     * (canonical URI, OID urn or even a single blank character).
     */
    @ParameterizedTest(name = "[{index}] system = \"{0}\"")
    @MethodSource("presentSystemValues")
    void test_GetSystem_SystemPresent_ReturnsOptionalWithVerbatimValue(final String system) {
        // Given: a real R4 component whose 'system' element is populated.
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(system);
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, component);
        // When: the focal method is invoked.
        final Optional<String> result = localAccessor.getSystem();
        // Then: the optional is present and mirrors the model value without any transformation.
        assertThat(result).isNotNull().isPresent();
        assertThat(result.get()).isEqualTo(system).isEqualTo(component.getSystem());
    }

    /**
     * Group 1 - idempotency: repeated invocations must not mutate/consume internal state.
     */
    @Test
    void test_GetSystem_CalledRepeatedly_IsIdempotent() {
        // Given: an accessor wrapping a component with a fixed system value.
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("http://example.org/cs");
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, component);
        // When: the focal method is invoked twice.
        final Optional<String> first = localAccessor.getSystem();
        final Optional<String> second = localAccessor.getSystem();
        // Then: both results are equal, present and carry the very same value.
        assertThat(first).isPresent().contains("http://example.org/cs");
        assertThat(second).isEqualTo(first).contains("http://example.org/cs");
    }

    /**
     * Group 2 - FALSE branch of the presence check.
     *
     * <p>Fresh components, empty strings, {@code null} assignments, sibling-only elements and
     * extension-only components must all result in {@link Optional#empty()} (never {@code null}).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentSystemScenarios")
    void test_GetSystem_SystemAbsent_ReturnsEmptyOptional(final String scenario, final ConceptSetComponent component) {
        // Given: an accessor wrapping the prepared (system-less) component.
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, component);
        // When: the focal method is invoked.
        final Optional<String> result = localAccessor.getSystem();
        // Then: an empty - but never null - optional is returned, stably across invocations.
        assertThat(result).isNotNull().isEmpty();
        assertThat(localAccessor.getSystem()).isEmpty();
    }

    /**
     * Group 2 - unwrapping an empty result must fail with {@link NoSuchElementException}.
     */
    @Test
    void test_GetSystem_EmptyResult_UnwrappingThrowsNoSuchElementException() {
        // Given: a component without any system value.
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, new ConceptSetComponent());
        // When
        final Optional<String> result = localAccessor.getSystem();
        // Then: the optional is empty and unwrapping it raises NoSuchElementException.
        assertThat(result).isEmpty();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Group 3 - contract: never {@code null}, always an {@code Optional<String>} mirroring the model.
     */
    @Test
    void test_GetSystem_Contract_NeverReturnsNullAndMirrorsModelValue() {
        // Given: a component with a well-known system URI.
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem("http://hl7.org/fhir/valueset");
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, component);
        // When: the focal method is invoked.
        final Optional<String> result = localAccessor.getSystem();
        // Then: the contract holds - a non-null Optional<String> whose value mirrors the element.
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isTrue();
        assertThat(result.get()).isInstanceOf(String.class);
        assertThat(result.orElse(null)).isEqualTo(component.getSystem());
        assertThat(result).isEqualTo(Optional.of(component.getSystem()));
    }

    /**
     * Group 3 - delegation: the accessor keeps a reference to the original component instance.
     */
    @Test
    void test_GetSystem_DelegatesToOriginalComponentReference() {
        // Given: an accessor built on a component that has no system yet.
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, component);
        assertThat(localAccessor.getSystem()).isEmpty();
        // When: the underlying component is mutated after construction.
        component.setSystem("http://late.bound/system");
        final Optional<String> result = localAccessor.getSystem();
        // Then: the change is visible - no snapshot/copy of the component is taken.
        assertThat(result).isPresent().contains("http://late.bound/system");
    }

    /**
     * Group 4 - robustness of the TRUE branch.
     *
     * <p>Padded whitespace, special/Unicode characters, canonical-with-version values, extremely
     * long values and scheme-less relative references must be forwarded verbatim: no trimming,
     * escaping, validation, parsing or truncation.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unusualButValidSystemValues")
    void test_GetSystem_UnusualButValidSystemValues_AreReturnedUnchanged(final String description, final String system) {
        // Given: a component holding the unusual (but legal) system value.
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(system);
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, component);
        // When: the focal method is invoked.
        final Optional<String> result = localAccessor.getSystem();
        // Then: the value is present and unchanged (same content, same length).
        assertThat(result).isPresent().contains(system);
        assertThat(result.get()).hasSize(system.length());
        assertThat(result.get()).isEqualTo(component.getSystem());
    }

    /**
     * Group 5 - the focal method dereferences the private final field {@code component}
     * without any null guard; therefore a null reference must surface as an explicit
     * {@link NullPointerException} and never as a fabricated {@code Optional.empty()}.
     */
    @Test
    void test_GetSystem_InternalComponentForcedToNull_ThrowsNullPointerException() {
        // Given: an accessor whose private final component reference is nulled out via reflection.
        final ConceptSetComponentAccessorR4 brokenAccessor = new ConceptSetComponentAccessorR4(cache, new ConceptSetComponent());
        setComponentField(brokenAccessor, null);
        // When/Then: invoking the focal method must fail loudly with an NPE.
        assertThatThrownBy(() -> brokenAccessor.getSystem()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Group 5 - passing {@code null} at construction time must not silently degrade the accessor.
     */
    @Test
    void test_Constructor_NullComponent_NeverSilentlyDegrades() {
        // Given/When: an accessor is requested with a null component.
        final ConceptSetComponentAccessorR4 candidate;
        try {
            candidate = new ConceptSetComponentAccessorR4(cache, null);
        } catch (final RuntimeException eagerRejection) {
            // Accepted: the constructor refuses the unusable accessor immediately.
            assertThat(eagerRejection).isNotNull();
            return;
        }
        // Then: if a null reference was tolerated, the focal method itself must raise an NPE.
        final ConceptSetComponentAccessorR4 target = candidate;
        assertThatThrownBy(() -> target.getSystem()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Group 5 - null-safety on the FALSE branch: a valid component whose {@code system}
     * child element is missing or whose value has been cleared yields an empty Optional
     * without raising any exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nulledSystemElements")
    void test_GetSystem_NulledSystemElement_ReturnsEmptyOptionalWithoutException(final String scenario, final ConceptSetComponent component) {
        // Given: an accessor wrapping the component with a nulled/cleared system element.
        final ConceptSetComponentAccessorR4 localAccessor = new ConceptSetComponentAccessorR4(cache, component);
        // When/Then: evaluation stays lazy and exception free, reporting absence.
        assertDoesNotThrow(() -> {
            final Optional<String> result = localAccessor.getSystem();
            assertThat(result).isNotNull().isEmpty();
        });
    }
}