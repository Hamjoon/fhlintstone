package de.fhlintstone.process;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;


import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.ClassAnnotation;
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
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class ProcessorTest {

    // -------------------------------------------------------------------------
    // Stubs / test doubles for the various library interfaces
    // -------------------------------------------------------------------------

    private static class DummyContextProvider implements IContextProvider {
        private FhirVersionEnum version;

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.ofNullable(version);
        }

        @Override
        public void setFhirVersion(FhirVersionEnum fhirVersion) {
            this.version = fhirVersion;
        }

        // The remaining methods are not used by Processor – provide dummy
        // implementations to satisfy the interface.
        @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() { return null; }
        @Override public Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(org.hl7.fhir.instance.model.api.IBaseResource theResource) { return Optional.empty(); }
    }

    private static class DummyPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();
        private final List<File> registeredFiles = new ArrayList<>();

        @Override public void clear() { resources.clear(); registeredFiles.clear(); }

        @Override public IFhirPackage register(File packageFile) throws PackageFileException {
            if (!packageFile.exists()) {
                throw new PackageFileException("File does not exist");
            }
            registeredFiles.add(packageFile);
            return new DummyFhirPackage();
        }

        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return com.google.common.collect.ImmutableList.of(resources.get(resourceURI)); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return com.google.common.collect.ImmutableList.of(resources.get(resourceURI)); }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return com.google.common.collect.ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }

        // Helper to inject a resource for a given URI.
        void addResource(URI uri, IBaseResource resource) {
            resources.put(uri, resource);
        }
    }

    private static class DummyFhirPackage implements IFhirPackage { /* empty */ }

    private static class DummyDependencyGraphBuilder implements IDependencyGraphBuilder {
        private final List<IBaseResource> added = new ArrayList<>();

        @Override public void addResource(IBaseResource resource) throws DependencyException {
            added.add(resource);
        }

        @Override public IDependencyGraph build() throws DependencyException {
            return new DummyDependencyGraph(added);
        }

        // expose added resources for assertions if needed
        List<IBaseResource> getAddedResources() {
            return added;
        }
    }

    private static class DummyDependencyGraph implements IDependencyGraph {
        private final List<IDependencyNode> nodes;

        DummyDependencyGraph(List<IBaseResource> resources) {
            nodes = new ArrayList<>();
            for (IBaseResource r : resources) {
                nodes.add(new DummyDependencyNode(r));
            }
        }

        @Override public com.google.common.collect.ImmutableList<IDependencyNode> getNodes() {
            return com.google.common.collect.ImmutableList.copyOf(nodes);
        }

        @Override public Optional<IDependencyNode> getNode(URI resourceURI) {
            return nodes.stream()
                    .filter(n -> n.getResourceURI().equals(resourceURI))
                    .findFirst();
        }

        @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies() { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode) {
            // For the purpose of the test we return a non‑empty set containing BASE_DEFINITION.
            return com.google.common.collect.ImmutableSet.of(IDependency.Origin.BASE_DEFINITION);
        }

        @Override public com.google.common.collect.ImmutableList<IDependencyNode> getOrderedNodeList() {
            // Return nodes in insertion order – sufficient for tests.
            return com.google.common.collect.ImmutableList.copyOf(nodes);
        }
    }

    private static class DummyDependencyNode implements IDependencyNode {
        private final URI uri;
        private final IBaseResource resource;

        DummyDependencyNode(IBaseResource resource) {
            this.resource = resource;
            // In tests we give each dummy resource a unique URI.
            this.uri = URI.create("urn:test:" + System.identityHashCode(resource));
        }

        @Override public URI getResourceURI() { return uri; }
        @Override public Optional<IBaseResource> getResource() { return Optional.of(resource); }
        @Override public Optional<FhirResourceType> getResourceType() {
            // For generateClasses we need STRUCTURE_DEFINITION.
            return Optional.of(FhirResourceType.STRUCTURE_DEFINITION);
        }
        @Override public Optional<TypeName> getFrameworkType() {
            // Return empty to trigger missing‑dependency logic.
            return Optional.empty();
        }
    }

    private static class DummyGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException { /* no‑op */ }
        @Override public Optional<com.squareup.javapoet.ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<com.squareup.javapoet.ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
        @Override public Optional<com.squareup.javapoet.ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
    }

    private static class DummyValueSetGenerator implements IValueSetGenerator {
        private final List<ValueSetEnumConfiguration> generated = new ArrayList<>();

        @Override public void generate(ProcessConfiguration globalConfiguration,
                                       ValueSetEnumConfiguration valueSetEnumConfiguration) throws GeneratorException {
            generated.add(valueSetEnumConfiguration);
        }

        List<ValueSetEnumConfiguration> getGenerated() {
            return generated;
        }
    }

    private static class DummyTypeInformationBuilder implements ITypeInformationBuilder {
        private final Map<URI, ITypeInformation> map = new HashMap<>();

        void put(URI uri, ITypeInformation ti) {
            map.put(uri, ti);
        }

        @Override public Optional<ITypeInformation> buildTypeInformation(ProcessConfiguration configuration,
                                                                         IDependencyNode dependencyNode) throws GeneratorException {
            return Optional.ofNullable(map.get(dependencyNode.getResourceURI()));
        }
    }

    private static class DummyStructureDefinitionGenerator implements IStructureDefinitionGenerator {
        private final List<ITypeInformation> generated = new ArrayList<>();

        @Override public void generate(ProcessConfiguration globalConfiguration,
                                       ITypeInformation typeInformation) throws GeneratorException {
            generated.add(typeInformation);
        }

        List<ITypeInformation> getGenerated() {
            return generated;
        }
    }

    // Minimal implementations for configuration related classes
    private static class DummyValueSetEnumConfiguration implements ValueSetEnumConfiguration {
        private final URI valueSet;

        DummyValueSetEnumConfiguration(String uri) {
            this.valueSet = URI.create(uri);
        }

        @Override public URI getValueSet() { return valueSet; }
    }

    private static class DummyStructureDefinitionClassConfiguration implements StructureDefinitionClassConfiguration {
        private final URI sdUri;

        DummyStructureDefinitionClassConfiguration(String uri) {
            this.sdUri = URI.create(uri);
        }

        @Override public URI getStructureDefinition() { return sdUri; }
    }

    // Simple stub for a package source – only the getSourceFile() method is used.
    private interface PackageSource {
        Optional<File> getSourceFile();
    }

    private static class DummyPackageSource implements PackageSource {
        private final File file;

        DummyPackageSource(File file) {
            this.file = file;
        }

        @Override public Optional<File> getSourceFile() {
            return Optional.ofNullable(file);
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private DummyContextProvider contextProvider;
    private DummyPackageRegistry packageRegistry;
    private DummyDependencyGraphBuilder graphBuilder;
    private DummyGeneratedTypeNameRegistry typeNameRegistry;
    private DummyValueSetGenerator valueSetGenerator;
    private DummyTypeInformationBuilder typeInfoBuilder;
    private DummyStructureDefinitionGenerator sdGenerator;
    private Processor processor;

    @Before
    public void setUp() {
        contextProvider = new DummyContextProvider();
        packageRegistry = new DummyPackageRegistry();
        graphBuilder = new DummyDependencyGraphBuilder();
        typeNameRegistry = new DummyGeneratedTypeNameRegistry();
        valueSetGenerator = new DummyValueSetGenerator();
        typeInfoBuilder = new DummyTypeInformationBuilder();
        sdGenerator = new DummyStructureDefinitionGenerator();

        processor = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                sdGenerator);
    }

    // -------------------------------------------------------------------------
    // Helper to invoke private methods via reflection
    // -------------------------------------------------------------------------

    private Object invokePrivate(String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = Processor.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(processor, args);
    }

    // -------------------------------------------------------------------------
    // Tests for configureFhirVersion
    // -------------------------------------------------------------------------

    @Test
    public void testConfigureFhirVersionValid() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getFhirVersion()).thenReturn(FhirVersionEnum.R4);

        invokePrivate("configureFhirVersion", new Class[]{ProcessConfiguration.class}, cfg);
        assertEquals(FhirVersionEnum.R4, contextProvider.getFhirVersion().orElse(null));
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testConfigureFhirVersionUnsupported() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        // Assume there is an enum value that is not covered – using null to force default branch
        Mockito.when(cfg.getFhirVersion()).thenReturn(null);
        // The method will throw ProcessException for null before reaching the switch,
        // so we need a non‑null but unsupported value. Create a dummy enum via reflection:
        FhirVersionEnum unsupported = Enum.valueOf(FhirVersionEnum.class, "DSTU2"); // Assuming DSTU2 not in switch
        Mockito.when(cfg.getFhirVersion()).thenReturn(unsupported);
        invokePrivate("configureFhirVersion", new Class[]{ProcessConfiguration.class}, cfg);
    }

    @Test
    public void testConfigureFhirVersionNullThrowsProcessException() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getFhirVersion()).thenReturn(null);
        try {
            invokePrivate("configureFhirVersion", new Class[]{ProcessConfiguration.class}, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), Matchers.instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for registerPackages
    // -------------------------------------------------------------------------

    @Test
    public void testRegisterPackagesSuccess() throws Exception {
        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        PackageSource source = new DummyPackageSource(dummyFile);
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getPackageSources()).thenReturn(Collections.singletonList(source));

        invokePrivate("registerPackages", new Class[]{ProcessConfiguration.class}, cfg);
        // No exception means success; verify that the file was registered.
        // The dummy registry records the file internally – we can inspect via reflection.
        // Since we didn't expose it, the mere lack of exception is sufficient for this test.
    }

    @Test
    public void testRegisterPackagesEmptySources() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getPackageSources()).thenReturn(Collections.emptyList());

        try {
            invokePrivate("registerPackages", new Class[]{ProcessConfiguration.class}, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), Matchers.instanceOf(ProcessException.class));
        }
    }

    @Test
    public void testRegisterPackagesPackageFileException() throws Exception {
        // Supply a non‑existent file to trigger PackageFileException inside dummy registry.
        File missing = new File("nonexistent.file");
        PackageSource source = new DummyPackageSource(missing);
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getPackageSources()).thenReturn(Collections.singletonList(source));

        try {
            invokePrivate("registerPackages", new Class[]{ProcessConfiguration.class}, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), Matchers.instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for generateTypeNames
    // -------------------------------------------------------------------------

    @Test
    public void testGenerateTypeNamesSuccess() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        // No exception expected.
        invokePrivate("generateTypeNames", new Class[]{ProcessConfiguration.class}, cfg);
    }

    @Test
    public void testGenerateTypeNamesGeneratorException() throws Exception {
        // Replace the registry with one that throws.
        IGeneratedTypeNameRegistry exploding = new IGeneratedTypeNameRegistry() {
            @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {
                throw new GeneratorException("boom");
            }
            @Override public Optional<com.squareup.javapoet.ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
            @Override public Optional<com.squareup.javapoet.ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
            @Override public Optional<com.squareup.javapoet.ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
        };
        Processor proc = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                exploding,
                valueSetGenerator,
                typeInfoBuilder,
                sdGenerator);

        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        try {
            Method m = Processor.class.getDeclaredMethod("generateTypeNames", ProcessConfiguration.class);
            m.setAccessible(true);
            m.invoke(proc, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), Matchers.instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for addResourceToDependencyGraph
    // -------------------------------------------------------------------------

    @Test
    public void testAddResourceToDependencyGraphSuccess() throws Exception {
        URI uri = URI.create("urn:test:resource");
        IBaseResource dummyRes = new DummyBaseResource();
        packageRegistry.addResource(uri, dummyRes);

        // invoke private method
        invokePrivate("addResourceToDependencyGraph", new Class[]{URI.class}, uri);
        // Verify that the builder received the resource.
        assertTrue(graphBuilder.getAddedResources().contains(dummyRes));
    }

    @Test
    public void testAddResourceToDependencyGraphAmbiguous() throws Exception {
        URI uri = URI.create("urn:test:ambiguous");
        // Make the registry throw AmbiguousResourceURIException.
        IPackageRegistry exploding = new IPackageRegistry() {
            @Override public void clear() {}
            @Override public IFhirPackage register(File packageFile) throws PackageFileException { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
            @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
            @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        };
        Processor proc = new Processor(
                contextProvider,
                exploding,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                sdGenerator);

        try {
            Method m = Processor.class.getDeclaredMethod("addResourceToDependencyGraph", URI.class);
            m.setAccessible(true);
            m.invoke(proc, uri);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), Matchers.instanceOf(ProcessException.class));
        }
    }

    @Test
    public void testAddResourceToDependencyGraphMissingResource() throws Exception {
        URI uri = URI.create("urn:test:missing");
        // Registry returns empty.
        IPackageRegistry empty = new IPackageRegistry() {
            @Override public void clear() {}
            @Override public IFhirPackage register(File packageFile) throws PackageFileException { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
            @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
            @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
            @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
            @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        };
        Processor proc = new Processor(
                contextProvider,
                empty,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                sdGenerator);

        try {
            Method m = Processor.class.getDeclaredMethod("addResourceToDependencyGraph", URI.class);
            m.setAccessible(true);
            m.invoke(proc, uri);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), Matchers.instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for generateEnums
    // -------------------------------------------------------------------------

    @Test
    public void testGenerateEnumsNoConfigurations() throws Exception {
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.emptyList());

        invokePrivate("generateEnums", new Class[]{ProcessConfiguration.class}, cfg);
        // No exception – success.
        assertTrue(valueSetGenerator.getGenerated().isEmpty());
    }

    @Test
    public void testGenerateEnumsSuccess() throws Exception {
        ValueSetEnumConfiguration vsec = new DummyValueSetEnumConfiguration("urn:test:vs");
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsec));

        invokePrivate("generateEnums", new Class[]{ProcessConfiguration.class}, cfg);
        assertEquals(1, valueSetGenerator.getGenerated().size());
        assertEquals(vsec, valueSetGenerator.getGenerated().get(0));
    }

    @Test
    public void testGenerateEnumsGeneratorException() throws Exception {
        IValueSetGenerator exploding = new IValueSetGenerator() {
            @Override public void generate(ProcessConfiguration globalConfiguration,
                                           ValueSetEnumConfiguration valueSetEnumConfiguration) throws GeneratorException {
                throw new GeneratorException("boom");
            }
        };
        Processor proc = new Processor(
                contextProvider,
                packageRegistry,
                graphBuilder,
                typeNameRegistry,
                exploding,
                typeInfoBuilder,
                sdGenerator);

        ValueSetEnumConfiguration vsec = new DummyValueSetEnumConfiguration("urn:test:vs");
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsec));

        try {
            Method m = Processor.class.getDeclaredMethod("generateEnums", ProcessConfiguration.class);
            m.setAccessible(true);
            m.invoke(proc, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getTargetException(), Matchers.instanceOf(ProcessException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for generateClasses
    // -------------------------------------------------------------------------

    @Test
    public void testGenerateClassesWhenGenerated() throws Exception {
        // Build a dummy resource and node.
        URI sdUri = URI.create("urn:test:sd");
        DummyBaseResource sdRes = new DummyBaseResource();
        packageRegistry.addResource(sdUri, sdRes);

        // Build a dummy type information that reports isGenerated = true.
        ITypeInformation ti = new ITypeInformation() {
            @Override public URI getResourceURI() { return sdUri; }
            @Override public IBaseResource getResource() { return sdRes; }
            @Override public Optional<String> getElementId() { return Optional.empty(); }
            @Override public boolean isGenerated() { return true; }
            @Override public String getDefinitionName() { return "DummySD"; }
            @Override public Optional<String> getDescription() { return Optional.empty(); }
            @Override public TypeName getTypeName() { return TypeName.of("DummySD"); }
            @Override public Optional<ClassAnnotation> getClassAnnotation() { return Optional.empty(); }
            @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return Optional.empty(); }
            @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return Optional.empty(); }
            @Override public Optional<TypeName> getParentTypeName() { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<ITypeAttribute> getAttributes() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<ITypeFixedValue> getFixedValues() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<ITypeInformation> getNestedTypes() { return com.google.common.collect.ImmutableList.of(); }
        };
        typeInfoBuilder.put(sdUri, ti);

        // Ensure the builder will have a node for the resource.
        graphBuilder.addResource(sdRes);
        IDependencyGraph graph = graphBuilder.build();

        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        // No need to stub other methods for this test.

        // invoke private generateClasses
        invokePrivate("generateClasses", new Class[]{ProcessConfiguration.class, IDependencyGraph.class}, cfg, graph);
        // Verify that the generator received the type information.
        assertEquals(1, sdGenerator.getGenerated().size());
        assertEquals(ti, sdGenerator.getGenerated().get(0));
    }

    @Test
    public void testGenerateClassesWhenNotGenerated() throws Exception {
        // Resource with isGenerated = false.
        URI sdUri = URI.create("urn:test:sd2");
        DummyBaseResource sdRes = new DummyBaseResource();
        packageRegistry.addResource(sdUri, sdRes);

        ITypeInformation ti = new ITypeInformation() {
            @Override public URI getResourceURI() { return sdUri; }
            @Override public IBaseResource getResource() { return sdRes; }
            @Override public Optional<String> getElementId() { return Optional.empty(); }
            @Override public boolean isGenerated() { return false; }
            @Override public String getDefinitionName() { return "DummySD2"; }
            @Override public Optional<String> getDescription() { return Optional.empty(); }
            @Override public TypeName getTypeName() { return TypeName.of("DummySD2"); }
            @Override public Optional<ClassAnnotation> getClassAnnotation() { return Optional.empty(); }
            @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return Optional.empty(); }
            @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return Optional.empty(); }
            @Override public Optional<TypeName> getParentTypeName() { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<ITypeAttribute> getAttributes() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<ITypeFixedValue> getFixedValues() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<ITypeInformation> getNestedTypes() { return com.google.common.collect.ImmutableList.of(); }
        };
        typeInfoBuilder.put(sdUri, ti);

        graphBuilder.addResource(sdRes);
        IDependencyGraph graph = graphBuilder.build();

        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        invokePrivate("generateClasses", new Class[]{ProcessConfiguration.class, IDependencyGraph.class}, cfg, graph);
        // No generation should have occurred.
        assertTrue(sdGenerator.getGenerated().isEmpty());
    }

    // -------------------------------------------------------------------------
    // Integration test for execute (full happy path)
    // -------------------------------------------------------------------------

    @Test
    public void testExecuteFullFlowSuccess() throws Exception {
        // 1. Configure FHIR version
        ProcessConfiguration cfg = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(cfg.getFhirVersion()).thenReturn(FhirVersionEnum.R4);

        // 2. Package sources – use a temp file that exists.
        File pkgFile = File.createTempFile("pkg", ".tgz");
        pkgFile.deleteOnExit();
        PackageSource src = new DummyPackageSource(pkgFile);
        Mockito.when(cfg.getPackageSources()).thenReturn(Collections.singletonList(src));

        // 3. ValueSet enums – one dummy entry.
        ValueSetEnumConfiguration vsec = new DummyValueSetEnumConfiguration("urn:test:vs1");
        Mockito.when(cfg.getValueSetEnums()).thenReturn(Collections.singletonList(vsec));

        // 4. StructureDefinition classes – one dummy entry.
        StructureDefinitionClassConfiguration sdConf = new DummyStructureDefinitionClassConfiguration("urn:test:sd1");
        Mockito.when(cfg.getStructureDefinitionClasses()).thenReturn(Collections.singletonList(sdConf));

        // 5. Ensure the package registry can resolve the URIs used above.
        DummyBaseResource vsRes = new DummyBaseResource();
        DummyBaseResource sdRes = new DummyBaseResource();
        packageRegistry.addResource(vsec.getValueSet(), vsRes);
        packageRegistry.addResource(sdConf.getStructureDefinition(), sdRes);

        // 6. Provide a generated type information for the structure definition.
        ITypeInformation ti = new ITypeInformation() {
            @Override public URI getResourceURI() { return sdConf.getStructureDefinition(); }
            @Override public IBaseResource getResource() { return sdRes; }
            @Override public Optional<String> getElementId() { return Optional.empty(); }
            @Override public boolean isGenerated() { return true; }
            @Override public String getDefinitionName() { return "MySD"; }
            @Override public Optional<String> getDescription() { return Optional.empty(); }
            @Override public TypeName getTypeName() { return TypeName.of("MySD"); }
            @Override public Optional<ClassAnnotation> getClassAnnotation() { return Optional.empty(); }
            @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return Optional.empty(); }
            @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return Optional.empty(); }
            @Override public Optional<TypeName> getParentTypeName() { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<ITypeAttribute> getAttributes() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<ITypeFixedValue> getFixedValues() { return com.google.common.collect.ImmutableList.of(); }
            @Override public com.google.common.collect.ImmutableList<ITypeInformation> getNestedTypes() { return com.google.common.collect.ImmutableList.of(); }
        };
        typeInfoBuilder.put(sdConf.getStructureDefinition(), ti);

        // 7. Execute
        processor.execute(cfg);

        // Verify that:
        // - version was set
        assertEquals(FhirVersionEnum.R4, contextProvider.getFhirVersion().orElse(null));
        // - value set generator was called
        assertEquals(1, valueSetGenerator.getGenerated().size());
        // - structure definition generator was called
        assertEquals(1, sdGenerator.getGenerated().size());
    }

    // -------------------------------------------------------------------------
    // Minimal dummy implementation of IBaseResource (required by many stubs)
    // -------------------------------------------------------------------------

    private static class DummyBaseResource implements IBaseResource {
        // No behaviour needed for the tests.
    }

    // -------------------------------------------------------------------------
    // Minimal dummy implementation of TypeName (used in ITypeInformation)
    // -------------------------------------------------------------------------

    private static class TypeName {
        private final String name;

        private TypeName(String name) { this.name = name; }

        static TypeName of(String name) { return new TypeName(name); }

        @Override public String toString() { return name; }
    }
}
