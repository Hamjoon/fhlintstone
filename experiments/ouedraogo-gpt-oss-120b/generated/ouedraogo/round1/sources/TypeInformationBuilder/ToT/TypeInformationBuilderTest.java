package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.MappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.utilities.StringUtilities;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 test suite for {@link TypeInformationBuilder}.
 *
 * <p>The test uses lightweight stub implementations for all the external
 * interfaces – no mocking frameworks are used as required by the task.</p>
 */
public class TypeInformationBuilderTest {

    /* --------------------------------------------------------------------- *
     *  Helper stub implementations                                           *
     * --------------------------------------------------------------------- */

    /** Minimal {@link IPackageRegistry} that can return a pre‑configured resource. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();

        void addResource(URI uri, IBaseResource resource) {
            resources.put(uri, resource);
        }

        @Override public void clear() { resources.clear(); }
        @Override public IFhirPackage register(java.io.File packageFile) { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            IBaseResource r = resources.get(resourceURI);
            return Optional.ofNullable(r);
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            // ignore resourceType – our test data is already unique
            return getUniqueResource(resourceURI);
        }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { throw new UnsupportedOperationException(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link IAccessorProvider}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<IBaseResource, IStructureDefinitionAccessor> map = new HashMap<>();

        void register(IBaseResource resource, IStructureDefinitionAccessor accessor) {
            map.put(resource, accessor);
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            return map.get(resource);
        }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link IStructureDefinitionIntrospector}. */
    private static class StubStructureDefinitionIntrospector implements IStructureDefinitionIntrospector {
        private ExtensionType extensionType = ExtensionType.NONE;
        private ClassAnnotation classAnnotation = ClassAnnotation.DATATYPE;
        private boolean throwOnGetExtension = false;

        void setExtensionType(ExtensionType type) { this.extensionType = type; }
        void setThrowOnGetExtension(boolean flag) { this.throwOnGetExtension = flag; }
        void setClassAnnotation(ClassAnnotation ann) { this.classAnnotation = ann; }

        @Override
        public ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException {
            if (throwOnGetExtension) {
                throw new GeneratorException("forced");
            }
            return extensionType;
        }

        @Override public Optional<ClassAnnotation> getClassAnnotationForFrameworkType(TypeName frameworkType) {
            return Optional.of(classAnnotation);
        }

        @Override public Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition) {
            return Optional.of(classAnnotation);
        }

        @Override public boolean isDerivedFromPrimitiveType(IElementDefinitionAccessor elementDefinition) { return false; }
    }

    /** Minimal {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<String, TypeName> primitiveMap = new HashMap<>();
        private final Map<URI, TypeName> frameworkMap = new HashMap<>();

        StubFrameworkTypeLocator() {
            // primitive mapping for test purposes
            primitiveMap.put("string", ClassName.bestGuess("java.lang.String"));
            primitiveMap.put("boolean", ClassName.bestGuess("java.lang.Boolean"));
        }

        void registerFrameworkType(URI uri, TypeName type) {
            frameworkMap.put(uri, type);
        }

        @Override public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.ofNullable(frameworkMap.get(resourceURI));
        }

        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException {
            return determineModelTypes(element, u -> Optional.empty());
        }

        @Override
        public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element,
                Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException {
            // Very simple logic: read the first type code, map it to a primitive if known,
            // otherwise return a generic placeholder.
            List<IElementTypeRefComponentAccessor> types = element.getType();
            if (types.isEmpty()) {
                return ImmutableSet.of();
            }
            String code = types.get(0).getCode().orElse("");
            TypeName tn = primitiveMap.getOrDefault(code, ClassName.bestGuess("org.hl7.fhir.generic.GenericType"));
            MappedType mt = new MappedType();
            // use reflection to set the private field – the test only needs getType()
            try {
                java.lang.reflect.Field f = MappedType.class.getDeclaredField("type");
                f.setAccessible(true);
                f.set(mt, Optional.of(tn));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return ImmutableSet.of(mt);
        }

        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return ClassName.bestGuess("java.lang.String"); }
        @Override public TypeName getConfigurationType() { return ClassName.bestGuess("Config"); }
        @Override public TypeName getBackboneElementType() { return ClassName.bestGuess("BackboneElement"); }
        @Override public TypeName getExtensionType() { return ClassName.bestGuess("Extension"); }
        @Override public TypeName getBaseType() { return ClassName.bestGuess("Base"); }
        @Override public TypeName getGenericType() { return ClassName.bestGuess("Generic"); }
        @Override public TypeName getCodingType() { return ClassName.bestGuess("Coding"); }
        @Override public TypeName getPropertyType() { return ClassName.bestGuess("Property"); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return new URI("http://hl7.org/fhir/StructureDefinition/" + reference);
        }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
            return new URI("http://hl7.org/fhir/ValueSet/" + reference);
        }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Minimal {@link IGeneratedTypeNameRegistry}. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private final Map<URI, ClassName> classMap = new HashMap<>();
        private final Map<String, ClassName> nestedMap = new HashMap<>();

        void registerClassName(URI uri, ClassName name) { classMap.put(uri, name); }
        void registerNestedName(URI parent, String elementId, ClassName name) { nestedMap.put(parent.toString() + "#" + elementId, name); }

        @Override public void setConfiguration(ProcessConfiguration configuration) {}
        @Override public Optional<ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) {
            return Optional.ofNullable(classMap.get(structureDefinitionURI));
        }
        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) {
            return Optional.ofNullable(nestedMap.get(parentURI.toString() + "#" + elementId));
        }
    }

    /** Minimal {@link IDependencyNode}. */
    private static class StubDependencyNode implements IDependencyNode {
        private final URI uri;
        private final Optional<IBaseResource> resource;
        private final Optional<FhirResourceType> resourceType;
        private final Optional<TypeName> frameworkType;

        StubDependencyNode(URI uri, Optional<IBaseResource> resource,
                Optional<FhirResourceType> resourceType, Optional<TypeName> frameworkType) {
            this.uri = uri;
            this.resource = resource;
            this.resourceType = resourceType;
            this.frameworkType = frameworkType;
        }

        @Override public URI getResourceURI() { return uri; }
        @Override public Optional<IBaseResource> getResource() { return resource; }
        @Override public Optional<FhirResourceType> getResourceType() { return resourceType; }
        @Override public Optional<TypeName> getFrameworkType() { return frameworkType; }
    }

    /** Minimal {@link IStructureDefinitionAccessor}. */
    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        private final String name;
        private final String url;
        private final String description;
        private final String baseDefinition;
        private final Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot;

        StubStructureDefinitionAccessor(String name, String url, String description,
                                       String baseDefinition,
                                       Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot) {
            this.name = name;
            this.url = url;
            this.description = description;
            this.baseDefinition = baseDefinition;
            this.snapshot = snapshot;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.ofNullable(description); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.ofNullable(baseDefinition); }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return snapshot; }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }

        // IMetadataResourceAccessor methods
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public ImmutableList<String> getContact() { return ImmutableList.of(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getAllExtensions() { return ImmutableList.of(); }
    }

    /** Minimal snapshot component – only needed to signal that a snapshot exists. */
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        @Override public ImmutableList<IElementDefinitionAccessor> getElement() { return ImmutableList.of(); }
    }

    /** Minimal {@link IElementDefinitionAccessor}. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final String id;
        private final String path;
        private final Integer min;
        private final String max;
        private final String definition;
        private final String shortDef;
        private final List<IElementTypeRefComponentAccessor> types;
        private final Optional<IPrimitiveTypeAccessor> fixed;
        private final Optional<IPrimitiveTypeAccessor> pattern;
        private final Optional<IElementDefinitionBindingComponentAccessor> binding;

        StubElementDefinitionAccessor(String id, String path, Integer min, String max,
                                     String definition, String shortDef,
                                     List<IElementTypeRefComponentAccessor> types,
                                     Optional<IPrimitiveTypeAccessor> fixed,
                                     Optional<IPrimitiveTypeAccessor> pattern,
                                     Optional<IElementDefinitionBindingComponentAccessor> binding) {
            this.id = id;
            this.path = path;
            this.min = min;
            this.max = max;
            this.definition = definition;
            this.shortDef = shortDef;
            this.types = types;
            this.fixed = fixed;
            this.pattern = pattern;
            this.binding = binding;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getPath() { return Optional.ofNullable(path); }
        @Override public Optional<Integer> getMin() { return Optional.ofNullable(min); }
        @Override public Optional<String> getMax() { return Optional.ofNullable(max); }
        @Override public Optional<String> getDefinition() { return Optional.ofNullable(definition); }
        @Override public Optional<String> getShort() { return Optional.ofNullable(shortDef); }
        @Override public Optional<ITypeAccessor> getFixed() { return fixed.map(i -> i); }
        @Override public Optional<ITypeAccessor> getPattern() { return pattern.map(i -> i); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return binding; }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.copyOf(types); }

        // IBackboneTypeAccessor & IMetadataResourceAccessor methods – not needed for tests
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public ImmutableList<String> getContact() { return ImmutableList.of(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
    }

    /** Minimal type reference component – only code is needed. */
    private static class StubElementTypeRefComponentAccessor implements IElementTypeRefComponentAccessor {
        private final String code;
        private final List<String> profiles; // simplified to list of strings

        StubElementTypeRefComponentAccessor(String code, List<String> profiles) {
            this.code = code;
            this.profiles = profiles;
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public ImmutableList<String> getProfile() {
            // The real API returns ImmutableList<Canonical>, we simplify to strings.
            return ImmutableList.copyOf(profiles);
        }
        @Override public Optional<String> getTargetProfile() { return Optional.empty(); }
        @Override public Optional<String> getAggregation() { return Optional.empty(); }
        @Override public Optional<String> getVersioning() { return Optional.empty(); }
    }

    /** Minimal {@link IPrimitiveTypeAccessor}. */
    private static class StubPrimitiveTypeAccessor implements IPrimitiveTypeAccessor {
        private final String stringValue;
        private final PrimitiveDatatype datatype;

        StubPrimitiveTypeAccessor(String value, PrimitiveDatatype datatype) {
            this.stringValue = value;
            this.datatype = datatype;
        }

        @Override public boolean isType(PrimitiveDatatype type) { return datatype == type; }
        @Override public Optional<StringifiedValue> getStringifiedValue() {
            return Optional.of(new StringifiedValue(stringValue));
        }

        // IAccessor methods – not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Minimal {@link IElementTreeNode}. */
    private static class StubElementTreeNode implements IElementTreeNode {
        private final String id;
        private final String localName;
        private final ElementBaseRelationship relationship;
        private final IElementDefinitionAccessor snapshotElement;
        private final List<IElementTreeNode> children = new ArrayList<>();
        private final List<IElementTreeNode> slices = new ArrayList<>();
        private final IElementTree tree;
        private final Optional<String> sliceName;

        StubElementTreeNode(String id, String localName,
                            ElementBaseRelationship relationship,
                            IElementDefinitionAccessor snapshotElement,
                            IElementTree tree,
                            Optional<String> sliceName) {
            this.id = id;
            this.localName = localName;
            this.relationship = relationship;
            this.snapshotElement = snapshotElement;
            this.tree = tree;
            this.sliceName = sliceName;
        }

        void addChild(IElementTreeNode child) { children.add(child); }
        void addSlice(IElementTreeNode slice) { slices.add(slice); }

        @Override public IElementTree getTree() { return tree; }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return sliceName; }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return snapshotElement; }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return relationship; }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.empty(); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() { return ImmutableList.copyOf(children); }
        @Override public Optional<IElementTreeNode> getChild(String name) {
            return children.stream().filter(c -> c.getLocalName().equals(name)).findFirst();
        }
        @Override public boolean hasSlices() { return !slices.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return ImmutableList.copyOf(slices); }
        @Override public Optional<IElementTreeNode> getSlice(String name) {
            return slices.stream().filter(s -> s.getSliceName().orElse("").equals(name)).findFirst();
        }
    }

    /** Minimal {@link IElementTree}. */
    private static class StubElementTree implements IElementTree {
        private final IStructureDefinitionAccessor sdAccessor;
        private final StubElementTreeNode root;

        StubElementTree(IStructureDefinitionAccessor sdAccessor, StubElementTreeNode root) {
            this.sdAccessor = sdAccessor;
            this.root = root;
        }

        @Override public IStructureDefinitionAccessor getStructureDefinition() { return sdAccessor; }
        @Override public Optional<IStructureDefinitionAccessor> getBaseStructureDefinition() { return Optional.empty(); }
        @Override public StubElementTreeNode getRootNode() { return root; }
        @Override public IElementTreeNode getNode(IElementDefinitionAccessor element) { throw new IllegalArgumentException(); }
        @Override public Optional<IElementTreeNode> getNode(String id) {
            // simple recursive search
            return find(root, id);
        }
        private Optional<IElementTreeNode> find(StubElementTreeNode node, String id) {
            if (node.getId().equals(id)) {
                return Optional.of(node);
            }
            for (IElementTreeNode child : node.getChildren()) {
                Optional<IElementTreeNode> r = find((StubElementTreeNode) child, id);
                if (r.isPresent()) return r;
            }
            return Optional.empty();
        }

        @Override public Iterator<IElementTreeNode> iterator() {
            List<IElementTreeNode> all = new ArrayList<>();
            collect(root, all);
            return all.iterator();
        }
        private void collect(StubElementTreeNode node, List<IElementTreeNode> list) {
            list.add(node);
            for (IElementTreeNode child : node.getChildren()) {
                collect((StubElementTreeNode) child, list);
            }
        }
    }

    /** Minimal {@link IElementTreeBuilder}. */
    private static class StubElementTreeBuilder implements IElementTreeBuilder {
        private final IElementTree treeToReturn;

        StubElementTreeBuilder(IElementTree tree) {
            this.treeToReturn = tree;
        }

        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition) {
            return treeToReturn;
        }

        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition,
                                                       IStructureDefinitionAccessor baseStructure) {
            return treeToReturn;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test fixtures                                                       *
     * --------------------------------------------------------------------- */

    private TypeInformationBuilder createBuilder(StubPackageRegistry pkg,
                                                  StubAccessorProvider accProv,
                                                  StubFrameworkTypeLocator ftLocator,
                                                  StubGeneratedTypeNameRegistry nameReg,
                                                  StubStructureDefinitionIntrospector introspector,
                                                  StubElementTreeBuilder treeBuilder) {
        return new TypeInformationBuilder(pkg, accProv, ftLocator, nameReg, introspector, treeBuilder);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for resolveResource                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void resolveResource_returnsDirectResource_whenPresent() throws Exception {
        URI uri = new URI("urn:test:sd");
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        StubDependencyNode node = new StubDependencyNode(uri, Optional.of(resource), Optional.empty(), Optional.empty());

        StubPackageRegistry pkg = new StubPackageRegistry(); // not used
        StubAccessorProvider ap = new StubAccessorProvider();

        TypeInformationBuilder builder = createBuilder(pkg, ap, new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        Optional<IBaseResource> result = builder.resolveResource(node);
        assertTrue(result.isPresent());
        assertSame(resource, result.get());
    }

    @Test
    public void resolveResource_looksUpInPackageRegistry_whenMissing() throws Exception {
        URI uri = new URI("urn:test:sd2");
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        StubDependencyNode node = new StubDependencyNode(uri, Optional.empty(), Optional.empty(), Optional.empty());

        StubPackageRegistry pkg = new StubPackageRegistry();
        pkg.addResource(uri, resource);
        StubAccessorProvider ap = new StubAccessorProvider();

        TypeInformationBuilder builder = createBuilder(pkg, ap, new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        Optional<IBaseResource> result = builder.resolveResource(node);
        assertTrue(result.isPresent());
        assertSame(resource, result.get());
    }

    @Test
    public void resolveResource_returnsEmpty_whenUnresolvable() throws Exception {
        URI uri = new URI("urn:unknown");
        StubDependencyNode node = new StubDependencyNode(uri, Optional.empty(), Optional.empty(), Optional.empty());

        StubPackageRegistry pkg = new StubPackageRegistry(); // no entry
        StubAccessorProvider ap = new StubAccessorProvider();

        TypeInformationBuilder builder = createBuilder(pkg, ap, new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        Optional<IBaseResource> result = builder.resolveResource(node);
        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for determineExtensionType                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void determineExtensionType_returnsActualType() {
        StubStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector();
        introspector.setExtensionType(ExtensionType.SIMPLE);
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor("MyExt", "http://example.org", null, null, Optional.of(new StubSnapshot()));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                introspector,
                new StubElementTreeBuilder(null));

        ExtensionType result = builder.determineExtensionType(accessor);
        assertEquals(ExtensionType.SIMPLE, result);
    }

    @Test
    public void determineExtensionType_returnsNoneWhenIntrospectorFails() {
        StubStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector();
        introspector.setThrowOnGetExtension(true);
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor("MyExt", "http://example.org", null, null, Optional.of(new StubSnapshot()));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                introspector,
                new StubElementTreeBuilder(null));

        ExtensionType result = builder.determineExtensionType(accessor);
        assertEquals(ExtensionType.NONE, result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for mapMinCardinality / mapMaxCardinality                     *
     * --------------------------------------------------------------------- */

    @Test
    public void mapMinCardinality_returnsValue_whenPresent() throws Exception {
        StubElementDefinitionAccessor el = new StubElementDefinitionAccessor(
                "id", "path", 2, "1", null, null,
                Collections.emptyList(), Optional.empty(), Optional.empty(), Optional.empty());

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        int min = builder.mapMinCardinality(el);
        assertEquals(2, min);
    }

    @Test(expected = GeneratorException.class)
    public void mapMinCardinality_throwsWhenMissing() throws Exception {
        StubElementDefinitionAccessor el = new StubElementDefinitionAccessor(
                "id", "path", null, "1", null, null,
                Collections.emptyList(), Optional.empty(), Optional.empty(), Optional.empty());

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        builder.mapMinCardinality(el);
    }

    @Test
    public void mapMaxCardinality_parsesStarAsUnlimited() throws Exception {
        StubElementDefinitionAccessor el = new StubElementDefinitionAccessor(
                "id", "path", 0, "*", null, null,
                Collections.emptyList(), Optional.empty(), Optional.empty(), Optional.empty());

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        int max = builder.mapMaxCardinality(el);
        assertEquals(Child.MAX_UNLIMITED, max);
    }

    @Test
    public void mapMaxCardinality_parsesNumeric() throws Exception {
        StubElementDefinitionAccessor el = new StubElementDefinitionAccessor(
                "id", "path", 0, "5", null, null,
                Collections.emptyList(), Optional.empty(), Optional.empty(), Optional.empty());

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        int max = builder.mapMaxCardinality(el);
        assertEquals(5, max);
    }

    @Test(expected = GeneratorException.class)
    public void mapMaxCardinality_throwsWhenInvalid() throws Exception {
        StubElementDefinitionAccessor el = new StubElementDefinitionAccessor(
                "id", "path", 0, "invalid", null, null,
                Collections.emptyList(), Optional.empty(), Optional.empty(), Optional.empty());

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        builder.mapMaxCardinality(el);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for mapFhirNameToAttributeName                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void mapFhirNameToAttributeName_convertsHyphensAndHandlesKeywords() throws Exception {
        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        String result = builder.mapFhirNameToAttributeName("some-thing");
        assertEquals("someThing", result);

        // keyword handling – "class" becomes "_class"
        String kw = builder.mapFhirNameToAttributeName("class");
        assertEquals("_class", kw);
    }

    @Test(expected = GeneratorException.class)
    public void mapFhirNameToAttributeName_throwsWhenResultNotIdentifier() throws Exception {
        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        // "123invalid" will become "123invalid" which is not a Java identifier
        builder.mapFhirNameToAttributeName("123invalid");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for prepareTopLevelClassInformation and parent type handling   *
     * --------------------------------------------------------------------- */

    @Test
    public void prepareTopLevelClassInformation_buildsTypeInfo() throws Exception {
        // set up a StructureDefinition with a baseDefinition that maps to a framework type
        URI sdUri = new URI("http://example.org/StructureDefinition/MyType");
        URI baseUri = new URI("http://hl7.org/fhir/StructureDefinition/BackboneElement");
        ClassName expectedClassName = ClassName.bestGuess("com.example.MyType");
        ClassName expectedParent = ClassName.bestGuess("BackboneElement");

        StubFrameworkTypeLocator ftLocator = new StubFrameworkTypeLocator();
        ftLocator.registerFrameworkType(baseUri, expectedParent);

        StubGeneratedTypeNameRegistry nameReg = new StubGeneratedTypeNameRegistry();
        nameReg.registerClassName(sdUri, expectedClassName);

        StubStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector();

        // accessor with baseDefinition set and a non‑empty snapshot
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "MyType", sdUri.toString(), "desc", baseUri.toString(), Optional.of(new StubSnapshot()));

        // dummy configuration (we never look inside it)
        StructureDefinitionClassConfiguration classConf = new StructureDefinitionClassConfiguration();

        // ProcessConfiguration stub – we only need getStructureDefinition()
        ProcessConfiguration procConfig = new ProcessConfiguration() {
            @Override public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI) {
                return Optional.of(classConf);
            }
        };

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                ftLocator,
                nameReg,
                introspector,
                new StubElementTreeBuilder(null));

        // Use reflection to call the private method (allowed for testing)
        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "prepareTopLevelClassInformation",
                StructureDefinitionClassConfiguration.class,
                IBaseResource.class,
                URI.class,
                IStructureDefinitionAccessor.class,
                TypeName.class);
        m.setAccessible(true);
        TypeInformation ti = (TypeInformation) m.invoke(builder, classConf, Mockito.mock(IBaseResource.class),
                sdUri, accessor, ftLocator.getBackboneElementType());

        assertEquals(expectedClassName, ti.getTypeName());
        assertEquals(expectedParent, ti.getParentTypeName().orElseThrow());
        assertTrue(ti.isGenerated());
        assertEquals("MyType", ti.getDefinitionName());
        assertEquals("desc", ti.getDescription().orElse(null));
    }

    @Test(expected = GeneratorException.class)
    public void prepareTopLevelClassInformation_throwsWhenSnapshotMissing() throws Exception {
        URI sdUri = new URI("http://example.org/StructureDefinition/NoSnapshot");
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "NoSnap", sdUri.toString(), null, null, Optional.empty());

        StructureDefinitionClassConfiguration classConf = new StructureDefinitionClassConfiguration();

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "prepareTopLevelClassInformation",
                StructureDefinitionClassConfiguration.class,
                IBaseResource.class,
                URI.class,
                IStructureDefinitionAccessor.class,
                TypeName.class);
        m.setAccessible(true);
        // this should trigger the ensureSnapshotExists call and throw
        m.invoke(builder, classConf, Mockito.mock(IBaseResource.class), sdUri, accessor,
                ClassName.bestGuess("DummyParent"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for determineParentTypeName                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void determineParentTypeName_returnsFrameworkWhenConfigured() throws Exception {
        URI baseUri = new URI("http://hl7.org/fhir/StructureDefinition/BackboneElement");
        ClassName backbone = ClassName.bestGuess("BackboneElement");
        StubFrameworkTypeLocator ftLocator = new StubFrameworkTypeLocator();
        ftLocator.registerFrameworkType(baseUri, backbone);

        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "Child", "http://example.org/Child", null, baseUri.toString(), Optional.of(new StubSnapshot()));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                ftLocator,
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "determineParentTypeName", IStructureDefinitionAccessor.class);
        m.setAccessible(true);
        TypeName result = (TypeName) m.invoke(builder, accessor);
        assertEquals(backbone, result);
    }

    @Test(expected = GeneratorException.class)
    public void determineParentTypeName_throwsWhenBaseDefinitionMissing() throws Exception {
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "Orphan", "http://example.org/Orphan", null, null, Optional.of(new StubSnapshot()));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "determineParentTypeName", IStructureDefinitionAccessor.class);
        m.setAccessible(true);
        m.invoke(builder, accessor);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for buildTopLevelFrameworkType                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void buildTopLevelFrameworkType_producesNonGeneratedInfo() throws Exception {
        URI uri = new URI("http://example.org/Framework");
        ClassName frameworkType = ClassName.bestGuess("org.hl7.fhir.r4.model.Patient");
        StubStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector();
        introspector.setClassAnnotation(ClassAnnotation.RESOURCE);

        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "Patient", uri.toString(), "FHIR Patient", null, Optional.of(new StubSnapshot()));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                introspector,
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "buildTopLevelFrameworkType",
                IBaseResource.class, URI.class, IStructureDefinitionAccessor.class, TypeName.class);
        m.setAccessible(true);
        TypeInformation ti = (TypeInformation) m.invoke(builder, Mockito.mock(IBaseResource.class), uri, accessor, frameworkType);

        assertEquals(frameworkType, ti.getTypeName());
        assertFalse(ti.isGenerated());
        assertEquals("Patient", ti.getDefinitionName());
        assertEquals(ClassAnnotation.RESOURCE, ti.getClassAnnotation().orElse(null));
    }

    @Test(expected = GeneratorException.class)
    public void buildTopLevelFrameworkType_throwsWhenSnapshotMissing() throws Exception {
        URI uri = new URI("http://example.org/FrameworkNoSnap");
        ClassName frameworkType = ClassName.bestGuess("org.hl7.fhir.r4.model.Patient");
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "Patient", uri.toString(), "desc", null, Optional.empty());

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "buildTopLevelFrameworkType",
                IBaseResource.class, URI.class, IStructureDefinitionAccessor.class, TypeName.class);
        m.setAccessible(true);
        m.invoke(builder, Mockito.mock(IBaseResource.class), uri, accessor, frameworkType);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for buildTopLevelSimpleExtension                               *
     * --------------------------------------------------------------------- */

    @Test
    public void buildTopLevelSimpleExtension_createsCorrectInfo() throws Exception {
        URI uri = new URI("http://example.org/SimpleExt");
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "SimpleExt", uri.toString(), "A simple extension", null, Optional.of(new StubSnapshot()));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "buildTopLevelSimpleExtension",
                IBaseResource.class, URI.class, IStructureDefinitionAccessor.class);
        m.setAccessible(true);
        TypeInformation ti = (TypeInformation) m.invoke(builder, Mockito.mock(IBaseResource.class), uri, accessor);

        assertEquals(ClassName.bestGuess("Extension"), ti.getTypeName());
        assertFalse(ti.isGenerated());
        assertEquals("SimpleExt", ti.getDefinitionName());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for generateFixedValues (simple primitive fixed value)         *
     * --------------------------------------------------------------------- */

    @Test
    public void generateFixedValues_collectsPrimitiveFixedValue() throws Exception {
        // Build a tiny element tree: root -> child with fixed string value "fixedVal"
        URI sdUri = new URI("http://example.org/SD");
        StubStructureDefinitionAccessor sdAccessor = new StubStructureDefinitionAccessor(
                "Root", sdUri.toString(), null, null, Optional.of(new StubSnapshot()));

        // primitive fixed accessor
        StubPrimitiveTypeAccessor fixedAccessor = new StubPrimitiveTypeAccessor("fixedVal", PrimitiveDatatype.STRING);
        StubElementDefinitionAccessor childElement = new StubElementDefinitionAccessor(
                "Root.child", "Root.child", 1, "1", null, null,
                List.of(new StubElementTypeRefComponentAccessor("string", Collections.emptyList())),
                Optional.of(fixedAccessor), Optional.empty(), Optional.empty());

        // create nodes
        StubElementTreeNode rootNode = new StubElementTreeNode(
                "Root", "Root", ElementBaseRelationship.ADDED,
                new StubElementDefinitionAccessor("Root", "Root", 0, "*", null, null,
                        Collections.emptyList(), Optional.empty(), Optional.empty(), Optional.empty()),
                null, Optional.empty());
        StubElementTreeNode childNode = new StubElementTreeNode(
                "Root.child", "child", ElementBaseRelationship.ADDED,
                childElement, null, Optional.empty());
        rootNode.addChild(childNode);

        StubElementTree tree = new StubElementTree(sdAccessor, rootNode);
        // Builder that returns our tree
        StubElementTreeBuilder treeBuilder = new StubElementTreeBuilder(tree);
        // Registry must be able to resolve the top‑level class name (even if not used)
        StubGeneratedTypeNameRegistry nameReg = new StubGeneratedTypeNameRegistry();
        nameReg.registerClassName(sdUri, ClassName.bestGuess("RootClass"));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                nameReg,
                new StubStructureDefinitionIntrospector(),
                treeBuilder);

        // Create a top‑level TypeInformation manually (using its builder)
        TypeInformation top = TypeInformation.builder()
                .withResourceURI(sdUri)
                .withResource(Mockito.mock(IBaseResource.class))
                .withDefinitionName("Root")
                .withGenerated(true)
                .withTypeName(ClassName.bestGuess("RootClass"))
                .build();

        // Invoke generateFixedValues (private) via reflection
        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "generateFixedValues", ITypeInformation.class, IElementTree.class);
        m.setAccessible(true);
        m.invoke(builder, top, tree);

        // Verify that a fixed value was added
        assertEquals(1, top.getFixedValues().size());
        ITypeFixedValue fv = top.getFixedValues().get(0);
        assertEquals("Root.child", fv.getElementId());
        assertEquals("fixedVal", fv.getValue().orElseThrow().toString());
        assertEquals(ClassName.bestGuess("java.lang.String"), fv.getType());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getModelTypes (framework locator integration)              *
     * --------------------------------------------------------------------- */

    @Test
    public void getModelTypes_returnsMappedPrimitiveWhenCodeIsString() throws Exception {
        // element with type code "string"
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "elem", 0, "1", null, null,
                List.of(new StubElementTypeRefComponentAccessor("string", Collections.emptyList())),
                Optional.empty(), Optional.empty(), Optional.empty());

        StubFrameworkTypeLocator ftLocator = new StubFrameworkTypeLocator();
        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                ftLocator,
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "getModelTypes", IElementDefinitionAccessor.class, URI.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        ImmutableCollection<IMappedType> result = (ImmutableCollection<IMappedType>) m.invoke(builder, element, new URI("http://example.org/SD"));
        assertEquals(1, result.size());
        IMappedType mt = result.iterator().next();
        assertEquals(ClassName.bestGuess("java.lang.String"), mt.getType().orElseThrow());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for generateAttributeForExtension (error path)                 *
     * --------------------------------------------------------------------- */

    @Test(expected = GeneratorException.class)
    public void generateAttributeForExtension_throwsWhenExtensionProfileNotUnique() throws Exception {
        // Build an extension node with two type profiles – the method expects exactly one.
        StubElementDefinitionAccessor extElement = new StubElementDefinitionAccessor(
                "Extension.extension", "Extension.extension", 0, "1", null, null,
                List.of(new StubElementTypeRefComponentAccessor("Extension",
                        List.of("http://example.org/Profile1", "http://example.org/Profile2"))),
                Optional.empty(), Optional.empty(), Optional.empty());

        StubElementTreeNode extNode = new StubElementTreeNode(
                "Extension.extension", "extension", ElementBaseRelationship.ADDED,
                extElement, null, Optional.empty());

        // Minimal tree – required only for the method call
        StubElementTreeNode root = new StubElementTreeNode("Root", "Root", ElementBaseRelationship.ADDED,
                new StubElementDefinitionAccessor("Root", "Root", 0, "*", null, null,
                        Collections.emptyList(), Optional.empty(), Optional.empty(), Optional.empty()),
                null, Optional.empty());
        root.addChild(extNode);
        StubElementTree tree = new StubElementTree(Mockito.mock(IStructureDefinitionAccessor.class), root);

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(tree));

        // TypeInformation to receive the attribute
        TypeInformation ti = TypeInformation.builder()
                .withResourceURI(new URI("http://example.org/SD"))
                .withResource(Mockito.mock(IBaseResource.class))
                .withDefinitionName("Root")
                .withGenerated(true)
                .withTypeName(ClassName.bestGuess("Root"))
                .build();

        // invoke private method
        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "generateAttributeForExtension",
                TypeInformation.class, boolean.class, boolean.class, IElementTreeNode.class);
        m.setAccessible(true);
        // isExtension = true, isModifierExtension = false
        m.invoke(builder, ti, true, false, extNode);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isElementExcludedFromFixedValues                           *
     * --------------------------------------------------------------------- */

    @Test
    public void isElementExcludedFromFixedValues_excludesMetaProfileAndExtensionUrl() throws Exception {
        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "isElementExcludedFromFixedValues", IElementTreeNode.class);
        m.setAccessible(true);

        // node with id ending with .meta.profile
        StubElementTreeNode node1 = new StubElementTreeNode(
                "Some.meta.profile", "profile", ElementBaseRelationship.ADDED,
                Mockito.mock(IElementDefinitionAccessor.class), null, Optional.empty());
        boolean result1 = (boolean) m.invoke(builder, node1);
        assertTrue(result1);

        // node with id exactly "Extension.url"
        StubElementTreeNode node2 = new StubElementTreeNode(
                "Extension.url", "url", ElementBaseRelationship.ADDED,
                Mockito.mock(IElementDefinitionAccessor.class), null, Optional.empty());
        boolean result2 = (boolean) m.invoke(builder, node2);
        assertTrue(result2);

        // normal node
        StubElementTreeNode node3 = new StubElementTreeNode(
                "Patient.name", "name", ElementBaseRelationship.ADDED,
                Mockito.mock(IElementDefinitionAccessor.class), null, Optional.empty());
        boolean result3 = (boolean) m.invoke(builder, node3);
        assertFalse(result3);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getBindingValueSet                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void getBindingValueSet_returnsValueSetWhenPresent() throws Exception {
        IElementDefinitionBindingComponentAccessor binding = Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(binding.getValueSet()).thenReturn(Optional.of("http://example.org/ValueSet"));
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "elem", 0, "1", null, null,
                Collections.emptyList(), Optional.empty(), Optional.empty(),
                Optional.of(binding));

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "getBindingValueSet", IElementDefinitionAccessor.class);
        m.setAccessible(true);
        Optional<String> result = (Optional<String>) m.invoke(builder, element);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/ValueSet", result.get());
    }

    @Test
    public void getBindingValueSet_returnsEmptyWhenNoBinding() throws Exception {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "elem", 0, "1", null, null,
                Collections.emptyList(), Optional.empty(), Optional.empty(),
                Optional.empty());

        TypeInformationBuilder builder = createBuilder(new StubPackageRegistry(),
                new StubAccessorProvider(),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(),
                new StubElementTreeBuilder(null));

        java.lang.reflect.Method m = TypeInformationBuilder.class.getDeclaredMethod(
                "getBindingValueSet", IElementDefinitionAccessor.class);
        m.setAccessible(true);
        Optional<String> result = (Optional<String>) m.invoke(builder, element);
        assertFalse(result.isPresent());
    }
}
