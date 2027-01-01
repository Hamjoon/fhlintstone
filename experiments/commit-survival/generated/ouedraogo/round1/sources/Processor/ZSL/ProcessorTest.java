
/*
 * Tests for {@link Processor}.
 *
 * The Processor collaborates with a number of framework services which are
 * provided by dependency injection.  Because those services are interfaces of
 * the library under test (and {@link ProcessConfiguration} is a final class
 * without a usable public constructor) they are created with Mockito.  The
 * private helper methods of the processor are exercised through reflection so
 * that every single code path of the class can be covered, while the public
 * entry point {@link Processor#execute(ProcessConfiguration)} is tested as well.
 */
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
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Predicate;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import org.mockito.Mockito;

/**
 * Test case for {@link Processor}.
 */
public class ProcessorTest {

    private static final Class<?>[] CONFIG_TYPES = new Class<?>[] { ProcessConfiguration.class };

    private static final Class<?>[] URI_TYPES = new Class<?>[] { URI.class };

    private static final Class<?>[] CONFIG_GRAPH_TYPES =
            new Class<?>[] { ProcessConfiguration.class, IDependencyGraph.class };

    private static final URI VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");

    private static final URI OTHER_VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender-old");

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient");

    private static final URI MISSING_RESOURCE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/missing-resource");

    private static final URI OTHER_MISSING_RESOURCE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/also-missing");

    private IContextProvider contextProvider;
    private IPackageRegistry packageRegistry;
    private IDependencyGraphBuilder dependencyGraphBuilder;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IValueSetGenerator valueSetGenerator;
    private ITypeInformationBuilder typeInformationBuilder;
    private IStructureDefinitionGenerator structureDefinitionGenerator;
    private ProcessConfiguration configuration;
    private Processor processor;

    @Before
    public void setUp() {
        this.contextProvider = mock(IContextProvider.class);
        this.packageRegistry = mock(IPackageRegistry.class);
        this.dependencyGraphBuilder = mock(IDependencyGraphBuilder.class);
        this.generatedTypeNameRegistry = mock(IGeneratedTypeNameRegistry.class);
        this.valueSetGenerator = mock(IValueSetGenerator.class);
        this.typeInformationBuilder = mock(ITypeInformationBuilder.class);
        this.structureDefinitionGenerator = mock(IStructureDefinitionGenerator.class);
        this.configuration = mock(ProcessConfiguration.class);
        this.processor = new Processor(
                this.contextProvider,
                this.packageRegistry,
                this.dependencyGraphBuilder,
                this.generatedTypeNameRegistry,
                this.valueSetGenerator,
                this.typeInformationBuilder,
                this.structureDefinitionGenerator);
    }

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    /**
     * Stubs the configuration to return empty lists for all collection based accessors.
     */
    private void stubEmptyLists() {
        doReturn(ImmutableList.of()).when(this.configuration).getPackageSources();
        doReturn(ImmutableList.of()).when(this.configuration).getValueSetEnums();
        doReturn(ImmutableList.of()).when(this.configuration).getStructureDefinitionClasses();
    }

    /**
     * Invokes a private method of the processor and rethrows the original cause.
     */
    private Object invokePrivate(final String methodName, final Class<?>[] parameterTypes, final Object... arguments)
            throws Throwable {
        final Method method = Processor.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(this.processor, arguments);
        } catch (final InvocationTargetException e) {
            throw e.getCause();
        }
    }

    /**
     * Determines a constant of the FHIR version enum by using the public constructor of
     * {@link UnsupportedFHIRVersionException} to locate the enum type.
     */
    private static Object findFhirVersionConstant(final Predicate<String> nameFilter) {
        for (final Constructor<?> constructor : UnsupportedFHIRVersionException.class.getConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isEnum()) {
                for (final Object constant : parameterTypes[0].getEnumConstants()) {
                    final String name = ((Enum<?>) constant).name();
                    if (nameFilter.test(name)) {
                        return constant;
                    }
                }
            }
        }
        throw new IllegalStateException("Unable to determine a FHIR version enum constant");
    }

    private static boolean isSupportedVersion(final String name) {
        return "R4".equals(name) || "R4B".equals(name) || "R5".equals(name);
    }

    private IDependencyNode node(final URI resourceURI, final FhirResourceType resourceType) {
        final IDependencyNode node = mock(IDependencyNode.class);
        doReturn(resourceURI).when(node).getResourceURI();
        doReturn(resourceType == null ? Optional.empty() : Optional.of(resourceType)).when(node).getResourceType();
        doReturn(Optional.empty()).when(node).getFrameworkType();
        return node;
    }

    // -----------------------------------------------------------------------------------------
    // general
    // -----------------------------------------------------------------------------------------

    @Test
    public void testProcessorImplementsIProcessor() {
        assertTrue(this.processor instanceof IProcessor);
    }

    // -----------------------------------------------------------------------------------------
    // execute()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testExecuteWithMissingFhirVersionThrowsProcessException() {
        doReturn(null).when(this.configuration).getFhirVersion();
        try {
            this.processor.execute(this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("FHIR version is not configured"));
        }
        verifyNoInteractions(this.contextProvider);
        verifyNoInteractions(this.packageRegistry);
        verifyNoInteractions(this.dependencyGraphBuilder);
    }

    @Test
    public void testExecuteWithUnsupportedFhirVersionThrowsUnsupportedFHIRVersionException() {
        final Object unsupportedVersion =
                findFhirVersionConstant(name -> !isSupportedVersion(name));
        doReturn(unsupportedVersion).when(this.configuration).getFhirVersion();
        try {
            this.processor.execute(this.configuration);
            fail("Expected an UnsupportedFHIRVersionException to be thrown");
        } catch (final UnsupportedFHIRVersionException e) {
            // expected
        }
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    public void testExecuteWithValidFhirVersionButWithoutPackageSourcesThrowsProcessException() {
        doReturn(findFhirVersionConstant("R4"::equals)).when(this.configuration).getFhirVersion();
        stubEmptyLists();
        try {
            this.processor.execute(this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("No source packages have been specified"));
        }
        verify(this.contextProvider).setFhirVersion(any());
        verifyNoInteractions(this.packageRegistry);
        verifyNoInteractions(this.generatedTypeNameRegistry);
    }

    // -----------------------------------------------------------------------------------------
    // configureFhirVersion()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConfigureFhirVersionWithNullVersionThrowsProcessException() throws Throwable {
        doReturn(null).when(this.configuration).getFhirVersion();
        try {
            invokePrivate("configureFhirVersion", CONFIG_TYPES, this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("FHIR version is not configured"));
        }
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    public void testConfigureFhirVersionSetsSupportedVersionsOnContextProvider() throws Throwable {
        for (final String supported : new String[] { "R4", "R4B", "R5" }) {
            Mockito.clearInvocations(this.contextProvider);
            doReturn(findFhirVersionConstant(supported::equals)).when(this.configuration).getFhirVersion();
            invokePrivate("configureFhirVersion", CONFIG_TYPES, this.configuration);
            verify(this.contextProvider).setFhirVersion(any());
        }
    }

    @Test
    public void testConfigureFhirVersionWithUnsupportedVersionThrowsUnsupportedFHIRVersionException()
            throws Throwable {
        final Object unsupportedVersion = findFhirVersionConstant(name -> !isSupportedVersion(name));
        doReturn(unsupportedVersion).when(this.configuration).getFhirVersion();
        try {
            invokePrivate("configureFhirVersion", CONFIG_TYPES, this.configuration);
            fail("Expected an UnsupportedFHIRVersionException to be thrown");
        } catch (final UnsupportedFHIRVersionException e) {
            // expected
        }
        verifyNoInteractions(this.contextProvider);
    }

    // -----------------------------------------------------------------------------------------
    // registerPackages()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testRegisterPackagesWithoutSourcesThrowsProcessException() throws Throwable {
        stubEmptyLists();
        try {
            invokePrivate("registerPackages", CONFIG_TYPES, this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("No source packages have been specified"));
        }
        verifyNoInteractions(this.packageRegistry);
    }

    // -----------------------------------------------------------------------------------------
    // generateTypeNames()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGenerateTypeNamesAppliesConfiguration() throws Throwable {
        invokePrivate("generateTypeNames", CONFIG_TYPES, this.configuration);
        verify(this.generatedTypeNameRegistry).setConfiguration(this.configuration);
    }

    @Test
    public void testGenerateTypeNamesWithInvalidConfigurationThrowsProcessException() throws Throwable {
        final GeneratorException cause = new GeneratorException("invalid namespace settings");
        doThrow(cause).when(this.generatedTypeNameRegistry).setConfiguration(this.configuration);
        try {
            invokePrivate("generateTypeNames", CONFIG_TYPES, this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("The configuration contains invalid namespace or target name settings"));
            assertSame(cause, e.getCause());
        }
    }

    // -----------------------------------------------------------------------------------------
    // collectConfiguredResources()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testCollectConfiguredResourcesWithoutConfigurationReturnsEmptySet() throws Throwable {
        stubEmptyLists();
        final Collection<?> resources =
                (Collection<?>) invokePrivate("collectConfiguredResources", CONFIG_TYPES, this.configuration);
        assertTrue(resources.isEmpty());
    }

    @Test
    public void testCollectConfiguredResourcesReturnsValueSetsAndStructureDefinitions() throws Throwable {
        final ValueSetEnumConfiguration valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        doReturn(VALUE_SET_URI).when(valueSetConfiguration).getValueSet();
        final StructureDefinitionClassConfiguration structureDefinitionConfiguration =
                mock(StructureDefinitionClassConfiguration.class);
        doReturn(STRUCTURE_DEFINITION_URI).when(structureDefinitionConfiguration).getStructureDefinition();
        doReturn(ImmutableList.of(valueSetConfiguration)).when(this.configuration).getValueSetEnums();
        doReturn(ImmutableList.of(structureDefinitionConfiguration)).when(this.configuration)
                .getStructureDefinitionClasses();

        final Collection<?> resources =
                (Collection<?>) invokePrivate("collectConfiguredResources", CONFIG_TYPES, this.configuration);

        assertEquals(2, resources.size());
        assertTrue(resources.contains(VALUE_SET_URI));
        assertTrue(resources.contains(STRUCTURE_DEFINITION_URI));
    }

    // -----------------------------------------------------------------------------------------
    // buildDependencyGraph()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testBuildDependencyGraphWithoutResourcesBuildsGraph() throws Throwable {
        stubEmptyLists();
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(graph).when(this.dependencyGraphBuilder).build();

        final Object result = invokePrivate("buildDependencyGraph", CONFIG_TYPES, this.configuration);

        assertSame(graph, result);
        verify(this.dependencyGraphBuilder).build();
        verify(this.dependencyGraphBuilder, never()).addResource(any());
    }

    @Test
    public void testBuildDependencyGraphAddsConfiguredResources() throws Throwable {
        final ValueSetEnumConfiguration valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        doReturn(VALUE_SET_URI).when(valueSetConfiguration).getValueSet();
        final StructureDefinitionClassConfiguration structureDefinitionConfiguration =
                mock(StructureDefinitionClassConfiguration.class);
        doReturn(STRUCTURE_DEFINITION_URI).when(structureDefinitionConfiguration).getStructureDefinition();
        doReturn(ImmutableList.of(valueSetConfiguration)).when(this.configuration).getValueSetEnums();
        doReturn(ImmutableList.of(structureDefinitionConfiguration)).when(this.configuration)
                .getStructureDefinitionClasses();

        final IBaseResource valueSetResource = mock(IBaseResource.class);
        final IBaseResource structureDefinitionResource = mock(IBaseResource.class);
        doReturn(Optional.of(valueSetResource)).when(this.packageRegistry).getUniqueResource(VALUE_SET_URI);
        doReturn(Optional.of(structureDefinitionResource)).when(this.packageRegistry)
                .getUniqueResource(STRUCTURE_DEFINITION_URI);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(graph).when(this.dependencyGraphBuilder).build();

        final Object result = invokePrivate("buildDependencyGraph", CONFIG_TYPES, this.configuration);

        assertSame(graph, result);
        verify(this.dependencyGraphBuilder).addResource(valueSetResource);
        verify(this.dependencyGraphBuilder).addResource(structureDefinitionResource);
    }

    @Test
    public void testBuildDependencyGraphWithMissingResourceThrowsProcessException() throws Throwable {
        final ValueSetEnumConfiguration valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        doReturn(VALUE_SET_URI).when(valueSetConfiguration).getValueSet();
        doReturn(ImmutableList.of(valueSetConfiguration)).when(this.configuration).getValueSetEnums();
        doReturn(ImmutableList.of()).when(this.configuration).getStructureDefinitionClasses();
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(VALUE_SET_URI);

        try {
            invokePrivate("buildDependencyGraph", CONFIG_TYPES, this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to load Resource " + VALUE_SET_URI));
        }
    }

    @Test
    public void testBuildDependencyGraphWithDependencyExceptionThrowsProcessException() throws Throwable {
        stubEmptyLists();
        final DependencyException cause = new DependencyException("graph is broken");
        doThrow(cause).when(this.dependencyGraphBuilder).build();
        try {
            invokePrivate("buildDependencyGraph", CONFIG_TYPES, this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Error building dependency graph"));
            assertSame(cause, e.getCause());
        }
    }

    // -----------------------------------------------------------------------------------------
    // addResourceToDependencyGraph()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testAddResourceToDependencyGraphAddsResource() throws Throwable {
        final IBaseResource resource = mock(IBaseResource.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(STRUCTURE_DEFINITION_URI);

        invokePrivate("addResourceToDependencyGraph", URI_TYPES, STRUCTURE_DEFINITION_URI);

        verify(this.dependencyGraphBuilder).addResource(resource);
    }

    @Test
    public void testAddResourceToDependencyGraphWithUnknownResourceThrowsProcessException() throws Throwable {
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(MISSING_RESOURCE_URI);
        try {
            invokePrivate("addResourceToDependencyGraph", URI_TYPES, MISSING_RESOURCE_URI);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to load Resource " + MISSING_RESOURCE_URI));
        }
        verify(this.dependencyGraphBuilder, never()).addResource(any());
    }

    @Test
    public void testAddResourceToDependencyGraphWithAmbiguousResourceThrowsProcessException() throws Throwable {
        final AmbiguousResourceURIException cause = new AmbiguousResourceURIException(MISSING_RESOURCE_URI);
        doThrow(cause).when(this.packageRegistry).getUniqueResource(MISSING_RESOURCE_URI);
        try {
            invokePrivate("addResourceToDependencyGraph", URI_TYPES, MISSING_RESOURCE_URI);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to load Resource " + MISSING_RESOURCE_URI));
            assertSame(cause, e.getCause());
        }
        verify(this.dependencyGraphBuilder, never()).addResource(any());
    }

    @Test
    public void testAddResourceToDependencyGraphWithDependencyExceptionThrowsProcessException() throws Throwable {
        final IBaseResource resource = mock(IBaseResource.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(STRUCTURE_DEFINITION_URI);
        final DependencyException cause = new DependencyException("cannot add resource");
        doThrow(cause).when(this.dependencyGraphBuilder).addResource(resource);
        try {
            invokePrivate("addResourceToDependencyGraph", URI_TYPES, STRUCTURE_DEFINITION_URI);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(),
                    is("Unable to add Resource " + STRUCTURE_DEFINITION_URI + " to the dependency graph builder"));
            assertSame(cause, e.getCause());
        }
    }

    // -----------------------------------------------------------------------------------------
    // checkDependencies()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testCheckDependenciesWithoutNodesReturnsGraph() throws Throwable {
        stubEmptyLists();
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of()).when(graph).getNodes();
        doReturn(graph).when(this.dependencyGraphBuilder).build();

        final IDependencyGraph result =
                (IDependencyGraph) invokePrivate("checkDependencies", CONFIG_TYPES, this.configuration);

        assertSame(graph, result);
        verify(this.dependencyGraphBuilder).build();
    }

    @Test
    public void testCheckDependenciesReportsMissingDependencies() throws Throwable {
        stubEmptyLists();
        final IDependencyNode node = node(MISSING_RESOURCE_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getNodes();
        doReturn(ImmutableSet.of(IDependency.Origin.BASE_DEFINITION)).when(graph).getDependentOrigins(node);
        doReturn(ImmutableList.of()).when(graph).getDependents(node);
        doReturn(graph).when(this.dependencyGraphBuilder).build();

        final IDependencyGraph result =
                (IDependencyGraph) invokePrivate("checkDependencies", CONFIG_TYPES, this.configuration);

        assertSame(graph, result);
        verify(graph).getDependents(node);
    }

    @Test
    public void testCheckDependenciesIgnoresIrrelevantOrigins() throws Throwable {
        stubEmptyLists();
        final IDependencyNode node = node(MISSING_RESOURCE_URI, FhirResourceType.CODE_SYSTEM);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getNodes();
        doReturn(ImmutableSet.of(IDependency.Origin.CODE_SYSTEM_VALUE_SET)).when(graph).getDependentOrigins(node);
        doReturn(graph).when(this.dependencyGraphBuilder).build();

        final IDependencyGraph result =
                (IDependencyGraph) invokePrivate("checkDependencies", CONFIG_TYPES, this.configuration);

        assertSame(graph, result);
        verify(graph, never()).getDependents(any());
    }

    @Test
    public void testCheckDependenciesIgnoresConfiguredResources() throws Throwable {
        final ValueSetEnumConfiguration valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        doReturn(MISSING_RESOURCE_URI).when(valueSetConfiguration).getValueSet();
        doReturn(ImmutableList.of(valueSetConfiguration)).when(this.configuration).getValueSetEnums();
        doReturn(ImmutableList.of()).when(this.configuration).getStructureDefinitionClasses();

        final IDependencyNode node = node(MISSING_RESOURCE_URI, FhirResourceType.VALUE_SET);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getNodes();
        doReturn(graph).when(this.dependencyGraphBuilder).build();

        final IDependencyGraph result =
                (IDependencyGraph) invokePrivate("checkDependencies", CONFIG_TYPES, this.configuration);

        assertSame(graph, result);
        verify(graph, never()).getDependents(any());
    }

    @Test
    public void testCheckDependenciesSortsAndReportsMultipleMissingDependencies() throws Throwable {
        stubEmptyLists();
        final IDependencyNode first = node(OTHER_MISSING_RESOURCE_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyNode second = node(MISSING_RESOURCE_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyNode dependent = node(STRUCTURE_DEFINITION_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependency dependency = mock(IDependency.class);
        doReturn(IDependency.Origin.TYPE_PROFILE).when(dependency).getOrigin();
        doReturn(dependent).when(dependency).getDependent();

        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(first, second)).when(graph).getNodes();
        doReturn(ImmutableSet.of(IDependency.Origin.TYPE_CODE)).when(graph).getDependentOrigins(first);
        doReturn(ImmutableSet.of(IDependency.Origin.TYPE_PROFILE)).when(graph).getDependentOrigins(second);
        doReturn(ImmutableList.of(dependency)).when(graph).getDependents(first);
        doReturn(ImmutableList.of()).when(graph).getDependents(second);
        doReturn(graph).when(this.dependencyGraphBuilder).build();

        final IDependencyGraph result =
                (IDependencyGraph) invokePrivate("checkDependencies", CONFIG_TYPES, this.configuration);

        assertSame(graph, result);
        verify(graph).getDependents(first);
        verify(graph).getDependents(second);
    }

    // -----------------------------------------------------------------------------------------
    // generateEnums()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGenerateEnumsWithoutConfigurationDoesNothing() throws Throwable {
        stubEmptyLists();
        invokePrivate("generateEnums", CONFIG_TYPES, this.configuration);
        verifyNoInteractions(this.valueSetGenerator);
    }

    @Test
    public void testGenerateEnumsGeneratesAllConfiguredValueSets() throws Throwable {
        final ValueSetEnumConfiguration first = mock(ValueSetEnumConfiguration.class);
        doReturn(VALUE_SET_URI).when(first).getValueSet();
        final ValueSetEnumConfiguration second = mock(ValueSetEnumConfiguration.class);
        doReturn(OTHER_VALUE_SET_URI).when(second).getValueSet();
        doReturn(ImmutableList.of(first, second)).when(this.configuration).getValueSetEnums();

        invokePrivate("generateEnums", CONFIG_TYPES, this.configuration);

        verify(this.valueSetGenerator).generate(this.configuration, first);
        verify(this.valueSetGenerator).generate(this.configuration, second);
    }

    @Test
    public void testGenerateEnumsWithGeneratorExceptionThrowsProcessException() throws Throwable {
        final ValueSetEnumConfiguration valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        doReturn(VALUE_SET_URI).when(valueSetConfiguration).getValueSet();
        doReturn(ImmutableList.of(valueSetConfiguration)).when(this.configuration).getValueSetEnums();
        final GeneratorException cause = new GeneratorException("cannot generate the enum");
        doThrow(cause).when(this.valueSetGenerator).generate(this.configuration, valueSetConfiguration);

        try {
            invokePrivate("generateEnums", CONFIG_TYPES, this.configuration);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to generate an enum to represent the value set " + VALUE_SET_URI));
            assertSame(cause, e.getCause());
        }
    }

    // -----------------------------------------------------------------------------------------
    // generateClasses()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGenerateClassesWithoutNodesDoesNothing() throws Throwable {
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of()).when(graph).getOrderedNodeList();

        invokePrivate("generateClasses", CONFIG_GRAPH_TYPES, this.configuration, graph);

        verifyNoInteractions(this.typeInformationBuilder);
        verifyNoInteractions(this.structureDefinitionGenerator);
    }

    @Test
    public void testGenerateClassesIgnoresNodesWithOtherResourceTypes() throws Throwable {
        final IDependencyNode codeSystemNode = node(MISSING_RESOURCE_URI, FhirResourceType.CODE_SYSTEM);
        final IDependencyNode valueSetNode = node(OTHER_VALUE_SET_URI, FhirResourceType.VALUE_SET);
        final IDependencyNode withoutType = node(VALUE_SET_URI, null);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(codeSystemNode, valueSetNode, withoutType)).when(graph).getOrderedNodeList();

        invokePrivate("generateClasses", CONFIG_GRAPH_TYPES, this.configuration, graph);

        verifyNoInteractions(this.typeInformationBuilder);
        verifyNoInteractions(this.structureDefinitionGenerator);
    }

    @Test
    public void testGenerateClassesSkipsAbsentTypeInformation() throws Throwable {
        final IDependencyNode node = node(STRUCTURE_DEFINITION_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getOrderedNodeList();
        doReturn(Optional.empty()).when(this.typeInformationBuilder).buildTypeInformation(this.configuration, node);

        invokePrivate("generateClasses", CONFIG_GRAPH_TYPES, this.configuration, graph);

        verify(this.typeInformationBuilder).buildTypeInformation(this.configuration, node);
        verifyNoInteractions(this.structureDefinitionGenerator);
    }

    @Test
    public void testGenerateClassesSkipsTypeInformationWhichIsNotGenerated() throws Throwable {
        final IDependencyNode node = node(STRUCTURE_DEFINITION_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getOrderedNodeList();
        final ITypeInformation typeInformation = mock(ITypeInformation.class);
        doReturn(false).when(typeInformation).isGenerated();
        doReturn(Optional.of(typeInformation)).when(this.typeInformationBuilder)
                .buildTypeInformation(this.configuration, node);

        invokePrivate("generateClasses", CONFIG_GRAPH_TYPES, this.configuration, graph);

        verify(this.structureDefinitionGenerator, never()).generate(any(), any());
    }

    @Test
    public void testGenerateClassesGeneratesClassForGeneratedTypeInformation() throws Throwable {
        final IDependencyNode node = node(STRUCTURE_DEFINITION_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getOrderedNodeList();
        final ITypeInformation typeInformation = mock(ITypeInformation.class);
        doReturn(true).when(typeInformation).isGenerated();
        doReturn(Optional.of(typeInformation)).when(this.typeInformationBuilder)
                .buildTypeInformation(this.configuration, node);

        invokePrivate("generateClasses", CONFIG_GRAPH_TYPES, this.configuration, graph);

        verify(this.structureDefinitionGenerator).generate(this.configuration, typeInformation);
    }

    @Test
    public void testGenerateClassesWithTypeInformationBuilderFailureThrowsProcessException() throws Throwable {
        final IDependencyNode node = node(STRUCTURE_DEFINITION_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getOrderedNodeList();
        final GeneratorException cause = new GeneratorException("no type information available");
        doThrow(cause).when(this.typeInformationBuilder).buildTypeInformation(this.configuration, node);

        try {
            invokePrivate("generateClasses", CONFIG_GRAPH_TYPES, this.configuration, graph);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertThat(e.getMessage(), is("Unable to generate StructureDefinition type information"));
            assertSame(cause, e.getCause());
        }
        verifyNoInteractions(this.structureDefinitionGenerator);
    }

    @Test
    public void testGenerateClassesWithGeneratorFailureThrowsProcessException() throws Throwable {
        final IDependencyNode node = node(STRUCTURE_DEFINITION_URI, FhirResourceType.STRUCTURE_DEFINITION);
        final IDependencyGraph graph = mock(IDependencyGraph.class);
        doReturn(ImmutableList.of(node)).when(graph).getOrderedNodeList();
        final ITypeInformation typeInformation = mock(ITypeInformation.class);
        doReturn(true).when(typeInformation).isGenerated();
        doReturn(Optional.of(typeInformation)).when(this.typeInformationBuilder)
                .buildTypeInformation(this.configuration, node);
        final GeneratorException cause = new GeneratorException("generation failed");
        doThrow(cause).when(this.structureDefinitionGenerator).generate(this.configuration, typeInformation);

        try {
            invokePrivate("generateClasses", CONFIG_GRAPH_TYPES, this.configuration, graph);
            fail("Expected a ProcessException to be thrown");
        } catch (final ProcessException e) {
            assertTrue(e.getMessage().startsWith("Unable to generate StructureDefinition class"));
            assertSame(cause, e.getCause());
        }
    }
}

