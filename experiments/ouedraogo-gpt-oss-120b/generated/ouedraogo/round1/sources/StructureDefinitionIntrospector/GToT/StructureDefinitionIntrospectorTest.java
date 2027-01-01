package de.fhlintstone.fhir;
import de.fhlintstone.accessors.implementations.IMappedType;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.*;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.*;

public class StructureDefinitionIntrospectorTest {

    /* -----------------------------------------------------------------------
     *  Helper stub implementations
     * ---------------------------------------------------------------------*/

    /** Minimal stub for {@link IElementTypeRefComponentAccessor}. */
    private static class StubElementTypeRef implements IElementTypeRefComponentAccessor {
        private final String code;

        StubElementTypeRef(String code) {
            this.code = code;
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.of(); }
        // methods from IElementAccessor (super‑interface) are not used in the tests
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

    /** Minimal stub for {@link IElementDefinitionAccessor}. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;
        private final String max;

        StubElementDefinition(String id, String max) {
            this.id = id;
            this.max = max;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getMax() { return Optional.ofNullable(max); }

        // The rest are not required for the current tests
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    /** Minimal stub for {@link IStructureDefinitionSnapshotComponentAccessor}. */
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubSnapshot(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    /** Minimal stub for {@link IStructureDefinitionDifferentialComponentAccessor}. */
    private static class StubDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubDifferential(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    /** Minimal stub for {@link IStructureDefinitionAccessor}. */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String url;
        private final String type;
        private final String name;
        private final Optional<StubSnapshot> snapshot;
        private final Optional<StubDifferential> differential;
        private final Optional<String> baseDefinition;

        StubStructureDefinition(String url, String type, String name,
                                Optional<StubSnapshot> snapshot,
                                Optional<StubDifferential> differential,
                                Optional<String> baseDefinition) {
            this.url = url;
            this.type = type;
            this.name = name;
            this.snapshot = snapshot;
            this.differential = differential;
            this.baseDefinition = baseDefinition;
        }

        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getType() { return Optional.ofNullable(type); }
        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getBaseDefinition() { return baseDefinition; }
        @Override public Optional<StubSnapshot> getSnapshot() { return snapshot; }
        @Override public Optional<StubDifferential> getDifferential() { return differential; }

        // Unused methods – return empty defaults
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
    }

    /** Stub for {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<URI, TypeName> uriToType = new HashMap<>();
        private final TypeName backboneElementType = ClassName.get("testpkg", "BackboneElement");
        private final TypeName primitiveType = ClassName.get("java.lang", "String");

        void map(URI uri, TypeName type) {
            uriToType.put(uri, type);
        }

        @Override public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.ofNullable(uriToType.get(resourceURI));
        }

        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return new URI(reference);
        }

        @Override public boolean isDerivedFromPrimitiveType(TypeName type) {
            // Treat any type named "String" as primitive for the purpose of the test
            return type.equals(primitiveType);
        }

        @Override public TypeName getBackboneElementType() { return backboneElementType; }

        // The remaining methods are not needed for the tests – provide dummy implementations
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return ImmutableList.of(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return primitiveType; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return null; }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub for {@link IAccessorProvider}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<URI, IStructureDefinitionAccessor> uriToSd = new HashMap<>();

        void register(URI uri, IStructureDefinitionAccessor sd) {
            uriToSd.put(uri, sd);
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return null; }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            IStructureDefinitionAccessor sd = uriToSd.get(uri);
            if (sd == null) {
                throw new UnresolvableURIException("URI not known to stub: " + uri);
            }
            return sd;
        }

        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return null; }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    /** Stub for {@link IPackageRegistry}. Returns empty for any lookup. */
    private static class StubPackageRegistry implements IPackageRegistry {
        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) { return Optional.empty(); }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) { return Optional.empty(); }
    }

    /* -----------------------------------------------------------------------
     *  Test cases for public methods
     * ---------------------------------------------------------------------*/

    /** Helper to create a StructureDefinitionIntrospector with stub collaborators. */
    private StructureDefinitionIntrospector createIntrospector(StubAccessorProvider accessorProvider,
                                                              StubFrameworkTypeLocator frameworkLocator) {
        return new StructureDefinitionIntrospector(accessorProvider,
                                                   new StubPackageRegistry(),
                                                   frameworkLocator);
    }

    /* --------------------------- getExtensionType -------------------------- */

    @Test
    public void testGetExtensionType_NoneWhenNotExtension() throws Exception {
        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/NonExtension", "Observation", "Obs", Optional.empty(),
                Optional.empty(), Optional.empty());

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.NONE, result);
    }

    @Test
    public void testGetExtensionType_SimpleFromSnapshot() throws Exception {
        // Elements required for a SIMPLE extension: maxExtension = "0", maxValue = "1"
        StubElementDefinition extElement = new StubElementDefinition("Extension.extension", "0");
        StubElementDefinition valueElement = new StubElementDefinition("Extension.value[x]", "1");
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/SimpleExt", "Extension", "SimpleExt",
                Optional.of(snapshot), Optional.empty(), Optional.empty());

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.SIMPLE, result);
    }

    @Test
    public void testGetExtensionType_ComplexFromSnapshot() throws Exception {
        // Complex: maxExtension = "*", maxValue = "0"
        StubElementDefinition extElement = new StubElementDefinition("Extension.extension", "*");
        StubElementDefinition valueElement = new StubElementDefinition("Extension.value[x]", "0");
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/ComplexExt", "Extension", "ComplexExt",
                Optional.of(snapshot), Optional.empty(), Optional.empty());

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.COMPLEX, result);
    }

    @Test(expected = GeneratorException.class)
    public void testGetExtensionType_ThrowsWhenNoSnapshotOrDifferential() throws Exception {
        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/BadExt", "Extension", "BadExt",
                Optional.empty(), Optional.empty(), Optional.empty());

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        // Should raise GeneratorException wrapped around IllegalArgumentException
        introspector.getExtensionType(sd);
    }

    @Test(expected = GeneratorException.class)
    public void testGetExtensionType_ThrowsWhenMissingRequiredElements() throws Exception {
        // Snapshot missing the required "Extension.value[x]" element
        StubElementDefinition extElement = new StubElementDefinition("Extension.extension", "0");
        StubSnapshot snapshot = new StubSnapshot(Collections.singletonList(extElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/IncompleteExt", "Extension", "IncompleteExt",
                Optional.of(snapshot), Optional.empty(), Optional.empty());

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        introspector.getExtensionType(sd);
    }

    /* ------------------- getClassAnnotationForFrameworkType ---------------- */

    // Helper classes with the required annotations
    @ca.uhn.fhir.model.api.annotation.ResourceDef
    public static class AnnotatedResource {}

    @ca.uhn.fhir.model.api.annotation.DatatypeDef
    public static class AnnotatedDatatype {}

    @ca.uhn.fhir.model.api.annotation.Block
    public static class AnnotatedBlock {}

    @Test
    public void testGetClassAnnotationForFrameworkType_Resource() {
        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        TypeName tn = ClassName.get(AnnotatedResource.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_Datatype() {
        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        TypeName tn = ClassName.get(AnnotatedDatatype.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.DATATYPE, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_Block() {
        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        TypeName tn = ClassName.get(AnnotatedBlock.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_NoAnnotation() {
        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        TypeName tn = ClassName.get("java.lang", "String"); // no FHIR annotation
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetClassAnnotationForFrameworkType_UnloadableClass() {
        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        // Use a class name that does not exist
        TypeName tn = ClassName.get("non.existent", "FooBar");
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    /* -------------------------- getClassAnnotation -------------------------- */

    @Test
    public void testGetClassAnnotation_ComplexExtensionReturnsBlock() throws Exception {
        // Build a StructureDefinition that is an Extension with Complex type
        StubElementDefinition extElement = new StubElementDefinition("Extension.extension", "*");
        StubElementDefinition valueElement = new StubElementDefinition("Extension.value[x]", "0");
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/ComplexExt", "Extension", "ComplexExt",
                Optional.of(snapshot), Optional.empty(), Optional.empty());

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotation_SimpleExtensionReturnsEmpty() throws Exception {
        // Simple extension – should return empty Optional
        StubElementDefinition extElement = new StubElementDefinition("Extension.extension", "0");
        StubElementDefinition valueElement = new StubElementDefinition("Extension.value[x]", "1");
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/SimpleExt", "Extension", "SimpleExt",
                Optional.of(snapshot), Optional.empty(), Optional.empty());

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetClassAnnotation_NoneExtension_InheritsAnnotationFromFramework() throws Exception {
        // Non‑extension StructureDefinition whose base definition resolves to a Resource class
        StubStructureDefinition baseSd = new StubStructureDefinition(
                "http://example.org/BaseResource", "Observation", "BaseResource",
                Optional.empty(), Optional.empty(), Optional.empty());

        // Register the base URI in the framework locator
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        locator.map(new URI("http://example.org/BaseResource"), ClassName.get(AnnotatedResource.class));

        // The child StructureDefinition points to the base definition
        StubStructureDefinition childSd = new StubStructureDefinition(
                "http://example.org/Child", "Observation", "Child",
                Optional.empty(), Optional.empty(),
                Optional.of("http://example.org/BaseResource"));

        // Stub accessor provider must be able to resolve the base URI
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(new URI("http://example.org/BaseResource"), baseSd);

        StructureDefinitionIntrospector introspector = createIntrospector(accessorProvider, locator);

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(childSd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    @Test
    public void testGetClassAnnotation_NoneExtension_BackboneElementReturnsBlock() throws Exception {
        // Base definition resolves to BackboneElement (treated specially)
        StubStructureDefinition baseSd = new StubStructureDefinition(
                "http://example.org/BaseBackbone", "BackboneElement", "BaseBackbone",
                Optional.empty(), Optional.empty(), Optional.empty());

        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        locator.map(new URI("http://example.org/BaseBackbone"), locator.getBackboneElementType());

        StubStructureDefinition childSd = new StubStructureDefinition(
                "http://example.org/ChildBackbone", "BackboneElement", "ChildBackbone",
                Optional.empty(), Optional.empty(),
                Optional.of("http://example.org/BaseBackbone"));

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(new URI("http://example.org/BaseBackbone"), baseSd);

        StructureDefinitionIntrospector introspector = createIntrospector(accessorProvider, locator);

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(childSd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test(expected = GeneratorException.class)
    public void testGetClassAnnotation_AmbiguousBaseDefinitionThrows() throws Exception {
        // Simulate ambiguous base definition by making the package registry throw
        // the exception. We achieve this by creating a custom PackageRegistry stub.
        class AmbiguousPackageRegistry extends StubPackageRegistry {
            @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
                throw new AmbiguousResourceURIException(resourceURI);
            }
        }

        StubStructureDefinition sd = new StubStructureDefinition(
                "http://example.org/Bad", "Observation", "Bad",
                Optional.empty(), Optional.empty(),
                Optional.of("http://example.org/AmbiguousBase"));

        StructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector(
                new StubAccessorProvider(),
                new AmbiguousPackageRegistry(),
                new StubFrameworkTypeLocator());

        introspector.getClassAnnotation(sd);
    }

    /* ---------------------- isDerivedFromPrimitiveType --------------------- */

    @Test(expected = GeneratorException.class)
    public void testIsDerivedFromPrimitiveType_NoTypeCodesThrows() throws Exception {
        IElementDefinitionAccessor element = new StubElementDefinition(null, null) {
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(); // empty list -> no type codes
            }
        };

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        introspector.isDerivedFromPrimitiveType(element);
    }

    @Test
    public void testIsDerivedFromPrimitiveType_SinglePrimitiveReturnsTrue() throws Exception {
        // Element with a single type code that resolves to a primitive type (String)
        StubElementTypeRef typeRef = new StubElementTypeRef("http://hl7.org/fhir/StructureDefinition/string");
        IElementDefinitionAccessor element = new StubElementDefinition(null, null) {
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(typeRef);
            }
        };

        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        locator.map(new URI("http://hl7.org/fhir/StructureDefinition/string"),
                    ClassName.get("java.lang", "String")); // primitive

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        locator);

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertTrue(result);
    }

    @Test
    public void testIsDerivedFromPrimitiveType_SingleNonPrimitiveFallsBackToHierarchy() throws Exception {
        // Type code points to a non‑primitive StructureDefinition whose base is a primitive
        StubElementTypeRef typeRef = new StubElementTypeRef("http://example.org/NonPrim");

        // Non‑primitive StructureDefinition (no snapshot/differential needed for this test)
        StubStructureDefinition nonPrimSd = new StubStructureDefinition(
                "http://example.org/NonPrim", "StructureDefinition", "NonPrim",
                Optional.empty(), Optional.empty(),
                Optional.of("http://example.org/BasePrim"));

        // Base primitive StructureDefinition
        StubStructureDefinition basePrimSd = new StubStructureDefinition(
                "http://example.org/BasePrim", "StructureDefinition", "BasePrim",
                Optional.empty(), Optional.empty(),
                Optional.empty());

        // Register base primitive type in framework locator
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        locator.map(new URI("http://example.org/BasePrim"),
                    ClassName.get("java.lang", "String")); // primitive

        // Register StructureDefinitions in accessor provider
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(new URI("http://example.org/NonPrim"), nonPrimSd);
        accessorProvider.register(new URI("http://example.org/BasePrim"), basePrimSd);

        IElementDefinitionAccessor element = new StubElementDefinition(null, null) {
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(typeRef);
            }
        };

        StructureDefinitionIntrospector introspector = createIntrospector(accessorProvider, locator);

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertTrue(result);
    }

    @Test
    public void testIsDerivedFromPrimitiveType_MultipleTypesReturnsFalse() throws Exception {
        StubElementTypeRef t1 = new StubElementTypeRef("http://example.org/Type1");
        StubElementTypeRef t2 = new StubElementTypeRef("http://example.org/Type2");

        IElementDefinitionAccessor element = new StubElementDefinition(null, null) {
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(t1, t2);
            }
        };

        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertFalse(result);
    }

    @Test(expected = GeneratorException.class)
    public void testIsDerivedFromPrimitiveType_UnresolvableReferenceThrows() throws Exception {
        StubElementTypeRef badRef = new StubElementTypeRef("http://example.org/Unknown");

        IElementDefinitionAccessor element = new StubElementDefinition(null, null) {
            @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
                return ImmutableList.of(badRef);
            }
        };

        // Accessor provider that does not know the URI -> will throw UnresolvableURIException
        StructureDefinitionIntrospector introspector = createIntrospector(new StubAccessorProvider(),
                                                                        new StubFrameworkTypeLocator());

        introspector.isDerivedFromPrimitiveType(element);
    }
}
