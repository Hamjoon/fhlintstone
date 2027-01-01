package de.fhlintstone.process;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import de.fhlintstone.generator.valueset.IValueSetGenerator;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link Processor}.
 *
 * <p>{@code Processor} exposes exactly one public behaviour, {@link IProcessor#execute(ProcessConfiguration)},
 * therefore every test drives the whole pipeline through that single entry point.</p>
 *
 * <p>The seven collaborators of {@link Processor} are pure SPIs without any public implementation or
 * factory in the published API, so they (and the opaque {@link ProcessConfiguration}) are created with
 * Mockito. All exception/value types are instantiated for real.</p>
 */
public class ProcessorTest {

    private static final URI VALUE_SET_URI =
            URI.create("http://fhlintstone.org/ValueSet/binding-example");
    private static final URI SECOND_VALUE_SET_URI =
            URI.create("http://fhlintstone.org/ValueSet/other-binding");
    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://fhlintstone.org/StructureDefinition/example");
    private static final URI DEPENDENCY_URI =
            URI.create("http://fhlintstone.org/CodeSystem/dependency");
    private static final URI MISSING_A_URI =
            URI.create("http://fhlintstone.org/StructureDefinition/missing-a");
    private static final URI MISSING_B_URI =
            URI.create("http://fhlintstone.org/StructureDefinition/missing-b");

    private static final File PACKAGE_FILE = new File("src/test/resources/package/example.zip");
    private static final File SECOND_PACKAGE_FILE = new File("src/test/resources/package/second.zip");

    /** The FHIR versions handled by {@code Processor#configureFhirVersion}. */
    private static final Set<String> SUPPORTED_FHIR_VERSIONS =
            new HashSet<>(Arrays.asList("R4", "R4B", "R5"));

    private IContextProvider contextProvider;
    private IPackageRegistry packageRegistry;
    private IDependencyGraphBuilder dependencyGraphBuilder;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IValueSetGenerator valueSetGenerator;
    private ITypeInformationBuilder typeInformationBuilder;
    private IStructureDefinitionGenerator structureDefinitionGenerator;
    private IDependencyGraph dependencyGraph;
    private ProcessConfiguration configuration;
    private Processor processor;

    @Before
    public void setUp() {
        contextProvider = Mockito.mock(IContextProvider.class);
        packageRegistry = Mockito.mock(IPackageRegistry.class);
        dependencyGraphBuilder = Mockito.mock(IDependencyGraphBuilder.class);
        generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        valueSetGenerator = Mockito.mock(IValueSetGenerator.class);
        typeInformationBuilder = Mockito.mock(ITypeInformationBuilder.class);
        structureDefinitionGenerator = Mockito.mock(IStructureDefinitionGenerator.class);
        dependencyGraph = Mockito.mock(IDependencyGraph.class);
        configuration = Mockito.mock(ProcessConfiguration.class);

        processor = new Processor(
                contextProvider,
                packageRegistry,
                dependencyGraphBuilder,
                generatedTypeNameRegistry,
                valueSetGenerator,
                typeInformationBuilder,
                structureDefinitionGenerator);
    }

    // ---------------------------------------------------------------------------------------------
    // Typical use cases
    // ---------------------------------------------------------------------------------------------

    @Test
    public void processorIsAnIProcessor() {
        assertThat(processor, notNullValue());
        assertThat(processor, instanceOf(IProcessor.class));
    }

    @Test
    public void execute_runsTheWholePipelineForASupportedFhirVersion() throws Exception {
        stubValidBaselineConfiguration();

        processor.execute(configuration);

        Mockito.verify(contextProvider).setFhirVersion(Mockito.any());
        Mockito.verify(packageRegistry).clear();
        Mockito.verify(packageRegistry).register(PACKAGE_FILE);
        Mockito.verify(generatedTypeNameRegistry).setConfiguration(configuration);
        Mockito.verify(dependencyGraphBuilder).build();
        Mockito.verify(valueSetGenerator, Mockito.never()).generate(Mockito.any(), Mockito.any());
        Mockito.verify(typeInformationBuilder, Mockito.never())
                .buildTypeInformation(Mockito.any(), Mockito.any());
        Mockito.verify(structureDefinitionGenerator, Mockito.never())
                .generate(Mockito.any(), Mockito.any());
        Mockito.verifyNoMoreInteractions(valueSetGenerator, typeInformationBuilder,
                structureDefinitionGenerator);
    }

    @Test
    public void execute_registersEveryConfiguredPackageSource() throws Exception {
        stubValidFhirVersion();
        stubPackageSources(PACKAGE_FILE, SECOND_PACKAGE_FILE);
        stubEmptyRestOfPipeline();
        Mockito.doReturn(Mockito.mock(IFhirPackage.class)).when(packageRegistry).register(PACKAGE_FILE);
        Mockito.doReturn(Mockito.mock(IFhirPackage.class)).when(packageRegistry)
                .register(SECOND_PACKAGE_FILE);

        processor.execute(configuration);

        Mockito.verify(packageRegistry).clear();
        Mockito.verify(packageRegistry).register(PACKAGE_FILE);
        Mockito.verify(packageRegistry).register(SECOND_PACKAGE_FILE);
    }

    // ---------------------------------------------------------------------------------------------
    // FHIR version handling
    // ---------------------------------------------------------------------------------------------

    @Test
    public void execute_failsWhenTheFhirVersionIsNotConfigured() throws Exception {
        Mockito.doReturn(null).when(configuration).getFhirVersion();

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for a missing FHIR version");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("FHIR version is not configured"));
            assertThat(e.getCause(), nullValue());
        }

        Mockito.verifyNoMoreInteractions(packageRegistry, dependencyGraphBuilder,
                generatedTypeNameRegistry, valueSetGenerator, typeInformationBuilder,
                structureDefinitionGenerator);
    }

    @Test
    public void execute_failsWithUnsupportedFhirVersionException() throws Exception {
        final Object unsupportedVersion = fhirVersionMatching(
                name -> !SUPPORTED_FHIR_VERSIONS.contains(name));
        Assume.assumeNotNull(unsupportedVersion);
        Mockito.doReturn(unsupportedVersion).when(configuration).getFhirVersion();

        try {
            processor.execute(configuration);
            fail("Expected an UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            assertThat(e, instanceOf(UnsupportedFHIRVersionException.class));
        }

        Mockito.verifyNoMoreInteractions(packageRegistry, dependencyGraphBuilder);
    }

    // ---------------------------------------------------------------------------------------------
    // Package registration
    // ---------------------------------------------------------------------------------------------

    @Test
    public void execute_failsWhenNoPackageSourcesAreConfigured() throws Exception {
        stubValidFhirVersion();
        Mockito.doReturn(Collections.emptyList()).when(configuration).getPackageSources();

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for missing package sources");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("No source packages have been specified"));
        }

        Mockito.verify(packageRegistry, Mockito.never()).clear();
    }

    @Test
    public void execute_failsWhenAPackageSourceDoesNotProvideAFile() throws Exception {
        stubValidFhirVersion();
        Mockito.doReturn(ImmutableList.of(newPackageSource(Optional.empty())))
                .when(configuration).getPackageSources();

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for a package source without a file");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to register a source package"));
            assertThat(e.getCause(), nullValue());
        }

        Mockito.verify(packageRegistry, Mockito.never()).register(Mockito.any());
    }

    @Test
    public void execute_wrapsPackageFileExceptionInProcessException() throws Exception {
        stubValidFhirVersion();
        stubPackageSources(PACKAGE_FILE);
        final PackageFileException cause = new PackageFileException("The package file is corrupt");
        Mockito.doThrow(cause).when(packageRegistry).register(PACKAGE_FILE);

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for a broken package file");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to register a source package"));
            assertThat(e.getCause(), sameInstance(cause));
        }
    }

    @Test
    public void execute_continuesWhenPackageLevelDependenciesAreUnmet() throws Exception {
        stubValidBaselineConfiguration();
        Mockito.doReturn(ImmutableList.of("de.fhlintstone.core#1.0.0", "de.fhlintstone.r4#4.0.1"))
                .when(packageRegistry).getUnmetPackageDependencies();

        processor.execute(configuration);

        Mockito.verify(packageRegistry).getUnmetPackageDependencies();
        Mockito.verify(dependencyGraphBuilder).build();
    }

    // ---------------------------------------------------------------------------------------------
    // Generated type names
    // ---------------------------------------------------------------------------------------------

    @Test
    public void execute_wrapsGeneratorExceptionFromTheGeneratedTypeNameRegistry() throws Exception {
        stubValidBaselineConfiguration();
        final GeneratorException cause = new GeneratorException("Invalid target package name");
        Mockito.doThrow(cause).when(generatedTypeNameRegistry).setConfiguration(configuration);

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for invalid name settings");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(),
                    is("The configuration contains invalid namespace or target name settings"));
            assertThat(e.getCause(), sameInstance(cause));
        }

        Mockito.verify(dependencyGraphBuilder, Mockito.never()).build();
    }

    // ---------------------------------------------------------------------------------------------
    // Dependency graph construction
    // ---------------------------------------------------------------------------------------------

    @Test
    public void execute_wrapsAmbiguousResourceUriException() throws Exception {
        stubValidFhirVersion();
        stubPackageSources(PACKAGE_FILE);
        stubEmptyRestOfPipeline();
        Mockito.doReturn(ImmutableList.of(newStructureDefinitionConfiguration(STRUCTURE_DEFINITION_URI)))
                .when(configuration).getStructureDefinitionClasses();
        final AmbiguousResourceURIException cause =
                new AmbiguousResourceURIException(STRUCTURE_DEFINITION_URI);
        Mockito.doThrow(cause).when(packageRegistry).getUniqueResource(STRUCTURE_DEFINITION_URI);

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for an ambiguous resource URI");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to load Resource " + STRUCTURE_DEFINITION_URI));
            assertThat(e.getCause(), sameInstance(cause));
        }

        Mockito.verify(dependencyGraphBuilder, Mockito.never()).addResource(Mockito.any());
    }

    @Test
    public void execute_failsWhenAResourceCannotBeResolvedFromThePackageRegistry() throws Exception {
        stubValidFhirVersion();
        stubPackageSources(PACKAGE_FILE);
        stubEmptyRestOfPipeline();
        Mockito.doReturn(ImmutableList.of(newStructureDefinitionConfiguration(STRUCTURE_DEFINITION_URI)))
                .when(configuration).getStructureDefinitionClasses();
        Mockito.doReturn(Optional.empty()).when(packageRegistry)
                .getUniqueResource(STRUCTURE_DEFINITION_URI);

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for an unresolvable resource");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to load Resource " + STRUCTURE_DEFINITION_URI));
            assertThat(e.getCause(), nullValue());
        }
    }

    @Test
    public void execute_wrapsDependencyExceptionRaisedWhileAddingAResource() throws Exception {
        stubValidFhirVersion();
        stubPackageSources(PACKAGE_FILE);
        stubEmptyRestOfPipeline();
        stubConfiguredStructureDefinition(STRUCTURE_DEFINITION_URI);
        final DependencyException cause = new DependencyException("The resource is malformed");
        Mockito.doThrow(cause).when(dependencyGraphBuilder).addResource(Mockito.any());

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException while adding a resource");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to add Resource " + STRUCTURE_DEFINITION_URI
                    + " to the dependency graph builder"));
            assertThat(e.getCause(), sameInstance(cause));
        }

        Mockito.verify(dependencyGraphBuilder, Mockito.never()).build();
    }

    @Test
    public void execute_wrapsDependencyExceptionRaisedWhileBuildingTheGraph() throws Exception {
        stubValidBaselineConfiguration();
        final DependencyException cause = new DependencyException("Cycle detected");
        Mockito.doThrow(cause).when(dependencyGraphBuilder).build();

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException while building the dependency graph");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Error building dependency graph"));
            assertThat(e.getCause(), sameInstance(cause));
        }

        Mockito.verifyNoMoreInteractions(valueSetGenerator, structureDefinitionGenerator);
    }

    // ---------------------------------------------------------------------------------------------
    // Enum (value set) generation
    // ---------------------------------------------------------------------------------------------

    @Test
    public void execute_generatesAnEnumForEveryConfiguredValueSet() throws Exception {
        stubValidBaselineConfiguration();
        final ValueSetEnumConfiguration first = newValueSetConfiguration(VALUE_SET_URI);
        final ValueSetEnumConfiguration second = newValueSetConfiguration(SECOND_VALUE_SET_URI);
        Mockito.doReturn(ImmutableList.of(first, second)).when(configuration).getValueSetEnums();
        stubResolvableResources(VALUE_SET_URI, SECOND_VALUE_SET_URI);

        processor.execute(configuration);

        Mockito.verify(valueSetGenerator).generate(configuration, first);
        Mockito.verify(valueSetGenerator).generate(configuration, second);
        Mockito.verifyNoMoreInteractions(valueSetGenerator);
    }

    @Test
    public void execute_wrapsGeneratorExceptionRaisedByTheValueSetGenerator() throws Exception {
        stubValidBaselineConfiguration();
        final ValueSetEnumConfiguration valueSetEnumConfiguration =
                newValueSetConfiguration(VALUE_SET_URI);
        Mockito.doReturn(ImmutableList.of(valueSetEnumConfiguration))
                .when(configuration).getValueSetEnums();
        stubResolvableResources(VALUE_SET_URI);
        final GeneratorException cause = new GeneratorException("The value set has no codes");
        Mockito.doThrow(cause).when(valueSetGenerator).generate(configuration, valueSetEnumConfiguration);

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for a failing value set generator");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to generate an enum to represent the value set "
                    + VALUE_SET_URI));
            assertThat(e.getCause(), sameInstance(cause));
        }

        Mockito.verify(structureDefinitionGenerator, Mockito.never())
                .generate(Mockito.any(), Mockito.any());
    }

    // ---------------------------------------------------------------------------------------------
    // StructureDefinition class generation
    // ---------------------------------------------------------------------------------------------

    @Test
    public void execute_generatesAClassForEveryGeneratedStructureDefinition() throws Exception {
        stubValidBaselineConfiguration();
        stubConfiguredStructureDefinition(STRUCTURE_DEFINITION_URI);
        final IDependencyNode node = newDependencyNode(STRUCTURE_DEFINITION_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        stubOrderedNodes(node);
        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.doReturn(true).when(typeInformation).isGenerated();
        Mockito.doReturn(Optional.of(typeInformation)).when(typeInformationBuilder)
                .buildTypeInformation(configuration, node);

        processor.execute(configuration);

        Mockito.verify(typeInformationBuilder).buildTypeInformation(configuration, node);
        Mockito.verify(structureDefinitionGenerator).generate(configuration, typeInformation);
    }

    @Test
    public void execute_skipsClassGenerationWhenTypeInformationIsNotAvailable() throws Exception {
        stubValidBaselineConfiguration();
        stubConfiguredStructureDefinition(STRUCTURE_DEFINITION_URI);
        final IDependencyNode node = newDependencyNode(STRUCTURE_DEFINITION_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        stubOrderedNodes(node);
        Mockito.doReturn(Optional.empty()).when(typeInformationBuilder)
                .buildTypeInformation(configuration, node);

        processor.execute(configuration);

        Mockito.verify(typeInformationBuilder).buildTypeInformation(configuration, node);
        Mockito.verify(structureDefinitionGenerator, Mockito.never())
                .generate(Mockito.any(), Mockito.any());
    }

    @Test
    public void execute_skipsClassGenerationWhenTypeInformationIsNotMarkedAsGenerated()
            throws Exception {
        stubValidBaselineConfiguration();
        stubConfiguredStructureDefinition(STRUCTURE_DEFINITION_URI);
        final IDependencyNode node = newDependencyNode(STRUCTURE_DEFINITION_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        stubOrderedNodes(node);
        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.doReturn(false).when(typeInformation).isGenerated();
        Mockito.doReturn(Optional.of(typeInformation)).when(typeInformationBuilder)
                .buildTypeInformation(configuration, node);

        processor.execute(configuration);

        Mockito.verify(typeInformationBuilder).buildTypeInformation(configuration, node);
        Mockito.verify(structureDefinitionGenerator, Mockito.never())
                .generate(Mockito.any(), Mockito.any());
    }

    @Test
    public void execute_wrapsGeneratorExceptionRaisedByTheTypeInformationBuilder() throws Exception {
        stubValidBaselineConfiguration();
        stubConfiguredStructureDefinition(STRUCTURE_DEFINITION_URI);
        final IDependencyNode node = newDependencyNode(STRUCTURE_DEFINITION_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        stubOrderedNodes(node);
        final GeneratorException cause = new GeneratorException("The base definition is unknown");
        Mockito.doThrow(cause).when(typeInformationBuilder)
                .buildTypeInformation(configuration, node);

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for failing type information");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to generate StructureDefinition type information"));
            assertThat(e.getCause(), sameInstance(cause));
        }

        Mockito.verify(structureDefinitionGenerator, Mockito.never())
                .generate(Mockito.any(), Mockito.any());
    }

    @Test
    public void execute_wrapsGeneratorExceptionRaisedByTheStructureDefinitionGenerator()
            throws Exception {
        stubValidBaselineConfiguration();
        stubConfiguredStructureDefinition(STRUCTURE_DEFINITION_URI);
        final IDependencyNode node = newDependencyNode(STRUCTURE_DEFINITION_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        stubOrderedNodes(node);
        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.doReturn(true).when(typeInformation).isGenerated();
        Mockito.doReturn(Optional.of(typeInformation)).when(typeInformationBuilder)
                .buildTypeInformation(configuration, node);
        final GeneratorException cause = new GeneratorException("Unable to write the class file");
        Mockito.doThrow(cause).when(structureDefinitionGenerator)
                .generate(configuration, typeInformation);

        try {
            processor.execute(configuration);
            fail("Expected a ProcessException for a failing structure definition generator");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), startsWith("Unable to generate StructureDefinition class"));
            assertThat(e.getCause(), sameInstance(cause));
        }
    }

    @Test
    public void execute_ignoresNodesThatAreNotStructureDefinitions() throws Exception {
        stubValidBaselineConfiguration();
        final IDependencyNode codeSystemNode =
                newDependencyNode(DEPENDENCY_URI, Optional.of(FhirResourceType.CODE_SYSTEM));
        final IDependencyNode nodeWithoutResourceType =
                newDependencyNode(DEPENDENCY_URI, Optional.<FhirResourceType>empty());
        stubOrderedNodes(codeSystemNode, nodeWithoutResourceType);

        processor.execute(configuration);

        Mockito.verify(typeInformationBuilder, Mockito.never())
                .buildTypeInformation(Mockito.any(), Mockito.any());
        Mockito.verify(structureDefinitionGenerator, Mockito.never())
                .generate(Mockito.any(), Mockito.any());
    }

    // ---------------------------------------------------------------------------------------------
    // Missing dependency reporting
    // ---------------------------------------------------------------------------------------------

    @Test
    public void execute_reportsMissingDependenciesButDoesNotFail() throws Exception {
        stubValidBaselineConfiguration();
        final IDependencyNode node =
                newDependencyNode(DEPENDENCY_URI, Optional.of(FhirResourceType.CODE_SYSTEM));
        Mockito.doReturn(ImmutableList.of(node)).when(dependencyGraph).getNodes();
        Mockito.doReturn(ImmutableSet.of(IDependency.Origin.BASE_DEFINITION))
                .when(dependencyGraph).getDependentOrigins(node);
        Mockito.doReturn(ImmutableList.of()).when(dependencyGraph).getDependents(node);

        processor.execute(configuration);

        Mockito.verify(dependencyGraph).getDependents(node);
    }

    @Test
    public void execute_ignoresMissingDependenciesWithIrrelevantOrigins() throws Exception {
        stubValidBaselineConfiguration();
        final IDependencyNode node =
                newDependencyNode(DEPENDENCY_URI, Optional.of(FhirResourceType.CODE_SYSTEM));
        Mockito.doReturn(ImmutableList.of(node)).when(dependencyGraph).getNodes();
        Mockito.doReturn(ImmutableSet.of(IDependency.Origin.CODE_SYSTEM_VALUE_SET))
                .when(dependencyGraph).getDependentOrigins(node);

        processor.execute(configuration);

        Mockito.verify(dependencyGraph, Mockito.never()).getDependents(Mockito.any());
    }

    @Test
    public void execute_doesNotReportConfiguredResourcesAsMissing() throws Exception {
        stubValidBaselineConfiguration();
        stubConfiguredStructureDefinition(STRUCTURE_DEFINITION_URI);
        final IDependencyNode node = newDependencyNode(STRUCTURE_DEFINITION_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        Mockito.doReturn(ImmutableList.of(node)).when(dependencyGraph).getNodes();

        processor.execute(configuration);

        Mockito.verify(dependencyGraph, Mockito.never()).getDependents(Mockito.any());
    }

    @Test
    public void execute_sortsAndReportsMultipleMissingDependencies() throws Exception {
        stubValidBaselineConfiguration();
        final IDependencyNode firstNode =
                newDependencyNode(MISSING_A_URI, Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        final IDependencyNode secondNode =
                newDependencyNode(MISSING_B_URI, Optional.of(FhirResourceType.VALUE_SET));
        Mockito.doReturn(ImmutableList.of(secondNode, firstNode)).when(dependencyGraph).getNodes();
        Mockito.doReturn(ImmutableSet.of(IDependency.Origin.TYPE_PROFILE))
                .when(dependencyGraph).getDependentOrigins(firstNode);
        Mockito.doReturn(ImmutableSet.of(IDependency.Origin.BINDING_VALUE_SET))
                .when(dependencyGraph).getDependentOrigins(secondNode);
        Mockito.doReturn(ImmutableList.of()).when(dependencyGraph).getDependents(firstNode);
        Mockito.doReturn(ImmutableList.of()).when(dependencyGraph).getDependents(secondNode);

        processor.execute(configuration);

        Mockito.verify(dependencyGraph).getDependents(firstNode);
        Mockito.verify(dependencyGraph).getDependents(secondNode);
    }

    // ---------------------------------------------------------------------------------------------
    // Fixtures / helpers
    // ---------------------------------------------------------------------------------------------

    private void stubValidBaselineConfiguration() throws Exception {
        stubValidFhirVersion();
        stubPackageSources(PACKAGE_FILE);
        stubEmptyRestOfPipeline();
    }

    private void stubValidFhirVersion() throws Exception {
        final Object fhirVersion = fhirVersionMatching(SUPPORTED_FHIR_VERSIONS::contains);
        Assume.assumeNotNull(fhirVersion);
        Mockito.doReturn(fhirVersion).when(configuration).getFhirVersion();
    }

    private void stubPackageSources(final File... packageFiles) throws Exception {
        final List<Object> packageSources = new ArrayList<>();
        for (final File packageFile : packageFiles) {
            packageSources.add(newPackageSource(Optional.of(packageFile)));
        }
        Mockito.doReturn(packageSources).when(configuration).getPackageSources();
    }

    private void stubEmptyRestOfPipeline() throws Exception {
        Mockito.doReturn(ImmutableList.of()).when(packageRegistry).getUnmetPackageDependencies();
        Mockito.doReturn(ImmutableList.of()).when(configuration).getValueSetEnums();
        Mockito.doReturn(ImmutableList.of()).when(configuration).getStructureDefinitionClasses();
        Mockito.doReturn(dependencyGraph).when(dependencyGraphBuilder).build();
        Mockito.doReturn(ImmutableList.of()).when(dependencyGraph).getNodes();
        Mockito.doReturn(ImmutableList.of()).when(dependencyGraph).getOrderedNodeList();
    }

    private void stubConfiguredStructureDefinition(final URI structureDefinitionURI) throws Exception {
        Mockito.doReturn(ImmutableList.of(newStructureDefinitionConfiguration(structureDefinitionURI)))
                .when(configuration).getStructureDefinitionClasses();
        stubResolvableResources(structureDefinitionURI);
    }

    private void stubResolvableResources(final URI... resourceURIs) throws Exception {
        for (final URI resourceURI : resourceURIs) {
            Mockito.doReturn(Optional.of(Mockito.mock(IBaseResource.class)))
                    .when(packageRegistry).getUniqueResource(resourceURI);
        }
    }

    private void stubOrderedNodes(final IDependencyNode... nodes) {
        final ImmutableList<IDependencyNode> nodeList = ImmutableList.copyOf(Arrays.asList(nodes));
        Mockito.doReturn(nodeList).when(dependencyGraph).getOrderedNodeList();
        Mockito.doReturn(nodeList).when(dependencyGraph).getNodes();
        for (final IDependencyNode node : nodes) {
            Mockito.doReturn(ImmutableSet.of(IDependency.Origin.BASE_DEFINITION))
                    .when(dependencyGraph).getDependentOrigins(node);
            Mockito.doReturn(ImmutableList.of()).when(dependencyGraph).getDependents(node);
        }
    }

    private ValueSetEnumConfiguration newValueSetConfiguration(final URI valueSetURI) {
        final ValueSetEnumConfiguration valueSetEnumConfiguration =
                Mockito.mock(ValueSetEnumConfiguration.class);
        Mockito.doReturn(valueSetURI).when(valueSetEnumConfiguration).getValueSet();
        return valueSetEnumConfiguration;
    }

    private StructureDefinitionClassConfiguration newStructureDefinitionConfiguration(
            final URI structureDefinitionURI) {
        final StructureDefinitionClassConfiguration structureDefinitionClassConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.doReturn(structureDefinitionURI)
                .when(structureDefinitionClassConfiguration).getStructureDefinition();
        return structureDefinitionClassConfiguration;
    }

    private IDependencyNode newDependencyNode(final URI resourceURI,
            final Optional<FhirResourceType> resourceType) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.doReturn(resourceURI).when(node).getResourceURI();
        Mockito.doReturn(resourceType).when(node).getResourceType();
        Mockito.doReturn(Optional.empty()).when(node).getFrameworkType();
        return node;
    }

    /**
     * Builds a package source stub whose {@code getSourceFile()} returns the given optional file.
     * The element type of {@code ProcessConfiguration#getPackageSources()} is not part of the
     * published API, therefore it is resolved reflectively.
     */
    private Object newPackageSource(final Optional<File> sourceFile) throws Exception {
        final Class<?> packageSourceType = packageSourceElementType();
        return Mockito.mock(packageSourceType, invocation ->
                "getSourceFile".equals(invocation.getMethod().getName())
                        ? sourceFile
                        : Mockito.RETURNS_DEFAULTS.answer(invocation));
    }

    private static Class<?> packageSourceElementType() throws Exception {
        final Method getter = ProcessConfiguration.class.getMethod("getPackageSources");
        final Class<?> returnType = getter.getReturnType();
        if (returnType.isArray()) {
            return returnType.getComponentType();
        }
        final Type genericType = getter.getGenericReturnType();
        if (genericType instanceof ParameterizedType) {
            final Type argument = ((ParameterizedType) genericType).getActualTypeArguments()[0];
            if (argument instanceof Class) {
                return (Class<?>) argument;
            }
        }
        throw new IllegalStateException(
                "Unable to determine the element type of ProcessConfiguration#getPackageSources");
    }

    /**
     * Resolves a {@code FhirVersionEnum} constant by name without depending on the (unpublished)
     * enum package; supports both a direct and an {@code Optional} return type.
     */
    private static Object fhirVersionMatching(final Predicate<String> nameFilter) throws Exception {
        final Method getter = ProcessConfiguration.class.getMethod("getFhirVersion");
        final boolean optionalReturnType = Optional.class.equals(getter.getReturnType());
        Class<?> enumType = getter.getReturnType();
        if (optionalReturnType) {
            final Type genericType = getter.getGenericReturnType();
            if (!(genericType instanceof ParameterizedType)) {
                return null;
            }
            enumType = (Class<?>) ((ParameterizedType) genericType).getActualTypeArguments()[0];
        }
        final Object[] constants = enumType.getEnumConstants();
        if (constants == null) {
            return null;
        }
        for (final Object constant : constants) {
            if (nameFilter.test(((Enum<?>) constant).name())) {
                return optionalReturnType ? Optional.of(constant) : constant;
            }
        }
        return null;
    }
}
