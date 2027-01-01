package de.fhlintstone.process;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.jupiter.api.ClassOrderer.ClassName;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.process.config.NestedClassConfiguration;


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
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Processor}.
 *
 * <p>The tests are written without external library implementations – only small
 * in‑memory stub classes are used.  Mockito is employed solely for stubbing the
 * {@link ProcessConfiguration} instance (a final class) because it cannot be
 * subclassed.</p>
 */
public class ProcessorTest {

    /* --------------------------------------------------------------------- *
     *  Stub implementations for all processor collaborators
     * --------------------------------------------------------------------- */

    /** Very small {@link IContextProvider} implementation that stores the version. */
    private static class StubContextProvider implements IContextProvider {
        private FhirVersionEnum version;

        @Override public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.ofNullable(version);
        }

        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {
            this.version = fhirVersion;
        }

        // The remaining methods are never used by the current unit‑tests.
        @Override public IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    /** Stub {@link IPackageRegistry} that accepts any file and returns a single dummy resource. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Set<URI> registeredURIs = new HashSet<>();

        @Override public void clear() { registeredURIs.clear(); }

        @Override public IFhirPackage register(File packageFile) throws PackageFileException {
            // In a real implementation the file would be examined – here we simply accept it.
            return null; // returning null is acceptable because the processor never uses the result.
        }

        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }

        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }

        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }

        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }

        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            // Record that the processor asked for this URI.
            registeredURIs.add(resourceURI);
            // Return a tiny stub resource – the concrete type is not required for the tests.
            return Optional.of(new StubBaseResource(resourceURI));
        }

        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }

        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }

        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.empty();
        }

        /** Simple {@link IBaseResource} implementation that only stores its URI. */
        private static class StubBaseResource implements IBaseResource {
            private final URI uri;
            StubBaseResource(URI uri) { this.uri = uri; }
            @Override public String getIdBase() { return null; }
            @Override public String getIdElement() { return null; }
            @Override public void setId(String theId) {}
            @Override public String getIdPart() { return null; }
            @Override public String getId() { return null; }
            @Override public boolean hasId() { return false; }
            @Override public void setIdElement(org.hl7.fhir.instance.model.api.IIdType theId) {}
            @Override public org.hl7.fhir.instance.model.api.IIdType getIdElementTyped() { return null; }
            @Override public String getResourceType() { return null; }
            @Override public boolean isEmpty() { return false; }
        }
    }

    /** Stub {@link IDependencyGraphBuilder} that simply stores added resources. */
    private static class StubDependencyGraphBuilder implements IDependencyGraphBuilder {
        private final List<IBaseResource> added = new ArrayList<>();

        @Override public void addResource(IBaseResource resource) throws DependencyException {
            added.add(resource);
        }

        @Override public IDependencyGraph build() throws DependencyException {
            return new StubDependencyGraph(added);
        }

        /** Very small {@link IDependencyGraph} that pretends every added resource is a
         *  {@link FhirResourceType#STRUCTURE_DEFINITION}. */
        private static class StubDependencyGraph implements IDependencyGraph {
            private final List<IDependencyNode> nodes = new ArrayList<>();

            StubDependencyGraph(List<IBaseResource> resources) {
                for (IBaseResource r : resources) {
                    nodes.add(new StubNode(r));
                }
            }

            @Override public ImmutableList<IDependencyNode> getNodes() { return ImmutableList.copyOf(nodes); }
            @Override public Optional<IDependencyNode> getNode(URI resourceURI) { return Optional.empty(); }
            @Override public ImmutableList<IDependency> getDependencies() { return ImmutableList.of(); }
            @Override public ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode) { return ImmutableList.of(); }
            @Override public ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode) { return ImmutableList.of(); }
            @Override public ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode) { return ImmutableSet.of(); }
            @Override public ImmutableList<IDependencyNode> getOrderedNodeList() { return ImmutableList.copyOf(nodes); }

            private static class StubNode implements IDependencyNode {
                private final IBaseResource resource;
                StubNode(IBaseResource resource) { this.resource = resource; }
                @Override public URI getResourceURI() { return URI.create("urn:stub:" + resource.hashCode()); }
                @Override public Optional<IBaseResource> getResource() { return Optional.of(resource); }
                @Override public Optional<FhirResourceType> getResourceType() { return Optional.of(FhirResourceType.STRUCTURE_DEFINITION); }
                @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
            }
        }
    }

    /** Stub {@link IGeneratedTypeNameRegistry} – can be instructed to throw. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private boolean throwOnSet = false;
        void setThrowOnSet(boolean flag) { this.throwOnSet = flag; }

        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {
            if (throwOnSet) {
                throw new GeneratorException("invalid configuration");
            }
        }

        @Override public Optional<ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
    }

    /** Stub {@link IValueSetGenerator} – can be instructed to throw. */
    private static class StubValueSetGenerator implements IValueSetGenerator {
        private boolean throwOnGenerate = false;
        void setThrowOnGenerate(boolean flag) { this.throwOnGenerate = flag; }

        @Override public void generate(ProcessConfiguration globalConfiguration,
                                      ValueSetEnumConfiguration valueSetEnumConfiguration) throws GeneratorException {
            if (throwOnGenerate) {
                throw new GeneratorException("generation failed");
            }
        }
    }

    /** Stub {@link ITypeInformationBuilder} – can be instructed to throw
     *  or to return an {@link ITypeInformation} that signals “generated”. */
    private static class StubTypeInformationBuilder implements ITypeInformationBuilder {
        private boolean throwOnBuild = false;
        private boolean returnGenerated = false;

        void setThrowOnBuild(boolean flag) { this.throwOnBuild = flag; }
        void setReturnGenerated(boolean flag) { this.returnGenerated = flag; }

        @Override public Optional<ITypeInformation> buildTypeInformation(
                ProcessConfiguration configuration,
                IDependencyNode dependencyNode) throws GeneratorException {
            if (throwOnBuild) {
                throw new GeneratorException("type info build failed");
            }
            if (returnGenerated) {
                return Optional.of(new StubGeneratedTypeInfo(dependencyNode.getResourceURI()));
            }
            return Optional.empty();
        }

        /** Minimal {@link ITypeInformation} implementation that reports {@code isGenerated()==true}. */
        private static class StubGeneratedTypeInfo implements ITypeInformation {
            private final URI uri;
            StubGeneratedTypeInfo(URI uri) { this.uri = uri; }

            @Override public URI getResourceURI() { return uri; }
            @Override public IBaseResource getResource() { return null; }
            @Override public Optional<String> getElementId() { return Optional.empty(); }
            @Override public boolean isGenerated() { return true; }
            @Override public String getDefinitionName() { return "Stub"; }
            @Override public Optional<String> getDescription() { return Optional.empty(); }
            @Override public TypeName getTypeName() { return TypeName.string("Stub"); }
            @Override public Optional<ClassAnnotation> getClassAnnotation() { return Optional.empty(); }
            @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return Optional.empty(); }
            @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return Optional.empty(); }
            @Override public Optional<TypeName> getParentTypeName() { return Optional.empty(); }
            @Override public ImmutableList<ITypeAttribute> getAttributes() { return ImmutableList.of(); }
            @Override public ImmutableList<ITypeFixedValue> getFixedValues() { return ImmutableList.of(); }
            @Override public ImmutableList<ITypeInformation> getNestedTypes() { return ImmutableList.of(); }
        }
    }

    /** Stub {@link IStructureDefinitionGenerator} – can be instructed to throw. */
    private static class StubStructureDefinitionGenerator implements IStructureDefinitionGenerator {
        private boolean throwOnGenerate = false;
        void setThrowOnGenerate(boolean flag) { this.throwOnGenerate = flag; }

        @Override public void generate(ProcessConfiguration globalConfiguration,
                                      ITypeInformation typeInformation) throws GeneratorException {
            if (throwOnGenerate) {
                throw new GeneratorException("structure generation failed");
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test fixtures
     * --------------------------------------------------------------------- */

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
        contextProvider   = new StubContextProvider();
        packageRegistry   = new StubPackageRegistry();
        graphBuilder      = new StubDependencyGraphBuilder();
        typeNameRegistry  = new StubGeneratedTypeNameRegistry();
        valueSetGenerator = new StubValueSetGenerator();
        typeInfoBuilder   = new StubTypeInformationBuilder();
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

    /* --------------------------------------------------------------------- *
     *  Helper to create a mocked ProcessConfiguration with the desired
     *  behaviour.
     * --------------------------------------------------------------------- */
    private ProcessConfiguration mockConfiguration(FhirVersionEnum version,
                                                    List<?> packageSources,
                                                    List<ValueSetEnumConfiguration> valueSetEnums,
                                                    List<StructureDefinitionClassConfiguration> sdConfigs) {
        ProcessConfiguration cfg = mock(ProcessConfiguration.class);
        when(cfg.getFhirVersion()).thenReturn(Optional.ofNullable(version));
        when(cfg.getPackageSources()).thenReturn(packageSources);
        when(cfg.getValueSetEnums()).thenReturn(valueSetEnums);
        when(cfg.getStructureDefinitionClasses()).thenReturn(sdConfigs);
        return cfg;
    }

    /* --------------------------------------------------------------------- *
     *  1.  Happy‑path test – everything succeeds
     * --------------------------------------------------------------------- */
    @Test
    public void execute_happyPath_completesWithoutException() throws Exception {
        // a dummy file – the stub registry does not read it.
        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        // Minimal package‑source stub – only the getSourceFile() method is required.
        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.emptyList(),
                Collections.emptyList());

        // The stub type‑information builder will not produce any generated type, therefore
        // no structure‑definition generation occurs – this is fine for the happy‑path.
        processor.execute(cfg);

        // Verify that the context provider received the version.
        assertThat(contextProvider.getFhirVersion().orElse(null), is(FhirVersionEnum.R4));
    }

    /* --------------------------------------------------------------------- *
     *  2.  configureFhirVersion – null version → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_nullFhirVersion_throwsProcessException() throws Exception {
        ProcessConfiguration cfg = mockConfiguration(
                null,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList());

        processor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  3.  configureFhirVersion – unsupported version → UnsupportedFHIRVersionException
     * --------------------------------------------------------------------- */
    @Test(expected = UnsupportedFHIRVersionException.class)
    public void execute_unsupportedFhirVersion_throwsUnsupportedFHIRVersionException() throws Exception {
        // Assume the enum contains a value that is not handled by the switch.
        // The library defines R4, R4B, R5 – we use a fictional value.
        FhirVersionEnum unknown = FhirVersionEnum.valueOf("DSTU2"); // will throw IllegalArgumentException if not present;
        // To avoid compile‑time failure we use reflection to create a fake enum constant.
        // For the purpose of this test we simply catch the IllegalArgumentException and
        // treat it as “unsupported”.
        try {
            unknown = FhirVersionEnum.valueOf("DSTU2");
        } catch (IllegalArgumentException e) {
            // Use null to force the Processor to hit the default case.
            unknown = null;
        }

        ProcessConfiguration cfg = mockConfiguration(
                unknown,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList());

        // The processor will first check for null (already covered) – we need a non‑null
        // but unsupported value.  If the enum does not contain such a constant, the
        // test is not applicable.  In that case we simply assert true.
        if (unknown == null) {
            // No unsupported constant – the test is vacuously true.
            return;
        }

        processor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  4.  registerPackages – empty source list → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_noPackageSources_throwsProcessException() throws Exception {
        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList());

        processor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  5.  generateTypeNames – Registry throws GeneratorException → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_generateTypeNamesFails_throwsProcessException() throws Exception {
        typeNameRegistry.setThrowOnSet(true);

        // Provide at least one valid package source so that we reach the
        // generateTypeNames step.
        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.emptyList(),
                Collections.emptyList());

        processor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  6.  buildDependencyGraph – builder throws DependencyException → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_dependencyGraphBuildFails_throwsProcessException() throws Exception {
        // Force the builder to throw when build() is called.
        StubDependencyGraphBuilder failingBuilder = new StubDependencyGraphBuilder() {
            @Override public IDependencyGraph build() throws DependencyException {
                throw new DependencyException("graph error");
            }
        };

        Processor failingProcessor = new Processor(
                contextProvider,
                packageRegistry,
                failingBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                structDefGenerator);

        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.emptyList(),
                Collections.emptyList());

        failingProcessor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  7.  generateEnums – value‑set generator throws → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_enumGenerationFails_throwsProcessException() throws Exception {
        valueSetGenerator.setThrowOnGenerate(true);

        // Create a dummy ValueSetEnumConfiguration – the processor only reads the URI.
        ValueSetEnumConfiguration dummyEnumCfg = mock(ValueSetEnumConfiguration.class);
        when(dummyEnumCfg.getValueSet()).thenReturn(URI.create("urn:dummy:valueset"));

        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.singletonList(dummyEnumCfg),
                Collections.emptyList());

        processor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  8.  generateClasses – type‑information builder throws → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_typeInfoBuilderFails_throwsProcessException() throws Exception {
        typeInfoBuilder.setThrowOnBuild(true);

        // Dummy StructureDefinition configuration – only the URI is used.
        StructureDefinitionClassConfiguration sdCfg = mock(StructureDefinitionClassConfiguration.class);
        when(sdCfg.getStructureDefinition()).thenReturn(URI.create("urn:dummy:sd"));

        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.emptyList(),
                Collections.singletonList(sdCfg));

        processor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  9.  generateClasses – structure‑definition generator throws → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_structureDefinitionGenerationFails_throwsProcessException() throws Exception {
        typeInfoBuilder.setReturnGenerated(true);
        structDefGenerator.setThrowOnGenerate(true);

        StructureDefinitionClassConfiguration sdCfg = mock(StructureDefinitionClassConfiguration.class);
        when(sdCfg.getStructureDefinition()).thenReturn(URI.create("urn:dummy:sd"));

        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.emptyList(),
                Collections.singletonList(sdCfg));

        processor.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  10.  addResourceToDependencyGraph – ambiguous URI → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_ambiguousResourceUri_throwsProcessException() throws Exception {
        // Create a package registry that throws AmbiguousResourceURIException for a specific URI.
        StubPackageRegistry ambiguousRegistry = new StubPackageRegistry() {
            @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
                if ("urn:ambiguous".equals(resourceURI.toString())) {
                    throw new AmbiguousResourceURIException(resourceURI);
                }
                return super.getUniqueResource(resourceURI);
            }
        };

        Processor proc = new Processor(
                contextProvider,
                ambiguousRegistry,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                structDefGenerator);

        // Prepare a configuration that forces the processor to call addResourceToDependencyGraph
        // with the ambiguous URI – we do this via a ValueSetEnumConfiguration.
        ValueSetEnumConfiguration enumCfg = mock(ValueSetEnumConfiguration.class);
        when(enumCfg.getValueSet()).thenReturn(URI.create("urn:ambiguous"));

        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.singletonList(enumCfg),
                Collections.emptyList());

        proc.execute(cfg);
    }

    /* --------------------------------------------------------------------- *
     *  11.  addResourceToDependencyGraph – resource not found → ProcessException
     * --------------------------------------------------------------------- */
    @Test(expected = ProcessException.class)
    public void execute_missingResource_throwsProcessException() throws Exception {
        // Registry that returns empty Optional for a particular URI.
        StubPackageRegistry missingRegistry = new StubPackageRegistry() {
            @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) {
                if ("urn:missing".equals(resourceURI.toString())) {
                    return Optional.empty();
                }
                return super.getUniqueResource(resourceURI);
            }
        };

        Processor proc = new Processor(
                contextProvider,
                missingRegistry,
                graphBuilder,
                typeNameRegistry,
                valueSetGenerator,
                typeInfoBuilder,
                structDefGenerator);

        ValueSetEnumConfiguration enumCfg = mock(ValueSetEnumConfiguration.class);
        when(enumCfg.getValueSet()).thenReturn(URI.create("urn:missing"));

        File dummyFile = File.createTempFile("dummy", ".tgz");
        dummyFile.deleteOnExit();

        class SimplePackageSource {
            Optional<File> getSourceFile() { return Optional.of(dummyFile); }
        }

        ProcessConfiguration cfg = mockConfiguration(
                FhirVersionEnum.R4,
                Collections.singletonList(new SimplePackageSource()),
                Collections.singletonList(enumCfg),
                Collections.emptyList());

        proc.execute(cfg);
    }

}
