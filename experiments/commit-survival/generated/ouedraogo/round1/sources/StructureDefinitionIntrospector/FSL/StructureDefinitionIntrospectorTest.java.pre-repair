
package de.fhlintstone.fhir;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class StructureDefinitionIntrospectorTest {

    private static final String PATIENT_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    @ResourceDef(name = "TestResource")
    static class AnnotatedResource {
    }

    @DatatypeDef(name = "TestDatatype")
    static class AnnotatedDatatype {
    }

    @Block
    static class AnnotatedBlock {
    }

    private IAccessorProvider accessorProvider;
    private IPackageRegistry packageRegistry;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private StructureDefinitionIntrospector introspector;

    @Before
    public void setUp() {
        accessorProvider = Mockito.mock(IAccessorProvider.class);
        packageRegistry = Mockito.mock(IPackageRegistry.class);
        frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        introspector = new StructureDefinitionIntrospector(accessorProvider, packageRegistry, frameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IStructureDefinitionAccessor newStructureDefinition(
            final String name, final String url, final String type, final String baseDefinition) {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getType()).thenReturn(Optional.ofNullable(type));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.ofNullable(baseDefinition));
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.empty());
        return accessor;
    }

    private static IElementDefinitionAccessor newElementDefinition(final String id, final String... typeCodes) {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getId()).thenReturn(Optional.ofNullable(id));
        final ImmutableList.Builder<IElementTypeRefComponentAccessor> builder = ImmutableList.builder();
        for (final String typeCode : typeCodes) {
            final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
            Mockito.when(typeRef.getCode()).thenReturn(Optional.ofNullable(typeCode));
            builder.add(typeRef);
        }
        Mockito.when(accessor.getType()).thenReturn(builder.build());
        return accessor;
    }

    private static String describeExceptionChain(final Throwable throwable) {
        final StringBuilder result = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            result.append(current.getClass().getName())
                    .append(": ")
                    .append(current.getMessage() == null ? "" : current.getMessage())
                    .append('\n');
            current = (current.getCause() == current) ? null : current.getCause();
        }
        return result.toString();
    }

    // ------------------------------------------------------------------
    // getExtensionType
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionTypeIsNoneForNonExtensionTypes() throws Exception {
        final IStructureDefinitionAccessor patient =
                newStructureDefinition("Patient", PATIENT_URL, "Patient", null);
        assertEquals(ExtensionType.NONE, introspector.getExtensionType(patient));
    }

    @Test
    public void testGetExtensionTypeUsesCacheForRepeatedLookups() throws Exception {
        final IStructureDefinitionAccessor patient =
                newStructureDefinition("Patient", PATIENT_URL, "Patient", null);

        assertEquals(ExtensionType.NONE, introspector.getExtensionType(patient));
        assertEquals(ExtensionType.NONE, introspector.getExtensionType(patient));

        Mockito.verify(patient, Mockito.times(1)).getUrl();
        Mockito.verify(patient, Mockito.times(1)).getType();
    }

    @Test
    public void testGetExtensionTypeFailsWithoutUrl() {
        final IStructureDefinitionAccessor extension =
                newStructureDefinition("MyExtension", null, "Extension", null);
        try {
            introspector.getExtensionType(extension);
            fail("Expected an exception because the URL is missing");
        } catch (final Exception e) {
            assertThat(describeExceptionChain(e), Matchers.containsString("Unable to determine URL"));
        }
    }

    @Test
    public void testGetExtensionTypeFailsWithoutType() {
        final IStructureDefinitionAccessor extension =
                newStructureDefinition("MyExtension", "http://hl7.org/fhir/StructureDefinition/my-extension", null, null);
        try {
            introspector.getExtensionType(extension);
            fail("Expected an exception because the type is missing");
        } catch (final Exception e) {
            assertThat(describeExceptionChain(e), Matchers.containsString("Unable to determine type"));
        }
    }

    @Test
    public void testGetExtensionTypeFailsWithoutSnapshotOrDifferential() {
        final IStructureDefinitionAccessor extension = newStructureDefinition(
                "MyExtension", "http://hl7.org/fhir/StructureDefinition/my-extension", "Extension", null);
        Mockito.when(extension.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(extension.getDifferential()).thenReturn(Optional.empty());
        try {
            introspector.getExtensionType(extension);
            fail("Expected an exception because neither snapshot nor differential is present");
        } catch (final Exception e) {
            assertThat(describeExceptionChain(e),
                    Matchers.containsString("does not have snapshot or differential view"));
        }
    }

    // ------------------------------------------------------------------
    // getClassAnnotationForFrameworkType
    // ------------------------------------------------------------------

    @Test
    public void testClassAnnotationForFrameworkTypeDetectsResource() {
        final TypeName type = ClassName.get(AnnotatedResource.class);
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), introspector.getClassAnnotationForFrameworkType(type));
    }

    @Test
    public void testClassAnnotationForFrameworkTypeDetectsDatatype() {
        final TypeName type = ClassName.get(AnnotatedDatatype.class);
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), introspector.getClassAnnotationForFrameworkType(type));
    }

    @Test
    public void testClassAnnotationForFrameworkTypeDetectsBlock() {
        final TypeName type = ClassName.get(AnnotatedBlock.class);
        assertEquals(Optional.of(ClassAnnotation.BLOCK), introspector.getClassAnnotationForFrameworkType(type));
    }

    @Test
    public void testClassAnnotationForFrameworkTypeWithoutAnyAnnotation() {
        final TypeName type = ClassName.get(String.class);
        assertEquals(Optional.empty(), introspector.getClassAnnotationForFrameworkType(type));
    }

    @Test
    public void testClassAnnotationForFrameworkTypeWhichCannotBeLoaded() {
        final TypeName type = ClassName.get("de.fhlintstone.fhir.notpresent", "NoSuchClass");
        assertEquals(Optional.empty(), introspector.getClassAnnotationForFrameworkType(type));
    }

    // ------------------------------------------------------------------
    // getClassAnnotation
    // ------------------------------------------------------------------

    @Test
    public void testClassAnnotationIsBlockForDescendantsOfBackboneElement() throws Exception {
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/my-backbone");
        final TypeName backboneType = ClassName.get("ca.uhn.fhir.model.api", "BackboneElement");
        Mockito.when(frameworkTypeLocator.getBackboneElementType()).thenReturn(backboneType);
        Mockito.when(frameworkTypeLocator.determineType(uri)).thenReturn(Optional.of(backboneType));

        final IStructureDefinitionAccessor structureDefinition =
                newStructureDefinition("MyBackbone", uri.toString(), "ComplexType", null);

        assertEquals(Optional.of(ClassAnnotation.BLOCK), introspector.getClassAnnotation(structureDefinition));
    }

    @Test
    public void testClassAnnotationInheritsDatatypeAnnotation() throws Exception {
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/my-datatype");
        Mockito.when(frameworkTypeLocator.determineType(uri))
                .thenReturn(Optional.of(ClassName.get(AnnotatedDatatype.class)));

        final IStructureDefinitionAccessor structureDefinition =
                newStructureDefinition("MyDatatype", uri.toString(), "ComplexType", null);

        assertEquals(Optional.of(ClassAnnotation.DATATYPE), introspector.getClassAnnotation(structureDefinition));
    }

    @Test
    public void testClassAnnotationInheritsResourceAnnotation() throws Exception {
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/my-resource");
        Mockito.when(frameworkTypeLocator.determineType(uri))
                .thenReturn(Optional.of(ClassName.get(AnnotatedResource.class)));

        final IStructureDefinitionAccessor structureDefinition =
                newStructureDefinition("MyResource", uri.toString(), "Resource", null);

        assertEquals(Optional.of(ClassAnnotation.RESOURCE), introspector.getClassAnnotation(structureDefinition));
    }

    @Test
    public void testClassAnnotationIsEmptyIfNoFrameworkTypeCanbeFound() throws Exception {
        Mockito.when(frameworkTypeLocator.determineType(Mockito.any(URI.class))).thenReturn(Optional.empty());

        final IStructureDefinitionAccessor structureDefinition =
                newStructureDefinition("MyType", "http://hl7.org/fhir/StructureDefinition/my-type", "ComplexType", null);

        assertEquals(Optional.empty(), introspector.getClassAnnotation(structureDefinition));
    }

    @Test
    public void testClassAnnotationIsEmptyIfBaseDefinitionCannotBeResolved() throws Exception {
        final URI baseUri = URI.create("http://hl7.org/fhir/StructureDefinition/DomainResource");
        Mockito.when(frameworkTypeLocator.determineType(Mockito.any(URI.class))).thenReturn(Optional.empty());
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, baseUri))
                .thenReturn(Optional.empty());

        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition(
                "MyType", "http://hl7.org/fhir/StructureDefinition/my-type", "ComplexType", baseUri.toString());

        assertEquals(Optional.empty(), introspector.getClassAnnotation(structureDefinition));
    }

    @Test
    public void testClassAnnotationFailsOnAmbiguousBaseDefinition() throws Exception {
        final URI baseUri = URI.create("http://hl7.org/fhir/StructureDefinition/ambiguous");
        Mockito.when(frameworkTypeLocator.determineType(Mockito.any(URI.class))).thenReturn(Optional.empty());
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, baseUri))
                .thenThrow(new AmbiguousResourceURIException(baseUri));

        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition(
                "MyType", "http://hl7.org/fhir/StructureDefinition/my-type", "ComplexType", baseUri.toString());

        try {
            introspector.getClassAnnotation(structureDefinition);
            fail("Expected a GeneratorException for an ambiguous base definition");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("Ambiguous"));
        }
    }

    // ------------------------------------------------------------------
    // isDerivedFromPrimitiveType
    // ------------------------------------------------------------------

    @Test
    public void testIsDerivedFromPrimitiveTypeFailsWithoutTypeCode() {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.name", new String[0]);
        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException because no type code is assigned");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("does not have a type code assigned"));
            assertThat(e.getMessage(), Matchers.containsString("Patient.name"));
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeUsesPlaceholderWhenIdIsMissing() {
        final IElementDefinitionAccessor element = newElementDefinition(null, new String[0]);
        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException because no type code is assigned");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("(no ID)"));
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeIsFalseForMultipleTypes() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.managingOrganization", "string", "Reference");
        assertFalse(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeIsTrueForPrimitiveFrameworkType() throws Exception {
        final String typeCode = "string";
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final TypeName primitiveType = ClassName.get("java.lang", "String");

        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        Mockito.when(frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(primitiveType));
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(primitiveType)).thenReturn(true);

        final IElementDefinitionAccessor element = newElementDefinition("Observation.value", typeCode);
        assertTrue(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeIsFalseForNonPrimitiveFrameworkType() throws Exception {
        final String typeCode = "HumanName";
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/HumanName");
        final TypeName frameworkType = ClassName.get("ca.uhn.fhir.model.primitive", "HumanName");

        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        Mockito.when(frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(frameworkType));
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkType)).thenReturn(false);

        final IElementDefinitionAccessor element = newElementDefinition("Patient.name", typeCode);
        assertFalse(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeCollapsesDuplicateTypeCodes() throws Exception {
        final String typeCode = "decimal";
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/decimal");
        final TypeName primitiveType = ClassName.get("java.math", "BigDecimal");

        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        Mockito.when(frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(primitiveType));
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(primitiveType)).thenReturn(true);

        final IElementDefinitionAccessor element = newElementDefinition("Quantity.value", typeCode, typeCode);
        assertTrue(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeTracesStructureDefinitionHierarchy() throws Exception {
        final String typeCode = "MyComplexType";
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/MyComplexType");
        final URI baseUri = URI.create("http://hl7.org/fhir/StructureDefinition/Element");

        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        Mockito.when(frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());

        final IStructureDefinitionAccessor structureDefinition =
                newStructureDefinition("MyComplexType", reference.toString(), "ComplexType", baseUri.toString());
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(reference)).thenReturn(structureDefinition);
        Mockito.when(frameworkTypeLocator.determineType(baseUri)).thenReturn(Optional.empty());
        Mockito.when(packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, baseUri))
                .thenReturn(Optional.empty());

        final IElementDefinitionAccessor element = newElementDefinition("Patient.myElement", typeCode);
        assertFalse(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeFailsOnUnresolvableReferenceSyntax() throws Exception {
        final String typeCode = "some/broken/reference";
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode))
                .thenThrow(new URISyntaxException("malformed", "not a valid reference"));

        final IElementDefinitionAccessor element = newElementDefinition("Patient.broken", typeCode);
        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException for an unresolvable type reference");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to resolve type reference"));
            assertThat(e.getMessage(), Matchers.containsString(typeCode));
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeFailsOnUnresolvableURI() throws Exception {
        final String typeCode = "unresolvable";
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/unresolvable");

        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode)).thenReturn(reference);
        Mockito.when(frameworkTypeLocator.determineType(reference))
                .thenThrow(new UnresolvableURIException("cannot load " + reference));

        final IElementDefinitionAccessor element = newElementDefinition("Patient.unresolvable", typeCode);
        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException for an unresolvable type reference");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to resolve type reference"));
        }
    }
}

