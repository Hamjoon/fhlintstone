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
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link StructureDefinitionIntrospector}.
 */
public class StructureDefinitionIntrospectorTest {

    private static final String EXTENSION_URL = "http://hl7.org/fhir/StructureDefinition/TestExtension";
    private static final String STRUCTURE_URL = "http://hl7.org/fhir/StructureDefinition/TestStructure";
    private static final String BASE_URL = "http://hl7.org/fhir/StructureDefinition/TestBase";
    private static final String CUSTOM_TYPE_URL = "http://example.org/fhir/StructureDefinition/CustomString";

    // ------------------------------------------------------------------
    // Fixture types used to exercise the annotation based detection
    // ------------------------------------------------------------------

    @ResourceDef(name = "AnnotatedResource")
    public static class AnnotatedResource {
    }

    @DatatypeDef(name = "AnnotatedDataType")
    public static class AnnotatedDataType {
    }

    @Block
    public static class AnnotatedBlock {
    }

    public static class UnannotatedClass {
    }

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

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

    // ==================================================================
    // Constructor
    // ==================================================================

    @Test
    public void testConstructorInitializesIntrospector() {
        final StructureDefinitionIntrospector instance = new StructureDefinitionIntrospector(
                this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);

        assertNotNull(instance);
        Mockito.verifyNoMoreInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    public void testConstructorAcceptsNullArguments() {
        assertNotNull(new StructureDefinitionIntrospector(null, null, null));
    }

    // ==================================================================
    // getExtensionType
    // ==================================================================

    @Test
    public void testGetExtensionTypeReturnsNoneForNonExtensionStructureDefinition() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("SomeType", STRUCTURE_URL, "ComplexType");

        assertEquals(ExtensionType.NONE, this.introspector.getExtensionType(accessor));
        Mockito.verify(accessor, Mockito.never()).getSnapshot();
        Mockito.verify(accessor, Mockito.never()).getDifferential();
    }

    @Test
    public void testGetExtensionTypeDetectsSimpleExtensionFromSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("SimpleExt", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"))));

        assertEquals(ExtensionType.SIMPLE, this.introspector.getExtensionType(accessor));
    }

    @Test
    public void testGetExtensionTypeDetectsComplexExtensionFromSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("ComplexExt", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "*"),
                newElement("Extension.value[x]", "0"))));

        assertEquals(ExtensionType.COMPLEX, this.introspector.getExtensionType(accessor));
    }

    @Test
    public void testGetExtensionTypeDetectsSimpleExtensionFromDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("SimpleExt", EXTENSION_URL, "Extension");
        // only the extension element is present -> value[x] defaults to max "1" => SIMPLE
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.extension", "0"))));

        assertEquals(ExtensionType.SIMPLE, this.introspector.getExtensionType(accessor));
    }

    @Test
    public void testGetExtensionTypeDetectsComplexExtensionFromDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("ComplexExt", EXTENSION_URL, "Extension");
        // only value[x] is present -> extension element defaults to max "*" => COMPLEX
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.value[x]", "0"))));

        assertEquals(ExtensionType.COMPLEX, this.introspector.getExtensionType(accessor));
    }

    @Test
    public void testGetExtensionTypePrefersSnapshotOverDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("MixedExt", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"))));
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.extension", "*"),
                newElement("Extension.value[x]", "0"))));

        assertEquals(ExtensionType.SIMPLE, this.introspector.getExtensionType(accessor));
    }

    @Test
    public void testGetExtensionTypeCachesResultPerAccessor() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("CachedType", STRUCTURE_URL, "ComplexType");

        assertEquals(ExtensionType.NONE, this.introspector.getExtensionType(accessor));
        assertEquals(ExtensionType.NONE, this.introspector.getExtensionType(accessor));

        Mockito.verify(accessor, Mockito.times(1)).getType();
    }

    // ---- edge cases / error handling ---------------------------------

    @Test
    public void testGetExtensionTypeFailsWhenUrlIsMissing() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Broken", null, "Extension");

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalArgumentException.class));
        assertThat(rootCause(thrown).getMessage(),
                Matchers.containsString("Unable to determine URL of StructureDefinition"));
    }

    @Test
    public void testGetExtensionTypeChecksUrlBeforeType() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Broken", null, null);

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalArgumentException.class));
        assertThat(rootCause(thrown).getMessage(),
                Matchers.containsString("Unable to determine URL of StructureDefinition"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenTypeIsMissing() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Broken", EXTENSION_URL, null);

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalArgumentException.class));
        assertThat(rootCause(thrown).getMessage(),
                Matchers.containsString("Unable to determine type of StructureDefinition"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenNeitherSnapshotNorDifferentialIsPresent() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("NoViews", EXTENSION_URL, "Extension");

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalArgumentException.class));
        assertThat(rootCause(thrown).getMessage(),
                Matchers.containsString("does not have snapshot or differential view"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenSnapshotIsEmpty() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("EmptySnapshot", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot()));

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalStateException.class));
        assertThat(rootCause(thrown).getMessage(), Matchers.containsString("has empty snapshot"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenDifferentialIsEmpty() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("EmptyDiff", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential()));

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalStateException.class));
        assertThat(rootCause(thrown).getMessage(), Matchers.containsString("has empty differential"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenExtensionElementIsMissingInSnapshot() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("NoExtensionElement", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.value[x]", "1"))));

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalArgumentException.class));
        assertThat(rootCause(thrown).getMessage(),
                Matchers.containsString("Extension.extension is missing in StructureDefinition"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenValueElementIsMissingInSnapshot() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("NoValueElement", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"))));

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalArgumentException.class));
        assertThat(rootCause(thrown).getMessage(),
                Matchers.containsString("Extension.value[x] is missing in StructureDefinition"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenMaxCardinalityIsMissingInSnapshot() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("NoMax", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", null),
                newElement("Extension.value[x]", "1"))));

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(NoSuchElementException.class));
    }

    @Test
    public void testGetExtensionTypeFailsForImpossibleCardinalityCombination() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Impossible", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "0"))));

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalStateException.class));
        assertThat(rootCause(thrown).getMessage(),
                Matchers.containsString("Unable to determine whether extension"));
    }

    @Test
    public void testGetExtensionTypeFailsWhenDifferentialContainsOnlyIrrelevantElements() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Irrelevant", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.url", "1..1"))));

        final Throwable thrown = requireThrowable(() -> this.introspector.getExtensionType(accessor));
        // defaults "*" / "1" can never be mapped to SIMPLE or COMPLEX
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalStateException.class));
    }

    // ==================================================================
    // getClassAnnotationForFrameworkType
    // ==================================================================

    @Test
    public void testGetClassAnnotationForFrameworkTypeReturnsResource() {
        final Optional<ClassAnnotation> result =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(AnnotatedResource.class));

        assertThat(result, Matchers.equalTo(Optional.of(ClassAnnotation.RESOURCE)));
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeReturnsDatatype() {
        final Optional<ClassAnnotation> result =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(AnnotatedDataType.class));

        assertThat(result, Matchers.equalTo(Optional.of(ClassAnnotation.DATATYPE)));
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeReturnsBlock() {
        final Optional<ClassAnnotation> result =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(AnnotatedBlock.class));

        assertThat(result, Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeReturnsEmptyForUnannotatedClass() {
        final Optional<ClassAnnotation> result =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(UnannotatedClass.class));

        assertThat(result, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeReturnsEmptyForUnknownClass() {
        final Optional<ClassAnnotation> result = this.introspector.getClassAnnotationForFrameworkType(
                ClassName.get("de.fhlintstone.fhir.doesnotexist", "NoSuchClass"));

        assertThat(result, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetClassAnnotationForFrameworkTypeReturnsEmptyForNonClassNameType() {
        final TypeName typeName = ClassName.get(java.util.List.class).box();

        final Optional<ClassAnnotation> result = this.introspector.getClassAnnotationForFrameworkType(typeName);

        assertThat(result, Matchers.equalTo(Optional.empty()));
    }

    // ==================================================================
    // getClassAnnotation
    // ==================================================================

    @Test
    public void testGetClassAnnotationReturnsBlockForComplexExtension() throws Exception {
        final IStructureDefinitionAccessor accessor = complexExtension();

        assertThat(this.introspector.getClassAnnotation(accessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
        Mockito.verifyNoMoreInteractions(this.frameworkTypeLocator);
    }

    @Test
    public void testGetClassAnnotationReturnsEmptyForSimpleExtension() throws Exception {
        final IStructureDefinitionAccessor accessor = simpleExtension();

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetClassAnnotationInheritsDatatypeAnnotationFromFrameworkType() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("MyType", STRUCTURE_URL, "ComplexType");
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(STRUCTURE_URL)))
                .thenReturn(Optional.of(ClassName.get(AnnotatedDataType.class)));

        assertThat(this.introspector.getClassAnnotation(accessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.DATATYPE)));
    }

    @Test
    public void testGetClassAnnotationInheritsResourceAnnotationFromFrameworkType() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("MyResource", STRUCTURE_URL, "Resource");
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(STRUCTURE_URL)))
                .thenReturn(Optional.of(ClassName.get(AnnotatedResource.class)));

        assertThat(this.introspector.getClassAnnotation(accessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.RESOURCE)));
    }

    @Test
    public void testGetClassAnnotationReturnsBlockForBackboneElementDescendants() throws Exception {
        final TypeName backboneElementType = ClassName.get(AnnotatedBlock.class);
        final IStructureDefinitionAccessor accessor = newStructureDefinition("MyBackbone", STRUCTURE_URL, "ComplexType");
        Mockito.when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(backboneElementType);
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(STRUCTURE_URL)))
                .thenReturn(Optional.of(backboneElementType));

        assertThat(this.introspector.getClassAnnotation(accessor),
                Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
    }

    @Test
    public void testGetClassAnnotationReturnsEmptyIfFrameworkTypeCannotBeDetermined() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Unknown", STRUCTURE_URL, "ComplexType");
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(STRUCTURE_URL)))
                .thenReturn(Optional.empty());

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetClassAnnotationReturnsEmptyIfBaseDefinitionCannotBeResolved() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Unknown", STRUCTURE_URL, "ComplexType");
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(STRUCTURE_URL)))
                .thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(
                FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_URL))).thenReturn(Optional.empty());

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetClassAnnotationThrowsGeneratorExceptionIfBaseDefinitionIsAmbiguous() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Ambiguous", STRUCTURE_URL, "ComplexType");
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(STRUCTURE_URL)))
                .thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(
                        FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_URL)))
                .thenThrow(new AmbiguousResourceURIException(URI.create(BASE_URL)));

        final GeneratorException exception = expectException(GeneratorException.class,
                () -> this.introspector.getClassAnnotation(accessor));

        assertThat(exception.getMessage(),
                Matchers.containsString("Ambiguous resource encountered when resolving bases of StructureDefinition Ambiguous"));
        assertThat(exception.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
    }

    @Test
    public void testGetClassAnnotationPropagatesFailuresOfExtensionTypeDetection() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("Broken", null, "Extension");

        final Throwable thrown = requireThrowable(() -> this.introspector.getClassAnnotation(accessor));
        assertThat(rootCause(thrown), Matchers.instanceOf(IllegalArgumentException.class));
    }

    // ==================================================================
    // isDerivedFromPrimitiveType
    // ==================================================================

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsTrueForPrimitiveFrameworkType() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "string");
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final TypeName stringType = ClassName.get(String.class);
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string")).thenReturn(reference);
        Mockito.when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(stringType));
        Mockito.when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(stringType)).thenReturn(true);

        assertTrue(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseForNonPrimitiveFrameworkType() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "HumanName");
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/HumanName");
        final TypeName humanNameType = ClassName.get(UnannotatedClass.class);
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("HumanName")).thenReturn(reference);
        Mockito.when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(humanNameType));
        Mockito.when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(humanNameType)).thenReturn(false);

        assertFalse(this.introspector.isDerivedFromPrimitiveType(element));
        Mockito.verifyNoMoreInteractions(this.accessorProvider);
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeResolvesTypeViaStructureDefinitionHierarchy() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "CustomString");
        final URI reference = URI.create("http://example.org/fhir/StructureDefinition/CustomString");
        final TypeName stringType = ClassName.get(String.class);
        final IStructureDefinitionAccessor baseAccessor =
                newStructureDefinition("CustomString", CUSTOM_TYPE_URL, "string");

        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("CustomString")).thenReturn(reference);
        Mockito.when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(reference)).thenReturn(baseAccessor);
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(CUSTOM_TYPE_URL)))
                .thenReturn(Optional.of(stringType));
        Mockito.when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(stringType)).thenReturn(true);

        assertTrue(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseIfNoTypeCanBeDetermined() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "CustomString");
        final URI reference = URI.create("http://example.org/fhir/StructureDefinition/CustomString");
        final IStructureDefinitionAccessor baseAccessor =
                newStructureDefinition("CustomString", CUSTOM_TYPE_URL, "string");

        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("CustomString")).thenReturn(reference);
        Mockito.when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(reference)).thenReturn(baseAccessor);
        Mockito.when(this.frameworkTypeLocator.determineType(URI.create(CUSTOM_TYPE_URL))).thenReturn(Optional.empty());

        assertFalse(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseForMultipleTypes() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("multiElement", "string", "integer");

        assertFalse(this.introspector.isDerivedFromPrimitiveType(element));
        Mockito.verifyNoMoreInteractions(this.frameworkTypeLocator, this.accessorProvider, this.packageRegistry);
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeIgnoresTypeReferencesWithoutCode() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "string", null);
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final TypeName stringType = ClassName.get(String.class);
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string")).thenReturn(reference);
        Mockito.when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(stringType));
        Mockito.when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(stringType)).thenReturn(true);

        assertTrue(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeThrowsIfNoTypeCodeIsAssigned() {
        final IElementDefinitionAccessor element = newElementDefinition("myElement");

        final GeneratorException exception = expectException(GeneratorException.class,
                () -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(), Matchers.containsString("Element myElement does not have a type code assigned"));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeMentionsMissingIdInErrorMessage() {
        final IElementDefinitionAccessor element = newElementDefinition(null);

        final GeneratorException exception = expectException(GeneratorException.class,
                () -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(), Matchers.containsString("Element (no ID) does not have a type code assigned"));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeWrapsUriSyntaxException() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "broken");
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("broken"))
                .thenThrow(new URISyntaxException("broken reference", "illegal characters"));

        final GeneratorException exception = expectException(GeneratorException.class,
                () -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(),
                Matchers.containsString("Unable to resolve type reference broken of element myElement"));
        assertThat(exception.getCause(), Matchers.instanceOf(URISyntaxException.class));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeWrapsUnresolvableUriException() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "unresolvable");
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("unresolvable"))
                .thenThrow(new UnresolvableURIException("cannot resolve reference"));

        final GeneratorException exception = expectException(GeneratorException.class,
                () -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getCause(), Matchers.instanceOf(UnresolvableURIException.class));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeWrapsUnresolvableUriExceptionFromAccessorProvider() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("myElement", "fhirpath");
        final URI reference = URI.create("http://hl7.org/fhirpath/System.String");
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("fhirpath")).thenReturn(reference);
        Mockito.when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(reference))
                .thenThrow(new UnresolvableURIException("not loadable"));

        final GeneratorException exception = expectException(GeneratorException.class,
                () -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(),
                Matchers.containsString("Unable to resolve type reference fhirpath of element myElement"));
        assertThat(exception.getCause(), Matchers.instanceOf(UnresolvableURIException.class));
    }

    // ==================================================================
    // Fixtures / helpers
    // ==================================================================

    private static IStructureDefinitionAccessor newStructureDefinition(
            final String name, final String url, final String type) {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getType()).thenReturn(Optional.ofNullable(type));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.empty());
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.empty());
        return accessor;
    }

    private IStructureDefinitionAccessor simpleExtension() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("SimpleExt", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"))));
        return accessor;
    }

    private IStructureDefinitionAccessor complexExtension() {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("ComplexExt", EXTENSION_URL, "Extension");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "*"),
                newElement("Extension.value[x]", "0"))));
        return accessor;
    }

    private static IElementDefinitionAccessor newElement(final String id, final String... max) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        Mockito.when(element.getMax()).thenReturn(max.length == 0 ? Optional.empty() : Optional.ofNullable(max[0]));
        return element;
    }

    private static IStructureDefinitionSnapshotComponentAccessor newSnapshot(final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionSnapshotComponentAccessor snapshot =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.doReturn(ImmutableList.copyOf(Arrays.asList(elements))).when(snapshot).getElement();
        return snapshot;
    }

    private static IStructureDefinitionDifferentialComponentAccessor newDifferential(
            final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionDifferentialComponentAccessor differential =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.doReturn(ImmutableList.copyOf(Arrays.asList(elements))).when(differential).getElement();
        return differential;
    }

    private static IElementDefinitionAccessor newElementDefinition(final String id, final String... typeCodes) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        Mockito.when(element.getType()).thenReturn(newTypeReferences(typeCodes));
        return element;
    }

    private static ImmutableList<IElementTypeRefComponentAccessor> newTypeReferences(final String... typeCodes) {
        final ImmutableList.Builder<IElementTypeRefComponentAccessor> builder = ImmutableList.builder();
        for (final String code : typeCodes) {
            final IElementTypeRefComponentAccessor typeReference =
                    Mockito.mock(IElementTypeRefComponentAccessor.class);
            Mockito.when(typeReference.getCode()).thenReturn(code == null ? Optional.empty() : Optional.of(code));
            builder.add(typeReference);
        }
        return builder.build();
    }

    private interface TestBody {
        void run() throws Exception;
    }

    private static Throwable requireThrowable(final TestBody body) {
        try {
            body.run();
        } catch (final Throwable thrown) {
            return thrown;
        }
        throw new AssertionError("Expected an exception to be thrown, but no exception was thrown");
    }

    private static <T extends Throwable> T expectException(final Class<T> expectedType, final TestBody body) {
        final Throwable thrown = requireThrowable(body);
        if (!expectedType.isInstance(thrown)) {
            throw new AssertionError(
                    "Expected exception of type " + expectedType.getName() + " but got " + thrown.getClass().getName(),
                    thrown);
        }
        return expectedType.cast(thrown);
    }

    private static Throwable rootCause(final Throwable throwable) {
        Throwable result = throwable;
        while (result.getCause() != null && result.getCause() != result) {
            result = result.getCause();
        }
        return result;
    }
}
