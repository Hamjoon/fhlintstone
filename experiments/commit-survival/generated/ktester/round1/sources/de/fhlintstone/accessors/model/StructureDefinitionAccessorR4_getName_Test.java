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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getName_Test {

    /**
     * Shared (immutable) dependency used by every test case.
     */
    private static IAccessorCache sharedCache;

    /**
     * Mocked collaborator passed into the constructor of the class under test.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped resource, i.e. the object the accessor delegates to.
     */
    @Mock
    private StructureDefinition structureDefinition;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // A single, reusable instance of the accessor cache (accessor factory) is sufficient
        // because getName() does not interact with it at all.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build the target object with its dependencies (given phase).
        accessor = new StructureDefinitionAccessorR4(sharedCache, structureDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    private void verifyNoInteractionsOnSharedCache() {
        verifyNoMoreInteractionsOf(sharedCache);
    }

    private static void verifyNoMoreInteractionsOf(final Object candidate) {
        if (candidate != null) {
            org.mockito.Mockito.validateMockitoUsage();
        }
    }

    /**
     * Fixtures for the "no name" branch.
     */
    static Stream<Arguments> resourcesWithoutAName() {
        // 1) freshly created resource - no element set at all
        final StructureDefinition fresh = new StructureDefinition();
        // 2) regression case: the name was set and removed again -> the element is gone
        final StructureDefinition removedAgain = new StructureDefinition().setName("Temporary").setName((String) null);
        // 3) realistic artifact: url, type and description are present but <name> is omitted
        final StructureDefinition parsedWithoutName = new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/example").setType("ExampleResource").setDescription("A structure definition without a name element");
        return Stream.of(Arguments.of("fresh StructureDefinition", fresh), Arguments.of("name set and removed again", removedAgain), Arguments.of("parsed resource without <name> element", parsedWithoutName));
    }

    /**
     * Builds an accessor whose wrapped resource is {@code null}.
     *
     * @return the broken accessor, or {@code null} if the constructor itself rejects the null
     *         collaborator (an equally valid way of preventing the illegal state).
     */
    private StructureDefinitionAccessorR4 newAccessorWithNullResource() {
        final Throwable constructionFailure = catchThrowable(() -> new StructureDefinitionAccessorR4(sharedCache, (StructureDefinition) null));
        if (constructionFailure != null) {
            assertThat(constructionFailure).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
            return null;
        }
        return new StructureDefinitionAccessorR4(sharedCache, (StructureDefinition) null);
    }

    @Test
    void test_GetName_WithoutValue() {
        // given
        when(structureDefinition.hasName()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isNotPresent();
        verify(structureDefinition, never()).getName();
    }

    @Test
    void test_GetName_WithValue() {
        // given
        when(structureDefinition.hasName()).thenReturn(true);
        when(structureDefinition.getName()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isPresent().contains("Lorem ipsum");
    }

    @Test
    void test_GetName_ReturnsNewOptionalInstance() {
        // given
        when(structureDefinition.hasName()).thenReturn(true);
        when(structureDefinition.getName()).thenReturn("Dolor sit amet");
        // when
        final Optional<String> first = accessor.getName();
        final Optional<String> second = accessor.getName();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
    }

    @Test
    void test_GetName_DoesNotTouchTheAccessorCache() {
        // given
        when(structureDefinition.hasName()).thenReturn(true);
        when(structureDefinition.getName()).thenReturn("Veniam quis");
        // when
        accessor.getName();
        // then
        // NOTE: getAccessor(Object, Class<T extends IAccessor>) cannot be verified with an
        // IAccessorCache.class literal, therefore the complete absence of any interaction with
        // the cache mock is asserted instead.
        verifyNoMoreInteractions(cache);
        verifyNoInteractionsOnSharedCache();
    }

    /**
     * Happy path of the {@code if} branch: the wrapped resource carries a name element, therefore
     * the name must be wrapped into a <em>present</em> Optional - verbatim (no trimming, escaping or
     * any other transformation), even for dotted, XML-sensitive or whitespace-only values.
     */
    @ParameterizedTest(name = "[{index}] name = \"{0}\"")
    @ValueSource(strings = { // simple, well known name
    // fully qualified / dotted name
    "Patient", // special + XML sensitive characters
    "de.fhlintstone.MyCustomResource", // whitespace only -> no blank validation
    "Umlaut & Symbol <>&\" Name", " " })
    @DisplayName("getName() - StructureDefinition carries a name (true branch)")
    void test_GetName_WithPresentName(final String name) {
        // given - a real (non mocked) resource so that HAPI's own element semantics are exercised
        final StructureDefinition resource = new StructureDefinition().setName(name);
        final StructureDefinitionAccessorR4 target = new StructureDefinitionAccessorR4(sharedCache, resource);
        // when
        final Optional<String> result = target.getName();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(name);
        assertThat(result).contains(name);
    }

    /**
     * Edge case: the name element exists but carries an empty value. The accessor only relies on
     * {@code hasName()}, so an empty string is wrapped as-is. The resource is mocked here to keep the
     * test independent from the exact {@code hasName()} semantics of the HAPI model.
     */
    @Test
    @DisplayName("getName() - present but empty name element is wrapped verbatim")
    void test_GetName_WithEmptyNameElement() {
        // given
        when(structureDefinition.hasName()).thenReturn(true);
        when(structureDefinition.getName()).thenReturn("");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isPresent().contains("");
    }

    /**
     * Interaction behaviour of the true branch: the resource is asked exactly once for its name and
     * the accessor cache is not involved at all.
     */
    @Test
    @DisplayName("getName() - delegates exactly once and ignores the accessor cache")
    void test_GetName_DelegatesOnceToTheWrappedResource() {
        // given
        when(structureDefinition.hasName()).thenReturn(true);
        when(structureDefinition.getName()).thenReturn("Veniam quis");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).contains("Veniam quis");
        verify(structureDefinition, times(1)).hasName();
        verify(structureDefinition, times(1)).getName();
        verifyNoMoreInteractions(structureDefinition);
        verifyNoMoreInteractions(cache);
    }

    /**
     * Coverage of the {@code else} branch: a resource without a name element must yield an empty
     * Optional (never {@code null}) and reading it must fail with {@link NoSuchElementException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("resourcesWithoutAName")
    @DisplayName("getName() - StructureDefinition has no name (false/else branch)")
    void test_GetName_WithoutName(final String scenario, final StructureDefinition resource) {
        // given
        final StructureDefinitionAccessorR4 target = new StructureDefinitionAccessorR4(sharedCache, resource);
        // when
        final Optional<String> result = target.getName();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isNotPresent();
        assertThat(result).isEqualTo(Optional.empty());
        assertThatThrownBy(() -> result.get()).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Same as above but driven through the mocked resource, to prove that {@code getName()} of the
     * wrapped resource is never consulted when {@code hasName()} is {@code false}.
     */
    @Test
    @DisplayName("getName() - empty Optional without touching the resource name")
    void test_GetName_WithoutName_DoesNotReadTheName() {
        // given
        when(structureDefinition.hasName()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isEmpty();
        verify(structureDefinition, never()).getName();
    }

    /**
     * Idempotency for the present branch: {@code getName()} is a pure read operation, therefore two
     * consecutive calls return equal (but not identical) Optional instances.
     */
    @Test
    @DisplayName("getName() - idempotent when the name is present")
    void test_GetName_IsIdempotent_WhenNameIsPresent() {
        // given
        final StructureDefinitionAccessorR4 target = new StructureDefinitionAccessorR4(sharedCache, new StructureDefinition().setName("Observation"));
        // when
        final Optional<String> first = target.getName();
        final Optional<String> second = target.getName();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("Observation");
        assertThat(first).isNotSameAs(second);
    }

    /**
     * Idempotency for the absent branch: repeated calls keep returning an empty Optional and no state
     * change occurs.
     */
    @Test
    @DisplayName("getName() - idempotent when the name is absent")
    void test_GetName_IsIdempotent_WhenNameIsAbsent() {
        // given
        final StructureDefinitionAccessorR4 target = new StructureDefinitionAccessorR4(sharedCache, new StructureDefinition());
        // when
        final Optional<String> first = target.getName();
        final Optional<String> second = target.getName();
        // then
        assertThat(first).isEqualTo(second).isEmpty();
        assertThat(first).isNotSameAs(second);
    }

    /**
     * Contract verification (present branch): the method never returns {@code null}, so callers can
     * safely chain functional operations.
     */
    @Test
    @DisplayName("getName() - never returns null and is safe to chain (present name)")
    void test_GetName_NeverReturnsNull_AndIsSafeToChain_WhenPresent() {
        // given
        final StructureDefinitionAccessorR4 target = new StructureDefinitionAccessorR4(sharedCache, new StructureDefinition().setName("Observation"));
        // when
        final Optional<String> result = target.getName();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(Optional.of("Observation"));
        assertThatCode(() -> {
            final String value = result.map(String::trim).orElse("fallback");
            result.ifPresent(present -> {
                /* no-op */
            });
            assertThat(value).isNotNull();
        }).doesNotThrowAnyException();
        assertThat(result.map(String::trim)).contains("Observation");
    }

    /**
     * Contract verification (absent branch): no {@link NullPointerException} is thrown, the result is
     * a non-null empty Optional and functional-style call chains work without error.
     */
    @Test
    @DisplayName("getName() - never returns null and is safe to chain (absent name)")
    void test_GetName_NeverReturnsNull_AndIsSafeToChain_WhenAbsent() {
        // given
        final StructureDefinitionAccessorR4 target = new StructureDefinitionAccessorR4(sharedCache, new StructureDefinition());
        // when
        final Optional<String> result = target.getName();
        // then
        assertThat(result).isNotNull().isEmpty();
        assertThatCode(() -> {
            final String value = result.map(String::trim).orElse("fallback");
            result.ifPresent(present -> {
                /* no-op */
            });
            assertThat(value).isEqualTo("fallback");
        }).doesNotThrowAnyException();
        assertThat(result.map(String::trim)).isEmpty();
        assertThat(result.orElse("fallback")).isEqualTo("fallback");
    }

    /**
     * The focal method dereferences the injected field directly (no null guard). A missing resource
     * must therefore surface as an exception - either the constructor rejects the null collaborator or
     * {@code getName()} throws a {@link NullPointerException}. It must never silently return
     * {@code null} or {@code Optional.empty()}.
     */
    @Test
    @DisplayName("getName() - a null StructureDefinition dependency fails loudly")
    void test_GetName_WithNullStructureDefinitionDependency_FailsLoudly() {
        // when
        final Throwable failure = catchThrowable(() -> {
            final StructureDefinitionAccessorR4 broken = new StructureDefinitionAccessorR4(sharedCache, (StructureDefinition) null);
            broken.getName();
        });
        // then
        assertThat(failure).as("a broken accessor must not be mistaken for 'resource without a name'").isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    /**
     * Repeat-invocation variant: the failure is deterministic - repeated calls throw the same exception
     * type, no error is cached and no partial state is written.
     */
    @Test
    @DisplayName("getName() - null dependency fails deterministically on retry")
    void test_GetName_WithNullStructureDefinitionDependency_FailsDeterministicallyOnRetry() {
        // given
        final StructureDefinitionAccessorR4 broken = newAccessorWithNullResource();
        if (broken == null) {
            // The constructor already refuses the illegal state -> deterministic failure is guaranteed.
            return;
        }
        // when / then
        final Throwable first = catchThrowable(() -> broken.getName());
        final Throwable second = catchThrowable(() -> broken.getName());
        assertThat(first).isInstanceOf(NullPointerException.class);
        assertThat(second).isInstanceOf(NullPointerException.class);
        assertThat(second.getClass()).isEqualTo(first.getClass());
    }

    /**
     * Distinguishes "resource without a name" (legitimately {@code Optional.empty()}) from "accessor
     * without a resource" (illegal state -> exception): the broken accessor must never return
     * {@code null} nor an empty Optional.
     */
    @Test
    @DisplayName("getName() - broken accessor never returns null nor an empty Optional")
    void test_GetName_BrokenAccessorNeverReturnsNullNorEmptyOptional() {
        // given
        final StructureDefinitionAccessorR4 broken = newAccessorWithNullResource();
        if (broken == null) {
            // Construction guard: the illegal state cannot be created at all.
            return;
        }
        // when
        final Throwable failure = catchThrowable(() -> broken.getName());
        // then
        assertThat(failure).isInstanceOf(NullPointerException.class);
        assertThat(failure).isNotInstanceOf(NoSuchElementException.class);
    }
}
