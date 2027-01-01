package de.fhlintstone.fhir;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;

/**
 * Tests for {@link StructureDefinitionIntrospector}.
 *
 * <p>Note on exception semantics: the {@code extensionTypeCache} is a Guava {@code LoadingCache} whose
 * {@code CacheLoader} only ever throws <em>unchecked</em> exceptions. Guava therefore never reports them as
 * {@link java.util.concurrent.ExecutionException}, which means the {@code GeneratorException} branch inside
 * {@code getExtensionType} cannot be reached through the loader. All loader related error tests below are hence
 * written against the full cause chain instead of expecting a single, fixed exception type.</p>
 */
public class StructureDefinitionIntrospectorTest {

    private static final String SIMPLE_EXTENSION_URL =
            "http://example.org/fhir/StructureDefinition/SimpleExtension";
    private static final String COMPLEX_EXTENSION_URL =
            "http://example.org/fhir/StructureDefinition/ComplexExtension";
    private static final String BACKBONE_DERIVATIVE_URL =
            "http://example.org/fhir/StructureDefinition/MyBackbone";
    private static final String PLAIN_DERIVATION_URL =
            "http://example.org/fhir/StructureDefinition/MyObservation";
    private static final String BASE_DEFINITION_URL =
            "http://example.org/fhir/StructureDefinition/MyBase";
    private static final String STRING_SD_URL = "http://example.org/fhir/StructureDefinition/MyString";

    private static final TypeName PRIMITIVE_FRAMEWORK_TYPE = ClassName.get("java.lang", "Boolean");
    private static final TypeName COMPLEX_FRAMEWORK_TYPE = ClassName.get("org.hl7.fhir.r4.model", "string");
    private static final TypeName BACKBONE_FRAMEWORK_TYPE =
            ClassName.get("org.hl7.fhir.r4.model", "BackboneElement");

    private IAccessorProvider accessorProvider;
    private IPackageRegistry packageRegistry;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private StructureDefinitionIntrospector introspector;

    @Before
    public void setUp() {
        // A fresh instance per test: the extension type cache is instance state.
        accessorProvider = Mockito.mock(IAccessorProvider.class);
        packageRegistry = Mockito.mock(IPackageRegistry.class);
        frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        introspector = new StructureDefinitionIntrospector(accessorProvider, packageRegistry, frameworkTypeLocator);
    }

    // ------------------------------------------------------------------------------------------------
    // getExtensionType - typical use cases
    // ------------------------------------------------------------------------------------------------

    @Test
    public void getExtensionTypeDetectsSimpleExtensionFromSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("SimpleExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"))));

        assertEquals(ExtensionType.SIMPLE, introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeDetectsComplexExtensionFromSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("ComplexExtension", COMPLEX_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "1"),
                newElement("Extension.value[x]", "0"))));

        assertEquals(ExtensionType.COMPLEX, introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypePrefersSnapshotOverDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("MixedExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"))));
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.extension", "1"),
                newElement("Extension.value[x]", "0"))));

        assertEquals(ExtensionType.SIMPLE, introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeDetectsComplexExtensionFromDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("ComplexExtension", COMPLEX_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.extension", "1"),
                newElement("Extension.value[x]", "0"))));

        assertEquals(ExtensionType.COMPLEX, introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeUsesHardCodedDefaultsForMissingDifferentialElements() throws Exception {
        // No Extension.value[x] element -> max defaults to "1", extension element restricted to ..0 -> SIMPLE
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("PartialExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.url", "1"),
                newElement("Extension.extension", "0"))));

        assertEquals(ExtensionType.SIMPLE, introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeUsesHardCodedDefaultsForMissingExtensionElement() throws Exception {
        // No Extension.extension element -> max defaults to "*", value[x] restricted to ..0 -> COMPLEX
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("PartialExtension", COMPLEX_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.url", "1"),
                newElement("Extension.value[x]", "0"))));

        assertEquals(ExtensionType.COMPLEX, introspector.getExtensionType(accessor));
    }

    @Test
    public void getExtensionTypeIsNoneForNonExtensionStructureDefinitions() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("MyObservation", PLAIN_DERIVATION_URL, "Observation", null);

        assertEquals(ExtensionType.NONE, introspector.getExtensionType(accessor));

        Mockito.verify(accessor, Mockito.never()).getSnapshot();
        Mockito.verify(accessor, Mockito.never()).getDifferential();
    }

    @Test
    public void getExtensionTypeResultIsCachedPerStructureDefinition() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("SimpleExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"))));

        assertEquals(ExtensionType.SIMPLE, introspector.getExtensionType(accessor));
        assertEquals(ExtensionType.SIMPLE, introspector.getExtensionType(accessor));
        assertEquals(ExtensionType.SIMPLE, introspector.getExtensionType(accessor));

        // getType() is only consulted inside the cache loader -> the loader ran exactly once
        Mockito.verify(accessor, Mockito.times(1)).getType();
        Mockito.verify(accessor, Mockito.times(1)).getSnapshot();
    }

    // ------------------------------------------------------------------------------------------------
    // getExtensionType - error scenarios (loader failures are surfaced as unchecked exceptions)
    // ------------------------------------------------------------------------------------------------

    @Test
    public void getExtensionTypeFailsWhenUrlIsMissing() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("BrokenExtension", null, "Extension", null);

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for a StructureDefinition without URL", failure);
        assertTrue(describe(failure), describe(failure).contains("Unable to determine URL of StructureDefinition"));
    }

    @Test
    public void getExtensionTypeFailsWhenTypeIsMissing() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("BrokenExtension", SIMPLE_EXTENSION_URL, null, null);

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for a StructureDefinition without type", failure);
        assertTrue(describe(failure), describe(failure).contains("Unable to determine type of StructureDefinition"));
    }

    @Test
    public void getExtensionTypeFailsWhenNeitherSnapshotNorDifferentialIsPresent() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("BrokenExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.empty());

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for a StructureDefinition without views", failure);
        assertTrue(describe(failure), describe(failure)
                .contains("does not have snapshot or differential view"));
        assertTrue(describe(failure), describe(failure).contains(SIMPLE_EXTENSION_URL));
    }

    @Test
    public void getExtensionTypeFailsOnEmptySnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("EmptySnapshotExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot()));

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for an empty snapshot", failure);
        assertTrue(describe(failure), describe(failure).contains("has empty snapshot"));
    }

    @Test
    public void getExtensionTypeFailsOnEmptyDifferential() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("EmptyDifferentialExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential()));

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for an empty differential", failure);
        assertTrue(describe(failure), describe(failure).contains("has empty differential"));
    }

    @Test
    public void getExtensionTypeFailsWhenExtensionElementIsMissingInSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("BrokenExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.value[x]", "1"))));

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for a snapshot without Extension.extension", failure);
        assertTrue(describe(failure), describe(failure)
                .contains("Extension.extension is missing in StructureDefinition"));
    }

    @Test
    public void getExtensionTypeFailsWhenValueElementIsMissingInSnapshot() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("BrokenExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"))));

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for a snapshot without Extension.value[x]", failure);
        assertTrue(describe(failure), describe(failure)
                .contains("Extension.value[x] is missing in StructureDefinition"));
    }

    @Test
    public void getExtensionTypeFailsOnImpossibleMaxConstellation() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("ImpossibleExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "0"))));

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for max=0 on both elements", failure);
        assertTrue(describe(failure), describe(failure)
                .contains("Unable to determine whether extension"));
    }

    @Test
    public void getExtensionTypeFailsOnAmbiguousDifferentialDefaults() throws Exception {
        // Neither relevant element present -> "*" / "1" -> not simple, not complex
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("AmbiguousExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(newDifferential(
                newElement("Extension.url", "1"))));

        final Throwable failure = captureFailure(() -> introspector.getExtensionType(accessor));

        assertNotNull("Expected a failure for ambiguous differential defaults", failure);
        assertTrue(describe(failure), describe(failure)
                .contains("Unable to determine whether extension"));
    }

    // ------------------------------------------------------------------------------------------------
    // getClassAnnotationForFrameworkType
    // ------------------------------------------------------------------------------------------------

    @Test
    public void classAnnotationForFrameworkTypeIsAbsentForNonClassTypeNames() {
        final Optional<ClassAnnotation> annotation =
                introspector.getClassAnnotationForFrameworkType(TypeName.get(String[].class));

        assertFalse("Array types cannot carry FHIR annotations", annotation.isPresent());
    }

    @Test
    public void classAnnotationForFrameworkTypeIsAbsentForUnannotatedFrameworkClasses() {
        final Optional<ClassAnnotation> annotation =
                introspector.getClassAnnotationForFrameworkType(TypeName.get(String.class));

        assertFalse("java.lang.String carries no FHIR annotation", annotation.isPresent());
    }

    @Test
    public void classAnnotationForFrameworkTypeIsAbsentForUnknownFrameworkClasses() {
        final Optional<ClassAnnotation> annotation = introspector.getClassAnnotationForFrameworkType(
                ClassName.get("de.fhlintstone.fhir.notonclasspath", "NotOnTheClassPath"));

        assertFalse("ClassNotFoundException is swallowed and treated as 'no annotation'", annotation.isPresent());
    }

    // ------------------------------------------------------------------------------------------------
    // getClassAnnotation
    // ------------------------------------------------------------------------------------------------

    @Test
    public void classAnnotationForComplexExtensionIsBlock() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("ComplexExtension", COMPLEX_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "1"),
                newElement("Extension.value[x]", "0"))));

        assertEquals(Optional.of(ClassAnnotation.BLOCK), introspector.getClassAnnotation(accessor));
    }

    @Test
    public void classAnnotationForSimpleExtensionIsEmpty() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("SimpleExtension", SIMPLE_EXTENSION_URL, "Extension", null);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(newSnapshot(
                newElement("Extension.extension", "0"),
                newElement("Extension.value[x]", "1"))));

        assertEquals(Optional.empty(), introspector.getClassAnnotation(accessor));
    }

    @Test
    public void classAnnotationForBackboneElementDerivativesIsBlock() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("MyBackbone", BACKBONE_DERIVATIVE_URL, "ComplexType", null);
        Mockito.when(frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_FRAMEWORK_TYPE);
        Mockito.when(frameworkTypeLocator.determineType(URI.create(BACKBONE_DERIVATIVE_URL)))
                .thenReturn(Optional.of(BACKBONE_FRAMEWORK_TYPE));

        assertEquals(Optional.of(ClassAnnotation.BLOCK), introspector.getClassAnnotation(accessor));
    }

    @Test
    public void classAnnotationInheritsUnannotatedFrameworkTypeAndStopsAtRoot() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("MyObservation", PLAIN_DERIVATION_URL, "Observation", null);
        Mockito.when(frameworkTypeLocator.determineType(URI.create(PLAIN_DERIVATION_URL)))
                .thenReturn(Optional.of(COMPLEX_FRAMEWORK_TYPE));

        assertEquals(Optional.empty(), introspector.getClassAnnotation(accessor));

        Mockito.verify(packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
    }

    @Test
    public void classAnnotationIsEmptyWhenBaseDefinitionCannotBeResolved() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("MyObservation", PLAIN_DERIVATION_URL, "Observation", BASE_DEFINITION_URL);
        Mockito.when(frameworkTypeLocator.determineType(URI.create(PLAIN_DERIVATION_URL)))
                .thenReturn(Optional.empty());
        Mockito.when(packageRegistry.getUniqueResource(
                        FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_DEFINITION_URL)))
                .thenReturn(Optional.empty());

        assertEquals(Optional.empty(), introspector.getClassAnnotation(accessor));
    }

    @Test
    public void classAnnotationFailsWhenBaseDefinitionIsAmbiguous() throws Exception {
        final IStructureDefinitionAccessor accessor =
                newStructureDefinition("MyObservation", PLAIN_DERIVATION_URL, "Observation", BASE_DEFINITION_URL);
        Mockito.when(frameworkTypeLocator.determineType(URI.create(PLAIN_DERIVATION_URL)))
                .thenReturn(Optional.empty());
        Mockito.when(packageRegistry.getUniqueResource(
                        FhirResourceType.STRUCTURE_DEFINITION, URI.create(BASE_DEFINITION_URL)))
                .thenThrow(new AmbiguousResourceURIException(URI.create(BASE_DEFINITION_URL)));

        try {
            introspector.getClassAnnotation(accessor);
            fail("Expected a GeneratorException for an ambiguous base definition");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(
                    "Ambiguous resource encountered when resolving bases of StructureDefinition MyObservation"));
            assertTrue(e.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // isDerivedFromPrimitiveType
    // ------------------------------------------------------------------------------------------------

    @Test
    public void isDerivedFromPrimitiveTypeUsesKnownFrameworkTypes() throws Exception {
        final URI typeReference = URI.create("http://hl7.org/fhir/StructureDefinition/boolean");
        final IElementDefinitionAccessor element = newElementDefinition("Patient.active", "boolean");
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("boolean"))
                .thenReturn(typeReference);
        Mockito.when(frameworkTypeLocator.determineType(typeReference))
                .thenReturn(Optional.of(PRIMITIVE_FRAMEWORK_TYPE));
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(PRIMITIVE_FRAMEWORK_TYPE)).thenReturn(true);

        assertTrue(introspector.isDerivedFromPrimitiveType(element));

        Mockito.verifyNoMoreInteractions(accessorProvider);
    }

    @Test
    public void isDerivedFromPrimitiveTypeFallsBackToTheBaseStructureHierarchy() throws Exception {
        final URI typeReference = URI.create(STRING_SD_URL);
        final IElementDefinitionAccessor element = newElementDefinition("HumanName.family", "string");
        final IStructureDefinitionAccessor stringDefinition =
                newStructureDefinition("string", STRING_SD_URL, "string", null);
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string"))
                .thenReturn(typeReference);
        // First lookup (direct framework type) fails, second lookup (via the resolved StructureDefinition) hits
        Mockito.when(frameworkTypeLocator.determineType(typeReference))
                .thenReturn(Optional.empty(), Optional.of(PRIMITIVE_FRAMEWORK_TYPE));
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(typeReference)).thenReturn(stringDefinition);
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(PRIMITIVE_FRAMEWORK_TYPE)).thenReturn(true);

        assertTrue(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIsFalseForNonPrimitiveTypes() throws Exception {
        final URI typeReference = URI.create(STRING_SD_URL);
        final IElementDefinitionAccessor element = newElementDefinition("HumanName.family", "string");
        final IStructureDefinitionAccessor stringDefinition =
                newStructureDefinition("string", STRING_SD_URL, "string", null);
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string"))
                .thenReturn(typeReference);
        Mockito.when(frameworkTypeLocator.determineType(typeReference))
                .thenReturn(Optional.empty(), Optional.of(COMPLEX_FRAMEWORK_TYPE));
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(typeReference)).thenReturn(stringDefinition);
        Mockito.when(frameworkTypeLocator.isDerivedFromPrimitiveType(COMPLEX_FRAMEWORK_TYPE)).thenReturn(false);

        assertFalse(introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIsFalseWhenNothingCanBeResolved() throws Exception {
        final URI typeReference = URI.create(STRING_SD_URL);
        final IElementDefinitionAccessor element = newElementDefinition("HumanName.family", "string");
        final IStructureDefinitionAccessor unknownDefinition =
                newStructureDefinition("(unknown)", STRING_SD_URL, "string", null);
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("string"))
                .thenReturn(typeReference);
        Mockito.when(frameworkTypeLocator.determineType(typeReference)).thenReturn(Optional.empty());
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(typeReference)).thenReturn(unknownDefinition);

        assertFalse("Unresolvable types default to 'not primitive'",
                introspector.isDerivedFromPrimitiveType(element));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIsFalseForElementsWithMultipleTypes() throws Exception {
        final IElementDefinitionAccessor element =
                newElementDefinition("Observation.value[x]", "string", "integer");

        assertFalse(introspector.isDerivedFromPrimitiveType(element));

        Mockito.verify(frameworkTypeLocator, Mockito.never())
                .makeAbsoluteStructureDefinitionReference(Mockito.anyString());
    }

    @Test
    public void isDerivedFromPrimitiveTypeFailsForElementWithoutTypeCodes() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.deceased[x]");

        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException for an element without type code");
        } catch (final GeneratorException e) {
            assertEquals("Element Patient.deceased[x] does not have a type code assigned", e.getMessage());
        }
    }

    @Test
    public void isDerivedFromPrimitiveTypeFailsForElementWithoutTypeCodesAndId() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition(null, (String) null);

        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException for an element without type code");
        } catch (final GeneratorException e) {
            assertEquals("Element (no ID) does not have a type code assigned", e.getMessage());
        }
    }

    @Test
    public void isDerivedFromPrimitiveTypeWrapsSyntaxErrors() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.active", "broken");
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("broken"))
                .thenThrow(new URISyntaxException("<", "Illegal character in URI"));

        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException for an unparseable type reference");
        } catch (final GeneratorException e) {
            assertEquals("Unable to resolve type reference broken of element Patient.active", e.getMessage());
            assertTrue(e.getCause() instanceof URISyntaxException);
        }
    }

    @Test
    public void isDerivedFromPrimitiveTypeWrapsUnresolvableReferences() throws Exception {
        final IElementDefinitionAccessor element = newElementDefinition("Patient.active", "unresolvable");
        Mockito.when(frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("unresolvable"))
                .thenThrow(new UnresolvableURIException("http://hl7.org/fhir/StructureDefinition/unresolvable"));

        try {
            introspector.isDerivedFromPrimitiveType(element);
            fail("Expected a GeneratorException for an unresolvable type reference");
        } catch (final GeneratorException e) {
            assertEquals("Unable to resolve type reference unresolvable of element Patient.active", e.getMessage());
            assertTrue(e.getCause() instanceof UnresolvableURIException);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Fixtures / helpers
    // ------------------------------------------------------------------------------------------------

    /** Anything thrown by the call under test, no matter how Guava wrapped it. */
    private static Throwable captureFailure(final ThrowingAction action) {
        try {
            action.run();
            return null;
        } catch (final Throwable failure) {
            return failure;
        }
    }

    /** Human readable rendering of the whole cause chain, used for tolerant assertions. */
    private static String describe(final Throwable throwable) {
        final StringBuilder description = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            description.append(current.getClass().getName())
                    .append(": ")
                    .append(current.getMessage())
                    .append('\n');
            final Throwable cause = current.getCause();
            current = (cause == current) ? null : cause;
        }
        return description.toString();
    }

    private static IStructureDefinitionAccessor newStructureDefinition(
            final String name, final String url, final String type, final String baseDefinition) {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getType()).thenReturn(Optional.ofNullable(type));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.ofNullable(baseDefinition));
        return accessor;
    }

    private static IElementDefinitionAccessor newElement(final String id, final String max) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        Mockito.when(element.getMax()).thenReturn(Optional.ofNullable(max));
        return element;
    }

    private static IStructureDefinitionSnapshotComponentAccessor newSnapshot(
            final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionSnapshotComponentAccessor snapshot =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(snapshot.getElement()).thenReturn(ImmutableList.copyOf(elements));
        return snapshot;
    }

    private static IStructureDefinitionDifferentialComponentAccessor newDifferential(
            final IElementDefinitionAccessor... elements) {
        final IStructureDefinitionDifferentialComponentAccessor differential =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(differential.getElement()).thenReturn(ImmutableList.copyOf(elements));
        return differential;
    }

    private static IElementDefinitionAccessor newElementDefinition(final String id, final String... typeCodes) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        final List<IElementTypeRefComponentAccessor> references = new ArrayList<>();
        for (final String typeCode : typeCodes) {
            final IElementTypeRefComponentAccessor reference =
                    Mockito.mock(IElementTypeRefComponentAccessor.class);
            Mockito.when(reference.getCode()).thenReturn(Optional.ofNullable(typeCode));
            references.add(reference);
        }
        Mockito.when(element.getType()).thenReturn(ImmutableList.copyOf(references));
        return element;
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}
