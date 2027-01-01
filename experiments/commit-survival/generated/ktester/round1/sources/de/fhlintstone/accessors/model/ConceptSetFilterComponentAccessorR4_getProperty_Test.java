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

import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR4_getProperty_Test {

    /**
     * The wrapped (dependent) FHIR model object.
     */
    private ConceptSetFilterComponent wrapped;

    /**
     * The dependency (external resource) needed by the target class.
     */
    private IAccessorCache cache;

    /**
     * The test target.
     */
    private ConceptSetFilterComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: build the dependencies and the target under test
        wrapped = mock(ConceptSetFilterComponent.class);
        cache = mock(IAccessorCache.class);
        accessor = new ConceptSetFilterComponentAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks between tests
        accessor = null;
        cache = null;
        wrapped = null;
    }

    /**
     * Values that the wrapped element may report as "present".
     * The accessor must forward them byte-for-byte (no validation, no trimming).
     */
    static Stream<Arguments> presentPropertyValues() {
        return Stream.of(Arguments.of("URI-like version identifier", "urn:oid:1.2.276.0.76#system-version"), Arguments.of("short plain (non URI-like) token", "code"), Arguments.of("whitespace only value", " "));
    }

    /**
     * Scenarios in which {@code hasProperty()} ultimately reports {@code false}.
     *
     * @param previousValue    value the element holds before it is cleared (ignored if {@code false})
     * @param removedAfterwards whether a previously present property is cleared right before the call
     */
    static Stream<Arguments> absentPropertyScenarios() {
        return Stream.of(Arguments.of("freshly created component (only op/value set, no '_property')", null, false), Arguments.of("property removed through clearProperty()", "temp-value", true), Arguments.of("property removed through setProperty(null)", "temp-value", true));
    }

    /**
     * Boundary values that must survive the accessor untouched (or be reported as absent,
     * whenever the HAPI model itself considers the primitive as "not present").
     */
    static Stream<Arguments> unusualPropertyValues() {
        // Build a value of exactly 5000 characters without relying on String#repeat
        final StringBuilder builder = new StringBuilder();
        while (builder.length() < 5000) {
            builder.append("urn:oid:1.2.276.0.76#token");
        }
        final String longValue = builder.substring(0, 5000);
        return Stream.of(Arguments.of("zero-length value is reported as absent by HAPI", "", false), Arguments.of("very long value (5000 characters)", longValue, true), Arguments.of("umlauts, CJK characters, combining marks and emoji", "Gr\u00fcne \u4e2d\u6587 \uD83C\uDF0D e\u0301", true), Arguments.of("embedded control characters (\\n, \\r, \\t)", "line1\nline2\r\n\tindented", true), Arguments.of("value padded with spaces on both sides", "   urn:oid:1.2.276.0.76#v1   ", true), Arguments.of("literal text 'null'", "null", true));
    }

    /**
     * Creates an accessor instance WITHOUT executing any constructor, so that the final field
     * {@code filter} stays {@code null}. Falls back to a normally constructed instance whose
     * delegate reference is afterwards reset to null (identical observable end state) for JDKs
     * in which {@code sun.misc.Unsafe} is not reachable.
     */
    private static ConceptSetFilterComponentAccessorR4 allocateWithoutConstructor() throws Exception {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (ConceptSetFilterComponentAccessorR4) allocateInstance.invoke(unsafe, ConceptSetFilterComponentAccessorR4.class);
        } catch (Exception | LinkageError fallbackNeeded) {
            final ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(mock(IAccessorCache.class), mock(ConceptSetFilterComponent.class));
            writeFilterField(accessor, null);
            return accessor;
        }
    }

    /**
     * Reads the private final delegate reference of the given accessor.
     */
    private static Object readFilterField(Object target) throws Exception {
        return filterField(target.getClass()).get(target);
    }

    /**
     * Writes (here: resets) the private final delegate reference of the given accessor.
     */
    private static void writeFilterField(Object target, Object value) throws Exception {
        final Field field = filterField(target.getClass());
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Locates the {@code filter} field somewhere in the accessor's class hierarchy.
     */
    private static Field filterField(Class<?> type) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                final Field field = current.getDeclaredField("filter");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException notHere) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No field 'filter' found in the accessor hierarchy");
    }

    /**
     * Checks whether the given throwable was raised inside {@code ConceptSetFilterComponentAccessorR4.getProperty()}.
     */
    private static boolean hasFrameInFocalMethod(Throwable throwable) {
        return Arrays.stream(throwable.getStackTrace()).anyMatch(frame -> ConceptSetFilterComponentAccessorR4.class.getName().equals(frame.getClassName()) && "getProperty".equals(frame.getMethodName()));
    }

    @Test
    void test_GetProperty_WithoutValue() {
        // GIVEN
        when(wrapped.hasProperty()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getProperty();
        // THEN
        assertThat(result).isEmpty();
        verify(wrapped).hasProperty();
        verify(wrapped, never()).getProperty();
    }

    @Test
    void test_GetProperty_WithValue() {
        // GIVEN
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> result = accessor.getProperty();
        // THEN
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Lorem ipsum");
        verify(wrapped).hasProperty();
        verify(wrapped).getProperty();
    }

    @Test
    void test_GetProperty_WithEmptyString() {
        // GIVEN
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn("");
        // WHEN
        final Optional<String> result = accessor.getProperty();
        // THEN
        assertThat(result).contains("");
    }

    @Test
    void test_GetProperty_IsIdempotent() {
        // GIVEN
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn("dolor");
        // WHEN
        final Optional<String> first = accessor.getProperty();
        final Optional<String> second = accessor.getProperty();
        // THEN
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("dolor");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("presentPropertyValues")
    @DisplayName("getProperty(): property is present on the underlying ConceptSetFilterComponent")
    void test_GetProperty_PropertyIsPresent(String description, String propertyValue) {
        // GIVEN the wrapped FHIR element reports that '_property' exists
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn(propertyValue);
        // WHEN
        final Optional<String> result = accessor.getProperty();
        // THEN the 'then' branch is taken and the raw value is wrapped in Optional.of(...)
        assertNotNull(result, "getProperty() must never return null");
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(propertyValue);
        // THEN the delegation happened exactly once
        verify(wrapped).hasProperty();
        verify(wrapped).getProperty();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentPropertyScenarios")
    @DisplayName("getProperty(): property is absent on the underlying ConceptSetFilterComponent")
    void test_GetProperty_PropertyIsAbsent(String description, String previousValue, boolean removedAfterwards) {
        // GIVEN
        if (removedAfterwards) {
            // The element starts out with a property which is cleared afterwards
            // (simulates clearProperty() resp. setProperty(null) on the live HAPI model).
            when(wrapped.hasProperty()).thenReturn(true, false);
            when(wrapped.getProperty()).thenReturn(previousValue);
            // sanity pre-condition: while the value exists it is reported
            assertThat(accessor.getProperty()).contains(previousValue);
        } else {
            when(wrapped.hasProperty()).thenReturn(false);
        }
        // WHEN
        final Optional<String> result = accessor.getProperty();
        // THEN the 'else' branch yields a non-null, empty Optional (no NoSuchElementException, no null)
        assertNotNull(result, "getProperty() must never return null");
        assertFalse(result.isPresent(), "Optional must not be present");
        assertThat(result).isEmpty();
        if (!removedAfterwards) {
            // THEN the raw value is never even requested
            verify(wrapped, never()).getProperty();
        }
    }

    @Test
    @DisplayName("getProperty(): repeatability, immutability and live delegation to the wrapped model")
    void test_GetProperty_IsRepeatableAndDelegatesToLiveModel() {
        // === Case 1: 'then' branch - repeated calls are identical and side effect free ===
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn("abc");
        final Optional<String> first = accessor.getProperty();
        final Optional<String> second = accessor.getProperty();
        assertThat(first).contains("abc");
        assertThat(first).isEqualTo(second);
        verify(wrapped, times(2)).hasProperty();
        verify(wrapped, times(2)).getProperty();
        // === Case 2: 'else' branch - repeated calls consistently stay empty ===
        wrapped = mock(ConceptSetFilterComponent.class);
        accessor = new ConceptSetFilterComponentAccessorR4(cache, wrapped);
        when(wrapped.hasProperty()).thenReturn(false);
        assertDoesNotThrow(() -> {
            assertThat(accessor.getProperty()).isEmpty();
            assertThat(accessor.getProperty()).isEmpty();
        });
        verify(wrapped, times(2)).hasProperty();
        verify(wrapped, never()).getProperty();
        // === Case 3: completely uninitialized FHIR element (no op, no value, no property) ===
        wrapped = mock(ConceptSetFilterComponent.class);
        accessor = new ConceptSetFilterComponentAccessorR4(cache, wrapped);
        when(wrapped.hasProperty()).thenReturn(false);
        final Optional<String> uninitialized = assertDoesNotThrow(accessor::getProperty);
        assertNotNull(uninitialized);
        assertThat(uninitialized).isEmpty();
        // === Case 4: live delegation - the accessor mirrors the CURRENT model state ===
        wrapped = mock(ConceptSetFilterComponent.class);
        accessor = new ConceptSetFilterComponentAccessorR4(cache, wrapped);
        when(wrapped.hasProperty()).thenReturn(true, true, false);
        when(wrapped.getProperty()).thenReturn("first", "second");
        assertThat(accessor.getProperty()).contains("first");
        assertThat(accessor.getProperty()).contains("second");
        assertThat(accessor.getProperty()).isEmpty();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unusualPropertyValues")
    @DisplayName("getProperty(): pass-through fidelity of unusual property values")
    void test_GetProperty_PreservesUnusualValuesVerbatim(String description, String value, boolean present) {
        // GIVEN
        if (present) {
            when(wrapped.hasProperty()).thenReturn(true);
            when(wrapped.getProperty()).thenReturn(value);
        } else {
            // HAPI models a zero-length primitive as "not present" -> hasProperty() == false
            when(wrapped.hasProperty()).thenReturn(false);
        }
        // WHEN
        final Optional<String> result = accessor.getProperty();
        // THEN
        assertNotNull(result, "getProperty() must never return null");
        if (present) {
            assertThat(result).isPresent();
            // no escaping / normalization
            assertThat(result.get()).isEqualTo(value);
            // no truncation
            assertThat(result.get()).hasSize(value.length());
        } else {
            assertThat(result).isEmpty();
            assertFalse(result.isPresent());
        }
    }

    @Test
    @DisplayName("getProperty(): a null delegate reference passed to the constructor fails fast")
    void test_GetProperty_NullWrappedComponentFailsFast() {
        // GIVEN an accessor built with a null delegate reference.
        // NOTE: the failure may happen eagerly in the constructor (Objects.requireNonNull /
        //       IllegalArgumentException) or lazily on the first getProperty() call while
        //       evaluating 'this.filter.hasProperty()' - both are acceptable fail-fast contracts.
        // WHEN
        final Throwable thrown = assertThrows(Throwable.class, () -> {
            final ConceptSetFilterComponentAccessorR4 broken = new ConceptSetFilterComponentAccessorR4(cache, null);
            broken.getProperty();
        });
        // THEN a fail-fast runtime exception is raised - never null and never Optional.empty()
        assertTrue(thrown instanceof NullPointerException || thrown instanceof IllegalArgumentException, "Expected NullPointerException (or IllegalArgumentException) but was: " + thrown);
    }

    @Test
    @DisplayName("getProperty(): instance created without running the constructor throws NPE in the focal frame")
    void test_GetProperty_InstanceCreatedWithoutConstructorThrowsNpe() throws Exception {
        // GIVEN an accessor whose final 'filter' reference was never initialised
        // (serialization frameworks / cloning utilities bypass constructors)
        final ConceptSetFilterComponentAccessorR4 broken = allocateWithoutConstructor();
        assertNull(readFilterField(broken), "Pre-condition: the delegate reference must be null");
        // WHEN
        final NullPointerException npe = assertThrows(NullPointerException.class, broken::getProperty);
        // THEN the failure is deterministic and traceable to the focal method itself
        assertNotNull(npe);
        assertTrue(hasFrameInFocalMethod(npe), "Stack trace must contain ConceptSetFilterComponentAccessorR4.getProperty but was: " + Arrays.toString(npe.getStackTrace()));
    }

    @Test
    @DisplayName("getProperty(): no memoisation - resetting the delegate to null keeps failing")
    void test_GetProperty_DoesNotMemoiseResultWhenDelegateBecomesNull() throws Exception {
        // GIVEN a healthy accessor which successfully resolved a property once
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn("initial");
        assertThat(accessor.getProperty()).contains("initial");
        // WHEN the private final delegate reference is reflectively reset to null
        writeFilterField(accessor, null);
        // THEN every subsequent invocation fails again (stable, repeatable failure) ...
        for (int i = 0; i < 3; i++) {
            assertThrows(NullPointerException.class, accessor::getProperty);
        }
        // ... and the previously computed Optional is NOT cached/replayed
        verify(wrapped, times(1)).getProperty();
    }
}
