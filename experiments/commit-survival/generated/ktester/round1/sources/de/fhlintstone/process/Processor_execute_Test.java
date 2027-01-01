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
package de.fhlintstone.process;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import de.fhlintstone.generator.valueset.IValueSetGenerator;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.PackageSourceConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.io.File;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import de.fhlintstone.packages.PackageFileException;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import javax.inject.Named;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class Processor_execute_Test {

    @Mock
    IContextProvider contextProvider;

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IDependencyGraphBuilder dependencyGraphBuilder;

    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    @Mock
    IValueSetGenerator valueSetGenerator;

    @Mock
    ITypeInformationBuilder typeInformationBuilder;

    @Mock
    IStructureDefinitionGenerator structureDefinitionGenerator;

    @Mock
    IDependencyGraph dependencyGraph;

    @Mock
    IDependencyNode dependencyNode;

    private IProcessor processor;

    /**
     * The single package source of the fixture configuration.
     */
    private PackageSourceConfiguration packageSource;

    /**
     * The single value set enum configuration of the fixture configuration.
     */
    private ValueSetEnumConfiguration valueSetEnum;

    /**
     * The canonical URI of the value set referenced by {@link #valueSetEnum}.
     */
    private URI valueSetUri;

    /**
     * Creates the mocked collaborators (handled by {@link MockitoExtension}) and wires them
     * into the object under test through its public constructor.
     */
    @BeforeEach
    void setupBeforeEach() {
        this.processor = new Processor(this.contextProvider, this.packageRegistry, this.dependencyGraphBuilder, this.generatedTypeNameRegistry, this.valueSetGenerator, this.typeInformationBuilder, this.structureDefinitionGenerator);
    }

    /**
     * Releases the reference to the object under test so that no state leaks between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        this.processor = null;
    }

    /**
     * Creates a fully valid configuration whose dependency graph contains exactly one node.
     *
     * @return a fully stubbed {@link ProcessConfiguration}
     * @throws AmbiguousResourceURIException if the value set resource cannot be stubbed
     */
//     private ProcessConfiguration createValidConfiguration() throws AmbiguousResourceURIException {
//         // ---- package source ----
//         final var sourceFile = mock(File.class);
//         this.packageSource = mock(PackageSourceConfiguration.class);
//         lenient().when(this.packageSource.getSourceFile()).thenReturn(Optional.of(sourceFile));
//         // ---- value set enum ----
//         this.valueSetUri = mock(URI.class);
//         this.valueSetEnum = mock(ValueSetEnumConfiguration.class);
//         lenient().when(this.valueSetEnum.getValueSet()).thenReturn(this.valueSetUri);
//         final var valueSet = mock(IBaseResource.class);
//         lenient().when(this.packageRegistry.getUniqueResource(this.valueSetUri)).thenReturn(Optional.of(valueSet));
//         // ---- configuration ----
//         final var configuration = mock(ProcessConfiguration.class);
//         lenient().when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
//         lenient().when(configuration.getPackageSources()).thenReturn(ImmutableList.of(this.packageSource));
//         lenient().when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetEnum));
//         lenient().when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
//         // ---- dependency resolution ----
//         lenient().when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
//         lenient().when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
//         lenient().when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.copyOf(nodes));
//         lenient().when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.copyOf(nodes));
//         lenient().when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());
//         return configuration;
//     }

    /**
     * Builds a fully valid, mocked {@link ProcessConfiguration} and wires every collaborator so
     * that {@link IProcessor#execute(ProcessConfiguration)} can run through all of its pipeline
     * stages without running into missing stub data.
     * <p>
     * All stubbings are declared <em>lenient</em> on purpose: the very same fixture is reused by
     * the failure tests below, which intentionally abort the pipeline before the later stages are
     * reached and therefore never consume the stubbings of those stages.
     *
     * @param nodes the nodes the dependency graph is expected to contain
     * @return a fully stubbed configuration
     * @throws AmbiguousResourceURIException if the value set resource cannot be stubbed
     */
//     private ProcessConfiguration createValidConfiguration(final List<IDependencyNode> nodes) throws AmbiguousResourceURIException {
//         // ---- package source ----
//         final var sourceFile = mock(File.class);
//         this.packageSource = mock(PackageSourceConfiguration.class);
//         lenient().when(this.packageSource.getSourceFile()).thenReturn(Optional.of(sourceFile));
//         // ---- value set enum ----
//         this.valueSetUri = mock(URI.class);
//         this.valueSetEnum = mock(ValueSetEnumConfiguration.class);
//         lenient().when(this.valueSetEnum.getValueSet()).thenReturn(this.valueSetUri);
//         final var valueSet = mock(IBaseResource.class);
//         lenient().when(this.packageRegistry.getUniqueResource(this.valueSetUri)).thenReturn(Optional.of(valueSet));
//         // ---- configuration ----
//         final var configuration = mock(ProcessConfiguration.class);
//         lenient().when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
//         lenient().when(configuration.getPackageSources()).thenReturn(ImmutableList.of(this.packageSource));
//         lenient().when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetEnum));
//         lenient().when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
//         // ---- dependency resolution ----
//         lenient().when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
//         lenient().when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
//         lenient().when(this.dependencyGraph.getNodes()).thenReturn(nodes);
//         lenient().when(this.dependencyGraph.getOrderedNodeList()).thenReturn(nodes);
//         lenient().when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());
//         return configuration;
//     }

    /**
     * Executes the given action and asserts that the injected failure surfaced out of it either
     * unchanged (pure delegation) or wrapped into a {@link ProcessException}.
     *
     * @param failure  the failure that was injected into one of the pipeline stages
     * @param action   the action that is expected to fail
     * @return the throwable that actually escaped the action
     */
    private static Throwable assertPropagated(final Throwable failure, final Executable action) {
        final var thrown = assertThrows(Throwable.class, action);
        assertTrue(thrown == failure || thrown instanceof ProcessException, "expected the injected failure to propagate unchanged or as a ProcessException, " + "but got: " + thrown);
        return thrown;
    }

    @Test
    void test_Execute_ShouldGenerateEnumsAndClasses_OnValidConfiguration() throws GeneratorException, AmbiguousResourceURIException, DependencyException {
        // given
        final var sourceFile = mock(File.class);
        final var sourcePkg = mock(PackageSourceConfiguration.class);
        when(sourcePkg.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var valueSetURI = mock(URI.class);
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        final var valueSet = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSet));
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());
        // when
        this.processor.execute(configuration);
        // then
        verify(this.valueSetGenerator).generate(configuration, valueSetConfig);
    }

    @Test
    void test_Execute_MustThrowProcessException_OnValueSetGeneratorError() throws GeneratorException, AmbiguousResourceURIException, DependencyException {
        // given
        final var sourceFile = mock(File.class);
        final var sourcePkg = mock(PackageSourceConfiguration.class);
        when(sourcePkg.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var valueSetURI = mock(URI.class);
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        final var valueSet = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSet));
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());
        doThrow(GeneratorException.class).when(this.valueSetGenerator).generate(configuration, valueSetConfig);
        // when / then
        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    /**
     * Happy path: a fully valid configuration drives the complete pipeline to completion.
     * <p>
     * The dependency graph is built exactly once and the configured value set is handed over to
     * the value set generator, which proves that the enum generation stage really ran.
     */
    @Test
    void test_Execute_ShouldRunAllPipelineStages_OnValidConfiguration() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        // when
        assertDoesNotThrow(() -> this.processor.execute(configuration));
        // then
        verify(this.dependencyGraphBuilder).build();
        verify(this.valueSetGenerator).generate(configuration, this.valueSetEnum);
    }

    /**
     * Boundary case for the dependency stage: an <em>empty</em> dependency graph (no inter package
     * dependencies at all) must not abort the processing - the pipeline still runs to completion.
     */
    @Test
    void test_Execute_ShouldSucceed_WhenDependencyGraphIsEmpty() throws Exception {
        // given
        final var configuration = createValidConfiguration(ImmutableList.of());
        // when
        assertDoesNotThrow(() -> this.processor.execute(configuration));
        // then
        verify(this.dependencyGraphBuilder).build();
        verify(this.valueSetGenerator).generate(configuration, this.valueSetEnum);
    }

    /**
     * Parameterized boundary test for the package registration stage: the pipeline completes for
     * the smallest non-empty workload as well as for a slightly larger one.
     *
     * @param numberOfPackages the number of package sources registered in the configuration
     */
    @ParameterizedTest(name = "a configuration with {0} package source(s)")
    @ValueSource(ints = { 1, 2, 3 })
    void test_Execute_ShouldSucceed_ForAnyNumberOfPackageSources(final int numberOfPackages) throws Exception {
        // given
        final var packageSources = ImmutableList.<PackageSourceConfiguration>builder();
        for (int i = 0; i < numberOfPackages; i++) {
            final var sourceFile = mock(File.class);
            final var source = mock(PackageSourceConfiguration.class);
            lenient().when(source.getSourceFile()).thenReturn(Optional.of(sourceFile));
            packageSources.add(source);
        }
        final var configuration = mock(ProcessConfiguration.class);
        lenient().when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        lenient().when(configuration.getPackageSources()).thenReturn(packageSources.build());
        lenient().when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        lenient().when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        lenient().when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        lenient().when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        lenient().when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        lenient().when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(this.dependencyNode));
        lenient().when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());
        // when
        assertDoesNotThrow(() -> this.processor.execute(configuration));
        // then: the dependency graph is built once and no enum generation is requested
        verify(this.dependencyGraphBuilder).build();
        verifyNoInteractions(this.valueSetGenerator);
    }

    /**
     * Empty-input boundary for the package registration stage: a configuration without any package
     * is processed gracefully (nothing is registered, but the remaining stages still run).
     */
    @Test
    void test_Execute_ShouldSucceed_WhenNoPackagesAreConfigured() throws Exception {
        // given
        final var configuration = mock(ProcessConfiguration.class);
        lenient().when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        lenient().when(configuration.getPackageSources()).thenReturn(ImmutableList.of());
        lenient().when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        lenient().when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        lenient().when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        lenient().when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        // when
        assertDoesNotThrow(() -> this.processor.execute(configuration));
        // then
        verify(this.dependencyGraphBuilder).build();
        verifyNoInteractions(this.valueSetGenerator);
    }

    /**
     * A {@code null} configuration must fail immediately - before any collaborator is touched and
     * before any pipeline stage is executed.
     */
    @Test
    void test_Execute_ShouldFailEarly_OnNullConfiguration() throws Exception {
        // when
        final var thrown = assertThrows(Throwable.class, () -> this.processor.execute(null));
        // then: the failure surfaces early (either directly or wrapped into a ProcessException)
        assertTrue(thrown instanceof NullPointerException || thrown instanceof ProcessException, "a null configuration must abort the processing early, but got: " + thrown);
        verifyNoInteractions(this.packageRegistry, this.dependencyGraphBuilder, this.generatedTypeNameRegistry, this.valueSetGenerator, this.structureDefinitionGenerator);
    }

    /**
     * First stage ({@code configureFhirVersion}): an error while resolving the FHIR version is
     * propagated and stops the whole processing before any package work happens.
     */
    @Test
    void test_Execute_ShouldPropagateFailure_WhenFhirVersionCannotBeResolved() throws Exception {
        // given
        final var configuration = mock(ProcessConfiguration.class);
        final var failure = new IllegalStateException("the FHIR version cannot be resolved");
        when(configuration.getFhirVersion()).thenThrow(failure);
        // when
        assertPropagated(failure, () -> this.processor.execute(configuration));
        // then: no subsequent stage is executed
        verifyNoInteractions(this.packageRegistry, this.dependencyGraphBuilder, this.valueSetGenerator, this.structureDefinitionGenerator);
    }

    /**
     * Second stage ({@code registerPackages}): a package file that cannot be read aborts the
     * pipeline; type name generation, dependency check, enum and class generation are skipped.
     */
    @Test
    void test_Execute_ShouldAbortPipeline_WhenPackageRegistrationFails() throws Exception {
        // given
        final var failingSource = mock(PackageSourceConfiguration.class);
        final var failure = new PackageFileException("the package file cannot be read");
        // an answer based stubbing is used so that the failure can be injected independently of
        // the throws-clause of the accessor
        when(failingSource.getSourceFile()).thenAnswer(invocation -> {
            throw failure;
        });
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(failingSource));
        // when
        assertPropagated(failure, () -> this.processor.execute(configuration));
        // then
        verifyNoInteractions(this.dependencyGraphBuilder, this.valueSetGenerator, this.structureDefinitionGenerator);
    }

    /**
     * Fourth stage ({@code checkDependencies}): an unresolvable / cyclic dependency graph aborts
     * the processing before anything is generated.
     */
    @Test
    void test_Execute_ShouldAbortPipeline_WhenDependencyCheckFails() throws Exception {
        // given: everything up to the dependency check works
        final var configuration = createValidConfiguration();
        // the dependency graph cannot be built (e.g. because of a cycle between packages)
        final var failure = new DependencyException("circular dependency between packages");
        doThrow(failure).when(this.dependencyGraphBuilder).build();
        // when
        assertPropagated(failure, () -> this.processor.execute(configuration));
        // then: neither the enum nor the class generation stage is reached
        verifyNoInteractions(this.valueSetGenerator, this.structureDefinitionGenerator);
    }

    /**
     * Fifth stage ({@code generateEnums}): a failing value set generator prevents the class
     * generation stage from running at all.
     */
    @Test
    void test_Execute_ShouldAbortPipeline_WhenEnumGenerationFails() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        final var failure = new GeneratorException("the value set cannot be generated");
        doThrow(failure).when(this.valueSetGenerator).generate(configuration, this.valueSetEnum);
        // when
        assertPropagated(failure, () -> this.processor.execute(configuration));
        // then: the (last) class generation stage is never reached
        verifyNoInteractions(this.structureDefinitionGenerator);
    }

    /**
     * Last stage ({@code generateClasses}): an error while walking the ordered node list of the
     * dependency graph terminates the processing.
     */
    @Test
    void test_Execute_ShouldAbortPipeline_WhenClassGenerationFails() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        final var failure = new GeneratorException("the structure definition cannot be generated");
        // the ordered node list is consumed by the class generation stage
        when(this.dependencyGraph.getOrderedNodeList()).thenAnswer(invocation -> {
            throw failure;
        });
        // when / then
        assertPropagated(failure, () -> this.processor.execute(configuration));
    }

    /**
     * Ambiguous resource URIs detected while resolving the resources of a configuration are
     * propagated instead of being silently ignored.
     */
    @Test
    void test_Execute_ShouldPropagateAmbiguousResourceUri() throws Exception {
        // given: two packages expose the very same canonical resource URI
        final var sourceFile = mock(File.class);
        final var ambiguousSource = mock(PackageSourceConfiguration.class);
        when(ambiguousSource.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var ambiguousUri = mock(URI.class);
        final var ambiguousValueSetEnum = mock(ValueSetEnumConfiguration.class);
        when(ambiguousValueSetEnum.getValueSet()).thenReturn(ambiguousUri);
        final var failure = new AmbiguousResourceURIException(ambiguousUri);
        when(this.packageRegistry.getUniqueResource(ambiguousUri)).thenThrow(failure);
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(ambiguousSource));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(ambiguousValueSetEnum));
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        // when
        assertPropagated(failure, () -> this.processor.execute(configuration));
        // then: no class generation happens
        verifyNoInteractions(this.structureDefinitionGenerator);
    }

    /**
     * {@code execute()} performs pure delegation: the exception instance raised by one of the
     * stages reaches the caller <em>unchanged</em> (it is neither wrapped nor replaced).
     */
    @Test
    void test_Execute_ShouldRethrowTheVerySameExceptionInstance() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        final var sentinel = new GeneratorException("sentinel");
        doThrow(sentinel).when(this.valueSetGenerator).generate(configuration, this.valueSetEnum);
        // when
        final var thrown = assertThrows(Throwable.class, () -> this.processor.execute(configuration));
        // then
        assertSame(sentinel, thrown);
    }

    /**
     * Unchecked failures of downstream collaborators are not swallowed nor converted; the
     * remaining stages are short-circuited.
     */
    @Test
    void test_Execute_ShouldNotSwallowUncheckedFailures() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        final var failure = new IllegalStateException("boom");
        doThrow(failure).when(this.valueSetGenerator).generate(any(), any());
        // when
        final var thrown = assertThrows(Throwable.class, () -> this.processor.execute(configuration));
        // then
        assertSame(failure, thrown);
        verifyNoInteractions(this.structureDefinitionGenerator);
    }

    /**
     * The configuration object is forwarded <em>by reference</em> to the collaborating stages -
     * {@code execute()} performs no defensive copy, clone or normalization.
     */
    @Test
    void test_Execute_ShouldForwardTheIdenticalConfigurationReference() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        // when
        this.processor.execute(configuration);
        // then
        verify(this.valueSetGenerator).generate(same(configuration), any());
        verify(this.packageRegistry).getUniqueResource(this.valueSetUri);
    }

    /**
     * Idempotence check: the same configuration can be processed twice on the same instance -
     * every stage runs exactly twice and no state is carried over from the first run.
     */
    @Test
    void test_Execute_ShouldBeRepeatable_OnTheSameProcessorInstance() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        // when
        this.processor.execute(configuration);
        this.processor.execute(configuration);
        // then
        verify(this.dependencyGraphBuilder, times(2)).build();
        verify(this.valueSetGenerator, times(2)).generate(configuration, this.valueSetEnum);
    }

    /**
     * Statelessness check: two independent instances of {@link Processor} sharing the same
     * collaborators produce the same successful result, proving that {@code execute()} relies
     * solely on the passed configuration and the injected collaborators.
     */
    @Test
    void test_Execute_ShouldBeIndependent_BetweenTwoProcessorInstances() throws Exception {
        // given
        final var configuration = createValidConfiguration();
        final var otherProcessor = new Processor(this.contextProvider, this.packageRegistry, this.dependencyGraphBuilder, this.generatedTypeNameRegistry, this.valueSetGenerator, this.typeInformationBuilder, this.structureDefinitionGenerator);
        // when
        otherProcessor.execute(configuration);
        this.processor.execute(configuration);
        // then
        verify(this.dependencyGraphBuilder, times(2)).build();
        verify(this.valueSetGenerator, times(2)).generate(configuration, this.valueSetEnum);
    }

    /**
     * Thread-safety check for the stateless {@code @Named} singleton: two concurrent executions on
     * the same instance complete independently of each other.
     */
    @Test
    void test_Execute_ShouldIsolateConcurrentExecutions() throws Exception {
        // given: two independent, fully valid configurations
        final var firstConfiguration = createValidConfiguration();
        final var secondConfiguration = createValidConfiguration();
        final var executor = Executors.newFixedThreadPool(2);
        try {
            // when: both executions are started concurrently
            final var firstRun = executor.submit(() -> {
                this.processor.execute(firstConfiguration);
                return null;
            });
            final var secondRun = executor.submit(() -> {
                this.processor.execute(secondConfiguration);
                return null;
            });
            // then: both runs finish successfully
            assertDoesNotThrow((Executable) firstRun::get);
            assertDoesNotThrow((Executable) secondRun::get);
        } finally {
            executor.shutdownNow();
        }
        verify(this.dependencyGraphBuilder, times(2)).build();
    }

    /**
     * Static contract test: the public API signature, the declared checked exception and the DI
     * annotation required by the container must stay intact.
     */
    @Test
    void test_Processor_ShouldExposeTheExpectedPublicContract() throws Exception {
        // the container needs a named implementation of the processor contract
        assertTrue(IProcessor.class.isAssignableFrom(Processor.class));
        assertNotNull(Processor.class.getAnnotation(Named.class));
        // the focal method keeps its public signature
        final var execute = Processor.class.getMethod("execute", ProcessConfiguration.class);
        assertTrue(Modifier.isPublic(execute.getModifiers()));
        assertEquals(void.class, execute.getReturnType());
        assertTrue(Arrays.asList(execute.getExceptionTypes()).contains(ProcessException.class), "execute(ProcessConfiguration) must declare 'throws ProcessException'");
    }
}