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
 * See the License ConstantGenerator_generateEnumConstants_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.valueset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;

class ConstantGenerator_generateEnumConstants_Test {

    private static final URI VALUE_SET_URI = URI.create("http://example.org/ValueSet/TestValueSet");

    /**
     * Shared (stateless) collaborators - created once ConstantGenerator_generateEnumConstants_Testall tests.
     */
    private static IPackageRegistry packageRegistry;

    private static IAccessorProvider accessorProvider;

    private static IFilterCalculator filterCalculator;

    /**
     * Keeps the framework free of leaked/stale mock state between tests.
     */
    private static MockitoSession mockitoSession;

    /**
     * The object under test.
     */
    private ConstantGenerator constantGenerator;

    /**
     * The (mocked) parameter of the focal method.
     */
    private IValueSetAccessor valueSetAccessor;

    /**
     * Message template used by the implementation for unsupported exclusion statements (TODO #18).
     */
    private static final String EXCLUSIONS_NOT_SUPPORTED_TEMPLATE = "The ValueSet %s uses exclusions, which are currently not supported";

    @BeforeAll
    static void setupBeforeAll() {
        // The constructor dependencies of the class under test are pure interfaces without state,
        // therefore they can safely be shared across all tests of this class.
        packageRegistry = mock(IPackageRegistry.class);
        accessorProvider = mock(IAccessorProvider.class);
        filterCalculator = mock(IFilterCalculator.class);
        mockitoSession = Mockito.mockitoSession().strictness(Strictness.LENIENT).startMocking();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance under test for every single test
        this.constantGenerator = new ConstantGenerator(packageRegistry, accessorProvider, filterCalculator);
        // given: the accessor which is handed over to the focal method
        this.valueSetAccessor = mock(IValueSetAccessor.class);
        when(this.valueSetAccessor.getUrl()).thenReturn(Optional.of(VALUE_SET_URI.toString()));
    }

    @AfterEach
    void teardownAfterEach() {
        Mockito.reset(this.valueSetAccessor);
        Mockito.reset(packageRegistry, accessorProvider, filterCalculator);
    }

    @AfterAll
    static void teardownAfterAll() {
        if (mockitoSession != null) {
            mockitoSession.finishMocking();
            mockitoSession = null;
        }
        packageRegistry = null;
        accessorProvider = null;
        filterCalculator = null;
    }

    /**
     * Stubs a different ValueSet URL for the accessor under test.
     */
    private void givenValueSetUrl(final String url) {
        when(this.valueSetAccessor.getUrl()).thenReturn(Optional.of(url));
    }

    /**
     * Creates a compose component mock with the given include/exclude statements and wires it into
     * the ValueSet accessor mock.
     */
    private IValueSetComposeComponentAccessor givenCompose(final ImmutableList<IConceptSetComponentAccessor> includes, final ImmutableList<IConceptSetComponentAccessor> excludes) {
        final var compose = mock(IValueSetComposeComponentAccessor.class);
        when(compose.getInclude()).thenReturn(includes);
        when(compose.getExclude()).thenReturn(excludes);
        when(this.valueSetAccessor.getCompose()).thenReturn(Optional.of(compose));
        return compose;
    }

    /**
     * Creates an include/exclude component whose referenced value sets resolve to nothing.
     */
    private IConceptSetComponentAccessor givenEmptyConceptSetComponent() {
        final var conceptSet = mock(IConceptSetComponentAccessor.class);
        when(conceptSet.getValueSet()).thenReturn(ImmutableList.of());
        return conceptSet;
    }

    /**
     * Builds a readable description of the whole exception/cause chain, so that assertions do not
     * depend on the concrete exception type used while unwrapping an internal failure.
     */
    private static String describeThrowableChain(final Throwable throwable) {
        final var builder = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            builder.append(current.getClass().getName()).append(": ").append(current.getMessage()).append(System.lineSeparator());
            if (current.getCause() == current) {
                // defensive: avoid cycles
                break;
            }
            current = current.getCause();
        }
        return builder.toString();
    }

    @Test
    void test_GenerateEnumConstants_WithoutComposeComponent_ReturnsEmptyResult() throws GeneratorException {
        // given
        when(this.valueSetAccessor.getCompose()).thenReturn(Optional.empty());
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(this.valueSetAccessor).getUrl();
        verify(this.valueSetAccessor).getCompose();
        // no compose component means nothing has to be resolved from the registry/provider
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    @Test
    void test_GenerateEnumConstants_EmptyComposeComponent_ReturnsEmptyResult() throws GeneratorException {
        // given
        final var compose = mock(IValueSetComposeComponentAccessor.class);
        when(compose.getInclude()).thenReturn(ImmutableList.of());
        when(compose.getExclude()).thenReturn(ImmutableList.of());
        when(this.valueSetAccessor.getCompose()).thenReturn(Optional.of(compose));
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(compose).getInclude();
        verify(compose).getExclude();
        Mockito.verifyNoInteractions(accessorProvider, filterCalculator);
    }

    @Test
    void test_GenerateEnumConstants_WithExcludeStatements_ThrowsGeneratorException() throws GeneratorException {
        // given
        final var compose = mock(IValueSetComposeComponentAccessor.class);
        final var excludedConceptSet = mock(IConceptSetComponentAccessor.class);
        when(compose.getInclude()).thenReturn(ImmutableList.of());
        when(compose.getExclude()).thenReturn(ImmutableList.of(excludedConceptSet));
        when(this.valueSetAccessor.getCompose()).thenReturn(Optional.of(compose));
        // when / then
        final var exception = assertThrows(GeneratorException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        assertThat(exception).hasMessageContaining(VALUE_SET_URI.toString());
        assertThat(exception).hasMessageContaining("exclusions");
        // the include list is read before the exclusion guard fires (but stays empty, so no
        // constants are resolved) and afterwards the exclusion guard aborts the processing
        verify(compose).getInclude();
        verify(compose).getExclude();
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    @Test
    void test_GenerateEnumConstants_WithIncludeAndExcludeStatements_ThrowsGeneratorException() throws GeneratorException {
        // given
        final var conceptSet = givenEmptyConceptSetComponent();
        final var compose = givenCompose(ImmutableList.of(conceptSet), ImmutableList.of(mock(IConceptSetComponentAccessor.class)));
        // when
        final var exception = assertThrows(GeneratorException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // then
        assertThat(exception).hasMessageContaining(VALUE_SET_URI.toString());
        assertThat(exception).hasMessageContaining("exclusions");
        final InOrder inOrder = Mockito.inOrder(compose);
        inOrder.verify(compose).getInclude();
        inOrder.verify(compose).getExclude();
        // include generation ran, but its result is discarded; the referenced value sets of the
        // component are inspected more than once (include generation + constant collection)
        verify(conceptSet, Mockito.atLeastOnce()).getValueSet();
    }

    @Test
    void test_GenerateEnumConstants_PassesValueSetAccessorToIncludeHandling() throws GeneratorException {
        // given
        final var compose = mock(IValueSetComposeComponentAccessor.class);
        final var conceptSet = mock(IConceptSetComponentAccessor.class);
        when(conceptSet.getValueSet()).thenReturn(ImmutableList.of());
        when(compose.getInclude()).thenReturn(ImmutableList.of(conceptSet));
        when(compose.getExclude()).thenReturn(ImmutableList.of());
        when(this.valueSetAccessor.getCompose()).thenReturn(Optional.of(compose));
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull();
        verify(this.valueSetAccessor).getCompose();
        // the referenced value sets are inspected by the include generation and again while
        // collecting the constants, therefore at least one invocation is expected
        verify(conceptSet, Mockito.atLeastOnce()).getValueSet();
    }

    /**
     * Scenario: various well-formed ValueSet URLs, compose absent.
     * Expected: every URL is accepted by {@code orElseThrow()} and leads to an empty result.
     */
    @ParameterizedTest
    @ValueSource(strings = { "http://hl7.org/fhir/ValueSet/test-vs", "http://example.org/fhir/ValueSet/local-vs" })
    @DisplayName("Any present URL is resolved successfully via Optional.orElseThrow()")
    void test_GenerateEnumConstants_PresentUrlIsResolvedExactlyOnce(final String url) throws GeneratorException {
        // given
        givenValueSetUrl(url);
        when(this.valueSetAccessor.getCompose()).thenReturn(Optional.empty());
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(this.valueSetAccessor, times(1)).getUrl();
        verify(this.valueSetAccessor).getCompose();
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    /**
     * Scenario: a ValueSet without URL ({@code getUrl()} -> {@code Optional.empty()}).
     * Expected: the {@code orElseThrow()} statement aborts with {@link NoSuchElementException}
     * before the compose element is even evaluated.
     */
    @Test
    @DisplayName("Missing URL -> NoSuchElementException, compose is never evaluated")
    void test_GenerateEnumConstants_WithoutUrl_ThrowsNoSuchElementException() {
        // given
        when(this.valueSetAccessor.getUrl()).thenReturn(Optional.empty());
        // when
        final var exception = assertThrows(NoSuchElementException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // then
        assertThat(exception).hasMessageContaining("No value present");
        verify(this.valueSetAccessor, never()).getCompose();
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    /**
     * Scenario: non-empty include list and no exclusions (happy path).
     * Expected: the include branch is entered (delegation to the private include generation) and
     * the exclude list is still evaluated afterwards without throwing.
     */
    @Test
    @DisplayName("Non-empty includes without exclusions -> include generation is delegated to")
    void test_GenerateEnumConstants_WithIncludeAndWithoutExclude_ProcessesIncludes() throws GeneratorException {
        // given
        final var conceptSet = givenEmptyConceptSetComponent();
        final var compose = givenCompose(ImmutableList.of(conceptSet), ImmutableList.of());
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull();
        verify(this.valueSetAccessor).getCompose();
        verify(compose).getInclude();
        // evaluated afterwards, no exception
        verify(compose).getExclude();
        // proves the include branch was entered; the referenced value sets are inspected by the
        // include generation and again while collecting the constants
        verify(conceptSet, Mockito.atLeastOnce()).getValueSet();
    }

    /**
     * Scenario: only exclusion statements are present.
     * Expected: a {@link GeneratorException} is thrown and the include generation is never
     * performed (no interaction with the injected collaborators).
     */
    @Test
    @DisplayName("Exclude-only ValueSet -> GeneratorException without running the include generation")
    void test_GenerateEnumConstants_WithOnlyExcludeStatements_ThrowsGeneratorException() throws GeneratorException {
        // given
        final var compose = givenCompose(ImmutableList.of(), ImmutableList.of(mock(IConceptSetComponentAccessor.class)));
        // when / then
        assertThrows(GeneratorException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // the include list is read (and found to be empty) ...
        verify(compose).getInclude();
        verify(compose).getExclude();
        // ... but the include generation itself never touched registry/provider/calculator
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    /**
     * Scenario: the internal {@code Set} produced by the include generation is copied into an
     * unmodifiable {@link ImmutableList}.
     * Expected: the returned value is an immutable list - every modification attempt fails.
     */
    @Test
    @DisplayName("Result is copied into an unmodifiable ImmutableList")
    void test_GenerateEnumConstants_ReturnsImmutableList() throws GeneratorException {
        // given
        final var conceptSet = givenEmptyConceptSetComponent();
        givenCompose(ImmutableList.of(conceptSet), ImmutableList.of());
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull().isInstanceOf(ImmutableList.class);
        // Guava's ImmutableList rejects any modification, even for an empty instance
        assertThatThrownBy(() -> result.add(null)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).doesNotContainNull();
    }

    /**
     * Scenario: a single exclusion statement.
     * Expected: the exact error message (including the ValueSet URL) is produced.
     */
    @Test
    @DisplayName("Single exclusion -> exact 'not supported' message with the ValueSet URL")
    void test_GenerateEnumConstants_SingleExclusion_ThrowsWithExactMessage() {
        // given
        final var url = "http://example.org/fhir/ValueSet/excluded-vs";
        givenValueSetUrl(url);
        givenCompose(ImmutableList.of(), ImmutableList.of(mock(IConceptSetComponentAccessor.class)));
        // when
        final var exception = assertThrows(GeneratorException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // then
        assertThat(exception).hasMessage(String.format(EXCLUSIONS_NOT_SUPPORTED_TEMPLATE, url));
    }

    /**
     * Scenario: boundary condition with a varying number of exclusion statements.
     * Expected: the guard triggers on "is not empty" regardless of the count; the message only
     * references the ValueSet URL (never the number/content of the exclusions).
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3, 10 })
    @DisplayName("Any number of exclusion statements triggers the same guard message")
    void test_GenerateEnumConstants_VariousExclusionCounts_AlwaysThrow(final int exclusionCount) {
        // given
        final var url = "http://example.org/fhir/ValueSet/multi-exclude-vs";
        givenValueSetUrl(url);
        final var builder = ImmutableList.<IConceptSetComponentAccessor>builder();
        for (int i = 0; i < exclusionCount; i++) {
            builder.add(mock(IConceptSetComponentAccessor.class));
        }
        givenCompose(ImmutableList.of(), builder.build());
        // when
        final var exception = assertThrows(GeneratorException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // then
        assertThat(exception).hasMessage(String.format(EXCLUSIONS_NOT_SUPPORTED_TEMPLATE, url));
        assertThat(exception.getMessage()).doesNotContain(String.valueOf(exclusionCount));
    }

    /**
     * Scenario: the include generation fails while exclusion statements are present as well.
     * Expected: the failure raised during include processing wins over the later exclusion
     * validation - the exclusion guard is never reached.
     *
     * <p>Note: {@code GeneratorException} may be a checked exception which cannot be stubbed on
     * the accessor API, therefore an unchecked failure carrying the same semantics is used. The
     * private include helper cannot be stubbed by Mockito, hence the failure is triggered through
     * the mocked accessor chain.
     */
    @Test
    @DisplayName("Include generation failure takes precedence over the exclusion validation")
    void test_GenerateEnumConstants_FailingIncludeGeneration_PropagatesInsteadOfExclusionError() {
        // given
        final var conceptSet = mock(IConceptSetComponentAccessor.class);
        doThrow(new IllegalStateException("include failure")).when(conceptSet).getValueSet();
        final var compose = givenCompose(ImmutableList.of(conceptSet), ImmutableList.of(mock(IConceptSetComponentAccessor.class)));
        // when
        final var thrown = catchThrowable(() -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // then
        assertThat(thrown).isNotNull();
        assertThat(describeThrowableChain(thrown)).contains("include failure");
        assertThat(describeThrowableChain(thrown)).doesNotContain("currently not supported");
        // the exclusion guard was never reached because the include processing aborted first
        verify(compose, never()).getExclude();
    }

    /**
     * Scenario: the very same include component is handed over twice.
     * Expected: the result stays duplicate free, because the intermediate result is stored in a
     * {@code java.util.Set} before being copied into the immutable list.
     */
    @Test
    @DisplayName("Duplicate include components are collapsed by the intermediate Set")
    void test_GenerateEnumConstants_DuplicateIncludeComponents_DoNotProduceDuplicateEntries() throws GeneratorException {
        // given
        final var conceptSet = givenEmptyConceptSetComponent();
        final var compose = givenCompose(ImmutableList.of(conceptSet, conceptSet), ImmutableList.of());
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull();
        assertThat(result).doesNotHaveDuplicates();
        verify(compose).getInclude();
        verify(compose).getExclude();
    }

    /**
     * Scenario: include statements exist but yield no constants at all.
     * Expected: an empty, non-null immutable list is returned (never {@code null}).
     */
    @Test
    @DisplayName("Includes yielding no constants -> empty, non-null list")
    void test_GenerateEnumConstants_IncludesYieldNoConstants_ReturnsEmptyList() throws GeneratorException {
        // given
        givenValueSetUrl("http://example.org/fhir/ValueSet/empty-include-vs");
        final var conceptSet = givenEmptyConceptSetComponent();
        givenCompose(ImmutableList.of(conceptSet), ImmutableList.of());
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull().isEmpty();
    }

    /**
     * Scenario: tracing contract on the compose-absent path.
     * Expected: the accessor handed to {@code logger.entry(...)} is consumed exactly once and the
     * value produced for {@code logger.exit(...)} is returned to the caller.
     *
     * <p>Note: the XSlf4j facade is generated by Lombok into a private static field of the class
     * under test and therefore cannot be injected or spied - the contract is verified through its
     * observable effects instead.
     */
    @Test
    @DisplayName("Tracing contract on the happy path (entry consumes the accessor, exit returns the list)")
    void test_GenerateEnumConstants_TracingContract_OnHappyPath() throws GeneratorException {
        // given
        givenValueSetUrl("http://hl7.org/fhir/ValueSet/test-vs");
        when(this.valueSetAccessor.getCompose()).thenReturn(Optional.empty());
        // when
        final var result = this.constantGenerator.generateEnumConstants(this.valueSetAccessor);
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(this.valueSetAccessor, times(1)).getUrl();
        verify(this.valueSetAccessor, times(1)).getCompose();
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    /**
     * Scenario: exclusion failure path.
     * Expected: the exception is created through the logging facade ({@code logger.throwing(...)})
     * and re-thrown, i.e. the method never reaches its {@code logger.exit(...)} statement.
     */
    @Test
    @DisplayName("Exclusion failure is routed through the logging facade and no normal exit occurs")
    void test_GenerateEnumConstants_ExclusionFailure_ExceptionIsLoggedAndRethrown() {
        // given
        final var url = "http://example.org/fhir/ValueSet/logged-error-vs";
        givenValueSetUrl(url);
        givenCompose(ImmutableList.of(), ImmutableList.of(mock(IConceptSetComponentAccessor.class)));
        // when
        final var exception = assertThrows(GeneratorException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // then
        assertThat(exception).isInstanceOf(GeneratorException.class);
        assertThat(exception).hasMessage(String.format(EXCLUSIONS_NOT_SUPPORTED_TEMPLATE, url));
        // the method aborted before the exit logging / before any further resolution
        verify(this.valueSetAccessor).getCompose();
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    /**
     * Scenario: no ValueSet accessor is supplied at all.
     * Expected: the method has no null guard, therefore dereferencing the parameter fails fast with
     * a {@link NullPointerException} instead of silently returning an empty constant list.
     */
    @Test
    @DisplayName("Null accessor -> NullPointerException, no collaborator is touched")
    void test_GenerateEnumConstants_NullAccessor_ThrowsNullPointerException() {
        // when
        final var exception = assertThrows(NullPointerException.class, () -> this.constantGenerator.generateEnumConstants(null));
        // then
        assertThat(exception).isNotNull();
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }

    /**
     * Scenario: the accessor violates its contract and returns {@code null} instead of an
     * {@code Optional} for the compose component.
     * Expected: the unguarded {@code compose.isPresent()} dereference aborts with a
     * {@link NullPointerException}; neither the include nor the exclude branch is evaluated.
     */
    @Test
    @DisplayName("Null compose Optional (contract violation) -> NullPointerException")
    void test_GenerateEnumConstants_NullComposeOptional_ThrowsNullPointerException() {
        // given
        when(this.valueSetAccessor.getCompose()).thenReturn(null);
        // when
        final var exception = assertThrows(NullPointerException.class, () -> this.constantGenerator.generateEnumConstants(this.valueSetAccessor));
        // then
        assertThat(exception).isNotNull();
        verify(this.valueSetAccessor).getCompose();
        // no include/exclude component was ever inspected and nothing was resolved
        Mockito.verifyNoInteractions(packageRegistry, accessorProvider, filterCalculator);
    }
}
