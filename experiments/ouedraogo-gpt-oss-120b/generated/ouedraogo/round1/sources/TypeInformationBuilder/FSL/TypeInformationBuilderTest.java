package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.accessors.UnresolvableURIException;


import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.MappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import com.uhn.fhir.model.api.annotation.Child;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;
import org.junit.Test;

/**
 * Unit tests for {@link TypeInformationBuilder}.  The tests use lightweight
 * hand‑crafted stub implementations of the many collaborator interfaces so that
 * no external libraries (e.g. a real FHIR package) are required.
 *
 * Only the public behaviour of the private methods that have been made
 * package‑private for testability is exercised.
 */
public class TypeInformationBuilderTest {

    /* --------------------------------------------------------------------- */
    /*  Helper stub implementations                                          */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link IPackageRegistry} – only the method used by the builder is stubbed. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();

        void addResource(URI uri, IBaseResource resource) {
            resources.put(uri, resource);
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            IBaseResource r = resources.get(resourceURI);
            return Optional.ofNullable(r);
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return getUniqueResource(resourceURI); }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /** Minimal {@link IAccessorProvider}.  It only needs to return a {@link IStructureDefinitionAccessor}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final IStructureDefinitionAccessor accessor;

        StubAccessorProvider(IStructureDefinitionAccessor accessor) {
            this.accessor = accessor;
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return accessor; }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException { return accessor; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    /** Minimal {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final TypeName generic = ClassName.bestGuess("java.lang.Object");
        private final TypeName extension = ClassName.bestGuess("org.hl7.fhir.Extension");
        private final TypeName backbone = ClassName.bestGuess("org.hl7.fhir.BackboneElement");

        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException { return ImmutableSet.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException {
            // Return a single mapped type that wraps the preferred type if any, otherwise generic.
            Optional<TypeName> preferred = preferredTypeMapper.apply(URI.create("urn:dummy"));
            MappedType mt = new MappedType();
            // Use reflection to set the private fields (the real class has a builder; we mimic it)
            // For simplicity we just return an immutable set with a stub that returns the type.
            return ImmutableSet.of(new IMappedType() {
                @Override public Optional<String> getProfile() { return Optional.empty(); }
                @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
                @Override public Optional<String> getTypeCode() { return Optional.of("string"); }
                @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
                @Override public Optional<TypeName> getPreferredType() { return preferred; }
                @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
                @Override public Optional<TypeName> getType() { return Optional.of(preferred.orElse(generic)); }
            });
        }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return ClassName.bestGuess("java.lang.String"); }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return backbone; }
        @Override public TypeName getExtensionType() { return extension; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return generic; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException { return new URI(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return new URI(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Minimal {@link IGeneratedTypeNameRegistry}. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private final Map<URI, ClassName> classNames = new HashMap<>();
        private final Map<String, ClassName> nestedNames = new HashMap<>();

        void addClassName(URI uri, ClassName name) { classNames.put(uri, name); }
        void addNestedName(URI parent, String elementId, ClassName name) { nestedNames.put(parent.toString() + "|" + elementId, name); }

        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {}
        @Override public Optional<ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) { return Optional.ofNullable(classNames.get(structureDefinitionURI)); }
        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) {
            return Optional.ofNullable(nestedNames.get(parentURI.toString() + "|" + elementId));
        }
    }

    /** Minimal {@link IStructureDefinitionIntrospector}. */
    private static class StubStructureDefinitionIntrospector implements IStructureDefinitionIntrospector {
        private final ExtensionType extType;
        private final boolean throwOnGet;

        StubStructureDefinitionIntrospector(ExtensionType extType, boolean throwOnGet) {
            this.extType = extType;
            this.throwOnGet = throwOnGet;
        }

        @Override
        public ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException {
            if (throwOnGet) {
                throw new GeneratorException("simulated failure");
            }
            return extType;
        }

        @Override public Optional<ClassAnnotation> getClassAnnotationForFrameworkType(TypeName frameworkType) { return Optional.empty(); }
        @Override public Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition) throws GeneratorException { return Optional.empty(); }
        @Override public boolean isDerivedFromPrimitiveType(IElementDefinitionAccessor elementDefinition) throws GeneratorException { return false; }
    }

    /** Minimal {@link IElementTreeBuilder}. */
    private static class StubElementTreeBuilder implements IElementTreeBuilder {
        private final IElementTree tree;

        StubElementTreeBuilder(IElementTree tree) {
            this.tree = tree;
        }

        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition) { return tree; }
        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure) { return tree; }
    }

    /** Minimal {@link IStructureDefinitionAccessor}. */
    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        private final String name;
        private final String url;
        private final String description;
        private final Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot;

        StubStructureDefinitionAccessor(String name, String url, String description, Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot) {
            this.name = name;
            this.url = url;
            this.description = description;
            this.snapshot = snapshot;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.ofNullable(description); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return snapshot; }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
        // IMetadataResourceAccessor methods (not needed for our tests)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public ImmutableList<String> getContact() { return ImmutableList.of(); }
        @Override public Optional<String> getDescriptionElement() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public Optional<String> getFhirVersion() { return Optional.empty(); }
        @Override public Optional<String> getKind() { return Optional.empty(); }
        @Override public Optional<String> getAbstract() { return Optional.empty(); }
        @Override public Optional<String> getContext() { return Optional.empty(); }
        @Override public Optional<String> getContextType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
        @Override public Optional<String> getDerivation() { return Optional.empty(); }
        @Override public Optional<String> getSnapshotElement() { return Optional.empty(); }
        @Override public Optional<String> getDifferentialElement() { return Optional.empty(); }
    }

    /** Minimal {@link IElementDefinitionAccessor}. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final String id;
        private final String path;
        private final Integer min;
        private final String max;
        private final String definition;
        private final String shortDesc;
        private final Optional<IPrimitiveTypeAccessor> fixed;
        private final Optional<IPrimitiveTypeAccessor> pattern;
        private final Optional<IElementDefinitionBindingComponentAccessor> binding;
        private final List<IElementTypeRefComponentAccessor> types;

        StubElementDefinitionAccessor(String id, String path, Integer min, String max,
                                     String definition, String shortDesc,
                                     Optional<IPrimitiveTypeAccessor> fixed,
                                     Optional<IPrimitiveTypeAccessor> pattern,
                                     Optional<IElementDefinitionBindingComponentAccessor> binding,
                                     List<IElementTypeRefComponentAccessor> types) {
            this.id = id;
            this.path = path;
            this.min = min;
            this.max = max;
            this.definition = definition;
            this.shortDesc = shortDesc;
            this.fixed = fixed;
            this.pattern = pattern;
            this.binding = binding;
            this.types = types;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getPath() { return Optional.ofNullable(path); }
        @Override public Optional<Integer> getMin() { return Optional.ofNullable(min); }
        @Override public Optional<String> getMax() { return Optional.ofNullable(max); }
        @Override public Optional<String> getDefinition() { return Optional.ofNullable(definition); }
        @Override public Optional<String> getShort() { return Optional.ofNullable(shortDesc); }
        @Override public Optional<ITypeAccessor> getFixed() { return fixed.map(p -> (ITypeAccessor)p); }
        @Override public Optional<ITypeAccessor> getPattern() { return pattern.map(p -> (ITypeAccessor)p); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return binding; }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.copyOf(types); }
        // Back‑bone methods (not used)
        @Override public Optional<String> getIdElement() { return Optional.empty(); }
        @Override public Optional<String> getPathElement() { return Optional.empty(); }
        @Override public Optional<String> getBasePath() { return Optional.empty(); }
        @Override public Optional<String> getContentReference() { return Optional.empty(); }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public Optional<String> getSliceIsConstraining() { return Optional.empty(); }
        @Override public Optional<String> getLabel() { return Optional.empty(); }
        @Override public Optional<String> getCode() { return Optional.empty(); }
        @Override public Optional<String> getCondition() { return Optional.empty(); }
        @Override public Optional<String> getRequirement() { return Optional.empty(); }
        @Override public Optional<String> getAlias() { return Optional.empty(); }
        @Override public Optional<String> getDefaultValue() { return Optional.empty(); }
        @Override public Optional<String> getMeaningWhenMissing() { return Optional.empty(); }
        @Override public Optional<String> getComment() { return Optional.empty(); }
        @Override public Optional<String> getExample() { return Optional.empty(); }
        @Override public Optional<String> getMinValue() { return Optional.empty(); }
        @Override public Optional<String> getMaxValue() { return Optional.empty(); }
        @Override public Optional<String> getMaxLength() { return Optional.empty(); }
        @Override public Optional<String> getMustSupport() { return Optional.empty(); }
        @Override public Optional<String> getIsModifier() { return Optional.empty(); }
        @Override public Optional<String> getIsSummary() { return Optional.empty(); }
        @Override public Optional<String> getIsModifierReason() { return Optional.empty(); }
        @Override public Optional<String> getBindingStrength() { return Optional.empty(); }
        @Override public Optional<String> getBindingDescription() { return Optional.empty(); }
        @Override public Optional<String> getBindingValueSet() { return Optional.empty(); }
        @Override public Optional<String> getMapping() { return Optional.empty(); }
    }

    /** Minimal {@link IPrimitiveTypeAccessor}. */
    private static class StubPrimitiveTypeAccessor implements IPrimitiveTypeAccessor {
        private final String value;
        private final PrimitiveDatatype datatype;

        StubPrimitiveTypeAccessor(String value, PrimitiveDatatype datatype) {
            this.value = value;
            this.datatype = datatype;
        }

        @Override public boolean isType(PrimitiveDatatype type) { return datatype == type; }
        @Override public Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException {
            return Optional.of(new StringifiedValue(value, datatype));
        }
        // ITypeAccessor methods (not needed)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Minimal {@link IElementTreeNode}.  Only the methods used in the builder are implemented. */
    private static class StubElementTreeNode implements IElementTreeNode {
        private final IElementTree tree;
        private final String id;
        private final String localName;
        private final ElementBaseRelationship relationship;
        private final IElementDefinitionAccessor snapshotElement;
        private final List<IElementTreeNode> children = new ArrayList<>();
        private final List<IElementTreeNode> slices = new ArrayList<>();

        StubElementTreeNode(IElementTree tree, String id, String localName,
                            ElementBaseRelationship relationship,
                            IElementDefinitionAccessor snapshotElement) {
            this.tree = tree;
            this.id = id;
            this.localName = localName;
            this.relationship = relationship;
            this.snapshotElement = snapshotElement;
        }

        void addChild(StubElementTreeNode child) { children.add(child); }
        void addSlice(StubElementTreeNode slice) { slices.add(slice); }

        @Override public IElementTree getTree() { return tree; }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return snapshotElement; }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return relationship; }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.empty(); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() { return ImmutableList.copyOf(children); }
        @Override public Optional<IElementTreeNode> getChild(String localName) {
            return children.stream().filter(c -> c.getLocalName().equals(localName)).findFirst();
        }
        @Override public boolean hasSlices() { return !slices.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return ImmutableList.copyOf(slices); }
        @Override public Optional<IElementTreeNode> getSlice(String name) {
            return slices.stream().filter(s -> s.getLocalName().equals(name)).findFirst();
        }
    }

    /** Minimal {@link IElementTree}. */
    private static class StubElementTree implements IElementTree {
        private final StubElementTreeNode root;

        StubElementTree(StubElementTreeNode root) { this.root = root; }

        @Override public IStructureDefinitionAccessor getStructureDefinition() { return null; }
        @Override public Optional<IStructureDefinitionAccessor> getBaseStructureDefinition() { return Optional.empty(); }
        @Override public IElementTreeNode getRootNode() { return root; }
        @Override public IElementTreeNode getNode(IElementDefinitionAccessor element) { throw new IllegalArgumentException(); }
        @Override public Optional<IElementTreeNode> getNode(String id) {
            // naive traversal
            Deque<IElementTreeNode> stack = new ArrayDeque<>();
            stack.push(root);
            while (!stack.isEmpty()) {
                IElementTreeNode n = stack.pop();
                if (n.getId().equals(id)) {
                    return Optional.of(n);
                }
                for (IElementTreeNode child : n.getChildren()) {
                    stack.push(child);
                }
                for (IElementTreeNode slice : n.getSlices()) {
                    stack.push(slice);
                }
            }
            return Optional.empty();
        }
        @Override public Iterator<IElementTreeNode> iterator() {
            List<IElementTreeNode> all = new ArrayList<>();
            Deque<IElementTreeNode> stack = new ArrayDeque<>();
            stack.push(root);
            while (!stack.isEmpty()) {
                IElementTreeNode n = stack.pop();
                all.add(n);
                for (IElementTreeNode child : n.getChildren()) {
                    stack.push(child);
                }
                for (IElementTreeNode slice : n.getSlices()) {
                    stack.push(slice);
                }
            }
            return all.iterator();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMapMinCardinality_success() throws Exception {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "Element", 3, "1", null, null,
                Optional.empty(), Optional.empty(), Optional.empty(),
                Collections.emptyList());

        TypeInformationBuilder builder = createBuilder();
        int result = builder.mapMinCardinality(element);
        assertEquals(3, result);
    }

    @Test
    public void testMapMinCardinality_missingThrows() {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "Element", null, "1", null, null,
                Optional.empty(), Optional.empty(), Optional.empty(),
                Collections.emptyList());

        TypeInformationBuilder builder = createBuilder();
        try {
            builder.mapMinCardinality(element);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("min cardinality of element elem is missing"));
        }
    }

    @Test
    public void testMapMaxCardinality_unlimited() throws Exception {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "Element", 0, "*", null, null,
                Optional.empty(), Optional.empty(), Optional.empty(),
                Collections.emptyList());

        TypeInformationBuilder builder = createBuilder();
        int result = builder.mapMaxCardinality(element);
        assertEquals(Child.MAX_UNLIMITED, result);
    }

    @Test
    public void testMapMaxCardinality_numeric() throws Exception {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "Element", 0, "5", null, null,
                Optional.empty(), Optional.empty(), Optional.empty(),
                Collections.emptyList());

        TypeInformationBuilder builder = createBuilder();
        int result = builder.mapMaxCardinality(element);
        assertEquals(5, result);
    }

    @Test
    public void testMapMaxCardinality_invalidThrows() {
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem", "Element", 0, "not-a-number", null, null,
                Optional.empty(), Optional.empty(), Optional.empty(),
                Collections.emptyList());

        TypeInformationBuilder builder = createBuilder();
        try {
            builder.mapMaxCardinality(element);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("max cardinality of element elem is not * or a valid number"));
        }
    }

    @Test
    public void testMapFhirNameToAttributeName_simpleConversion() throws Exception {
        TypeInformationBuilder builder = createBuilder();
        String result = builder.mapFhirNameToAttributeName("some-thing");
        assertEquals("someThing", result);
    }

    @Test
    public void testMapFhirNameToAttributeName_keywordHandling() throws Exception {
        TypeInformationBuilder builder = createBuilder();
        String result = builder.mapFhirNameToAttributeName("class");
        assertEquals("_class", result);
    }

    @Test
    public void testMapFhirNameToAttributeName_invalidIdentifierThrows() {
        TypeInformationBuilder builder = createBuilder();
        try {
            builder.mapFhirNameToAttributeName("123abc");
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to determine valid identifier for FHIR attribute"));
        }
    }

    @Test
    public void testDetermineExtensionType_success() throws Exception {
        IStructureDefinitionAccessor dummyAcc = new StubStructureDefinitionAccessor("Dummy", null, null, Optional.empty());
        TypeInformationBuilder builder = createBuilder(
                new StubStructureDefinitionIntrospector(ExtensionType.SIMPLE, false));

        ExtensionType result = builder.determineExtensionType(dummyAcc);
        assertEquals(ExtensionType.SIMPLE, result);
    }

    @Test
    public void testDetermineExtensionType_fallbackOnException() throws Exception {
        IStructureDefinitionAccessor dummyAcc = new StubStructureDefinitionAccessor("Dummy", null, null, Optional.empty());
        TypeInformationBuilder builder = createBuilder(
                new StubStructureDefinitionIntrospector(ExtensionType.NONE, true));

        ExtensionType result = builder.determineExtensionType(dummyAcc);
        // When the introspector throws, the method logs a warning and returns NONE
        assertEquals(ExtensionType.NONE, result);
    }

    @Test
    public void testBuildTopLevelFrameworkType_success() throws Exception {
        // Prepare a stub StructureDefinitionAccessor with a non‑empty snapshot
        IStructureDefinitionSnapshotComponentAccessor snapshot = new IStructureDefinitionSnapshotComponentAccessor() {
            // all methods default to empty/false – not needed for this test
        };
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "FrameworkName", "http://example.org/StructureDefinition/Foo", "desc",
                Optional.of(snapshot));

        TypeInformationBuilder builder = createBuilder();

        TypeName frameworkType = ClassName.bestGuess("org.hl7.fhir.Foo");
        TypeInformation ti = builder.buildTopLevelFrameworkType(
                null, // resource not used
                new URI("http://example.org/StructureDefinition/Foo"),
                accessor,
                frameworkType);

        assertNotNull(ti);
        assertFalse(ti.isGenerated());
        assertEquals("FrameworkName", ti.getDefinitionName());
        assertEquals(frameworkType, ti.getTypeName());
    }

    @Test
    public void testBuildTopLevelFrameworkType_missingSnapshotThrows() {
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "FrameworkName", "http://example.org/StructureDefinition/Bar", "desc",
                Optional.empty());

        TypeInformationBuilder builder = createBuilder();

        try {
            builder.buildTopLevelFrameworkType(
                    null,
                    URI.create("http://example.org/StructureDefinition/Bar"),
                    accessor,
                    ClassName.bestGuess("org.hl7.fhir.Bar"));
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to work with framework types where the FHIR package does not contain a snapshot"));
        }
    }

    @Test
    public void testBuildTopLevelSimpleExtension_success() throws Exception {
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                "SimpleExtension", "http://example.org/StructureDefinition/SimpleExt", "desc",
                Optional.of(() -> Optional.empty()));

        TypeInformationBuilder builder = createBuilder();

        TypeInformation ti = builder.buildTopLevelSimpleExtension(
                null,
                URI.create("http://example.org/StructureDefinition/SimpleExt"),
                accessor);

        assertNotNull(ti);
        assertFalse(ti.isGenerated());
        assertEquals("SimpleExtension", ti.getDefinitionName());
        // The type name should be the framework extension type
        assertEquals(builder.frameworkTypeLocator.getExtensionType(), ti.getTypeName());
    }

    @Test
    public void testGetAttributeType_multipleTypesReturnsGeneric() throws Exception {
        TypeInformationBuilder builder = createBuilder();

        // Prepare two distinct mapped types
        IMappedType mt1 = new MappedType() {
            @Override public Optional<TypeName> getType() { return Optional.of(ClassName.bestGuess("org.hl7.fhir.String")); }
        };
        IMappedType mt2 = new MappedType() {
            @Override public Optional<TypeName> getType() { return Optional.of(ClassName.bestGuess("org.hl7.fhir.Integer")); }
        };
        ImmutableCollection<IMappedType> collection = ImmutableSet.of(mt1, mt2);

        TypeName result = builder.getAttributeType("elemId", collection);
        assertEquals(builder.frameworkTypeLocator.getGenericType(), result);
    }

    @Test
    public void testIsElementExcludedFromFixedValues_trueCases() {
        TypeInformationBuilder builder = createBuilder();

        // Node whose id ends with .meta.profile
        IElementTreeNode node1 = mockNode("Patient.meta.profile");
        assertTrue(builder.isElementExcludedFromFixedValues(node1));

        // Node whose id is exactly "Extension.url"
        IElementTreeNode node2 = mockNode("Extension.url");
        assertTrue(builder.isElementExcludedFromFixedValues(node2));

        // Normal node – should be false
        IElementTreeNode node3 = mockNode("Patient.name");
        assertFalse(builder.isElementExcludedFromFixedValues(node3));
    }

    @Test
    public void testGetBindingValueSet_presentAndAbsent() {
        TypeInformationBuilder builder = createBuilder();

        // Binding present
        IElementDefinitionBindingComponentAccessor binding = new IElementDefinitionBindingComponentAccessor() {
            @Override public Optional<String> getValueSet() { return Optional.of("http://example.org/ValueSet/VS1"); }
            @Override public Optional<String> getStrength() { return Optional.empty(); }
            @Override public Optional<String> getDescription() { return Optional.empty(); }
        };
        StubElementDefinitionAccessor elementWithBinding = new StubElementDefinitionAccessor(
                "elem", "Element", 0, "1", null, null,
                Optional.empty(), Optional.empty(),
                Optional.of(binding), Collections.emptyList());

        Optional<String> vs = builder.getBindingValueSet(elementWithBinding);
        assertTrue(vs.isPresent());
        assertEquals("http://example.org/ValueSet/VS1", vs.get());

        // No binding
        StubElementDefinitionAccessor elementWithoutBinding = new StubElementDefinitionAccessor(
                "elem", "Element", 0, "1", null, null,
                Optional.empty(), Optional.empty(),
                Optional.empty(), Collections.emptyList());

        Optional<String> vs2 = builder.getBindingValueSet(elementWithoutBinding);
        assertTrue(vs2.isEmpty());
    }

    @Test
    public void testGetModelTypes_elementBased_returnsMappedType() throws Exception {
        // The framework locator will return a single mapped type with a preferred type.
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry();
        URI topLevelUri = URI.create("http://example.org/StructureDefinition/Test");
        nameRegistry.addNestedName(topLevelUri, "elemId", ClassName.bestGuess("com.example.Nested"));

        // element accessor (the id is used only for lookup)
        StubElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elemId", "Test.elemId", 0, "1", null, null,
                Optional.empty(), Optional.empty(), Optional.empty(),
                Collections.emptyList());

        TypeInformationBuilder builder = new TypeInformationBuilder(
                new StubPackageRegistry(),
                new StubAccessorProvider(null),
                locator,
                nameRegistry,
                new StubStructureDefinitionIntrospector(ExtensionType.NONE, false),
                new StubElementTreeBuilder(null));

        ImmutableCollection<IMappedType> modelTypes = builder.getModelTypes(element, topLevelUri);
        assertEquals(1, modelTypes.size());
        IMappedType mt = modelTypes.iterator().next();
        assertEquals(ClassName.bestGuess("com.example.Nested"), mt.getPreferredType().orElseThrow());
    }

    /* --------------------------------------------------------------------- */
    /*  Utility methods for creating the builder with optional stubs        */
    /* --------------------------------------------------------------------- */

    private TypeInformationBuilder createBuilder() {
        return createBuilder(new StubStructureDefinitionIntrospector(ExtensionType.NONE, false));
    }

    private TypeInformationBuilder createBuilder(IStructureDefinitionIntrospector introspector) {
        return new TypeInformationBuilder(
                new StubPackageRegistry(),
                new StubAccessorProvider(null),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                introspector,
                new StubElementTreeBuilder(null));
    }

    /** Simple mock‑like node that only returns the given id; other methods are unused. */
    private IElementTreeNode mockNode(String id) {
        return new IElementTreeNode() {
            @Override public IElementTree getTree() { return null; }
            @Override public String getId() { return id; }
            @Override public String getLocalName() { return ""; }
            @Override public Optional<String> getSliceName() { return Optional.empty(); }
            @Override public IElementDefinitionAccessor getSnapshotElement() { return null; }
            @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
            @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
            @Override public ElementBaseRelationship getBaseRelationship() { return null; }
            @Override public Optional<IElementTreeNode> getParent() { return Optional.empty(); }
            @Override public boolean hasChildren() { return false; }
            @Override public ImmutableList<IElementTreeNode> getChildren() { return ImmutableList.of(); }
            @Override public Optional<IElementTreeNode> getChild(String localName) { return Optional.empty(); }
            @Override public boolean hasSlices() { return false; }
            @Override public ImmutableList<IElementTreeNode> getSlices() { return ImmutableList.of(); }
            @Override public Optional<IElementTreeNode> getSlice(String name) { return Optional.empty(); }
        };
    }
}
