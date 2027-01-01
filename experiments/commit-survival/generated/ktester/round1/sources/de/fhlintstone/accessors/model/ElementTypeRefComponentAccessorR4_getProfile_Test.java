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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.List;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementTypeRefComponentAccessorR4_getProfile_Test {

    /**
     * Mock of the accessor cache (accessor factory) handed over to the target object.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R4 element.
     */
    @Mock
    private TypeRefComponent typeRefComponent;

    /**
     * The object under test.
     */
    private ElementTypeRefComponentAccessorR4 accessor;

    /**
     * Shared, immutable fixture data created once for all test cases.
     */
    private static List<String> expectedProfileUrls;

    @BeforeAll
    static void setupBeforeAll() {
        // One-time (expensive) fixture preparation shared by all test cases of this class.
        expectedProfileUrls = List.of("http://example.org/StructureDefinition/red", "http://example.org/StructureDefinition/blue", "http://example.org/StructureDefinition/green");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh collaborators for every single test case (no state leaking between tests).
        accessor = new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release per-test references; the mocks are re-created by the extension anyway.
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Drop the shared fixture data.
        expectedProfileUrls = null;
    }

    @Test
    void testGetProfile_NoProfileIsReturnedAnEmptyImmutableList() {
        // given
        when(typeRefComponent.hasProfile()).thenReturn(false);
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).isEmpty();
        // The short-circuit branch must not read the profile list nor ask the cache for accessors.
        verify(typeRefComponent).hasProfile();
        verify(typeRefComponent, never()).getProfile();
        verifyNoInteractions(cache);
    }

    @Test
    void testGetProfile_EmptyProfileListIsReturnedAnEmptyImmutableList() {
        // given
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void testGetProfile_ProfileListWithContentMapsEveryEntryToAnAccessor() {
        // given
        final CanonicalType value1 = mock(CanonicalType.class);
        final CanonicalType value2 = mock(CanonicalType.class);
        final CanonicalType value3 = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValue1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValue2 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValue3 = mock(ICanonicalTypeAccessor.class);
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(value1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue3);
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).hasSize(3).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3).doesNotContainNull();
    }

    @Test
    void testGetProfile_ReturnedListIsImmutable() {
        // given
        final CanonicalType value = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValue = mock(ICanonicalTypeAccessor.class);
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(value));
        when(cache.getAccessor(value, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue);
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).containsExactly(wrappedValue);
        assertThatThrownBy(() -> profile.addAll(new ArrayList<>())).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void testGetProfile_IsStableAcrossMultipleInvocations() {
        // given
        final CanonicalType value = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValue = mock(ICanonicalTypeAccessor.class);
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(value));
        when(cache.getAccessor(value, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue);
        // when
        final ImmutableList<ICanonicalTypeAccessor> first = accessor.getProfile();
        final ImmutableList<ICanonicalTypeAccessor> second = accessor.getProfile();
        // then
        assertThat(first).isEqualTo(second).containsExactly(wrappedValue);
        // Every invocation resolves the accessor again through the cache.
        verify(cache, times(2)).getAccessor(value, ICanonicalTypeAccessor.class);
        assertThat(expectedProfileUrls).hasSize(3);
    }

    @Test
    @DisplayName("Single profile -> list of exactly one accessor")
    void testGetProfile_SingleProfileEntryIsMappedToItsAccessor() {
        // given
        final CanonicalType value = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValue = mock(ICanonicalTypeAccessor.class);
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(value));
        when(cache.getAccessor(value, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue);
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).hasSize(1).containsExactly(wrappedValue);
    }

    @Test
    @DisplayName("Works with real FHIR value objects (shared fixture urls)")
    void testGetProfile_WorksWithRealFhirValueObjects() {
        // given - real CanonicalType instances built from the shared fixture data
        final List<CanonicalType> values = expectedProfileUrls.stream().map(CanonicalType::new).toList();
        final List<ICanonicalTypeAccessor> wrappedValues = new ArrayList<>();
        for (final CanonicalType value : values) {
            final ICanonicalTypeAccessor wrapped = mock(ICanonicalTypeAccessor.class);
            wrappedValues.add(wrapped);
            when(cache.getAccessor(value, ICanonicalTypeAccessor.class)).thenReturn(wrapped);
        }
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(values);
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).hasSize(expectedProfileUrls.size()).containsExactlyElementsOf(wrappedValues);
    }

    @Test
    @DisplayName("Cache is queried exactly once per profile entry and nothing else")
    void testGetProfile_CacheIsQueriedExactlyOncePerProfileEntry() {
        // given
        final CanonicalType value1 = mock(CanonicalType.class);
        final CanonicalType value2 = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValue1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValue2 = mock(ICanonicalTypeAccessor.class);
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(List.of(value1, value2));
        when(cache.getAccessor(value1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue2);
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).containsExactly(wrappedValue1, wrappedValue2);
        verify(cache).getAccessor(value1, ICanonicalTypeAccessor.class);
        verify(cache).getAccessor(value2, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @ParameterizedTest(name = "profileCount = {0}")
    @ValueSource(ints = { 0, 1, 2, 3, 5 })
    @DisplayName("For any number of profiles the result size matches the input size")
    void testGetProfile_ForAnyNumberOfProfilesReturnsMatchingSize(final int profileCount) {
        // given
        final List<CanonicalType> profiles = IntStream.rangeClosed(1, profileCount).mapToObj(index -> mock(CanonicalType.class)).toList();
        final List<ICanonicalTypeAccessor> expectedAccessors = new ArrayList<>();
        when(typeRefComponent.hasProfile()).thenReturn(true);
        when(typeRefComponent.getProfile()).thenReturn(profiles);
        for (int index = 0; index < profiles.size(); index++) {
            final ICanonicalTypeAccessor wrapped = mock(ICanonicalTypeAccessor.class);
            expectedAccessors.add(wrapped);
            when(cache.getAccessor(profiles.get(index), ICanonicalTypeAccessor.class)).thenReturn(wrapped);
        }
        // when
        final ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        // then
        assertThat(profile).hasSize(profileCount).containsExactlyElementsOf(expectedAccessors).doesNotContainNull();
    }
}
