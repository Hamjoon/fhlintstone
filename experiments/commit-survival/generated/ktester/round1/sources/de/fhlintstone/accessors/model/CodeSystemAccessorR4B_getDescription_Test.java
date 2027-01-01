package de.fhlintstone.accessors.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem;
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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4B_getDescription_Test {

    /**
     * Dependency of the class under test (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR resource.
     */
    @Mock
    private CodeSystem codeSystem;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // "given" phase: build the accessor with its (mocked) dependencies.
        this.accessor = new CodeSystemAccessorR4B(this.cache, this.codeSystem);
        assertNotNull(this.accessor, "The accessor under test must not be null.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test.
        this.accessor = null;
    }

    static Stream<Arguments> presentDescriptionProvider() {
        return Stream.of(// plain, human readable description
        Arguments.of("A simple test code system"), // special characters, line breaks and unicode must survive untouched
        Arguments.of("Multi-line description\nwith unicode: äöü ñ 中文"));
    }

    static Stream<Arguments> boundaryDescriptionProvider() {
        return Stream.of(// three spaces -> still a non-empty primitive value
        Arguments.of("   "), // invisible control characters
        Arguments.of("\t\n"), // shortest possible description
        Arguments.of("x"), // leading/trailing blanks preserved
        Arguments.of("  spaced  "));
    }

    static Stream<Arguments> specialContentProvider() {
        return Stream.of(Arguments.of("<p>Markup &amp; <b>tags</b></p> \"quotes\" 'apostrophes'"), // the literal four character word, not a null marker
        Arguments.of("null"));
    }

    /**
     * Builds a realistic R4B CodeSystem resource (id/url/name filled in) with the given description.
     *
     * @param description the description to set, or {@code null} to leave the element unset
     */
    private static CodeSystem newFullySpecifiedCodeSystem(final String description) {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("cs-1");
        codeSystem.setUrl("http://example.com/fhir/CodeSystem/test");
        codeSystem.setName("TestCodeSystem");
        if (description != null) {
            codeSystem.setDescription(description);
        }
        return codeSystem;
    }

    /**
     * @return {@code true} if any stack frame of the given throwable belongs to the class under test.
     */
    private static boolean isRaisedInsideFocalClass(final Throwable throwable) {
        final String focalClassName = CodeSystemAccessorR4B.class.getName();
        return Arrays.stream(throwable.getStackTrace()).map(StackTraceElement::getClassName).anyMatch(focalClassName::equals);
    }

    /**
     * Java 11 compatible replacement for {@code String.repeat(char, int)} used to build huge payloads.
     */
    private static String repeat(final char character, final int times) {
        final StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    @Test
    void test_GetDescription_WithoutDescription() {
        // given
        when(this.codeSystem.hasDescription()).thenReturn(false);
        // when
        final Optional<String> description = this.accessor.getDescription();
        // then
        assertNotNull(description);
        assertTrue(description.isEmpty(), "Expected an empty description.");
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetDescription_WithDescription() {
        // given
        when(this.codeSystem.hasDescription()).thenReturn(true);
        when(this.codeSystem.getDescription()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> description = this.accessor.getDescription();
        // then
        assertNotNull(description);
        assertTrue(description.isPresent(), "Expected a present description.");
        assertEquals("Lorem ipsum", description.get());
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetDescription_WithEmptyDescription() {
        // given
        when(this.codeSystem.hasDescription()).thenReturn(true);
        when(this.codeSystem.getDescription()).thenReturn("");
        // when
        final Optional<String> description = this.accessor.getDescription();
        // then
        assertNotNull(description);
        assertTrue(description.isPresent(), "Expected a present description.");
        assertEquals("", description.get());
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetDescription_IsIdempotent() {
        // given
        when(this.codeSystem.hasDescription()).thenReturn(true);
        when(this.codeSystem.getDescription()).thenReturn("Dolor sit amet");
        // when
        final Optional<String> first = this.accessor.getDescription();
        final Optional<String> second = this.accessor.getDescription();
        // then
        assertEquals(first, second);
        assertEquals("Dolor sit amet", second.orElse(null));
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetDescription_WithoutCacheInteraction() {
        // given
        final CodeSystem wrapped = mock(CodeSystem.class);
        when(wrapped.hasDescription()).thenReturn(false);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(localCache, wrapped);
        // when
        final Optional<String> description = localAccessor.getDescription();
        // then
        assertTrue(description.isEmpty());
        verifyNoInteractions(localCache);
    }

    /**
     * Covers the "if" branch with realistic (non mocked) R4B resources: the raw description element
     * is wrapped into a present Optional and returned byte-for-byte (including line breaks,
     * whitespace and unicode characters - no trimming, no transformation).
     */
    @ParameterizedTest(name = "[{index}] description = \"{0}\"")
    @MethodSource("presentDescriptionProvider")
    void test_GetDescription_WhenDescriptionIsPresent_ReturnsItVerbatim(final String description) {
        // given
        final CodeSystem codeSystem = newFullySpecifiedCodeSystem(description);
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        // when
        final Optional<String> result = localAccessor.getDescription();
        // then
        assertNotNull(result, "getDescription() must never return a null Optional.");
        assertTrue(result.isPresent(), "Expected a present description.");
        assertEquals(description, result.get(), "The raw description must be returned unmodified.");
        verifyNoInteractions(this.cache);
    }

    /**
     * The accessor reads the current state of the wrapped resource: after the description has been
     * overwritten the most recently set value is reported.
     */
    @Test
    void test_GetDescription_ReflectsMostRecentlySetDescription() {
        // given
        final CodeSystem codeSystem = newFullySpecifiedCodeSystem("first value");
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        assertEquals(Optional.of("first value"), localAccessor.getDescription());
        // when
        codeSystem.setDescription("second value");
        // then
        assertEquals(Optional.of("second value"), localAccessor.getDescription());
    }

    /**
     * Covers the "else" branch for all flavours of "no description":
     * <ol>
     *   <li>a completely unset description element (null),</li>
     *   <li>an explicitly set empty string (the HAPI model treats it as "not present"),</li>
     *   <li>a previously set description that has been cleared again.</li>
     * </ol>
     * In all three cases an empty - never null - Optional is returned and no exception is thrown.
     */
    @Test
    void test_GetDescription_WhenDescriptionIsAbsent_ReturnsEmptyOptional() {
        // given / case 1: resource without any description element
        final CodeSystem withoutDescription = newFullySpecifiedCodeSystem(null);
        final CodeSystemAccessorR4B accessorWithoutDescription = new CodeSystemAccessorR4B(this.cache, withoutDescription);
        // when
        final Optional<String> result = assertDoesNotThrow(accessorWithoutDescription::getDescription);
        // then
        assertNotNull(result, "An empty Optional must be returned instead of null.");
        assertFalse(result.isPresent());
        assertTrue(result.isEmpty());
        // case 2: description explicitly set to the empty string
        final CodeSystem emptyDescription = newFullySpecifiedCodeSystem("");
        assertFalse(emptyDescription.hasDescription(), "The model treats '' as 'not present'.");
        final Optional<String> emptyResult = new CodeSystemAccessorR4B(this.cache, emptyDescription).getDescription();
        assertTrue(emptyResult.isEmpty(), "An explicitly empty description must yield Optional.empty().");
        // case 3: description set and afterwards cleared
        final CodeSystem cleared = newFullySpecifiedCodeSystem("some text");
        final CodeSystemAccessorR4B accessorCleared = new CodeSystemAccessorR4B(this.cache, cleared);
        assertTrue(accessorCleared.getDescription().isPresent(), "Sanity check before clearing.");
        cleared.setDescription(null);
        assertTrue(accessorCleared.getDescription().isEmpty(), "Clearing the description must switch the accessor back to Optional.empty().");
        verifyNoInteractions(this.cache);
    }

    /**
     * Repeated invocations on the same instance deliver identical results and never null; two
     * accessors built from different resources resolve their presence/value independently.
     */
    @Test
    void test_GetDescription_IsStableAndIndependentlyResolvedPerAccessor() {
        // given
        final CodeSystemAccessorR4B accessorWithDescription = new CodeSystemAccessorR4B(this.cache, newFullySpecifiedCodeSystem("desc A"));
        final CodeSystemAccessorR4B accessorWithoutDescription = new CodeSystemAccessorR4B(this.cache, newFullySpecifiedCodeSystem(null));
        // when
        final Optional<String> first = accessorWithDescription.getDescription();
        final Optional<String> second = accessorWithDescription.getDescription();
        // then
        assertNotNull(first, "The first invocation must not return null.");
        assertNotNull(second, "The second invocation must not return null.");
        assertEquals(first, second, "Repeated invocations must be stable.");
        assertEquals(Optional.of("desc A"), first);
        assertEquals("desc A", second.orElse(null));
        // and the second accessor resolves its own (missing) description independently
        final Optional<String> other = accessorWithoutDescription.getDescription();
        assertNotNull(other);
        assertFalse(other.isPresent());
        assertEquals(Optional.empty(), other);
        verifyNoInteractions(this.cache);
    }

    /**
     * Boundary cases proving that no sanitisation happens: whitespace-only values, control
     * characters, single character values and padded values are all treated as "present" and are
     * returned exactly as stored.
     */
    @ParameterizedTest(name = "[{index}] description = \"{0}\"")
    @MethodSource("boundaryDescriptionProvider")
    void test_GetDescription_BoundaryValuesArePassedThroughUnchanged(final String description) {
        // given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(description);
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        // when
        final Optional<String> result = localAccessor.getDescription();
        // then
        assertNotNull(result);
        assertTrue(result.isPresent(), "A non-blank primitive value must be reported as present.");
        assertEquals(description, result.get(), "No trimming or stripping may be applied.");
    }

    /**
     * The description is opaque text: embedded markup, quotes and apostrophes are neither parsed,
     * escaped nor removed. A textual "null" must not be translated into an absent Optional.
     */
    @ParameterizedTest(name = "[{index}] description = \"{0}\"")
    @MethodSource("specialContentProvider")
    void test_GetDescription_SpecialContentIsTreatedAsOpaqueText(final String description) {
        // given
        final CodeSystem codeSystem = newFullySpecifiedCodeSystem(description);
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        // when
        final Optional<String> result = localAccessor.getDescription();
        // then
        assertTrue(result.isPresent());
        assertEquals(description, result.get());
    }

    /**
     * Stress/boundary case: a very large payload is delegated to the model without copying,
     * truncating or blowing the stack.
     */
    @Test
    void test_GetDescription_VeryLargeDescriptionIsNotTruncated() {
        // given
        final String hugeDescription = repeat('A', 1_000_000);
        final CodeSystem codeSystem = newFullySpecifiedCodeSystem(hugeDescription);
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        // when
        final Optional<String> result = assertDoesNotThrow(localAccessor::getDescription);
        // then
        assertTrue(result.isPresent());
        assertEquals(1_000_000, result.get().length());
        assertEquals(hugeDescription, result.get());
    }

    /**
     * The accessor exposes a live view of the wrapped resource: mutating the resource after
     * construction immediately switches the method from the "else" branch to the "if" branch -
     * and vice versa - even for two accessors sharing one resource instance.
     */
    @Test
    void test_GetDescription_LiveViewOverSharedCodeSystemInstance() {
        // given: accessor created before the description exists
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        // when / then: before the mutation
        assertTrue(localAccessor.getDescription().isEmpty(), "No description yet.");
        // when: the description is added externally
        codeSystem.setDescription("added later");
        // then
        assertEquals(Optional.of("added later"), localAccessor.getDescription());
        // two accessors delegating to the very same resource stay consistent
        final CodeSystem shared = new CodeSystem();
        shared.setDescription("shared");
        final CodeSystemAccessorR4B firstAccessor = new CodeSystemAccessorR4B(this.cache, shared);
        final CodeSystemAccessorR4B secondAccessor = new CodeSystemAccessorR4B(this.cache, shared);
        assertEquals(Optional.of("shared"), firstAccessor.getDescription());
        assertEquals(Optional.of("shared"), secondAccessor.getDescription());
        // external removal is reflected by both accessors
        shared.setDescription(null);
        assertTrue(firstAccessor.getDescription().isEmpty());
        assertTrue(secondAccessor.getDescription().isEmpty());
    }

    /**
     * Unrelated mutations of other resource elements (name/url) must not influence the description
     * result of the same accessor instance.
     */
    @Test
    void test_GetDescription_UnrelatedMutationsDoNotChangeTheResult() {
        // given
        final CodeSystem codeSystem = newFullySpecifiedCodeSystem("original");
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        assertEquals(Optional.of("original"), localAccessor.getDescription());
        // when
        codeSystem.setName("Other");
        codeSystem.setUrl("http://example.com/fhir/CodeSystem/other");
        // then
        assertEquals(Optional.of("original"), localAccessor.getDescription());
    }

    /**
     * Only the native {@code description} element is inspected: an artifact-description extension,
     * a wealth of other human readable metadata (title/purpose/version/jurisdiction/count) or the
     * presence of concept definitions never changes the outcome.
     */
//     @Test
//     void test_GetDescription_IgnoresExtensionsAndOtherMetadata() {
//         // case 1: description carried by an extension only
//         final CodeSystem withExtension = new CodeSystem();
//         final Extension extension = new Extension();
//         extension.setUrl("http://hl7.org/fhir/StructureDefinition/artifact-description");
//         extension.setValue(new StringType("extension based description"));
//         withExtension.addExtension(extension);
//         final Optional<String> extensionOnlyResult = new CodeSystemAccessorR4B(this.cache, withExtension).getDescription();
//         assertFalse(extensionOnlyResult.isPresent(), "An extension must never surface as description.");
//         // case 2: fully populated resource without a description
//         final CodeSystem populated = new CodeSystem();
//         populated.setId("cs-3");
//         populated.setUrl("http://example.com/fhir/CodeSystem/cs-3");
//         populated.setName("PopulatedCodeSystem");
//         populated.setTitle("Title");
//         populated.setVersion("1.0.0");
//         populated.setPurpose("purpose text");
//         populated.setCount(10);
//         final Coding jurisdiction = new Coding();
//         jurisdiction.setSystem("urn:iso:std:iso:3166");
//         jurisdiction.setCode("DE");
//         populated.setJurisdiction(new ArrayList<>(Collections.singletonList(jurisdiction)));
//         assertFalse(populated.hasDescription());
//         assertFalse(new CodeSystemAccessorR4B(this.cache, populated).getDescription().isPresent(), "Related metadata must not make getDescription() report a value.");
//         // case 3: description together with a concept definition component - sibling accessors
//         // neither consume nor modify the description state and the call order is irrelevant
//         final CodeSystem withConcept = newFullySpecifiedCodeSystem("desc");
//         final CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
//         concept.setCode("code-a");
//         concept.setDisplay("Code A");
//         withConcept.addConcept(concept);
//         final CodeSystemAccessorR4B accessorWithConcept = new CodeSystemAccessorR4B(this.cache, withConcept);
//         assertEquals(Optional.of("desc"), accessorWithConcept.getDescription());
//         accessorWithConcept.getName();
//         accessorWithConcept.getUrl();
//         assertEquals(Optional.of("desc"), accessorWithConcept.getDescription(), "Sibling accessors must not alter the description result.");
//     }

    /**
     * End-to-end style verification for realistically deserialized resources.
     *
     * <p>Note: the object graph produced by {@code FhirContext.forR4B().newJsonParser()} for the
     * sample payloads below is reproduced here programmatically, because wiring up a full FHIR
     * context is out of scope for this unit test - the accessor sees exactly the same model.</p>
     */
    @Test
    void test_GetDescription_ForDeserializedLikeResources() {
        // given: '{"resourceType":"CodeSystem","id":"cs-json", ... ,"description":"Parsed from JSON"}'
        final CodeSystem parsed = new CodeSystem();
        parsed.setId("cs-json");
        parsed.setUrl("http://example.com/fhir/CodeSystem/json");
        parsed.setDescription("Parsed from JSON");
        // when / then
        assertEquals(Optional.of("Parsed from JSON"), new CodeSystemAccessorR4B(this.cache, parsed).getDescription());
        // given: '{"resourceType":"CodeSystem","id":"cs-json2","status":"active"}' (no description)
        final CodeSystem parsedWithoutDescription = new CodeSystem();
        parsedWithoutDescription.setId("cs-json2");
        // when
        final Optional<String> result = assertDoesNotThrow(() -> new CodeSystemAccessorR4B(this.cache, parsedWithoutDescription).getDescription());
        // then: unwrapping a missing primitive element must not raise a NullPointerException
        assertTrue(result.isEmpty());
    }

    /**
     * Coherence between {@code getDescription()} and the class' {@code @EqualsAndHashCode}
     * contract: structurally identical resources yield equal Optionals, differing descriptions
     * break that coherence.
     */
    @Test
    void test_GetDescription_IsCoherentWithTheEqualsHashCodeContract() {
        // given: two structurally identical but distinct resources
        final CodeSystem codeSystemA = new CodeSystem();
        codeSystemA.setId("cs-eq");
        codeSystemA.setUrl("http://example.com/fhir/CodeSystem/eq");
        codeSystemA.setDescription("same");
        final CodeSystem codeSystemB = new CodeSystem();
        codeSystemB.setId("cs-eq");
        codeSystemB.setUrl("http://example.com/fhir/CodeSystem/eq");
        codeSystemB.setDescription("same");
        final CodeSystemAccessorR4B accessorA = new CodeSystemAccessorR4B(this.cache, codeSystemA);
        final CodeSystemAccessorR4B accessorB = new CodeSystemAccessorR4B(this.cache, codeSystemB);
        // when / then: identical resources -> identical description Optionals
        assertEquals(Optional.of("same"), accessorA.getDescription());
        assertEquals(accessorA.getDescription(), accessorB.getDescription());
        // reflexivity / hash stability of the accessor itself
        assertEquals(accessorA, accessorA);
        assertEquals(accessorA.hashCode(), accessorA.hashCode());
        // when: one resource diverges
        codeSystemB.setDescription("different");
        // then
        assertNotEquals(accessorA.getDescription(), accessorB.getDescription());
        assertEquals(Optional.of("different"), accessorB.getDescription());
    }

    /**
     * Concurrency sanity check: the read-only accessor method is safe for parallel use and always
     * yields the same present Optional.
     */
    @Test
    void test_GetDescription_ConcurrentInvocationsAlwaysYieldTheSameValue() throws InterruptedException {
        // given
        final int threadCount = 8;
        final int iterationsPerThread = 5_000;
        final CodeSystem codeSystem = newFullySpecifiedCodeSystem("concurrent value");
        final CodeSystemAccessorR4B concurrentAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch endGate = new CountDownLatch(threadCount);
        final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        final AtomicReference<Optional<String>> unexpectedResult = new AtomicReference<>(null);
        // when: many threads hammer the focal method
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startGate.await();
                    for (int j = 0; j < iterationsPerThread; j++) {
                        final Optional<String> description = concurrentAccessor.getDescription();
                        if (!Optional.of("concurrent value").equals(description)) {
                            unexpectedResult.compareAndSet(null, description);
                        }
                    }
                } catch (final Throwable throwable) {
                    failures.add(throwable);
                } finally {
                    endGate.countDown();
                }
            });
        }
        startGate.countDown();
        assertTrue(endGate.await(60, TimeUnit.SECONDS), "The concurrent invocations did not finish in time.");
        executor.shutdownNow();
        // then
        assertTrue(failures.isEmpty(), () -> "Unexpected exceptions: " + failures);
        assertNull(unexpectedResult.get(), () -> "Unexpected description result: " + unexpectedResult.get());
        assertEquals(Optional.of("concurrent value"), concurrentAccessor.getDescription());
    }

    /**
     * Null-resource boundary: the focal method dereferences {@code this.codeSystem} without any
     * null guard, therefore a null wrapped resource surfaces as a fail-fast {@link NullPointerException}
     * - either while the accessor is constructed or while the method is invoked. It must never
     * silently fall back to {@code Optional.empty()} nor return a null Optional.
     */
    @Test
    void test_GetDescription_NullWrappedResource_FailsFastWithNullPointerException() {
        // given
        final CodeSystemAccessorR4B nullResourceAccessor;
        try {
            nullResourceAccessor = new CodeSystemAccessorR4B(this.cache, (CodeSystem) null);
        } catch (final NullPointerException constructionFailure) {
            // The constructor already rejects the null resource - documented fail-fast behaviour.
            assertNotNull(constructionFailure);
            return;
        }
        // when
        final NullPointerException thrown = assertThrows(NullPointerException.class, nullResourceAccessor::getDescription);
        // then
        assertTrue(isRaisedInsideFocalClass(thrown), "The NPE must originate from the unguarded dereference in CodeSystemAccessorR4B.");
    }

    /**
     * Simulates container/proxy or deserialisation based instantiation that leaves the dependency
     * unset: forcing the private final {@code codeSystem} field to null proves that the missing
     * null-check lives in the "if" condition of the focal method itself.
     */
    @Test
    void test_GetDescription_InternalResourceNullifiedViaReflection_ThrowsNullPointerException() throws Exception {
        // given
        final CodeSystem codeSystem = newFullySpecifiedCodeSystem("kept");
        final CodeSystemAccessorR4B localAccessor = new CodeSystemAccessorR4B(this.cache, codeSystem);
        assertEquals(Optional.of("kept"), localAccessor.getDescription(), "Sanity check before nullifying.");
        // when the internal dependency is forcibly unset (no public API allows this)
        final Field codeSystemField = CodeSystemAccessorR4B.class.getDeclaredField("codeSystem");
        codeSystemField.setAccessible(true);
        codeSystemField.set(localAccessor, null);
        // then
        final NullPointerException thrown = assertThrows(NullPointerException.class, localAccessor::getDescription);
        assertTrue(isRaisedInsideFocalClass(thrown), "The NPE must originate from 'this.codeSystem.hasDescription()' in the focal method.");
    }
}