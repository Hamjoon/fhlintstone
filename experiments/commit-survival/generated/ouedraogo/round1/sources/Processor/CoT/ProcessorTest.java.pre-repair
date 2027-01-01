package de.fhlintstone.process;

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
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link Processor}.
 *
 * <p>All interesting behaviour of {@code Processor} lives in {@code execute(ProcessConfiguration)},
 * therefore every test drives the pipeline through {@code execute(...)} and asserts the
 * collaboration with the injected services.</p>
 */
public class ProcessorTest {

    private static final URI VALUE_SET_URI = URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");
    private static final URI STRUCTURE_DEFINITION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI DEPENDENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Organization");
    private static final URI UNCOVERED_URI = URI.create("http://hl7.org/fhir/StructureDefinition/DomainResource");
    private static final URI OTHER_UNCOVERED_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Element");
    private static final URI UNKNOWN_TYPE_NODE_URI = URI.create("http://hl7.org/fhir/CodeSystem/internal-codes");

    private static final File FIRST_PACKAGE_FILE = new File("target/test-classes/packages/core-r4.json");
    private static final File SECOND_PACKAGE_FILE = new File("target/test-classes/packages/terminology.json");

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
        contextProvider = mock(IContextProvider.class);
        packageRegistry = mock(IPackageRegistry.class);
        dependencyGraphBuilder = mock(IDependencyGraphBuilder.class);
        generatedTypeNameRegistry = mock(IGeneratedTypeNameRegistry.class);
        valueSetGenerator = mock(IValueSetGenerator.class);
        typeInformationBuilder = mock(ITypeInformationBuilder.class);
        structureDefinitionGenerator = mock(IStructureDefinitionGenerator.class);
        dependencyGraph = mock(IDependencyGraph.class);
        configuration = mock(ProcessConfiguration.class);
        processor = newProcessor();
    }

    // ---------------------------------------------------------------------------------------------
    // basic functionality
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testProcessorImplementsIProcessor() {
        assertTrue("Processor must implement IProcessor", processor instanceof IProcessor);
    }

    @Test
    public void testConstructorDoesNotValidateCollaborators() {
        final Processor processorWithNulls = new Processor(null, null, null, null, null, null, null);
        assertNotNull(processorWithNulls);
        assertTrue(processorWithNulls instanceof IProcessor);
    }

    @Test
    public void testExecuteRunsTheCompletePipeline() throws Exception {
        givenAWorkingConfiguration();

        processor.execute(configuration);

        verifyFhirVersionSet(contextProvider, fhirVersion("R4"));
        verify(packageRegistry).clear();
        verify(packageRegistry).register(FIRST_PACKAGE_FILE);
        verify(generatedTypeNameRegistry).setConfiguration(configuration);
        verify(dependencyGraphBuilder).build();
        verify(valueSetGenerator, never())
                .generate(any(ProcessConfiguration.class), any(ValueSetEnumConfiguration.class));
        verify(structureDefinitionGenerator, never())
                .generate(any(ProcessConfiguration.class), any(ITypeInformation.class));
    }

    @Test
    public void testExecuteProcessesTheConfigurationInOrder() throws Exception {
        givenAWorkingConfiguration();

        processor.execute(configuration);

        final InOrder inOrder = inOrder(packageRegistry, generatedTypeNameRegistry, dependencyGraphBuilder);
        inOrder.verify(packageRegistry).clear();
        inOrder.verify(packageRegistry).register(FIRST_PACKAGE_FILE);
        inOrder.verify(generatedTypeNameRegistry).setConfiguration(configuration);
        inOrder.verify(dependencyGraphBuilder).build();
    }

    @Test
    public void testExecuteConfiguresEachSupportedFhirVersion() throws Exception {
        for (final String versionName : Arrays.asList("R4", "R4B", "R5")) {
            setUp();
            givenAWorkingConfiguration();
            doReturn(fhirVersion(versionName)).when(configuration).getFhirVersion();

            processor.execute(configuration);

            verifyFhirVersionSet(contextProvider, fhirVersion(versionName));
        }
    }

    // ---------------------------------------------------------------------------------------------
    // configureFhirVersion(...)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testExecuteFailsWhenTheFhirVersionIsNotConfigured() throws Exception {
        doReturn(null).when(configuration).getFhirVersion();

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("FHIR version is not configured", exception.getMessage());
        assertNull(exception.getCause());
        verify(packageRegistry, never()).clear();
    }

    @Test
    public void testExecuteFailsWithUnsupportedFhirVersionException() throws Exception {
        final Object unsupportedVersion = unsupportedFhirVersion();
        if (unsupportedVersion == null) {
            return; // every available version is supported - nothing to test
        }
        doReturn(unsupportedVersion).when(configuration).getFhirVersion();

        final UnsupportedFHIRVersionException exception = expectThrows(
                UnsupportedFHIRVersionException.class, () -> processor.execute(configuration));

        assertNotNull(exception);
        verify(packageRegistry, never()).clear();
        verify(generatedTypeNameRegistry, never()).setConfiguration(any(ProcessConfiguration.class));
    }

    // ---------------------------------------------------------------------------------------------
    // registerPackages(...)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testExecuteFailsWhenNoPackageSourceIsConfigured() throws Exception {
        doReturn(fhirVersion("R4")).when(configuration).getFhirVersion();
        doReturn(ImmutableList.of()).when(configuration).getPackageSources();

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("No source packages have been specified", exception.getMessage());
        verify(packageRegistry, never()).clear();
    }

    @Test
    public void testExecuteFailsWhenAPackageSourceHasNoFile() throws Exception {
        doReturn(fhirVersion("R4")).when(configuration).getFhirVersion();
        givenPackageSources(Optional.<File>empty());

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Unable to register a source package", exception.getMessage());
        assertNull(exception.getCause());
        verify(packageRegistry).clear();
        verify(packageRegistry, never()).register(any(File.class));
    }

    @Test
    public void testExecuteWrapsPackageFileExceptionIntoProcessException() throws Exception {
        doReturn(fhirVersion("R4")).when(configuration).getFhirVersion();
        givenPackageSources(Optional.of(FIRST_PACKAGE_FILE));
        final PackageFileException cause = new PackageFileException("the package file is corrupted");
        when(packageRegistry.register(FIRST_PACKAGE_FILE)).thenThrow(cause);

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Unable to register a source package", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void testExecuteRegistersEveryConfiguredPackageSource() throws Exception {
        doReturn(fhirVersion("R4")).when(configuration).getFhirVersion();
        givenPackageSources(Optional.of(FIRST_PACKAGE_FILE), Optional.of(SECOND_PACKAGE_FILE));
        when(packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.<String>of());
        doReturn(ImmutableList.of()).when(configuration).getValueSetEnums();
        doReturn(ImmutableList.of()).when(configuration).getStructureDefinitionClasses();
        when(dependencyGraphBuilder.build()).thenReturn(dependencyGraph);
        when(dependencyGraph.getNodes()).thenReturn(ImmutableList.<IDependencyNode>of());
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.<IDependencyNode>of());

        processor.execute(configuration);

        verify(packageRegistry).register(FIRST_PACKAGE_FILE);
        verify(packageRegistry).register(SECOND_PACKAGE_FILE);
        verify(packageRegistry, times(1)).clear();
    }

    @Test
    public void testExecuteContinuesWhenPackageDependenciesAreUnmet() throws Exception {
        givenAWorkingConfiguration();
        when(packageRegistry.getUnmetPackageDependencies())
                .thenReturn(ImmutableList.of("hl7.fhir.r4.core#4.0.1", "terminology#1.8.0"));

        processor.execute(configuration); // must not throw

        verify(dependencyGraphBuilder).build();
    }

    // ---------------------------------------------------------------------------------------------
    // generateTypeNames(...)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testExecuteWrapsGeneratorExceptionFromTheTypeNameRegistry() throws Exception {
        givenAWorkingConfiguration();
        final GeneratorException cause = new GeneratorException("the target namespace is invalid");
        doThrow(cause).when(generatedTypeNameRegistry).setConfiguration(configuration);

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("The configuration contains invalid namespace or target name settings", exception.getMessage());
        assertSame(cause, exception.getCause());
        verify(dependencyGraphBuilder, never()).build();
    }

    // ---------------------------------------------------------------------------------------------
    // buildDependencyGraph(...) / addResourceToDependencyGraph(...)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testExecuteAddsAllConfiguredResourcesToTheDependencyGraph() throws Exception {
        givenAWorkingConfiguration();
        useValueSets(valueSetConfiguration(VALUE_SET_URI));
        useStructureDefinitions(structureDefinitionConfiguration(STRUCTURE_DEFINITION_URI));
        final IBaseResource valueSetResource = mock(IBaseResource.class);
        final IBaseResource structureDefinitionResource = mock(IBaseResource.class);
        when(packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(valueSetResource));
        when(packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(structureDefinitionResource));

        processor.execute(configuration);

        verify(packageRegistry).getUniqueResource(VALUE_SET_URI);
        verify(packageRegistry).getUniqueResource(STRUCTURE_DEFINITION_URI);
        verify(dependencyGraphBuilder).addResource(valueSetResource);
        verify(dependencyGraphBuilder).addResource(structureDefinitionResource);
    }

    @Test
    public void testExecuteFailsWhenAResourceURIIsAmbiguous() throws Exception {
        givenAWorkingConfiguration();
        useValueSets(valueSetConfiguration(VALUE_SET_URI));
        when(packageRegistry.getUniqueResource(VALUE_SET_URI))
                .thenThrow(new AmbiguousResourceURIException(VALUE_SET_URI));

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Unable to load Resource " + VALUE_SET_URI, exception.getMessage());
        assertTrue(exception.getCause() instanceof AmbiguousResourceURIException);
        verify(dependencyGraphBuilder, never()).addResource(any(IBaseResource.class));
        verify(dependencyGraphBuilder, never()).build();
    }

    @Test
    public void testExecuteFailsWhenAResourceCannotBeFound() throws Exception {
        givenAWorkingConfiguration();
        useStructureDefinitions(structureDefinitionConfiguration(STRUCTURE_DEFINITION_URI));
        when(packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI)).thenReturn(Optional.<IBaseResource>empty());

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Unable to load Resource " + STRUCTURE_DEFINITION_URI, exception.getMessage());
        assertNull(exception.getCause());
        verify(dependencyGraphBuilder, never()).addResource(any(IBaseResource.class));
    }

    @Test
    public void testExecuteFailsWhenAResourceCannotBeAddedToTheGraph() throws Exception {
        givenAWorkingConfiguration();
        useValueSets(valueSetConfiguration(VALUE_SET_URI));
        final IBaseResource valueSetResource = mock(IBaseResource.class);
        when(packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(valueSetResource));
        final DependencyException cause = new DependencyException("no such resource type");
        doThrow(cause).when(dependencyGraphBuilder).addResource(valueSetResource);

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals(
                "Unable to add Resource " + VALUE_SET_URI + " to the dependency graph builder",
                exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void testExecuteFailsWhenTheDependencyGraphCannotBeBuilt() throws Exception {
        givenAWorkingConfiguration();
        final DependencyException cause = new DependencyException("cycle detected");
        when(dependencyGraphBuilder.build()).thenThrow(cause);

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Error building dependency graph", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    // ---------------------------------------------------------------------------------------------
    // checkDependencies(...) / collectConfiguredResources(...)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testExecuteReportsUncoveredDependenciesWithoutFailing() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode uncoveredNode =
                dependencyNode(UNCOVERED_URI, Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.<IBaseResource>empty(), Optional.empty());
        final IDependencyNode dependentNode = dependencyNode(DEPENDENT_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.<IBaseResource>empty(), Optional.empty());
        final IDependency dependency = mock(IDependency.class);
        when(dependency.getOrigin()).thenReturn(IDependency.Origin.TYPE_PROFILE);
        when(dependency.getDependent()).thenReturn(dependentNode);
        when(dependencyGraph.getNodes()).thenReturn(ImmutableList.of(uncoveredNode));
        when(dependencyGraph.getDependentOrigins(uncoveredNode))
                .thenReturn(ImmutableSet.of(IDependency.Origin.BASE_DEFINITION));
        when(dependencyGraph.getDependents(uncoveredNode)).thenReturn(ImmutableList.of(dependency));

        processor.execute(configuration); // only a warning is expected

        verify(dependencyGraph).getDependentOrigins(uncoveredNode);
        verify(dependencyGraph).getDependents(uncoveredNode);
    }

    @Test
    public void testExecuteIgnoresNodesCoveredByTheFrameworkBaseClasses() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode coveredNode = dependencyNode(UNCOVERED_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.<IBaseResource>empty(),
                presentFrameworkType());
        when(dependencyGraph.getNodes()).thenReturn(ImmutableList.of(coveredNode));

        processor.execute(configuration);

        verify(dependencyGraph, never()).getDependentOrigins(any(IDependencyNode.class));
        verify(dependencyGraph, never()).getDependents(any(IDependencyNode.class));
    }

    @Test
    public void testExecuteIgnoresConfiguredStructureDefinitions() throws Exception {
        givenAWorkingConfiguration();
        useStructureDefinitions(structureDefinitionConfiguration(STRUCTURE_DEFINITION_URI));
        when(packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(mock(IBaseResource.class)));
        final IDependencyNode configuredNode = dependencyNode(STRUCTURE_DEFINITION_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.<IBaseResource>empty(),
                Optional.empty());
        when(dependencyGraph.getNodes()).thenReturn(ImmutableList.of(configuredNode));

        processor.execute(configuration);

        verify(dependencyGraph, never()).getDependentOrigins(any(IDependencyNode.class));
    }

    @Test
    public void testExecuteIgnoresDependenciesWithIrrelevantOrigins() throws Exception {
        givenAWorkingConfiguration();
        useValueSets(valueSetConfiguration(VALUE_SET_URI));
        when(packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(mock(IBaseResource.class)));
        final IDependencyNode uncoveredNode = dependencyNode(UNCOVERED_URI,
                Optional.of(FhirResourceType.VALUE_SET), Optional.<IBaseResource>empty(), Optional.empty());
        when(dependencyGraph.getNodes()).thenReturn(ImmutableList.of(uncoveredNode));
        when(dependencyGraph.getDependentOrigins(uncoveredNode))
                .thenReturn(ImmutableSet.of(IDependency.Origin.CODE_SYSTEM_VALUE_SET));

        processor.execute(configuration);

        verify(dependencyGraph).getDependentOrigins(uncoveredNode);
        verify(dependencyGraph, never()).getDependents(any(IDependencyNode.class));
    }

    @Test
    public void testExecuteSortsAndReportsMultipleUncoveredDependencies() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode first = dependencyNode(UNCOVERED_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.<IBaseResource>empty(),
                Optional.empty());
        final IDependencyNode second = dependencyNode(OTHER_UNCOVERED_URI,
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.<IBaseResource>empty(),
                Optional.empty());
        when(dependencyGraph.getNodes()).thenReturn(ImmutableList.of(first, second));
        when(dependencyGraph.getDependentOrigins(any(IDependencyNode.class)))
                .thenReturn(ImmutableSet.of(IDependency.Origin.TYPE_CODE));
        when(dependencyGraph.getDependents(any(IDependencyNode.class)))
                .thenReturn(ImmutableList.<IDependency>of());

        processor.execute(configuration); // sorting must not fail although getResource() is empty

        verify(dependencyGraph).getDependents(first);
        verify(dependencyGraph).getDependents(second);
    }

    @Test
    public void testExecutePropagatesIllegalStateExceptionForAnUnsortedGraph() throws Exception {
        givenAWorkingConfiguration();
        when(dependencyGraph.getOrderedNodeList()).thenThrow(new IllegalStateException("graph is not sorted"));

        final Throwable thrown = expectThrows(IllegalStateException.class, () -> processor.execute(configuration));

        assertTrue(thrown instanceof IllegalStateException);
        verify(structureDefinitionGenerator, never())
                .generate(any(ProcessConfiguration.class), any(ITypeInformation.class));
    }

    // ---------------------------------------------------------------------------------------------
    // generateEnums(...)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testExecuteGeneratesAnEnumPerConfiguredValueSet() throws Exception {
        givenAWorkingConfiguration();
        final ValueSetEnumConfiguration valueSetEnumConfiguration = valueSetConfiguration(VALUE_SET_URI);
        useValueSets(valueSetEnumConfiguration);
        when(packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(mock(IBaseResource.class)));

        processor.execute(configuration);

        verify(valueSetGenerator).generate(configuration, valueSetEnumConfiguration);
    }

    @Test
    public void testExecuteSkipsEnumGenerationWhenNoValueSetIsConfigured() throws Exception {
        givenAWorkingConfiguration();

        processor.execute(configuration);

        verify(valueSetGenerator, never())
                .generate(any(ProcessConfiguration.class), any(ValueSetEnumConfiguration.class));
    }

    @Test
    public void testExecuteWrapsGeneratorExceptionFromTheValueSetGenerator() throws Exception {
        givenAWorkingConfiguration();
        final ValueSetEnumConfiguration valueSetEnumConfiguration = valueSetConfiguration(VALUE_SET_URI);
        useValueSets(valueSetEnumConfiguration);
        when(packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(mock(IBaseResource.class)));
        final GeneratorException cause = new GeneratorException("unknown codesystem");
        doThrow(cause).when(valueSetGenerator).generate(configuration, valueSetEnumConfiguration);

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Unable to generate an enum to represent the value set " + VALUE_SET_URI,
                exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    // ---------------------------------------------------------------------------------------------
    // generateClasses(...)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testExecuteGeneratesClassesForGeneratedTypeInformation() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode node = structureDefinitionNode(STRUCTURE_DEFINITION_URI);
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node));
        final ITypeInformation typeInformation = mock(ITypeInformation.class);
        when(typeInformation.isGenerated()).thenReturn(true);
        when(typeInformationBuilder.buildTypeInformation(configuration, node))
                .thenReturn(Optional.of(typeInformation));

        processor.execute(configuration);

        verify(typeInformationBuilder).buildTypeInformation(configuration, node);
        verify(structureDefinitionGenerator).generate(configuration, typeInformation);
    }

    @Test
    public void testExecuteSkipsGenerationWhenNoTypeInformationIsAvailable() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode node = structureDefinitionNode(STRUCTURE_DEFINITION_URI);
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node));
        when(typeInformationBuilder.buildTypeInformation(configuration, node))
                .thenReturn(Optional.<ITypeInformation>empty());

        processor.execute(configuration);

        verify(structureDefinitionGenerator, never())
                .generate(any(ProcessConfiguration.class), any(ITypeInformation.class));
    }

    @Test
    public void testExecuteSkipsGenerationWhenTheTypeIsNotGenerated() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode node = structureDefinitionNode(STRUCTURE_DEFINITION_URI);
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node));
        final ITypeInformation typeInformation = mock(ITypeInformation.class);
        when(typeInformation.isGenerated()).thenReturn(false);
        when(typeInformationBuilder.buildTypeInformation(configuration, node))
                .thenReturn(Optional.of(typeInformation));

        processor.execute(configuration);

        verify(typeInformationBuilder).buildTypeInformation(configuration, node);
        verify(structureDefinitionGenerator, never())
                .generate(any(ProcessConfiguration.class), any(ITypeInformation.class));
    }

    @Test
    public void testExecuteOnlyGeneratesClassesForStructureDefinitionNodes() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode valueSetNode = dependencyNode(VALUE_SET_URI,
                Optional.of(FhirResourceType.VALUE_SET), Optional.<IBaseResource>empty(), Optional.empty());
        final IDependencyNode structureDefinitionNode = structureDefinitionNode(STRUCTURE_DEFINITION_URI);
        when(dependencyGraph.getOrderedNodeList())
                .thenReturn(ImmutableList.of(valueSetNode, structureDefinitionNode));
        when(typeInformationBuilder.buildTypeInformation(any(ProcessConfiguration.class),
                any(IDependencyNode.class))).thenReturn(Optional.<ITypeInformation>empty());

        processor.execute(configuration);

        verify(typeInformationBuilder, times(1))
                .buildTypeInformation(any(ProcessConfiguration.class), any(IDependencyNode.class));
        verify(typeInformationBuilder, never()).buildTypeInformation(configuration, valueSetNode);
    }

    @Test
    public void testExecuteSkipsNodesWithoutAResourceType() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode nodeWithoutType = dependencyNode(UNKNOWN_TYPE_NODE_URI,
                Optional.<FhirResourceType>empty(), Optional.<IBaseResource>empty(), Optional.empty());
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(nodeWithoutType));

        processor.execute(configuration);

        verify(typeInformationBuilder, never())
                .buildTypeInformation(any(ProcessConfiguration.class), any(IDependencyNode.class));
    }

    @Test
    public void testExecuteWrapsGeneratorExceptionFromTheTypeInformationBuilder() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode node = structureDefinitionNode(STRUCTURE_DEFINITION_URI);
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node));
        final GeneratorException cause = new GeneratorException("cannot snapshot the definition");
        when(typeInformationBuilder.buildTypeInformation(configuration, node)).thenThrow(cause);

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Unable to generate StructureDefinition type information", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void testExecuteWrapsGeneratorExceptionFromTheStructureDefinitionGenerator() throws Exception {
        givenAWorkingConfiguration();
        final IDependencyNode node = structureDefinitionNode(STRUCTURE_DEFINITION_URI);
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node));
        final ITypeInformation typeInformation = mock(ITypeInformation.class);
        when(typeInformation.isGenerated()).thenReturn(true);
        // getTypeName() returns a TypeName - a marker object is sufficient because it is only stringified
        doReturn(namedType("PatientExtensions")).when(typeInformation).getTypeName();
        when(typeInformationBuilder.buildTypeInformation(configuration, node))
                .thenReturn(Optional.of(typeInformation));
        final GeneratorException cause = new GeneratorException("illegal class name");
        doThrow(cause).when(structureDefinitionGenerator).generate(configuration, typeInformation);

        final ProcessException exception =
                expectThrows(ProcessException.class, () -> processor.execute(configuration));

        assertEquals("Unable to generate StructureDefinition class PatientExtensions", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    // ---------------------------------------------------------------------------------------------
    // fixtures / helpers
    // ---------------------------------------------------------------------------------------------

    private Processor newProcessor() {
        return new Processor(contextProvider, packageRegistry, dependencyGraphBuilder,
                generatedTypeNameRegistry, valueSetGenerator, typeInformationBuilder,
                structureDefinitionGenerator);
    }

    /** A minimal configuration that reaches the end of the pipeline without generating anything. */
    private void givenAWorkingConfiguration() throws Exception {
        doReturn(fhirVersion("R4")).when(configuration).getFhirVersion();
        givenPackageSources(Optional.of(FIRST_PACKAGE_FILE));
        when(packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.<String>of());
        doReturn(ImmutableList.of()).when(configuration).getValueSetEnums();
        doReturn(ImmutableList.of()).when(configuration).getStructureDefinitionClasses();
        when(dependencyGraphBuilder.build()).thenReturn(dependencyGraph);
        when(dependencyGraph.getNodes()).thenReturn(ImmutableList.<IDependencyNode>of());
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.<IDependencyNode>of());
    }

    private void givenPackageSources(final Optional<File>... sourceFiles) throws Exception {
        final List<Object> packageSources = new ArrayList<>();
        for (final Optional<File> sourceFile : sourceFiles) {
            packageSources.add(packageSourceConfiguration(sourceFile));
        }
        doReturn(packageSources).when(configuration).getPackageSources();
    }

    private void useValueSets(final ValueSetEnumConfiguration... valueSetConfigurations) {
        doReturn(Arrays.asList(valueSetConfigurations)).when(configuration).getValueSetEnums();
    }

    private void useStructureDefinitions(
            final StructureDefinitionClassConfiguration... structureDefinitionConfigurations) {
        doReturn(Arrays.asList(structureDefinitionConfigurations))
                .when(configuration).getStructureDefinitionClasses();
    }

    private static ValueSetEnumConfiguration valueSetConfiguration(final URI valueSetURI) {
        final ValueSetEnumConfiguration valueSetEnumConfiguration = mock(ValueSetEnumConfiguration.class);
        when(valueSetEnumConfiguration.getValueSet()).thenReturn(valueSetURI);
        return valueSetEnumConfiguration;
    }

    private static StructureDefinitionClassConfiguration structureDefinitionConfiguration(final URI uri) {
        final StructureDefinitionClassConfiguration structureDefinitionClassConfiguration =
                mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionClassConfiguration.getStructureDefinition()).thenReturn(uri);
        return structureDefinitionClassConfiguration;
    }

    private static IDependencyNode structureDefinitionNode(final URI uri) {
        return dependencyNode(uri, Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.<IBaseResource>empty(), Optional.empty());
    }

    private static IDependencyNode dependencyNode(final URI resourceURI,
            final Optional<FhirResourceType> resourceType,
            final Optional<IBaseResource> resource,
            final Optional<Object> frameworkType) {
        final IDependencyNode node = mock(IDependencyNode.class);
        when(node.getResourceURI()).thenReturn(resourceURI);
        when(node.getResourceType()).thenReturn(resourceType);
        when(node.getResource()).thenReturn(resource);
        // getFrameworkType() returns Optional<TypeName>; only isEmpty() is evaluated by the processor
        doReturn(frameworkType).when(node).getFrameworkType();
        return node;
    }

    private static Optional<Object> presentFrameworkType() {
        return Optional.of(new Object());
    }

    private static Object namedType(final String name) {
        return new Object() {
            @Override
            public String toString() {
                return name;
            }
        };
    }

    /**
     * Creates a mock of the package source configuration returned by
     * {@code ProcessConfiguration#getPackageSources()} without a compile time dependency on its type.
     */
    private static Object packageSourceConfiguration(final Optional<File> sourceFile) throws Exception {
        final Class<?> packageSourceType = packageSourceType();
        final Object packageSource = mock(packageSourceType);
        org.mockito.Mockito.doReturn(sourceFile).when(packageSource);
        packageSourceType.getMethod("getSourceFile").invoke(packageSource);
        return packageSource;
    }

    private static Class<?> packageSourceType() throws Exception {
        final Method getter = ProcessConfiguration.class.getMethod("getPackageSources");
        final Type returnType = getter.getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            final Type elementType = ((ParameterizedType) returnType).getActualTypeArguments()[0];
            if (elementType instanceof Class) {
                return (Class<?>) elementType;
            }
        }
        if (returnType instanceof Class && ((Class<?>) returnType).isArray()) {
            return ((Class<?>) returnType).getComponentType();
        }
        throw new IllegalStateException("Unable to resolve the package source configuration type");
    }

    /** Resolves the {@code FhirVersionEnum} type used by {@link IContextProvider#setFhirVersion}. */
    private static Class<?> fhirVersionEnumType() {
        final List<Class<?>> candidates = new ArrayList<>();
        for (final Method method : IContextProvider.class.getMethods()) {
            if ("setFhirVersion".equals(method.getName()) && method.getParameterCount() == 1) {
                candidates.add(method.getParameterTypes()[0]);
            }
        }
        try {
            candidates.add(ProcessConfiguration.class.getMethod("getFhirVersion").getReturnType());
        } catch (final NoSuchMethodException ignored) {
            // not available - the other candidate is used
        }
        for (final Class<?> candidate : candidates) {
            if (candidate.isEnum()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to resolve the FHIR version enum type");
    }

    private static Object fhirVersion(final String constantName) {
        for (final Object constant : fhirVersionEnumType().getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(constantName)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unknown FHIR version: " + constantName);
    }

    private static Object unsupportedFhirVersion() {
        for (final Object constant : fhirVersionEnumType().getEnumConstants()) {
            final String name = ((Enum<?>) constant).name();
            if (!"R4".equals(name) && !"R4B".equals(name) && !"R5".equals(name)) {
                return constant;
            }
        }
        return null;
    }

    private static void verifyFhirVersionSet(final IContextProvider contextProvider, final Object expectedVersion)
            throws Exception {
        final Method setter = fhirVersionEnumType().getMethod("setFhirVersion", fhirVersionEnumType());
        try {
            setter.invoke(org.mockito.Mockito.verify(contextProvider), expectedVersion);
        } catch (final InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException) {
                throw (RuntimeException) e.getCause();
            }
            throw e;
        }
    }

    @FunctionalInterface
    private interface Executable {
        void run() throws Exception;
    }

    private static <T extends Throwable> T expectThrows(final Class<T> expectedType, final Executable executable) {
        try {
            executable.run();
        } catch (final Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                return expectedType.cast(thrown);
            }
            throw new AssertionError("Expected " + expectedType.getName() + " but got " + thrown.getClass().getName(),
                    thrown);
        }
        throw new AssertionError("Expected an exception of type " + expectedType.getName()
                + " but no exception was thrown");
    }
}
