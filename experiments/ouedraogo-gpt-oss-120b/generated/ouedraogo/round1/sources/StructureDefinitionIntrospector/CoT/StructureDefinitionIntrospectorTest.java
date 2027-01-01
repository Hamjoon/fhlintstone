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
import static org.hamcrest.Matchers.*;

public class StructureDefinitionIntrospectorTest {

    /* ----------------------------------------------------------------------
     *  Helper / stub implementations
     * ---------------------------------------------------------------------- */

    /** Minimal stub for {@link IElementTypeRefComponentAccessor}. */
    private static class StubElementTypeRef implements IElementTypeRefComponentAccessor {
        private final String code;

        StubElementTypeRef(String code) { this.code = code; }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.of(); }
        // methods from IElementAccessor (super‑interface) – not needed for the tests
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

    /** Minimal stub for snapshot / differential component (both expose the same API). */
    private static class StubStructureDefinitionComponent implements IStructureDefinitionSnapshotComponentAccessor,
            IStructureDefinitionDifferentialComponentAccessor {

        private final List<IElementDefinitionAccessor> elements;

        StubStructureDefinitionComponent(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    /** Minimal stub for {@link IStructureDefinitionAccessor}. */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String name;
        private final String url;
        private final String type;               // e.g. "Extension" or "Observation"
        private final String baseDefinition;     // may be null
        private final StubStructureDefinitionComponent snapshot;
        private final StubStructureDefinitionComponent differential;

        StubStructureDefinition(String name,
                                String url,
                                String type,
                                String baseDefinition,
                                StubStructureDefinitionComponent snapshot,
                                StubStructureDefinitionComponent differential) {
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
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() {
            return Optional.ofNullable(snapshot);
        }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() {
            return Optional.ofNullable(differential);
        }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
    }

    /** Stub for {@link IFrameworkTypeLocator}. Only the methods used by the tests are implemented. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<URI, TypeName> uriToType = new HashMap<>();
        private final Set<TypeName> primitiveDerived = new HashSet<>();
        private final TypeName backboneElementType = ClassName.get("dummy.pkg", "BackboneElement");

        void map(URI uri, TypeName type) { uriToType.put(uri, type); }
        void markDerivedFromPrimitive(TypeName type) { primitiveDerived.add(type); }

        @Override public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.ofNullable(uriToType.get(resourceURI));
        }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return null; }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element,
                                                                              java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return null; }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return backboneElementType; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) {
            return primitiveDerived.contains(type);
        }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return new URI("http://example.org/fhir/StructureDefinition/" + reference);
        }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return null; }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub for {@link IAccessorProvider}. Only the method needed for the tests is implemented. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<URI, IStructureDefinitionAccessor> uriToAccessor = new HashMap<>();

        void register(URI uri, IStructureDefinitionAccessor accessor) {
            uriToAccessor.put(uri, accessor);
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return null; }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            IStructureDefinitionAccessor acc = uriToAccessor.get(uri);
            if (acc == null) {
                throw new UnresolvableURIException("URI not known: " + uri);
            }
            return acc;
        }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return null; }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    /** Stub for {@link IPackageRegistry}. Only the method used by the introspector is needed. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> uriToResource = new HashMap<>();

        void register(URI uri, IBaseResource resource) {
            uriToResource.put(uri, resource);
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(uriToResource.get(resourceURI));
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(uriToResource.get(resourceURI));
        }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return null; }
    }

    /** Dummy framework classes used for annotation tests. */
    @ca.uhn.fhir.model.api.annotation.ResourceDef(name = "Dummy")
    public static class DummyResource {}

    @ca.uhn.fhir.model.api.annotation.DatatypeDef(name = "Dummy")
    public static class DummyDatatype {}

    @ca.uhn.fhir.model.api.annotation.Block()
    public static class DummyBlock {}

    /* ----------------------------------------------------------------------
     *  Test cases for getExtensionType(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetExtensionTypeSimple() throws Exception {
        // Extension.extension max = "0", Extension.value[x] max = "1"  -> SIMPLE
        IElementDefinitionAccessor extElement = new StubElementDefinition(
                "Extension.extension", "0", Collections.emptyList());
        IElementDefinitionAccessor valueElement = new StubElementDefinition(
                "Extension.value[x]", "1", Collections.emptyList());

        StubStructureDefinitionComponent snapshot = new StubStructureDefinitionComponent(
                List.of(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "SimpleExt", "http://example.org/StructureDefinition/SimpleExt",
                "Extension", null, snapshot, null);

        StructureDefinitionIntrospector introspector = createIntrospector();

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.SIMPLE, result);
    }

    @Test
    public void testGetExtensionTypeComplex() throws Exception {
        // Extension.extension max = "*", Extension.value[x] max = "0"  -> COMPLEX
        IElementDefinitionAccessor extElement = new StubElementDefinition(
                "Extension.extension", "*", Collections.emptyList());
        IElementDefinitionAccessor valueElement = new StubElementDefinition(
                "Extension.value[x]", "0", Collections.emptyList());

        StubStructureDefinitionComponent snapshot = new StubStructureDefinitionComponent(
                List.of(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "ComplexExt", "http://example.org/StructureDefinition/ComplexExt",
                "Extension", null, snapshot, null);

        StructureDefinitionIntrospector introspector = createIntrospector();

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.COMPLEX, result);
    }

    @Test
    public void testGetExtensionTypeNone() throws Exception {
        // Non‑Extension type should yield NONE regardless of snapshot/differential.
        StubStructureDefinition sd = new StubStructureDefinition(
                "Obs", "http://example.org/StructureDefinition/Obs",
                "Observation", null, null, null);

        StructureDefinitionIntrospector introspector = createIntrospector();

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.NONE, result);
    }

    @Test
    public void testGetExtensionTypeMissingSnapshotAndDifferentialThrows() {
        // Extension type but neither snapshot nor differential -> GeneratorException
        StubStructureDefinition sd = new StubStructureDefinition(
                "BadExt", "http://example.org/StructureDefinition/BadExt",
                "Extension", null, null, null);

        StructureDefinitionIntrospector introspector = createIntrospector();

        try {
            introspector.getExtensionType(sd);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to determine extension type"));
        }
    }

    @Test
    public void testGetExtensionTypeInvalidMaxCombinationThrows() {
        // Both max values non‑zero/non‑* (e.g. "1" & "1") -> IllegalStateException wrapped in GeneratorException
        IElementDefinitionAccessor extElement = new StubElementDefinition(
                "Extension.extension", "1", Collections.emptyList());
        IElementDefinitionAccessor valueElement = new StubElementDefinition(
                "Extension.value[x]", "1", Collections.emptyList());

        StubStructureDefinitionComponent snapshot = new StubStructureDefinitionComponent(
                List.of(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "InvalidExt", "http://example.org/StructureDefinition/InvalidExt",
                "Extension", null, snapshot, null);

        StructureDefinitionIntrospector introspector = createIntrospector();

        try {
            introspector.getExtensionType(sd);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            // The cause should be IllegalStateException from mapMaxValuesToExtensionType
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertThat(e.getCause().getMessage(), containsString("Unable to determine whether extension"));
        }
    }

    /* ----------------------------------------------------------------------
     *  Test cases for getClassAnnotationForFrameworkType(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassAnnotationForFrameworkTypeResource() {
        TypeName tn = ClassName.get(DummyResource.class);
        StructureDefinitionIntrospector introspector = createIntrospector();
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeDatatype() {
        TypeName tn = ClassName.get(DummyDatatype.class);
        StructureDefinitionIntrospector introspector = createIntrospector();
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.DATATYPE, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeBlock() {
        TypeName tn = ClassName.get(DummyBlock.class);
        StructureDefinitionIntrospector introspector = createIntrospector();
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeClassNotFound() {
        // Use a made‑up class name – Class.forName will throw ClassNotFoundException,
        // the method should return Optional.empty().
        TypeName tn = ClassName.get("non.existing", "MissingClass");
        StructureDefinitionIntrospector introspector = createIntrospector();
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Test cases for getClassAnnotation(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassAnnotationComplexExtensionReturnsBlock() throws Exception {
        // Build a complex extension (value max = "0")
        IElementDefinitionAccessor extElement = new StubElementDefinition(
                "Extension.extension", "*", Collections.emptyList());
        IElementDefinitionAccessor valueElement = new StubElementDefinition(
                "Extension.value[x]", "0", Collections.emptyList());

        StubStructureDefinitionComponent snapshot = new StubStructureDefinitionComponent(
                List.of(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "ComplexExt", "http://example.org/StructureDefinition/ComplexExt",
                "Extension", null, snapshot, null);

        StructureDefinitionIntrospector introspector = createIntrospector();

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotationSimpleExtensionReturnsEmpty() throws Exception {
        // Simple extension – should result in Optional.empty()
        IElementDefinitionAccessor extElement = new StubElementDefinition(
                "Extension.extension", "0", Collections.emptyList());
        IElementDefinitionAccessor valueElement = new StubElementDefinition(
                "Extension.value[x]", "1", Collections.emptyList());

        StubStructureDefinitionComponent snapshot = new StubStructureDefinitionComponent(
                List.of(extElement, valueElement));

        StubStructureDefinition sd = new StubStructureDefinition(
                "SimpleExt", "http://example.org/StructureDefinition/SimpleExt",
                "Extension", null, snapshot, null);

        StructureDefinitionIntrospector introspector = createIntrospector();

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetClassAnnotationNonExtensionInheritsBackboneBlock() throws Exception {
        // Non‑extension StructureDefinition whose base definition resolves to the backbone element type.
        // The stub framework locator will map the base URI to backboneElementType.
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator();
        TypeName backboneType = frameworkLocator.getBackboneElementType();
        URI baseUri = new URI("http://example.org/BaseDef");
        frameworkLocator.map(baseUri, backboneType);

        // Base definition resource (empty – we only need the accessor to return its URL)
        StubStructureDefinition baseSd = new StubStructureDefinition(
                "Base", baseUri.toString(), "BackboneElement", null, null, null);
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(baseUri, baseSd);

        StubPackageRegistry packageRegistry = new StubPackageRegistry();
        packageRegistry.register(baseUri, null); // resource placeholder

        StructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector(
                accessorProvider, packageRegistry, frameworkLocator);

        // The StructureDefinition under test points to the above base definition.
        StubStructureDefinition sd = new StubStructureDefinition(
                "Derived", "http://example.org/Derived", "Observation",
                baseUri.toString(), null, null);

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void testGetClassAnnotationNonExtensionInheritsResourceAnnotation() throws Exception {
        // Base definition maps to a class annotated with @ResourceDef.
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator();
        TypeName resourceType = ClassName.get(DummyResource.class);
        URI baseUri = new URI("http://example.org/BaseRes");
        frameworkLocator.map(baseUri, resourceType);

        StubStructureDefinition baseSd = new StubStructureDefinition(
                "BaseRes", baseUri.toString(), "Observation", null, null, null);
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(baseUri, baseSd);

        StubPackageRegistry packageRegistry = new StubPackageRegistry();
        packageRegistry.register(baseUri, null);

        StructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector(
                accessorProvider, packageRegistry, frameworkLocator);

        StubStructureDefinition sd = new StubStructureDefinition(
                "DerivedRes", "http://example.org/DerivedRes", "Observation",
                baseUri.toString(), null, null);

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    /* ----------------------------------------------------------------------
     *  Test cases for isDerivedFromPrimitiveType(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsDerivedFromPrimitiveTypeSinglePrimitive() throws Exception {
        // Element with a single type code that resolves to a primitive-derived type.
        IElementTypeRefComponentAccessor typeRef = new StubElementTypeRef("string");
        IElementDefinitionAccessor element = new StubElementDefinition(
                "valueString", null, List.of(typeRef));

        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator();
        // map the absolute reference "http://example.org/fhir/StructureDefinition/string"
        // to a TypeName that we mark as primitive‑derived.
        URI absoluteRef = new URI("http://example.org/fhir/StructureDefinition/string");
        TypeName stringType = ClassName.get("java.lang", "String");
        frameworkLocator.map(absoluteRef, stringType);
        frameworkLocator.markDerivedFromPrimitive(stringType);

        StructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector(
                new StubAccessorProvider(), new StubPackageRegistry(), frameworkLocator);

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertTrue(result);
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeNoTypeCodeThrows() {
        // Element with empty type list → GeneratorException
        IElementDefinitionAccessor element = new StubElementDefinition(
                "noType", null, Collections.emptyList());

        StructureDefinitionIntrospector introspector = createIntrospector();

        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected GeneratorException");
        } catch (GeneratorException e) {
            assertThat(e.getMessage(), containsString("does not have a type code assigned"));
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeMultipleTypesReturnsFalse() throws Exception {
        // Element with more than one type code – should return false (no exception)
        IElementTypeRefComponentAccessor t1 = new StubElementTypeRef("string");
        IElementTypeRefComponentAccessor t2 = new StubElementTypeRef("integer");
        IElementDefinitionAccessor element = new StubElementDefinition(
                "multi", null, List.of(t1, t2));

        StructureDefinitionIntrospector introspector = createIntrospector();

        boolean result = introspector.isDerivedFromPrimitiveType(element);
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     *  Helper to create a default introspector (no special stub configuration)
     * ---------------------------------------------------------------------- */
    private StructureDefinitionIntrospector createIntrospector() {
        return new StructureDefinitionIntrospector(
                new StubAccessorProvider(),
                new StubPackageRegistry(),
                new StubFrameworkTypeLocator());
    }
}
