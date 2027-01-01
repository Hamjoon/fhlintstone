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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.Extension;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.atLeastOnce;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.StringType;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR5_getProperty_Test {

    /**
     * Dependency of the class under test (accessor factory / cache).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R5 resource.
     */
    @Mock
    private ConceptDefinitionComponent wrapped;

    /**
     * Wrapped child components returned by the wrapped resource.
     */
    @Mock
    private ConceptPropertyComponent property1;

    @Mock
    private ConceptPropertyComponent property2;

    @Mock
    private ConceptPropertyComponent property3;

    /**
     * Accessors expected to be delivered by the cache.
     */
    @Mock
    private IConceptPropertyComponentAccessor wrappedProperty1;

    @Mock
    private IConceptPropertyComponentAccessor wrappedProperty2;

    @Mock
    private IConceptPropertyComponentAccessor wrappedProperty3;

    /**
     * Instance under test.
     */
    private ConceptDefinitionComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor wraps the mocked component and uses the mocked cache
        accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Creates a property component carrying the given code and string value.
     */
    private static ConceptPropertyComponent newProperty(final String code, final String valueString) {
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(code);
        component.setValue(new StringType(valueString));
        return component;
    }

    /**
     * Wraps the given property components into a fresh concept definition component.
     */
    private static ConceptDefinitionComponent newConcept(final ConceptPropertyComponent... components) {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        for (final ConceptPropertyComponent component : components) {
            concept.addProperty(component);
        }
        return concept;
    }

    @Test
    void test_GetProperty_NoList() {
        // given: no stubbing required, the mock returns an empty list by default
        // when: invoking the focal method
        final var result = accessor.getProperty();
        // then: an empty (but never null) immutable list is returned
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetProperty_EmptyList() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of());
        // when
        final var result = accessor.getProperty();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetProperty_ListWithContent() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2, property3));
        when(cache.getAccessor(eq(property1), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        when(cache.getAccessor(eq(property2), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty2);
        when(cache.getAccessor(eq(property3), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty3);
        // when
        final var result = accessor.getProperty();
        // then
        assertThat(result).containsExactly(wrappedProperty1, wrappedProperty2, wrappedProperty3);
    }

    @Test
    void test_GetProperty_UsesCacheForEveryComponent() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        // when
        final var result = accessor.getProperty();
        // then
        assertThat(result).hasSize(1).containsExactly(wrappedProperty1);
        verify(cache).getAccessor(property1, IConceptPropertyComponentAccessor.class);
        verify(cache, never()).getAccessor(property2, IConceptPropertyComponentAccessor.class);
        verify(cache, never()).getAccessor(property3, IConceptPropertyComponentAccessor.class);
    }

    @Test
    void test_GetProperty_IsRepeatableAndIndependent() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        // when
        final var first = accessor.getProperty();
        final var second = accessor.getProperty();
        // then
        assertThat(first).isEqualTo(second).containsExactly(wrappedProperty1);
    }

    /**
     * Case 1a: the concept carries NO property elements at all.
     * Covers the "empty stream" path: map/collect produce an empty immutable list (never null)
     * and the cache is never consulted.
     */
    @Test
    void test_GetProperty_ConceptWithoutAnyProperty_ReturnsEmptyImmutableList() {
        // given: a real concept without any property child element
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        verifyNoInteractions(cache);
    }

    /**
     * Case 1b: exactly ONE property component ("version"/"1.0").
     * Verifies that exactly one accessor is created through the cache and that the mapped accessor
     * delegates to the original component data.
     */
    @Test
    void test_GetProperty_SinglePropertyComponent_IsMappedToOneAccessor() {
        // given
        final ConceptPropertyComponent component = newProperty("version", "1.0");
        final ConceptDefinitionComponent concept = newConcept(component);
        when(cache.getAccessor(eq(component), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        when(wrappedProperty1.getCode()).thenReturn(Optional.of("version"));
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isNotNull().isInstanceOf(IConceptPropertyComponentAccessor.class).isSameAs(wrappedProperty1);
        assertThat(result.get(0).getCode()).isEqualTo(Optional.of("version"));
    }

    /**
     * Case 1c: THREE property components.
     * Verifies that no element is skipped and that the encounter order of
     * {@code concept.getProperty()} is preserved by {@code ImmutableList.toImmutableList()}.
     */
    @Test
    void test_GetProperty_ThreePropertyComponents_PreservesEncounterOrder() {
        // given
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptPropertyComponent date = newProperty("date", "2025-01-01");
        final ConceptDefinitionComponent concept = newConcept(version, status, date);
        when(cache.getAccessor(version, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(status, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        when(cache.getAccessor(date, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).hasSize(3).containsExactly(wrappedProperty1, wrappedProperty2, wrappedProperty3);
    }

    /**
     * Case 1d: TWO structurally equal (duplicate) property components.
     * Boundary check of the collect step: duplicates are NOT de-duplicated, therefore the accessor
     * count equals the raw property count.
     */
    @Test
    void test_GetProperty_EqualDuplicateComponents_AreNotDeDuplicated() {
        // given: two components with identical content (code "version", valueString "1.0")
        final ConceptPropertyComponent first = newProperty("version", "1.0");
        final ConceptPropertyComponent second = newProperty("version", "1.0");
        final ConceptDefinitionComponent concept = newConcept(first, second);
        // NOTE: Mockito matches arguments by equals(), therefore a single "any()" stub is used here
        // (per-instance stubbing would be indistinguishable for equal components).
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then: both entries are present and non-null - no collapsing took place
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isNotNull().isSameAs(wrappedProperty1);
        assertThat(result.get(1)).isNotNull().isSameAs(wrappedProperty1);
    }

    /**
     * Verifies the return-type guarantee of {@code ImmutableList.toImmutableList()}: the caller
     * cannot mutate the accessor's view of the concept properties.
     */
    @Test
    void test_GetProperty_ReturnedListIsImmutable() {
        // given
        final ConceptPropertyComponent component = newProperty("version", "1.0");
        final ConceptDefinitionComponent concept = newConcept(component);
        when(cache.getAccessor(component, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then: a Guava immutable list which rejects every modification attempt
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(wrappedProperty2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, wrappedProperty2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Confirms the returned list is a materialized snapshot (not a live view), while a NEW
     * invocation always re-reads {@code concept.getProperty()} (no stale caching between calls).
     */
    @Test
    void test_GetProperty_ReturnedListIsAMaterializedSnapshot() {
        // given
        final ConceptPropertyComponent component = newProperty("version", "1.0");
        final ConceptDefinitionComponent concept = newConcept(component);
        when(cache.getAccessor(component, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when: the list is materialized while the concept still holds one property
        final ImmutableList<IConceptPropertyComponentAccessor> snapshot = localAccessor.getProperty();
        // given: the concept is mutated AFTER the call
        concept.getProperty().clear();
        // then: the already returned list is unaffected ...
        assertThat(snapshot).hasSize(1).containsExactly(wrappedProperty1);
        // ... while a new invocation re-reads the now empty property list
        assertThat(localAccessor.getProperty()).isEmpty();
        verify(cache, times(1)).getAccessor(component, IConceptPropertyComponentAccessor.class);
    }

    /**
     * Verifies the delegation logic inside the lambda: every property component is handed to the
     * cache with the correct target accessor type and no extra cache lookups occur.
     */
    @Test
    void test_GetProperty_EveryComponentIsHandedToTheCacheExactlyOnce() {
        // given
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptDefinitionComponent concept = newConcept(version, status);
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        localAccessor.getProperty();
        // then: exactly two lookups with the very same component instances and the correct type token
        verify(cache).getAccessor(version, IConceptPropertyComponentAccessor.class);
        verify(cache).getAccessor(status, IConceptPropertyComponentAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    /**
     * Defensive branch check (corrected expectation): the map function performs no null-checking,
     * but {@code ImmutableList} cannot hold nulls - hence a cache miss aborts the whole terminal
     * operation with a {@link NullPointerException} instead of yielding a list with a "null hole".
     */
    @Test
    void test_GetProperty_CacheMissOnLaterComponent_AbortsWithNullPointerException() {
        // given: the first component resolves, the second one is intentionally NOT stubbed (-> null)
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptDefinitionComponent concept = newConcept(version, status);
        when(cache.getAccessor(version, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when / then
        assertThatThrownBy(localAccessor::getProperty).isInstanceOf(NullPointerException.class);
    }

    /**
     * Null-concept branch: the method dereferences the private final 'concept' field without a
     * guard, therefore a null concept results in an NPE rather than an empty list.
     * (Construction and invocation are asserted together so the test is independent of whether the
     * base class validates its constructor arguments.)
     */
    @Test
    void test_GetProperty_NullConcept_ThrowsNullPointerException() {
        // given / when / then
        assertThatThrownBy(() -> {
            final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, null);
            localAccessor.getProperty();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Missing-cache branch: the method assumes a non-null cache whenever at least one property
     * exists; {@code getCache().getAccessor(...)} is then invoked on a null reference.
     */
    @Test
    void test_GetProperty_NullCacheWithProperties_ThrowsNullPointerException() {
        // given
        final ConceptDefinitionComponent concept = newConcept(newProperty("version", "1.0"));
        // when / then
        assertThatThrownBy(() -> {
            final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(null, concept);
            localAccessor.getProperty();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Complementary case: with zero properties the short-circuit empty-stream path never
     * dereferences the cache, so a null cache does not cause an NPE.
     */
    @Test
    void test_GetProperty_NullCacheWithoutProperties_ReturnsEmptyList() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(null, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).isNotNull().isEmpty();
    }

    /**
     * The mapping lambda is content-agnostic: a property component without code and without any
     * value[x] must still be mapped to an accessor (not filtered out, no NPE).
     */
    @Test
    void test_GetProperty_CompletelyEmptyPropertyComponent_IsStillMapped() {
        // given
        final ConceptPropertyComponent emptyComponent = new ConceptPropertyComponent();
        final ConceptDefinitionComponent concept = newConcept(emptyComponent);
        when(cache.getAccessor(emptyComponent, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(wrappedProperty1.getCode()).thenReturn(Optional.empty());
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isNotNull().isSameAs(wrappedProperty1);
        assertThat(result.get(0).getCode()).isEqualTo(Optional.empty());
    }

    /**
     * Verifies that the choice of value[x] type in the underlying FHIR element is irrelevant for
     * getProperty(): every property is mapped exactly once regardless of its value representation.
     */
    @Test
    void test_GetProperty_AllValueTypeVariantsAreMappedIndependently() {
        // given: valueString / valueInteger / valueBoolean / valueCoding
        final ConceptPropertyComponent stringProperty = new ConceptPropertyComponent();
        stringProperty.setCode("string-property");
        stringProperty.setValue(new StringType("1.0"));
        final ConceptPropertyComponent integerProperty = new ConceptPropertyComponent();
        integerProperty.setCode("integer-property");
        integerProperty.setValue(new IntegerType(42));
        final ConceptPropertyComponent booleanProperty = new ConceptPropertyComponent();
        booleanProperty.setCode("boolean-property");
        booleanProperty.setValue(new BooleanType(Boolean.TRUE));
        final ConceptPropertyComponent codingProperty = new ConceptPropertyComponent();
        codingProperty.setCode("coding-property");
        codingProperty.setValue(new Coding().setSystem("http://example.org").setCode("sample"));
        final ConceptDefinitionComponent concept = newConcept(stringProperty, integerProperty, booleanProperty, codingProperty);
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).hasSize(4).containsExactly(wrappedProperty1, wrappedProperty1, wrappedProperty1, wrappedProperty1);
    }

    /**
     * Boundary test on payload size / character content: a >=10.000 character code containing
     * unicode, whitespace and XML/HTML special characters plus an extension must be mapped
     * verbatim - no truncation, escaping or exception.
     */
    @Test
    void test_GetProperty_ExtremeCodeContentAndExtensionsDoNotAffectMapping() {
        // given
        final StringBuilder codeBuilder = new StringBuilder();
        final String fragment = "\u00e4\u00f6\u00fc \t\n<>&\"'";
        while (codeBuilder.length() < 10_000) {
            codeBuilder.append(fragment);
        }
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(codeBuilder.toString());
        component.setValue(new StringType("value"));
        component.addExtension(new Extension().setUrl("http://example.org/fhir/StructureDefinition/test-extension"));
        final ConceptDefinitionComponent concept = newConcept(component);
        when(cache.getAccessor(component, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).hasSize(1).containsExactly(wrappedProperty1);
        verify(cache).getAccessor(component, IConceptPropertyComponentAccessor.class);
    }

    /**
     * Confirms the method builds a fresh immutable list on every invocation: no shared/cached
     * instance is returned, but the content is deterministic and equals-comparable.
     */
    @Test
    void test_GetProperty_RepeatedInvocationsReturnFreshButEqualLists() {
        // given
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptDefinitionComponent concept = newConcept(version, status);
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> first = localAccessor.getProperty();
        final ImmutableList<IConceptPropertyComponentAccessor> second = localAccessor.getProperty();
        // then: different instances, identical content
        assertThat(first).isNotSameAs(second);
        assertThat(first).isEqualTo(second).hasSize(2);
    }

    /**
     * Verifies that the accessor reads the live property list at invocation time (a mutation
     * performed BEFORE the call is visible), complementing the snapshot test above.
     */
    @Test
    void test_GetProperty_PropertiesAddedAfterConstructionAreVisible() {
        // given: concept created WITHOUT properties, accessor constructed on it
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when: no property yet
        assertThat(localAccessor.getProperty()).isEmpty();
        // given: a property is added afterwards
        final ConceptPropertyComponent component = newProperty("version", "1.0");
        concept.addProperty(component);
        when(cache.getAccessor(component, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        // then
        assertThat(localAccessor.getProperty()).hasSize(1).containsExactly(wrappedProperty1);
    }

    /**
     * Removal boundary: the returned accessor list tracks the current state of
     * {@code concept.getProperty()} and shrinks accordingly without index misalignment.
     */
    @Test
    void test_GetProperty_RemovedComponentIsNotPartOfTheResult() {
        // given: three components, the middle one removed before the invocation
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptPropertyComponent date = newProperty("date", "2025-01-01");
        final ConceptDefinitionComponent concept = newConcept(version, status, date);
        concept.getProperty().remove(status);
        when(cache.getAccessor(version, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(date, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then: the two remaining components keep their relative order
        assertThat(result).hasSize(2).containsExactly(wrappedProperty1, wrappedProperty3);
        verify(cache, never()).getAccessor(status, IConceptPropertyComponentAccessor.class);
    }

    /**
     * Documents that the mapping is a pure per-element transformation: if the cache hands back the
     * same instance for every component, the list keeps repeated references instead of collapsing.
     */
    @Test
    void test_GetProperty_SharedCacheResultIsRepeatedForEveryComponent() {
        // given
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptPropertyComponent date = newProperty("date", "2025-01-01");
        final ConceptDefinitionComponent concept = newConcept(version, status, date);
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then
        assertThat(result).hasSize(3).containsExactly(wrappedProperty1, wrappedProperty1, wrappedProperty1);
        assertThat(result.get(0)).isSameAs(result.get(2));
    }

    /**
     * Type-safety boundary: the stream pipeline performs no instanceof/type check, so a mis-typed
     * cache result is propagated into the list and only fails at the point of use.
     */
    @Test
    void test_GetProperty_ForeignAccessorInstanceIsPropagatedAndFailsLate() {
        // given: the cache hands back an object implementing a DIFFERENT accessor interface
        final IConceptDefinitionComponentAccessor foreign = mock(IConceptDefinitionComponentAccessor.class);
        final ConceptPropertyComponent component = newProperty("version", "1.0");
        final ConceptDefinitionComponent concept = newConcept(component);
        doReturn(foreign).when(cache).getAccessor(component, IConceptPropertyComponentAccessor.class);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when: getProperty() itself completes - no type validation happens inside the method
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then: the foreign object is stored verbatim ...
        assertThat(result).hasSize(1);
        final Object raw = result.get(0);
        assertThat(raw).isSameAs(foreign);
        // ... and only fails when it is actually used as a property accessor
        assertThatThrownBy(() -> ((IConceptPropertyComponentAccessor) raw).getCode()).isInstanceOf(ClassCastException.class);
    }

    /**
     * Generalizes the single cache-miss case to a total cache miss: no filtering and no
     * substitution happens - the collector rejects the nulls with an NPE.
     */
    @Test
    void test_GetProperty_TotalCacheMissAbortsCollection() {
        // given: three components, the mock cache answers null for EVERY lookup (default answer)
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptPropertyComponent date = newProperty("date", "2025-01-01");
        final ConceptDefinitionComponent concept = newConcept(version, status, date);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when / then
        assertThatThrownBy(localAccessor::getProperty).isInstanceOf(NullPointerException.class);
        verify(cache, atLeastOnce()).getAccessor(any(), eq(IConceptPropertyComponentAccessor.class));
    }

    /**
     * Scale/boundary test on the stream pipeline: guarantees linear, one-cache-lookup-per-property
     * behaviour (and insertion order) for a large property list.
     */
    @Test
    void test_GetProperty_ThousandComponentsCauseExactlyOneLookupEachInOrder() {
        // given: 1000 distinct property components
        final int volume = 1000;
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final List<ConceptPropertyComponent> components = new ArrayList<>(volume);
        for (int i = 0; i < volume; i++) {
            final ConceptPropertyComponent component = new ConceptPropertyComponent();
            component.setCode("code-" + i);
            component.setValue(new StringType("value-" + i));
            concept.addProperty(component);
            components.add(component);
        }
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = localAccessor.getProperty();
        // then: one accessor per property, no extra or missing lookups, order preserved
        assertThat(result).hasSize(volume);
        final ArgumentCaptor<ConceptPropertyComponent> captor = ArgumentCaptor.forClass(ConceptPropertyComponent.class);
        verify(cache, times(volume)).getAccessor(captor.capture(), eq(IConceptPropertyComponentAccessor.class));
        final List<ConceptPropertyComponent> captured = captor.getAllValues();
        assertThat(captured).hasSize(volume);
        for (int i = 0; i < volume; i++) {
            assertThat(captured.get(i)).isSameAs(components.get(i));
        }
    }

    /**
     * Selective-failure path: an exception raised while mapping a later element surfaces to the
     * caller unchanged (message preserved) - no partial list is returned.
     */
    @Test
    void test_GetProperty_ExceptionDuringMappingIsPropagatedUnchanged() {
        // given
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptPropertyComponent date = newProperty("date", "2025-01-01");
        final ConceptDefinitionComponent concept = newConcept(version, status, date);
        when(cache.getAccessor(version, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(status, IConceptPropertyComponentAccessor.class)).thenThrow(new IllegalArgumentException("bad component"));
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when / then: the terminal operation does not swallow per-element errors
        assertThatThrownBy(localAccessor::getProperty).isInstanceOf(IllegalArgumentException.class).hasMessage("bad component");
    }

    /**
     * Read-only concurrency check: the method must be safe to call from multiple threads on an
     * unchanged concept, always producing a freshly materialized immutable snapshot.
     */
    @Test
    void test_GetProperty_ConcurrentInvocationsProduceConsistentSnapshots() throws Exception {
        // given: five property components, left unmodified during the test
        final ConceptDefinitionComponent concept = newConcept(newProperty("version", "1.0"), newProperty("status", "active"), newProperty("date", "2025-01-01"), newProperty("publisher", "Fhlintstone"), newProperty("effective", "2025-01-01"));
        when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        final int threadCount = 10;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            // when: ten concurrent invocations
            final List<Future<ImmutableList<IConceptPropertyComponentAccessor>>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(localAccessor::getProperty));
            }
            // then: every thread observes the same, complete and immutable snapshot
            for (final Future<ImmutableList<IConceptPropertyComponentAccessor>> future : futures) {
                final ImmutableList<IConceptPropertyComponentAccessor> concurrentResult = future.get(30, TimeUnit.SECONDS);
                assertThat(concurrentResult).hasSize(5).containsExactly(wrappedProperty1, wrappedProperty1, wrappedProperty1, wrappedProperty1, wrappedProperty1);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Corrects the earlier "null hole" assumption: {@code ImmutableList} cannot hold nulls, so a
     * cache miss on ANY element aborts the whole terminal operation with an NPE - no list is
     * returned to the caller.
     */
    @Test
    void test_GetProperty_NullMappedAccessorInMiddleAbortsWholeCollection() {
        // given: three components; the middle lookup is intentionally not stubbed (-> null)
        final ConceptPropertyComponent version = newProperty("version", "1.0");
        final ConceptPropertyComponent status = newProperty("status", "active");
        final ConceptPropertyComponent date = newProperty("date", "2025-01-01");
        final ConceptDefinitionComponent concept = newConcept(version, status, date);
        when(cache.getAccessor(version, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when / then
        assertThatThrownBy(localAccessor::getProperty).isInstanceOf(NullPointerException.class);
    }

    /**
     * Single-element boundary of the null-rejection path: proves the pipeline neither filters nulls
     * nor substitutes a default accessor, and that the failure surfaces immediately (one lookup).
     */
    @Test
    void test_GetProperty_SingleComponentWithNullMappingFailsFastWithOneLookup() {
        // given: exactly one component; the cache answers null (default mock answer)
        final ConceptPropertyComponent component = newProperty("version", "1.0");
        final ConceptDefinitionComponent concept = newConcept(component);
        final ConceptDefinitionComponentAccessorR5 localAccessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
        // when / then
        assertThatThrownBy(localAccessor::getProperty).isInstanceOf(NullPointerException.class);
        verify(cache, times(1)).getAccessor(component, IConceptPropertyComponentAccessor.class);
    }

    /**
     * Null-entry variant of the null-rejection path: a null element inside the source property list
     * is forwarded to the cache and, because the cache also maps it to null, the collector fails
     * with an NPE.
     */
    @Test
    void test_GetProperty_NullEntryInSourceListIsForwardedToTheCacheAndAborts() {
        // given: a stubbed property list containing one null entry (HAPI itself never creates such
        // lists, therefore the wrapped component is mocked here)
        when(wrapped.getProperty()).thenReturn(Arrays.asList(property1, null));
        // the first entry resolves to a valid accessor, the null entry stays unmapped (-> null)
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        // when / then
        assertThatThrownBy(() -> accessor.getProperty()).isInstanceOf(NullPointerException.class);
        verify(cache).getAccessor(isNull(), eq(IConceptPropertyComponentAccessor.class));
    }
}