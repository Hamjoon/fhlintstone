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

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4B_isList_Test{

    /** Dependency of the class under test: the accessor cache (accessor factory). */
    @Mock
    private IAccessorCache cache;

    /** Wrapped object delegated to by the class under test. */
    @Mock
    private Property property;

    /** The class under test. */
    private PropertyAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing needs to be prepared globally for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a property accessor wrapping the mocked property and using the mocked cache.
        accessor = new PropertyAccessorR4B(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing needs to be released globally for this test class.
    }

    @Test
    void test_IsList_ReturnsTrueWhenWrappedPropertyIsList() {
        // Given
        when(property.isList()).thenReturn(true);

        // When
        final boolean result = accessor.isList();

        // Then
        assertTrue(result, "isList() should return true for a list property");
        verify(property, times(1)).isList();
        verifyNoMoreInteractions(property);
    }

    @Test
    void test_IsList_ReturnsFalseWhenWrappedPropertyIsNotAList() {
        // Given
        when(property.isList()).thenReturn(false);

        // When
        final boolean result = accessor.isList();

        // Then
        assertFalse(result, "isList() should return false for a non-list property");
        verify(property, times(1)).isList();
        verifyNoMoreInteractions(property);
    }

    @Test
    void test_IsList_DelegatesToWrappedProperty() {
        // Given
        when(property.isList()).thenReturn(true);

        // When
        accessor.isList();

        // Then: the result must come from the wrapped property only.
        verify(property).isList();
        verifyZeroInteractionsIgnored(cache);
    }

    @Test
    void test_IsList_IsIdempotent() {
        // Given
        when(property.isList()).thenReturn(true);

        // When / Then
        assertTrue(accessor.isList());
        assertTrue(accessor.isList(), "repeated invocations must yield the same result");
        verify(property, times(2)).isList();
    }

    /** Helper that ignores interactions with the cache (no interaction is expected there). */
    private static void verifyZeroInteractionsIgnored(final Object ignored) {
        verifyNoInteractions(ignored);
    }
}