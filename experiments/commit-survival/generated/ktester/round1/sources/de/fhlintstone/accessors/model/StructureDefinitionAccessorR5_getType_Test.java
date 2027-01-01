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
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getType_Test {

    /**
     * The wrapped {@link StructureDefinition} instance (test double).
     */
    private StructureDefinition wrapped;

    /**
     * The accessor cache / factory dependency (test double).
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked wrapped resource and a mocked accessor cache.
        wrapped = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        cache = null;
        wrapped = null;
    }

    @Test
    void test_GetType_WithoutValue() {
        // Given
        when(wrapped.hasType()).thenReturn(false);
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        // When
        final Optional<String> result = accessor.getType();
        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetType_WithValue() {
        // Given
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn("Lorem ipsum");
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        // When
        final Optional<String> result = accessor.getType();
        // Then
        assertThat(result).contains("Lorem ipsum");
    }

    @Test
    void test_GetType_WithoutValue_DoesNotQueryTheTypeValue() {
        // Given: the delegate reports that no type is present.
        when(wrapped.hasType()).thenReturn(false);
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        // When
        final Optional<String> result = accessor.getType();
        // Then: the false branch must be taken without dereferencing the (absent) type value.
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        verify(wrapped, never()).getType();
    }

    @Test
    void test_GetType_WithRealStructureDefinitionWithoutType_ReturnsEmptyOptional() {
        // Given: a freshly created (untouched) StructureDefinition, i.e. no 'type' element at all.
        final StructureDefinition real = new StructureDefinition();
        accessor = new StructureDefinitionAccessorR5(cache, real);
        // When
        final Optional<String> result = accessor.getType();
        // Then: graceful empty Optional - neither null nor an exception.
        assertThat(real.hasType()).isFalse();
        assertThat(result).isEmpty();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void test_GetType_AfterTypeClearedViaSetTypeNull_ReturnsEmpty() {
        // Given: a type was set and then cleared again -> the primitive is null once more.
        final StructureDefinition real = new StructureDefinition();
        real.setType("Patient");
        assertThat(real.hasType()).isTrue();
        real.setType(null);
        accessor = new StructureDefinitionAccessorR5(cache, real);
        // When
        final Optional<String> result = accessor.getType();
        // Then: the accessor reflects the *current* state, not a cached one.
        assertThat(real.hasType()).isFalse();
        assertThat(result).isEmpty();
    }

    @ParameterizedTest(name = "type = ''{0}'' is returned verbatim")
    @ValueSource(strings = { "Patient", "Observation", "Condition", "http://hl7.org/fhir/documentmanifest", "Lorem ipsum" })
    void test_GetType_WithAnyTypeValue_ReturnsValueVerbatim(final String type) {
        // Given: any (well-known or non-standard) type value.
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn(type);
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        // When
        final Optional<String> result = accessor.getType();
        // Then: no filtering / normalization happens - the delegate value is wrapped as-is.
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(type);
    }

    @Test
    void test_GetType_WithRealStructureDefinitionHavingType_ReturnsEngagedOptional() {
        // Given: a real StructureDefinition whose 'type' element is set.
        final StructureDefinition real = new StructureDefinition();
        real.setType("Patient");
        accessor = new StructureDefinitionAccessorR5(cache, real);
        // When
        final Optional<String> result = accessor.getType();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(real.getType());
        assertThat(result).contains("Patient");
    }

    @Test
    void test_GetType_WithEmptyStringType_BranchDecisionMatchesHasType() {
        // Given: boundary case - the type primitive is explicitly set to the empty string.
        final StructureDefinition real = new StructureDefinition();
        real.setType("");
        accessor = new StructureDefinitionAccessorR5(cache, real);
        // When
        final Optional<String> result = accessor.getType();
        // Then: the result must be consistent with the delegate's hasType() decision.
        if (real.hasType()) {
            assertThat(result).contains("");
        } else {
            assertThat(result).isEmpty();
        }
    }

    @Test
    void test_GetType_ReEvaluatesDelegateStateOnEveryInvocation() {
        // Given: an accessor built from a StructureDefinition without a type.
        final StructureDefinition real = new StructureDefinition();
        accessor = new StructureDefinitionAccessorR5(cache, real);
        // When / Then: the false branch is taken initially ...
        assertThat(accessor.getType()).isEmpty();
        // ... and the true branch after the mutable delegate is changed afterwards.
        real.setType("Observation");
        assertThat(accessor.getType()).contains("Observation");
    }

    @Test
    void test_GetType_RepeatedInvocationsAreIdempotent() {
        // Given
        final StructureDefinition real = new StructureDefinition();
        real.setType("Condition");
        accessor = new StructureDefinitionAccessorR5(cache, real);
        // When
        final Optional<String> first = accessor.getType();
        final Optional<String> second = accessor.getType();
        // Then: no side effects, no caching corruption - both calls are equivalent.
        assertThat(first).contains("Condition");
        assertThat(second).isEqualTo(first);
    }

    @Test
    void test_GetType_WithNullWrappedStructureDefinition_SurfacesAsNullPointerException() {
        // Given: attempt to build an accessor without a delegate resource.
        final AtomicReference<StructureDefinitionAccessorR5> holder = new AtomicReference<>();
        final Throwable constructionFailure = catchThrowable(() -> holder.set(new StructureDefinitionAccessorR5(cache, null)));
        // Then: either the constructor rejects the null delegate, ...
        if (constructionFailure instanceof NullPointerException) {
            assertThat(constructionFailure).isInstanceOf(NullPointerException.class);
        } else if (constructionFailure != null) {
            throw new AssertionError("Unexpected failure while constructing the accessor", constructionFailure);
        } else {
            // ... or getType() must surface the NPE instead of silently returning Optional.empty().
            assertThatThrownBy(holder.get()::getType).isInstanceOf(NullPointerException.class);
        }
    }

    @Test
    void test_GetType_InconsistentSubclassDelegate_ThrowsNullPointerException() {
        // Given: a delegate that claims to have a type but yields null for it.
        final StructureDefinition inconsistent = new StructureDefinition() {

            @Override
            public boolean hasType() {
                return true;
            }

            @Override
            public String getType() {
                return null;
            }
        };
        accessor = new StructureDefinitionAccessorR5(cache, inconsistent);
        // When / Then: Optional.of(null) fails fast with an NPE (no silent degradation to empty).
        assertThatThrownBy(accessor::getType).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetType_MockHasTypeTrueButNullType_ThrowsNullPointerException() {
        // Given: deterministic reproduction of the inconsistent-delegate scenario via a test double.
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn(null);
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        // When / Then
        assertThatThrownBy(accessor::getType).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetType_DelegateBecomesInconsistentBetweenInvocations_SecondCallThrowsNullPointer() {
        // Given: a healthy delegate.
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn("Patient");
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        // When
        final Optional<String> first = accessor.getType();
        // Then: the first invocation succeeds ...
        assertThat(first).contains("Patient");
        // When the delegate turns inconsistent (hasType() == true, getType() == null)
        when(wrapped.getType()).thenReturn(null);
        // Then: the failure originates from the *current* delegate state, not from construction.
        assertThatThrownBy(accessor::getType).isInstanceOf(NullPointerException.class);
    }
}
