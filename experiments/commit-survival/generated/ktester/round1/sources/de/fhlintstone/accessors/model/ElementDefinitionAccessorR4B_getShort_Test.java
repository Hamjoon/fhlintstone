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
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getShort_Test {

    private static final String LOREM_IPSUM = "Lorem ipsum";

    private ElementDefinition wrapped;

    private IAccessorCache cache;

    private ElementDefinitionAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped ElementDefinition and an accessor cache
        wrapped = mock(ElementDefinition.class);
        cache = mock(IAccessorCache.class);
        accessor = new ElementDefinitionAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        cache = null;
        wrapped = null;
    }

    @Test
    void test_GetShort_WithoutValue() {
        // given
        when(wrapped.hasShort()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getShort();
        // then
        assertThat(result).isEmpty();
        verify(wrapped).hasShort();
        verify(wrapped, never()).getShort();
    }

    @Test
    void test_GetShort_WithValue() {
        // given
        when(wrapped.hasShort()).thenReturn(true);
        when(wrapped.getShort()).thenReturn(LOREM_IPSUM);
        // when
        final Optional<String> result = accessor.getShort();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(LOREM_IPSUM);
        assertThat(accessor.getShort()).contains(LOREM_IPSUM);
        verify(wrapped, atLeastOnce()).hasShort();
        verify(wrapped, atLeastOnce()).getShort();
    }

    @Test
    void test_GetShort_WithEmptyStringValue() {
        // given
        when(wrapped.hasShort()).thenReturn(true);
        when(wrapped.getShort()).thenReturn("");
        // when
        final Optional<String> result = accessor.getShort();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    @Test
    void test_GetShort_IsIdempotent() {
        // given
        when(wrapped.hasShort()).thenReturn(true);
        when(wrapped.getShort()).thenReturn(LOREM_IPSUM);
        // when
        final Optional<String> first = accessor.getShort();
        final Optional<String> second = accessor.getShort();
        // then
        assertThat(first).contains(LOREM_IPSUM);
        assertThat(second).contains(LOREM_IPSUM);
        assertThat(first).isEqualTo(second);
    }

    @Test
    void test_GetShort_DoesNotUseCache() {
        // given
        when(wrapped.hasShort()).thenReturn(true);
        when(wrapped.getShort()).thenReturn(LOREM_IPSUM);
        // when
        accessor.getShort();
        // then
        verifyNoInteractions(cache);
    }

    /**
     * Test case group: <em>getShort() returns a present Optional when the wrapped
     * {@link ElementDefinition} contains a 'short' value.</em>
     *
     * <p>All sub-cases are exercised against <strong>real</strong> HAPI FHIR R4B
     * {@link ElementDefinition} instances (instead of mocks) in order to validate the
     * interaction with the actual {@code hasShort()} / {@code getShort()} semantics:</p>
     * <ol>
     *   <li><b>Happy path:</b> a populated 'short' element must be wrapped into a present
     *       {@link Optional} whose value equals the raw string.</li>
     *   <li><b>Boundary value:</b> HAPI's {@code hasShort()} only performs a null-check, therefore
     *       an explicitly set empty string must still yield a <em>present</em> Optional.</li>
     *   <li><b>Content integrity:</b> unicode characters, XML-ish characters and whitespace must be
     *       returned verbatim (no trimming, escaping or re-encoding).</li>
     * </ol>
     */
    @Test
    void testGetShortReturnsPresentOptionalWhenShortIsSet() {
        // ------------------------------------------------------------------
        // Case 1 - Happy path: 'short' is set on a fully initialised ElementDefinition
        // ------------------------------------------------------------------
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        elementDefinition.setShort("name of a patient");
        final ElementDefinitionAccessorR4B accessorUnderTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = accessorUnderTest.getShort();
        // then
        assertDoesNotThrow(() -> accessorUnderTest.getShort());
        assertNotNull(result, "getShort() must never return a null Optional");
        assertTrue(result.isPresent(), "A set 'short' element must produce a present Optional");
        assertEquals("name of a patient", result.get());
        assertThat(result).contains("name of a patient");
        // the accessor must not rely on the cache for this simple delegation
        verifyNoInteractions(cache);
        // ------------------------------------------------------------------
        // Case 2 - Boundary value: explicitly set empty string stays 'present'
        //          (HAPI's hasShort() == (short != null))
        // ------------------------------------------------------------------
        // given
        final ElementDefinition emptyShortDefinition = new ElementDefinition();
        emptyShortDefinition.setShort("");
        final ElementDefinitionAccessorR4B emptyShortAccessor = new ElementDefinitionAccessorR4B(cache, emptyShortDefinition);
        // when
        final Optional<String> emptyResult = emptyShortAccessor.getShort();
        // then
        assertDoesNotThrow(emptyShortAccessor::getShort);
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isPresent(), "An empty (but non-null) 'short' value must still be reported as present");
        assertEquals("", emptyResult.get());
        assertThat(emptyResult).contains("");
        // Optional itself is not empty
        assertThat(emptyResult).isNotEmpty();
        // ------------------------------------------------------------------
        // Case 3 - Content integrity: unicode, XML-ish chars & whitespace kept verbatim
        // ------------------------------------------------------------------
        // given
        final String specialShort = "a very long short text containing unicode ü, ß and <xml>&chars";
        final ElementDefinition specialDefinition = new ElementDefinition();
        specialDefinition.setShort(specialShort);
        final ElementDefinitionAccessorR4B specialAccessor = new ElementDefinitionAccessorR4B(cache, specialDefinition);
        // when
        final Optional<String> specialResult = specialAccessor.getShort();
        // then
        assertDoesNotThrow(specialAccessor::getShort);
        assertTrue(specialResult.isPresent());
        assertEquals(specialShort, specialResult.get(), "The raw 'short' value must be returned without trimming, escaping or encoding");
        assertThat(specialResult.get()).isEqualTo(specialShort).contains("ü").contains("ß").contains("<xml>").contains("&");
    }

    /**
     * Supplementary check with a real (unmocked) {@link ElementDefinition}: if no 'short'
     * element was ever assigned, {@code getShort()} must degrade gracefully to an empty
     * {@link Optional} instead of throwing or returning {@code null}.
     */
    @Test
    void test_GetShort_WithRealElementDefinitionWithoutShort() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        final ElementDefinitionAccessorR4B realAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = realAccessor.getShort();
        // then
        assertDoesNotThrow(realAccessor::getShort);
        assertNotNull(result);
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }
}
