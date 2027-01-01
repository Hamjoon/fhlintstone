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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import java.util.ArrayList;
import java.util.Arrays;
import org.hl7.fhir.r4b.model.ElementDefinition;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;

@ExtendWith(MockitoExtension.class)
class ElementTypeRefComponentAccessorR4B_getProfile_Test {

    /**
     * Shared, read-only fixture data usable from all test instances.
     */
    private static String[] profiles;

    /**
     * Dependencies of the class under test.
     */
    private IAccessorCache cache;

    /**
     * The wrapped (external) model element.
     */
    private TypeRefComponent typeRefComponent;

    /**
     * The object under test.
     */
    private ElementTypeRefComponentAccessorR4B accessor;

    /**
     * Mocked profile values returned by the wrapped component.
     */
    @Mock
    private CanonicalType profileValue1;

    @Mock
    private CanonicalType profileValue2;

    @Mock
    private CanonicalType profileValue3;

    /**
     * Mocked accessors handed out by the cache.
     */
    @Mock
    private ICanonicalTypeAccessor wrappedValue1;

    @Mock
    private ICanonicalTypeAccessor wrappedValue2;

    @Mock
    private ICanonicalTypeAccessor wrappedValue3;

    @BeforeAll
    static void setupBeforeAll() {
        // Static fixture data that is identical for every test run.
        profiles = new String[] { "http://example.com/fhir/StructureDefinition/lorem", "http://example.com/fhir/StructureDefinition/ipsum", "http://example.com/fhir/StructureDefinition/dolor" };
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh collaborators for every test to keep the tests independent.
        cache = mock(IAccessorCache.class);
        typeRefComponent = mock(TypeRefComponent.class);
        accessor = new ElementTypeRefComponentAccessorR4B(cache, typeRefComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        typeRefComponent = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        profiles = null;
    }

    /**
     * Creates a real {@link CanonicalType} carrying the given profile URL.
     */
    private static CanonicalType canonicalType(final String url) {
        final CanonicalType canonical = new CanonicalType();
        canonical.setValue(url);
        return canonical;
    }

    /**
     * Builds a real {@link TypeRefComponent} of type {@code ELEMENT} that holds the
     * supplied profile values (in the given order).
     */
    private static TypeRefComponent typeRefComponentWithProfiles(final CanonicalType... profileValues) {
        final TypeRefComponent component = new TypeRefComponent();
        component.setProfile(new ArrayList<>(Arrays.asList(profileValues)));
        return component;
    }

    /**
     * Re-initialises the object under test with a freshly built wrapped component.
     */
    private ElementTypeRefComponentAccessorR4B accessorFor(final TypeRefComponent component) {
        typeRefComponent = component;
        accessor = new ElementTypeRefComponentAccessorR4B(cache, component);
        return accessor;
    }

    @Test
    @DisplayName("getProfile() returns an empty list if the wrapped component has no profile")
    void test_GetProfile_NoProfile() {
        // given
        when(typeRefComponent.hasProfile()).thenReturn(false);
        // when
        final var result = accessor.getProfile();
        // then
        assertThat(result).isEmpty();
        verify(typeRefComponent, never()).getProfile();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getProfile() returns an empty list if the wrapped component has an empty profile list")
    void test_GetProfile_EmptyProfileList() {
        // given
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of());
        // when
        final var result = accessor.getProfile();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getProfile() maps every profile to its canonical type accessor preserving order")
    void test_GetProfile_ListWithContent() {
        // given
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(profileValue1, profileValue2, profileValue3));
        when(cache.getAccessor(eq(profileValue1), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue1);
        when(cache.getAccessor(eq(profileValue2), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue2);
        when(cache.getAccessor(eq(profileValue3), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue3);
        // when
        final var result = accessor.getProfile();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(profileValue1, ICanonicalTypeAccessor.class);
        verify(cache).getAccessor(profileValue2, ICanonicalTypeAccessor.class);
        verify(cache).getAccessor(profileValue3, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getProfile() returns a single accessor for a single profile")
    void test_GetProfile_SingleProfile() {
        // given
        final var single = mock(CanonicalType.class);
        final var singleWrapped = mock(ICanonicalTypeAccessor.class);
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(single));
        when(cache.getAccessor(single, ICanonicalTypeAccessor.class)).thenReturn(singleWrapped);
        // when
        final var result = accessor.getProfile();
        // then
        assertThat(result).hasSize(1).containsExactly(singleWrapped);
    }

    @Test
    @DisplayName("getProfile() result is a non-null, non-modifiable immutable list")
    void test_GetProfile_ResultIsImmutable() {
        // given
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(profileValue1));
        when(cache.getAccessor(profileValue1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = accessor.getProfile();
        // then
        assertNotNull(result);
        assertThat(result).isInstanceOf(java.util.List.class);
        assertThat(result).hasSize(1).containsExactly(wrappedValue1);
        assertThatThrownBy(() -> result.add(null)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getProfile() ignores the concrete arguments passed to the accessor lookup")
    void test_GetProfile_LooksUpEveryElementOfTheProfileList() {
        // given
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(profileValue1, profileValue2));
        when(cache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue1, wrappedValue2);
        // when
        final var result = accessor.getProfile();
        // then
        assertThat(result).hasSize(2);
        verify(cache, times(2)).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getProfile() returns an empty immutable list when the component carries no profile")
    void testGetProfileWithoutProfiles() {
        // given - scenario 1: the TypeRefComponent has no 'profile' child at all,
        // therefore hasProfile() is false and the else-branch (ImmutableList.of()) is taken.
        final TypeRefComponent withoutProfile = new TypeRefComponent();
        final ElementTypeRefComponentAccessorR4B localAccessor = accessorFor(withoutProfile);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = localAccessor.getProfile();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        verify(cache, never()).getAccessor(any(), eq(ICanonicalTypeAccessor.class));
        verifyNoInteractions(cache);
        // given - scenario 2: equivalent boundary case, a non-null but EMPTY profile list.
        // HAPI reports hasProfile() == false for such a list, hence again the empty branch.
        final TypeRefComponent emptyProfileList = new TypeRefComponent();
        emptyProfileList.setProfile(new ArrayList<>());
        final ElementTypeRefComponentAccessorR4B localAccessor2 = accessorFor(emptyProfileList);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result2 = localAccessor2.getProfile();
        // then
        assertThat(result2).isNotNull();
        assertThat(result2).isEmpty();
        assertThat(result2).hasSize(0);
        verify(cache, never()).getAccessor(any(), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getProfile() maps a single profile URL to the accessor provided by the cache")
    void testGetProfileWithSingleProfile() {
        // given - a component with exactly one profile
        final CanonicalType profile = canonicalType(profiles[0]);
        final ElementTypeRefComponentAccessorR4B localAccessor = accessorFor(typeRefComponentWithProfiles(profile));
        when(cache.getAccessor(same(profile), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue1);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = localAccessor.getProfile();
        // then - exactly one element, identical to the cached accessor
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1).containsExactly(wrappedValue1);
        assertThat(result.get(0)).isSameAs(wrappedValue1);
        verify(cache, times(1)).getAccessor(same(profile), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getProfile() maps several profiles preserving order and keeps duplicates")
    void testGetProfileWithMultipleProfiles() {
        // given - scenario 1: three distinct profiles
        final CanonicalType first = canonicalType(profiles[0]);
        final CanonicalType second = canonicalType(profiles[1]);
        final CanonicalType third = canonicalType(profiles[2]);
        final ElementTypeRefComponentAccessorR4B localAccessor = accessorFor(typeRefComponentWithProfiles(first, second, third));
        when(cache.getAccessor(same(first), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue1);
        when(cache.getAccessor(same(second), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue2);
        when(cache.getAccessor(same(third), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue3);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = localAccessor.getProfile();
        // then - every profile mapped, original ordering preserved
        assertThat(result).hasSize(3).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(same(first), eq(ICanonicalTypeAccessor.class));
        verify(cache).getAccessor(same(second), eq(ICanonicalTypeAccessor.class));
        verify(cache).getAccessor(same(third), eq(ICanonicalTypeAccessor.class));
        // given - scenario 2: duplicated profile URLs (edge case, no de-duplication logic exists)
        final CanonicalType duplicate = canonicalType("http://example.org/StructureDefinition/dup");
        final ICanonicalTypeAccessor duplicateFirst = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor duplicateSecond = mock(ICanonicalTypeAccessor.class);
        final ElementTypeRefComponentAccessorR4B localAccessor2 = accessorFor(typeRefComponentWithProfiles(duplicate, duplicate));
        when(cache.getAccessor(same(duplicate), eq(ICanonicalTypeAccessor.class))).thenReturn(duplicateFirst, duplicateSecond);
        // when
        final ImmutableList<ICanonicalTypeAccessor> duplicateResult = localAccessor2.getProfile();
        // then - the duplicate occurs twice in the result
        assertThat(duplicateResult).hasSize(2).containsExactly(duplicateFirst, duplicateSecond);
        verify(cache, times(2)).getAccessor(same(duplicate), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getProfile() exposes an immutable view that cannot be modified by callers")
    void testGetProfileResultImmutability() {
        // given
        final CanonicalType profile = canonicalType(profiles[0]);
        final ElementTypeRefComponentAccessorR4B localAccessor = accessorFor(typeRefComponentWithProfiles(profile));
        when(cache.getAccessor(same(profile), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue1);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = localAccessor.getProfile();
        // then - Guava ImmutableList contract: mutations fail fast and content stays intact
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(wrappedValue1)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, wrappedValue1)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).hasSize(1).containsExactly(wrappedValue1);
    }

    @Test
    @DisplayName("getProfile() fails fast with a NullPointerException when the cache cannot resolve a profile")
    void testGetProfileWithMissingCacheEntry() {
        // given - the cache returns null for an unknown profile URL
        final CanonicalType unknown = canonicalType("http://unknown.example.org/StructureDefinition/missing");
        final ElementTypeRefComponentAccessorR4B localAccessor = accessorFor(typeRefComponentWithProfiles(unknown));
        when(cache.getAccessor(same(unknown), eq(ICanonicalTypeAccessor.class))).thenReturn(null);
        // when / then - Guava's ImmutableList.copyOf rejects null elements
        assertThatThrownBy(localAccessor::getProfile).isInstanceOf(NullPointerException.class);
        verify(cache).getAccessor(same(unknown), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getProfile() is idempotent and leaves the wrapped FHIR element unmodified")
    void testGetProfileRepeatedInvocations() {
        // given
        final CanonicalType first = canonicalType(profiles[0]);
        final CanonicalType second = canonicalType(profiles[1]);
        final TypeRefComponent component = typeRefComponentWithProfiles(first, second);
        final ElementTypeRefComponentAccessorR4B localAccessor = accessorFor(component);
        when(cache.getAccessor(same(first), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue1);
        when(cache.getAccessor(same(second), eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValue2);
        // when - two consecutive reads
        final ImmutableList<ICanonicalTypeAccessor> firstCall = localAccessor.getProfile();
        final ImmutableList<ICanonicalTypeAccessor> secondCall = localAccessor.getProfile();
        // then - stable, equal results
        assertThat(secondCall).isNotNull();
        assertThat(secondCall).isEqualTo(firstCall).hasSameSizeAs(firstCall);
        assertThat(secondCall).containsExactlyElementsOf(firstCall).containsExactly(wrappedValue1, wrappedValue2);
        // and - the wrapped component was not altered by the read operation
        assertThat(component.getProfile()).hasSize(2);
        assertThat(component.getProfile().get(0).getValue()).isEqualTo(profiles[0]);
        assertThat(component.getProfile().get(1).getValue()).isEqualTo(profiles[1]);
    }

    @Test
    @DisplayName("getProfile() throws a NullPointerException when the wrapped TypeRefComponent is null")
    void testGetProfileWithNullTypeRefComponent() {
        // given / when / then - scenario 1: only the wrapped component is null.
        // The NPE originates either from constructor validation or from the very first
        // guard clause 'this.typeRefComponent.hasProfile()'; no other exception type is allowed.
        assertThrows(NullPointerException.class, () -> {
            final ElementTypeRefComponentAccessorR4B nullWrapped = new ElementTypeRefComponentAccessorR4B(cache, null);
            nullWrapped.getProfile();
        });
        verify(cache, never()).getAccessor(any(), eq(ICanonicalTypeAccessor.class));
        // given / when / then - scenario 2: both collaborators are null.
        // The NPE must come from the null component, proving the cache path is never reached.
        assertThrows(NullPointerException.class, () -> {
            final ElementTypeRefComponentAccessorR4B fullyNull = new ElementTypeRefComponentAccessorR4B(null, null);
            fullyNull.getProfile();
        });
        verifyNoInteractions(cache);
    }
}
