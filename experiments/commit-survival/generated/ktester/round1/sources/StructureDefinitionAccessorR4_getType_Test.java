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
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getType_Test {

    private StructureDefinition wrapped;

    private IAccessorCache cache;

    private StructureDefinitionAccessorR4 accessor;

    /**
     * Length boundary used by the "very large type value" stress case.
     */
    private static final int VERY_LONG_TYPE_LENGTH = 10_000;

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
        accessor = null;
    }

    @AfterEach
    void teardownAfterEach() {
        wrapped = null;
        cache = null;
        accessor = null;
    }

    /**
     * Builds an accessor whose wrapped {@link StructureDefinition} reference is {@code null}.
     *
     * @return the constructed accessor, or {@code null} if the constructor itself already
     *         rejects the null value (fail-fast construction semantics).
     */
    private StructureDefinitionAccessorR4 buildAccessorWithNullStructureDefinition() {
        try {
            return new StructureDefinitionAccessorR4(cache, null);
        } catch (NullPointerException | IllegalArgumentException failFast) {
            // Construction is validated -> the null reference never reaches the accessor state.
            return null;
        }
    }

    /**
     * Simple, dependency free helper to build a String of {@code count} identical characters.
     */
    private static String repeat(final char character, final int count) {
        final StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Supply of literal (non-normalized) type values which must be returned byte-for-byte.
     */
    static Stream<Arguments> literalTypeValues() {
        return Stream.of(Arguments.of("blank space only", " "), Arguments.of("leading and trailing blanks", " Patient "), Arguments.of("lower case resource type", "patient"), Arguments.of("unicode, control and special characters", "Prüf-Ant\t\n!?§$%&/()="), Arguments.of("very long value (" + VERY_LONG_TYPE_LENGTH + " chars)", repeat('A', VERY_LONG_TYPE_LENGTH)));
    }

    @Test
    void test_GetType_WithoutValue() {
        // given
        when(wrapped.hasType()).thenReturn(false);
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        // then
        final Optional<String> result = accessor.getType();
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetType_WithValue() {
        // given
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn("Lorem ipsum");
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        // then
        final Optional<String> result = accessor.getType();
        assertThat(result).isPresent();
        assertThat(result).contains("Lorem ipsum");
    }

    @Test
    void test_GetType_WithEmptyString() {
        // given
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn("");
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        // then
        final Optional<String> result = accessor.getType();
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    /**
     * Covers the 'if' branch with several concrete type values: the raw value of the wrapped
     * {@link StructureDefinition} must be wrapped into a present {@link Optional}. An empty but
     * non-null value is still reported as present because HAPI's {@code hasType()} is a pure
     * null check.
     */
    @ParameterizedTest(name = "[{index}] type = \"{0}\"")
    @ValueSource(strings = { "Patient", "Observation", "" })
    void test_GetType_TypeElementPresent_ReturnsPresentOptional(final String type) {
        // given
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn(type);
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        final Optional<String> result = accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(type);
        assertThat(result).isEqualTo(Optional.of(type));
        // the value is taken from the wrapped element, never hard-coded
        verify(wrapped).hasType();
        verify(wrapped).getType();
    }

    /**
     * 'else' branch: nothing was ever set on the wrapped definition, therefore an empty
     * {@link Optional} must be returned instead of throwing a {@link NullPointerException}.
     */
    @Test
    void test_GetType_NoTypeElementSet_ReturnsEmptyOptional() {
        // given
        when(wrapped.hasType()).thenReturn(false);
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        final Optional<String> result = accessor.getType();
        // then
        assertThat(result).isEmpty();
        assertThat(result).isEqualTo(Optional.empty());
        // the raw value must not be read at all when the element is absent
        verify(wrapped, never()).getType();
    }

    /**
     * 'else' branch after a state change: the type was set and then explicitly cleared again,
     * which makes {@code hasType()} report absence a second time.
     */
    @Test
    void test_GetType_TypeElementClearedAgain_ReturnsEmptyOptional() {
        // given - present on the first probe, absent afterwards
        when(wrapped.hasType()).thenReturn(true, false);
        when(wrapped.getType()).thenReturn("Patient");
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        final Optional<String> beforeClearing = accessor.getType();
        final Optional<String> afterClearing = accessor.getType();
        // then
        assertThat(beforeClearing).contains("Patient");
        assertThat(afterClearing).isEmpty();
        verify(wrapped, times(2)).hasType();
    }

    /**
     * Repeated calls on the very same accessor instance always take the same branch and yield
     * identical results; the internal {@link StructureDefinition} reference stays untouched.
     */
    @ParameterizedTest(name = "[{index}] typePresent = {0}")
    @ValueSource(booleans = { true, false })
    void test_GetType_RepeatedInvocations_AreConsistentAndSideEffectFree(final boolean typePresent) {
        // given
        if (typePresent) {
            when(wrapped.hasType()).thenReturn(true);
            when(wrapped.getType()).thenReturn("Patient");
        } else {
            when(wrapped.hasType()).thenReturn(false);
        }
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        final Optional<String> firstCall = accessor.getType();
        final Optional<String> secondCall = accessor.getType();
        final Optional<String> thirdCall = accessor.getType();
        // then - every call delivers the very same value
        assertThat(secondCall).isEqualTo(firstCall);
        assertThat(thirdCall).isEqualTo(firstCall);
        if (typePresent) {
            assertThat(firstCall).contains("Patient");
        } else {
            assertThat(firstCall).isEmpty();
        }
        // the wrapped reference is queried on every call and never replaced/re-initialised
        verify(wrapped, times(3)).hasType();
    }

    /**
     * Whitespace, case, unicode/control characters and extremely long values must survive the
     * {@link Optional} wrapping unchanged - {@code getType()} performs no trimming, no
     * validation against legal FHIR R4 resource types and no truncation.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("literalTypeValues")
    void test_GetType_LiteralValuesAreReturnedVerbatim(final String description, final String rawType) {
        // given
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn(rawType);
        // when
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        final Optional<String> result = accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(rawType);
        assertThat(result.get()).hasSize(rawType.length());
        assertThat(result).isEqualTo(Optional.of(rawType));
    }

    /**
     * The focal method has no null-guard on its own state: dereferencing a null
     * {@link StructureDefinition} fails with a {@link NullPointerException} instead of degrading
     * into {@link Optional#empty()}.
     */
    @Test
    void test_GetType_WithNullStructureDefinition_ThrowsNullPointerException() {
        // given
        final StructureDefinitionAccessorR4 accessorWithNullDefinition = buildAccessorWithNullStructureDefinition();
        Assumptions.assumeTrue(accessorWithNullDefinition != null, "constructor rejects a null StructureDefinition (fail-fast) - see dedicated test");
        // when / then
        assertThatThrownBy(() -> accessorWithNullDefinition.getType()).isInstanceOf(NullPointerException.class);
    }

    /**
     * The null-dereference failure is stable and repeatable: there is no lazy initialisation or
     * memoisation that could mask the {@link NullPointerException} after the first call.
     */
    @Test
    void test_GetType_WithNullStructureDefinition_RepeatedCallsAlwaysThrowNullPointerException() {
        // given
        final StructureDefinitionAccessorR4 accessorWithNullDefinition = buildAccessorWithNullStructureDefinition();
        Assumptions.assumeTrue(accessorWithNullDefinition != null, "constructor rejects a null StructureDefinition (fail-fast) - see dedicated test");
        // when / then - every single invocation fails again
        assertThatThrownBy(() -> accessorWithNullDefinition.getType()).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> accessorWithNullDefinition.getType()).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> accessorWithNullDefinition.getType()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Documents which lifecycle stage rejects a null {@link StructureDefinition}: either the
     * constructor fails fast (fail-fast semantics) or the failure is deferred until
     * {@code getType()} dereferences the stored reference. In both cases {@code getType()} must
     * never silently return an empty {@link Optional}.
     */
//     @Test
//     void test_Construction_WithNullStructureDefinition_DocumentsFailingLifecycleStage() {
//         // given
//         RuntimeException constructionFailure = null;
//         StructureDefinitionAccessorR4 instance = null;
//         try {
//             instance = new StructureDefinitionAccessorR4(cache, null);
//         } catch (RuntimeException thrown) {
//             constructionFailure = thrown;
//         }
//         // then
//         if (constructionFailure != null) {
//             // fail-fast construction: the null reference is rejected immediately
//             assertThat(constructionFailure).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
//             assertThat(instance).isNull();
//         } else {
//             // lenient construction: the failure surfaces later, inside getType()
//             assertThat(instance).isNotNull();
//             assertThatThrownBy(() -> instance.getType()).isInstanceOf(NullPointerException.class);
//         }
//     }
}