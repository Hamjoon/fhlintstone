package de.fhlintstone.process;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.FhirVersionEnum;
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
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.packages.IFhirPackage;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.io.File;
import java.net.URI;
import java.util.Collections;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link Processor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API – {@code execute()}</li>
 *   <li>Edge‑cases and exception handling of the private helper methods
 *       (accessed via reflection).</li>
 *   <li>Verification that the processor delegates to its collaborators
 *       correctly.</li>
 * </ul>
 *
 * All collaborators are supplied as Mockito mocks – this is allowed because the
 * library does not provide concrete implementations for the required interfaces.
 */
public class ProcessorTest {

    // -------------------------------------------------------------------------
    // Mocks / test doubles
    // -------------------------------------------------------------------------
    private IContextProvider mockContextProvider;
    private IPackageRegistry mockPackageRegistry;
    private IDependencyGraphBuilder mockDepGraphBuilder;
    private IGeneratedTypeNameRegistry mockGeneratedTypeNameRegistry;
    private IValueSetGenerator mockValueSetGenerator;
    private ITypeInformationBuilder mockTypeInfoBuilder;
    private IStructureDefinitionGenerator mockStructureDefGenerator;

    // The processor under test
    private Processor processor;

    @Before
    public void setUp() {
        mockContextProvider = mock(IContextProvider.class);
        mockPackageRegistry = mock(IPackageRegistry.class);
        mockDepGraphBuilder = mock(IDependencyGraphBuilder.class);
        mockGeneratedTypeNameRegistry = mock(IGeneratedTypeNameRegistry.class);
        mockValueSetGenerator = mock(IValueSetGenerator.class);
        mockTypeInfoBuilder = mock(ITypeInformationBuilder.class);
        mockStructureDefGenerator = mock(IStructureDefinitionGenerator.class);

        processor = new Processor(
                mockContextProvider,
                mockPackageRegistry,
                mockDepGraphBuilder,
                mockGeneratedTypeNameRegistry,
                mockValueSetGenerator,
                mockTypeInfoBuilder,
                mockStructureDefGenerator);
    }

    // -------------------------------------------------------------------------
    // Helper methods to invoke private methods via reflection
    // -------------------------------------------------------------------------
    private void invokeConfigureFhirVersion(ProcessConfiguration cfg) throws Exception {
        var method = Processor.class.getDeclaredMethod("configureFhirVersion", ProcessConfiguration.class);
        method.setAccessible(true);
        method.invoke(processor, cfg);
    }

    private void invokeRegisterPackages(ProcessConfiguration cfg) throws Exception {
        var method = Processor.class.getDeclaredMethod("registerPackages", ProcessConfiguration.class);
        method.setAccessible(true);
        method.invoke(processor, cfg);
    }

    private void invokeGenerateTypeNames(ProcessConfiguration cfg) throws Exception {
        var method = Processor.class.getDeclaredMethod("generateTypeNames", ProcessConfiguration.class);
        method.setAccessible(true);
        method.invoke(processor, cfg);
    }

    private void invokeAddResourceToDependencyGraph(URI uri) throws Exception {
        var method = Processor.class.getDeclaredMethod("addResourceToDependencyGraph", URI.class);
        method.setAccessible(true);
        method.invoke(processor, uri);
    }

    // -------------------------------------------------------------------------
    // 1. Public API – execute()
    // -------------------------------------------------------------------------
    @Test
    public void testExecute_happyPath() throws Exception {
        // ----- arrange -------------------------------------------------------
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        // fhir version
        when(cfg.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));

        // package sources – at least one valid source
        ProcessConfiguration.PackageSource src = mock(ProcessConfiguration.PackageSource.class);
        when(src.getSourceFile()).thenReturn(Optional.of(new File("dummy.jar")));
        when(cfg.getPackageSources()).thenReturn(Collections.singletonList(src));

        // value‑set enum configurations – empty (no enum generation)
        when(cfg.getValueSetEnums()).thenReturn(Collections.emptyList());

        // structure‑definition class configurations – empty (no class generation)
        when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        // package registry behaviour
        when(mockPackageRegistry.register(any(File.class))).thenReturn(mock(IFhirPackage.class));

        // dependency graph builder – returns an empty graph
        IDependencyGraph emptyGraph = mock(IDependencyGraph.class);
        when(emptyGraph.getOrderedNodeList()).thenReturn(Collections.emptyList());
        when(mockDepGraphBuilder.build()).thenReturn(emptyGraph);

        // ----- act -----------------------------------------------------------
        processor.execute(cfg);

        // ----- assert --------------------------------------------------------
        // verify that the context provider received the correct version
        verify(mockContextProvider).setFhirVersion(FhirVersionEnum.R4);

        // verify that the package was registered
        verify(mockPackageRegistry).clear();
        verify(mockPackageRegistry).register(any(File.class));

        // verify that the generated type name registry was configured
        verify(mockGeneratedTypeNameRegistry).setConfiguration(cfg);

        // verify that the dependency graph was built
        verify(mockDepGraphBuilder).build();

        // no enum or class generation should have happened
        verifyNoInteractions(mockValueSetGenerator, mockStructureDefGenerator);
    }

    // -------------------------------------------------------------------------
    // 2. configureFhirVersion – edge cases
    // -------------------------------------------------------------------------
    @Test(expected = ProcessException.class)
    public void testConfigureFhirVersion_nullVersion_throwsProcessException() throws Exception {
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        when(cfg.getFhirVersion()).thenReturn(Optional.empty());

        invokeConfigureFhirVersion(cfg);
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testConfigureFhirVersion_unsupportedVersion_throwsUnsupportedFHIRVersionException() throws Exception {
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        // assume the enum has a value that is not handled – we create a mock enum constant
        FhirVersionEnum unsupported = mock(FhirVersionEnum.class);
        when(cfg.getFhirVersion()).thenReturn(Optional.of(unsupported));

        invokeConfigureFhirVersion(cfg);
    }

    // -------------------------------------------------------------------------
    // 3. registerPackages – edge cases
    // -------------------------------------------------------------------------
    @Test(expected = ProcessException.class)
    public void testRegisterPackages_noSources_throwsProcessException() throws Exception {
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        when(cfg.getPackageSources()).thenReturn(Collections.emptyList());

        invokeRegisterPackages(cfg);
    }

    @Test(expected = ProcessException.class)
    public void testRegisterPackages_sourceFileMissing_throwsProcessException() throws Exception {
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        ProcessConfiguration.PackageSource src = mock(ProcessConfiguration.PackageSource.class);
        when(src.getSourceFile()).thenReturn(Optional.empty());
        when(cfg.getPackageSources()).thenReturn(Collections.singletonList(src));

        invokeRegisterPackages(cfg);
    }

    @Test(expected = ProcessException.class)
    public void testRegisterPackages_packageFileException_throwsProcessException() throws Exception {
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        ProcessConfiguration.PackageSource src = mock(ProcessConfiguration.PackageSource.class);
        when(src.getSourceFile()).thenReturn(Optional.of(new File("dummy.jar")));
        when(cfg.getPackageSources()).thenReturn(Collections.singletonList(src));

        // Simulate PackageFileException from the registry
        when(mockPackageRegistry.register(any(File.class)))
                .thenThrow(new PackageFileException("bad package", null));

        invokeRegisterPackages(cfg);
    }

    // -------------------------------------------------------------------------
    // 4. generateTypeNames – exception handling
    // -------------------------------------------------------------------------
    @Test(expected = ProcessException.class)
    public void testGenerateTypeNames_generatorException_throwsProcessException() throws Exception {
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        doThrow(new GeneratorException("invalid config", null))
                .when(mockGeneratedTypeNameRegistry).setConfiguration(cfg);

        invokeGenerateTypeNames(cfg);
    }

    // -------------------------------------------------------------------------
    // 5. addResourceToDependencyGraph – edge cases
    // -------------------------------------------------------------------------
    @Test(expected = ProcessException.class)
    public void testAddResourceToDependencyGraph_ambiguousUri_throwsProcessException() throws Exception {
        URI uri = new URI("urn:test:resource");
        when(mockPackageRegistry.getUniqueResource(uri))
                .thenThrow(new AmbiguousResourceURIException(uri));

        invokeAddResourceToDependencyGraph(uri);
    }

    @Test(expected = ProcessException.class)
    public void testAddResourceToDependencyGraph_resourceNotFound_throwsProcessException() throws Exception {
        URI uri = new URI("urn:test:missing");
        when(mockPackageRegistry.getUniqueResource(uri)).thenReturn(Optional.empty());

        invokeAddResourceToDependencyGraph(uri);
    }

    @Test(expected = ProcessException.class)
    public void testAddResourceToDependencyGraph_dependencyException_throwsProcessException() throws Exception {
        URI uri = new URI("urn:test:valid");
        // mock a dummy resource
        IBaseResource dummyResource = mock(IBaseResource.class);
        when(mockPackageRegistry.getUniqueResource(uri)).thenReturn(Optional.of(dummyResource));

        // make the builder throw a DependencyException
        doThrow(new DependencyException("cannot add", null))
                .when(mockDepGraphBuilder).addResource(dummyResource);

        invokeAddResourceToDependencyGraph(uri);
    }

    // -------------------------------------------------------------------------
    // 6. buildDependencyGraph – exception handling (via reflection)
    // -------------------------------------------------------------------------
    @Test(expected = ProcessException.class)
    public void testBuildDependencyGraph_dependencyException_throwsProcessException() throws Exception {
        // We need to invoke the private method buildDependencyGraph.
        // First, prepare a configuration that yields at least one value‑set enum
        // so that the method iterates over it.
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsec = mock(ValueSetEnumConfiguration.class);
        when(vsec.getValueSet()).thenReturn(new URI("urn:vs"));
        when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsec));
        when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        // Mock the registry to return a resource for the URI
        IBaseResource dummyRes = mock(IBaseResource.class);
        when(mockPackageRegistry.getUniqueResource(new URI("urn:vs"))).thenReturn(Optional.of(dummyRes));

        // Builder throws DependencyException when addResource is called
        doThrow(new DependencyException("boom", null))
                .when(mockDepGraphBuilder).addResource(dummyRes);

        // Invoke via reflection
        var method = Processor.class.getDeclaredMethod("buildDependencyGraph", ProcessConfiguration.class);
        method.setAccessible(true);
        method.invoke(processor, cfg);
    }

    // -------------------------------------------------------------------------
    // 7. generateEnums – verify that GeneratorException is wrapped
    // -------------------------------------------------------------------------
    @Test(expected = ProcessException.class)
    public void testGenerateEnums_generatorException_throwsProcessException() throws Exception {
        // Prepare configuration with one enum config
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsec = mock(ValueSetEnumConfiguration.class);
        when(vsec.getValueSet()).thenReturn(new URI("urn:vs"));
        when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsec));

        // Mock generator to throw
        doThrow(new GeneratorException("gen fail", null))
                .when(mockValueSetGenerator).generate(cfg, vsec);

        // invoke private generateEnums
        var method = Processor.class.getDeclaredMethod("generateEnums", ProcessConfiguration.class);
        method.setAccessible(true);
        method.invoke(processor, cfg);
    }

    // -------------------------------------------------------------------------
    // 8. generateClasses – ensure that only generated types are passed to the
    //    structure‑definition generator
    // -------------------------------------------------------------------------
    @Test
    public void testGenerateClasses_onlyGeneratedTypesInvoked() throws Exception {
        // Configuration (not used directly)
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);

        // Mock a dependency graph with two nodes: one generated, one not
        IDependencyGraph mockGraph = mock(IDependencyGraph.class);
        IDependencyNode nodeGenerated = mock(IDependencyNode.class);
        IDependencyNode nodeSkipped = mock(IDependencyNode.class);

        // Both nodes report they are STRUCTURE_DEFINITION
        when(nodeGenerated.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        when(nodeSkipped.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));

        // nodeGenerated yields a generated ITypeInformation
        ITypeInformation tiGenerated = mock(ITypeInformation.class);
        when(tiGenerated.isGenerated()).thenReturn(true);
        when(tiGenerated.getTypeName()).thenReturn(mock(TypeName.class));
        when(mockTypeInfoBuilder.buildTypeInformation(cfg, nodeGenerated))
                .thenReturn(Optional.of(tiGenerated));

        // nodeSkipped yields a non‑generated ITypeInformation
        ITypeInformation tiSkipped = mock(ITypeInformation.class);
        when(tiSkipped.isGenerated()).thenReturn(false);
        when(mockTypeInfoBuilder.buildTypeInformation(cfg, nodeSkipped))
                .thenReturn(Optional.of(tiSkipped));

        // Graph returns ordered list with both nodes
        when(mockGraph.getOrderedNodeList()).thenReturn(List.of(nodeGenerated, nodeSkipped));

        // invoke private generateClasses
        var method = Processor.class.getDeclaredMethod("generateClasses", ProcessConfiguration.class, IDependencyGraph.class);
        method.setAccessible(true);
        method.invoke(processor, cfg, mockGraph);

        // verify that the structure‑definition generator was called only once
        verify(mockStructureDefGenerator, times(1)).generate(eq(cfg), eq(tiGenerated));

        // verify that no generation was attempted for the non‑generated node
        verify(mockStructureDefGenerator, never()).generate(eq(cfg), eq(tiSkipped));
    }

    // -------------------------------------------------------------------------
    // 9. checkDependencies – ensure that missing dependencies are logged but do
    //    not cause an exception (the method returns the graph)
    // -------------------------------------------------------------------------
    @Test
    public void testCheckDependencies_missingDependencies_loggedOnly() throws Exception {
        // Configuration – empty collections are fine
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        when(cfg.getValueSetEnums()).thenReturn(Collections.emptyList());
        when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        // Mock collectConfiguredResources to return empty set (via reflection we cannot
        // replace the private method easily, so we will let it run with empty data).

        // Mock dependency graph with a node that has no framework type and is a
        // dependency of a configured origin.
        IDependencyGraph mockGraph = mock(IDependencyGraph.class);
        IDependencyNode node = mock(IDependencyNode.class);
        when(node.getFrameworkType()).thenReturn(Optional.empty());
        when(node.getResourceURI()).thenReturn(new URI("urn:missing"));
        when(mockGraph.getNodes()).thenReturn(List.of(node));
        when(mockGraph.getOrderedNodeList()).thenReturn(List.of(node));
        when(mockGraph.getDependentOrigins(node)).thenReturn(ImmutableSet.of(IDependency.Origin.BASE_DEFINITION));

        // For getDependents we return an empty list – not relevant for the test
        when(mockGraph.getDependents(node)).thenReturn(Collections.emptyList());

        // Mock the builder to return this graph
        when(mockDepGraphBuilder.build()).thenReturn(mockGraph);

        // invoke private checkDependencies
        var method = Processor.class.getDeclaredMethod("checkDependencies", ProcessConfiguration.class);
        method.setAccessible(true);
        IDependencyGraph result = (IDependencyGraph) method.invoke(processor, cfg);

        // The method should return the same graph instance
        assertSame(mockGraph, result);
    }

    // -------------------------------------------------------------------------
    // 10. Full execute() – failure in one of the private steps propagates
    // -------------------------------------------------------------------------
    @Test(expected = ProcessException.class)
    public void testExecute_failsDuringGenerateEnums_propagatesException() throws Exception {
        // Prepare a configuration that will reach generateEnums()
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        when(cfg.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));

        ProcessConfiguration.PackageSource src = mock(ProcessConfiguration.PackageSource.class);
        when(src.getSourceFile()).thenReturn(Optional.of(new File("dummy.jar")));
        when(cfg.getPackageSources()).thenReturn(Collections.singletonList(src));

        // No value‑set enums – generateEnums will just log, so we need at least one
        // to trigger the generator.
        ValueSetEnumConfiguration vsec = mock(ValueSetEnumConfiguration.class);
        when(vsec.getValueSet()).thenReturn(new URI("urn:vs"));
        when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsec));
        when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        // Registry registration succeeds
        when(mockPackageRegistry.register(any(File.class))).thenReturn(mock(IFhirPackage.class));

        // Dependency graph builder succeeds
        IDependencyGraph emptyGraph = mock(IDependencyGraph.class);
        when(emptyGraph.getOrderedNodeList()).thenReturn(Collections.emptyList());
        when(mockDepGraphBuilder.build()).thenReturn(emptyGraph);

        // Force the enum generator to throw
        doThrow(new GeneratorException("boom", null))
                .when(mockValueSetGenerator).generate(cfg, vsec);

        // Execute – should throw ProcessException wrapped around GeneratorException
        processor.execute(cfg);
    }
}
