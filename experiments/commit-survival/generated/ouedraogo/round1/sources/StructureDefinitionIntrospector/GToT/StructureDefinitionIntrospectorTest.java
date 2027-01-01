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
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link StructureDefinitionIntrospector}.
 */
public class StructureDefinitionIntrospectorTest {

    /* ------------------------------------------------------------------ */
    /* Framework fixtures used for annotation detection                  */
    /* ------------------------------------------------------------------ */

    @ResourceDef(name = "AnnotatedResource")
    private static class AnnotatedResource {
        private AnnotatedResource() {
        }
    }

    @DatatypeDef(name = "AnnotatedDatatype")
    private static class AnnotatedDatatype {
        private AnnotatedDatatype() {
        }
    }

    @Block
    private static class AnnotatedBlock {
        private AnnotatedBlock() {
        }
    }

    private static class UnannotatedClass {
        private UnannotatedClass() {
        }
    }

    /* ------------------------------------------------------------------ */
    /* Fixtures / helpers                                                 */
    /* ------------------------------------------------------------------ */

    private IAccessorProvider accessorProvider;
    private IPackageRegistry packageRegistry;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private StructureDefinitionIntrospector introspector;

    @Before
    public void setUp() {
        this.accessorProvider = mock(IAccessorProvider.class);
        this.packageRegistry = mock(IPackageRegistry.class);
        this.frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        this.introspector = new StructureDefinitionIntrospector(
                this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    private static IStructureDefinitionAccessor newStructureDefinition(
            final String name, final String url, final String type) {
        final IStructureDefinitionAccessor accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenReturn(Optional.ofNullable(name));
        when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        when(accessor.getType()).thenReturn(Optional.ofNullable(type));
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        when(accessor.getDifferential()).thenReturn(Optional.empty());
        when(accessor.getBaseDefinition()).thenReturn(Optional.empty());
        return accessor;
    }

    private static IStructureDefinitionAccessor newExtensionWithSnapshot(
            final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("test-extension", "http://example.org/StructureDefinition/test", "Extension");
        when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(elements)));
        return accessor;
    }

    private static IStructureDefinitionAccessor newExtensionWithDifferential(
            final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("test-extension", "http://example.org/StructureDefinition/test", "Extension");
        when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(elements)));
        return accessor;
    }

    private static IStructureDefinitionSnapshotComponentAccessor newSnapshot(
            final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionSnapshotComponentAccessor snapshot =
                mock(IStructureDefinitionSnapshotComponentAccessor.class);
        when(snapshot.getElement()).thenReturn(ImmutableList.copyOf(Arrays.asList(elements)));
        return snapshot;
    }

    private static IStructureDefinitionDifferentialComponentAccessor newDifferential(
            final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionDifferentialComponentAccessor differential =
                mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(differential.getElement()).thenReturn(ImmutableList.copyOf(Arrays.asList(elements)));
        return differential;
    }

    private static IElementDefinitionAccessor newElement(final String id, final String max) {
        final IElementDefinitionAccessor element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(Optional.ofNullable(id));
        when(element.getMax()).thenReturn(Optional.ofNullable(max));
        return element;
    }

    private static IElementTypeRefComponentAccessor newTypeRef(final String code) {
        final IElementTypeRefComponentAccessor typeRef = mock(IElementTypeRefComponentAccessor.class);
        when(typeRef.getCode()).thenReturn(Optional.ofNullable(code));
        return typeRef;
    }

    private static IElementDefinitionAccessor newElementDefinition(final String id, final String... typeCodes) {
        final ImmutableList.Builder<IElementTypeRefComponentAccessor> builder = ImmutableList.builder();
        for (final String typeCode : typeCodes) {
            builder.add(newTypeRef(typeCode));
        }
        return newElementDefinitionWithRefs(id, builder.build());
    }

    private static IElementDefinitionAccessor newElementDefinitionWithRefs(
            final String id, final IElementTypeRefComponentAccessor... typeRefs) {
        final IElementDefinitionAccessor element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(Optional.ofNullable(id));
        when(element.getType()).thenReturn(ImmutableList.copyOf(Arrays.asList(typeRefs)));
        return element;
    }

    /** Interface allowing lambdas that throw checked exceptions. */
    private interface ThrowingAction {
        void run() throws Exception;
    }

    private static GeneratorException expectGeneratorException(final ThrowingAction action) {
        try {
            action.run();
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException expected) {
            return expected;
        } catch (final Exception unexpected) {
            fail("Expected a GeneratorException but got " + unexpected);
        }
        throw new AssertionError("unreachable");
    }

    private static String describeThrowableChain(final Throwable throwable) {
        final StringBuilder description = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            description.append(current.getClass().getName()).append(": ")
                    .append(current.getMessage()).append(System.lineSeparator());
            final Throwable cause = current.getCause();
            current = (cause == current) ? null : cause;
        }
        return description.toString();
    }

    /**
     * Failures of the Guava {@code CacheLoader} are unchecked and are propagated by
     * {@code LoadingCache#get} without being converted into a {@link GeneratorException}.
     */
    private void assertCacheLoadFailure(
            final IStructureDefinitionAccessor accessor, final String expectedMessageFragment) throws Exception {
        try {
            final ExtensionType result = this.introspector.getExtensionType(accessor);
            fail("Expected a failure for " + accessor.getName() + " but got " + result);
        } catch (final GeneratorException e) {
            fail("Expected the loader failure to be propagated, but got GeneratorException: " + e.getMessage());
        } catch (final RuntimeException e) {
            assertThat(describeThrowableChain(e), Matchers.containsString(expectedMessageFragment));
        }
    }

    /* ================================================================== */
    /* Constructor                                                        */
    /* ================================================================== */

    @Test
    public void constructorAcceptsAllCollaborators() {
        final IStructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector(
                this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);

        assertNotNull(introspector);
        assertTrue(introspector instanceof IStructureDefinitionIntrospector);
    }

    /* ================================================================== */
    /* getExtensionType                                                   */
    /* ================================================================== */

    @Test
    public void getExtensionTypeReturnsNoneForNonExtensionStructureDefinition() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("Patient", "http://hl7.org/fhir/StructureDefinition/Patient", "ComplexType");

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.NONE));

        verify(accessor, never()).getSnapshot();
        verify(accessor, never()).getDifferential();
    }

    @Test
    public void getExtensionTypeDetectsSimpleExtensionFromSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension", "0..1"),
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"));

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.SIMPLE));
    }

    @Test
    public void getExtensionTypeDetectsComplexExtensionFromSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension", "0..1"),
                newElement("Extension.extension", "1..*"),
                newElement("Extension.value[x]", "0"));

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.COMPLEX));
    }

    @Test
    public void getExtensionTypeFallsBackToDifferentialWhenSnapshotIsAbsent() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithDifferential(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"));

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.SIMPLE));
    }

    @Test
    public void getExtensionTypeDefaultsMaxValuesToOneInDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithDifferential(
                newElement("Extension.extension", "0"));

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.SIMPLE));
    }

    @Test
    public void getExtensionTypeDefaultsMaxExtensionsToUnboundedInDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithDifferential(
                newElement("Extension.value[x]", "0"));

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.COMPLEX));
    }

    @Test
    public void getExtensionTypeCachesResultsPerAccessor() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"));

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.SIMPLE));
        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.SIMPLE));

        verify(accessor, times(1)).getUrl();
        verify(accessor, times(1)).getType();
        verify(accessor, times(1)).getSnapshot();
    }

    @Test
    public void extensionTypeCacheIsScopedToTheIntrospectorInstance() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"));
        final StructureDefinitionIntrospector otherIntrospector = new StructureDefinitionIntrospector(
                this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);

        assertThat(this.introspector.getExtensionType(accessor), Matchers.is(ExtensionType.SIMPLE));
        assertThat(otherIntrospector.getExtensionType(accessor), Matchers.is(ExtensionType.SIMPLE));

        verify(accessor, times(2)).getType();
    }

    /* ---------------------------- error scenarios --------------------- */

    @Test
    public void getExtensionTypeFailsWhenUrlIsMissing() throws Exception {
        final IStructureDefinitionAccessor accessor = newStructureDefinition("unnamed", null, "Extension");

        assertCacheLoadFailure(accessor, "Unable to determine URL of StructureDefinition");
    }

    @Test
    public void getExtensionTypeFailsWhenTypeIsMissing() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("unnamed", "http://example.org/StructureDefinition/unnamed", null);

        assertCacheLoadFailure(accessor, "Unable to determine type of StructureDefinition");
    }

    @Test
    public void getExtensionTypeFailsWhenNeitherSnapshotNorDifferentialExists() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("bare", "http://example.org/StructureDefinition/bare", "Extension");

        assertCacheLoadFailure(accessor, "does not have snapshot or differential view");
    }

    @Test
    public void getExtensionTypeFailsOnEmptySnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot();

        assertCacheLoadFailure(accessor, "has empty snapshot");
    }

    @Test
    public void getExtensionTypeFailsOnEmptyDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithDifferential();

        assertCacheLoadFailure(accessor, "has empty differential");
    }

    @Test
    public void getExtensionTypeFailsWhenExtensionElementIsMissingInSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension.value[x]", "1"));

        assertCacheLoadFailure(accessor, "Extension.extension is missing");
    }

    @Test
    public void getExtensionTypeFailsWhenValueElementIsMissingInSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension.extension", "0"));

        assertCacheLoadFailure(accessor, "Extension.value[x] is missing");
    }

    @Test
    public void getExtensionTypeFailsOnImpossibleCardinalityConstellationInSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension.extension", "1..*"),
                newElement("Extension.value[x]", "1"));

        assertCacheLoadFailure(accessor, "Unable to determine whether extension");
    }

    @Test
    public void getExtensionTypeFailsOnImpossibleCardinalityConstellationInDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithDifferential(
                newElement("some-other-element", "0..1"));

        assertCacheLoadFailure(accessor, "Unable to determine whether extension");
    }

    @Test
    public void getExtensionTypeFailsOnElementWithoutId() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement(null, "0"),
                newElement("Extension.value[x]", "1"));

        assertCacheLoadFailure(accessor, "No value present");
    }

    /* ================================================================== */
    /* getClassAnnotationForFrameworkType                                 */
    /* ================================================================== */

    @Test
    public void getClassAnnotationForFrameworkTypeDetectsResourceDef() {
        final Optional<ClassAnnotation> annotation =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(AnnotatedResource.class));

        assertThat(annotation, Matchers.is(Optional.of(ClassAnnotation.RESOURCE)));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeDetectsDatatypeDef() {
        final Optional<ClassAnnotation> annotation =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(AnnotatedDatatype.class));

        assertThat(annotation, Matchers.is(Optional.of(ClassAnnotation.DATATYPE)));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeDetectsBlock() {
        final Optional<ClassAnnotation> annotation =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(AnnotatedBlock.class));

        assertThat(annotation, Matchers.is(Optional.of(ClassAnnotation.BLOCK)));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsEmptyForUnannotatedClass() {
        final Optional<ClassAnnotation> annotation =
                this.introspector.getClassAnnotationForFrameworkType(ClassName.get(UnannotatedClass.class));

        assertThat(annotation, Matchers.is(Optional.empty()));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsEmptyForUnknownClass() {
        final Optional<ClassAnnotation> annotation = this.introspector
                .getClassAnnotationForFrameworkType(ClassName.get("de.fhlintstone.fhir.unknown", "NoSuchClass"));

        assertThat(annotation, Matchers.is(Optional.empty()));
    }

    @Test
    public void getClassAnnotationForFrameworkTypeReturnsEmptyForNonClassNameType() {
        // Anything that is not a ClassName (here: no type at all) must be ignored gracefully.
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(null);

        assertThat(annotation, Matchers.is(Optional.empty()));
    }

    /* ================================================================== */
    /* getClassAnnotation                                                 */
    /* ================================================================== */

    @Test
    public void getClassAnnotationReturnsBlockForComplexExtension() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension.extension", "1..*"),
                newElement("Extension.value[x]", "0"));

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.is(Optional.of(ClassAnnotation.BLOCK)));

        verify(this.frameworkTypeLocator, never()).determineType(any(URI.class));
    }

    @Test
    public void getClassAnnotationReturnsEmptyForSimpleExtension() throws Exception {
        final IStructureDefinitionAccessor accessor = newExtensionWithSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"));

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.is(Optional.empty()));

        verify(this.frameworkTypeLocator, never()).determineType(any(URI.class));
    }

    @Test
    public void getClassAnnotationInheritsAnnotationFromFrameworkType() throws Exception {
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("Observation", uri.toString(), "ComplexType");
        when(this.frameworkTypeLocator.determineType(uri)).thenReturn(Optional.of(ClassName.get(AnnotatedDatatype.class)));

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.is(Optional.of(ClassAnnotation.DATATYPE)));

        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
    }

    @Test
    public void getClassAnnotationReturnsBlockForBackboneElementDescendants() throws Exception {
        final URI uri = URI.create("http://example.org/StructureDefinition/MyBackbone");
        final TypeName backboneType = ClassName.get(AnnotatedBlock.class);
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("MyBackbone", uri.toString(), "ComplexType");
        when(this.frameworkTypeLocator.determineType(uri)).thenReturn(Optional.of(backboneType));
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(backboneType);

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.is(Optional.of(ClassAnnotation.BLOCK)));
    }

    @Test
    public void getClassAnnotationReturnsEmptyWhenTypeIsUnknownAndNoBaseExists() throws Exception {
        final URI uri = URI.create("http://example.org/StructureDefinition/Custom");
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("Custom", uri.toString(), "ComplexType");
        when(this.frameworkTypeLocator.determineType(uri)).thenReturn(Optional.empty());

        assertThat(this.introspector.getClassAnnotation(accessor), Matchers.is(Optional.empty()));

        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
    }

    @Test
    public void getClassAnnotationFollowsBaseDefinitionUpwards() throws Exception {
        final URI derivedUri = URI.create("http://example.org/StructureDefinition/Derived");
        final URI baseUri = URI.create("http://example.org/StructureDefinition/Base");
        final IStructureDefinitionAccessor derived =
                newStructureDefinition("Derived", derivedUri.toString(), "ComplexType");
        when(derived.getBaseDefinition()).thenReturn(Optional.of(baseUri.toString()));
        when(this.frameworkTypeLocator.determineType(derivedUri)).thenReturn(Optional.empty());

        final IBaseResource baseResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, baseUri))
                .thenReturn(Optional.of(baseResource));
        final IStructureDefinitionAccessor base =
                newStructureDefinition("Base", baseUri.toString(), "ComplexType");
        when(this.accessorProvider.provideStructureDefinitionAccessor(baseResource)).thenReturn(base);
        when(this.frameworkTypeLocator.determineType(baseUri)).thenReturn(Optional.of(ClassName.get(AnnotatedResource.class)));

        assertThat(this.introspector.getClassAnnotation(derived), Matchers.is(Optional.of(ClassAnnotation.RESOURCE)));
    }

    @Test
    public void getClassAnnotationReturnsEmptyWhenBaseDefinitionCannotBeResolved() throws Exception {
        final URI derivedUri = URI.create("http://example.org/StructureDefinition/Derived");
        final URI baseUri = URI.create("http://example.org/StructureDefinition/Missing");
        final IStructureDefinitionAccessor derived =
                newStructureDefinition("Derived", derivedUri.toString(), "ComplexType");
        when(derived.getBaseDefinition()).thenReturn(Optional.of(baseUri.toString()));
        when(this.frameworkTypeLocator.determineType(derivedUri)).thenReturn(Optional.empty());
        when(this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, baseUri))
                .thenReturn(Optional.empty());

        assertThat(this.introspector.getClassAnnotation(derived), Matchers.is(Optional.empty()));
    }

    @Test
    public void getClassAnnotationFailsOnAmbiguousBaseDefinition() throws Exception {
        final URI derivedUri = URI.create("http://example.org/StructureDefinition/Derived");
        final URI baseUri = URI.create("http://example.org/StructureDefinition/Ambiguous");
        final IStructureDefinitionAccessor derived =
                newStructureDefinition("Derived", derivedUri.toString(), "ComplexType");
        when(derived.getBaseDefinition()).thenReturn(Optional.of(baseUri.toString()));
        when(this.frameworkTypeLocator.determineType(derivedUri)).thenReturn(Optional.empty());
        when(this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, baseUri))
                .thenThrow(new AmbiguousResourceURIException(baseUri));

        final GeneratorException exception =
                expectGeneratorException(() -> this.introspector.getClassAnnotation(derived));

        assertThat(exception.getMessage(), Matchers.containsString("Ambiguous resource encountered"));
        assertThat(exception.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
    }

    /* ================================================================== */
    /* isDerivedFromPrimitiveType                                         */
    /* ================================================================== */

    @Test
    public void isDerivedFromPrimitiveTypeDelegatesToFrameworkTypeLocator() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.name", "string");
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final TypeName frameworkType = ClassName.get(UnannotatedClass.class);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string")).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(frameworkType));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkType)).thenReturn(true);

        assertTrue(this.introspector.isDerivedFromPrimitiveType(element));

        verify(this.accessorProvider, never()).provideStructureDefinitionAccessor(any(URI.class));
    }

    @Test
    public void isDerivedFromPrimitiveTypeReturnsFalseForNonPrimitiveFrameworkType() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.name", "HumanName");
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/HumanName");
        final TypeName frameworkType = ClassName.get(UnannotatedClass.class);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("HumanName")).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(frameworkType));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkType)).thenReturn(false);

        assertFalse(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeFollowsBaseDefinitionsForUnknownTypes() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("MyThing.value", "MyCustomType");
        final URI customReference = URI.create("http://example.org/StructureDefinition/MyCustomType");
        final URI baseReference = URI.create("http://example.org/StructureDefinition/MyString");
        final TypeName stringType = ClassName.get(UnannotatedClass.class);

        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("MyCustomType")).thenReturn(customReference);
        when(this.frameworkTypeLocator.determineType(customReference)).thenReturn(Optional.empty());

        final IStructureDefinitionAccessor customType =
                newStructureDefinition("MyCustomType", customReference.toString(), "ComplexType");
        when(customType.getBaseDefinition()).thenReturn(Optional.of(baseReference.toString()));
        when(this.accessorProvider.provideStructureDefinitionAccessor(customReference)).thenReturn(customType);

        final IBaseResource baseResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, baseReference))
                .thenReturn(Optional.of(baseResource));
        final IStructureDefinitionAccessor baseType =
                newStructureDefinition("MyString", baseReference.toString(), "ComplexType");
        when(this.accessorProvider.provideStructureDefinitionAccessor(baseResource)).thenReturn(baseType);
        when(this.frameworkTypeLocator.determineType(baseReference)).thenReturn(Optional.of(stringType));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(stringType)).thenReturn(true);

        assertTrue(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeReturnsFalseWhenNothingCanResolved() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("MyThing.value", "unknown-type");
        final URI reference = URI.create("http://example.org/StructureDefinition/unknown-type");
        final URI structureDefinitionUri = URI.create("http://example.org/StructureDefinition/unknown-type");
        final IStructureDefinitionAccessor structureDefinition =
                newStructureDefinition("unknown-type", structureDefinitionUri.toString(), "ComplexType");

        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("unknown-type")).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        when(this.accessorProvider.provideStructureDefinitionAccessor(reference)).thenReturn(structureDefinition);
        when(this.frameworkTypeLocator.determineType(structureDefinitionUri)).thenReturn(Optional.empty());

        assertFalse(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeReturnsFalseForMultipleTypeCodes() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.choice", "string", "integer");

        assertFalse(this.introspector.isDerivedFromPrimitiveType(element));

        verify(this.frameworkTypeLocator, never()).makeAbsoluteStructureDefinitionReference(anyString());
    }

    @Test
    public void isDerivedFromPrimitiveTypeTreatsDuplicateTypeCodesAsASingleType() throws Exception {
        final IElementDefinitionAccessor element =
                newElementDefinition("Patient.duplicate", "string", "string");
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final TypeName frameworkType = ClassName.get(UnannotatedClass.class);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string")).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(frameworkType));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkType)).thenReturn(true);

        assertTrue(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIgnoresTypeReferencesWithoutCode() throws Exception {
        final IElementDefinitionAccessor element =
                newElementDefinitionWithRefs("Patient.mixed", newTypeRef(null), newTypeRef("string"));
        final URI reference = URI.create("http://hl7.org/fhir/StructureDefinition/string");
        final TypeName frameworkType = ClassName.get(UnannotatedClass.class);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string")).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.of(frameworkType));
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkType)).thenReturn(true);

        assertTrue(this.introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeFailsWhenNoTypeCodeIsAssigned() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.name");

        final GeneratorException exception =
                expectGeneratorException(() -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(), Matchers.containsString("does not have a type code assigned"));
        assertThat(exception.getMessage(), Matchers.containsString("Patient.name"));
    }

    @Test
    public void isDerivedFromPrimitiveTypeFailsWithoutTypeCodeAndWithoutElementId() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition(null);

        final GeneratorException exception =
                expectGeneratorException(() -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(), Matchers.containsString("(no ID)"));
    }

    @Test
    public void isDerivedFromPrimitiveTypeWrapsInvalidReferenceSyntax() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.name", "string");
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string"))
                .thenThrow(new URISyntaxException("string", "Illegal character"));

        final GeneratorException exception =
                expectGeneratorException(() -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(), Matchers.containsString("Unable to resolve type reference string"));
        assertThat(exception.getMessage(), Matchers.containsString("Patient.name"));
        assertThat(exception.getCause(), Matchers.instanceOf(URISyntaxException.class));
    }

    @Test
    public void isDerivedFromPrimitiveTypeWrapsUnresolvableUriException() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("MyThing.value", "unknown-type");
        final URI reference = URI.create("http://example.org/StructureDefinition/unknown-type");
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("unknown-type")).thenReturn(reference);
        when(this.frameworkTypeLocator.determineType(reference)).thenReturn(Optional.empty());
        when(this.accessorProvider.provideStructureDefinitionAccessor(reference))
                .thenThrow(new UnresolvableURIException("Cannot resolve unknown-type"));

        final GeneratorException exception =
                expectGeneratorException(() -> this.introspector.isDerivedFromPrimitiveType(element));

        assertThat(exception.getMessage(), Matchers.containsString("Unable to resolve type reference unknown-type"));
        assertThat(exception.getCause(), Matchers.instanceOf(UnresolvableURIException.class));
    }
}
