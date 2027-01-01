package de.fhlintstone.process;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.process.config.NestedClassConfiguration;


import de.fhlintstone.accessors.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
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
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.process.ProcessException;
import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

import java.io.File;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ProcessorTest {

    // -------------------------------------------------------------------------
    // Test infrastructure – simple stub implementations of library interfaces
    // -------------------------------------------------------------------------

    /** Very small stub for {@link IContextProvider}. */
    private static class StubContextProvider implements IContextProvider {
        private FhirVersionEnum versionSet = null;
        @Override public Optional<FhirVersionEnum> getFhirVersion() { return Optional.ofNullable(versionSet); }
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { this.versionSet = fhirVersion; }
        @Override public de.fhlintstone.parser.IParser newJsonParser() { return null; }
        @Override public Optional<de.fhlintstone.fhir.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.fhir.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhlintstone.fhir.IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.fhir.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.fhir.RuntimeResourceDefinition> getResourceDefinition(de.fhlintstone.fhir.IBaseResource theResource) { return Optional.empty(); }
    }

    /** Stub for {@link IPackageRegistry}. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, de.fhlintstone.fhir.IBaseResource> resources = new HashMap<>();
        private final List<File> registeredFiles = new ArrayList<>();

        @Override public void clear() { resources.clear(); registeredFiles.clear(); }

        @Override public IFhirPackage register(File packageFile) throws PackageFileException {
            registeredFiles.add(packageFile);
            return null; // we do not need the package object for the tests
        }

        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }

        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }

        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(URI resourceURI) { return com.google.common.collect.ImmutableList.of(resources.get(resourceURI)); }

        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return com.google.common.collect.ImmutableList.of(resources.get(resourceURI)); }

        @Override public Optional<de.fhlintstone.fhir.IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override public Optional<de.fhlintstone.fhir.IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return com.google.common.collect.ImmutableList.of(); }

        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }

        /** Helper to inject a dummy resource for a given URI. */
        void addResource(URI uri, de.fhlintstone.fhir.IBaseResource resource) {
            resources.put(uri, resource);
        }

        List<File> getRegisteredFiles() { return registeredFiles; }
    }

    /** Stub for {@link IDependencyGraphBuilder}. */
    private static class StubDependencyGraphBuilder implements IDependencyGraphBuilder {
        private final List<de.fhlintstone.fhir.IBaseResource> added = new ArrayList<>();

        @Override public void addResource(de.fhlintstone.fhir.IBaseResource resource) throws DependencyException {
            added.add(resource);
        }

        @Override public IDependencyGraph build() throws DependencyException {
            return new StubDependencyGraph(added);
        }

        List<de.fhlintstone.fhir.IBaseResource> getAddedResources() { return added; }
    }

    /** Stub implementation of {@link IDependencyGraph}. */
    private static class StubDependencyGraph implements IDependencyGraph {
        private final List<IDependencyNode> nodes;

        StubDependencyGraph(List<de.fhlintstone.fhir.IBaseResource> resources) {
            // create a node for each resource; the node will report a STRUCTURE_DEFINITION type
            List<IDependencyNode> list = new ArrayList<>();
            for (de.fhlintstone.fhir.IBaseResource r : resources) {
                list.add(new StubDependencyNode(URI.create("urn:test:" + r.hashCode()), r,
                        FhirResourceType.STRUCTURE_DEFINITION, Optional.empty()));
            }
            this.nodes = Collections.unmodifiableList(list);
        }

        @Override public com.google.common.collect.ImmutableList<IDependencyNode> getNodes() {
            return com.google.common.collect.ImmutableList.copyOf(nodes);
        }

        @Override public Optional<IDependencyNode> getNode(URI resourceURI) { return Optional.empty(); }

        @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies() { return com.google.common.collect.ImmutableList.of(); }

        @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }

        @Override public com.google.common.collect.ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }

        @Override public com.google.common.collect.ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableSet.of(); }

        @Override public com.google.common.collect.ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException {
            return com.google.common.collect.ImmutableList.copyOf(nodes);
        }
    }

    /** Simple stub for {@link IDependencyNode}. */
    private static class StubDependencyNode implements IDependencyNode {
        private final URI uri;
        private final de.fhlintstone.fhir.IBaseResource resource;
        private final FhirResourceType type;
        private final Optional<de.fhlintstone.fhir.TypeName> frameworkType;

        StubDependencyNode(URI uri,
                            de.fhlintstone.fhir.IBaseResource resource,
                            FhirResourceType type,
                            Optional<de.fhlintstone.fhir.TypeName> frameworkType) {
            this.uri = uri;
            this.resource = resource;
            this.type = type;
            this.frameworkType = frameworkType;
        }

        @Override public URI getResourceURI() { return uri; }

        @Override public Optional<de.fhlintstone.fhir.IBaseResource> getResource() { return Optional.ofNullable(resource); }

        @Override public Optional<FhirResourceType> getResourceType() { return Optional.ofNullable(type); }

        @Override public Optional<de.fhlintstone.fhir.TypeName> getFrameworkType() { return frameworkType; }
    }

    /** Stub for {@link IGeneratedTypeNameRegistry}. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private ProcessConfiguration configUsed = null;
        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {
            this.configUsed = configuration;
        }
        @Override public Optional<com.squareup.javapoet.ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<com.squareup.javapoet.ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
        @Override public Optional<com.squareup.javapoet.ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }

        ProcessConfiguration getConfigUsed() { return configUsed; }
    }

    /** Stub for {@link IValueSetGenerator}. */
    private static class StubValueSetGenerator implements IValueSetGenerator {
        private final List<ValueSetEnumConfiguration> generated = new ArrayList<>();
        private final boolean fail;

        StubValueSetGenerator() { this(false); }
        StubValueSetGenerator(boolean fail) { this.fail = fail; }

        @Override public void generate(ProcessConfiguration globalConfiguration,
                                      ValueSetEnumConfiguration valueSetEnumConfiguration) throws GeneratorException {
            if (fail) {
                throw new GeneratorException("forced failure");
            }
            generated.add(valueSetEnumConfiguration);
        }

        List<ValueSetEnumConfiguration> getGenerated() { return generated; }
    }

    /** Stub for {@link ITypeInformationBuilder}. */
    private static class StubTypeInformationBuilder implements ITypeInformationBuilder {
        private final boolean generate;
        private final boolean fail;

        StubTypeInformationBuilder(boolean generate, boolean fail) {
            this.generate = generate;
            this.fail = fail;
        }

        @Override public Optional<ITypeInformation> buildTypeInformation(ProcessConfiguration configuration,
                                                                          IDependencyNode dependencyNode) throws GeneratorException {
            if (fail) {
                throw new GeneratorException("forced failure");
            }
            if (!generate) {
                return Optional.empty();
            }
            return Optional.of(new StubTypeInformation(dependencyNode.getResourceURI()));
        }
    }

    /** Stub for {@link IStructureDefinitionGenerator}. */
    private static class StubStructureDefinitionGenerator implements IStructureDefinitionGenerator {
        private final boolean fail;
        private final List<ITypeInformation> generated = new ArrayList<>();

        StubStructureDefinitionGenerator() { this(false); }
        StubStructureDefinitionGenerator(boolean fail) { this.fail = fail; }

        @Override public void generate(ProcessConfiguration globalConfiguration,
                                      ITypeInformation typeInformation) throws GeneratorException {
            if (fail) {
                throw new GeneratorException("forced failure");
            }
            generated.add(typeInformation);
        }

        List<ITypeInformation> getGenerated() { return generated; }
    }

    /** Minimal stub for {@link ITypeInformation}. */
    private static class StubTypeInformation implements ITypeInformation {
        private final URI uri;

        StubTypeInformation(URI uri) { this.uri = uri; }

        @Override public URI getResourceURI() { return uri; }

        @Override public de.fhlintstone.fhir.IBaseResource getResource() { return null; }

        @Override public Optional<String> getElementId() { return Optional.empty(); }

        @Override public boolean isGenerated() { return true; }

        @Override public String getDefinitionName() { return "Dummy"; }

        @Override public Optional<String> getDescription() { return Optional.empty(); }

        @Override public de.fhlintstone.fhir.TypeName getTypeName() { return null; }

        @Override public Optional<de.fhlintstone.generator.structuredefinition.ClassAnnotation> getClassAnnotation() { return Optional.empty(); }

        @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return Optional.empty(); }

        @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return Optional.empty(); }

        @Override public Optional<de.fhlintstone.fhir.TypeName> getParentTypeName() { return Optional.empty(); }

        @Override public com.google.common.collect.ImmutableList<ITypeAttribute> getAttributes() { return com.google.common.collect.ImmutableList.of(); }

        @Override public com.google.common.collect.ImmutableList<ITypeFixedValue> getFixedValues() { return com.google.common.collect.ImmutableList.of(); }

        @Override public com.google.common.collect.ImmutableList<ITypeInformation> getNestedTypes() { return com.google.common.collect.ImmutableList.of(); }
    }

    // -------------------------------------------------------------------------
    // Helper classes used by the Processor (PackageSource, etc.)
    // -------------------------------------------------------------------------

    /** Simple stand‑in for a package source used by {@link ProcessConfiguration}. */
    private static class PackageSourceStub {
        private final Optional<File> file;

        PackageSourceStub(Optional<File> file) { this.file = file; }

        public Optional<File> getSourceFile() { return file; }
    }

    /** Simple stand‑in for a value‑set enum configuration. */
    private static class ValueSetEnumConfigurationStub extends ValueSetEnumConfiguration {
        private final URI uri;

        ValueSetEnumConfigurationStub(URI uri) { this.uri = uri; }

        @Override public URI getValueSet() { return uri; }
    }

    /** Simple stand‑in for a structure‑definition class configuration. */
    private static class StructureDefinitionClassConfigurationStub extends StructureDefinitionClassConfiguration {
        private final URI uri;

        StructureDefinitionClassConfigurationStub(URI uri) { this.uri = uri; }

        @Override public URI getStructureDefinition() { return uri; }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    @Rule public TemporaryFolder tmpFolder = new TemporaryFolder();

    private StubContextProvider contextProvider;
    private StubPackageRegistry packageRegistry;
    private StubDependencyGraphBuilder graphBuilder;
    private StubGeneratedTypeNameRegistry typeNameRegistry;
    private StubValueSetGenerator valueSetGenerator;
    private StubTypeInformationBuilder typeInfoBuilder;
    private StubStructureDefinitionGenerator structDefGenerator;
    private Processor processor;

    @Before
    public void setUp() {
        contextProvider = new StubContextProvider();
        packageRegistry = new StubPackageRegistry();
        graphBuilder = new StubDependencyGraphBuilder();
        typeNameRegistry = new StubGeneratedTypeNameRegistry();
        valueSetGenerator = new StubValueSetGenerator();
        typeInfoBuilder = new StubTypeInformationBuilder(true, false);
        structDefGenerator = new StubStructureDefinitionGenerator();

        processor = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                structDefGenerator);
    }

    // -------------------------------------------------------------------------
    // Tests for configureFhirVersion (private)
    // -------------------------------------------------------------------------

    @Test
    public void configureFhirVersion_setsVersion_whenSupported() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getFhirVersion()).thenReturn(FhirVersionEnum.R4);

        // invoke private method via reflection
        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("configureFhirVersion", ProcessConfiguration.class);
        m.setAccessible(true);
        m.invoke(processor, cfg);

        assertThat(contextProvider.getFhirVersion().orElse(null), is(FhirVersionEnum.R4));
    }

    @Test
    public void configureFhirVersion_throwsProcessException_whenVersionIsNull() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getFhirVersion()).thenReturn(null);

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("configureFhirVersion", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(processor, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    @Test
    public void configureFhirVersion_throwsUnsupportedFHIRVersionException_forUnsupportedVersion() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        // Assume there is an enum constant DSTU2 that is not handled by the switch
        Mockito.when(cfg.getFhirVersion()).thenReturn(FhirVersionEnum.DSTU2);

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("configureFhirVersion", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(processor, cfg);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(UnsupportedFHIRVersionException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for registerPackages (private)
    // -------------------------------------------------------------------------

    @Test
    public void registerPackages_registersAllSources() throws Exception {
        File dummy = tmpFolder.newFile("dummyPackage.tgz");
        PackageSourceStub source = new PackageSourceStub(Optional.of(dummy));

        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getPackageSources()).thenReturn(List.of(source));

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("registerPackages", ProcessConfiguration.class);
        m.setAccessible(true);
        m.invoke(processor, cfg);

        assertThat(packageRegistry.getRegisteredFiles(), hasSize(1));
        assertThat(packageRegistry.getRegisteredFiles().get(0), equalTo(dummy));
    }

    @Test
    public void registerPackages_throwsProcessException_whenNoSources() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getPackageSources()).thenReturn(Collections.emptyList());

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("registerPackages", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(processor, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    @Test
    public void registerPackages_throwsProcessException_whenPackageFileException() throws Exception {
        // Create a source that returns a file, but make the registry throw when register() is called
        File dummy = tmpFolder.newFile("badPackage.tgz");
        PackageSourceStub source = new PackageSourceStub(Optional.of(dummy));

        // Wrap the real registry to force an exception
        IPackageRegistry explodingRegistry = new IPackageRegistry() {
            @Override public void clear() {}
            @Override public IFhirPackage register(File packageFile) throws PackageFileException {
                throw new PackageFileException("boom");
            }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(URI resourceURI) { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
            @Override public Optional<de.fhlintstone.fhir.IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.fhir.IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
            @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        };

        Processor p = new Processor(
                contextProvider,
                explodingRegistry,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                structDefGenerator);

        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getPackageSources()).thenReturn(List.of(source));

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("registerPackages", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for generateTypeNames (private)
    // -------------------------------------------------------------------------

    @Test
    public void generateTypeNames_delegatesToRegistry() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        // No exception expected
        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateTypeNames", ProcessConfiguration.class);
        m.setAccessible(true);
        m.invoke(processor, cfg);
        assertThat(typeNameRegistry.getConfigUsed(), sameInstance(cfg));
    }

    @Test
    public void generateTypeNames_wrapsGeneratorException() throws Exception {
        // make the registry throw
        IGeneratedTypeNameRegistry exploding = new IGeneratedTypeNameRegistry() {
            @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {
                throw new GeneratorException("bad config");
            }
            @Override public Optional<com.squareup.javapoet.ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
            @Override public Optional<com.squareup.javapoet.ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
            @Override public Optional<com.squareup.javapoet.ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
        };

        Processor p = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                exploding,
                valueSetGenerator,
                typeInfoBuilder,
                structDefGenerator);

        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateTypeNames", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for addResourceToDependencyGraph (private)
    // -------------------------------------------------------------------------

    @Test
    public void addResourceToDependencyGraph_successful() throws Exception {
        URI uri = new URI("urn:test:resource");
        de.fhlintstone.fhir.IBaseResource dummyRes = Mockito.mock(de.fhlintstone.fhir.IBaseResource.class);
        packageRegistry.addResource(uri, dummyRes);

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("addResourceToDependencyGraph", URI.class);
        m.setAccessible(true);
        m.invoke(processor, uri);

        // Verify that the builder received the resource
        assertThat(graphBuilder.getAddedResources(), contains(dummyRes));
    }

    @Test
    public void addResourceToDependencyGraph_throwsProcessException_whenResourceMissing() throws Exception {
        URI missing = new URI("urn:missing");
        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("addResourceToDependencyGraph", URI.class);
        m.setAccessible(true);
        try {
            m.invoke(processor, missing);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    @Test
    public void addResourceToDependencyGraph_throwsProcessException_onAmbiguousURI() throws Exception {
        // make the registry throw AmbiguousResourceURIException
        IPackageRegistry exploding = new IPackageRegistry() {
            @Override public void clear() {}
            @Override public IFhirPackage register(File packageFile) { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(URI resourceURI) { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.fhir.IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
            @Override public Optional<de.fhlintstone.fhir.IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            @Override public Optional<de.fhlintstone.fhir.IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
            @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        };

        Processor p = new Processor(
                contextProvider,
                exploding,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                structDefGenerator);

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("addResourceToDependencyGraph", URI.class);
        m.setAccessible(true);
        try {
            m.invoke(p, new URI("urn:ambiguous"));
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for generateEnums (private)
    // -------------------------------------------------------------------------

    @Test
    public void generateEnums_callsGeneratorForEachEnumConfiguration() throws Exception {
        ValueSetEnumConfiguration cfg1 = new ValueSetEnumConfigurationStub(new URI("urn:vs:1"));
        ValueSetEnumConfiguration cfg2 = new ValueSetEnumConfigurationStub(new URI("urn:vs:2"));
        ProcessConfiguration procCfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(procCfg.getValueSetEnums()).thenReturn(List.of(cfg1, cfg2));

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateEnums", ProcessConfiguration.class);
        m.setAccessible(true);
        m.invoke(processor, procCfg);

        assertThat(valueSetGenerator.getGenerated(), containsInAnyOrder(cfg1, cfg2));
    }

    @Test
    public void generateEnums_wrapsGeneratorException() throws Exception {
        StubValueSetGenerator failingGenerator = new StubValueSetGenerator(true);
        Processor p = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                typeNameRegistry,
                failingGenerator,
                typeInfoBuilder,
                structDefGenerator);

        ValueSetEnumConfiguration cfg = new ValueSetEnumConfigurationStub(new URI("urn:vs:bad"));
        ProcessConfiguration procCfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(procCfg.getValueSetEnums()).thenReturn(List.of(cfg));

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateEnums", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, procCfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for generateClasses (private)
    // -------------------------------------------------------------------------

    @Test
    public void generateClasses_generatesOnlyWhenIsGeneratedTrue() throws Exception {
        // Build a graph with a single node
        de.fhlintstone.fhir.IBaseResource dummyRes = Mockito.mock(de.fhlintstone.fhir.IBaseResource.class);
        URI nodeUri = new URI("urn:sd:1");
        StubDependencyNode node = new StubDependencyNode(nodeUri, dummyRes,
                FhirResourceType.STRUCTURE_DEFINITION, Optional.empty());

        IDependencyGraph graph = new IDependencyGraph() {
            @Override public com.google.common.collect.ImmutableList<IDependencyNode> getNodes() { return com.google.common.collect.ImmutableList.of(node); }
            @Override public Optional<IDependencyNode> getNode(URI resourceURI) { return Optional.of(node); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableSet.of(Origin.BASE_DEFINITION); }
            @Override public com.google.common.collect.ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException {
                return com.google.common.collect.ImmutableList.of(node);
            }
        };

        // Builder must already contain the resource so that generateClasses can find it
        graphBuilder.addResource(dummyRes);

        ProcessConfiguration procCfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(procCfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateClasses", ProcessConfiguration.class, IDependencyGraph.class);
        m.setAccessible(true);
        m.invoke(processor, procCfg, graph);

        // The stub builder returns a StubTypeInformation (isGenerated = true) -> generator should have been called once
        assertThat(structDefGenerator.getGenerated(), hasSize(1));
    }

    @Test
    public void generateClasses_ignoresNodeWhenIsGeneratedFalse() throws Exception {
        // Builder that returns empty Optional (simulating isGenerated == false)
        StubTypeInformationBuilder nonGeneratingBuilder = new StubTypeInformationBuilder(false, false);
        Processor p = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                nonGeneratingBuilder,
                structDefGenerator);

        de.fhlintstone.fhir.IBaseResource dummyRes = Mockito.mock(de.fhlintstone.fhir.IBaseResource.class);
        URI nodeUri = new URI("urn:sd:ignore");
        StubDependencyNode node = new StubDependencyNode(nodeUri, dummyRes,
                FhirResourceType.STRUCTURE_DEFINITION, Optional.empty());

        IDependencyGraph graph = new IDependencyGraph() {
            @Override public com.google.common.collect.ImmutableList<IDependencyNode> getNodes() { return com.google.common.collect.ImmutableList.of(node); }
            @Override public Optional<IDependencyNode> getNode(URI resourceURI) { return Optional.of(node); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableSet.of(Origin.BASE_DEFINITION); }
            @Override public com.google.common.collect.ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException {
                return com.google.common.collect.ImmutableList.of(node);
            }
        };

        ProcessConfiguration procCfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(procCfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateClasses", ProcessConfiguration.class, IDependencyGraph.class);
        m.setAccessible(true);
        m.invoke(p, procCfg, graph);

        // No generation should have happened because isGenerated was false
        assertThat(structDefGenerator.getGenerated(), hasSize(0));
    }

    @Test
    public void generateClasses_wrapsGeneratorException() throws Exception {
        StubStructureDefinitionGenerator failingGen = new StubStructureDefinitionGenerator(true);
        Processor p = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                failingGen);

        de.fhlintstone.fhir.IBaseResource dummyRes = Mockito.mock(de.fhlintstone.fhir.IBaseResource.class);
        URI nodeUri = new URI("urn:sd:fail");
        StubDependencyNode node = new StubDependencyNode(nodeUri, dummyRes,
                FhirResourceType.STRUCTURE_DEFINITION, Optional.empty());

        IDependencyGraph graph = new IDependencyGraph() {
            @Override public com.google.common.collect.ImmutableList<IDependencyNode> getNodes() { return com.google.common.collect.ImmutableList.of(node); }
            @Override public Optional<IDependencyNode> getNode(URI resourceURI) { return Optional.of(node); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableSet.of(Origin.BASE_DEFINITION); }
            @Override public com.google.common.collect.ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException {
                return com.google.common.collect.ImmutableList.of(node);
            }
        };

        ProcessConfiguration procCfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(procCfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateClasses", ProcessConfiguration.class, IDependencyGraph.class);
        m.setAccessible(true);
        try {
            m.invoke(p, procCfg, graph);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Integration style test for the public execute() method (covers the whole flow)
    // -------------------------------------------------------------------------

    @Test
    public void execute_runsCompleteWorkflow_withoutExceptions() throws Exception {
        // Prepare a minimal but valid configuration
        File dummyPkg = tmpFolder.newFile("pkg.tgz");
        PackageSourceStub src = new PackageSourceStub(Optional.of(dummyPkg));

        // value‑set and structure‑definition lists are empty – we only want to verify that the
        // processor traverses all steps without blowing up.
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        Mockito.when(cfg.getPackageSources()).thenReturn(List.of(src));
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        // No exception expected – if any step fails the test will fail.
        processor.execute(cfg);
    }

    @Test(expected = ProcessException.class)
    public void execute_propagatesExceptionFromConfigureFhirVersion() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getFhirVersion()).thenReturn(null); // will cause ProcessException
        Mockito.when(cfg.getPackageSources()).thenReturn(List.of(new PackageSourceStub(Optional.of(tmpFolder.newFile()))));
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.emptyList());

        processor.execute(cfg);
    }
}
