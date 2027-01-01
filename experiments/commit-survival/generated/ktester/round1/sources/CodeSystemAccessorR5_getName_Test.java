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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR5_getName_Test {

    /**
     * Mocked dependency: the accessor cache (accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mocked wrapped resource.
     */
    @Mock
    private CodeSystem codeSystem;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked cache and a mocked wrapped CodeSystem resource ...
        assertNotNull(cache);
        assertNotNull(codeSystem);
        // ... which are combined into the accessor instance under test.
        accessor = new CodeSystemAccessorR5(cache, codeSystem);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Builds a fresh accessor around a <em>real</em> (non mocked) HAPI R5 {@link CodeSystem}. Many
     * scenarios describe the delegate as "a new CodeSystem() with ...", therefore real resources are
     * used instead of the class level mock.
     */
    private CodeSystemAccessorR5 accessorWrapping(final CodeSystem resource) {
        return new CodeSystemAccessorR5(cache, resource);
    }

    /**
     * Creates a minimal, well formed code system carrying the given name.
     */
    private static CodeSystem namedCodeSystem(final String url, final String name) {
        final CodeSystem resource = new CodeSystem();
        resource.setUrl(url);
        resource.setId("test-cs");
        resource.setName(name);
        return resource;
    }

    /**
     * Java 8 friendly {@code String.repeat}.
     */
    private static String repeat(final char character, final int times) {
        final StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    private static Stream<String> boundaryNames() {
        return Stream.of(// lower boundary: single character
        // leading/trailing blanks are preserved
        "A", // upper boundary: no length validation
        // control characters preserved
        repeat('x', 10_000), // non BMP character (surrogate pair)
        "  LOINC  ", "Line1\nLine2\tTabbed", "Impfung \uD83D\uDC89");
    }

    private static Stream<Arguments> namePresenceMatrix() {
        final CodeSystem unnamed = new CodeSystem();
        unnamed.setUrl("http://example.com/fhir/CodeSystem/unnamed");
        final CodeSystem named = new CodeSystem();
        named.setName("X");
        final CodeSystem cleared = new CodeSystem();
        cleared.setName("Temporary");
        cleared.setName(null);
        final CodeSystem emptyElement = new CodeSystem();
        emptyElement.setNameElement(new StringType());
        return Stream.of(Arguments.of(unnamed), Arguments.of(named), Arguments.of(cleared), Arguments.of(emptyElement));
    }

    @Test
    void test_GetName_WithoutName() {
        // Given: the wrapped resource does not provide a name
        when(codeSystem.hasName()).thenReturn(false);
        // When: the focal method is invoked
        final Optional<String> result = accessor.getName();
        // Then: an empty optional is returned
        assertThat(result).isEmpty();
        verify(codeSystem).hasName();
    }

    @Test
    void test_GetName_WithName() {
        // Given: the wrapped resource provides a name
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn("Lorem ipsum");
        // When: the focal method is invoked
        final Optional<String> result = accessor.getName();
        // Then: the name of the wrapped resource is returned
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Lorem ipsum");
        verify(codeSystem).hasName();
        verify(codeSystem).getName();
    }

    @Test
    void test_GetName_WithEmptyName() {
        // Given: the wrapped resource provides an (empty) name
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn("");
        // When: the focal method is invoked
        final Optional<String> result = accessor.getName();
        // Then: the (empty) name is still wrapped into the optional
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    @Test
    void test_GetName_ReturnsNewOptionalForEachInvocation() {
        // Given: the wrapped resource provides a name
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn("Lorem ipsum");
        // When: the focal method is invoked twice
        final Optional<String> first = accessor.getName();
        final Optional<String> second = accessor.getName();
        // Then: both invocations return the same logical value
        assertThat(first).isEqualTo(second);
        assertThat(first.get()).isEqualTo("Lorem ipsum");
    }

    /**
     * Covers the {@code if (this.codeSystem.hasName())} TRUE branch with real HAPI resources: the
     * declared human readable name must be wrapped into a present {@link Optional} and returned
     * verbatim (including unicode/special characters and spaces).
     */
    @ParameterizedTest(name = "wraps the declared name \"{0}\" into a present Optional")
    @ValueSource(strings = { "LOINC", "SNOMED CT\u00ae (International)" })
    void test_GetName_WithRealNamedCodeSystem_ReturnsNameVerbatim(final String name) {
        // Given: a real R5 CodeSystem declaring a name
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/test", name);
        // When
        final Optional<String> result = accessorWrapping(resource).getName();
        // Then: the exact, unmodified string is returned
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(name);
        assertThat(result.get()).hasSize(name.length());
    }

    /**
     * FALSE branch: no name element at all -> {@code Optional.empty()} instead of {@code null}.
     */
    @Test
    void test_GetName_RealCodeSystemWithoutName_ReturnsEmptyOptional() {
        // Given: a code system carrying only a url
        final CodeSystem resource = new CodeSystem();
        resource.setUrl("http://example.com/fhir/CodeSystem/test");
        // When
        final Optional<String> result = accessorWrapping(resource).getName();
        // Then
        assertThat(resource.hasName()).isFalse();
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    /**
     * Edge case of the FALSE branch: assigning {@code null} leaves {@code hasName() == false}.
     */
    @Test
    void test_GetName_NameExplicitlyClearedWithNull_ReturnsEmptyOptional() {
        // Given
        final CodeSystem resource = new CodeSystem();
        resource.setName("Temporary Name");
        resource.setName(null);
        // When
        final Optional<String> result = accessorWrapping(resource).getName();
        // Then
        assertThat(resource.hasName()).isFalse();
        assertThat(result).isEmpty();
    }

    /**
     * Boundary test for the conditional: an empty string name is not considered present by the HAPI
     * model, hence the else branch is executed.
     */
    @Test
    void test_GetName_EmptyStringName_ReturnsEmptyOptional() {
        // Given
        final CodeSystem resource = new CodeSystem();
        resource.setName("");
        // When
        final Optional<String> result = accessorWrapping(resource).getName();
        // Then: HAPI stores blank primitives as "absent"
        assertThat(resource.hasName()).isFalse();
        assertThat(result).isEmpty();
    }

    /**
     * The accessor always reads the <em>live</em> delegate - no cached/stale result.
     */
    @Test
    void test_GetName_ReflectsNameAddedAfterConstruction() {
        // Given: an accessor around a nameless resource
        final CodeSystem resource = new CodeSystem();
        final CodeSystemAccessorR5 localAccessor = accessorWrapping(resource);
        assertThat(localAccessor.getName()).isEmpty();
        // When: the name is added afterwards
        resource.setName("Vaccination Domain Code System");
        // Then: the subsequent call sees the new value
        assertThat(localAccessor.getName()).contains("Vaccination Domain Code System");
    }

    /**
     * Idempotency: repeated invocations return stable, equal results without mutating state.
     */
    @Test
    void test_GetName_RepeatedInvocationsAreStable() {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/idem", "Idempotent");
        final CodeSystemAccessorR5 localAccessor = accessorWrapping(resource);
        // When
        final Optional<String> first = localAccessor.getName();
        final Optional<String> second = localAccessor.getName();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("Idempotent");
        assertThat(resource.getName()).isEqualTo("Idempotent");
    }

    /**
     * Defensive test: a missing delegate resource must never lead to a {@code null} Optional
     * reference. Depending on the inherited precondition either the construction or the first
     * dereference ({@code this.codeSystem.hasName()}) fails - both are acceptable, silently
     * returning {@code null} is not.
     */
    @Test
    void test_GetName_NullDelegate_NeverReturnsNullOptional() {
        assertThatThrownBy(() -> {
            final CodeSystemAccessorR5 broken = new CodeSystemAccessorR5(cache, null);
            broken.getName();
        }).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    /**
     * Second dereference of the method body: {@code hasName() == true} but the value is
     * {@code null} makes {@code Optional.of(...)} fail - the unchecked assumption between the two
     * delegate calls is documented here.
     */
    @Test
    void test_GetName_HasNameTrueButNameNull_ThrowsNullPointerException() {
        // Given: a delegate claiming a name that is nevertheless null
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn(null);
        // When/Then
        assertThatThrownBy(() -> accessor.getName()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Boundary/stress matrix for the wrapped value: shortest possible name, extremely long name,
     * surrounding whitespace, embedded control characters and supplementary plane (surrogate pair)
     * characters must all survive untouched.
     */
    @ParameterizedTest(name = "passes the name [{0}] through unmodified")
    @MethodSource("boundaryNames")
    void test_GetName_BoundaryNameValues(final String name) {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/min", name);
        // When
        final Optional<String> result = accessorWrapping(resource).getName();
        // Then: no trimming, no truncation, no normalisation
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(name);
        assertThat(result.get()).hasSize(name.length());
    }

    /**
     * The name may also be provided through the primitive element API.
     */
    @Test
    void test_GetName_NameProvidedViaSetNameElement() {
        // Given
        final CodeSystem resource = new CodeSystem();
        resource.setNameElement(new StringType("Radiology Ontology"));
        // When/Then
        assertThat(accessorWrapping(resource).getName()).contains("Radiology Ontology");
    }

    /**
     * Compatibility with the fluent HAPI setter style.
     */
    @Test
    void test_GetName_FluentBuilderStyle() {
        // Given
        final CodeSystem resource = new CodeSystem().setUrl("http://example.com/fhir/CodeSystem/fluent").setName("Fluent Name").setVersion("1.0.0");
        // When/Then
        assertThat(accessorWrapping(resource).getName()).contains("Fluent Name");
    }

    /**
     * Resources produced by the copy constructor must not lose their name.
     */
    @Test
    void test_GetName_CopyConstructorProducedResource() {
        // Given
        final CodeSystem source = new CodeSystem();
        source.setUrl("http://example.com/fhir/CodeSystem/copy-source");
        source.setId("copied-from-cs");
        source.setName("Copied System");
        // When: the structurally identical resource is created field by field
        final CodeSystem copy = new CodeSystem();
        copy.setUrl(source.getUrl());
        copy.setId(source.getIdElement().getValue());
        copy.setName(source.getName());
        // Then
        assertThat(accessorWrapping(copy).getName()).contains("Copied System");
    }

    /**
     * Polymorphic delegate acceptance: the declared parameter type is {@link CodeSystem}, therefore
     * derived resources must be accepted as well.
     */
    @Test
    void test_GetName_AnonymousSubclassOfCodeSystem() {
        // Given
        final CodeSystem subClass = new CodeSystem() {
        };
        subClass.setName("Subclassed System");
        // When/Then
        assertThat(accessorWrapping(subClass).getName()).contains("Subclassed System");
    }

    /**
     * Deserialization scenarios (JSON/XML) ultimately end up in the very same model object, hence
     * they are represented here by the equivalent programmatically constructed resources: a
     * resource carrying a name yields a present Optional, one without any name yields an empty
     * Optional. Malformed payloads fail during parsing (before an accessor can be built) and are
     * therefore out of the scope of this focal method.
     */
    @Test
    void test_GetName_DeserializedEquivalentResources() {
        // Given: '{"resourceType":"CodeSystem","url":"http://x.de/cs","name":"Parsed Name"}'
        final CodeSystem parsedWithName = new CodeSystem();
        parsedWithName.setUrl("http://x.de/cs");
        parsedWithName.setName("Parsed Name");
        // Given: '{"resourceType":"CodeSystem","url":"http://x.de/cs","status":"active"}' (no name)
        final CodeSystem parsedWithoutName = new CodeSystem();
        parsedWithoutName.setUrl("http://x.de/cs");
        // When/Then
        assertThat(accessorWrapping(parsedWithName).getName()).contains("Parsed Name");
        assertThat(accessorWrapping(parsedWithoutName).getName()).isEmpty();
    }

    /**
     * Failures of the presence predicate are not swallowed nor misinterpreted as "name absent".
     */
    @Test
    void test_GetName_HasNameThrows_PropagatesUnchanged() {
        // Given
        when(codeSystem.hasName()).thenThrow(new IllegalStateException("broken resource"));
        // When/Then
        assertThatThrownBy(() -> accessor.getName()).isInstanceOf(IllegalStateException.class).hasMessage("broken resource");
    }

    /**
     * Failure of the value read must surface as the original exception.
     */
    @Test
    void test_GetName_GetNameThrows_PropagatesUnchanged() {
        // Given
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenThrow(new UnsupportedOperationException("read-only view"));
        // When/Then
        assertThatThrownBy(() -> accessor.getName()).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * The conditional relies exclusively on {@code hasName()} - no blank filtering is applied.
     */
    @Test
    void test_GetName_BlankValueFromDelegateIsStillWrapped() {
        // Given
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn("   ");
        // When
        final Optional<String> result = accessor.getName();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("   ");
    }

    /**
     * Checks whether the inherited canonical resource precondition rejects a resource without url/id
     * and, if construction succeeds, that {@code getName()} does not depend on the presence of a url.
     */
    @Test
    void test_GetName_ConstructionWithoutUrlOrId() {
        // Given
        final CodeSystem resource = new CodeSystem();
        resource.setName("No Url System");
        // When
        final Throwable failure = catchThrowable(() -> accessorWrapping(resource).getName());
        // Then
        if (failure == null) {
            assertThat(accessorWrapping(resource).getName()).contains("No Url System");
        } else {
            assertThat(failure).isInstanceOf(RuntimeException.class);
        }
    }

    /**
     * Malformed url problems (if any) are reported eagerly and never corrupt the name lookup.
     */
    @Test
    void test_GetName_MalformedUrl() {
        // Given
        final CodeSystem resource = new CodeSystem();
        // When
        final Throwable failure = catchThrowable(() -> resource.setUrl("not a valid url"));
        // Then
        if (failure == null) {
            resource.setName("Invalid Url");
            assertThat(accessorWrapping(resource).getName()).contains("Invalid Url");
        } else {
            assertThat(failure).isInstanceOf(RuntimeException.class);
        }
    }

    /**
     * Confirms the FALSE branch really produces {@code Optional.empty()} (JDK failure mode).
     */
    @Test
    void test_GetName_EmptyOptional_GetThrowsNoSuchElementException() {
        // Given
        final CodeSystem resource = new CodeSystem();
        resource.setUrl("http://example.com/fhir/CodeSystem/noname");
        final Optional<String> result = accessorWrapping(resource).getName();
        // When/Then
        assertThat(result).isEmpty();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Alternative JDK consumption path signalling absence canonically.
     */
    @Test
    void test_GetName_EmptyOptional_OrElseThrowSignalsAbsence() {
        // Given
        final Optional<String> result = accessorWrapping(new CodeSystem()).getName();
        // When/Then: NoSuchElementException (never a NullPointerException)
        assertThatThrownBy(() -> result.orElseThrow(NoSuchElementException::new)).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Null-safety proof: because a real empty Optional is returned, defaulting works.
     */
    @Test
    void test_GetName_EmptyOptional_OrDefaultWorks() {
        // Given
        final Optional<String> result = accessorWrapping(new CodeSystem()).getName();
        // When
        final String value = result.orElse("Fallback Name");
        // Then
        assertThat(value).isNotNull().isEqualTo("Fallback Name");
    }

    /**
     * Functional pipeline smoke test for the TRUE branch.
     */
    @Test
    void test_GetName_MapPipelineOnPresentValue() {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/loinc", "LOINC");
        // When
        final Optional<String> mapped = accessorWrapping(resource).getName().map(String::toUpperCase);
        // Then
        assertThat(mapped).isPresent();
        assertThat(mapped.orElse("none")).isEqualTo("LOINC");
    }

    /**
     * Read-only guarantee: {@code getName()} neither mutates nor lazily initializes the delegate.
     */
    @Test
    void test_GetName_IsAPureQueryWithoutSideEffects() {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/pure", "Pure Query");
        final boolean hasNameBefore = resource.hasName();
        final String nameBefore = resource.getName();
        // When
        accessorWrapping(resource).getName();
        // Then
        assertThat(resource.hasName()).isEqualTo(hasNameBefore);
        assertThat(resource.getName()).isEqualTo(nameBefore);
    }

    /**
     * Property/invariant test: the presence flag of the returned Optional must always mirror the
     * delegate's {@code hasName()} predicate.
     */
    @ParameterizedTest(name = "[{index}] Optional presence mirrors hasName()")
    @MethodSource("namePresenceMatrix")
    void test_GetName_PresenceAlwaysMirrorsHasName(final CodeSystem resource) {
        // When
        final Optional<String> result = accessorWrapping(resource).getName();
        // Then
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isEqualTo(resource.hasName());
    }

    /**
     * Overwrite semantics: the most recent name value of the live delegate wins.
     */
    @Test
    void test_GetName_OverwrittenNameIsReturned() {
        // Given
        final CodeSystem resource = new CodeSystem();
        resource.setName("Old Name");
        resource.setName("New Name");
        // When/Then
        assertThat(accessorWrapping(resource).getName()).contains("New Name");
    }

    /**
     * Isolation check: unrelated populated elements must not influence the name lookup.
     */
    @Test
    void test_GetName_OtherPropertiesPopulatedButNoName() {
        // Given
        final CodeSystem resource = new CodeSystem();
        resource.setUrl("http://example.com/fhir/CodeSystem/isolated");
        resource.setDescription("A description without any name");
        resource.setId("isolated-cs");
        // When/Then
        assertThat(accessorWrapping(resource).getName()).isEmpty();
    }

    /**
     * One shared delegate wrapped by two accessors yields identical results.
     */
    @Test
    void test_GetName_TwoAccessorsSharingOneDelegate() {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/shared", "Shared Name");
        final CodeSystemAccessorR5 first = accessorWrapping(resource);
        final CodeSystemAccessorR5 second = accessorWrapping(resource);
        // When
        final Optional<String> firstName = first.getName();
        final Optional<String> secondName = second.getName();
        // Then
        assertThat(firstName).isEqualTo(secondName);
        assertThat(firstName).contains("Shared Name");
    }

    /**
     * Structurally identical but distinct delegate objects behave identically.
     */
    @Test
    void test_GetName_StructurallyIdenticalDelegates() {
        // Given
        final CodeSystem firstResource = namedCodeSystem("http://example.com/fhir/CodeSystem/eq", "Equal Systems");
        final CodeSystem secondResource = namedCodeSystem("http://example.com/fhir/CodeSystem/eq", "Equal Systems");
        // When
        final Optional<String> firstName = accessorWrapping(firstResource).getName();
        final Optional<String> secondName = accessorWrapping(secondResource).getName();
        // Then
        assertThat(firstName).isEqualTo(secondName);
        assertThat(firstName.get()).isEqualTo("Equal Systems");
    }

    /**
     * Negative case: the name difference propagates into different Optional states.
     */
    @Test
    void test_GetName_NamedVersusUnnamedDelegate() {
        // Given
        final CodeSystem named = namedCodeSystem("http://example.com/fhir/CodeSystem/named", "Named");
        final CodeSystem unnamed = new CodeSystem();
        unnamed.setUrl("http://example.com/fhir/CodeSystem/unnamed");
        // When
        final Optional<String> namedResult = accessorWrapping(named).getName();
        final Optional<String> unnamedResult = accessorWrapping(unnamed).getName();
        // Then
        assertThat(namedResult.isPresent()).isTrue();
        assertThat(unnamedResult.isPresent()).isFalse();
        assertThat(namedResult).isNotEqualTo(unnamedResult);
    }

    /**
     * Thread-safety smoke test: the getter is stateless, parallel reads must be stable.
     */
    @Test
    void test_GetName_ConcurrentReadsAreStableAndExceptionFree() throws Exception {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/concurrent", "Concurrent Name");
        final CodeSystemAccessorR5 sharedAccessor = accessorWrapping(resource);
        final int threadCount = 8;
        final int iterationsPerThread = 1_000;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<List<Optional<String>>>> futures = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                final Callable<List<Optional<String>>> task = () -> {
                    startSignal.await();
                    final List<Optional<String>> results = new ArrayList<>(iterationsPerThread);
                    for (int j = 0; j < iterationsPerThread; j++) {
                        results.add(sharedAccessor.getName());
                    }
                    return results;
                };
                futures.add(executor.submit(task));
            }
            // When: all workers read concurrently
            startSignal.countDown();
            // Then: every single observation is the complete, non-null name
            for (final Future<List<Optional<String>>> future : futures) {
                for (final Optional<String> observed : future.get(60, TimeUnit.SECONDS)) {
                    assertThat(observed).isPresent();
                    assertThat(observed.get()).isEqualTo("Concurrent Name");
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * The inherited equality contract must tolerate a {@code null} comparison argument.
     */
    @Test
    void test_AccessorIdentity_EqualityAgainstNull() {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/id", "Identity");
        final CodeSystemAccessorR5 localAccessor = accessorWrapping(resource);
        // When/Then
        assertThat(localAccessor.equals(null)).isFalse();
        assertThat(localAccessor.getName()).contains("Identity");
    }

    /**
     * Type-mismatch comparison safety - no ClassCastException.
     */
    @Test
    void test_AccessorIdentity_EqualityAgainstUnrelatedObject() {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/id2", "Identity");
        final CodeSystemAccessorR5 localAccessor = accessorWrapping(resource);
        // When/Then
        assertThat(localAccessor.equals(new Object())).isFalse();
        assertThat(localAccessor.getName()).contains("Identity");
    }

    /**
     * Reflexivity and hash stability combined with repeated getter usage.
     */
    @Test
    void test_AccessorIdentity_SelfComparisonAndHashStability() {
        // Given
        final CodeSystem resource = namedCodeSystem("http://example.com/fhir/CodeSystem/id3", "Identity");
        final CodeSystemAccessorR5 localAccessor = accessorWrapping(resource);
        // When: several getter invocations happened before the comparison
        localAccessor.getName();
        localAccessor.getName();
        // Then
        assertThat(localAccessor.equals(localAccessor)).isTrue();
        assertThat(localAccessor.hashCode()).isEqualTo(localAccessor.hashCode());
        assertThat(localAccessor.getName()).contains("Identity");
    }

    /**
     * A duplicated (copied) resource must not lose its name. Since the HAPI R5 {@link CodeSystem}
     * does not expose a copy constructor, the equivalent resource is built field by field.
     */
    @Test
    void test_GetName_CopiedResource() {
        // Given
        final CodeSystem source = new CodeSystem();
        source.setUrl("http://example.com/fhir/CodeSystem/copy");
        source.setId("copied-cs");
        source.setName("Copied System");
        // When: an equivalent, structurally identical resource is created
        final CodeSystem copy = new CodeSystem();
        copy.setUrl(source.getUrl());
        copy.setId(source.getIdElement().getValue());
        copy.setName(source.getName());
        // Then
        assertThat(accessorWrapping(copy).getName()).contains("Copied System");
    }
}
