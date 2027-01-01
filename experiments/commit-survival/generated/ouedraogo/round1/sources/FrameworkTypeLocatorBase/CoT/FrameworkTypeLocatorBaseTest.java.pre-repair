package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link FrameworkTypeLocatorBase}.
 */
public class FrameworkTypeLocatorBaseTest {

    private static final TypeName STRING_TYPE = ClassName.get(String.class);
    private static final TypeName INTEGER_TYPE = ClassName.get(Integer.class);

    private IContextProvider contextProvider;
    private StubFrameworkTypeLocator locator;

    @Before
    public void setUp() {
        contextProvider = Mockito.mock(IContextProvider.class);
        locator = new StubFrameworkTypeLocator(contextProvider);
    }

    // ------------------------------------------------------------------
    // constants / constructor
    // ------------------------------------------------------------------

    @Test
    public void hl7PrefixConstantsHaveExpectedValues() {
        assertEquals("http://hl7.org/fhir/StructureDefinition/",
                FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX);
        assertEquals("http://hl7.org/fhir/ValueSet/",
                FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX);
    }

    @Test
    public void constructorStoresContextProviderForLaterUse() {
        final StubFrameworkTypeLocator localLocator = new StubFrameworkTypeLocator(contextProvider);
        localLocator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "SomeElement", STRING_TYPE);
        // force the "wired" path first so the provider is definitely not needed
        assertTrue(localLocator.determineType(URI.create("http://example.com/Any")).isPresent());

        Mockito.doReturn(Optional.of(stubElementDefinition(String.class)))
                .when(contextProvider).getElementDefinition("SomeElement");

        final Optional<TypeName> result =
                localLocator.determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "SomeElement"));
        assertTrue(result.isPresent());
        assertEquals(STRING_TYPE.toString(), result.get().toString());
    }

    @Test
    public void constructorAcceptsNullContextProviderForWiredLookups() {
        final StubFrameworkTypeLocator nullProviderLocator = new StubFrameworkTypeLocator(null);
        nullProviderLocator.wire("http://example.com/Wired", STRING_TYPE);

        final Optional<TypeName> result = nullProviderLocator.determineType(URI.create("http://example.com/Wired"));
        assertTrue(result.isPresent());
        assertEquals(STRING_TYPE.toString(), result.get().toString());
    }

    @Test(expected = NullPointerException.class)
    public void determineTypeRequiresContextProviderForHl7StructureDefinitionUris() {
        new StubFrameworkTypeLocator(null)
                .determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"));
    }

    // ------------------------------------------------------------------
    // determineType(URI)
    // ------------------------------------------------------------------

    @Test
    public void determineTypeReturnsWiredImplementationWithoutConsultingContextProvider() {
        locator.wire("http://example.com/Custom", STRING_TYPE);

        final Optional<TypeName> result = locator.determineType(URI.create("http://example.com/Custom"));

        assertTrue(result.isPresent());
        assertEquals(STRING_TYPE.toString(), result.get().toString());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineTypePassesPlainUriStringToWiredLookup() {
        locator.determineType(URI.create("http://example.com/Whatever"));

        assertEquals("http://example.com/Whatever", locator.getLastRequestedUri());
    }

    @Test
    public void determineTypePrefersWiredImplementationForHl7Uri() {
        final String name = "Patient";
        final URI uri = URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + name);
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + name, INTEGER_TYPE);

        final Optional<TypeName> result = locator.determineType(uri);

        assertTrue(result.isPresent());
        assertEquals(INTEGER_TYPE.toString(), result.get().toString());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineTypeReturnsEmptyForUnmappedNonHl7Uri() {
        final Optional<TypeName> result = locator.determineType(URI.create("http://example.com/Unknown"));

        assertFalse(result.isPresent());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineTypeResolvesHl7StructureDefinitionViaElementDefinition() {
        final String name = "SomeElement";
        Mockito.doReturn(Optional.of(stubElementDefinition(String.class)))
                .when(contextProvider).getElementDefinition(name);

        final Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + name));

        assertTrue(result.isPresent());
        assertEquals(STRING_TYPE.toString(), result.get().toString());
        Mockito.verify(contextProvider).getElementDefinition(name);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineTypeFallsBackToResourceDefinition() {
        final String name = "Patient";
        Mockito.doReturn(Optional.empty()).when(contextProvider).getElementDefinition(name);
        Mockito.doReturn(Optional.of(stubResourceDefinition(String.class)))
                .when(contextProvider).getResourceDefinition(name);

        final Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + name));

        assertTrue(result.isPresent());
        assertEquals(STRING_TYPE.toString(), result.get().toString());
        Mockito.verify(contextProvider).getElementDefinition(name);
        Mockito.verify(contextProvider).getResourceDefinition(name);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineTypeReturnsEmptyWhenNothingIsKnownAboutTheName() {
        final String name = "Missing";
        Mockito.doReturn(Optional.empty()).when(contextProvider).getElementDefinition(name);
        Mockito.doReturn(Optional.empty()).when(contextProvider).getResourceDefinition(name);

        final Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + name));

        assertFalse(result.isPresent());
    }

    @Test
    public void determineTypeHandlesUriThatOnlyConsistsOfThePrefix() {
        Mockito.doReturn(Optional.empty()).when(contextProvider).getElementDefinition("");
        Mockito.doReturn(Optional.empty()).when(contextProvider).getResourceDefinition("");

        final Optional<TypeName> result =
                locator.determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX));

        assertFalse(result.isPresent());
        Mockito.verify(contextProvider).getElementDefinition("");
        Mockito.verify(contextProvider).getResourceDefinition("");
    }

    @Test(expected = NullPointerException.class)
    public void determineTypeRejectsNullUri() {
        locator.determineType(null);
    }

    // ------------------------------------------------------------------
    // makeAbsoluteStructureDefinitionReference(String)
    // ------------------------------------------------------------------

    @Test
    public void makeAbsoluteStructureDefinitionReferenceKeepsAbsoluteUri() throws URISyntaxException {
        final URI absolute = URI.create("http://example.com/StructureDefinition/Foo");

        assertEquals(absolute, locator.makeAbsoluteStructureDefinitionReference(absolute.toString()));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceKeepsUrnUri() throws URISyntaxException {
        final URI absolute = URI.create("urn:oid:1.2.3.4");

        assertEquals(absolute, locator.makeAbsoluteStructureDefinitionReference(absolute.toString()));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferencePrefixesRelativeReference() throws URISyntaxException {
        assertEquals(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"),
                locator.makeAbsoluteStructureDefinitionReference("Patient"));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceDoesNotDoubleThePrefix() throws URISyntaxException {
        final String alreadyAbsolute = FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient";

        assertEquals(URI.create(alreadyAbsolute), locator.makeAbsoluteStructureDefinitionReference(alreadyAbsolute));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferencePrefixesEmptyReference() throws URISyntaxException {
        assertEquals(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX),
                locator.makeAbsoluteStructureDefinitionReference(""));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceRejectsIllegalCharacters() {
        try {
            locator.makeAbsoluteStructureDefinitionReference("not a valid uri");
            fail("Expected URISyntaxException to be thrown");
        } catch (final URISyntaxException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void makeAbsoluteStructureDefinitionReferenceRejectsNull() throws URISyntaxException {
        locator.makeAbsoluteStructureDefinitionReference(null);
    }

    // ------------------------------------------------------------------
    // makeAbsoluteValueSetReference(String)
    // ------------------------------------------------------------------

    @Test
    public void makeAbsoluteValueSetReferenceKeepsAbsoluteUri() throws URISyntaxException {
        final URI absolute = URI.create("http://example.com/ValueSet/Foo");

        assertEquals(absolute, locator.makeAbsoluteValueSetReference(absolute.toString()));
    }

    @Test
    public void makeAbsoluteValueSetReferencePrefixesRelativeReference() throws URISyntaxException {
        assertEquals(URI.create(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "AdministrativeGender"),
                locator.makeAbsoluteValueSetReference("AdministrativeGender"));
    }

    @Test
    public void makeAbsoluteValueSetReferenceDoesNotUseStructureDefinitionPrefix() throws URISyntaxException {
        final URI result = locator.makeAbsoluteValueSetReference("ObservationStatus");

        assertTrue(result.toString().startsWith(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX));
        assertFalse(result.toString().startsWith(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX));
    }

    @Test
    public void makeAbsoluteValueSetReferencePrefixesEmptyReference() throws URISyntaxException {
        assertEquals(URI.create(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX),
                locator.makeAbsoluteValueSetReference(""));
    }

    @Test
    public void makeAbsoluteValueSetReferenceRejectsIllegalCharacters() {
        try {
            locator.makeAbsoluteValueSetReference("value set with spaces");
            fail("Expected URISyntaxException to be thrown");
        } catch (final URISyntaxException e) {
            assertNotNull(e.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void makeAbsoluteValueSetReferenceRejectsNull() throws URISyntaxException {
        locator.makeAbsoluteValueSetReference(null);
    }

    // ------------------------------------------------------------------
    // determineModelTypes(IElementDefinitionAccessor)
    // ------------------------------------------------------------------

    @Test
    public void determineModelTypesReturnsEmptyCollectionWhenElementHasNoTypes() throws TypeLocatorException {
        final IElementDefinitionAccessor element = mockElement(Optional.of("Observation.value"), ImmutableList.of());

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertTrue(result.isEmpty());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineModelTypesMapsTypeCodeToFrameworkType() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string", STRING_TYPE);
        final IElementDefinitionAccessor element = mockElement(Optional.of("Observation.value"),
                ImmutableList.of(mockTypeRef(Optional.of("string"), ImmutableList.of())));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertEquals(1, result.size());
        final IMappedType mappedType = result.iterator().next();
        assertEquals(Optional.of("string"), mappedType.getTypeCode());
        assertEquals(Optional.of(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string")),
                mappedType.getTypeCodeURI());
        assertFalse(mappedType.getProfile().isPresent());
        assertTrue(mappedType.getFrameworkType().isPresent());
        assertEquals(STRING_TYPE.toString(), mappedType.getFrameworkType().get().toString());
    }

    @Test
    public void determineModelTypesIgnoresUnknownTypeCode() throws TypeLocatorException {
        Mockito.doReturn(Optional.empty()).when(contextProvider).getElementDefinition("unknown-type");
        Mockito.doReturn(Optional.empty()).when(contextProvider).getResourceDefinition("unknown-type");

        final IElementDefinitionAccessor element = mockElement(Optional.of("Observation.value"),
                ImmutableList.of(mockTypeRef(Optional.of("unknown-type"), ImmutableList.of())));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertTrue(result.isEmpty());
    }

    @Test
    public void determineModelTypesCollectsOneMappedTypePerTypeCode() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string", STRING_TYPE);
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "integer", INTEGER_TYPE);

        final IElementDefinitionAccessor element = mockElement(Optional.of("Questionnaire.item"),
                ImmutableList.of(mockTypeRef(Optional.of("string"), ImmutableList.of()),
                        mockTypeRef(Optional.of("integer"), ImmutableList.of())));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertEquals(2, result.size());
    }

    @Test
    public void determineModelTypesUsesProfileInsteadOfTypeCode() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient", INTEGER_TYPE);
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "BackboneElement", STRING_TYPE);

        final IElementDefinitionAccessor element = mockElement(Optional.of("Some.element"),
                ImmutableList.of(mockTypeRef(Optional.of("BackboneElement"),
                        ImmutableList.of(mockCanonical(Optional.of("Patient"))))));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertEquals(1, result.size());
        final IMappedType mappedType = result.iterator().next();
        assertEquals(Optional.of("Patient"), mappedType.getProfile());
        assertEquals(Optional.of(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient")),
                mappedType.getProfileURI());
        assertEquals(Optional.of("BackboneElement"), mappedType.getTypeCode());
        assertEquals(Optional.of(URI.create(
                        FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "BackboneElement")),
                mappedType.getTypeCodeURI());
        assertEquals(INTEGER_TYPE.toString(), mappedType.getFrameworkType().get().toString());
    }

    @Test
    public void determineModelTypesResolvesProfileEvenWithoutTypeCode() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient", INTEGER_TYPE);

        final IElementDefinitionAccessor element = mockElement(Optional.of("Some.element"),
                ImmutableList.of(mockTypeRef(Optional.empty(),
                        ImmutableList.of(mockCanonical(Optional.of("Patient"))))));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertEquals(1, result.size());
        final IMappedType mappedType = result.iterator().next();
        assertFalse(mappedType.getTypeCode().isPresent());
        assertFalse(mappedType.getTypeCodeURI().isPresent());
        assertEquals(INTEGER_TYPE.toString(), mappedType.getFrameworkType().get().toString());
    }

    @Test
    public void determineModelTypesWithoutTypeCodeAndWithoutProfileYieldsNothing() throws TypeLocatorException {
        final IElementDefinitionAccessor element = mockElement(Optional.of("Some.element"),
                ImmutableList.of(mockTypeRef(Optional.empty(), ImmutableList.of())));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertTrue(result.isEmpty());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineModelTypesThrowsForInvalidProfileUri() throws TypeLocatorException {
        final IElementDefinitionAccessor element = mockElement(Optional.of("Broken.element"),
                ImmutableList.of(mockTypeRef(Optional.empty(),
                        ImmutableList.of(mockCanonical(Optional.of("not a valid profile"))))));

        try {
            locator.determineModelTypes(element);
            fail("Expected TypeLocatorException to be thrown");
        } catch (final TypeLocatorException e) {
            assertTrue(e.getMessage().contains("Broken.element"));
            assertTrue(e.getMessage().contains("invalid type profile URI"));
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void determineModelTypesThrowsForInvalidTypeCodeUri() throws TypeLocatorException {
        final IElementDefinitionAccessor element = mockElement(Optional.of("Broken.code"),
                ImmutableList.of(mockTypeRef(Optional.of("not a valid type code"), ImmutableList.of())));

        try {
            locator.determineModelTypes(element);
            fail("Expected TypeLocatorException to be thrown");
        } catch (final TypeLocatorException e) {
            assertTrue(e.getMessage().contains("Broken.code"));
            assertTrue(e.getMessage().contains("invalid type code URI"));
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void determineModelTypesSwallowsInvalidTypeCodeWhenProfileResolves() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient", INTEGER_TYPE);

        final IElementDefinitionAccessor element = mockElement(Optional.of("Mixed.element"),
                ImmutableList.of(mockTypeRef(Optional.of("bad type code"),
                        ImmutableList.of(mockCanonical(Optional.of("Patient"))))));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertEquals(1, result.size());
        final IMappedType mappedType = result.iterator().next();
        assertEquals(Optional.of("bad type code"), mappedType.getTypeCode());
        assertFalse(mappedType.getTypeCodeURI().isPresent());
        assertEquals(INTEGER_TYPE.toString(), mappedType.getFrameworkType().get().toString());
    }

    @Test
    public void determineModelTypesUsesPlaceholderForElementsWithoutId() throws TypeLocatorException {
        final IElementDefinitionAccessor element = mockElement(Optional.empty(),
                ImmutableList.of(mockTypeRef(Optional.empty(),
                        ImmutableList.of(mockCanonical(Optional.of("not a valid profile"))))));

        try {
            locator.determineModelTypes(element);
            fail("Expected TypeLocatorException to be thrown");
        } catch (final TypeLocatorException e) {
            assertTrue(e.getMessage().contains("(no ID)"));
        }
    }

    @Test
    public void determineModelTypesFailsWhenProfileValueIsMissing() throws TypeLocatorException {
        final IElementDefinitionAccessor element = mockElement(Optional.of("Empty.profile"),
                ImmutableList.of(mockTypeRef(Optional.of("string"),
                        ImmutableList.of(mockCanonical(Optional.empty())))));

        try {
            locator.determineModelTypes(element);
            fail("Expected NoSuchElementException to be thrown");
        } catch (final NoSuchElementException e) {
            // documented behaviour of Optional#orElseThrow()
        }
    }

    // ------------------------------------------------------------------
    // determineModelTypes(IElementDefinitionAccessor, Function)
    // ------------------------------------------------------------------

    @Test
    public void determineModelTypesAppliesPreferredTypeMapperToProfile() throws TypeLocatorException {
        final Function<URI, Optional<TypeName>> mapper = uri -> Optional.of(INTEGER_TYPE);
        final IElementDefinitionAccessor element = mockElement(Optional.of("Some.element"),
                ImmutableList.of(mockTypeRef(Optional.of("BackboneElement"),
                        ImmutableList.of(mockCanonical(Optional.of("Patient"))))));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, mapper);

        assertEquals(1, result.size());
        final IMappedType mappedType = result.iterator().next();
        assertEquals(Optional.of("Patient"), mappedType.getProfile());
        assertTrue(mappedType.getPreferredType().isPresent());
        assertEquals(INTEGER_TYPE.toString(), mappedType.getPreferredType().get().toString());
        assertFalse(mappedType.getFrameworkType().isPresent());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineModelTypesAppliesPreferredTypeMapperToTypeCode() throws TypeLocatorException {
        final Function<URI, Optional<TypeName>> mapper = uri -> Optional.of(INTEGER_TYPE);
        final IElementDefinitionAccessor element = mockElement(Optional.of("Some.element"),
                ImmutableList.of(mockTypeRef(Optional.of("string"), ImmutableList.of())));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, mapper);

        assertEquals(1, result.size());
        final IMappedType mappedType = result.iterator().next();
        assertFalse(mappedType.getProfile().isPresent());
        assertEquals(Optional.of("string"), mappedType.getTypeCode());
        assertTrue(mappedType.getPreferredType().isPresent());
        assertEquals(INTEGER_TYPE.toString(), mappedType.getPreferredType().get().toString());
        assertFalse(mappedType.getFrameworkType().isPresent());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineModelTypesFallsBackToFrameworkTypeWhenMapperReturnsEmpty() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string", STRING_TYPE);
        final Function<URI, Optional<TypeName>> mapper = uri -> Optional.empty();
        final IElementDefinitionAccessor element = mockElement(Optional.of("Observation.value"),
                ImmutableList.of(mockTypeRef(Optional.of("string"), ImmutableList.of())));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, mapper);

        assertEquals(1, result.size());
        final IMappedType mappedType = result.iterator().next();
        assertFalse(mappedType.getPreferredType().isPresent());
        assertTrue(mappedType.getFrameworkType().isPresent());
        assertEquals(STRING_TYPE.toString(), mappedType.getFrameworkType().get().toString());
    }

    @Test
    public void determineModelTypesWithMapperStillReturnsEmptyForTypelessElement() throws TypeLocatorException {
        final IElementDefinitionAccessor element = mockElement(Optional.of("Observation.value"), ImmutableList.of());

        final ImmutableCollection<IMappedType> result =
                locator.determineModelTypes(element, uri -> Optional.of(INTEGER_TYPE));

        assertTrue(result.isEmpty());
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    @Test
    public void determineModelTypesWithMapperPropagatesTypeLocatorException() throws TypeLocatorException {
        final Function<URI, Optional<TypeName>> mapper = uri -> Optional.of(INTEGER_TYPE);
        final IElementDefinitionAccessor element = mockElement(Optional.of("Broken.element"),
                ImmutableList.of(mockTypeRef(Optional.of("not a valid type code"), ImmutableList.of())));

        try {
            locator.determineModelTypes(element, mapper);
            fail("Expected TypeLocatorException to be thrown");
        } catch (final TypeLocatorException e) {
            assertTrue(e.getMessage().contains("invalid type code URI"));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    @SuppressWarnings("rawtypes")
    private static BaseRuntimeElementDefinition stubElementDefinition(final Class<?> implementingClass) {
        final BaseRuntimeElementDefinition definition = Mockito.mock(BaseRuntimeElementDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        return definition;
    }

    private static RuntimeResourceDefinition stubResourceDefinition(final Class<?> implementingClass) {
        final RuntimeResourceDefinition definition = Mockito.mock(RuntimeResourceDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        return definition;
    }

    private static IElementDefinitionAccessor mockElement(final Optional<String> id,
            final ImmutableList<IElementTypeRefComponentAccessor> types) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(id);
        Mockito.when(element.getType()).thenReturn(types);
        return element;
    }

    private static IElementTypeRefComponentAccessor mockTypeRef(final Optional<String> code,
            final ImmutableList<ICanonicalTypeAccessor> profiles) {
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(typeRef.getCode()).thenReturn(code);
        Mockito.when(typeRef.getProfile()).thenReturn(profiles);
        return typeRef;
    }

    private static ICanonicalTypeAccessor mockCanonical(final Optional<String> value) {
        final ICanonicalTypeAccessor canonical = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(canonical.getValue()).thenReturn(value);
        return canonical;
    }

    /**
     * Concrete test implementation of the abstract base class. All remaining
     * {@link IFrameworkTypeLocator} operations are stubbed out with trivial answers.
     */
    private static final class StubFrameworkTypeLocator extends FrameworkTypeLocatorBase {

        private final Map<String, TypeName> wiredImplementations = new HashMap<>();
        private String lastRequestedUri;

        private StubFrameworkTypeLocator(final IContextProvider contextProvider) {
            super(contextProvider);
        }

        private void wire(final String resourceUri, final TypeName typeName) {
            wiredImplementations.put(resourceUri, typeName);
        }

        private String getLastRequestedUri() {
            return lastRequestedUri;
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(final String resourceURI) {
            lastRequestedUri = resourceURI;
            return Optional.ofNullable(wiredImplementations.get(resourceURI));
        }

        @Override
        public TypeName getPrimitiveType(final PrimitiveDatatype type) {
            return STRING_TYPE;
        }

        @Override
        public TypeName getConfigurationType() {
            return STRING_TYPE;
        }

        @Override
        public TypeName getBackboneElementType() {
            return STRING_TYPE;
        }

        @Override
        public TypeName getExtensionType() {
            return STRING_TYPE;
        }

        @Override
        public TypeName getBaseType() {
            return STRING_TYPE;
        }

        @Override
        public TypeName getGenericType() {
            return STRING_TYPE;
        }

        @Override
        public TypeName getCodingType() {
            return STRING_TYPE;
        }

        @Override
        public TypeName getPropertyType() {
            return STRING_TYPE;
        }

        @Override
        public boolean isDerivedFromPrimitiveType(final TypeName type) {
            return false;
        }

        @Override
        public Optional<String> getBaseCastingMethod(final TypeName targetType) {
            return Optional.empty();
        }

        @Override
        public Optional<TypeName> determinePrimitiveType(final TypeName frameworkType) {
            assertNull(frameworkType);
            return Optional.empty();
        }
    }
}
