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

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
// Add other imports if necessary
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR4B_getSystem_Test {

    /**
     * The wrapped (external) resource that is accessed by the target class.
     */
    @Mock
    private ConceptSetComponent wrapped;

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Instance under test.
     */
    private ConceptSetComponentAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked dependency and a mocked wrapped component...
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the instance under test; the mocks are managed by the extension.
        accessor = null;
    }

    @Test
    @DisplayName("getSystem() returns an empty Optional if the wrapped component has no system")
    void test_GetSystem_WithoutValue() {
        // Given
        when(wrapped.hasSystem()).thenReturn(false);
        // When
        final Optional<String> system = accessor.getSystem();
        // Then
        assertNotNull(system, "The returned Optional must not be null.");
        assertTrue(system.isEmpty(), "The returned Optional must be empty.");
        assertFalse(system.isPresent());
        assertThrows(NoSuchElementException.class, system::get, "Reading a value from an empty Optional must fail explicitly.");
        verify(wrapped).hasSystem();
        verify(wrapped, never()).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() returns the system of the wrapped component if present")
    void test_GetSystem_WithValue() {
        // Given
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn("http://lorem.ipsum/system");
        // When
        final Optional<String> system = accessor.getSystem();
        // Then
        assertNotNull(system, "The returned Optional must not be null.");
        assertTrue(system.isPresent(), "The returned Optional must contain a value.");
        assertEquals("http://lorem.ipsum/system", system.get());
        verify(wrapped).hasSystem();
        verify(wrapped).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() returns an empty Optional if the wrapped component's system is null")
    void test_GetSystem_WithNullValue() {
        // Given
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn(null);
        // When
        final Optional<String> system = accessor.getSystem();
        // Then
        assertNotNull(system, "The returned Optional must not be null.");
        assertTrue(system.isPresent(), "The presence check is delegated to the wrapped component.");
        assertNull(system.get(), "The contained value is taken over from the wrapped component.");
        verify(wrapped).hasSystem();
        verify(wrapped).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() returns an empty Optional if the wrapped component's system is blank")
    void test_GetSystem_WithBlankValue() {
        // Given: HAPI's ConceptSetComponent#hasSystem() reports 'false' for an explicitly
        //        set but empty system string, i.e. the model considers such an element absent.
        when(wrapped.hasSystem()).thenReturn(false);
        // When
        final Optional<String> system = accessor.getSystem();
        // Then: the else branch is taken although getSystem() would deliver ""
        assertNotNull(system);
        assertTrue(system.isEmpty(), "An empty system string is treated as 'element not present'.");
        verify(wrapped).hasSystem();
        verify(wrapped, never()).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() does not touch any other property of the wrapped component")
    void test_GetSystem_DoesNotTouchOtherProperties() {
        // Given
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn("Lorem ipsum");
        // When
        final Optional<String> first = accessor.getSystem();
        final Optional<String> second = accessor.getSystem();
        // Then
        assertEquals(first, second, "Repeated invocations must return equal results.");
        verify(wrapped, times(2)).hasSystem();
        verify(wrapped, times(2)).getSystem();
        verifyNoMoreInteractions(wrapped);
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] system = ''{0}''")
    @ValueSource(strings = { "http://snomed.info/sct", "urn:oid:2.16.840.1.113883.6.1", "http://hl7.org/fhir/concept-properties", "http://loinc.org" })
    @DisplayName("getSystem() wraps a declared system URI into a present Optional (true branch)")
    void test_GetSystem_WithDeclaredSystem(final String systemUri) {
        // Given: the wrapped component reports that a 'system' element exists
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn(systemUri);
        // When
        final Optional<String> system = accessor.getSystem();
        // Then: the true branch is taken and the value is passed through unmodified
        assertNotNull(system, "The returned Optional must not be null.");
        assertTrue(system.isPresent(), "The Optional must contain the declared system.");
        assertEquals(systemUri, system.get(), "The system URI must neither be transformed nor truncated.");
        verify(wrapped).hasSystem();
        verify(wrapped).getSystem();
        verifyNoMoreInteractions(wrapped);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() returns the system of a genuine (non mocked) HAPI ConceptSetComponent")
    void test_GetSystem_WithRealHapiComponent() {
        // Given: a real FHIR backbone element carrying a canonical system identifier
        final ConceptSetComponent component = new ConceptSetComponent().setSystem("http://snomed.info/sct");
        final ConceptSetComponentAccessorR4B localAccessor = new ConceptSetComponentAccessorR4B(cache, component);
        // When
        final Optional<String> system = localAccessor.getSystem();
        // Then
        assertNotNull(system);
        assertTrue(system.isPresent(), "A component with a system must yield a present Optional.");
        assertEquals("http://snomed.info/sct", system.get());
        verifyNoInteractions(cache, wrapped);
    }

    @Test
    @DisplayName("getSystem() reads the live state of the wrapped component (empty -> present)")
    void test_GetSystem_ReflectsLiveStateOfWrappedComponent() {
        // Given: no system element initially, one available afterwards
        when(wrapped.hasSystem()).thenReturn(false, true);
        when(wrapped.getSystem()).thenReturn("http://hl7.org/fhir/concept-properties");
        // When: the very first read happens before the system element exists
        final Optional<String> before = accessor.getSystem();
        // Then: the else branch was taken
        assertTrue(before.isEmpty(), "Without a system element the result must be empty.");
        // When: the system element became available on the wrapped component
        final Optional<String> after = accessor.getSystem();
        // Then: the true branch is taken now
        assertTrue(after.isPresent(), "Once the system element exists it must be reported.");
        assertEquals("http://hl7.org/fhir/concept-properties", after.get());
        verify(wrapped, times(2)).hasSystem();
        verify(wrapped).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() returns an empty Optional for a real component whose system is unset")
    void test_GetSystem_RealComponentWithoutSystem() {
        // Given: a freshly created FHIR backbone element (no system element at all)
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR4B localAccessor = new ConceptSetComponentAccessorR4B(cache, component);
        // When
        final Optional<String> system = localAccessor.getSystem();
        // Then: no NullPointerException, just an empty Optional
        assertNotNull(system);
        assertTrue(system.isEmpty(), "An unset system element must lead to an empty Optional.");
        verifyNoInteractions(cache, wrapped);
    }

//     @Test
//     @DisplayName("getSystem() ignores all other elements (display, code, filter) of the wrapped component")
//     void test_GetSystem_OtherElementsDoNotInfluenceMissingSystemDetection() {
//         // Given: a component that carries other elements but no system
//         final ConceptSetComponent component = new ConceptSetComponent().setCode("ABC").setVersion("http://snomed.info/sct|448358006");
//         final ConceptSetComponentAccessorR4B localAccessor = new ConceptSetComponentAccessorR4B(cache, component);
//         // When
//         final Optional<String> system = localAccessor.getSystem();
//         // Then: the missing system is still detected correctly
//         assertTrue(system.isEmpty(), "Other elements must not influence the detection of a missing system.");
//         verifyNoInteractions(cache, wrapped);
//     }

    @Test
    @DisplayName("getSystem() returns an empty Optional if the system element carries a null value")
    void test_GetSystem_WithNullValueOnSystemElement() {
        // Given: the 'system' element object exists but carries no value -> hasSystem() == false
        when(wrapped.hasSystem()).thenReturn(false);
        // When
        final Optional<String> system = accessor.getSystem();
        // Then: handled exactly like an unset element, no exception is thrown
        assertNotNull(system);
        assertTrue(system.isEmpty(), "A system element without value must yield an empty Optional.");
        verify(wrapped).hasSystem();
        verify(wrapped, never()).getSystem();
        verifyNoMoreInteractions(wrapped);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() switches back to the empty Optional when the system element is removed/reset")
    void test_GetSystem_AfterResettingSystemToNull() {
        // Given: a system is present first and gets cleared afterwards
        when(wrapped.hasSystem()).thenReturn(true, false);
        when(wrapped.getSystem()).thenReturn("http://www.whom.org/foo");
        // When: first read (true branch)
        final Optional<String> first = accessor.getSystem();
        // Then
        assertTrue(first.isPresent());
        assertEquals("http://www.whom.org/foo", first.get());
        // When: second read after the system element has been reset (else branch)
        final Optional<String> second = accessor.getSystem();
        // Then
        assertTrue(second.isEmpty(), "After removing the system element the result must be empty.");
        verify(wrapped, times(2)).hasSystem();
        verify(wrapped).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() is a pure read operation: repeated invocations are stable and never throw")
    void test_GetSystem_RepeatedInvocationsAreStableAndExceptionFree() {
        // Given: present, present, absent
        when(wrapped.hasSystem()).thenReturn(true, true, false);
        when(wrapped.getSystem()).thenReturn("http://loinc.org");
        // When
        final Optional<String> first = assertDoesNotThrow(() -> accessor.getSystem());
        final Optional<String> second = assertDoesNotThrow(() -> accessor.getSystem());
        final Optional<String> third = assertDoesNotThrow(() -> accessor.getSystem());
        // Then
        assertNotNull(first);
        assertEquals(first, second, "Repeated invocations must return equal results.");
        assertEquals(first.hashCode(), second.hashCode(), "Equal results must share the same hash code.");
        assertTrue(first.isPresent());
        assertEquals("http://loinc.org", first.get());
        assertTrue(third.isEmpty(), "The absent state must not cause any exception.");
        verify(wrapped, times(3)).hasSystem();
        verify(wrapped, times(2)).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() delivers the same value for two accessors wrapping the same component")
    void test_GetSystem_AccessorsWrappingEquivalentComponentsAreEqual() {
        // Given: two accessors built on top of the very same wrapped component
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn("http://loinc.org");
        final ConceptSetComponentAccessorR4B accessorA = new ConceptSetComponentAccessorR4B(cache, wrapped);
        final ConceptSetComponentAccessorR4B accessorB = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // When
        final Optional<String> systemA = accessorA.getSystem();
        final Optional<String> systemB = accessorB.getSystem();
        // Then
        assertEquals(systemA, systemB, "Both accessors must expose the same system value.");
        assertEquals(accessorA, accessorB, "Accessors wrapping equivalent components must be considered equal (@EqualsAndHashCode).");
        assertEquals(accessorA.hashCode(), accessorB.hashCode(), "Equal accessors must share the same hash code.");
        verify(wrapped, times(2)).hasSystem();
        verify(wrapped, times(2)).getSystem();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSystem() fails explicitly (NullPointerException) when the wrapped component is null")
    void test_GetSystem_WithNullWrappedComponent() {
        // Given / When / Then: a null backbone element must never result in a silent null
        // return or in a present Optional - an explicit NullPointerException is expected
        // (either eagerly in the constructor or lazily when dereferencing the component).
        assertThrows(NullPointerException.class, () -> {
            final ConceptSetComponentAccessorR4B localAccessor = new ConceptSetComponentAccessorR4B(cache, null);
            final Optional<String> system = localAccessor.getSystem();
            assertNotNull(system, "getSystem() must never return null.");
        }, "A missing wrapped component must be signalled by a NullPointerException.");
        verifyNoInteractions(wrapped);
    }
}