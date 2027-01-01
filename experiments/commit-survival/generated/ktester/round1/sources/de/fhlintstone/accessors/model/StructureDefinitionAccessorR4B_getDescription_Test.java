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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Extension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ca.uhn.fhir.context.FhirContext;
// import org.hl7.fhir.r4b.model.Markdown;
// import org.hl7.fhir.r4b.model.PublicationStatus;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getDescription_Test {

    private static IAccessorCache cache;

    @Mock
    private StructureDefinition wrapped;

    private StructureDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is used as a collaborator only; a shared instance is
        // sufficient because getDescription() does not interact with it.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a wrapped StructureDefinition together with its accessor
        assertNotNull(cache);
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Creates a realistic StructureDefinition (url + name) carrying the given raw description.
     */
    private static StructureDefinition structureDefinitionWithDescription(final String description) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://example.org/StructureDefinition/my-patient");
        structureDefinition.setName("MyPatient");
        structureDefinition.setDescription(description);
        return structureDefinition;
    }

    /**
     * Builds a description of exactly {@code targetLength} characters (used for the payload
     * boundary test).
     */
    private static String buildRepeatedDescription(final int targetLength) {
        final StringBuilder builder = new StringBuilder(targetLength + 64);
        final String chunk = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. ";
        while (builder.length() < targetLength) {
            builder.append(chunk);
        }
        return builder.substring(0, targetLength);
    }

    static Stream<Arguments> presentDescriptions() {
        return Stream.of(Arguments.of("simple patient description", "A simple example patient resource."), Arguments.of("special characters, unicode and markup", "Beschreibung mit Umlauten: äöü ß – \"quotes\" <tags> & symbols"), Arguments.of("single blank space (hasDescription() == true)", " "));
    }

    static Stream<Arguments> absentDescriptions() {
        // Case 1: url/name set, description never assigned
        final StructureDefinition neverAssigned = new StructureDefinition();
        neverAssigned.setUrl("http://example.org/StructureDefinition/my-patient");
        neverAssigned.setName("MyPatient");
        // Case 2: description was set and then cleared again (mirrors setDescription(null))
        final StructureDefinition cleared = new StructureDefinition();
        cleared.setDescription("Temporary description");
        // resets the primitive value to null
        cleared.setDescriptionElement(new Markdown());
        // Case 3: description explicitly set to an empty string
        final StructureDefinition emptyString = new StructureDefinition();
        emptyString.setDescription("");
        return Stream.of(Arguments.of("description never assigned", neverAssigned), Arguments.of("description reset to null", cleared), Arguments.of("description set to empty string", emptyString));
    }

    static Stream<Arguments> extremeDescriptions() {
        return Stream.of(Arguments.of("very long description (~100000 chars)", buildRepeatedDescription(100000)), Arguments.of("line breaks and tabs", "Line1\nLine2\r\n\tTabbed"), Arguments.of("padded with leading/trailing blanks", "   Leading and trailing   "), Arguments.of("numeric looking value", "0"), Arguments.of("symbols only", "!!! ### $$"));
    }

    static Stream<Arguments> valuelessDescriptionElements() {
        // Variant 1: element object present, only an extension, no value at all
        final Markdown extensionOnly = new Markdown();
        extensionOnly.addExtension(new Extension("http://example.org/StructureDefinition/desc-ext"));
        final StructureDefinition elementWithExtensionOnly = new StructureDefinition();
        elementWithExtensionOnly.setDescriptionElement(extensionOnly);
        // Variant 2: empty value but the element carries an id
        final Markdown emptyWithId = new Markdown("");
        emptyWithId.setId("desc-id");
        final StructureDefinition emptyWithIdElement = new StructureDefinition();
        emptyWithIdElement.setDescriptionElement(emptyWithId);
        // Variant 3: empty value but the primitive carries extensions
        final Markdown emptyWithExtensions = new Markdown("");
        emptyWithExtensions.addExtension(new Extension("http://example.org/StructureDefinition/desc-ext"));
        final StructureDefinition emptyWithExtensionsElement = new StructureDefinition();
        emptyWithExtensionsElement.setDescriptionElement(emptyWithExtensions);
        return Stream.of(Arguments.of("element present with extension only", elementWithExtensionOnly), Arguments.of("empty value with element id", emptyWithIdElement), Arguments.of("empty value with primitive extensions", emptyWithExtensionsElement));
    }

    @Test
    void test_GetDescription_WithoutValue() {
        // Given
        when(wrapped.hasDescription()).thenReturn(false);
        // When
        final Optional<String> result = accessor.getDescription();
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void test_GetDescription_WithValue() {
        // Given
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn("Lorem ipsum");
        // When
        final Optional<String> result = accessor.getDescription();
        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals("Lorem ipsum", result.get());
    }

    /**
     * Covers the TRUE branch of {@code if (this.structureDefinition.hasDescription())}:
     * <ul>
     *   <li>a plain, non-empty description,</li>
     *   <li>a description containing special characters / unicode / markup,</li>
     *   <li>a whitespace-only description (HAPI considers it present).</li>
     * </ul>
     * In all cases the returned Optional must be present and carry the exact description.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("presentDescriptions")
    void test_GetDescription_WhenDescriptionIsPresent(final String scenario, final String description) {
        // Given
        final StructureDefinition structureDefinition = structureDefinitionWithDescription(description);
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // When
        final Optional<String> result = localAccessor.getDescription();
        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(description, result.get());
    }

    /**
     * Covers the FALSE branch ({@code else}) for the different flavours of "no description":
     * <ul>
     *   <li>the element was never assigned (null),</li>
     *   <li>the element was reset to null after having been set,</li>
     *   <li>the element holds an empty string.</li>
     * </ul>
     * An empty (never {@code null}) Optional must be returned in all cases.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentDescriptions")
    void test_GetDescription_WhenDescriptionIsAbsent(final String scenario, final StructureDefinition structureDefinition) {
        // Given
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // When
        final Optional<String> result = localAccessor.getDescription();
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertFalse(result.isPresent());
    }

    /**
     * Idempotency + absence of side effects: repeated invocations deliver the very same result and
     * the wrapped model object is neither mutated nor enriched by the call.
     */
    @Test
    void test_GetDescription_IsRepeatable_AndDoesNotMutateTheWrappedModel() {
        // Given
        final StructureDefinition structureDefinition = structureDefinitionWithDescription("Original description");
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // When - two consecutive invocations
        final Optional<String> firstCall = localAccessor.getDescription();
        final Optional<String> secondCall = localAccessor.getDescription();
        // Then - stateless and repeatable
        assertEquals(firstCall, secondCall);
        assertTrue(secondCall.isPresent());
        assertEquals("Original description", secondCall.get());
        // And - no mutation of the underlying model
        assertTrue(structureDefinition.hasDescription());
        assertEquals("Original description", structureDefinition.getDescription());
        // And - the absent case is equally repeatable
        final StructureDefinitionAccessorR4B emptyAccessor = new StructureDefinitionAccessorR4B(cache, new StructureDefinition());
        assertEquals(Optional.empty(), emptyAccessor.getDescription());
        assertEquals(Optional.empty(), emptyAccessor.getDescription());
    }

    /**
     * Return-type contract: the method always yields a non-null {@link Optional} whose
     * {@code get()}/{@code orElse(..)} consumption never causes a {@link NullPointerException}.
     */
    @Test
    void test_GetDescription_AlwaysReturnsANonNullOptional() {
        // Given
        final StructureDefinitionAccessorR4B presentAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinitionWithDescription("Some description"));
        final StructureDefinitionAccessorR4B absentAccessor = new StructureDefinitionAccessorR4B(cache, new StructureDefinition());
        // When
        final Optional<String> presentResult = presentAccessor.getDescription();
        final Optional<String> absentResult = absentAccessor.getDescription();
        // Then
        assertNotNull(presentResult);
        assertNotNull(absentResult);
        assertEquals("Some description", presentResult.orElse("<none>"));
        assertEquals("<none>", absentResult.orElse("<none>"));
    }

    /**
     * Content fidelity: huge payloads, control characters, surrounding blanks and symbol-only
     * values are forwarded verbatim - no truncation, no trimming, no transformation.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeDescriptions")
    void test_GetDescription_PropagatesContentVerbatim(final String scenario, final String description) {
        // Given
        final StructureDefinition structureDefinition = structureDefinitionWithDescription(description);
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // When
        final Optional<String> result = localAccessor.getDescription();
        // Then
        assertTrue(result.isPresent());
        assertEquals(description.length(), result.get().length());
        assertEquals(description, result.get());
    }

    /**
     * The conditional keys off the description element only: rich sibling metadata (url, name,
     * title, version, status) must not produce a spurious present Optional, and reading the
     * description must neither initialise nor alter differential/snapshot content.
     */
    @Test
    void test_GetDescription_DependsOnlyOnTheDescriptionElement() {
        // Given: fully populated canonical-resource metadata but WITHOUT any description
        final StructureDefinition richWithoutDescription = new StructureDefinition();
        richWithoutDescription.setUrl("http://example.org/StructureDefinition/foo");
        richWithoutDescription.setName("Foo");
        richWithoutDescription.setTitle("Foo");
        richWithoutDescription.setVersion("1.0.0");
        richWithoutDescription.setStatus(PublicationStatus.ACTIVE);
        final StructureDefinitionAccessorR4B accessorWithoutDescription = new StructureDefinitionAccessorR4B(cache, richWithoutDescription);
        // When
        final Optional<String> resultWithoutDescription = accessorWithoutDescription.getDescription();
        // Then
        assertTrue(resultWithoutDescription.isEmpty());
        // Given: description plus a differential and a snapshot containing elements
        final StructureDefinition withEverything = new StructureDefinition();
        withEverything.setDescription("Defined description");
        withEverything.getDifferential().getElement().add(new ElementDefinition("withEverything.e1"));
        withEverything.getSnapshot().getElement().add(new ElementDefinition("withEverything.e1"));
        final StructureDefinitionAccessorR4B accessorWithEverything = new StructureDefinitionAccessorR4B(cache, withEverything);
        final int differentialCountBefore = withEverything.getDifferential().getElement().size();
        final int snapshotCountBefore = withEverything.getSnapshot().getElement().size();
        // When
        final Optional<String> resultWithEverything = accessorWithEverything.getDescription();
        // Then
        assertEquals(Optional.of("Defined description"), resultWithEverything);
        assertEquals(differentialCountBefore, withEverything.getDifferential().getElement().size());
        assertEquals(snapshotCountBefore, withEverything.getSnapshot().getElement().size());
    }

    /**
     * Real-world path: descriptions originating from JSON parsing are exposed correctly, and a
     * parsed resource without a {@code description} property yields an empty Optional.
     */
    @Test
    void test_GetDescription_ForJsonParsedResources() {
        // Given: a StructureDefinition deserialised from JSON containing a description
        final FhirContext fhirContext = FhirContext.forR4B();
        final String jsonWithDescription = "{" + "\"resourceType\": \"StructureDefinition\"," + "\"url\": \"http://example.org/StructureDefinition/json-parsed\"," + "\"name\": \"JsonParsed\"," + "\"status\": \"active\"," + "\"description\": \"Parsed from JSON source\"" + "}";
        final StructureDefinition parsed = fhirContext.newJsonParser().parseResource(StructureDefinition.class, jsonWithDescription);
        final StructureDefinitionAccessorR4B parsedAccessor = new StructureDefinitionAccessorR4B(cache, parsed);
        // When / Then
        assertEquals(Optional.of("Parsed from JSON source"), parsedAccessor.getDescription());
        // Given: JSON text omitting the "description" property entirely
        final String jsonWithoutDescription = "{" + "\"resourceType\": \"StructureDefinition\"," + "\"url\": \"http://example.org/StructureDefinition/json-no-description\"," + "\"name\": \"JsonNoDescription\"," + "\"status\": \"active\"" + "}";
        final StructureDefinition parsedWithoutDescription = fhirContext.newJsonParser().parseResource(StructureDefinition.class, jsonWithoutDescription);
        final StructureDefinitionAccessorR4B parsedWithoutAccessor = new StructureDefinitionAccessorR4B(cache, parsedWithoutDescription);
        // When / Then
        assertTrue(parsedWithoutAccessor.getDescription().isEmpty());
    }

    /**
     * The accessor reads through to the live model object instead of caching the description at
     * construction time.
     */
    @Test
    void test_GetDescription_ReadsThroughLiveModelChanges() {
        // Given
        final StructureDefinition structureDefinition = structureDefinitionWithDescription("First");
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        assertEquals(Optional.of("First"), localAccessor.getDescription());
        // When - the wrapped model is changed after accessor construction
        structureDefinition.setDescription("Second");
        // Then
        assertEquals(Optional.of("Second"), localAccessor.getDescription());
        assertTrue(structureDefinition.hasDescription());
    }

    /**
     * Aliasing behaviour: accessors share the wrapped model reference, therefore all views observe
     * the same mutated state.
     */
    @Test
    void test_GetDescription_SharedReferenceSemanticsAcrossAccessors() {
        // Given
        final StructureDefinition shared = structureDefinitionWithDescription("First");
        final StructureDefinitionAccessorR4B accessorA = new StructureDefinitionAccessorR4B(cache, shared);
        final StructureDefinitionAccessorR4B accessorB = new StructureDefinitionAccessorR4B(cache, shared);
        // When
        shared.setDescription("Updated");
        // Then
        assertEquals(Optional.of("Updated"), accessorA.getDescription());
        assertEquals(Optional.of("Updated"), accessorB.getDescription());
    }

    /**
     * Value-equality contract across instances: equivalent models produce equal Optionals, which
     * also underpins the {@code @EqualsAndHashCode}-based accessor equality.
     */
    @Test
    void test_GetDescription_ValueEqualityForEquivalentModels() {
        // Given
        final StructureDefinition first = structureDefinitionWithDescription("Same description");
        final StructureDefinition second = structureDefinitionWithDescription("Same description");
        final StructureDefinitionAccessorR4B accessorA = new StructureDefinitionAccessorR4B(cache, first);
        final StructureDefinitionAccessorR4B accessorB = new StructureDefinitionAccessorR4B(cache, second);
        // When
        final Optional<String> resultA = accessorA.getDescription();
        final Optional<String> resultB = accessorB.getDescription();
        // Then
        assertEquals(resultA, resultB);
        assertEquals("Same description", resultB.get());
    }

    /**
     * The returned value is a genuine, composable {@link Optional} supporting map/filter/orElse.
     */
    @Test
    void test_GetDescription_ReturnsAComposableOptional() {
        // Given
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinitionWithDescription("  Trimmed me  "));
        // When - caller-supplied transformation pipeline
        final String composed = localAccessor.getDescription().map(String::trim).filter(value -> !value.isEmpty()).orElse("<none>");
        // Then
        assertEquals("Trimmed me", composed);
    }

    /**
     * Empty-Optional consumption paths ({@code orElseGet} / {@code ifPresent}) behave as a
     * well-formed empty Optional.
     */
    @Test
    void test_GetDescription_EmptyOptionalConsumptionPaths() {
        // Given
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, new StructureDefinition());
        final AtomicBoolean consumerInvoked = new AtomicBoolean(false);
        // When
        final String fallback = localAccessor.getDescription().orElseGet(() -> "fallback");
        localAccessor.getDescription().ifPresent(value -> consumerInvoked.set(true));
        // Then
        assertEquals("fallback", fallback);
        assertFalse(consumerInvoked.get());
    }

    /**
     * Degenerate input: a {@code null} model must surface as a failure - either the constructor
     * rejects it immediately or {@code getDescription()} throws while dereferencing the field.
     * Silently returning {@link Optional#empty()} is not acceptable.
     */
    @Test
    void test_GetDescription_WithNullModel_FailsLoudly() {
        // Given
        StructureDefinitionAccessorR4B localAccessor = null;
        try {
            localAccessor = new StructureDefinitionAccessorR4B(cache, (StructureDefinition) null);
        } catch (final RuntimeException constructionFailure) {
            // Constructor rejected the argument immediately -> acceptable outcome
            assertNotNull(constructionFailure);
            return;
        }
        // When / Then
        assertNotNull(localAccessor);
        assertThrows(NullPointerException.class, localAccessor::getDescription);
    }

    /**
     * Illegal internal state: the private field {@code structureDefinition} is forced to {@code null}
     * via reflection. The method has no null-guard, hence a {@link NullPointerException} is
     * propagated and no fallback value is returned.
     */
    @Test
    void test_GetDescription_WhenInternalFieldIsForcedToNull_ThrowsNullPointerException() throws Exception {
        // Given
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinitionWithDescription("Ok"));
        final Field structureDefinitionField = StructureDefinitionAccessorR4B.class.getDeclaredField("structureDefinition");
        structureDefinitionField.setAccessible(true);
        structureDefinitionField.set(localAccessor, null);
        // When / Then
        assertThrows(NullPointerException.class, localAccessor::getDescription);
    }

    /**
     * Subtle FALSE-branch paths: the primitive element container exists but carries no value
     * (only extensions and/or an element id). HAPI's {@code hasDescription()} inspects the primitive
     * VALUE, therefore an empty Optional is returned and never an Optional holding {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("valuelessDescriptionElements")
    void test_GetDescription_WhenDescriptionElementCarriesNoValue(final String scenario, final StructureDefinition structureDefinition) {
        // Given
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // When
        final Optional<String> result = localAccessor.getDescription();
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertFalse(result.isPresent());
    }

    /**
     * Documents the only intrinsic failure mode of the TRUE branch: the code trusts
     * {@code hasDescription()} and wraps the result unconditionally, so a deliberately inconsistent
     * model surfaces as a {@link NullPointerException} instead of a misleading empty Optional.
     */
    @Test
    void test_GetDescription_WhenModelIsInconsistent_ThrowsNullPointerException() {
        // Given: a double claiming a description exists while delivering null
        final StructureDefinition inconsistent = mock(StructureDefinition.class);
        when(inconsistent.hasDescription()).thenReturn(true);
        when(inconsistent.getDescription()).thenReturn(null);
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, inconsistent);
        // When / Then: Optional.of(null) blows up - no null-guard, no fallback value
        assertThrows(NullPointerException.class, localAccessor::getDescription);
    }
}