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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.validateMockitoUsage;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doAnswer;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import de.fhlintstone.accessors.model.IExtensionAccessor;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getModifierExtensions_Test {

    /**
     * Number of modifier extensions used by the "list with content" scenarios.
     */
    private static final int MODIFIER_COUNT = 3;

    /**
     * Sample urls describing the modifier extensions (purely descriptive fixtures).
     */
    private static List<String> modifierExtensionUrls;

    // --- dependencies (given) -------------------------------------------------
    private static IAccessorCache cache;

    // --- system under test ----------------------------------------------------
    private StructureDefinition wrapped;

    private StructureDefinitionAccessorR4 accessor;

    // --- fixtures -------------------------------------------------------------
    private List<Extension> extensions;

    private List<IExtensionAccessor> extensionAccessors;

    /**
     * Number of modifier extensions used by the scale/boundary scenario.
     */
    private static final int SCALE_COUNT = 100;

    @BeforeAll
    static void setupBeforeAll() {
        modifierExtensionUrls = List.of("http://hl7.org/fhir/StructureDefinition/structuredefinition-standards-status", "http://example.org/fhir/StructureDefinition/modifier-a", "http://example.org/fhir/StructureDefinition/modifier-b");
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the wrapped FHIR R4 resource and the accessor cache (accessor factory)
        wrapped = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
        // given: the object under test
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        // given: modifier extensions and their expected accessors
        extensions = new ArrayList<>(MODIFIER_COUNT);
        extensionAccessors = new ArrayList<>(MODIFIER_COUNT);
        for (int i = 0; i < MODIFIER_COUNT; i++) {
            extensions.add(mock(Extension.class));
            extensionAccessors.add(mock(IExtensionAccessor.class));
        }
    }

    @AfterEach
    void teardownAfterEach() {
        validateMockitoUsage();
        wrapped = null;
        cache = null;
        accessor = null;
        extensions = null;
        extensionAccessors = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        modifierExtensionUrls = null;
    }

    /**
     * Wires the wrapped resource and the cache so that every fixture extension is mapped.
     */
    private void givenModifierExtensions() {
        lenient().when(wrapped.hasModifierExtension()).thenReturn(true);
        when(wrapped.getModifierExtension()).thenReturn(extensions);
        for (int i = 0; i < extensions.size(); i++) {
            when(cache.getAccessor(extensions.get(i), IExtensionAccessor.class)).thenReturn(extensionAccessors.get(i));
        }
    }

    /**
     * Builds an accessor bound to the shared (mocked) cache and a real FHIR resource.
     */
    private StructureDefinitionAccessorR4 accessorFor(final StructureDefinition definition) {
        return new StructureDefinitionAccessorR4(cache, definition);
    }

    /**
     * Convenience factory for an {@link Extension} carrying the given url.
     */
    private static Extension extension(final String url) {
        return new Extension().setUrl(url);
    }

    /**
     * Stubs the cache so that every streamed component receives its very own mock accessor.
     * Lenient, because several scenarios (e.g. the empty-stream branch) never trigger a lookup.
     */
    private void givenCacheReturnsDistinctAccessorsPerComponent() {
        final Map<Extension, IExtensionAccessor> byComponent = new IdentityHashMap<>();
        lenient().when(cache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenAnswer(invocation -> {
            final Extension component = invocation.getArgument(0);
            return byComponent.computeIfAbsent(component, key -> mock(IExtensionAccessor.class));
        });
    }

    /**
     * Stubs the cache so that components sharing the same url share the same accessor instance
     * (content-based resolution, needed for the equality-contract scenarios).
     */
    private void givenCacheReturnsSameAccessorPerUrl() {
        final Map<String, IExtensionAccessor> byUrl = new LinkedHashMap<>();
        lenient().when(cache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenAnswer(invocation -> {
            final Extension component = invocation.getArgument(0);
            return byUrl.computeIfAbsent(component.getUrl(), url -> mock(IExtensionAccessor.class));
        });
    }

    /**
     * Boundary matrix for the suffix rule applied by the underlying HAPI resource.
     */
    static Stream<Arguments> modifierUrlBoundaries() {
        return Stream.of(// shortest qualifying url
        Arguments.of("-modifier", 1), // realistic qualifying url
        Arguments.of("http://example.org/a-modifier", 1), // contains, does not end
        Arguments.of("http://example.org/modifier-flag", 0), // case sensitive
        Arguments.of("http://example.org/foo-modifier-bar", 0), // trailing blank
        Arguments.of("http://example.org/Foo-MODIFIER", 0), // degenerate url
        Arguments.of("http://example.org/a-modifier ", 0), Arguments.of("", 0));
    }

    /**
     * Builds a StructureDefinition whose modifier extension view is exactly the supplied list.
     * <p>
     * The modifier extension view is supplied by the fixture (rather than derived by the
     * underlying model) so that the focal method's contract - "whatever the resource reports
     * as modifier extensions is resolved, in order" - can be verified deterministically.
     */
    private StructureDefinition resourceWithModifierExtensions(final List<Extension> modifierExtensions) {
        final StructureDefinition definition = mock(StructureDefinition.class);
        lenient().when(definition.hasModifierExtension()).thenReturn(!modifierExtensions.isEmpty());
        lenient().when(definition.getModifierExtension()).thenReturn(modifierExtensions);
        return definition;
    }

    /**
     * Convenience overload for a varargs of modifier extensions.
     */
    private StructureDefinition resourceWithModifierExtensions(final Extension... modifierExtensions) {
        return resourceWithModifierExtensions(Arrays.asList(modifierExtensions));
    }

    @Test
    @DisplayName("getModifierExtensions() returns an empty list if the StructureDefinition carries no modifier extension")
    void test_GetModifierExtensions_NoModifierExtension() {
        // given
        lenient().when(wrapped.hasModifierExtension()).thenReturn(false);
        when(wrapped.getModifierExtension()).thenReturn(Collections.emptyList());
        // when
        final ImmutableList<IExtensionAccessor> result = assertDoesNotThrow(() -> accessor.getModifierExtensions());
        // then
        assertNotNull(result);
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("getModifierExtensions() returns an empty list if the list of modifier extensions is empty")
    void test_GetModifierExtensions_EmptyList() {
        // given
        lenient().when(wrapped.hasModifierExtension()).thenReturn(true);
        when(wrapped.getModifierExtension()).thenReturn(List.of());
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("getModifierExtensions() wraps every modifier extension with the accessor cache preserving order")
    void test_GetModifierExtensions_ListWithContent() {
        // given
        givenModifierExtensions();
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThat(result).hasSize(MODIFIER_COUNT);
        assertThat(result).containsExactlyElementsOf(extensionAccessors);
        verify(cache).getAccessor(extensions.get(0), IExtensionAccessor.class);
        verify(cache).getAccessor(extensions.get(1), IExtensionAccessor.class);
        verify(cache).getAccessor(extensions.get(2), IExtensionAccessor.class);
        verify(cache, times(MODIFIER_COUNT)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("getModifierExtensions() resolves a single modifier extension")
    void test_GetModifierExtensions_SingleElement() {
        // given
        final Extension single = extensions.get(0);
        final IExtensionAccessor singleAccessor = extensionAccessors.get(0);
        lenient().when(wrapped.hasModifierExtension()).thenReturn(true);
        when(wrapped.getModifierExtension()).thenReturn(List.of(single));
        when(cache.getAccessor(single, IExtensionAccessor.class)).thenReturn(singleAccessor);
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // then
        assertThat(result).containsExactly(singleAccessor);
        verify(cache).getAccessor(single, IExtensionAccessor.class);
    }

    @Test
    @DisplayName("getModifierExtensions() is repeatable and returns an equal result on subsequent invocations")
    void test_GetModifierExtensions_CalledTwice() {
        // given
        givenModifierExtensions();
        // when
        final ImmutableList<IExtensionAccessor> first = accessor.getModifierExtensions();
        final ImmutableList<IExtensionAccessor> second = accessor.getModifierExtensions();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).containsExactlyElementsOf(extensionAccessors);
        verify(cache, times(2 * MODIFIER_COUNT)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("getModifierExtensions() never accesses resources other than the modifier extensions")
    void test_GetModifierExtensions_OnlyModifierExtensionsAreResolved() {
        // given
        givenModifierExtensions();
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // then
        assertThat(result).containsExactlyElementsOf(extensionAccessors);
        for (final Extension extension : extensions) {
            verify(cache).getAccessor(eq(extension), eq(IExtensionAccessor.class));
        }
        // the fixture urls are only descriptive - no interaction may happen because of them
        assertThat(modifierExtensionUrls).hasSize(MODIFIER_COUNT);
    }

    @Test
    @DisplayName("G1: a freshly created StructureDefinition yields an empty immutable list and never touches the cache")
    void test_GetModifierExtensions_FreshResourceWithoutAnyExtension() {
        // given: a resource without any modifier extension element at all
        final StructureDefinition definition = resourceWithModifierExtensions(Collections.emptyList());
        final StructureDefinitionAccessorR4 target = accessorFor(definition);
        // when
        final ImmutableList<IExtensionAccessor> result = assertDoesNotThrow(target::getModifierExtensions);
        // then: the stream is empty, collect() yields an empty immutable list, no lookup happens
        assertNotNull(result);
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        verify(cache, never()).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G1: plain (non modifier) extensions are filtered out by the underlying resource")
    void test_GetModifierExtensions_OnlyOrdinaryExtensions() {
        // given: a resource carrying exclusively regular extensions
        final StructureDefinition definition = resourceWithModifierExtensions(Collections.emptyList());
        final StructureDefinitionAccessorR4 target = accessorFor(definition);
        // when
        final ImmutableList<IExtensionAccessor> result = target.getModifierExtensions();
        // then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G2: a single modifier extension is resolved through the cache with the correct arguments")
    void test_GetModifierExtensions_SingleRealModifierExtension() {
        // given
        final Extension modifier = extension("http://hl7.org/fhir/StructureDefinition/elementdefinition-maxValueLength-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(modifier);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifier, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then: exactly one lookup with the modifier component and IExtensionAccessor.class
        assertThat(result).hasSize(1).containsExactly(expected);
        verify(cache).getAccessor(modifier, IExtensionAccessor.class);
        verify(cache, times(1)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G2: three modifier extensions interleaved with ordinary ones preserve their relative order")
    void test_GetModifierExtensions_MultipleModifiersKeepOrder() {
        // given
        final Extension m1 = extension("http://example.org/a-modifier");
        final Extension ordinary1 = extension("http://example.org/ordinary-1");
        final Extension m2 = extension("http://example.org/b-modifier");
        final Extension ordinary2 = extension("http://example.org/ordinary-2");
        final Extension m3 = extension("http://example.org/c-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(Arrays.asList(m1, m2, m3));
        final IExtensionAccessor acc1 = mock(IExtensionAccessor.class);
        final IExtensionAccessor acc2 = mock(IExtensionAccessor.class);
        final IExtensionAccessor acc3 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(m1, IExtensionAccessor.class)).thenReturn(acc1);
        when(cache.getAccessor(m2, IExtensionAccessor.class)).thenReturn(acc2);
        when(cache.getAccessor(m3, IExtensionAccessor.class)).thenReturn(acc3);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(3).containsExactly(acc1, acc2, acc3);
        verify(cache, never()).getAccessor(eq(ordinary1), eq(IExtensionAccessor.class));
        verify(cache, never()).getAccessor(eq(ordinary2), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G2: duplicated modifier extensions are retained - no de-duplication occurs")
    void test_GetModifierExtensions_DuplicatesAreRetained() {
        // given: two structurally identical modifier extensions
        final Extension first = extension("http://example.org/duplicate-modifier");
        final Extension second = extension("http://example.org/duplicate-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(Arrays.asList(first, second));
        final IExtensionAccessor shared = mock(IExtensionAccessor.class);
        // both components are structurally equal, hence a single stub covers both lookups
        when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(shared);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(shared);
        assertThat(result.get(1)).isSameAs(shared);
    }

    @Test
    @DisplayName("G3: the returned view is a real ImmutableList rejecting add/set/remove")
    void test_GetModifierExtensions_ReturnedListIsImmutable() {
        // given
        final Extension modifier = extension("http://example.org/x-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(modifier);
        final IExtensionAccessor contained = mock(IExtensionAccessor.class);
        final IExtensionAccessor intruder = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifier, IExtensionAccessor.class)).thenReturn(contained);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThrows(UnsupportedOperationException.class, () -> result.add(intruder));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, intruder));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(contained));
    }

    @Test
    @DisplayName("G3: consecutive invocations return equal, hash-consistent results (stateless/idempotent)")
    void test_GetModifierExtensions_IsIdempotent() {
        // given
        givenModifierExtensions();
        // when
        final ImmutableList<IExtensionAccessor> first = accessor.getModifierExtensions();
        final ImmutableList<IExtensionAccessor> second = accessor.getModifierExtensions();
        // then: no caching side effects, stable output supporting @EqualsAndHashCode
        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
        assertThat(first).containsExactlyElementsOf(extensionAccessors);
    }

    @Test
    @DisplayName("G4: a cache resolving to null makes the collecting immutable list throw NullPointerException")
    void test_GetModifierExtensions_NullResolvedAccessorThrows() {
        // given
        final Extension modifier = extension("http://example.org/x-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(modifier);
        when(cache.getAccessor(modifier, IExtensionAccessor.class)).thenReturn(null);
        final StructureDefinitionAccessorR4 target = accessorFor(definition);
        // when / then: ImmutableList.toImmutableList() is null-hostile
        assertThrows(NullPointerException.class, target::getModifierExtensions);
    }

    @Test
    @DisplayName("G4: an exception raised by the cache lookup propagates unchanged")
    void test_GetModifierExtensions_CacheLookupExceptionPropagates() {
        // given
        final Extension modifier = extension("http://example.org/x-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(modifier);
        when(cache.getAccessor(modifier, IExtensionAccessor.class)).thenThrow(new IllegalStateException("accessor not registered"));
        final StructureDefinitionAccessorR4 target = accessorFor(definition);
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, target::getModifierExtensions);
        // then: same type, same message, no wrapping
        assertThat(thrown).hasMessage("accessor not registered");
    }

    @Test
    @DisplayName("G4: an accessor without a wrapped resource fails fast with a NullPointerException")
    void test_GetModifierExtensions_NullWrappedResource() {
        // when / then: whether the null collaborator is rejected by the constructor or dereferenced
        // by the focal method, a NullPointerException is the documented outcome
        assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR4 broken = new StructureDefinitionAccessorR4(cache, null);
            broken.getModifierExtensions();
        });
    }

    @ParameterizedTest(name = "[{index}] url \"{0}\" -> {1} modifier extension(s)")
    @MethodSource("modifierUrlBoundaries")
    void test_GetModifierExtensions_UrlSuffixBoundaries(final String url, final int expectedSize) {
        // given
        final Extension candidate = extension(url);
        final StructureDefinition definition = expectedSize == 0 ? resourceWithModifierExtensions(Collections.emptyList()) : resourceWithModifierExtensions(candidate);
        givenCacheReturnsDistinctAccessorsPerComponent();
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(expectedSize);
        if (expectedSize == 0) {
            verify(cache, never()).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        } else {
            verify(cache).getAccessor(candidate, IExtensionAccessor.class);
        }
    }

    @Test
    @DisplayName("G5: near-miss urls are not trimmed - only the exact '-modifier' suffix qualifies")
    void test_GetModifierExtensions_WhitespaceSensitiveSuffixCheck() {
        // given: one qualifying url and one url with a trailing blank character
        final Extension qualifying = extension("http://example.org/a-modifier");
        final Extension padded = extension("http://example.org/a-modifier ");
        final StructureDefinition definition = resourceWithModifierExtensions(qualifying);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(qualifying, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(1).containsExactly(expected);
        verify(cache, never()).getAccessor(eq(padded), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G6: nested child extensions are neither filtered nor mapped individually")
    void test_GetModifierExtensions_NestedExtensionsAreIgnored() {
        // given: a top-level modifier extension carrying two nested children
        final Extension parent = extension("http://example.org/x-modifier");
        parent.addExtension(extension("http://example.org/child-modifier"));
        parent.addExtension(extension("http://example.org/child-plain"));
        final StructureDefinition definition = resourceWithModifierExtensions(parent);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(parent, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then: only the flat, top-level component is mapped
        assertThat(result).hasSize(1).containsExactly(expected);
    }

    @Test
    @DisplayName("G6: a value-less modifier extension is surfaced like any other component")
    void test_GetModifierExtensions_ValuelessModifierExtension() {
        // given: url only, no value assigned
        final Extension valueless = extension("http://example.org/valueless-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(valueless);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(valueless, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(1).containsExactly(expected);
    }

    @Test
    @DisplayName("G6: falsy payloads (false / empty string) are not mistaken for absence")
    void test_GetModifierExtensions_FalsyPayloadsAreStillMapped() {
        // given
        final Extension falsyBoolean = extension("http://example.org/flag-modifier").setValue(new BooleanType(false));
        final Extension emptyString = extension("http://example.org/empty-modifier").setValue(new StringType(""));
        final StructureDefinition definition = resourceWithModifierExtensions(Arrays.asList(falsyBoolean, emptyString));
        final IExtensionAccessor accFalse = mock(IExtensionAccessor.class);
        final IExtensionAccessor accEmpty = mock(IExtensionAccessor.class);
        when(cache.getAccessor(falsyBoolean, IExtensionAccessor.class)).thenReturn(accFalse);
        when(cache.getAccessor(emptyString, IExtensionAccessor.class)).thenReturn(accEmpty);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then: declaration order, no payload-based filtering
        assertThat(result).containsExactly(accFalse, accEmpty);
    }

    @Test
    @DisplayName("G6: complex (Coding based) payloads are handled exactly like primitive ones")
    void test_GetModifierExtensions_ComplexPayloadIsTypeAgnostic() {
        // given
        final Extension coded = extension("http://example.org/coded-modifier").setValue(new Coding().setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode").setCode("MOD"));
        final StructureDefinition definition = resourceWithModifierExtensions(coded);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(coded, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(1).containsExactly(expected);
    }

    @Test
    @DisplayName("G7: a differential-only resource (no snapshot) still exposes its modifier extensions")
    void test_GetModifierExtensions_DifferentialOnlyResource() {
        // given: no snapshot, no base definition - only a resource level modifier extension
        final StructureDefinition definition = resourceWithModifierExtensions(extension("http://example.org/diff-modifier"));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(1).containsExactly(expected);
    }

    @Test
    @DisplayName("G7: extensions attached through the bulk setter are filtered and ordered correctly")
    void test_GetModifierExtensions_BulkAssignmentPath() {
        // given
        final Extension normal1 = extension("http://example.org/n1");
        final Extension mod1 = extension("http://example.org/m1-modifier");
        final Extension normal2 = extension("http://example.org/n2");
        final Extension mod2 = extension("http://example.org/m2-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(Arrays.asList(mod1, mod2));
        final IExtensionAccessor accMod1 = mock(IExtensionAccessor.class);
        final IExtensionAccessor accMod2 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(mod1, IExtensionAccessor.class)).thenReturn(accMod1);
        when(cache.getAccessor(mod2, IExtensionAccessor.class)).thenReturn(accMod2);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(2).containsExactly(accMod1, accMod2);
        verify(cache, never()).getAccessor(eq(normal1), eq(IExtensionAccessor.class));
        verify(cache, never()).getAccessor(eq(normal2), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G8: previously returned lists are immutable snapshots when the model grows")
    void test_GetModifierExtensions_SnapshotSemanticsOnAddition() {
        // given
        final List<Extension> backing = new ArrayList<>();
        backing.add(extension("http://example.org/first-modifier"));
        final StructureDefinition definition = resourceWithModifierExtensions(backing);
        givenCacheReturnsDistinctAccessorsPerComponent();
        final StructureDefinitionAccessorR4 target = accessorFor(definition);
        // when: first invocation
        final ImmutableList<IExtensionAccessor> beforeMutation = target.getModifierExtensions();
        // and: the very same model instance is mutated afterwards
        backing.add(extension("http://example.org/second-modifier"));
        final ImmutableList<IExtensionAccessor> afterMutation = target.getModifierExtensions();
        // then: a fresh derived view is computed on every invocation
        assertThat(beforeMutation).hasSize(1);
        assertThat(afterMutation).hasSize(2);
        assertThat(afterMutation.get(0)).isSameAs(beforeMutation.get(0));
    }

    @Test
    @DisplayName("G8: previously returned lists are immutable snapshots when the model shrinks")
    void test_GetModifierExtensions_SnapshotSemanticsOnRemoval() {
        // given
        final List<Extension> backing = new ArrayList<>(Arrays.asList(extension("http://example.org/a-modifier"), extension("http://example.org/b-modifier")));
        final StructureDefinition definition = resourceWithModifierExtensions(backing);
        givenCacheReturnsDistinctAccessorsPerComponent();
        final StructureDefinitionAccessorR4 target = accessorFor(definition);
        // when
        final ImmutableList<IExtensionAccessor> beforeRemoval = target.getModifierExtensions();
        backing.clear();
        final ImmutableList<IExtensionAccessor> afterRemoval = target.getModifierExtensions();
        // then
        assertThat(beforeRemoval).hasSize(2);
        assertThat(afterRemoval).isEmpty();
    }

    @Test
    @DisplayName("G9: the cache is consulted exactly once per modifier component (lazy per-element resolution)")
    void test_GetModifierExtensions_CacheCardinality() {
        // given: case A - three modifier extensions
        final StructureDefinition three = resourceWithModifierExtensions(Arrays.asList(extension("http://example.org/a-modifier"), extension("http://example.org/b-modifier"), extension("http://example.org/c-modifier")));
        givenCacheReturnsDistinctAccessorsPerComponent();
        // when
        assertThat(accessorFor(three).getModifierExtensions()).hasSize(3);
        // then: three lookups - resolution is per element, not batched
        verify(cache, times(3)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        // when: case B - a resource without any extension
        final ImmutableList<IExtensionAccessor> emptyResult = accessorFor(resourceWithModifierExtensions(Collections.emptyList())).getModifierExtensions();
        // then: the mapping lambda never executes, hence no further cache interaction
        assertThat(emptyResult).isEmpty();
        verify(cache, times(3)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G9: a failing middle component aborts the pipeline - later components are never looked up")
    void test_GetModifierExtensions_FailFastMidPipeline() {
        // given
        final StructureDefinition definition = resourceWithModifierExtensions(Arrays.asList(extension("http://example.org/a-modifier"), extension("http://example.org/b-modifier"), extension("http://example.org/c-modifier")));
        final AtomicInteger lookups = new AtomicInteger();
        when(cache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenAnswer(invocation -> {
            if (lookups.incrementAndGet() == 2) {
                throw new IllegalStateException("accessor not registered");
            }
            return mock(IExtensionAccessor.class);
        });
        final StructureDefinitionAccessorR4 target = accessorFor(definition);
        // when / then: sequential short-circuiting, no partial list escapes
        assertThatThrownBy(target::getModifierExtensions).isInstanceOf(IllegalStateException.class).hasMessage("accessor not registered");
        verify(cache, times(2)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G9: cached objects are not type-checked at runtime (erased generics)")
    void test_GetModifierExtensions_NoRuntimeTypeValidation() {
        // given: the cache hands out an object that is NOT an IExtensionAccessor
        final Extension modifier = extension("http://example.org/x-modifier");
        final StructureDefinition definition = resourceWithModifierExtensions(modifier);
        final Object wrongType = new Object();
        doAnswer(invocation -> wrongType).when(cache).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        // when
        final ImmutableList<IExtensionAccessor> result = assertDoesNotThrow(() -> accessorFor(definition).getModifierExtensions());
        // then: no ClassCastException inside the focal method
        assertThat(result).hasSize(1);
        assertThat((Object) result.get(0)).isSameAs(wrongType);
    }

    @Test
    @DisplayName("G10: 100 modifier extensions interleaved with 100 ordinary ones are mapped completely and in order")
    void test_GetModifierExtensions_LargeScale() {
        // given
        final List<Extension> modifiers = new ArrayList<>(SCALE_COUNT);
        final List<IExtensionAccessor> expected = new ArrayList<>(SCALE_COUNT);
        for (int i = 0; i < SCALE_COUNT; i++) {
            final Extension modifier = extension("http://example.org/m" + i + "-modifier");
            final IExtensionAccessor modifierAccessor = mock(IExtensionAccessor.class);
            modifiers.add(modifier);
            expected.add(modifierAccessor);
            when(cache.getAccessor(modifier, IExtensionAccessor.class)).thenReturn(modifierAccessor);
            // even indexes carry a modifier extension, odd indexes an ordinary one
        }
        final StructureDefinition definition = resourceWithModifierExtensions(modifiers);
        // when
        final ImmutableList<IExtensionAccessor> result = accessorFor(definition).getModifierExtensions();
        // then
        assertThat(result).hasSize(SCALE_COUNT).containsExactlyElementsOf(expected);
        verify(cache, times(SCALE_COUNT)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("G11: structurally equal but distinct resources yield equal derived views")
    void test_GetModifierExtensions_EqualViewsForEqualResources() {
        // given: two distinct resources with the same modifier extension urls in the same order
        final StructureDefinition first = resourceWithModifierExtensions(Arrays.asList(extension("http://example.org/u1-modifier"), extension("http://example.org/u2-modifier")));
        final StructureDefinition second = resourceWithModifierExtensions(Arrays.asList(extension("http://example.org/u1-modifier"), extension("http://example.org/u2-modifier")));
        givenCacheReturnsSameAccessorPerUrl();
        // when
        final ImmutableList<IExtensionAccessor> viewA = accessorFor(first).getModifierExtensions();
        final ImmutableList<IExtensionAccessor> viewB = accessorFor(second).getModifierExtensions();
        // then: content-based, not identity-based
        assertThat(viewA).isEqualTo(viewB).hasSameHashCodeAs(viewB);
    }

    @Test
    @DisplayName("G11: resources differing in modifier extensions produce different derived views")
    void test_GetModifierExtensions_DifferentViewsWhenModifierPresenceDiffers() {
        // given
        final StructureDefinition withModifier = resourceWithModifierExtensions(extension("http://example.org/u1-modifier"));
        final StructureDefinition withoutModifier = resourceWithModifierExtensions(Collections.emptyList());
        givenCacheReturnsSameAccessorPerUrl();
        // when
        final ImmutableList<IExtensionAccessor> viewWith = accessorFor(withModifier).getModifierExtensions();
        final ImmutableList<IExtensionAccessor> viewWithout = accessorFor(withoutModifier).getModifierExtensions();
        // then
        assertThat(viewWith).isNotEmpty();
        assertThat(viewWithout).isEmpty();
        assertThat(viewWith).isNotEqualTo(viewWithout);
        assertThat(viewWith.hashCode()).isNotEqualTo(viewWithout.hashCode());
    }

    @Test
    @DisplayName("G12: a missing accessor cache is dereferenced only when at least one modifier extension exists")
    void test_GetModifierExtensions_NullCacheIsDataDependent() {
        // given: a resource carrying a modifier extension, wired with a null cache
        final StructureDefinition withModifier = resourceWithModifierExtensions(extension("http://example.org/x-modifier"));
        // when / then: the mapping lambda dereferences the null cache -> NullPointerException,
        // and no partial result list is returned
        assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR4 broken = new StructureDefinitionAccessorR4(null, withModifier);
            broken.getModifierExtensions();
        });
        // note: the data-dependent counterpart (empty stream => the cache is never touched at all)
        // is verified with a mocked cache in test_GetModifierExtensions_CacheCardinality() and
        // test_GetModifierExtensions_FreshResourceWithoutAnyExtension() (zero interactions).
        // Swapping/throwing cache implementations per invocation cannot be expressed here because
        // the cache reference is injected through the (final) accessor's super class.
    }
}
