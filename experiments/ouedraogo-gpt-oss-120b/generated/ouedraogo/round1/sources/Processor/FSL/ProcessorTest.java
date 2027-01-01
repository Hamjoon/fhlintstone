package de.fhlintstone.process;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;


import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.*;
import de.fhlintstone.generator.*;
import de.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import de.fhlintstone.generator.valueset.IValueSetGenerator;
import de.fhlintstone.packages.*;
import de.fhlintstone.process.config.*;
import org.junit.Test;

import java.io.File;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Processor}.  All collaborators are implemented as
 * lightweight concrete stubs – no mocking frameworks are used – in order to
 * stay within the constraints of the exercise.
 */
public class ProcessorTest {

    /* -----------------------------------------------------------------------
     *  Minimal stub implementations for the various library interfaces
     * --------------------------------------------------------------------- */

    /** Very small {@link IContextProvider} implementation. */
    static class StubContextProvider implements IContextProvider {
        private FhirVersionEnum version;

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.ofNullable(version);
        }

        @Override
        public void setFhirVersion(FhirVersionEnum fhirVersion) {
            this.version = Objects.requireNonNull(fhirVersion);
        }

        // The remaining methods are not used by Processor – provide dummy bodies.
        @Override public IParser newJsonParser() { return null; }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { return Optional.empty(); }
    }

    /** Stub for {@link IPackageRegistry}. */
    static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();
        private final List<File> cleared = new ArrayList<>();

        @Override public void clear() { cleared.add(new File("cleared")); }

        @Override
        public IFhirPackage register(File packageFile) throws PackageFileException {
            // In the test we treat the file name as the identifier of the package.
            // No real parsing is performed.
            return () -> packageFile.getName();
        }

        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return getUniqueResource(resourceURI); }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }

        /** Helper to inject a resource for a given URI. */
        void addResource(URI uri, IBaseResource resource) {
            resources.put(uri, resource);
        }
    }

    /** Stub for {@link IDependencyGraphBuilder}. */
    static class StubDependencyGraphBuilder implements IDependencyGraphBuilder {
        private final List<IBaseResource> added = new ArrayList<>();
        private IDependencyGraph graphToReturn;

        @Override public void addResource(IBaseResource resource) { added.add(resource); }

        @Override public IDependencyGraph build() { return graphToReturn; }

        /** Set the graph that will be returned by {@code build()}. */
        void setGraph(IDependencyGraph graph) { this.graphToReturn = graph; }

        /** Expose the resources that were added – useful for assertions. */
        List<IBaseResource> getAddedResources() { return added; }
    }

    /** Minimal {@link IDependencyGraph}. */
    static class StubDependencyGraph implements IDependencyGraph {
        private final List<IDependencyNode> nodes;
        private final Map<URI, IDependencyNode> nodeByUri;
        private final Set<IDependency.Origin> relevantOrigins = EnumSet.of(
                Origin.BASE_DEFINITION, Origin.BINDING_VALUE_SET, Origin.TYPE_CODE, Origin.TYPE_PROFILE);

        StubDependencyGraph(List<IDependencyNode> nodes) {
            this.nodes = nodes;
            this.nodeByUri = new HashMap<>();
            for (IDependencyNode n : nodes) {
                nodeByUri.put(n.getResourceURI(), n);
            }
        }

        @Override public ImmutableList<IDependencyNode> getNodes() { return ImmutableList.copyOf(nodes); }
        @Override public Optional<IDependencyNode> getNode(URI resourceURI) { return Optional.ofNullable(nodeByUri.get(resourceURI)); }
        @Override public ImmutableList<IDependency> getDependencies() { return ImmutableList.of(); }
        @Override public ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode) { return ImmutableList.of(); }
        @Override public ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode) { return ImmutableList.of(); }
        @Override public ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode) { return ImmutableSet.copyOf(relevantOrigins); }
        @Override public ImmutableList<IDependencyNode> getOrderedNodeList() { return ImmutableList.copyOf(nodes); }
    }

    /** Stub for {@link IDependencyNode}. */
    static class StubDependencyNode implements IDependencyNode {
        private final URI uri;
        private final FhirResourceType type;
        private final Optional<TypeName> frameworkType; // empty => not a HAPI implementation
        private final Optional<IBaseResource> resource;

        StubDependencyNode(URI uri, FhirResourceType type, Optional<TypeName> frameworkType, Optional<IBaseResource> resource) {
            this.uri = uri;
            this.type = type;
            this.frameworkType = frameworkType;
            this.resource = resource;
        }

        @Override public URI getResourceURI() { return uri; }
        @Override public Optional<IBaseResource> getResource() { return resource; }
        @Override public Optional<FhirResourceType> getResourceType() { return Optional.ofNullable(type); }
        @Override public Optional<TypeName> getFrameworkType() { return frameworkType; }
    }

    /** Stub for {@link IGeneratedTypeNameRegistry}. */
    static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private boolean shouldThrow = false;

        void setThrow(boolean b) { shouldThrow = b; }

        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {
            if (shouldThrow) {
                throw new GeneratorException("invalid config");
            }
        }

        @Override public Optional<ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
    }

    /** Stub for {@link IValueSetGenerator}. */
    static class StubValueSetGenerator implements IValueSetGenerator {
        private boolean shouldThrow = false;
        private final List<ValueSetEnumConfiguration> generated = new ArrayList<>();

        void setThrow(boolean b) { shouldThrow = b; }

        @Override
        public void generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration valueSetEnumConfiguration) throws GeneratorException {
            if (shouldThrow) {
                throw new GeneratorException("generation failed");
            }
            generated.add(valueSetEnumConfiguration);
        }

        List<ValueSetEnumConfiguration> getGenerated() { return generated; }
    }

    /** Stub for {@link ITypeInformationBuilder}. */
    static class StubTypeInformationBuilder implements ITypeInformationBuilder {
        private boolean shouldThrow = false;
        private final Map<URI, ITypeInformation> map = new HashMap<>();

        void setThrow(boolean b) { shouldThrow = b; }

        void addInformation(URI uri, ITypeInformation info) { map.put(uri, info); }

        @Override
        public Optional<ITypeInformation> buildTypeInformation(ProcessConfiguration configuration, IDependencyNode dependencyNode) throws GeneratorException {
            if (shouldThrow) {
                throw new GeneratorException("type info failed");
            }
            return Optional.ofNullable(map.get(dependencyNode.getResourceURI()));
        }
    }

    /** Stub for {@link IStructureDefinitionGenerator}. */
    static class StubStructureDefinitionGenerator implements IStructureDefinitionGenerator {
        private boolean shouldThrow = false;
        private final List<ITypeInformation> generated = new ArrayList<>();

        void setThrow(boolean b) { shouldThrow = b; }

        @Override
        public void generate(ProcessConfiguration globalConfiguration, ITypeInformation typeInformation) throws GeneratorException {
            if (shouldThrow) {
                throw new GeneratorException("sd generation failed");
            }
            generated.add(typeInformation);
        }

        List<ITypeInformation> getGenerated() { return generated; }
    }

    /** Very small {@link ITypeInformation} implementation. */
    static class StubTypeInformation implements ITypeInformation {
        private final URI uri;
        private final IBaseResource resource;
        private final boolean generated;
        private final TypeName typeName;

        StubTypeInformation(URI uri, IBaseResource resource, boolean generated, TypeName typeName) {
            this.uri = uri;
            this.resource = resource;
            this.generated = generated;
            this.typeName = typeName;
        }

        @Override public URI getResourceURI() { return uri; }
        @Override public IBaseResource getResource() { return resource; }
        @Override public Optional<String> getElementId() { return Optional.empty(); }
        @Override public boolean isGenerated() { return generated; }
        @Override public String getDefinitionName() { return "def"; }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public TypeName getTypeName() { return typeName; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return Optional.empty(); }
        @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return Optional.empty(); }
        @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return Optional.empty(); }
        @Override public Optional<TypeName> getParentTypeName() { return Optional.empty(); }
        @Override public ImmutableList<ITypeAttribute> getAttributes() { return ImmutableList.of(); }
        @Override public ImmutableList<ITypeFixedValue> getFixedValues() { return ImmutableList.of(); }
        @Override public ImmutableList<ITypeInformation> getNestedTypes() { return ImmutableList.of(); }
    }

    /** Stub for {@link ProcessConfiguration}. Only the methods used by {@link Processor} are implemented. */
    static class StubProcessConfiguration extends ProcessConfiguration {
        private FhirVersionEnum fhirVersion;
        private final List<PackageSource> packageSources = new ArrayList<>();
        private final List<ValueSetEnumConfiguration> valueSetEnums = new ArrayList<>();
        private final List<StructureDefinitionClassConfiguration> sdClasses = new ArrayList<>();

        StubProcessConfiguration(FhirVersionEnum fhirVersion) {
            this.fhirVersion = fhirVersion;
        }

        void addPackageSource(File file) {
            packageSources.add(new PackageSource(Optional.ofNullable(file)));
        }

        void addValueSetEnum(URI uri) {
            valueSetEnums.add(new ValueSetEnumConfiguration(uri));
        }

        void addStructureDefinitionClass(URI uri) {
            sdClasses.add(new StructureDefinitionClassConfiguration(uri));
        }

        // --- methods required by Processor ---------------------------------
        public FhirVersionEnum getFhirVersion() { return fhirVersion; }
        public List<PackageSource> getPackageSources() { return packageSources; }
        public List<ValueSetEnumConfiguration> getValueSetEnums() { return valueSetEnums; }
        public List<StructureDefinitionClassConfiguration> getStructureDefinitionClasses() { return sdClasses; }
    }

    /** Minimal package source – only the {@code getSourceFile()} method is needed. */
    static class PackageSource {
        private final Optional<File> sourceFile;
        PackageSource(Optional<File> sourceFile) { this.sourceFile = sourceFile; }
        public Optional<File> getSourceFile() { return sourceFile; }
    }

    /** Minimal enum representing supported FHIR versions. */
    enum FhirVersionEnum { R4, R4B, R5, DSTU2 }

    /** Minimal placeholder implementations for the remaining external types. */
    interface IParser {}
    interface BaseRuntimeElementDefinition<T> {}
    interface RuntimeResourceDefinition {}
    interface IBase {}
    interface IBaseResource {}
    interface TypeName {}
    interface ClassName {}
    interface IFhirPackage { String getName(); }

    /* -----------------------------------------------------------------------
     *  Helper method to build a Processor with all stubs wired.
     * --------------------------------------------------------------------- */
    private Processor createProcessor(
            StubContextProvider ctx,
            StubPackageRegistry pkgReg,
            StubDependencyGraphBuilder graphBuilder,
            StubGeneratedTypeNameRegistry nameReg,
            StubValueSetGenerator vsGen,
            StubTypeInformationBuilder tiBuilder,
            StubStructureDefinitionGenerator sdGen) {

        return new Processor(
                ctx,
                pkgReg,
                graphBuilder,
                nameReg,
                vsGen,
                tiBuilder,
                sdGen);
    }

    /* -----------------------------------------------------------------------
     *  Test cases
     * --------------------------------------------------------------------- */

    /** configureFhirVersion – happy path with a supported version. */
    @Test
    public void testConfigureFhirVersionSupported() throws Exception {
        StubContextProvider ctx = new StubContextProvider();
        Processor p = createProcessor(
                ctx,
                new StubPackageRegistry(),
                new StubDependencyGraphBuilder(),
                new StubGeneratedTypeNameRegistry(),
                new StubValueSetGenerator(),
                new StubTypeInformationBuilder(),
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        // invoke the private method via reflection
        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("configureFhirVersion", ProcessConfiguration.class);
        m.setAccessible(true);
        m.invoke(p, cfg);

        assertEquals(FhirVersionEnum.R4, ctx.getFhirVersion().orElse(null));
    }

    /** configureFhirVersion – null version must raise ProcessException. */
    @Test
    public void testConfigureFhirVersionNull() throws Exception {
        Processor p = createProcessor(
                new StubContextProvider(),
                new StubPackageRegistry(),
                new StubDependencyGraphBuilder(),
                new StubGeneratedTypeNameRegistry(),
                new StubValueSetGenerator(),
                new StubTypeInformationBuilder(),
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(null);

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("configureFhirVersion", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof ProcessException);
        }
    }

    /** configureFhirVersion – unsupported version triggers UnsupportedFHIRVersionException. */
    @Test
    public void testConfigureFhirVersionUnsupported() throws Exception {
        Processor p = createProcessor(
                new StubContextProvider(),
                new StubPackageRegistry(),
                new StubDependencyGraphBuilder(),
                new StubGeneratedTypeNameRegistry(),
                new StubValueSetGenerator(),
                new StubTypeInformationBuilder(),
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.DSTU2);

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("configureFhirVersion", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof UnsupportedFHIRVersionException);
        }
    }

    /** registerPackages – empty source list results in ProcessException. */
    @Test
    public void testRegisterPackagesEmptySources() throws Exception {
        Processor p = createProcessor(
                new StubContextProvider(),
                new StubPackageRegistry(),
                new StubDependencyGraphBuilder(),
                new StubGeneratedTypeNameRegistry(),
                new StubValueSetGenerator(),
                new StubTypeInformationBuilder(),
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        // no package sources added -> empty list

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("registerPackages", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof ProcessException);
        }
    }

    /** registerPackages – successful registration of a single package. */
    @Test
    public void testRegisterPackagesSuccess() throws Exception {
        StubPackageRegistry pkgReg = new StubPackageRegistry();
        Processor p = createProcessor(
                new StubContextProvider(),
                pkgReg,
                new StubDependencyGraphBuilder(),
                new StubGeneratedTypeNameRegistry(),
                new StubValueSetGenerator(),
                new StubTypeInformationBuilder(),
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        // create a temporary file to act as a package – the file does not need to exist.
        File dummyFile = new File("dummyPackage.tgz");
        cfg.addPackageSource(dummyFile);

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("registerPackages", ProcessConfiguration.class);
        m.setAccessible(true);
        // should complete without exception
        m.invoke(p, cfg);
    }

    /** generateTypeNames – propagates GeneratorException as ProcessException. */
    @Test
    public void testGenerateTypeNamesException() throws Exception {
        StubGeneratedTypeNameRegistry nameReg = new StubGeneratedTypeNameRegistry();
        nameReg.setThrow(true); // force exception

        Processor p = createProcessor(
                new StubContextProvider(),
                new StubPackageRegistry(),
                new StubDependencyGraphBuilder(),
                nameReg,
                new StubValueSetGenerator(),
                new StubTypeInformationBuilder(),
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        // add a dummy package source so that earlier steps do not fail
        cfg.addPackageSource(new File("dummy.tgz"));

        // invoke the private method directly
        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateTypeNames", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof ProcessException);
            assertTrue(e.getCause().getCause() instanceof GeneratorException);
        }
    }

    /** generateEnums – when the generator throws, a ProcessException is raised. */
    @Test
    public void testGenerateEnumsGeneratorException() throws Exception {
        StubValueSetGenerator vsGen = new StubValueSetGenerator();
        vsGen.setThrow(true);

        Processor p = createProcessor(
                new StubContextProvider(),
                new StubPackageRegistry(),
                new StubDependencyGraphBuilder(),
                new StubGeneratedTypeNameRegistry(),
                vsGen,
                new StubTypeInformationBuilder(),
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        cfg.addPackageSource(new File("pkg.tgz"));
        cfg.addValueSetEnum(new URI("urn:vs:test"));

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateEnums", ProcessConfiguration.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof ProcessException);
            assertTrue(e.getCause().getCause() instanceof GeneratorException);
        }
    }

    /** generateClasses – successful generation path (type info present & generated). */
    @Test
    public void testGenerateClassesSuccess() throws Exception {
        // Build a stub dependency graph containing a single StructureDefinition node.
        URI sdUri = new URI("urn:sd:test");
        StubDependencyNode node = new StubDependencyNode(
                sdUri,
                FhirResourceType.STRUCTURE_DEFINITION,
                Optional.empty(), // no HAPI framework implementation
                Optional.empty());

        StubDependencyGraph graph = new StubDependencyGraph(Collections.singletonList(node));

        StubDependencyGraphBuilder graphBuilder = new StubDependencyGraphBuilder();
        graphBuilder.setGraph(graph);

        // Stub resource that will be returned by the package registry.
        IBaseResource dummyResource = new IBaseResource() {};
        StubPackageRegistry pkgReg = new StubPackageRegistry();
        pkgReg.addResource(sdUri, dummyResource);

        // Type information that indicates the class should be generated.
        TypeName dummyTypeName = new TypeName() {};
        StubTypeInformation typeInfo = new StubTypeInformation(sdUri, dummyResource, true, dummyTypeName);

        StubTypeInformationBuilder tiBuilder = new StubTypeInformationBuilder();
        tiBuilder.addInformation(sdUri, typeInfo);

        StubStructureDefinitionGenerator sdGen = new StubStructureDefinitionGenerator();

        Processor p = createProcessor(
                new StubContextProvider(),
                pkgReg,
                graphBuilder,
                new StubGeneratedTypeNameRegistry(),
                new StubValueSetGenerator(),
                tiBuilder,
                sdGen);

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        cfg.addPackageSource(new File("pkg.tgz"));

        // invoke generateClasses (private) via reflection
        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateClasses", ProcessConfiguration.class, IDependencyGraph.class);
        m.setAccessible(true);
        m.invoke(p, cfg, graph);

        // verify that the structure definition generator was called exactly once
        assertEquals(1, sdGen.getGenerated().size());
        assertSame(typeInfo, sdGen.getGenerated().get(0));
    }

    /** generateClasses – when type information builder throws, ProcessException propagates. */
    @Test
    public void testGenerateClassesBuilderException() throws Exception {
        // graph with one node
        URI sdUri = new URI("urn:sd:bad");
        StubDependencyNode node = new StubDependencyNode(
                sdUri,
                FhirResourceType.STRUCTURE_DEFINITION,
                Optional.empty(),
                Optional.empty());

        StubDependencyGraph graph = new StubDependencyGraph(Collections.singletonList(node));
        StubDependencyGraphBuilder graphBuilder = new StubDependencyGraphBuilder();
        graphBuilder.setGraph(graph);

        StubTypeInformationBuilder tiBuilder = new StubTypeInformationBuilder();
        tiBuilder.setThrow(true); // force exception

        Processor p = createProcessor(
                new StubContextProvider(),
                new StubPackageRegistry(),
                graphBuilder,
                new StubGeneratedTypeNameRegistry(),
                new StubValueSetGenerator(),
                tiBuilder,
                new StubStructureDefinitionGenerator());

        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        cfg.addPackageSource(new File("pkg.tgz"));

        java.lang.reflect.Method m = Processor.class.getDeclaredMethod("generateClasses", ProcessConfiguration.class, IDependencyGraph.class);
        m.setAccessible(true);
        try {
            m.invoke(p, cfg, graph);
            fail("Expected ProcessException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof ProcessException);
            assertTrue(e.getCause().getCause() instanceof GeneratorException);
        }
    }

    /** end‑to‑end happy path – execute() runs without throwing. */
    @Test
    public void testExecuteHappyPath() throws Exception {
        // ----- set up stubs -------------------------------------------------
        StubContextProvider ctx = new StubContextProvider();

        StubPackageRegistry pkgReg = new StubPackageRegistry();

        // package source
        File pkgFile = new File("myPackage.tgz");
        StubProcessConfiguration cfg = new StubProcessConfiguration(FhirVersionEnum.R4);
        cfg.addPackageSource(pkgFile);

        // value set configuration
        URI vsUri = new URI("urn:vs:happy");
        cfg.addValueSetEnum(vsUri);
        // add a dummy resource for the value set so that addResourceToDependencyGraph works
        IBaseResource vsResource = new IBaseResource() {};
        pkgReg.addResource(vsUri, vsResource);

        // structure definition configuration
        URI sdUri = new URI("urn:sd:happy");
        cfg.addStructureDefinitionClass(sdUri);
        IBaseResource sdResource = new IBaseResource() {};
        pkgReg.addResource(sdUri, sdResource);

        // dependency graph – two nodes (VS and SD)
        StubDependencyNode vsNode = new StubDependencyNode(vsUri, FhirResourceType.VALUE_SET, Optional.empty(), Optional.of(vsResource));
        StubDependencyNode sdNode = new StubDependencyNode(sdUri, FhirResourceType.STRUCTURE_DEFINITION, Optional.empty(), Optional.of(sdResource));
        StubDependencyGraph graph = new StubDependencyGraph(Arrays.asList(vsNode, sdNode));
        StubDependencyGraphBuilder graphBuilder = new StubDependencyGraphBuilder();
        graphBuilder.setGraph(graph);

        // type information for the structure definition – marked as generated
        TypeName tn = new TypeName() {};
        StubTypeInformation sdInfo = new StubTypeInformation(sdUri, sdResource, true, tn);
        StubTypeInformationBuilder tiBuilder = new StubTypeInformationBuilder();
        tiBuilder.addInformation(sdUri, sdInfo);

        StubValueSetGenerator vsGen = new StubValueSetGenerator();
        StubStructureDefinitionGenerator sdGen = new StubStructureDefinitionGenerator();
        StubGeneratedTypeNameRegistry nameReg = new StubGeneratedTypeNameRegistry();

        Processor p = createProcessor(
                ctx,
                pkgReg,
                graphBuilder,
                nameReg,
                vsGen,
                tiBuilder,
                sdGen);

        // ----- run the processor -------------------------------------------
        p.execute(cfg);

        // ----- assertions ---------------------------------------------------
        // context provider must have received the version
        assertEquals(FhirVersionEnum.R4, ctx.getFhirVersion().orElse(null));

        // value set generator should have been called once
        assertEquals(1, vsGen.getGenerated().size());
        assertEquals(vsUri, vsGen.getGenerated().get(0).getValueSet());

        // structure definition generator should have been called once
        assertEquals(1, sdGen.getGenerated().size());
        assertSame(sdInfo, sdGen.getGenerated().get(0));
    }
}
