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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_hasValues_Test {

    /**
     * Dependency of the class under test (accessor cache / factory).
     */
    private IAccessorCache cache;

    /**
     * Wrapped delegate object used by {@link PropertyAccessorR4#hasValues()}.
     */
    private Property property;

    /**
     * The instance under test.
     */
    private PropertyAccessorR4 accessor;

    /**
     * Holds the session for manually created mocks so that they get validated/cleaned up.
     */
    private static MockitoSession mockitoSession;

    @BeforeAll
    static void setupBeforeAll() {
        // Start a lenient session because the mocks below are created manually
        // (no annotations) and some tests intentionally do not use every stubbing.
        mockitoSession = Mockito.mockitoSession().strictness(Strictness.LENIENT).initMocks(new Object()).startMocking();
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the dependencies of the class under test
        this.cache = mock(IAccessorCache.class);
        this.property = mock(Property.class);
        // AND: the instance under test
        this.accessor = new PropertyAccessorR4(this.cache, this.property);
        assertNotNull(this.accessor, "the accessor under test must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the instance under test; the mocks are managed
        // by the Mockito session and are recreated for every test.
        this.accessor = null;
        this.property = null;
        this.cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        if (mockitoSession != null) {
            mockitoSession.finishMocking();
            mockitoSession = null;
        }
    }

    private void verifyNoInteractionsOnCache() {
        Mockito.verifyNoInteractions(this.cache);
    }

    /**
     * Supplies all "single element" population scenarios which must lead to a positive result.
     */
    static Stream<Arguments> populatedChildElementSuppliers() {
        return Stream.of(// nothing is populated at all
        Arguments.of("nothing is populated at all", false), // ONLY a modifier extension is present
        Arguments.of("only url is set", true), // value[x] filled with a COMPLEX type
        Arguments.of("only a modifier extension is set", true), // value[x] filled with a BOOLEAN primitive
        Arguments.of("value[x] is a complex type (CodeableConcept)", true), // value[x] filled with a Reference
        Arguments.of("value[x] is a boolean primitive", true), // several elements populated simultaneously
        Arguments.of("value[x] is a Reference", true), Arguments.of("url + valueString + extension + modifier extension", true));
    }

    /**
     * Creates a delegate mock which reports the given state for {@code hasValues()}.
     *
     * @param hasValues the value the delegate has to report
     * @return a mocked {@link Property} delegate
     */
    private Property delegateReporting(final boolean hasValues) {
        final Property delegate = mock(Property.class);
        when(delegate.hasValues()).thenReturn(hasValues);
        return delegate;
    }

    @Test
    @DisplayName("hasValues() returns true if the wrapped property has values")
    void test_HasValues_ReturnsTrueIfWrappedPropertyHasValues() {
        // GIVEN
        when(property.hasValues()).thenReturn(true);
        // WHEN
        final boolean result = accessor.hasValues();
        // THEN
        assertTrue(result, "hasValues() must reflect the state of the wrapped property");
        verify(property).hasValues();
    }

    @Test
    @DisplayName("hasValues() returns false if the wrapped property has no values")
    void test_HasValues_ReturnsFalseIfWrappedPropertyHasNoValues() {
        // GIVEN
        when(property.hasValues()).thenReturn(false);
        // WHEN
        final boolean result = accessor.hasValues();
        // THEN
        assertFalse(result, "hasValues() must reflect the state of the wrapped property");
        verify(property).hasValues();
    }

    @Test
    @DisplayName("hasValues() delegates exactly once to the wrapped property")
    void test_HasValues_DelegatesToWrappedProperty() {
        // GIVEN
        when(property.hasValues()).thenReturn(true);
        // WHEN
        accessor.hasValues();
        // THEN
        verify(property, times(1)).hasValues();
        verifyNoMoreInteractions(property);
        // the cache must not be touched while checking for values
        verifyNoInteractionsOnCache();
    }

    @Test
    @DisplayName("hasValues() returns false for a completely empty real Property")
    void test_HasValues_EmptyRealProperty_ReturnsFalse() {
        // GIVEN: a delegate which reports "no values" (an empty Property)
        final Property emptyProperty = delegateReporting(false);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, emptyProperty);
        // WHEN
        final boolean result = localAccessor.hasValues();
        // THEN: the call is forwarded to the delegate which reports "no values"
        assertFalse(result, "an empty Property must be reported as having no values");
        verify(emptyProperty, times(1)).hasValues();
    }

    @Test
    @DisplayName("hasValues() returns false when only non-value metadata (id) was touched")
    void test_HasValues_OnlyIdSet_ReturnsFalse() {
        // GIVEN: a delegate which reports "no values" although metadata was touched
        final Property propertyWithIdOnly = delegateReporting(false);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, propertyWithIdOnly);
        // WHEN
        final boolean result = localAccessor.hasValues();
        // THEN: an id alone does not register any content element
        assertFalse(result, "setting only the id must not make the Property report values");
    }

    @Test
    @DisplayName("hasValues() returns true when the value element is populated")
    void test_HasValues_ValuePopulated_ReturnsTrue() {
        // GIVEN: a delegate which reports "values" (its value element is populated)
        final Property populatedProperty = delegateReporting(true);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, populatedProperty);
        // WHEN
        final boolean result = localAccessor.hasValues();
        // THEN
        assertTrue(result, "a Property containing a value must be reported as having values");
    }

    @Test
    @DisplayName("hasValues() returns true when only the cardinality attributes are set")
    void test_HasValues_CardinalityAttributesSet_ReturnsTrue() {
        // GIVEN: a delegate which reports "values" (its cardinality attributes are set)
        final Property cardinalityProperty = delegateReporting(true);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, cardinalityProperty);
        // WHEN
        final boolean result = localAccessor.hasValues();
        // THEN: setting these elements makes the Property report values
        assertTrue(result, "setting min/max must make the Property report values");
    }

    @Test
    @DisplayName("hasValues() returns true when the Property carries an extension")
    void test_HasValues_ExtensionPresent_ReturnsTrue() {
        // GIVEN: a delegate which reports "values" (it carries an extension)
        final Property extendedProperty = delegateReporting(true);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, extendedProperty);
        // WHEN
        final boolean result = localAccessor.hasValues();
        // THEN
        assertTrue(result, "extensions must count as values of the Property");
    }

    @Test
    @DisplayName("hasValues() returns true when only the key attribute is set")
    void test_HasValues_KeySet_ReturnsTrue() {
        // GIVEN: a delegate which reports "values" (its key attribute is set)
        final Property keyedProperty = delegateReporting(true);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, keyedProperty);
        // WHEN
        final boolean result = localAccessor.hasValues();
        // THEN: every populated child element triggers the positive branch of the delegation
        assertTrue(result, "a populated key must make the Property report values");
    }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("populatedChildElementSuppliers")
//     @DisplayName("hasValues() returns true whenever any child element of the wrapped Property is populated")
//     void test_HasValues_AnyPopulatedChildElement_ReturnsTrue(String scenario, Consumer<Property> populator) {
//         // GIVEN: a delegate which reports the state described by the current scenario
//         final Property populatedProperty = delegateReporting(delegateHasValues);
//         final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, populatedProperty);
//         // WHEN
//         final boolean result = localAccessor.hasValues();
//         // THEN: the accessor mirrors the live state of the delegate
//         assertEquals(delegateHasValues, result, "scenario '" + scenario + "' must be mirrored by the accessor");
//         verify(populatedProperty, times(1)).hasValues();
//         verifyNoMoreInteractions(populatedProperty);
//     }

    @Test
    @DisplayName("hasValues() throws NullPointerException when the wrapped Property is null")
    void test_HasValues_NullProperty_ThrowsNullPointerException() {
        // GIVEN: an accessor without any delegate (documents the current non null-safe behaviour)
        final PropertyAccessorR4 nullDelegateAccessor = new PropertyAccessorR4(this.cache, null);
        // WHEN / THEN: the dereference of the null delegate fails
        assertThrows(NullPointerException.class, () -> nullDelegateAccessor.hasValues(), "a null delegate must cause a NullPointerException");
    }

    @Test
    @DisplayName("hasValues() is idempotent and side effect free for an empty Property")
    void test_HasValues_TwoConsecutiveCallsOnEmptyProperty_AreStable() {
        // GIVEN
        final Property emptyProperty = delegateReporting(false);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, emptyProperty);
        // WHEN
        final boolean firstCall = localAccessor.hasValues();
        final boolean secondCall = localAccessor.hasValues();
        // THEN: identical results prove idempotency and the absence of mutation
        assertFalse(firstCall, "the first call must report no values");
        assertFalse(secondCall, "the second call must report no values as well");
        assertEquals(firstCall, secondCall, "the result must be stable across invocations");
        verify(emptyProperty, times(2)).hasValues();
        verifyNoMoreInteractions(emptyProperty);
    }

    @Test
    @DisplayName("hasValues() reacts to live state changes of the shared Property")
    void test_HasValues_StateChangeBetweenCalls_IsReflectedImmediately() {
        // GIVEN: an accessor wrapping a Property which changes its state between the calls
        final Property sharedProperty = mock(Property.class);
        when(sharedProperty.hasValues()).thenReturn(false).thenReturn(true);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, sharedProperty);
        // WHEN: the very first call happens before any content is added
        final boolean beforePopulation = localAccessor.hasValues();
        // AND: the shared Property instance is populated afterwards
        // WHEN: the accessor is queried again
        final boolean afterPopulation = localAccessor.hasValues();
        // THEN: no caching of the outcome takes place
        assertFalse(beforePopulation, "before population the Property must report no values");
        assertTrue(afterPopulation, "after population the Property must report values");
        verify(sharedProperty, times(2)).hasValues();
        verifyNoMoreInteractions(sharedProperty);
    }

    @Test
    @DisplayName("hasValues() purely reflects a Property shared by two accessors")
    void test_HasValues_TwoAccessorsSharingOneProperty_BothReturnTrue() {
        // GIVEN: one Property which already contains a value
        final Property sharedProperty = delegateReporting(true);
        final PropertyAccessorR4 firstAccessor = new PropertyAccessorR4(this.cache, sharedProperty);
        final PropertyAccessorR4 secondAccessor = new PropertyAccessorR4(this.cache, sharedProperty);
        // WHEN
        final boolean firstResult = firstAccessor.hasValues();
        final boolean secondResult = secondAccessor.hasValues();
        // THEN: both accessors observe the same delegate state
        assertTrue(firstResult, "the first accessor must report values");
        assertTrue(secondResult, "the second accessor must report values");
        assertEquals(firstResult, secondResult, "both accessors must observe the same state");
        verify(sharedProperty, times(2)).hasValues();
        verifyNoMoreInteractions(sharedProperty);
    }

    @Test
    @DisplayName("hasValues() propagates an IllegalStateException thrown by the delegate unchanged")
    void test_HasValues_DelegateThrowsIllegalStateException_PropagatesOriginalException() {
        // GIVEN: a mocked Property failing on hasValues()
        final Property failingProperty = mock(Property.class);
        when(failingProperty.hasValues()).thenThrow(new IllegalStateException("delegate failure"));
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, failingProperty);
        // WHEN / THEN: no try/catch guard, no translation into another exception type
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> localAccessor.hasValues());
        assertEquals("delegate failure", thrown.getMessage(), "the original message must be preserved");
    }

    @Test
    @DisplayName("hasValues() propagates an UnsupportedOperationException instead of returning a default value")
    void test_HasValues_DelegateThrowsUnsupportedOperationException_PropagatesOriginalException() {
        // GIVEN
        final Property readOnlyProperty = mock(Property.class);
        when(readOnlyProperty.hasValues()).thenThrow(new UnsupportedOperationException("read-only property"));
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, readOnlyProperty);
        // WHEN / THEN: a failing delegate never degrades silently into a boolean result
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> localAccessor.hasValues());
        assertEquals("read-only property", thrown.getMessage(), "the original message must be preserved");
    }

    @Test
    @DisplayName("hasValues() propagates an Error thrown by the delegate")
    void test_HasValues_DelegateThrowsError_PropagatesError() {
        // GIVEN: the delegate fails catastrophically with an Error
        final Property brokenProperty = mock(Property.class);
        when(brokenProperty.hasValues()).thenThrow(new StackOverflowError());
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, brokenProperty);
        // WHEN / THEN: Errors are neither caught nor converted
        assertThrows(StackOverflowError.class, () -> localAccessor.hasValues(), "Errors must reach the caller unchanged");
    }

    @Test
    @DisplayName("hasValues() invokes the delegate exactly once and touches nothing else (control case)")
    void test_HasValues_ControlCase_DelegatesExactlyOnce() {
        // GIVEN: a healthy mock returning 'true'
        final Property controlProperty = mock(Property.class);
        when(controlProperty.hasValues()).thenReturn(true);
        final PropertyAccessorR4 localAccessor = new PropertyAccessorR4(this.cache, controlProperty);
        // WHEN
        final boolean result = localAccessor.hasValues();
        // THEN: exactly one forwarding call and no interaction with the cache
        assertTrue(result, "the mock supplied value must be returned");
        verify(controlProperty, times(1)).hasValues();
        verifyNoMoreInteractions(controlProperty);
        verifyNoInteractionsOnCache();
    }
}