package de.fhlintstone.fhir;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.*;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;

/**
 * Unit tests for {@link StructureDefinitionIntrospector}.
 *
 * The tests use simple hand‑crafted stub implementations of the library interfaces
 * (no mocking frameworks are used) to keep the test suite deterministic and
 * independent from external FHIR packages.
 */
public class StructureDefinitionIntrospectorTest {

    private StructureDefinitionIntrospector introspector;
    private StubAccessorProvider accessorProvider;
    private StubPackageRegistry packageRegistry;
    private StubFrameworkTypeLocator frameworkTypeLocator;

    @Before
    public void setUp() {
        accessorProvider = new StubAccessorProvider();
        packageRegistry = new StubPackageRegistry();
        frameworkTypeLocator = new StubFrameworkTypeLocator();
        introspector = new StructureDefinitionIntrospector(accessorProvider, packageRegistry,
                frameworkTypeLocator);
    }

    /* --------------------------------------------------------------------- *
     *  Helper stub implementations
     * --------------------------------------------------------------------- */

    // --------------------------------------------------------------------- //
    //  IBaseResource (empty marker interface)
    // --------------------------------------------------------------------- //
    private static class DummyBaseResource implements IBaseResource { }

    // --------------------------------------------------------------------- //
    //  IStructureDefinitionAccessor stub
    // --------------------------------------------------------------------- //
    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        private final String name;
        private final String url;
        private final String type;
        private final String baseDefinition;
        private final Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot;
        private final Optional<IStructureDefinitionDifferentialComponentAccessor> differential;

        StubStructureDefinitionAccessor(String name, String url, String type,
                                        String baseDefinition,
                                        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot,
                                        Optional<IStructureDefinitionDifferentialComponentAccessor> differential) {
            this.name = name;
            this.url = url;
            this.type = type;
            this.baseDefinition = baseDefinition;
            this.snapshot = snapshot;
            this.differential = differential;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.ofNullable(type); }
        @Override public Optional<String> getBaseDefinition() { return Optional.ofNullable(baseDefinition); }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return snapshot; }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return differential; }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
    }

    // --------------------------------------------------------------------- //
    //  Snapshot / Differential component stubs
    // --------------------------------------------------------------------- //
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;
        StubSnapshot(List<IElementDefinitionAccessor> elements) { this.elements = elements; }
        @Override public ImmutableList<IElementDefinitionAccessor> getElement() { return ImmutableList.copyOf(elements); }
    }

    private static class StubDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;
        StubDifferential(List<IElementDefinitionAccessor> elements) { this.elements = elements; }
        @Override public ImmutableList<IElementDefinitionAccessor> getElement() { return ImmutableList.copyOf(elements); }
    }

    // --------------------------------------------------------------------- //
    //  IElementDefinitionAccessor stub
    // --------------------------------------------------------------------- //
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;
        private final String max;
        private final List<IElementTypeRefComponentAccessor> types;

        StubElementDefinition(String id, String max, List<IElementTypeRefComponentAccessor> types) {
            this.id = id;
            this.max = max;
            this.types = types;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.ofNullable(max); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.copyOf(types); }
    }

    // --------------------------------------------------------------------- //
    //  IElementTypeRefComponentAccessor stub
    // --------------------------------------------------------------------- //
    private static class StubElementTypeRef implements IElementTypeRefComponentAccessor {
        private final String code;
        StubElementTypeRef(String code) { this.code = code; }
        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.of(); }
    }

    // --------------------------------------------------------------------- //
    //  IAccessorProvider stub
    // --------------------------------------------------------------------- //
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<URI, IStructureDefinitionAccessor> uriToAccessor = new HashMap<>();

        void register(URI uri, IStructureDefinitionAccessor accessor) {
            uriToAccessor.put(uri, accessor);
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            // not used in these tests
            throw new UnsupportedOperationException();
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            IStructureDefinitionAccessor acc = uriToAccessor.get(uri);
            if (acc == null) {
                throw new UnresolvableURIException("Unable to resolve " + uri);
            }
            return acc;
        }

        // The remaining methods are not needed for the exercised code paths.
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    // --------------------------------------------------------------------- //
    //  IPackageRegistry stub
    // --------------------------------------------------------------------- //
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> uriToResource = new HashMap<>();

        void register(URI uri, IBaseResource resource) {
            uriToResource.put(uri, resource);
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            IBaseResource r = uriToResource.get(resourceURI);
            return Optional.ofNullable(r);
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return getUniqueResource(resourceURI); }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    // --------------------------------------------------------------------- //
    //  IFrameworkTypeLocator stub
    // --------------------------------------------------------------------- //
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<URI, TypeName> uriToType = new HashMap<>();
        private final TypeName backboneElementType = ClassName.bestGuess(BackboneElementClass.class.getName());
        private final TypeName primitiveStringType = ClassName.bestGuess(PrimitiveStringClass.class.getName());

        void map(URI uri, TypeName type) { uriToType.put(uri, type); }

        @Override public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.ofNullable(uriToType.get(resourceURI));
        }

        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException { throw new UnsupportedOperationException(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException { throw new UnsupportedOperationException(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { throw new UnsupportedOperationException(); }
        @Override public TypeName getConfigurationType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBackboneElementType() { return backboneElementType; }
        @Override public TypeName getExtensionType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBaseType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getGenericType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getCodingType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getPropertyType() { throw new UnsupportedOperationException(); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) {
            return primitiveStringType.equals(type);
        }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return new URI(reference);
        }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { throw new UnsupportedOperationException(); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    // --------------------------------------------------------------------- //
    //  Dummy classes used for annotation detection
    // --------------------------------------------------------------------- //
    @ca.uhn.fhir.model.api.annotation.ResourceDef(name = "DummyResource")
    public static class DummyResourceClass {}

    @ca.uhn.fhir.model.api.annotation.DatatypeDef(name = "DummyDatatype")
    public static class DummyDatatypeClass {}

    @ca.uhn.fhir.model.api.annotation.Block
    public static class DummyBlockClass {}

    @ca.uhn.fhir.model.api.annotation.Block
    public static class BackboneElementClass {}

    @ca.uhn.fhir.model.api.annotation.DatatypeDef(name = "string")
    public static class PrimitiveStringClass {}

    /* --------------------------------------------------------------------- *
     *  Tests for getExtensionType(...)
     * --------------------------------------------------------------------- */

    @Test
    public void testGetExtensionType_SimpleExtension() throws Exception {
        // Extension.extension (max = 0) and Extension.value[x] (max = 1) => SIMPLE
        IElementDefinitionAccessor extElem = new StubElementDefinition("Extension.extension", "0", Collections.emptyList());
        IElementDefinitionAccessor valElem = new StubElementDefinition("Extension.value[x]", "1", Collections.emptyList());

        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElem, valElem));

        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "SimpleExt", "http://example.org/SimpleExt", "Extension",
                null,
                Optional.of(snapshot),
                Optional.empty());

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.SIMPLE, result);
    }

    @Test
    public void testGetExtensionType_ComplexExtension() throws Exception {
        // Extension.extension (max = *) and Extension.value[x] (max = 0) => COMPLEX
        IElementDefinitionAccessor extElem = new StubElementDefinition("Extension.extension", "*", Collections.emptyList());
        IElementDefinitionAccessor valElem = new StubElementDefinition("Extension.value[x]", "0", Collections.emptyList());

        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElem, valElem));

        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "ComplexExt", "http://example.org/ComplexExt", "Extension",
                null,
                Optional.of(snapshot),
                Optional.empty());

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.COMPLEX, result);
    }

    @Test
    public void testGetExtensionType_NoneWhenNotExtension() throws Exception {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "Obs", "http://example.org/Obs", "Observation",
                null,
                Optional.empty(),
                Optional.empty());

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.NONE, result);
    }

    @Test
    public void testGetExtensionType_ThrowsGeneratorExceptionWhenNoSnapshotOrDifferential() {
        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "BadExt", "http://example.org/BadExt", "Extension",
                null,
                Optional.empty(),
                Optional.empty());

        try {
            introspector.getExtensionType(sd);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to determine extension type"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getClassAnnotationForFrameworkType(...)
     * --------------------------------------------------------------------- */

    @Test
    public void testGetClassAnnotationForFrameworkType_Resource() {
        TypeName tn = ClassName.bestGuess(DummyResourceClass.class.getName());
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_Datatype() {
        TypeName tn = ClassName.bestGuess(DummyDatatypeClass.class.getName());
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.DATATYPE, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_Block() {
        TypeName tn = ClassName.bestGuess(DummyBlockClass.class.getName());
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_ClassNotFound() {
        TypeName tn = ClassName.bestGuess("non.existent.Foo");
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_NonClassName() {
        TypeName tn = TypeName.OBJECT; // not a ClassName
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getClassAnnotation(...)
     * --------------------------------------------------------------------- */

    @Test
    public void testGetClassAnnotation_ComplexExtension_ReturnsBlock() throws Exception {
        // Complex extension => BLOCK regardless of base hierarchy
        IElementDefinitionAccessor extElem = new StubElementDefinition("Extension.extension", "*", Collections.emptyList());
        IElementDefinitionAccessor valElem = new StubElementDefinition("Extension.value[x]", "0", Collections.emptyList());
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElem, valElem));

        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "ComplexExt", "http://example.org/ComplexExt", "Extension",
                null,
                Optional.of(snapshot),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotation_SimpleExtension_ReturnsEmpty() throws Exception {
        IElementDefinitionAccessor extElem = new StubElementDefinition("Extension.extension", "0", Collections.emptyList());
        IElementDefinitionAccessor valElem = new StubElementDefinition("Extension.value[x]", "1", Collections.emptyList());
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElem, valElem));

        IStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "SimpleExt", "http://example.org/SimpleExt", "Extension",
                null,
                Optional.of(snapshot),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetClassAnnotation_None_WithResourceBase() throws Exception {
        // Base definition points to a StructureDefinition that resolves to a @Resource class
        URI baseUri = new URI("http://example.org/BaseResource");
        IStructureDefinitionAccessor baseSd = new StubStructureDefinitionAccessor(
                "BaseRes", baseUri.toString(), "Observation",
                null,
                Optional.empty(),
                Optional.empty());

        // Register base resource and accessor
        DummyBaseResource baseRes = new DummyBaseResource();
        packageRegistry.register(baseUri, baseRes);
        accessorProvider.register(baseUri, baseSd);

        // Map the base URL to DummyResourceClass (annotated with @ResourceDef)
        frameworkTypeLocator.map(baseUri, ClassName.bestGuess(DummyResourceClass.class.getName()));

        // Child StructureDefinition that has no own annotation (type != Extension)
        IStructureDefinitionAccessor childSd = new StubStructureDefinitionAccessor(
                "Child", "http://example.org/Child", "Observation",
                baseUri.toString(),
                Optional.empty(),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(childSd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    @Test
    public void testGetClassAnnotation_None_WithBackboneElementBase() throws Exception {
        // Base definition resolves to a class annotated with @Block (BackboneElement)
        URI baseUri = new URI("http://example.org/BaseBackbone");
        IStructureDefinitionAccessor baseSd = new StubStructureDefinitionAccessor(
                "BaseBackbone", baseUri.toString(), "BackboneElement",
                null,
                Optional.empty(),
                Optional.empty());

        DummyBaseResource baseRes = new DummyBaseResource();
        packageRegistry.register(baseUri, baseRes);
        accessorProvider.register(baseUri, baseSd);
        frameworkTypeLocator.map(baseUri, frameworkTypeLocator.getBackboneElementType());

        IStructureDefinitionAccessor childSd = new StubStructureDefinitionAccessor(
                "ChildBackbone", "http://example.org/ChildBackbone", "BackboneElement",
                baseUri.toString(),
                Optional.empty(),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(childSd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotation_None_NoMappingReturnsEmpty() throws Exception {
        // Base definition cannot be mapped to any known framework type
        URI baseUri = new URI("http://example.org/UnmappedBase");
        IStructureDefinitionAccessor baseSd = new StubStructureDefinitionAccessor(
                "UnmappedBase", baseUri.toString(), "Observation",
                null,
                Optional.empty(),
                Optional.empty());

        DummyBaseResource baseRes = new DummyBaseResource();
        packageRegistry.register(baseUri, baseRes);
        accessorProvider.register(baseUri, baseSd);
        // No mapping added to frameworkTypeLocator

        IStructureDefinitionAccessor childSd = new StubStructureDefinitionAccessor(
                "ChildUnmapped", "http://example.org/ChildUnmapped", "Observation",
                baseUri.toString(),
                Optional.empty(),
                Optional.empty());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(childSd);
        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isDerivedFromPrimitiveType(...)
     * --------------------------------------------------------------------- */

    @Test
    public void testIsDerivedFromPrimitiveType_NoTypeCodes_Throws() {
        IElementDefinitionAccessor element = new StubElementDefinition("elem", null, Collections.emptyList());

        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("does not have a type code assigned"));
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveType_SinglePrimitive_ReturnsTrue() throws Exception {
        // Element references the FHIR string primitive
        String code = "http://hl7.org/fhir/StructureDefinition/string";
        IElementTypeRefComponentAccessor typeRef = new StubElementTypeRef(code);
        IElementDefinitionAccessor element = new StubElementDefinition("elem", null, Collections.singletonList(typeRef));

        // Map the absolute reference to PrimitiveStringClass (annotated with @DatatypeDef)
        URI refUri = frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(code);
        frameworkTypeLocator.map(refUri, ClassName.bestGuess(PrimitiveStringClass.class.getName()));

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertTrue(result);
    }

    @Test
    public void testIsDerivedFromPrimitiveType_SingleNonPrimitive_ReturnsFalse() throws Exception {
        String code = "http://example.org/StructureDefinition/NonPrimitive";
        IElementTypeRefComponentAccessor typeRef = new StubElementTypeRef(code);
        IElementDefinitionAccessor element = new StubElementDefinition("elem", null, Collections.singletonList(typeRef));

        // No mapping in frameworkTypeLocator => fallback to base hierarchy
        // Create a base StructureDefinition that resolves to a primitive
        URI baseUri = new URI("http://example.org/BasePrimitive");
        IStructureDefinitionAccessor baseSd = new StubStructureDefinitionAccessor(
                "BasePrim", baseUri.toString(), "string",
                null,
                Optional.empty(),
                Optional.empty());

        DummyBaseResource baseRes = new DummyBaseResource();
        packageRegistry.register(baseUri, baseRes);
        accessorProvider.register(baseUri, baseSd);
        frameworkTypeLocator.map(baseUri, ClassName.bestGuess(PrimitiveStringClass.class.getName()));

        // The unknown type points to the base definition via baseDefinition field
        IStructureDefinitionAccessor unknownSd = new StubStructureDefinitionAccessor(
                "Unknown", code, "Extension",
                baseUri.toString(),
                Optional.empty(),
                Optional.empty());

        // Register accessor for the unknown URI (used when fallback attempts to resolve)
        URI unknownUri = new URI(code);
        accessorProvider.register(unknownUri, unknownSd);

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertTrue(result);
    }

    @Test
    public void testIsDerivedFromPrimitiveType_MultipleTypes_ReturnsFalse() throws Exception {
        IElementTypeRefComponentAccessor t1 = new StubElementTypeRef("http://hl7.org/fhir/StructureDefinition/string");
        IElementTypeRefComponentAccessor t2 = new StubElementTypeRef("http://hl7.org/fhir/StructureDefinition/boolean");
        IElementDefinitionAccessor element = new StubElementDefinition("elem", null, Arrays.asList(t1, t2));

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertFalse(result);
    }

    @Test
    public void testIsDerivedFromPrimitiveType_UnresolvableURI_ThrowsGeneratorException() {
        String code = "http://example.org/bad/uri";
        IElementTypeRefComponentAccessor typeRef = new StubElementTypeRef(code);
        IElementDefinitionAccessor element = new StubElementDefinition("elem", null, Collections.singletonList(typeRef));

        // frameworkTypeLocator.makeAbsoluteStructureDefinitionReference will succeed,
        // but determineType will return empty and accessorProvider will throw UnresolvableURIException
        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to resolve type reference"));
            assertTrue(e.getCause() instanceof UnresolvableURIException);
        }
    }

    /* --------------------------------------------------------------------- *
     *  End of test class
     * --------------------------------------------------------------------- */
}
