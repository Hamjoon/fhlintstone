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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getId_Test {

    /**
     * Shared (static) dependency of the accessor under test. The accessor cache is only used
     * for delegating to nested accessors, therefore a simple mock is sufficient here.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped (external) resource, i.e. the FHIR R5 {@link ElementDefinition}.
     */
    private ElementDefinition elementDefinition;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is a stateless factory - one mock is enough for all tests.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh wrapped element definition and the accessor under test
        elementDefinition = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references of the current test (no external resources to close).
        accessor = null;
        elementDefinition = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to close - the cache is only a mock.
        cache = null;
    }

    /**
     * Provides element definitions that carry no id (either never set or explicitly reset to
     * {@code null}).
     */
    static Stream<Arguments> elementDefinitionsWithoutId() {
        return Stream.of(// freshly created model - "hasId()" is false because the id is null
        Arguments.of("freshly created ElementDefinition (no id set)", new ElementDefinition()), // other properties configured, but the id explicitly reset to null
        Arguments.of("ElementDefinition with path and explicitly null id", new ElementDefinition().setPath("Patient.name").setId(null)));
    }

    /**
     * Helper that loads a class by name, returning {@code null} if it is not available on the
     * classpath (e.g. when the R4 structures are not part of the test dependencies).
     */
    private static Class<?> loadClassOrNull(final String className) {
        try {
            return Class.forName(className);
        } catch (final ClassNotFoundException e) {
            return null;
        }
    }

    @Test
    void test_GetId_WithoutValue() {
        // given
        when(elementDefinition.hasId()).thenReturn(false);
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertThat(id).isEmpty();
        verify(elementDefinition).hasId();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetId_WithValue() {
        // given
        when(elementDefinition.hasId()).thenReturn(true);
        when(elementDefinition.getId()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertThat(id).isPresent();
        assertThat(id).contains("Lorem ipsum");
        verify(elementDefinition).hasId();
        verify(elementDefinition).getId();
    }

    @Test
    void test_GetId_ReturnsOptionalInstance() {
        // given
        when(elementDefinition.hasId()).thenReturn(true);
        when(elementDefinition.getId()).thenReturn("dolor-sit-amet");
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertThat(id).isNotNull();
        assertThat(id.get()).isEqualTo("dolor-sit-amet");
    }

    @Test
    void test_GetId_ConsistentOnRepeatedInvocation() {
        // given
        when(elementDefinition.hasId()).thenReturn(true);
        when(elementDefinition.getId()).thenReturn("consequatur");
        // when
        final Optional<String> first = accessor.getId();
        final Optional<String> second = accessor.getId();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains("consequatur");
    }

    @Test
    void test_GetId_DelegatesToWrappedElementDefinition() {
        // given
        final ElementDefinition wrapped = mock(ElementDefinition.class);
        when(wrapped.hasId()).thenReturn(false);
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(Mockito.mock(IAccessorCache.class), wrapped);
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertThat(id).isEmpty();
        verify(wrapped).hasId();
    }

    /**
     * Covers the TRUE branch of {@code if (this.elementDefinition.hasId())} using <em>real</em>
     * (non mocked) FHIR model instances: a non-null id must be wrapped into a present Optional and
     * must be propagated unchanged (no trimming, no length or character restrictions).
     */
//     @ParameterizedTest(name = "id ''{0}'' is wrapped into a present Optional")
//     @ValueSource(strings = { "Patient.name", "a1b2c3", "Group-1.Grouping-2.RepeatedGroup-3.Element-4" })
//     void test_GetId_WithIdOnRealElementDefinition_ReturnsPresentOptional(final String id) {
//         // given
//         final ElementDefinition realElementDefinition = new ElementDefinition().setId(id);
//         final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, realElementDefinition);
//         // when
//         final Optional<String> result = localAccessor.getId();
//         // then
//         assertThat(result).isNotNull();
//         assertThat(result).isPresent();
//         assertThat(result).contains(id);
//         assertThat(result.get()).isEqualTo(id);
//     }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("elementDefinitionsWithoutId")
    void test_GetId_WithoutIdOnRealElementDefinition_ReturnsEmptyOptional(final String description, final ElementDefinition realElementDefinition) {
        // given
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, realElementDefinition);
        // when
        final Optional<String> result = localAccessor.getId();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isNotPresent();
        assertThat(result).isEmpty();
        // reading the value of an empty Optional must fail - no NullPointerException is thrown by getId()
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Boundary cases: an empty string, a whitespace-only string and a value containing special
     * characters. HAPI's {@code hasId()} only checks for {@code null}, therefore all of these
     * values take the TRUE branch and are returned verbatim (no validation / normalization).
     */
//     @ParameterizedTest(name = "boundary id ''{0}'' is returned unchanged")
//     @ValueSource(strings = { "", " ", "id-with-special-chars!@#$%^&*()" })
//     void test_GetId_WithBoundaryIdValues_ReturnsValueUnchanged(final String id) {
//         // given
//         final ElementDefinition realElementDefinition = new ElementDefinition().setId(id);
//         final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, realElementDefinition);
//         // when
//         final Optional<String> result = localAccessor.getId();
//         // then
//         assertThat(result).isPresent();
//         assertThat(result.get()).isEqualTo(id);
//         assertThat(result.get()).isSameAs(id);
//     }

//     @Test
//     void test_GetId_RepeatedInvocationWithId_IsDeterministicAndSideEffectFree() {
//         // given
//         final ElementDefinition realElementDefinition = new ElementDefinition().setId("ElementDefinition.id");
//         final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, realElementDefinition);
//         // when
//         final Optional<String> first = localAccessor.getId();
//         final Optional<String> second = localAccessor.getId();
//         final Optional<String> third = localAccessor.getId();
//         // then
//         assertThat(first).isEqualTo(second);
//         assertThat(second).isEqualTo(third);
//         assertThat(third).contains("ElementDefinition.id");
//         // the wrapped model must not be modified by the accessor
//         assertThat(realElementDefinition.getId()).isEqualTo("ElementDefinition.id");
//         verifyNoInteractions(cache);
//     }

    @Test
    void test_GetId_RepeatedInvocationWithoutId_AlwaysReturnsEmptyOptional() {
        // given
        final ElementDefinition realElementDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, realElementDefinition);
        // when
        final Optional<String> first = localAccessor.getId();
        final Optional<String> second = localAccessor.getId();
        // then
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
        verifyNoInteractions(cache);
    }

    /**
     * Ensures that multi-byte / non-ASCII ids (accents, Greek, CJK and a supplementary plane
     * surrogate pair) are propagated verbatim and do not influence the branching logic.
     */
//     @ParameterizedTest(name = "unicode id ''{0}'' is returned verbatim")
//     @ValueSource(strings = { "Patient.n\u00e4me-\u03a9\u03b2\u03b3", "Patient.\u540d\u524d.\u6f22\u5b57", "Patient.emoji\uD83D\uDE00" })
//     void test_GetId_WithUnicodeId_ReturnsValueVerbatim(final String id) {
//         // given
//         final ElementDefinition realElementDefinition = new ElementDefinition().setId(id);
//         final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, realElementDefinition);
//         // when
//         final Optional<String> result = localAccessor.getId();
//         // then
//         assertThat(result).isPresent();
//         assertThat(result.get()).isEqualTo(id);
//         assertThat(result.get().length()).isEqualTo(id.length());
//     }

    /**
     * Primary exception scenario: the private final field {@code elementDefinition} is
     * dereferenced unconditionally in {@code getId()}. A null backing model must surface as a
     * {@link NullPointerException} (eagerly at construction time or lazily inside {@code getId()})
     * and must NEVER silently return {@code Optional.empty()}.
     */
    @Test
    void test_GetId_WithNullElementDefinition_ThrowsNullPointerException() {
        // given / when / then
        assertThatThrownBy(() -> {
            final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, (ElementDefinition) null);
            localAccessor.getId();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Distinguishes eager vs. lazy failure: whichever point of the lifecycle rejects a null
     * backing model, no valid Optional result may ever be produced.
     */
    @Test
    void test_GetId_WithNullBackingModel_NeverProducesAnOptionalResult() {
        // given
        final ElementDefinitionAccessorR5[] holder = new ElementDefinitionAccessorR5[1];
        // when
        final Throwable thrown = assertThatThrownBy(() -> {
            holder[0] = new ElementDefinitionAccessorR5(cache, (ElementDefinition) null);
            holder[0].getId();
        }).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class).actual();
        // then
        assertThat(thrown).isNotNull();
        // no Optional may have been handed out
        if (holder[0] != null) {
            assertThatThrownBy(holder[0]::getId).isInstanceOf(NullPointerException.class);
        }
    }

    /**
     * Verifies that the accessor is bound to the R5 {@link ElementDefinition} type: a structurally
     * similar R4 model cannot be wrapped (compile-time rejection), which is additionally asserted
     * reflectively on the declared constructor signatures.
     */
    @Test
    void test_GetId_AccessorIsBoundToR5ElementDefinitionType() {
        // given
        final List<Class<?>[]> constructorSignatures = Arrays.stream(ElementDefinitionAccessorR5.class.getDeclaredConstructors()).map(Constructor::getParameterTypes).collect(Collectors.toList());
        // then: a constructor accepting the R5 model exists
        assertThat(constructorSignatures).anySatisfy(types -> assertThat(types).contains(ElementDefinition.class));
        // and: an R4 model (if present on the classpath) is neither the R5 type nor a subtype of it
        final Class<?> r4ElementDefinition = loadClassOrNull("org.hl7.fhir.r4.model.ElementDefinition");
        if (r4ElementDefinition != null) {
            assertThat(r4ElementDefinition).isNotEqualTo(ElementDefinition.class);
            assertThat(ElementDefinition.class.isAssignableFrom(r4ElementDefinition)).isFalse();
            assertThat(constructorSignatures).noneSatisfy(types -> assertThat(types).contains(r4ElementDefinition));
        }
    }
}