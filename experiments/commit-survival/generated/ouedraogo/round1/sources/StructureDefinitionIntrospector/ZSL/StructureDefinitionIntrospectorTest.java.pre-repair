/*
 * Tests for de.fhlintstone.fhir.StructureDefinitionIntrospector
 */
package de.fhlintstone.fhir;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.lang.reflect.ParameterizedType;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Answers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive tests for {@link StructureDefinitionIntrospector}.
 */
public class StructureDefinitionIntrospectorTest {

    private static final String DERIVED_URL = "http://example.org/fhir/StructureDefinition/DerivedType";
    private static final String BASE_URL = "http://example.org/fhir/StructureDefinition/BaseType";
    private static final String EXTENSION_URL = "http://example.org/fhir/StructureDefinition/MyExtension";

    private IAccessorProvider accessorProvider;
    private IPackageRegistry packageRegistry;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private StructureDefinitionIntrospector introspector;

    @Before
    public void setUp() {
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.introspector = new StructureDefinitionIntrospector(
                this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // test fixtures (framework classes carrying HAPI FHIR annotations)
    // ------------------------------------------------------------------

    @ResourceDef(name = "TestResource")
    private static class TestResource {
        // fixture only
    }

    @DatatypeDef(name = "TestDatatype")
    private static class TestDatatype {
        // fixture only
    }

    @Block
    private static class TestBlock {
        // fixture only
    }

    // ------------------------------------------------------------------
    // getExtensionType(...)
    // ------------------------------------------------------------------

    @Test
    public void getExtensionTypeReturnsNoneForNonExtensionType() throws Exception {
        final var accessor = mockStructureDefinition(
                "SomeComplexType", "http://example.org/fhir/StructureDefinition/SomeComplexType", "ComplexType");

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.NONE));
    }

    @Test
    public void getExtensionTypeFailsWhenUrlIsMissing() throws Exception {
        final var accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.empty());
        Mockito.when(accessor.getType()).thenReturn(Optional.of("Extension"));

        assertFails("Unable to determine URL of StructureDefinition",
                () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeFailsWhenTypeIsMissing() throws Exception {
        final var accessor = mockStructureDefinition(
                "UnknownType", "http://example.org/fhir/StructureDefinition/UnknownType", null);

        assertFails("Unable to determine type of StructureDefinition",
                () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeReturnsSimpleExtensionFromSnapshot() throws Exception {
        final var accessor = mockExtension("SimpleExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "0"),
                mockElement("Extension.value[x]", "1"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.SIMPLE));
    }

    @Test
    public void getExtensionTypeReturnsComplexExtensionFromSnapshot() throws Exception {
        final var accessor = mockExtension("ComplexExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "*"),
                mockElement("Extension.value[x]", "0"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.COMPLEX));
    }

    @Test
    public void getExtensionTypeFailsForAmbiguousMaxValuesInSnapshot() throws Exception {
        final var accessor = mockExtension("AmbiguousExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "1"),
                mockElement("Extension.value[x]", "1"))));

        assertFails("Unable to determine whether extension " + EXTENSION_URL + " is simple or complex",
                () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeFailsForEmptySnapshot() throws Exception {
        final var accessor = mockExtension("EmptySnapshotExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot()));

        assertFails("has empty snapshot", () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeFailsWhenExtensionElementIsMissingInSnapshot() throws Exception {
        final var accessor = mockExtension("NoExtensionElementExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.value[x]", "1"))));

        assertFails("Extension.extension is missing in StructureDefinition",
                () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeFailsWhenValueElementIsMissingInSnapshot() throws Exception {
        final var accessor = mockExtension("NoValueElementExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "0"))));

        assertFails("Extension.value[x] is missing in StructureDefinition",
                () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeReturnsSimpleExtensionFromDifferential() throws Exception {
        final var accessor = mockExtension("SimpleDifferentialExtension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(mockDifferential(
                mockElement("Extension.extension", "0"),
                mockElement("Extension.value[x]", "1"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.SIMPLE));
    }

    @Test
    public void getExtensionTypeReturnsComplexExtensionFromDifferential() throws Exception {
        final var accessor = mockExtension("ComplexDifferentialExtension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(mockDifferential(
                mockElement("Extension.extension", "*"),
                mockElement("Extension.value[x]", "0"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.COMPLEX));
    }

    @Test
    public void getExtensionTypeUsesDefaultMaxForMissingExtensionElementInDifferential() throws Exception {
        final var accessor = mockExtension("DefaultExtensionMaxExtension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(mockDifferential(
                mockElement("Extension.value[x]", "0"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.COMPLEX));
    }

    @Test
    public void getExtensionTypeUsesDefaultMaxForMissingValueElementInDifferential() throws Exception {
        final var accessor = mockExtension("DefaultExtensionValueExtension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(mockDifferential(
                mockElement("Extension.extension", "0"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.SIMPLE));
    }

    @Test
    public void getExtensionTypeFailsForUndeterminableDifferential() throws Exception {
        final var accessor = mockExtension("UndeterminableExtension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(mockDifferential(
                mockElement("Extension.id", "1"))));

        assertFails("Unable to determine whether extension " + EXTENSION_URL + " is simple or complex",
                () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeFailsForEmptyDifferential() throws Exception {
        final var accessor = mockExtension("EmptyDifferentialExtension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(mockDifferential()));

        assertFails("has empty differential", () -> introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypePrefersSnapshotOverDifferential() throws Exception {
        final var accessor = mockExtension("SnapshotWinsExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "0"),
                mockElement("Extension.value[x]", "1"))));
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(mockDifferential(
                mockElement("Extension.extension", "*"),
                mockElement("Extension.value[x]", "0"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.SIMPLE));
    }

    @Test
    public void getExtensionTypeCachesResultsPerStructureDefinition() throws Exception {
        final var accessor = mockExtension("CachedExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "0"),
                mockElement("Extension.value[x]", "1"))));

        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.SIMPLE));
        assertThat(introspector.getExtensionType(accessor), Matchers.equalTo(ExtensionType.SIMPLE));

        Mockito.verify(accessor, Mockito.times(1)).getSnapshot();
    }

    // ------------------------------------------------------------------
    // getClassAnnotationForFrameworkType(TypeName)
    // ------------------------------------------------------------------

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsResourceForAnnotatedResource() {
        final var typeName = classNameOf(TestResource.class);

        assertThat(introspector.getClassAnnotationForFrameworkType(typeName),
                Matchers.equalTo(Optional.of(ClassAnnotation.RESOURCE)));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsDatatypeForAnnotatedDatatype() {
        final var typeName = classNameOf(TestDatatype.class);

        assertThat(introspector.getClassAnnotationForFrameworkType(typeName),
                Matchers.equalTo(Optional.of(ClassAnnotation.DATATYPE)));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsBlockForAnnotatedBlock() {
        final var typeName = classNameOf(TestBlock.class);

        assertThat(introspector.getClassAnnotationForFrameworkType(typeName),
                Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsEmptyForUnannotatedClass() {
        assertThat(introspector.getClassAnnotationForFrameworkType(ClassName.get(String.class)),
                Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsEmptyForUnknownClass() {
        final var typeName = ClassName.get("de.fhlintstone.fhir.nonexistent", "NoSuchFrameworkType");

        assertThat(introspector.getClassAnnotationForFrameworkType(typeName),
                Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsEmptyForNonClassNameType() {
        final TypeName typeName = ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(String.class));

        assertThat(introspector.getClassAnnotationForFrameworkType(typeName),
                Matchers.equalTo(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getClassAnnotation(IStructureDefinitionAccessor)
    // ------------------------------------------------------------------

    @Test
    public void getClassAnnotationReturnsBlockForComplexExtension() throws Exception {
        final var accessor = mockExtension("ComplexAnnotationExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "*"),
                mockElement("Extension.value[x]", "0"))));

        assertThat(introspector.getClassAnnotation(accessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
    }

    @Test
    public void getClassAnnotationReturnsEmptyForSimpleExtension() throws Exception {
        final var accessor = mockExtension("SimpleAnnotationExtension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(mockSnapshot(
                mockElement("Extension.extension", "0"),
                mockElement("Extension.value[x]", "1"))));

        assertThat(introspector.getClassAnnotation(accessor), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getClassAnnotationInheritsAnnotationFromFrameworkType() throws Exception {
        final var accessor = mockStructureDefinition("AnnotatedType", DERIVED_URL, "ComplexType");
        Mockito.when(frameworkTypeLocator.determineType(URI.create(DERIVED_URL)))
                .thenReturn(Optional.of(classNameOf(TestDatatype.class)));

        assertThat(introspector.getClassAnnotation(accessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.DATATYPE)));
    }

    @Test
    public void getClassAnnotationReturnsBlockForBackboneElementType() throws Exception {
        final var backboneType = classNameOf(TestBlock.class);
        final var accessor = mockStructureDefinition("BackboneType", DERIVED_URL, "ComplexType");
        Mockito.when(frameworkTypeLocator.getBackboneElementType()).thenReturn(backboneType);
        Mockito.when(frameworkTypeLocator.determineType(URI.create(DERIVED_URL)))
                .thenReturn(Optional.of(backboneType));

        assertThat(introspector.getClassAnnotation(accessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
    }

    @Test
    public void getClassAnnotationReturnsEmptyWhenNoFrameworkTypeAndNoBaseDefinition() throws Exception {
        final var accessor = mockStructureDefinition("UnknownType", DERIVED_URL, "ComplexType");
        Mockito.when(frameworkTypeLocator.determineType(URI.create(DERIVED_URL))).thenReturn(Optional.empty());

        assertThat(introspector.getClassAnnotation(accessor), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getClassAnnotationReturnsEmptyWhenFrameworkTypeIsUnannotated() throws Exception {
        final var accessor = mockStructureDefinition("PlainType", DERIVED_URL, "ComplexType");
        Mockito.when(frameworkTypeLocator.determineType(URI.create(DERIVED_URL)))
                .thenReturn(Optional.of(ClassName.get(String.class)));

        assertThat(introspector.getClassAnnotation(accessor), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getClassAnnotationReturnsEmptyWhenBaseDefinitionCannotBeResolved() throws Exception {
        final var accessor = mockStructureDefinition("DerivedType", DERIVED_URL, "ComplexType");
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));
        Mockito.when(frameworkTypeLocator.determineType(URI.create(DERIVED_URL))).thenReturn(Optional.empty());
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_URL)))
                .thenReturn(Optional.empty());

        assertThat(introspector.getClassAnnotation(accessor), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getClassAnnotationFollowsBaseDefinitionToParentStructureDefinition() throws Exception {
        final var baseResource = mockBaseResource();
        final var baseAccessor = mockStructureDefinition("BaseType", BASE_URL, "ComplexType");
        Mockito.when(frameworkTypeLocator.determineType(URI.create(BASE_URL)))
                .thenReturn(Optional.of(classNameOf(TestDatatype.class)));
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_URL)))
                .thenReturn(rawOptionalOf(baseResource));

        final var derivedAccessor = mockStructureDefinition("DerivedType", DERIVED_URL, "ComplexType");
        Mockito.when(derivedAccessor.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));
        Mockito.when(frameworkTypeLocator.determineType(URI.create(DERIVED_URL))).thenReturn(Optional.empty());

        final var testIntrospector = introspectorWithBaseResolution(null, baseResource, baseAccessor);

        assertThat(testIntrospector.getClassAnnotation(derivedAccessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.DATATYPE)));
    }

    @Test
    public void getClassAnnotationFailsForAmbiguousBaseDefinition() throws Exception {
        final var accessor = mockStructureDefinition("DerivedType", DERIVED_URL, "ComplexType");
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));
        Mockito.when(frameworkTypeLocator.determineType(URI.create(DERIVED_URL))).thenReturn(Optional.empty());
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_URL)))
                .thenThrow(new AmbiguousResourceURIException(URI.create(BASE_URL)));

        try {
            introspector.getClassAnnotation(accessor);
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Ambiguous resource encountered when resolving bases"));
        }
    }

    // ------------------------------------------------------------------
    // isDerivedFromPrimitiveType(IElementDefinitionAccessor)
    // ------------------------------------------------------------------

    @Test
    public void isDerivedFromPrimitiveTypeFailsWhenElementHasNoTypes() throws Exception {
        final var element = mockElementDefinition("Patient.name");

        assertFails("does not have a type code assigned",
                () -> introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeFailsWhenTypeCodeIsMissing() throws Exception {
        final var element = mockElementDefinition("Patient.name", mockTypeRef(null));

        assertFails("does not have a type code assigned",
                () -> introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeReturnsTrueForPrimitiveFrameworkType() throws Exception {
        final var element = mockElementDefinition("Patient.name", mockTypeRef("string"));
        final var typeReference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final var primitiveType = classNameOf(TestDatatype.class);
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string"))
                .thenReturn(typeReference);
        Mockito.when(frameworkTypeLocator.determineType(typeReference)).thenReturn(Optional.of(primitiveType));
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(primitiveType)).thenReturn(true);

        assertTrue(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeReturnsFalseForNonPrimitiveFrameworkType() throws Exception {
        final var element = mockElementDefinition("Patient.name", mockTypeRef("string"));
        final var typeReference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final var nonPrimitiveType = classNameOf(TestResource.class);
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string"))
                .thenReturn(typeReference);
        Mockito.when(frameworkTypeLocator.determineType(typeReference)).thenReturn(Optional.of(nonPrimitiveType));
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(nonPrimitiveType)).thenReturn(false);

        assertFalse(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeReturnsFalseWhenTypeCannotBeResolved() throws Exception {
        final var element = mockElementDefinition("Patient.name", mockTypeRef("Unknown"));
        final var typeReference = URI.create("http://example.org/fhir/StructureDefinition/Unknown");
        final var sd = mockStructureDefinition(
                "Unknown", "http://example.org/fhir/StructureDefinition/Unknown", "ComplexType");
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("Unknown"))
                .thenReturn(typeReference);
        Mockito.when(frameworkTypeLocator.determineType(typeReference)).thenReturn(Optional.empty());
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(Mockito.any(URI.class)))
                .thenReturn(sd);

        assertFalse(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeFollowsBaseDefinitionHierarchy() throws Exception {
        final var element = mockElementDefinition("Patient.name", mockTypeRef("MyString"));
        final var typeReference = URI.create("http://example.org/fhir/StructureDefinition/MyString");
        final var primitiveType = classNameOf(TestDatatype.class);
        final var baseResource = mockBaseResource();

        final var myStringSd = mockStructureDefinition(
                "MyString", "http://example.org/fhir/StructureDefinition/MyString", "DataType");
        Mockito.when(myStringSd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));

        final var baseSd = mockStructureDefinition("BaseString", BASE_URL, "DataType");

        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("MyString"))
                .thenReturn(typeReference);
        Mockito.when(frameworkTypeLocator.determineType(typeReference)).thenReturn(Optional.empty());
        Mockito.when(frameworkTypeLocator.determineType(URI.create(BASE_URL)))
                .thenReturn(Optional.of(primitiveType));
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(primitiveType)).thenReturn(true);
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_URL)))
                .thenReturn(rawOptionalOf(baseResource));

        final var testIntrospector = introspectorWithBaseResolution(myStringSd, baseResource, baseSd);

        assertTrue(testIntrospector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeFailsForUnresolvableTypeReference() throws Exception {
        final var element = mockElementDefinition("Patient.name", mockTypeRef("Broken"));
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("Broken"))
                .thenThrow(new UnresolvableURIException("Cannot resolve 'Broken'"));

        assertFails("Unable to resolve type reference Broken",
                () -> introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeFailsForInvalidTypeReferenceSyntax() throws Exception {
        final var element = mockElementDefinition("Patient.name", mockTypeRef("Broken"));
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("Broken"))
                .thenThrow(new URISyntaxException("Broken", "Invalid URI syntax"));

        assertFails("Unable to resolve type reference Broken",
                () -> introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeReturnsFalseForMultipleTypes() throws Exception {
        final var element = mockElementDefinition(
                "Patient.name", mockTypeRef("string"), mockTypeRef("CodeableConcept"));

        assertFalse(introspector.isDerivedFromPrimitiveType(element));
        Mockito.verify(frameworkTypeLocator, Mockito.never())
                .makeAbsoluteStructureDefinitionReference(Mockito.anyString());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Action that is allowed to throw.
     */
    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }

    private static void assertFails(final String expectedMessagePart, final ThrowingAction action) {
        try {
            action.run();
            fail("Expected an exception to be thrown, but nothing was thrown");
        } catch (final Exception e) {
            assertThat(describeThrowableChain(e), Matchers.containsString(expectedMessagePart));
        }
    }

    private static String describeThrowableChain(final Throwable throwable) {
        final var builder = new StringBuilder();
        Throwable current = throwable;
        int depth = 0;
        while (current != null && depth < 10) {
            builder.append(current.getClass().getName()).append(": ").append(current.getMessage()).append('\n');
            current = current.getCause();
            depth++;
        }
        return builder.toString();
    }

    private static IStructureDefinitionAccessor mockStructureDefinition(
            final String name, final String url, final String type) {
        final var accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getType()).thenReturn(Optional.ofNullable(type));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.empty());
        return accessor;
    }

    private static IStructureDefinitionAccessor mockExtension(final String name) {
        final var accessor = mockStructureDefinition(name, EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.empty());
        return accessor;
    }

    private static IStructureDefinitionSnapshotComponentAccessor mockSnapshot(
            final IElementDefinitionAccessor... elements) {
        final var snapshot = Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(snapshot.getElement()).thenReturn(ImmutableList.copyOf(Arrays.asList(elements)));
        return snapshot;
    }

    private static IStructureDefinitionDifferentialComponentAccessor mockDifferential(
            final IElementDefinitionAccessor... elements) {
        final var differential = Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(differential.getElement()).thenReturn(ImmutableList.copyOf(Arrays.asList(elements)));
        return differential;
    }

    private static IElementDefinitionAccessor mockElement(final String id, final String max) {
        final var element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of(id));
        Mockito.when(element.getMax()).thenReturn(Optional.ofNullable(max));
        return element;
    }

    private static IElementDefinitionAccessor mockElementDefinition(
            final String id, final IElementTypeRefComponentAccessor... types) {
        final var element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        Mockito.when(element.getType()).thenReturn(ImmutableList.copyOf(Arrays.asList(types)));
        return element;
    }

    private static IElementTypeRefComponentAccessor mockTypeRef(final String code) {
        final var typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(typeRef.getCode()).thenReturn(Optional.ofNullable(code));
        return typeRef;
    }

    /**
     * Creates a {@link ClassName} for the given class, correctly handling nested (binary) class names.
     */
    private static ClassName classNameOf(final Class<?> clazz) {
        final var packageName = clazz.getPackageName();
        final var binaryName = clazz.getName();
        return ClassName.get(packageName, binaryName.substring(packageName.length() + 1));
    }

    /**
     * Creates a mock of the base resource type without a compile time dependency on it, using the
     * generic return type of {@code IPackageRegistry#getUniqueResource}.
     */
    private static Object mockBaseResource() throws NoSuchMethodException {
        final var method = IPackageRegistry.class.getMethod(
                "getUniqueResource", FhirResourceType.class, URI.class);
        final var genericReturnType = method.getGenericReturnType();
        final var resourceType = (Class<?>) ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];
        return Mockito.mock(resourceType);
    }

    @SuppressWarnings("rawtypes")
    private static Optional rawOptionalOf(final Object value) {
        return Optional.of(value);
    }

    /**
     * Creates an introspector whose accessor provider is able to resolve base resources as well as
     * URI based structure definitions.
     */
    private StructureDefinitionIntrospector introspectorWithBaseResolution(
            final IStructureDefinitionAccessor uriResult,
            final Object baseResource,
            final IStructureDefinitionAccessor baseResult) {
        final IAccessorProvider provider = Mockito.mock(IAccessorProvider.class, invocation -> {
            if ("provideStructureDefinitionAccessor".equals(invocation.getMethod().getName())) {
                final Object argument = invocation.getArgument(0);
                if (argument == baseResource) {
                    return baseResult;
                }
                if (argument instanceof URI) {
                    return uriResult;
                }
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        });
        return new StructureDefinitionIntrospector(provider, packageRegistry, frameworkTypeLocator);
    }
}
