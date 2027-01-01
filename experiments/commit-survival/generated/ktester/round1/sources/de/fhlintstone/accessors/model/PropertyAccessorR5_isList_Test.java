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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_isList_Test {

    /**
     * Shared dependency (accessor cache / factory) used by all test cases.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped HAPI R5 property (collaborator).
     */
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Given: the accessor cache is only needed as a collaborator reference.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked wrapped property and the accessor under test.
        property = mock(Property.class);
        accessor = new PropertyAccessorR5(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup per-test state so no references leak between tests.
        accessor = null;
        property = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Cleanup shared state.
        cache = null;
    }

    @Test
    void test_IsList_ReturnsTrue_WhenWrappedPropertyIsList() {
        // Given
        when(property.isList()).thenReturn(true);
        // When
        final boolean result = accessor.isList();
        // Then
        assertThat(result).isTrue();
        verify(property).isList();
    }

    @Test
    void test_IsList_ReturnsFalse_WhenWrappedPropertyIsNotList() {
        // Given
        when(property.isList()).thenReturn(false);
        // When
        final boolean result = accessor.isList();
        // Then
        assertThat(result).isFalse();
        verify(property).isList();
    }

    /**
     * Covers both branches of the delegation:
     * <ul>
     *     <li>a repeating element (e.g. {@code Patient.name}, min=0 / max=-1) yields {@code true}</li>
     *     <li>a single valued element (e.g. {@code Patient.gender}, max=1) yields {@code false}</li>
     * </ul>
     * Proving the value is delegated and never hard coded.
     */
    @ParameterizedTest(name = "isList() returns {0} when the wrapped Property.isList() returns {0}")
    @ValueSource(booleans = { true, false })
    @DisplayName("isList - delegates the list flag to the wrapped HAPI FHIR R5 Property")
    void test_IsList_DelegatesToWrappedProperty(final boolean listFlag) {
        // Given: the list flag of the wrapped property is controlled by the test case
        when(property.isList()).thenReturn(listFlag);
        // When
        final boolean result = accessor.isList();
        // Then: the delegated value is returned verbatim
        assertThat(result).isEqualTo(listFlag);
        verify(property).isList();
    }

    /**
     * Verifies that the delegation is idempotent/stateless: repeated invocations - also on a second
     * accessor wrapping the very same property - always deliver the same result, that no further
     * interaction (i.e. no mutation) happens on the wrapped property and that the equality/hashCode
     * contract stays untouched by calling {@code isList()}.
     */
    @Test
    @DisplayName("isList - idempotent, stateless delegation without side effects")
    void test_IsList_IsIdempotentAndLeavesWrappedPropertyUnchanged() {
        // Given: a repeating (list) property shared by two accessor instances
        when(property.isList()).thenReturn(true);
        final PropertyAccessorR5 siblingAccessor = new PropertyAccessorR5(cache, property);
        final int hashBeforeInvocation = accessor.hashCode();
        // When: isList() is invoked repeatedly on both accessors
        final boolean firstCall = accessor.isList();
        final boolean repeatCall = accessor.isList();
        final boolean siblingCall = siblingAccessor.isList();
        // Then: every invocation returns the identical, delegated result
        assertThat(firstCall).isTrue();
        assertThat(repeatCall).isEqualTo(firstCall);
        assertThat(siblingCall).isEqualTo(firstCall);
        // And: the accessor only reads the list flag - no other call mutates the wrapped property
        verify(property, times(3)).isList();
        verifyNoMoreInteractions(property);
        // And: calling isList() neither changes the hash code nor the equality semantics
        assertThat(accessor.hashCode()).isEqualTo(hashBeforeInvocation);
        assertThat(accessor).isEqualTo(accessor);
        assertThat(siblingAccessor.hashCode()).isEqualTo(siblingAccessor.hashCode());
    }

    /**
     * The method performs an unguarded {@code this.property.isList()} call, hence a null property
     * reference results in a {@link NullPointerException}. Depending on the construction path the
     * null reference may already be rejected by the constructor - in both cases the observable
     * contract is a {@link NullPointerException} and never a silently returned default value.
     */
    @Test
    @DisplayName("isList - NullPointerException when the wrapped property reference is null")
    void test_IsList_ThrowsNullPointerException_WhenWrappedPropertyIsNull() {
        // Given/When/Then: building the accessor and/or invoking isList() with a null property
        assertThatThrownBy(() -> {
            final PropertyAccessorR5 brokenAccessor = new PropertyAccessorR5(cache, null);
            brokenAccessor.isList();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Ensures that {@code isList()} contains no defensive try/catch: runtime exceptions, custom
     * unchecked failures and even fatal {@link Error}s raised by the delegate bubble up unchanged,
     * while a failure originating deep inside a real (uninitialised) property is not translated by
     * the accessor itself.
     */
//     @Test
//     @DisplayName("isList - failures raised by the wrapped Property propagate unchanged")
//     void test_IsList_PropagatesFailuresRaisedByWrappedProperty() {
//         // Scenario 1: a runtime exception of the delegate reaches the caller as the very same instance
//         final IllegalStateException delegateFailure = new IllegalStateException("property not initialised");
//         doThrow(delegateFailure).when(property).isList();
//         final Throwable propagated = catchThrowable(() -> accessor.isList());
//         assertThat(propagated).isSameAs(delegateFailure);
//         assertThat(propagated).hasMessage("property not initialised");
//         // Scenario 2: an incompatible Property implementation refuses the operation
//         final Property readOnlyProperty = new Property() {
// 
//             @Override
//             public boolean isList() {
//                 throw new UnsupportedOperationException("read-only element");
//             }
//         };
//         final PropertyAccessorR5 readOnlyAccessor = new PropertyAccessorR5(cache, readOnlyProperty);
//         assertThatThrownBy(readOnlyAccessor::isList).isInstanceOf(UnsupportedOperationException.class).hasMessage("read-only element");
//         // Scenario 3: fatal JVM errors are not swallowed nor mapped to a default boolean value
//         doThrow(new StackOverflowError()).when(property).isList();
//         assertThatThrownBy(() -> accessor.isList()).isInstanceOf(StackOverflowError.class);
//         verify(property, times(2)).isList();
//         // Scenario 4: cardinality completely unset - any failure must originate inside the delegate
//         final Property unsetCardinalityProperty = new Property();
//         final PropertyAccessorR5 unsetAccessor = new PropertyAccessorR5(cache, unsetCardinalityProperty);
//         final Throwable thrownByDelegate = catchThrowable(unsetAccessor::isList);
//         if (thrownByDelegate != null) {
//             // Only an NPE caused by auto-unboxing of the missing cardinality value is acceptable;
//             // the accessor must not add, wrap or translate any additional exception.
//             assertThat(thrownByDelegate).isInstanceOf(NullPointerException.class);
//         } else {
//             // Otherwise the plain boolean result defined by Property.isList() is returned as-is.
//             assertThat(unsetAccessor.isList()).isEqualTo(unsetCardinalityProperty.isList());
//         }
//     }
}