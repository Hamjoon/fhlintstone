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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.hl7.fhir.r5.model.Extension;
import org.junit.jupiter.api.DisplayName;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class ElementTypeRefComponentAccessorR5_getProfile_Test {

    /**
     * The wrapped (external) FHIR R5 model object.
     */
    private TypeRefComponent typeRefComponent;

    /**
     * The external dependency (accessor cache / factory).
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ElementTypeRefComponentAccessorR5 accessor;

    /**
     * Typical canonical URL of a FHIR profile.
     */
    private static final String PROFILE_PATIENT = "http://hl7.org/fhir/StructureDefinition/Patient";

    /**
     * Second, different canonical URL used for ordering checks.
     */
    private static final String PROFILE_ENCOUNTER = "http://hl7.org/fhir/StructureDefinition/Encounter";

    @BeforeEach
    void setupBeforeEach() {
        // Given: create the dependencies used by the target class.
        this.cache = mock(IAccessorCache.class);
        this.typeRefComponent = mock(TypeRefComponent.class);
        // The accessor itself is created inside the single tests, because the
        // stubbing of the wrapped component has to be defined first.
        this.accessor = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references, so nothing leaks into the next test.
        this.accessor = null;
        this.typeRefComponent = null;
        this.cache = null;
    }

    /**
     * Creates a mocked {@link TypeRefComponent} which reports the given profile elements
     * ({@code hasProfile() == true}).
     *
     * @param profiles the profile elements which shall be returned by {@code getProfile()}
     * @return a prepared component mock
     */
    private TypeRefComponent componentWithProfiles(final List<CanonicalType> profiles) {
        final TypeRefComponent component = mock(TypeRefComponent.class);
        when(component.hasProfile()).thenReturn(true);
        when(component.getProfile()).thenReturn(profiles);
        return component;
    }

    /**
     * Creates a mocked {@link TypeRefComponent} without any effective profile element
     * ({@code hasProfile() == false}), e.g. an empty list or a completely fresh instance.
     *
     * @return a prepared component mock
     */
    private TypeRefComponent componentWithoutProfiles() {
        final TypeRefComponent component = mock(TypeRefComponent.class);
        when(component.hasProfile()).thenReturn(false);
        return component;
    }

    @Test
    void test_GetProfile_NoList() {
        // Given
        when(this.typeRefComponent.hasProfile()).thenReturn(false);
        this.accessor = new ElementTypeRefComponentAccessorR5(this.cache, this.typeRefComponent);
        // When
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getProfile();
        // Then
        assertNotNull(result);
        assertThat(result).isEmpty();
        verify(this.typeRefComponent, never()).getProfile();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetProfile_EmptyList() {
        // Given
        when(this.typeRefComponent.hasProfile()).thenReturn(true);
        when(this.typeRefComponent.getProfile()).thenReturn(List.of());
        this.accessor = new ElementTypeRefComponentAccessorR5(this.cache, this.typeRefComponent);
        // When
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getProfile();
        // Then
        assertNotNull(result);
        assertThat(result).isEmpty();
        verify(this.typeRefComponent).getProfile();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetProfile_ListWithContent() {
        // Given
        final var value1 = mock(CanonicalType.class);
        final var value2 = mock(CanonicalType.class);
        final var value3 = mock(CanonicalType.class);
        when(this.typeRefComponent.hasProfile()).thenReturn(true);
        when(this.typeRefComponent.getProfile()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValue2 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValue3 = mock(ICanonicalTypeAccessor.class);
        when(this.cache.getAccessor(value1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue1);
        when(this.cache.getAccessor(value2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue2);
        when(this.cache.getAccessor(value3, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue3);
        this.accessor = new ElementTypeRefComponentAccessorR5(this.cache, this.typeRefComponent);
        // When
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getProfile();
        // Then
        assertNotNull(result);
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(mock(ICanonicalTypeAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void test_GetProfile_SingleEntry() {
        // Given
        final var value = mock(CanonicalType.class);
        final var wrappedValue = mock(ICanonicalTypeAccessor.class);
        when(this.typeRefComponent.hasProfile()).thenReturn(true);
        when(this.typeRefComponent.getProfile()).thenReturn(List.of(value));
        when(this.cache.getAccessor(value, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue);
        this.accessor = new ElementTypeRefComponentAccessorR5(this.cache, this.typeRefComponent);
        // When
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getProfile();
        // Then
        assertThat(result).containsExactly(wrappedValue);
        verify(this.cache).getAccessor(value, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getProfile(): true branch - one or more profile elements are mapped through the cache")
    void test_GetProfile_TrueBranch_MappingOfProfileElements() {
        // === Case 1: the component carries exactly one profile element ======
        final CanonicalType patientProfile = new CanonicalType(PROFILE_PATIENT);
        final ICanonicalTypeAccessor patientAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache singleEntryCache = mock(IAccessorCache.class);
        when(singleEntryCache.getAccessor(patientProfile, ICanonicalTypeAccessor.class)).thenReturn(patientAccessor);
        final ElementTypeRefComponentAccessorR5 singleEntryAccessor = new ElementTypeRefComponentAccessorR5(singleEntryCache, componentWithProfiles(List.of(patientProfile)));
        // When
        final ImmutableList<ICanonicalTypeAccessor> singleEntryResult = singleEntryAccessor.getProfile();
        // Then: size 1 and the element is exactly the accessor delivered by the cache
        assertThat(singleEntryResult).hasSize(1);
        assertThat(singleEntryResult.get(0)).isSameAs(patientAccessor);
        // === Case 2: three profile elements - the source order is preserved =
        final CanonicalType profile1 = new CanonicalType(PROFILE_PATIENT);
        final CanonicalType profile2 = new CanonicalType(PROFILE_ENCOUNTER);
        final CanonicalType profile3 = new CanonicalType("http://hl7.org/fhir/StructureDefinition/Observation");
        final ICanonicalTypeAccessor accessor1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accessor2 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accessor3 = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache multiEntryCache = mock(IAccessorCache.class);
        when(multiEntryCache.getAccessor(profile1, ICanonicalTypeAccessor.class)).thenReturn(accessor1);
        when(multiEntryCache.getAccessor(profile2, ICanonicalTypeAccessor.class)).thenReturn(accessor2);
        when(multiEntryCache.getAccessor(profile3, ICanonicalTypeAccessor.class)).thenReturn(accessor3);
        final ElementTypeRefComponentAccessorR5 multiEntryAccessor = new ElementTypeRefComponentAccessorR5(multiEntryCache, componentWithProfiles(List.of(profile1, profile2, profile3)));
        // When
        final ImmutableList<ICanonicalTypeAccessor> multiEntryResult = multiEntryAccessor.getProfile();
        // Then: every element is mapped, the order of the source list is kept
        assertThat(multiEntryResult).containsExactly(accessor1, accessor2, accessor3);
        // === Case 3: exactly one cache lookup per profile element ==========
        // The mapping lambda is executed for every element and always requests
        // ICanonicalTypeAccessor.class - no other interaction happens at all.
        verify(multiEntryCache, times(3)).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
        verifyNoMoreInteractions(multiEntryCache);
        // === Case 4: the cache cannot resolve an accessor (returns null) ====
        // ImmutableList.copyOf rejects null elements -> NullPointerException.
        final CanonicalType unresolvedProfile = new CanonicalType("http://hl7.org/fhir/StructureDefinition/Unknown");
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class);
        // NOTE: deliberately no stubbing - the mock returns null for the lookup.
        final ElementTypeRefComponentAccessorR5 unresolvedAccessor = new ElementTypeRefComponentAccessorR5(nullReturningCache, componentWithProfiles(List.of(unresolvedProfile)));
        assertThrows(NullPointerException.class, unresolvedAccessor::getProfile);
    }

    @Test
    @DisplayName("getProfile(): false branch - no profile element present")
    void test_GetProfile_FalseBranch_NoProfiles() {
        // === Case 1: no profile element set at all =========================
        when(this.typeRefComponent.hasProfile()).thenReturn(false);
        this.accessor = new ElementTypeRefComponentAccessorR5(this.cache, this.typeRefComponent);
        // When
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getProfile();
        // Then: empty but never null, the cache is never queried
        assertNotNull(result);
        assertThat(result).isEmpty();
        verify(this.typeRefComponent, never()).getProfile();
        verifyNoInteractions(this.cache);
        // === Case 2: an explicitly empty profile list ======================
        // An empty list means hasProfile() == false, hence the else branch is
        // taken and the (null) cache is not touched.
        final IAccessorCache emptyListCache = mock(IAccessorCache.class);
        final ElementTypeRefComponentAccessorR5 emptyListAccessor = new ElementTypeRefComponentAccessorR5(emptyListCache, componentWithoutProfiles());
        assertThat(emptyListAccessor.getProfile()).isNotNull().isEmpty();
        verifyNoInteractions(emptyListCache);
        // === Case 3: a completely fresh (unpopulated) component ============
        // The result must be iterable/streamable without any null check.
        final IAccessorCache freshCache = mock(IAccessorCache.class);
        final ElementTypeRefComponentAccessorR5 freshAccessor = new ElementTypeRefComponentAccessorR5(freshCache, componentWithoutProfiles());
        final ImmutableList<ICanonicalTypeAccessor> freshResult = freshAccessor.getProfile();
        assertThat(freshResult).isNotNull().isEmpty();
        verifyNoInteractions(freshCache);
    }

    @Test
    @DisplayName("getProfile(): the returned list is immutable and the call is repeatable")
    void test_GetProfile_ImmutableAndRepeatable() {
        // Given
        final CanonicalType profile = new CanonicalType(PROFILE_PATIENT);
        final ICanonicalTypeAccessor wrappedProfile = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache immutableCache = mock(IAccessorCache.class);
        when(immutableCache.getAccessor(profile, ICanonicalTypeAccessor.class)).thenReturn(wrappedProfile);
        final ElementTypeRefComponentAccessorR5 immutableAccessor = new ElementTypeRefComponentAccessorR5(immutableCache, componentWithProfiles(List.of(profile)));
        // When
        final ImmutableList<ICanonicalTypeAccessor> result = immutableAccessor.getProfile();
        // Then: mutation attempts are rejected (contract: immutable list)
        assertThrows(UnsupportedOperationException.class, () -> result.add(mock(ICanonicalTypeAccessor.class)));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
        // When: the focal method is invoked a second time with unchanged state
        final ImmutableList<ICanonicalTypeAccessor> secondResult = immutableAccessor.getProfile();
        // Then: consistent, equal and equally immutable results
        assertThat(secondResult).isEqualTo(result).isNotSameAs(result);
        assertThat(secondResult).isInstanceOf(ImmutableList.class);
        assertThrows(UnsupportedOperationException.class, () -> secondResult.add(mock(ICanonicalTypeAccessor.class)));
        verify(immutableCache, times(2)).getAccessor(profile, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getProfile(): the profile elements are forwarded to the cache unchanged and in order")
    void test_GetProfile_ArgumentMappingToFheCache() {
        // === Case 1: the exact elements are forwarded, in source order =====
        final CanonicalType patient = new CanonicalType(PROFILE_PATIENT);
        final CanonicalType encounter = new CanonicalType(PROFILE_ENCOUNTER);
        final IAccessorCache capturingCache = mock(IAccessorCache.class);
        when(capturingCache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenAnswer(invocation -> mock(ICanonicalTypeAccessor.class));
        final ElementTypeRefComponentAccessorR5 capturingAccessor = new ElementTypeRefComponentAccessorR5(capturingCache, componentWithProfiles(List.of(patient, encounter)));
        // When
        final ImmutableList<ICanonicalTypeAccessor> capturedResult = capturingAccessor.getProfile();
        // Then
        assertThat(capturedResult).hasSize(2);
        final ArgumentCaptor<CanonicalType> elementCaptor = ArgumentCaptor.forClass(CanonicalType.class);
        verify(capturingCache, times(2)).getAccessor(elementCaptor.capture(), eq(ICanonicalTypeAccessor.class));
        assertThat(elementCaptor.getAllValues().stream().map(CanonicalType::getValue).collect(Collectors.toList())).containsExactly(PROFILE_PATIENT, PROFILE_ENCOUNTER);
        // === Case 2: duplicate profile entries are NOT de-duplicated =======
        final CanonicalType duplicateSource = new CanonicalType(PROFILE_PATIENT);
        final CanonicalType duplicateCopy = new CanonicalType(PROFILE_PATIENT);
        final ICanonicalTypeAccessor sharedAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache duplicateCache = mock(IAccessorCache.class);
        when(duplicateCache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenReturn(sharedAccessor);
        final ElementTypeRefComponentAccessorR5 duplicateAccessor = new ElementTypeRefComponentAccessorR5(duplicateCache, componentWithProfiles(List.of(duplicateSource, duplicateCopy)));
        final ImmutableList<ICanonicalTypeAccessor> duplicateResult = duplicateAccessor.getProfile();
        assertThat(duplicateResult).hasSize(2);
        assertThat(duplicateResult.get(0)).isSameAs(duplicateResult.get(1)).isSameAs(sharedAccessor);
        // === Case 3: an empty profile URL is passed through unchanged ======
        // No filtering/validation of the canonical URL happens in the method.
        final CanonicalType emptyUrlProfile = new CanonicalType("");
        final ICanonicalTypeAccessor emptyUrlAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache emptyUrlCache = mock(IAccessorCache.class);
        when(emptyUrlCache.getAccessor(emptyUrlProfile, ICanonicalTypeAccessor.class)).thenReturn(emptyUrlAccessor);
        final ElementTypeRefComponentAccessorR5 emptyUrlTarget = new ElementTypeRefComponentAccessorR5(emptyUrlCache, componentWithProfiles(List.of(emptyUrlProfile)));
        assertThat(emptyUrlTarget.getProfile()).containsExactly(emptyUrlAccessor);
        // === Case 4: further fields of the component are irrelevant ========
        // Only the profile list participates in the mapping, therefore the
        // outcome is independent of type/code/min/max of the TypeRefComponent.
        final CanonicalType onlyProfile = new CanonicalType(PROFILE_PATIENT);
        final ICanonicalTypeAccessor onlyProfileAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache unrelatedFieldsCache = mock(IAccessorCache.class);
        when(unrelatedFieldsCache.getAccessor(onlyProfile, ICanonicalTypeAccessor.class)).thenReturn(onlyProfileAccessor);
        final ElementTypeRefComponentAccessorR5 unrelatedFieldsTarget = new ElementTypeRefComponentAccessorR5(unrelatedFieldsCache, componentWithProfiles(List.of(onlyProfile)));
        assertThat(unrelatedFieldsTarget.getProfile()).containsExactly(onlyProfileAccessor);
    }

    @Test
    @DisplayName("getProfile(): defensive copy of the result and read-only access to the model")
    void test_GetProfile_DefensiveCopyAndNoSideEffects() {
        // Given: a mutable backing list, so the model can be changed afterwards
        final CanonicalType profile = new CanonicalType(PROFILE_PATIENT);
        final List<CanonicalType> mutableProfiles = new ArrayList<>(List.of(profile));
        final TypeRefComponent component = mock(TypeRefComponent.class);
        when(component.hasProfile()).thenReturn(true);
        when(component.getProfile()).thenReturn(mutableProfiles);
        final ICanonicalTypeAccessor wrappedProfile = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache defensiveCache = mock(IAccessorCache.class);
        when(defensiveCache.getAccessor(profile, ICanonicalTypeAccessor.class)).thenReturn(wrappedProfile);
        final ElementTypeRefComponentAccessorR5 defensiveAccessor = new ElementTypeRefComponentAccessorR5(defensiveCache, component);
        // When: the first snapshot is taken ...
        final ImmutableList<ICanonicalTypeAccessor> firstResult = defensiveAccessor.getProfile();
        // ... and the underlying model is mutated afterwards
        mutableProfiles.clear();
        // Then: the already returned list is a snapshot and stays unchanged
        assertThat(firstResult).hasSize(1).containsExactly(wrappedProfile);
        // === Side-effect check: the wrapped model is only read =============
        final CanonicalType firstProfile = new CanonicalType(PROFILE_PATIENT);
        final CanonicalType secondProfile = new CanonicalType(PROFILE_ENCOUNTER);
        final List<CanonicalType> readOnlyProfiles = new ArrayList<>(List.of(firstProfile, secondProfile));
        final TypeRefComponent readOnlyComponent = mock(TypeRefComponent.class);
        when(readOnlyComponent.hasProfile()).thenReturn(true);
        when(readOnlyComponent.getProfile()).thenReturn(readOnlyProfiles);
        final IAccessorCache readOnlyCache = mock(IAccessorCache.class);
        when(readOnlyCache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenAnswer(invocation -> mock(ICanonicalTypeAccessor.class));
        final ElementTypeRefComponentAccessorR5 readOnlyAccessor = new ElementTypeRefComponentAccessorR5(readOnlyCache, readOnlyComponent);
        final List<CanonicalType> snapshotBeforeCall = new ArrayList<>(readOnlyProfiles);
        // When
        readOnlyAccessor.getProfile();
        // Then: the model is untouched and only the expected lookups happened
        assertThat(readOnlyProfiles).isEqualTo(snapshotBeforeCall);
        verify(readOnlyCache, times(2)).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
        verifyNoMoreInteractions(readOnlyCache);
        // === Type contract: list type and element type are honoured ========
        assertThat(firstResult).isInstanceOf(ImmutableList.class);
        assertThat(firstResult).allSatisfy(element -> assertThat(element).isInstanceOf(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getProfile(): cache failure modes and a null cache")
    void test_GetProfile_CacheFailureModes() {
        // === Case 1: null cache on the true branch =========================
        // The true branch dereferences the cache, therefore an NPE escapes.
        final CanonicalType profile = new CanonicalType(PROFILE_PATIENT);
        final ElementTypeRefComponentAccessorR5 nullCacheAccessor = new ElementTypeRefComponentAccessorR5(null, componentWithProfiles(List.of(profile)));
        assertThrows(NullPointerException.class, nullCacheAccessor::getProfile);
        // === Case 2: null cache on the false branch ========================
        // The else branch never touches the cache, hence no exception occurs.
        final ElementTypeRefComponentAccessorR5 nullCacheWithoutProfileAccessor = new ElementTypeRefComponentAccessorR5(null, componentWithoutProfiles());
        assertThat(nullCacheWithoutProfileAccessor.getProfile()).isNotNull().isEmpty();
        // === Case 3: the cache throws - the exception propagates unchanged =
        final CanonicalType failingProfile = new CanonicalType(PROFILE_ENCOUNTER);
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        final IllegalStateException cacheMiss = new IllegalStateException("cache miss");
        when(failingCache.getAccessor(failingProfile, ICanonicalTypeAccessor.class)).thenThrow(cacheMiss);
        final ElementTypeRefComponentAccessorR5 failingAccessor = new ElementTypeRefComponentAccessorR5(failingCache, componentWithProfiles(List.of(failingProfile)));
        // Not wrapped, not swallowed and no partial list is returned.
        assertThatThrownBy(failingAccessor::getProfile).isSameAs(cacheMiss);
        // === Case 4: partial failure with multiple profiles ================
        // The first lookup succeeds, the second returns null -> the whole
        // operation aborts with an NPE instead of a truncated list.
        final CanonicalType resolvedProfile = new CanonicalType(PROFILE_PATIENT);
        final CanonicalType unresolvedProfile = new CanonicalType(PROFILE_ENCOUNTER);
        final ICanonicalTypeAccessor resolvedAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache partialCache = mock(IAccessorCache.class);
        when(partialCache.getAccessor(resolvedProfile, ICanonicalTypeAccessor.class)).thenReturn(resolvedAccessor);
        // NOTE: no stubbing for 'unresolvedProfile' -> the cache returns null.
        final ElementTypeRefComponentAccessorR5 partialAccessor = new ElementTypeRefComponentAccessorR5(partialCache, componentWithProfiles(List.of(resolvedProfile, unresolvedProfile)));
        assertThrows(NullPointerException.class, partialAccessor::getProfile);
    }

    @Test
    @DisplayName("getProfile(): every invocation re-queries the cache (no memoisation)")
    void test_GetProfile_RepeatedInvocationWithChangingState() {
        // === Case 1: the cache answer changes between the invocations ======
        final CanonicalType profile = new CanonicalType(PROFILE_PATIENT);
        final ICanonicalTypeAccessor firstAccessor = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor secondAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache changingCache = mock(IAccessorCache.class);
        when(changingCache.getAccessor(profile, ICanonicalTypeAccessor.class)).thenReturn(firstAccessor);
        final ElementTypeRefComponentAccessorR5 changingTarget = new ElementTypeRefComponentAccessorR5(changingCache, componentWithProfiles(List.of(profile)));
        assertThat(changingTarget.getProfile()).containsExactly(firstAccessor);
        // Re-stubbing simulates a changed cache state between the calls.
        when(changingCache.getAccessor(profile, ICanonicalTypeAccessor.class)).thenReturn(secondAccessor);
        assertThat(changingTarget.getProfile()).containsExactly(secondAccessor);
        verify(changingCache, times(2)).getAccessor(profile, ICanonicalTypeAccessor.class);
        // === Case 2: the branch decision is re-evaluated ===================
        final IAccessorCache switchingCache = mock(IAccessorCache.class);
        when(switchingCache.getAccessor(profile, ICanonicalTypeAccessor.class)).thenReturn(firstAccessor);
        final TypeRefComponent switchingComponent = mock(TypeRefComponent.class);
        when(switchingComponent.hasProfile()).thenReturn(true);
        when(switchingComponent.getProfile()).thenReturn(List.of(profile));
        final ElementTypeRefComponentAccessorR5 switchingTarget = new ElementTypeRefComponentAccessorR5(switchingCache, switchingComponent);
        // First call: true branch
        assertThat(switchingTarget.getProfile()).hasSize(1);
        // The model changes: no profile element anymore -> false branch
        when(switchingComponent.hasProfile()).thenReturn(false);
        assertThat(switchingTarget.getProfile()).isEmpty();
        // The cache was queried exactly once - by the first invocation only.
        verify(switchingCache, times(1)).getAccessor(profile, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getProfile(): large profile lists and unusual profile elements")
    void test_GetProfile_LargeInputAndUnusualElements() {
        // === Case 1: 100 profile elements ==================================
        final List<CanonicalType> manyProfiles = IntStream.rangeClosed(1, 100).mapToObj(index -> new CanonicalType("http://hl7.org/fhir/StructureDefinition/Profile-" + index)).collect(Collectors.toList());
        final Map<String, ICanonicalTypeAccessor> expectedAccessors = new HashMap<>();
        for (final CanonicalType profile : manyProfiles) {
            expectedAccessors.put(profile.getValue(), mock(ICanonicalTypeAccessor.class));
        }
        final IAccessorCache largeCache = mock(IAccessorCache.class);
        when(largeCache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenAnswer(invocation -> expectedAccessors.get(((CanonicalType) invocation.getArgument(0)).getValue()));
        final ElementTypeRefComponentAccessorR5 largeAccessor = new ElementTypeRefComponentAccessorR5(largeCache, componentWithProfiles(manyProfiles));
        // When
        final ImmutableList<ICanonicalTypeAccessor> largeResult = largeAccessor.getProfile();
        // Then: no truncation, order preserved, one lookup per element
        assertThat(largeResult).hasSize(100);
        assertThat(largeResult).containsExactlyElementsOf(manyProfiles.stream().map(profile -> expectedAccessors.get(profile.getValue())).collect(Collectors.toList()));
        verify(largeCache, times(100)).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
        // === Case 2: an extremely long canonical URL =======================
        final String longUrl = "http://hl7.org/fhir/StructureDefinition/" + "x".repeat(10_000);
        final CanonicalType longProfile = new CanonicalType(longUrl);
        final ICanonicalTypeAccessor longProfileAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache longCache = mock(IAccessorCache.class);
        when(longCache.getAccessor(longProfile, ICanonicalTypeAccessor.class)).thenReturn(longProfileAccessor);
        final ElementTypeRefComponentAccessorR5 longUrlTarget = new ElementTypeRefComponentAccessorR5(longCache, componentWithProfiles(List.of(longProfile)));
        final ImmutableList<ICanonicalTypeAccessor> longResult = longUrlTarget.getProfile();
        assertThat(longResult).hasSize(1).containsExactly(longProfileAccessor);
        final ArgumentCaptor<CanonicalType> longCaptor = ArgumentCaptor.forClass(CanonicalType.class);
        verify(longCache).getAccessor(longCaptor.capture(), eq(ICanonicalTypeAccessor.class));
        assertThat(longCaptor.getValue().getValue()).hasSize(longUrl.length());
        // === Case 3: a profile element carrying id and extensions ==========
        final CanonicalType richProfile = new CanonicalType(PROFILE_PATIENT);
        richProfile.setId("profile-1");
        richProfile.addExtension(new Extension("http://example.org/fhir/StructureDefinition/profile-extension"));
        final ICanonicalTypeAccessor richProfileAccessor = mock(ICanonicalTypeAccessor.class);
        final IAccessorCache richCache = mock(IAccessorCache.class);
        when(richCache.getAccessor(richProfile, ICanonicalTypeAccessor.class)).thenReturn(richProfileAccessor);
        final ElementTypeRefComponentAccessorR5 richTarget = new ElementTypeRefComponentAccessorR5(richCache, componentWithProfiles(List.of(richProfile)));
        assertThat(richTarget.getProfile()).containsExactly(richProfileAccessor);
        verify(richCache, times(1)).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
        // === Case 4: a source list containing only null entries ============
        // HAPI filters null entries while building the profile list, therefore
        // hasProfile() is false and the false branch is taken.
        final IAccessorCache nullEntriesCache = mock(IAccessorCache.class);
        final ElementTypeRefComponentAccessorR5 nullEntriesAccessor = new ElementTypeRefComponentAccessorR5(nullEntriesCache, componentWithoutProfiles());
        assertThat(nullEntriesAccessor.getProfile()).isNotNull().isEmpty();
        verifyNoInteractions(nullEntriesCache);
    }

    @Test
    @DisplayName("getProfile(): null wrapped TypeRefComponent and failing model")
    void test_GetProfile_NullOrBrokenModel() {
        // === Case 1: null model, valid cache ===============================
        // The field is dereferenced before any branch decision is evaluated.
        final ElementTypeRefComponentAccessorR5 nullModelAccessor = new ElementTypeRefComponentAccessorR5(this.cache, null);
        assertThrows(NullPointerException.class, nullModelAccessor::getProfile);
        verifyNoInteractions(this.cache);
        // === Case 2: null model and null cache =============================
        // The NPE originates from the model dereference, the cache is irrelevant.
        final ElementTypeRefComponentAccessorR5 doubleNullAccessor = new ElementTypeRefComponentAccessorR5(null, null);
        assertThrows(NullPointerException.class, doubleNullAccessor::getProfile);
        // === Case 3: the model itself fails ================================
        // No try/catch inside the focal method -> the exception surfaces unchanged
        // and the cache is never queried.
        final TypeRefComponent brokenComponent = mock(TypeRefComponent.class);
        final IllegalStateException brokenModel = new IllegalStateException("broken model");
        when(brokenComponent.hasProfile()).thenThrow(brokenModel);
        final IAccessorCache untouchedCache = mock(IAccessorCache.class);
        final ElementTypeRefComponentAccessorR5 brokenTarget = new ElementTypeRefComponentAccessorR5(untouchedCache, brokenComponent);
        assertThatThrownBy(brokenTarget::getProfile).isSameAs(brokenModel);
        verify(untouchedCache, never()).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
        verifyNoMoreInteractions(untouchedCache);
    }
}
