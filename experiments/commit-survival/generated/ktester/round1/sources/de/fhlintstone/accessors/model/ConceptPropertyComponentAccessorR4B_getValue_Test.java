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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.DataType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.hl7.fhir.r4b.model.StringType;
import de.fhlintstone.accessors.model.ITypeAccessor;

@ExtendWith(MockitoExtension.class)
class ConceptPropertyComponentAccessorR4B_getValue_Test {

    /**
     * The wrapped (mocked) FHIR R4B element.
     */
    private ConceptPropertyComponent wrapped;

    /**
     * The (mocked) accessor cache / factory handed over to the accessor.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptPropertyComponentAccessorR4B accessor;

    @Mock
    private DataType value;

    @Mock
    private ITypeAccessor wrappedValue;

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked wrapped element and a mocked accessor cache
        this.wrapped = mock(ConceptPropertyComponent.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new ConceptPropertyComponentAccessorR4B(this.cache, this.wrapped);
        assertNotNull(this.accessor, "the accessor under test must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    /**
     * Stubs the mocked wrapped element so that it reports a present value.
     */
    private void givenWrappedElementHasAValue() {
        when(this.wrapped.hasValue()).thenReturn(true);
        when(this.wrapped.getValue()).thenReturn(this.value);
    }

    @Test
    @DisplayName("getValue() returns an empty Optional if the wrapped element has no value")
    void test_GetValue_WithoutValue() {
        // given
        when(this.wrapped.hasValue()).thenReturn(false);
        // when
        final Optional<ITypeAccessor> result = assertDoesNotThrow(this.accessor::getValue);
        // then
        assertThat(result).isEmpty();
        verify(this.wrapped).hasValue();
        verify(this.wrapped, never()).getValue();
        verify(this.cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), eq(ITypeAccessor.class));
    }

    @Test
    @DisplayName("getValue() returns the cached type accessor if the wrapped element has a value")
    void test_GetValue_WithValue() {
        // given
        when(this.wrapped.hasValue()).thenReturn(true);
        when(this.wrapped.getValue()).thenReturn(this.value);
        when(this.cache.getAccessor(this.value, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        final Optional<ITypeAccessor> result = assertDoesNotThrow(this.accessor::getValue);
        // then
        assertThat(result).isPresent().contains(this.wrappedValue);
        verify(this.wrapped).hasValue();
        verify(this.wrapped).getValue();
        verify(this.cache).getAccessor(this.value, ITypeAccessor.class);
    }

    @Test
    @DisplayName("getValue() delivers the very same accessor instance on repeated invocation")
    void test_GetValue_IsStable() {
        // given
        givenWrappedElementHasAValue();
        when(this.cache.getAccessor(this.value, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        final Optional<ITypeAccessor> first = this.accessor.getValue();
        final Optional<ITypeAccessor> second = this.accessor.getValue();
        // then: idempotency - no side effects, the shared cache hands out the same instance
        assertThat(first).contains(this.wrappedValue);
        assertThat(second).contains(this.wrappedValue);
        assertThat(first).isEqualTo(second);
        assertThat(first).containsSame(this.wrappedValue);
        assertThat(second).containsSame(this.wrappedValue);
    }

    @Test
    @DisplayName("getValue() returns a non-empty Optional<ITypeAccessor> for a real string property value")
    void test_GetValue_HappyPathWithStringValue() {
        // given: a genuine FHIR element carrying a StringType value ('urn:oid:test|some-code')
        final ConceptPropertyComponent realComponent = new ConceptPropertyComponent();
        realComponent.setValue(new StringType("urn:oid:test|some-code"));
        final IAccessorCache realCache = mock(IAccessorCache.class);
        final ITypeAccessor expected = mock(ITypeAccessor.class);
        when(realCache.getAccessor(any(DataType.class), eq(ITypeAccessor.class))).thenReturn(expected);
        final ConceptPropertyComponentAccessorR4B sut = new ConceptPropertyComponentAccessorR4B(realCache, realComponent);
        // when
        final Optional<ITypeAccessor> result = assertDoesNotThrow(sut::getValue);
        // then: the 'true' branch is taken and the cache created the accessor for the very value element
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(expected);
        verify(realCache).getAccessor(any(DataType.class), eq(ITypeAccessor.class));
    }

    @Test
    @DisplayName("getValue() also works for backbone value types (here: CodeableConcept)")
    void test_GetValue_HappyPathWithCodeableConceptValue() {
        // given: the value is a CodeableConcept - the generic lookup must not be limited to primitives
        final CodeableConcept codeableConcept = new CodeableConcept();
        when(this.wrapped.hasValue()).thenReturn(true);
        when(this.wrapped.getValue()).thenReturn(codeableConcept);
        when(this.cache.getAccessor(codeableConcept, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        final Optional<ITypeAccessor> result = assertDoesNotThrow(this.accessor::getValue);
        // then
        assertThat(result).isPresent().contains(this.wrappedValue);
        verify(this.cache).getAccessor(codeableConcept, ITypeAccessor.class);
    }

    @Test
    @DisplayName("getValue() takes the 'true' branch although the value element carries a blank string")
    void test_GetValue_BoundaryBlankStringValue() {
        // given: the element exists (presence based check) although its content is blank
        final StringType blank = new StringType("");
        when(this.wrapped.hasValue()).thenReturn(true);
        when(this.wrapped.getValue()).thenReturn(blank);
        when(this.cache.getAccessor(blank, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        final Optional<ITypeAccessor> result = assertDoesNotThrow(this.accessor::getValue);
        // then
        assertThat(result).isPresent().contains(this.wrappedValue);
        verify(this.cache).getAccessor(blank, ITypeAccessor.class);
    }

    @Test
    @DisplayName("getValue() returns Optional.empty() for a property without any value element")
    void test_GetValue_PropertyWithoutValueElement() {
        // given: only url/code are populated, no value element is present
        when(this.wrapped.hasValue()).thenReturn(false);
        // when
        final Optional<ITypeAccessor> result = assertDoesNotThrow(this.accessor::getValue);
        // then
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result.orElse(null)).isNull();
        verify(this.cache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }

    @Test
    @DisplayName("getValue() re-evaluates the state: empty first, present afterwards")
    void test_GetValue_StateTransitionFromEmptyToPresent() {
        // given: the first call sees no value, the second call sees a value
        when(this.wrapped.hasValue()).thenReturn(false, true);
        when(this.wrapped.getValue()).thenReturn(this.value);
        when(this.cache.getAccessor(this.value, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        final Optional<ITypeAccessor> beforeSetting = assertDoesNotThrow(this.accessor::getValue);
        final Optional<ITypeAccessor> afterSetting = assertDoesNotThrow(this.accessor::getValue);
        // then
        assertThat(beforeSetting).isEmpty();
        assertThat(afterSetting).isPresent().contains(this.wrappedValue);
        verify(this.wrapped, times(2)).hasValue();
        verify(this.wrapped, times(1)).getValue();
    }

    @Test
    @DisplayName("getValue() returns Optional.empty() again after the value has been removed")
    void test_GetValue_ValueRemovedYieldsEmptyAgain() {
        // given: first call has a value, second call the value has been removed
        when(this.wrapped.hasValue()).thenReturn(true, false);
        when(this.wrapped.getValue()).thenReturn(this.value);
        when(this.cache.getAccessor(this.value, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        final Optional<ITypeAccessor> withValue = this.accessor.getValue();
        final Optional<ITypeAccessor> afterRemoval = this.accessor.getValue();
        // then: the decision is re-evaluated on every call, it is not cached
        assertThat(withValue).isPresent().contains(this.wrappedValue);
        assertThat(afterRemoval).isEmpty();
        verify(this.wrapped, times(2)).hasValue();
        verify(this.wrapped, times(1)).getValue();
    }

    @Test
    @DisplayName("getValue() unwraps exactly the accessor instance supplied by the cache")
    void test_GetValue_ReturnsTheVerySameCacheInstance() {
        // given
        givenWrappedElementHasAValue();
        when(this.cache.getAccessor(this.value, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        final Optional<ITypeAccessor> result = this.accessor.getValue();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(this.wrappedValue);
    }

    @Test
    @DisplayName("getValue() delegates exactly once and always requests ITypeAccessor")
    void test_GetValue_DelegatesExactlyOnceToTheCache() {
        // given
        givenWrappedElementHasAValue();
        when(this.cache.getAccessor(this.value, ITypeAccessor.class)).thenReturn(this.wrappedValue);
        // when
        this.accessor.getValue();
        // then
        verify(this.cache, times(1)).getAccessor(eq(this.value), eq(ITypeAccessor.class));
        verifyNoMoreInteractions(this.cache);
    }

    @Test
    @DisplayName("getValue() fails with a NullPointerException if the cache cannot resolve an accessor (returns null)")
    void test_GetValue_CacheReturnsNull_ThrowsNullPointerException() {
        // given: the cache is *not* stubbed, hence it returns null (default mock behaviour)
        givenWrappedElementHasAValue();
        // when / then: Optional.of(null) rejects the null immediately
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> this.accessor.getValue());
        assertThat(thrown).isNotNull();
        verify(this.cache).getAccessor(this.value, ITypeAccessor.class);
    }

    @Test
    @DisplayName("Constructing the accessor with a null wrapped element must not silently yield Optional.empty()")
    void test_Constructor_NullWrappedElement_FailsEagerlyOrLazily() {
        // when: the failure may happen in the constructor (super class contract) or in getValue()
        final Throwable failure = catchThrowable(() -> {
            final ConceptPropertyComponentAccessorR4B broken = new ConceptPropertyComponentAccessorR4B(this.cache, null);
            broken.getValue();
        });
        // then: a clear failure is expected - never a silent, empty Optional
        assertThat(failure).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Accessors wrapping equivalent components deliver equivalent getValue() results")
    void test_GetValue_EquivalentComponentsDeliverEquivalentResults() {
        // given: two distinct - but structurally equivalent - FHIR elements
        final ConceptPropertyComponent firstComponent = new ConceptPropertyComponent();
        firstComponent.setValue(new StringType("urn:oid:test|code"));
        final ConceptPropertyComponent secondComponent = new ConceptPropertyComponent();
        secondComponent.setValue(new StringType("urn:oid:test|code"));
        final IAccessorCache firstCache = mock(IAccessorCache.class);
        final IAccessorCache secondCache = mock(IAccessorCache.class);
        final ITypeAccessor firstTypeAccessor = mock(ITypeAccessor.class);
        final ITypeAccessor secondTypeAccessor = mock(ITypeAccessor.class);
        when(firstCache.getAccessor(any(DataType.class), eq(ITypeAccessor.class))).thenReturn(firstTypeAccessor);
        when(secondCache.getAccessor(any(DataType.class), eq(ITypeAccessor.class))).thenReturn(secondTypeAccessor);
        final ConceptPropertyComponentAccessorR4B firstAccessor = new ConceptPropertyComponentAccessorR4B(firstCache, firstComponent);
        final ConceptPropertyComponentAccessorR4B secondAccessor = new ConceptPropertyComponentAccessorR4B(secondCache, secondComponent);
        // when
        final Optional<ITypeAccessor> firstResult = assertDoesNotThrow(firstAccessor::getValue);
        final Optional<ITypeAccessor> secondResult = assertDoesNotThrow(secondAccessor::getValue);
        // then: both take the 'true' branch and deliver an equivalent (present) result
        assertThat(firstResult).isPresent().contains(firstTypeAccessor);
        assertThat(secondResult).isPresent().contains(secondTypeAccessor);
        assertThat(firstResult.isPresent()).isEqualTo(secondResult.isPresent());
        // value-object semantics are delegated to the super class (@EqualsAndHashCode(callSuper = true));
        // the hash code contract is only verified if the instances are considered equal
        if (firstAccessor.equals(secondAccessor)) {
            assertThat(firstAccessor).isEqualTo(secondAccessor);
            assertThat(firstAccessor.hashCode()).isEqualTo(secondAccessor.hashCode());
        }
    }

    @Test
    @DisplayName("getValue() propagates an IllegalArgumentException of the cache unchanged")
    void test_GetValue_CacheThrowsIllegalArgumentException() {
        // given
        givenWrappedElementHasAValue();
        final IllegalArgumentException failure = new IllegalArgumentException("No accessor registered for org.hl7.fhir.r4b.model.StringType");
        when(this.cache.getAccessor(this.value, ITypeAccessor.class)).thenThrow(failure);
        // when
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> this.accessor.getValue());
        // then: the collaborator error is not swallowed behind an empty Optional
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown).hasMessage("No accessor registered for org.hl7.fhir.r4b.model.StringType");
        verify(this.cache).getAccessor(this.value, ITypeAccessor.class);
    }

    @Test
    @DisplayName("getValue() propagates an IllegalStateException of the cache unchanged")
    void test_GetValue_CacheThrowsIllegalStateException() {
        // given
        final CodeableConcept codeableConcept = new CodeableConcept();
        when(this.wrapped.hasValue()).thenReturn(true);
        when(this.wrapped.getValue()).thenReturn(codeableConcept);
        when(this.cache.getAccessor(codeableConcept, ITypeAccessor.class)).thenThrow(new IllegalStateException("accessor cache not initialized"));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.accessor.getValue());
        // then
        assertThat(thrown).hasMessage("accessor cache not initialized");
        verify(this.cache).getAccessor(codeableConcept, ITypeAccessor.class);
    }

    @Test
    @DisplayName("getValue() throws a ClassCastException if the cache violates the requested accessor contract")
    void test_GetValue_CacheReturnsIncompatibleType_ThrowsClassCastException() {
        // given: the cache hands out an object that is *not* an ITypeAccessor
        final Object incompatible = new Object();
        givenWrappedElementHasAValue();
        doAnswer(invocation -> incompatible).when(this.cache).getAccessor(this.value, ITypeAccessor.class);
        // when / then: the implicit checkcast inside getValue() fails before Optional.of is evaluated
        assertThrows(ClassCastException.class, () -> this.accessor.getValue());
    }

//     @Test
//     @DisplayName("getValue() propagates a failure of the inherited getCache() before any lookup happens")
//     void test_GetValue_CacheProvisioningFails_Propagates() {
//         // given: a spy whose cache provisioning fails (the class is final, hence the inline mock maker)
//         when(this.wrapped.hasValue()).thenReturn(true);
//         final ConceptPropertyComponentAccessorR4B spyAccessor = spy(this.accessor);
//         doThrow(new UnsupportedOperationException("cache unavailable")).when(spyAccessor).getCache();
//         // when
//         final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, spyAccessor::getValue);
//         // then: the failure originates from cache acquisition, no accessor lookup is performed
//         assertThat(thrown).hasMessage("cache unavailable");
//         verifyNoInteractions(this.cache);
//         verify(this.cache, never()).getAccessor(any(), any());
//     }
}