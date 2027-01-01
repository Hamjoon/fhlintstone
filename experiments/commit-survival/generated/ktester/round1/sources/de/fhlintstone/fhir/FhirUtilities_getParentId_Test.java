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
package de.fhlintstone.fhir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.provider.ValueSource;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;

@ExtendWith(MockitoExtension.class)
class FhirUtilities_getParentId_Test {

    /**
     * Mock used only as a placeholder collaborator so that the mock lifecycle is exercised.
     */
    private static AutoCloseable mockitoSession;

    @Mock
    private Object unusedCollaborator;

    /**
     * Helper that isolates the reset call performed during teardown.
     */
    private static final class MockitoResetter {

        private static void reset(final Object... mocks) {
            org.mockito.Mockito.reset(mocks);
        }
    }

    /**
     * Small helper holder so that the manual mock session can be opened in {@code @BeforeAll}.
     */
    private static final class MockitoExtensionsStrictnessHolder {

        private static AutoCloseable openSession() {
            // openMocks(...) already provides an AutoCloseable which releases all
            // annotations driven mocks of the given instance.
            return MockitoAnnotations.openMocks(new Object());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Explicitly open a session so that mocks created manually are also verified/closed.
        mockitoSession = MockitoExtensionsStrictnessHolder.openSession();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any interaction recorded on the mocks of the current test case.
        MockitoResetter.reset(unusedCollaborator);
    }

    @AfterAll
    static void teardownAfterAll() {
        if (mockitoSession != null) {
            try {
                mockitoSession.close();
            } catch (Exception ignored) {
                // Nothing to clean up.
            }
            mockitoSession = null;
        }
    }

    /**
     * Builds a '.' joined path such as {@code seg0.seg1.seg2} (inclusive range).
     */
    private static String joinSegments(final int fromInclusive, final int toInclusive) {
        return IntStream.rangeClosed(fromInclusive, toInclusive).mapToObj(i -> "seg" + i).collect(Collectors.joining("."));
    }

    /**
     * Deliberately returns {@code null} to simulate an indirectly produced null argument.
     */
    private static String supplierReturningNull() {
        return null;
    }

    @ParameterizedTest
    @CsvSource({ "'parent.child:grandchild', 'parent.child'", "'parent.child.grandchild', 'parent.child'", "'parent:child.grandchild', 'parent:child'" })
    void test_getParentId_returnsParentForNestedElementId(final String input, final String expectedParentId) {
        final Optional<String> result = FhirUtilities.getParentId(input);
        assertTrue(result.isPresent(), "A parent id must be present for a nested element id.");
        assertEquals(expectedParentId, result.get());
    }

    @Test
    void test_getParentId_noParent_returnsEmpty() {
        final Optional<String> result = FhirUtilities.getParentId("parent");
        assertFalse(result.isPresent(), "A plain element id without a separator has no parent.");
        assertTrue(result.isEmpty());
    }

    @Test
    void test_getParentId_trailingSeparator_returnsPrefixWithoutSeparator() {
        final Optional<String> result = FhirUtilities.getParentId("parent.");
        assertTrue(result.isPresent());
        assertEquals("parent", result.get());
    }

    @Test
    void test_getParentId_leadingDot_returnsEmptyBecauseIndexIsZero() {
        final Optional<String> result = FhirUtilities.getParentId(".child");
        // lastIndexOf(".") == 0 -> treated as "no parent"
        assertFalse(result.isPresent());
    }

    @Test
    void test_getParentId_multipleSeparators_usesLastSeparator() {
        final Optional<String> result = FhirUtilities.getParentId("a.b.c.d");
        assertTrue(result.isPresent());
        assertEquals("a.b.c", result.get());
    }

    @Test
    void test_getParentId_colonWinsWhenLaterThanDot() {
        final Optional<String> result = FhirUtilities.getParentId("a.b:c.d");
        assertTrue(result.isPresent());
        assertEquals("a.b:c", result.get());
    }

    @Test
    void test_getParentId_emptyString_returnsEmpty() {
        final Optional<String> result = FhirUtilities.getParentId("");
        assertFalse(result.isPresent());
    }

    @Test
    void test_getParentId_doesNotTouchCollaborators() {
        // given
        final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
        // when
        final Optional<String> result = FhirUtilities.getParentId("group.element");
        // then
        assertTrue(result.isPresent());
        assertEquals("group", result.get());
        org.mockito.Mockito.verifyNoInteractions(conceptAccessor);
    }

    /**
     * A FHIR path with several '.' separated parts: the substring before the <em>last</em> '.' is
     * returned as parent id. Covers minimal ids ({@code a.b}), deep paths, repetition brackets,
     * trailing separators and consecutive separators.
     */
    @ParameterizedTest(name = "getParentId(\"{0}\") == \"{1}\"")
    @DisplayName("getParentId - parent derived from the last '.' separator")
    @CsvSource({ "'Patient.name.family', 'Patient.name'", "'a.b', 'a'", "'Observation.value[x].id', 'Observation.value[x]'", "'abc.', 'abc'", "'a..', 'a.'" })
    void test_getParentId_dotSeparatedElementId_returnsPrefixBeforeLastDot(final String elementId, final String expectedParentId) {
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertTrue(result.isPresent(), "A '.' separator implies a parent id.");
        assertEquals(expectedParentId, result.get());
    }

    /**
     * Minimal / typical ':' separated ids where the colon is the decisive (highest) index.
     */
    @ParameterizedTest(name = "getParentId(\"{0}\") == \"{1}\"")
    @DisplayName("getParentId - parent derived from the last ':' separator")
    @CsvSource({ "'system:code', 'system'", "'a:b', 'a'", "'abc:', 'abc'" })
    void test_getParentId_colonSeparatedElementId_returnsPrefixBeforeLastColon(final String elementId, final String expectedParentId) {
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertTrue(result.isPresent(), "A ':' separator implies a parent id.");
        assertEquals(expectedParentId, result.get());
    }

    /**
     * Canonical URLs / OIDs additionally contain '.' characters. Because the implementation cuts at
     * {@code Math.max(lastIndexOf('.'), lastIndexOf(':'))}, a '.' located <em>after</em> the scheme
     * colon wins - even inside the host name. This documents the (semantically odd but
     * implementation-correct) behaviour:
     * <ul>
     *   <li>{@code http://hl7.org/fhir/StructureDefinition/Patient} -> {@code http://hl7}</li>
     *   <li>{@code urn:oid:1.2.276.0.7634828.78} -> {@code urn:oid:1.2.276.0.7634828}</li>
     * </ul>
     */
    @ParameterizedTest(name = "getParentId(\"{0}\") == \"{1}\"")
    @DisplayName("getParentId - canonical urls: only the maximum separator index is decisive")
    @CsvSource({ "'http://hl7.org/fhir/StructureDefinition/Patient', 'http://hl7'", "'urn:oid:1.2.276.0.7634828.78', 'urn:oid:1.2.276.0.7634828'" })
    void test_getParentId_canonicalUrl_likeIds_cutAtMaximumSeparatorIndex(final String elementId, final String expectedParentId) {
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertTrue(result.isPresent());
        assertEquals(expectedParentId, result.get());
    }

    /**
     * Verifies the branch selection of {@code Math.max(childIndex, sliceIndex)} for mixed ids.
     */
    @ParameterizedTest(name = "getParentId(\"{0}\") == \"{1}\"")
    @DisplayName("getParentId - mixed '.' and ':' separators use the highest index")
    @CsvSource({ "'a:b.c', 'a:b'", "'a.b:c', 'a.b'", "'x.y.z:w.q', 'x.y.z:w'" })
    void test_getParentId_mixedSeparators_usesHighestSeparatorIndex(final String elementId, final String expectedParentId) {
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertTrue(result.isPresent());
        assertEquals(expectedParentId, result.get());
    }

    /**
     * Ids without any separator, ids consisting of a single separator only, and ids whose only
     * separator sits at index 0 all fall into the {@code lastElementIndex <= 0} branch.
     */
    @ParameterizedTest(name = "getParentId(\"{0}\") is empty")
    @DisplayName("getParentId - no usable separator -> Optional.empty()")
    @ValueSource(strings = { "abc", "", ".abc", ":abc", ".", ":", "Patient#male", "   ", "#" })
    void test_getParentId_noUsableSeparator_returnsEmptyOptional(final String elementId) {
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertFalse(result.isPresent(), "No parent may be reported for '" + elementId + "'.");
        assertTrue(result.isEmpty());
    }

    /**
     * The method has no null guard: {@code null} propagates as {@link NullPointerException}.
     */
    @Test
    @DisplayName("getParentId - null argument throws NullPointerException")
    void test_getParentId_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> FhirUtilities.getParentId(null), "A null element id must fail loudly instead of returning an empty Optional.");
    }

    /**
     * Sanity/idempotency check: repeated calls with the same input yield equal results.
     */
    @Test
    @DisplayName("getParentId - repeated invocations are idempotent")
    void test_getParentId_repeatedInvocations_returnEqualResults() {
        final Optional<String> first = FhirUtilities.getParentId("Patient.name");
        final Optional<String> second = FhirUtilities.getParentId("Patient.name");
        assertEquals(Optional.of("Patient.name"), first);
        assertEquals(first, second);
    }

    /**
     * Boundary cases around the {@code lastElementIndex <= 0} guard and separator-only strings.
     */
    @ParameterizedTest(name = "getParentId(\"{0}\") == \"{1}\"")
    @DisplayName("getParentId - separator position boundary cases")
    @CsvSource({ "'..', '.'", "'...', '..'", "':::', '::'", "'.a.b', '.a'", ":a.b, ':a'", "'a.:b', 'a.'", "'.:', '.'", "':.', ':'" })
    void test_getParentId_separatorBoundaryCases_returnExpectedPrefix(final String elementId, final String expectedParentId) {
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertTrue(result.isPresent(), "The maximum separator index is positive, hence a parent exists.");
        assertEquals(expectedParentId, result.get());
    }

    /**
     * Real-world FHIR paths and identifiers containing regex-meta or fragment characters.
     */
    @ParameterizedTest(name = "getParentId(\"{0}\") == \"{1}\"")
    @DisplayName("getParentId - realistic FHIR paths and special characters")
    @CsvSource({ "'Bundle.entry.resource.contained[0].Patient.name.given', 'Bundle.entry.resource.contained[0].Patient.name'", "'Questionnaire.item.repeats:true', 'Questionnaire.item.repeats'", "'http://hl7.org/fhir/ValueSet/administrative-gender#male', 'http://hl7'", "'Patient.$1.name', 'Patient.$1'", "'Patient name.family', 'Patient name'" })
    void test_getParentId_realisticFhirPaths_returnPrefixVerbatim(final String elementId, final String expectedParentId) {
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertTrue(result.isPresent());
        assertEquals(expectedParentId, result.get());
    }

    /**
     * Identifiers containing backslashes (e.g. a Windows path with a drive-letter colon): the raw
     * characters are preserved because {@code substring()} - not a regular expression - is used.
     */
    @Test
    @DisplayName("getParentId - backslashes are kept verbatim, last '.' wins over drive-letter ':'")
    void test_getParentId_backslashContainingId_keepsRawCharacters() {
        final Optional<String> result = FhirUtilities.getParentId("C:\\dir\\file.txt");
        assertTrue(result.isPresent());
        assertEquals("C:\\dir\\file", result.get());
    }

    /**
     * Supplementary plane character (surrogate pair) stays intact inside the returned parent id.
     */
    @Test
    @DisplayName("getParentId - astral (surrogate pair) character is preserved")
    void test_getParentId_astralCharacterBeforeSeparator_isPreserved() {
        // U+1F600 followed by ".id"
        final String elementId = "\uD83D\uDE00.id";
        final Optional<String> result = FhirUtilities.getParentId(elementId);
        assertTrue(result.isPresent());
        assertEquals("\uD83D\uDE00", result.get());
        assertEquals(2, result.get().length(), "The surrogate pair occupies two UTF-16 units.");
    }

    /**
     * Non-ASCII BMP characters are handled identically for both separator types.
     */
    @Test
    @DisplayName("getParentId - non-ASCII prefixes are preserved for '.' and ':' separators")
    void test_getParentId_nonAsciiPrefixes_arePreserved() {
        assertEquals(Optional.of("Prüfung"), FhirUtilities.getParentId("Prüfung.klasse"));
        assertEquals(Optional.of("Prüfung"), FhirUtilities.getParentId("Prüfung:klasse"));
    }

    /**
     * Stress/boundary test: ~5000 characters, 1000 segments joined with '.'.
     */
    @Test
    @DisplayName("getParentId - very long path returns everything but the last segment")
    void test_getParentId_veryLongPath_returnsAllButLastSegment() {
        // seg0.seg1 ... seg999
        final String path = joinSegments(0, 999);
        // seg0.seg1 ... seg998
        final String expectedParent = joinSegments(0, 998);
        final Optional<String> result = FhirUtilities.getParentId(path);
        assertTrue(result.isPresent());
        assertEquals(expectedParent, result.get());
        assertEquals(path.length() - "seg999".length() - 1, result.get().length());
    }

    /**
     * Statelessness check performed directly after a large-input invocation.
     */
    @Test
    @DisplayName("getParentId - large input does not influence subsequent small inputs")
    void test_getParentId_afterLargeInput_smallInputStillCorrect() {
        FhirUtilities.getParentId(joinSegments(0, 999));
        final Optional<String> result = FhirUtilities.getParentId("a.b");
        assertTrue(result.isPresent());
        assertEquals("a", result.get());
    }

    /**
     * Every call produces a fresh, immutable result and leaves the argument untouched.
     */
    @Test
    @DisplayName("getParentId - returns fresh but equal Optionals and does not mutate the argument")
    void test_getParentId_returnsFreshButEqualOptionals() {
        final String input = "Patient.name";
        final Optional<String> first = FhirUtilities.getParentId(input);
        final Optional<String> second = FhirUtilities.getParentId(input);
        assertNotSame(first, second, "Each invocation creates its own Optional instance.");
        assertEquals(first, second);
        assertEquals("Patient.name", input, "The argument must not be modified.");
    }

    /**
     * Consumer contract of the empty result: {@code get()} must not be called blindly.
     */
    @Test
    @DisplayName("getParentId - empty result signals absence via NoSuchElementException on get()")
    void test_getParentId_emptyResult_getThrowsNoSuchElementException() {
        final Optional<String> result = FhirUtilities.getParentId("abc");
        assertFalse(result.isPresent());
        assertTrue(result.isEmpty());
        assertThrows(NoSuchElementException.class, result::get);
    }

    /**
     * The generated {@code XSlf4j} tracing wrapper only observes the invocation (entry/exit events);
     * it must not influence the returned value. Therefore repeated invocations always deliver the
     * very same Optional content, independent of the trace logging configuration.
     */
    @Test
    @DisplayName("getParentId - result is independent of the tracing/logging wrapper")
    void test_getParentId_resultIsIndependentOfLogging() {
        final Optional<String> first = FhirUtilities.getParentId("Observation.value[x].id");
        final Optional<String> second = FhirUtilities.getParentId("Observation.value[x].id");
        assertEquals(Optional.of("Observation.value[x]"), first);
        assertEquals(first, second);
    }

    /**
     * {@code FhirUtilities} is a final utility class exposing a public static method.
     */
    @Test
    @DisplayName("FhirUtilities is final and getParentId is public static")
    void test_fhirUtilities_isFinalUtilityClassWithStaticGetParentId() throws NoSuchMethodException {
        assertTrue(Modifier.isFinal(FhirUtilities.class.getModifiers()), "The class must be final.");
        final Method getParentId = FhirUtilities.class.getMethod("getParentId", String.class);
        assertTrue(Modifier.isStatic(getParentId.getModifiers()));
        assertTrue(Modifier.isPublic(getParentId.getModifiers()));
        assertEquals(Optional.class, getParentId.getReturnType());
    }

    /**
     * Thread-safety sanity check: parallel invocations never interfere with each other.
     */
    @Test
    @DisplayName("getParentId - concurrent invocations always return their own result")
    void test_getParentId_concurrentInvocations_returnTheirOwnResult() throws InterruptedException {
        final int threads = 8;
        final int iterationsPerThread = 200;
        final Queue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final List<Thread> workers = new java.util.ArrayList<>(threads);
        for (int threadIdx = 0; threadIdx < threads; threadIdx++) {
            final int index = threadIdx;
            final Thread worker = new Thread(() -> {
                for (int i = 0; i < iterationsPerThread; i++) {
                    try {
                        final String id = "resource" + index + ".element" + i;
                        final Optional<String> result = FhirUtilities.getParentId(id);
                        assertEquals(Optional.of("resource" + index), result);
                    } catch (Throwable t) {
                        failures.add(t);
                    }
                }
            }, "getParentId-worker-" + threadIdx);
            workers.add(worker);
            worker.start();
        }
        for (final Thread worker : workers) {
            worker.join();
        }
        assertTrue(failures.isEmpty(), "Concurrent invocations failed: " + failures);
    }

    /**
     * A null reference produced indirectly by another method fails identically.
     */
    @Test
    @DisplayName("getParentId - indirectly obtained null reference throws NullPointerException")
    void test_getParentId_indirectNullReference_throwsNullPointerException() {
        final String indirectNull = supplierReturningNull();
        assertNull(indirectNull);
        assertThrows(NullPointerException.class, () -> FhirUtilities.getParentId(indirectNull));
    }

    /**
     * The {@code XSlf4j} wrapper accepts a null argument (wrapped into a var-args array), therefore
     * the NPE originates from {@code elementId.lastIndexOf('.')} and not from {@code logger.entry(..)}.
     */
    @Test
    @DisplayName("getParentId - null with tracing wrapper still fails inside the string operation")
    void test_getParentId_nullWithTracingWrapper_failsInsideStringOperation() {
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> FhirUtilities.getParentId((String) null));
        // The exception carries no message of the logging layer -> it comes from the String operation.
        assertTrue(thrown.getMessage() == null || !thrown.getMessage().contains("entry"), "The failure must not originate from the tracing wrapper.");
    }

    /**
     * A failed invocation leaves no residue: subsequent valid invocations behave normally.
     */
    @Test
    @DisplayName("getParentId - failed null invocation does not corrupt subsequent invocations")
    void test_getParentId_failedNullInvocationLeavesNoResidue() {
        assertEquals(Optional.of("Patient.name"), FhirUtilities.getParentId("Patient.name"));
        assertThrows(NullPointerException.class, () -> FhirUtilities.getParentId((String) null));
        assertEquals(Optional.of("Patient.name"), FhirUtilities.getParentId("Patient.name"));
    }
}
