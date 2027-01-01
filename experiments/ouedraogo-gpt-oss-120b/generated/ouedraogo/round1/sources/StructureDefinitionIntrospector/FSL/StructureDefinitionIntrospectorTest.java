package de.fhlintstone.fhir;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.implementations.TypeLocatorException;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IFhirPackage;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;

/**
 * Unit tests for {@link StructureDefinitionIntrospector}.
 *
 * The tests use tiny concrete implementations of the accessor interfaces – no
 * external libraries or mocking frameworks are required.  Only public APIs
 * that appear in the source file or in the signatures supplied in the
 * description are used.
 */
public class StructureDefinitionIntrospectorTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete implementations of the accessor interfaces
     * --------------------------------------------------------------------- */

    /** Minimal implementation of {@link IElementTypeRefComponentAccessor}. */
    private static class TestElementTypeRef implements IElementTypeRefComponentAccessor {
        private final String code;

        TestElementTypeRef(String code) {
            this.code = code;
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.of(); }
        // methods from IElementAccessor (via IElementTypeRefComponentAccessor)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    /** Minimal implementation of {@link IElementDefinitionAccessor}. */
    private static class TestElementDefinition implements IElementDefinitionAccessor {
        private final String id;
        private final String max;

        TestElementDefinition(String id, String max) {
            this.id = id;
            this.max = max;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getMax() { return Optional.ofNullable(max); }

        // The remaining methods are not needed for the tests – they return empty.
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    /** Minimal implementation of {@link IStructureDefinitionSnapshotComponentAccessor}. */
    private static class TestSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        TestSnapshot(IElementDefinitionAccessor... elements) {
            this.elements = Arrays.asList(elements);
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    /** Minimal implementation of {@link IStructureDefinitionDifferentialComponentAccessor}. */
    private static class TestDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        TestDifferential(IElementDefinitionAccessor... elements) {
            this.elements = Arrays.asList(elements);
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    /** Minimal implementation of {@link IStructureDefinitionAccessor}. */
    private static class TestStructureDefinition implements IStructureDefinitionAccessor {
        private final String name;
        private final String url;
        private final String type;
        private final Optional<TestSnapshot> snapshot;
        private final Optional<TestDifferential> differential;
        private final Optional<String> baseDefinition;

        TestStructureDefinition(String name,
                                String url,
                                String type,
                                Optional<TestSnapshot> snapshot,
                                Optional<TestDifferential> differential,
                                Optional<String> baseDefinition) {
            this.name = name;
            this.url = url;
            this.type = type;
            this.snapshot = snapshot;
            this.differential = differential;
            this.baseDefinition = baseDefinition;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.ofNullable(type); }
        @Override public Optional<String> getBaseDefinition() { return baseDefinition; }
        @Override public Optional<TestSnapshot> getSnapshot() { return snapshot; }
        @Override public Optional<TestDifferential> getDifferential() { return differential; }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
    }

    /** Very small stub for {@link IPackageRegistry}. Only the method used by the SUT is implemented. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, Object> resources = new HashMap<>();

        void addResource(URI uri, Object resource) {
            resources.put(uri, resource);
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public ImmutableList getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
        @Override public Optional getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceURI));
        }
        @Override public Optional getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /** Stub for {@link IAccessorProvider}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<URI, IStructureDefinitionAccessor> sdByUri = new HashMap<>();

        void addStructureDefinition(URI uri, IStructureDefinitionAccessor sd) {
            sdByUri.put(uri, sd);
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            // Not needed for the current tests – return null to avoid accidental use.
            throw new UnsupportedOperationException("Not used in these tests");
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            IStructureDefinitionAccessor sd = sdByUri.get(uri);
            if (sd == null) {
                throw new UnresolvableURIException("Unknown URI: " + uri);
            }
            return sd;
        }

        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return null; }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    /** Very small concrete {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<URI, TypeName> uriToType = new HashMap<>();
        private final TypeName backboneType = ClassName.bestGuess("com.example.Backbone");

        void map(URI uri, TypeName type) {
            uriToType.put(uri, type);
        }

        @Override public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.ofNullable(uriToType.get(resourceURI));
        }

        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException { return null; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException { return null; }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return backboneType; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }

        @Override public boolean isDerivedFromPrimitiveType(TypeName type) {
            // For the purpose of the tests we treat java.lang.String as a primitive‑derived type.
            return type.equals(ClassName.bestGuess("java.lang.String"));
        }

        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }

        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return new URI("http://example.org/StructureDefinition/" + reference);
        }

        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return null; }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /* --------------------------------------------------------------------- *
     *  Test fixtures – reusable objects
     * --------------------------------------------------------------------- */

    private final StubAccessorProvider accessorProvider = new StubAccessorProvider();
    private final StubPackageRegistry packageRegistry = new StubPackageRegistry();
    private final StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator();

    private final StructureDefinitionIntrospector introspector =
            new StructureDefinitionIntrospector(accessorProvider, packageRegistry, frameworkLocator);

    /* --------------------------------------------------------------------- *
     *  Tests for getExtensionType()
     * --------------------------------------------------------------------- */

    @Test
    public void getExtensionType_returnsNoneWhenNotExtension() throws Exception {
        TestStructureDefinition sd = new TestStructureDefinition(
                "Obs", "http://example.org/Obs", "Observation",
                Optional.empty(), Optional.empty(), Optional.empty());

        assertEquals(ExtensionType.NONE, introspector.getExtensionType(sd));
    }

    @Test
    public void getExtensionType_detectsSimpleExtension() throws Exception {
        // Extension.extension element: max = "0"
        TestElementDefinition extElement = new TestElementDefinition("Extension.extension", "0");
        // Extension.value[x] element: max = "1" (unrestricted)
        TestElementDefinition valueElement = new TestElementDefinition("Extension.value[x]", "1");

        TestSnapshot snapshot = new TestSnapshot(extElement, valueElement);
        TestStructureDefinition sd = new TestStructureDefinition(
                "SimpleExt",
                "http://example.org/SimpleExt",
                "Extension",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        assertEquals(ExtensionType.SIMPLE, introspector.getExtensionType(sd));
    }

    @Test
    public void getExtensionType_detectsComplexExtension() throws Exception {
        // Extension.extension element: max = "*"
        TestElementDefinition extElement = new TestElementDefinition("Extension.extension", "*");
        // Extension.value[x] element: max = "0"
        TestElementDefinition valueElement = new TestElementDefinition("Extension.value[x]", "0");

        TestSnapshot snapshot = new TestSnapshot(extElement, valueElement);
        TestStructureDefinition sd = new TestStructureDefinition(
                "ComplexExt",
                "http://example.org/ComplexExt",
                "Extension",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        assertEquals(ExtensionType.COMPLEX, introspector.getExtensionType(sd));
    }

    @Test
    public void getExtensionType_invalidMaxCombination_throwsGeneratorException() throws Exception {
        // Both max values are "0" – this situation is illegal and should surface as a GeneratorException.
        TestElementDefinition extElement = new TestElementDefinition("Extension.extension", "0");
        TestElementDefinition valueElement = new TestElementDefinition("Extension.value[x]", "0");

        TestSnapshot snapshot = new TestSnapshot(extElement, valueElement);
        TestStructureDefinition sd = new TestStructureDefinition(
                "BadExt",
                "http://example.org/BadExt",
                "Extension",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        try {
            introspector.getExtensionType(sd);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("Unable to determine extension type"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getClassAnnotationForFrameworkType()
     * --------------------------------------------------------------------- */

    @ResourceDef(name = "DummyResource")
    public static class DummyResource {}

    @DatatypeDef(name = "DummyDatatype")
    public static class DummyDatatype {}

    @Block
    public static class DummyBlock {}

    @Test
    public void getClassAnnotationForFrameworkType_resourceDef() {
        TypeName tn = ClassName.get(DummyResource.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    @Test
    public void getClassAnnotationForFrameworkType_datatypeDef() {
        TypeName tn = ClassName.get(DummyDatatype.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.DATATYPE, result.get());
    }

    @Test
    public void getClassAnnotationForFrameworkType_block() {
        TypeName tn = ClassName.get(DummyBlock.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void getClassAnnotationForFrameworkType_noAnnotation() {
        TypeName tn = ClassName.get("java.lang", "String"); // java.lang.String has none of the FHIR annotations
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    @Test
    public void getClassAnnotationForFrameworkType_nonClassName() {
        // TypeName.INT is not a ClassName – the method should simply return empty.
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(TypeName.INT);
        assertFalse(result.isPresent());
    }

    @Test
    public void getClassAnnotationForFrameworkType_classNotFound() {
        // Use a class name that does not exist.
        TypeName tn = ClassName.get("non.existent", "FooBar");
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getClassAnnotation()
     * --------------------------------------------------------------------- */

    @Test
    public void getClassAnnotation_complexExtension_returnsBlock() throws Exception {
        // Complex extension (maxExtensions = "*", maxValues = "0")
        TestElementDefinition ext = new TestElementDefinition("Extension.extension", "*");
        TestElementDefinition val = new TestElementDefinition("Extension.value[x]", "0");
        TestSnapshot snapshot = new TestSnapshot(ext, val);
        TestStructureDefinition sd = new TestStructureDefinition(
                "CompExt",
                "http://example.org/CompExt",
                "Extension",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void getClassAnnotation_simpleExtension_returnsEmpty() throws Exception {
        // Simple extension (maxExtensions = "0", maxValues = "1")
        TestElementDefinition ext = new TestElementDefinition("Extension.extension", "0");
        TestElementDefinition val = new TestElementDefinition("Extension.value[x]", "1");
        TestSnapshot snapshot = new TestSnapshot(ext, val);
        TestStructureDefinition sd = new TestStructureDefinition(
                "SimpleExt",
                "http://example.org/SimpleExt",
                "Extension",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void getClassAnnotation_nonExtension_withoutBase_returnsEmpty() throws Exception {
        TestStructureDefinition sd = new TestStructureDefinition(
                "Observation",
                "http://example.org/Observation",
                "Observation",
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void getClassAnnotation_nonExtension_withFrameworkBackbone_returnsBlock() throws Exception {
        // Parent StructureDefinition that resolves to the backbone element type.
        URI parentUri = new URI("http://example.org/BaseBackbone");
        frameworkLocator.map(parentUri, frameworkLocator.getBackboneElementType());

        TestStructureDefinition parent = new TestStructureDefinition(
                "BaseBackbone",
                parentUri.toString(),
                "BackboneElement",
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Register parent in the stub registry and accessor provider.
        packageRegistry.addResource(parentUri, new Object()); // dummy resource object
        accessorProvider.addStructureDefinition(parentUri, parent);

        // Child refers to the parent via baseDefinition.
        TestStructureDefinition child = new TestStructureDefinition(
                "Child",
                "http://example.org/Child",
                "Observation",
                Optional.empty(),
                Optional.empty(),
                Optional.of(parentUri.toString()));

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(child);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isDerivedFromPrimitiveType()
     * --------------------------------------------------------------------- */

    @Test
    public void isDerivedFromPrimitiveType_noTypes_throwsGeneratorException() {
        IElementDefinitionAccessor element = new IElementDefinitionAccessor() {
            @Override public Optional<String> getId() { return Optional.of("noTypes"); }
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
            // other methods not used in this test
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<Integer> getMin() { return Optional.empty(); }
            @Override public Optional<String> getMax() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        };

        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("does not have a type code assigned"));
        }
    }

    @Test
    public void isDerivedFromPrimitiveType_multipleTypes_returnsFalse() throws Exception {
        IElementDefinitionAccessor element = new IElementDefinitionAccessor() {
            @Override public Optional<String> getId() { return Optional.of("multi"); }
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(
                        new TestElementTypeRef("string"),
                        new TestElementTypeRef("boolean"));
            }
            // other methods not used
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<Integer> getMin() { return Optional.empty(); }
            @Override public Optional<String> getMax() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        };

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertFalse(result);
    }

    @Test
    public void isDerivedFromPrimitiveType_singlePrimitive_returnsTrue() throws Exception {
        // element with a single type code "string"
        IElementDefinitionAccessor element = new IElementDefinitionAccessor() {
            @Override public Optional<String> getId() { return Optional.of("single"); }
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(new TestElementTypeRef("string"));
            }
            // other methods not used
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<Integer> getMin() { return Optional.empty(); }
            @Override public Optional<String> getMax() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        };

        // Map the absolute reference "http://example.org/StructureDefinition/string" to java.lang.String
        URI stringUri = frameworkLocator.makeAbsoluteStructureDefinitionReference("string");
        frameworkLocator.map(stringUri, ClassName.bestGuess("java.lang.String"));

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertTrue(result);
    }

    @Test
    public void isDerivedFromPrimitiveType_singleNonPrimitive_returnsFalse() throws Exception {
        // element with a single type code "CustomType"
        IElementDefinitionAccessor element = new IElementDefinitionAccessor() {
            @Override public Optional<String> getId() { return Optional.of("custom"); }
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(new TestElementTypeRef("CustomType"));
            }
            // other methods not used
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<Integer> getMin() { return Optional.empty(); }
            @Override public Optional<String> getMax() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        };

        // Resolve "CustomType" to a non‑primitive class.
        URI customUri = frameworkLocator.makeAbsoluteStructureDefinitionReference("CustomType");
        frameworkLocator.map(customUri, ClassName.bestGuess("com.example.CustomType"));
        // also register a dummy StructureDefinition for the fallback path (not needed for this test
        // because determineType already returns a value).

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertFalse(result);
    }

    /* --------------------------------------------------------------------- *
     *  End of test class
     * --------------------------------------------------------------------- */
}
