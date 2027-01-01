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
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;

/**
 * Comprehensive JUnit‑4 test suite for {@link StructureDefinitionIntrospector}.
 *
 * <p>The test suite creates tiny, in‑memory stub implementations of the library interfaces
 * (instead of using a mocking framework) so that the real logic inside {@code StructureDefinitionIntrospector}
 * can be exercised.  All stubs are defined as private static classes inside this test file.</p>
 */
public class StructureDefinitionIntrospectorTest {

    private StructureDefinitionIntrospector introspector;
    private StubAccessorProvider accessorProvider;
    private StubPackageRegistry packageRegistry;
    private StubFrameworkTypeLocator frameworkTypeLocator;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        accessorProvider = new StubAccessorProvider();
        packageRegistry = new StubPackageRegistry();
        frameworkTypeLocator = new StubFrameworkTypeLocator();
        introspector = new StructureDefinitionIntrospector(accessorProvider, packageRegistry, frameworkTypeLocator);
    }

    // -------------------------------------------------------------------------
    //  getExtensionType() tests
    // -------------------------------------------------------------------------

    @Test
    public void getExtensionType_simpleExtension_fromSnapshot() throws Exception {
        // Extension with maxExtensions = "0" and maxValues = "1" → SIMPLE
        StubStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "http://example.org/StructureDefinition/simple",
                "Extension",
                Optional.of("SimpleExtension"),
                Optional.empty(),
                Optional.of(new StubSnapshot(
                        List.of(
                                new StubElement("Extension.extension", "0"),
                                new StubElement("Extension.value[x]", "1")
                        )
                )),
                Optional.empty()
        );

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.SIMPLE, result);
    }

    @Test
    public void getExtensionType_complexExtension_fromSnapshot() throws Exception {
        // Extension with maxExtensions = "*" and maxValues = "0" → COMPLEX
        StubStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "http://example.org/StructureDefinition/complex",
                "Extension",
                Optional.of("ComplexExtension"),
                Optional.empty(),
                Optional.of(new StubSnapshot(
                        List.of(
                                new StubElement("Extension.extension", "*"),
                                new StubElement("Extension.value[x]", "0")
                        )
                )),
                Optional.empty()
        );

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.COMPLEX, result);
    }

    @Test
    public void getExtensionType_nonExtension_returnsNone() throws Exception {
        StubStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "http://example.org/StructureDefinition/observation",
                "Observation",
                Optional.of("Observation"),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        ExtensionType result = introspector.getExtensionType(sd);
        assertEquals(ExtensionType.NONE, result);
    }

    @Test
    public void getExtensionType_missingSnapshotAndDifferential_throwsGeneratorException() throws Exception {
        StubStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "http://example.org/StructureDefinition/badExtension",
                "Extension",
                Optional.of("BadExtension"),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        thrown.expect(GeneratorException.class);
        thrown.expectMessage("Unable to determine extension type of StructureDefinition BadExtension");
        introspector.getExtensionType(sd);
    }

    // -------------------------------------------------------------------------
    //  getClassAnnotationForFrameworkType() tests
    // -------------------------------------------------------------------------

    @Test
    public void getClassAnnotationForFrameworkType_resourceDef() {
        TypeName tn = ClassName.get(ResourceAnnotated.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    @Test
    public void getClassAnnotationForFrameworkType_datatypeDef() {
        TypeName tn = ClassName.get(DatatypeAnnotated.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.DATATYPE, result.get());
    }

    @Test
    public void getClassAnnotationForFrameworkType_block() {
        TypeName tn = ClassName.get(BlockAnnotated.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void getClassAnnotationForFrameworkType_noAnnotation() {
        TypeName tn = ClassName.get(PlainClass.class);
        Optional<ClassAnnotation> result = introspector.getClassAnnotationForFrameworkType(tn);
        assertFalse(result.isPresent());
    }

    // -------------------------------------------------------------------------
    //  getClassAnnotation() tests
    // -------------------------------------------------------------------------

    @Test
    public void getClassAnnotation_complexExtension_returnsBlock() throws Exception {
        StubStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "http://example.org/StructureDefinition/complex",
                "Extension",
                Optional.of("ComplexExtension"),
                Optional.empty(),
                Optional.of(new StubSnapshot(
                        List.of(
                                new StubElement("Extension.extension", "*"),
                                new StubElement("Extension.value[x]", "0")
                        )
                )),
                Optional.empty()
        );

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void getClassAnnotation_simpleExtension_returnsEmpty() throws Exception {
        StubStructureDefinitionAccessor sd = new StubStructureDefinitionAccessor(
                "http://example.org/StructureDefinition/simple",
                "Extension",
                Optional.of("SimpleExtension"),
                Optional.empty(),
                Optional.of(new StubSnapshot(
                        List.of(
                                new StubElement("Extension.extension", "0"),
                                new StubElement("Extension.value[x]", "1")
                        )
                )),
                Optional.empty()
        );

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void getClassAnnotation_noneExtension_backboneElementBase_returnsBlock() throws Exception {
        // Base definition points to a BackboneElement style class
        StubStructureDefinitionAccessor base = new StubStructureDefinitionAccessor(
                "http://example.org/BaseBackbone",
                "BackboneElement",
                Optional.of("BaseBackbone"),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        packageRegistry.registerBaseDefinition("http://example.org/Derived", base);

        StubStructureDefinitionAccessor derived = new StubStructureDefinitionAccessor(
                "http://example.org/Derived",
                "Observation",
                Optional.of("DerivedObs"),
                Optional.of("http://example.org/BaseBackbone"),
                Optional.empty(),
                Optional.empty()
        );

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(derived);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.BLOCK, result.get());
    }

    @Test
    public void getClassAnnotation_noneExtension_resourceDefBase_returnsResource() throws Exception {
        // Base definition points to a class annotated with @ResourceDef
        StubStructureDefinitionAccessor base = new StubStructureDefinitionAccessor(
                "http://example.org/BaseResource",
                "Patient",
                Optional.of("BaseResource"),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        packageRegistry.registerBaseDefinition("http://example.org/Derived2", base);
        frameworkTypeLocator.mapUriToType("http://example.org/BaseResource", ClassName.get(ResourceAnnotated.class));

        StubStructureDefinitionAccessor derived = new StubStructureDefinitionAccessor(
                "http://example.org/Derived2",
                "Observation",
                Optional.of("DerivedObs2"),
                Optional.of("http://example.org/BaseResource"),
                Optional.empty(),
                Optional.empty()
        );

        Optional<ClassAnnotation> result = introspector.getClassAnnotation(derived);
        assertTrue(result.isPresent());
        assertEquals(ClassAnnotation.RESOURCE, result.get());
    }

    // -------------------------------------------------------------------------
    //  isDerivedFromPrimitiveType() tests
    // -------------------------------------------------------------------------

    @Test
    public void isDerivedFromPrimitiveType_singlePrimitive_returnsTrue() throws Exception {
        // element with one type code that resolves to a primitive type
        StubElementDefinitionAccessor elem = new StubElementDefinitionAccessor(
                "valueString",
                List.of(new StubElementTypeRef("string"))
        );
        frameworkTypeLocator.mapCodeToType("string", ClassName.get(java.lang.String.class));
        frameworkTypeLocator.registerPrimitive(ClassName.get(java.lang.String.class));

        boolean result = introspector.isDerivedFromPrimitiveType(elem);
        assertTrue(result);
    }

    @Test
    public void isDerivedFromPrimitiveType_singleNonPrimitive_returnsFalse() throws Exception {
        StubElementDefinitionAccessor elem = new StubElementDefinitionAccessor(
                "valuePatient",
                List.of(new StubElementTypeRef("Patient"))
        );
        // map to a non‑primitive class
        frameworkTypeLocator.mapCodeToType("Patient", ClassName.get("org.hl7.fhir", "Patient"));

        boolean result = introspector.isDerivedFromPrimitiveType(elem);
        assertFalse(result);
    }

    @Test
    public void isDerivedFromPrimitiveType_multipleTypes_returnsFalse() throws Exception {
        StubElementDefinitionAccessor elem = new StubElementDefinitionAccessor(
                "valueChoice",
                List.of(
                        new StubElementTypeRef("string"),
                        new StubElementTypeRef("Patient")
                )
        );
        frameworkTypeLocator.mapCodeToType("string", ClassName.get(java.lang.String.class));
        frameworkTypeLocator.mapCodeToType("Patient", ClassName.get("org.hl7.fhir", "Patient"));
        frameworkTypeLocator.registerPrimitive(ClassName.get(java.lang.String.class));

        boolean result = introspector.isDerivedFromPrimitiveType(elem);
        assertFalse(result);
    }

    @Test
    public void isDerivedFromPrimitiveType_noTypeCodes_throwsGeneratorException() throws Exception {
        StubElementDefinitionAccessor elem = new StubElementDefinitionAccessor(
                "emptyElement",
                Collections.emptyList()
        );

        thrown.expect(GeneratorException.class);
        thrown.expectMessage("does not have a type code assigned");
        introspector.isDerivedFromPrimitiveType(elem);
    }

    @Test
    public void isDerivedFromPrimitiveType_unresolvableURI_throwsGeneratorException() throws Exception {
        StubElementDefinitionAccessor elem = new StubElementDefinitionAccessor(
                "badRef",
                List.of(new StubElementTypeRef("BadReference"))
        );
        // make the locator throw URISyntaxException for this code
        frameworkTypeLocator.mapCodeToUri("BadReference", "://bad-uri");

        thrown.expect(GeneratorException.class);
        thrown.expectMessage("Unable to resolve type reference BadReference");
        introspector.isDerivedFromPrimitiveType(elem);
    }

    // -------------------------------------------------------------------------
    //  Helper stub implementations
    // -------------------------------------------------------------------------

    // Simple stub for IStructureDefinitionAccessor
    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        private final String url;
        private final String type;
        private final Optional<String> name;
        private final Optional<String> baseDefinition;
        private final Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot;
        private final Optional<IStructureDefinitionDifferentialComponentAccessor> differential;

        StubStructureDefinitionAccessor(String url,
                                       String type,
                                       Optional<String> name,
                                       Optional<String> baseDefinition,
                                       Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot,
                                       Optional<IStructureDefinitionDifferentialComponentAccessor> differential) {
            this.url = url;
            this.type = type;
            this.name = name;
            this.baseDefinition = baseDefinition;
            this.snapshot = snapshot;
            this.differential = differential;
        }

        @Override public Optional<String> getName() { return name; }
        @Override public Optional<String> getUrl() { return Optional.of(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.of(type); }
        @Override public Optional<String> getBaseDefinition() { return baseDefinition; }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return snapshot; }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return differential; }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
    }

    // Stub for snapshot component
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubSnapshot(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    // Stub for differential component (behaviour identical to snapshot for our tests)
    private static class StubDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubDifferential(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    // Stub element definition (used for extension elements and for isDerivedFromPrimitiveType tests)
    private static class StubElement implements IElementDefinitionAccessor {
        private final String id;
        private final String max;

        StubElement(String id, String max) {
            this.id = id;
            this.max = max;
        }

        @Override public Optional<String> getId() { return Optional.of(id); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.of(max); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
        @Override public Optional<String> getBase() { return Optional.empty(); }
        @Override public Optional<String> getContentReference() { return Optional.empty(); }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public Optional<String> getSliceIsConstraining() { return Optional.empty(); }
        @Override public Optional<String> getSliceDescription() { return Optional.empty(); }
        @Override public Optional<String> getSlicePattern() { return Optional.empty(); }
        @Override public Optional<String> getSliceTarget() { return Optional.empty(); }
        @Override public Optional<String> getDefaultValue() { return Optional.empty(); }
        @Override public Optional<String> getMeaningWhenMissing() { return Optional.empty(); }
        @Override public Optional<String> getOrderMeaning() { return Optional.empty(); }
        @Override public Optional<String> getIsModifier() { return Optional.empty(); }
        @Override public Optional<String> getIsSummary() { return Optional.empty(); }
        @Override public Optional<String> getIsModifierReason() { return Optional.empty(); }
        @Override public Optional<String> getIsModifierReasonCode() { return Optional.empty(); }
        @Override public Optional<String> getIsModifierReasonDisplay() { return Optional.empty(); }
    }

    // Stub for element definition used in isDerivedFromPrimitiveType()
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final String id;
        private final List<IElementTypeRefComponentAccessor> types;

        StubElementDefinitionAccessor(String id, List<IElementTypeRefComponentAccessor> types) {
            this.id = id;
            this.types = types;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return ImmutableList.copyOf(types);
        }
        // The remaining methods of IBackboneTypeAccessor are not needed for the tests
        @Override public Optional<String> getBase() { return Optional.empty(); }
        @Override public Optional<String> getContentReference() { return Optional.empty(); }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public Optional<String> getSliceIsConstraining() { return Optional.empty(); }
        @Override public Optional<String> getSliceDescription() { return Optional.empty(); }
        @Override public Optional<String> getSlicePattern() { return Optional.empty(); }
        @Override public Optional<String> getSliceTarget() { return Optional.empty(); }
        @Override public Optional<String> getDefaultValue() { return Optional.empty(); }
        @Override public Optional<String> getMeaningWhenMissing() { return Optional.empty(); }
        @Override public Optional<String> getOrderMeaning() { return Optional.empty(); }
        @Override public Optional<String> getIsModifier() { return Optional.empty(); }
        @Override public Optional<String> getIsSummary() { return Optional.empty(); }
        @Override public Optional<String> getIsModifierReason() { return Optional.empty(); }
        @Override public Optional<String> getIsModifierReasonCode() { return Optional.empty(); }
        @Override public Optional<String> getIsModifierReasonDisplay() { return Optional.empty(); }
    }

    // Stub for IElementTypeRefComponentAccessor
    private static class StubElementTypeRef implements IElementTypeRefComponentAccessor {
        private final String code;

        StubElementTypeRef(String code) {
            this.code = code;
        }

        @Override public Optional<String> getCode() { return Optional.of(code); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.of(); }
        @Override public Optional<String> getAggregation() { return Optional.empty(); }
        @Override public Optional<String> getVersioning() { return Optional.empty(); }
        @Override public Optional<String> getTargetProfile() { return Optional.empty(); }
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
    }

    // Stub AccessorProvider – only the method needed for the tests is implemented.
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            throw new UnsupportedOperationException("Not needed in this test suite");
        }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            throw new UnsupportedOperationException("Not needed in this test suite");
        }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    // Stub PackageRegistry – allows us to register a base definition for a given derived URL.
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<String, IStructureDefinitionAccessor> baseMap = new HashMap<>();

        void registerBaseDefinition(String derivedUrl, IStructureDefinitionAccessor baseAccessor) {
            baseMap.put(derivedUrl, baseAccessor);
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(File packageFile) throws PackageFileException { return null; }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            // In our tests we never request a resource directly; we resolve via base definition map.
            return Optional.empty();
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.empty();
        }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI, boolean ignoreCache) throws AmbiguousResourceURIException {
            return Optional.empty();
        }

        // Helper used by StructureDefinitionIntrospector's traversal
        public Optional<IBaseResource> resolveBase(String derivedUrl) {
            IStructureDefinitionAccessor base = baseMap.get(derivedUrl);
            if (base == null) {
                return Optional.empty();
            }
            // We don't have a real IBaseResource implementation, so we return empty.
            return Optional.empty();
        }

        // The introspector uses getUniqueResource(FhirResourceType, URI) – we forward to resolveBase
        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            // If a base definition was registered for this derived URL, we pretend the lookup succeeded.
            return resolveBase(resourceURI.toString());
        }
    }

    // Stub FrameworkTypeLocator – maps URIs and type codes to TypeName objects.
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<String, TypeName> uriToType = new HashMap<>();
        private final Map<String, TypeName> codeToType = new HashMap<>();
        private final Set<TypeName> primitiveTypes = new HashSet<>();

        // Mapping helpers used in tests
        void mapUriToType(String uri, TypeName type) { uriToType.put(uri, type); }
        void mapCodeToType(String code, TypeName type) { codeToType.put(code, type); }
        void mapCodeToUri(String code, String uri) { codeToType.put(code, ClassName.bestGuess(uri)); }
        void registerPrimitive(TypeName type) { primitiveTypes.add(type); }

        @Override public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.ofNullable(uriToType.get(resourceURI.toString()));
        }

        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException {
            return ImmutableList.of();
        }

        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException {
            return ImmutableList.of();
        }

        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() {
            return ClassName.get("org.hl7.fhir", "BackboneElement");
        }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) {
            return primitiveTypes.contains(type);
        }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            // Very naive implementation – just treat the reference as a URI string.
            return new URI(reference);
        }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return null; }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    // -------------------------------------------------------------------------
    //  Dummy classes with HAPI annotations for getClassAnnotationForFrameworkType tests
    // -------------------------------------------------------------------------

    @ResourceDef(name = "DummyResource")
    public static class ResourceAnnotated {}

    @DatatypeDef(name = "DummyDatatype")
    public static class DatatypeAnnotated {}

    @Block
    public static class BlockAnnotated {}

    public static class PlainClass {}

}
