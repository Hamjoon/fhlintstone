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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR5_getDescription_Test {

    /**
     * Mock of the accessor cache (accessor factory) needed by the constructor.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R5 resource.
     */
    @Mock
    private CodeSystem codeSystem;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: an accessor wrapping the (mocked) CodeSystem resource
        this.accessor = new CodeSystemAccessorR5(this.cache, this.codeSystem);
        assertNotNull(this.accessor, "The accessor under test must not be null");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.codeSystem = null;
        this.cache = null;
    }

    /**
     * Builds an accessor around a <em>real</em> {@link CodeSystem} instance. The shared
     * cache mock is reused because {@code getDescription()} must never touch the cache.
     */
    private CodeSystemAccessorR5 accessorWrapping(final CodeSystem resource) {
        return new CodeSystemAccessorR5(this.cache, resource);
    }

    /**
     * Simulates a corrupted accessor instance by resetting the private {@code codeSystem}
     * field to {@code null} via reflection (the class under test is in the same package,
     * therefore no production code has to be changed).
     */
    private static void forceCodeSystemFieldToNull(final CodeSystemAccessorR5 target) throws Exception {
        final Field field = CodeSystemAccessorR5.class.getDeclaredField("codeSystem");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * Test data for {@link #testGetDescription_PreservesDescriptionContentUnchanged(String, String)}.
     */
    static Stream<Arguments> presentDescriptionVariants() {
        return Stream.of(// shortest possible non-empty value
        Arguments.of("single character", "x"), // whitespace is NOT considered empty by HAPI FHIR -> must stay untrimmed
        Arguments.of("whitespace only", "   "), // markup, line breaks, umlauts and emoji must survive untouched
        Arguments.of("special characters", "Multi\nline description with <html> tags & umlauts äöü and emoji \uD83D\uDE00"), // large value (~12,000 characters) must be returned completely
        Arguments.of("very long description", String.join("", Collections.nCopies(2000, "abcde "))));
    }

    @Test
    void test_getDescription_WithoutDescription() {
        // GIVEN
        when(this.codeSystem.hasDescription()).thenReturn(false);
        // WHEN
        final Optional<String> description = this.accessor.getDescription();
        // THEN
        assertNotNull(description, "The returned Optional must not be null");
        assertTrue(description.isEmpty(), "The description must be empty");
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_getDescription_WithDescription() {
        // GIVEN
        when(this.codeSystem.hasDescription()).thenReturn(true);
        when(this.codeSystem.getDescription()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> description = this.accessor.getDescription();
        // THEN
        assertNotNull(description, "The returned Optional must not be null");
        assertTrue(description.isPresent(), "The description must be present");
        assertEquals("Lorem ipsum", description.get());
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_getDescription_WithEmptyDescription() {
        // GIVEN
        when(this.codeSystem.hasDescription()).thenReturn(true);
        when(this.codeSystem.getDescription()).thenReturn("");
        // WHEN
        final Optional<String> description = this.accessor.getDescription();
        // THEN
        assertNotNull(description, "The returned Optional must not be null");
        assertTrue(description.isPresent(), "The description must be present");
        assertEquals("", description.get());
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_getDescription_IsIdempotent() {
        // GIVEN
        when(this.codeSystem.hasDescription()).thenReturn(true);
        when(this.codeSystem.getDescription()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> first = this.accessor.getDescription();
        final Optional<String> second = this.accessor.getDescription();
        // THEN
        assertEquals(first, second, "Repeated invocations must return the same result");
        assertEquals(Optional.of("Lorem ipsum"), first);
        verifyNoInteractions(this.cache);
    }

    /**
     * Normal case: a realistically populated CodeSystem carrying a plain text description.
     */
    @Test
    void testGetDescription_WhenPlainTextDescriptionIsSet() {
        // GIVEN
        final CodeSystem resource = new CodeSystem().setUrl("http://terminology.hl7.org/CodeSystem/test").setName("TestCS").setDescription("A simple description");
        // WHEN
        final Optional<String> result = accessorWrapping(resource).getDescription();
        // THEN
        assertNotNull(result, "getDescription() must never return null");
        assertTrue(result.isPresent(), "The description must be reported as present");
        assertEquals("A simple description", result.get());
        verifyNoInteractions(this.cache);
    }

    /**
     * Boundary / special content cases: the raw description string must be handed out
     * byte-for-byte (no trimming, no escaping, no truncation).
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("presentDescriptionVariants")
    void testGetDescription_PreservesDescriptionContentUnchanged(final String scenario, final String description) {
        // GIVEN
        final CodeSystem resource = new CodeSystem().setUrl("http://terminology.hl7.org/CodeSystem/test").setName("TestCS").setDescription(description);
        // WHEN
        final Optional<String> result = assertDoesNotThrow(() -> accessorWrapping(resource).getDescription());
        // THEN
        assertNotNull(result);
        assertTrue(result.isPresent(), scenario + ": a non-empty description must be reported as present");
        assertEquals(description, result.get(), scenario + ": content must be passed through unchanged");
        assertEquals(description.length(), result.get().length(), scenario + ": content must not be truncated");
        verifyNoInteractions(this.cache);
    }

    /**
     * Overwriting behaviour: the accessor reflects the current state of the wrapped
     * resource instead of a cached initial value.
     */
    @Test
    void testGetDescription_ReflectsMostRecentlyAssignedDescription() {
        // GIVEN
        final CodeSystem resource = new CodeSystem();
        resource.setDescription("first");
        // WHEN the description is overwritten
        resource.setDescription("second");
        // THEN
        assertEquals(Optional.of("second"), accessorWrapping(resource).getDescription());
        verifyNoInteractions(this.cache);
    }

    /**
     * Typical absence case: url/name are set but no description was ever assigned.
     */
    @Test
    void testGetDescription_WhenDescriptionWasNeverAssigned() {
        // GIVEN
        final CodeSystem resource = new CodeSystem().setUrl("http://terminology.hl7.org/CodeSystem/test").setName("TestCS");
        // WHEN
        final Optional<String> result = assertDoesNotThrow(() -> accessorWrapping(resource).getDescription());
        // THEN
        assertNotNull(result, "An empty Optional must be returned instead of null");
        assertFalse(result.isPresent(), "No description was set -> Optional must be empty");
        verifyNoInteractions(this.cache);
    }

    /**
     * Explicitly empty string: the accessor's verdict is fully determined by HAPI's
     * {@code hasDescription()}, therefore the "absent" branch is exercised with a mock.
     */
    @Test
    void testGetDescription_WhenEmptyStringIsReportedAsAbsent() {
        // GIVEN: HAPI reports an empty string as "no description"
        when(this.codeSystem.hasDescription()).thenReturn(false);
        // WHEN
        final Optional<String> result = this.accessor.getDescription();
        // THEN
        assertNotNull(result);
        assertFalse(result.isPresent(), "An empty description must be reported as absent");
        verify(this.codeSystem).hasDescription();
        verify(this.codeSystem, never()).getDescription();
        verifyNoInteractions(this.cache);
    }

    /**
     * Real model variant of the empty-string case: whatever HAPI decides, the accessor
     * must mirror that decision consistently (never null, never inconsistent).
     */
    @Test
    void testGetDescription_EmptyStringMirrorsHasDescriptionVerdict() {
        // GIVEN
        final CodeSystem resource = new CodeSystem().setDescription("");
        // WHEN
        final Optional<String> result = assertDoesNotThrow(() -> accessorWrapping(resource).getDescription());
        // THEN
        assertNotNull(result);
        assertEquals(resource.hasDescription(), result.isPresent(), "The accessor must mirror HAPI's hasDescription() verdict");
        if (result.isPresent()) {
            assertEquals("", result.get());
        }
        verifyNoInteractions(this.cache);
    }

    /**
     * Null-value element case: the description element exists but carries no value.
     * Must be handled gracefully as absence (no NullPointerException).
     */
//     @Test
//     void testGetDescription_WhenDescriptionElementCarriesNullValue() {
//         // GIVEN
//         final CodeSystem resource = new CodeSystem();
//         resource.setDescription(new StringType());
//         // WHEN
//         final Optional<String> result = assertDoesNotThrow(() -> accessorWrapping(resource).getDescription());
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.isPresent(), "An element without value must be treated as absence");
//         verifyNoInteractions(this.cache);
//     }

    /**
     * Removal case: clearing a previously set description makes the accessor report
     * absence again.
     */
    @Test
    void testGetDescription_AfterDescriptionWasCleared() {
        // GIVEN
        final CodeSystem resource = new CodeSystem().setDescription("temporary");
        assertEquals(Optional.of("temporary"), accessorWrapping(resource).getDescription());
        // WHEN the description is removed again
        resource.setDescription((String) null);
        // THEN
        final Optional<String> result = assertDoesNotThrow(() -> accessorWrapping(resource).getDescription());
        assertNotNull(result);
        assertFalse(result.isPresent(), "A cleared description must be reported as absent");
        verifyNoInteractions(this.cache);
    }

    /**
     * Robustness case: getDescription() works independently of all other (mandatory)
     * resource fields being unset.
     */
    @Test
    void testGetDescription_WhenOnlyDescriptionIsSet() {
        // GIVEN: url, name, version and status are all missing
        final CodeSystem resource = new CodeSystem().setDescription("only description");
        // WHEN
        final Optional<String> result = assertDoesNotThrow(() -> accessorWrapping(resource).getDescription());
        // THEN
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals("only description", result.get());
        assertNull(resource.getUrl(), "Precondition: no url must be set");
        verifyNoInteractions(this.cache);
    }

    /**
     * Idempotency/statelessness: repeated invocations yield the same result and do not
     * modify the underlying model.
     */
    @Test
    void testGetDescription_IsIdempotentAndLeavesModelUntouched() {
        // GIVEN
        final CodeSystem resource = new CodeSystem().setDescription("stable value");
        final CodeSystemAccessorR5 target = accessorWrapping(resource);
        // WHEN
        final Optional<String> first = target.getDescription();
        final Optional<String> second = target.getDescription();
        // THEN
        assertEquals(first, second, "Repeated invocations must return equal results");
        assertEquals(Optional.of("stable value"), first);
        assertEquals("stable value", resource.getDescription(), "The wrapped model must not be modified");
        verifyNoInteractions(this.cache);
    }

    /**
     * API contract check: the method always returns a non-null {@link Optional} instance,
     * so callers may safely chain {@code orElse(..)}, {@code map(..)} or {@code ifPresent(..)}.
     */
    @Test
    void testGetDescription_AlwaysReturnsNonNullOptional() {
        // GIVEN
        final CodeSystem withDescription = new CodeSystem().setDescription("present");
        final CodeSystem withoutDescription = new CodeSystem();
        // WHEN
        final Optional<String> present = accessorWrapping(withDescription).getDescription();
        final Optional<String> absent = accessorWrapping(withoutDescription).getDescription();
        // THEN
        assertNotNull(present);
        assertNotNull(absent);
        assertInstanceOf(Optional.class, present);
        assertInstanceOf(Optional.class, absent);
        // safe chaining in both states
        assertEquals("present", present.orElse("fallback"));
        assertEquals("fallback", absent.orElse("fallback"));
        assertEquals(Optional.of("PRESENT"), present.map(String::toUpperCase));
        assertEquals(Optional.empty(), absent.map(String::toUpperCase));
        final List<String> consumed = new ArrayList<>();
        present.ifPresent(consumed::add);
        absent.ifPresent(consumed::add);
        assertEquals(Collections.singletonList("present"), consumed);
        verifyNoInteractions(this.cache);
    }

    /**
     * Instance isolation: two accessors wrapping different resources must not share or
     * leak description state.
     */
    @Test
    void testGetDescription_IsIndependentPerAccessorInstance() {
        // GIVEN
        final CodeSystem firstResource = new CodeSystem().setDescription("value A");
        final CodeSystem secondResource = new CodeSystem().setDescription("value B");
        final CodeSystemAccessorR5 firstAccessor = accessorWrapping(firstResource);
        final CodeSystemAccessorR5 secondAccessor = accessorWrapping(secondResource);
        // WHEN
        assertEquals(Optional.of("value A"), firstAccessor.getDescription());
        assertEquals(Optional.of("value B"), secondAccessor.getDescription());
        // ... and a later change of the second resource must not leak into the first accessor
        secondResource.setDescription("value C");
        // THEN
        assertEquals(Optional.of("value A"), firstAccessor.getDescription());
        assertEquals(Optional.of("value C"), secondAccessor.getDescription());
        verifyNoInteractions(this.cache);
    }

    /**
     * Null-reference safety: either the constructor rejects the null argument immediately
     * or the failure surfaces from getDescription() as a plain {@link NullPointerException}.
     * The method must never return {@code null} nor silently fall back to
     * {@code Optional.empty()}.
     */
    @Test
    void testGetDescription_WhenNullCodeSystemIsPassedToConstructor() {
        // GIVEN / WHEN: build an accessor around a null resource reference
        final CodeSystemAccessorR5 brokenAccessor;
        try {
            brokenAccessor = new CodeSystemAccessorR5(this.cache, (CodeSystem) null);
        } catch (final NullPointerException | IllegalArgumentException e) {
            // Accepted alternative: the constructor rejects the null reference right away.
            assertNotNull(e);
            return;
        }
        // THEN: construction was tolerated -> the failure must surface as a plain NPE
        assertThrows(NullPointerException.class, brokenAccessor::getDescription);
    }

    /**
     * Broken-invariant injection: a corrupted accessor (private field forced to null) must
     * fail with a plain {@link NullPointerException} - deterministically, on every call.
     */
    @Test
    void testGetDescription_WhenInternalResourceReferenceIsCorrupted() throws Exception {
        // GIVEN: a properly constructed accessor whose internal reference is destroyed
        final CodeSystemAccessorR5 target = accessorWrapping(new CodeSystem().setUrl("http://terminology.hl7.org/CodeSystem/test").setName("TestCS").setDescription("valid"));
        forceCodeSystemFieldToNull(target);
        // WHEN / THEN: the first invocation fails with a plain NPE (no Optional, no wrapper)
        final NullPointerException firstFailure = assertThrows(NullPointerException.class, target::getDescription);
        assertNotNull(firstFailure);
        // ... and repeated invocations behave identically (failure is neither cached nor masked)
        final NullPointerException secondFailure = assertThrows(NullPointerException.class, target::getDescription);
        assertSame(firstFailure.getClass(), secondFailure.getClass(), "Repeated failures must be of the same exception type");
        verifyNoInteractions(this.cache);
    }
}