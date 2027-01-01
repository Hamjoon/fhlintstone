
package de.fhlintstone.accessors.implementations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link FrameworkTypeLocatorBase}.
 */
public class FrameworkTypeLocatorBaseTest {

    /** A dummy type used as a "generated"/wired implementation. */
    static final class WiredType {
    }

    /** Another dummy type used to distinguish mappings. */
    static final class OtherType {
    }

    private static final TypeName WIRED_TYPE = ClassName.get(WiredType.class);
    private static final TypeName OTHER_TYPE = ClassName.get(OtherType.class);
    private static final TypeName STRING_TYPE = ClassName.get(String.class);
    private static final TypeName INTEGER_TYPE = ClassName.get(Integer.class);

    private static final String WIRED_URI = "https://example.com/fhir/WiredType";
    private static final String PATIENT_PROFILE_URI =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient";

    /** Concrete test implementation of the abstract base locator. */
    private static final class TestFrameworkTypeLocator extends FrameworkTypeLocatorBase {

        private final Map<String, TypeName> wiredTypes = new HashMap<>();

        private TestFrameworkTypeLocator(IContextProvider contextProvider) {
            super(contextProvider);
        }

        private void wire(String uri, TypeName typeName) {
            wiredTypes.put(uri, typeName);
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(String resourceURI) {
            return Optional.ofNullable(wiredTypes.get(resourceURI));
        }
    }

    private IContextProvider contextProvider;
    private TestFrameworkTypeLocator locator;

    @Before
    public void setUp() {
        contextProvider = mock(IContextProvider.class);
        when(contextProvider.getElementDefinition(anyString())).thenReturn(Optional.empty());
        when(contextProvider.getResourceDefinition(anyString())).thenReturn(Optional.empty());
        locator = new TestFrameworkTypeLocator(contextProvider);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IElementTypeRefComponentAccessor typeRef(Optional<String> code, String... profiles) {
        final IElementTypeRefComponentAccessor type = mock(IElementTypeRefComponentAccessor.class);
        when(type.getCode()).thenReturn(code);
        final ImmutableList.Builder<ICanonicalTypeAccessor> builder = ImmutableList.builder();
        for (final String profile : profiles) {
            final ICanonicalTypeAccessor canonical = mock(ICanonicalTypeAccessor.class);
            when(canonical.getValue()).thenReturn(Optional.of(profile));
            builder.add(canonical);
        }
        when(type.getProfile()).thenReturn(builder.build());
        return type;
    }

    private static IElementDefinitionAccessor elementDefinition(
            String id, IElementTypeRefComponentAccessor... types) {
        final IElementDefinitionAccessor element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(Optional.ofNullable(id));
        when(element.getPath()).thenReturn(Optional.of("dummy.path"));
        when(element.getType()).thenReturn(ImmutableList.copyOf(types));
        return element;
    }

    private static IMappedType only(ImmutableCollection<IMappedType> types) {
        assertEquals(1, types.size());
        return types.iterator().next();
    }

    // ------------------------------------------------------------------
    // constants
    // ------------------------------------------------------------------

    @Test
    public void testPrefixConstants() {
        assertEquals("http://hl7.org/fhir/StructureDefinition/",
                FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX);
        assertEquals("http://hl7.org/fhir/ValueSet/",
                FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX);
    }

    // ------------------------------------------------------------------
    // determineType
    // ------------------------------------------------------------------

    @Test
    public void testDetermineTypeUsesWiredImplementation() {
        locator.wire(WIRED_URI, WIRED_TYPE);

        final Optional<TypeName> result = locator.determineType(URI.create(WIRED_URI));

        assertEquals(Optional.of(WIRED_TYPE), result);
        verify(contextProvider, never()).getElementDefinition(anyString());
        verify(contextProvider, never()).getResourceDefinition(anyString());
    }

    @Test
    public void testDetermineTypeReturnsEmptyForUnknownUriWithoutPrefix() {
        final Optional<TypeName> result = locator.determineType(URI.create("https://example.com/Unknown"));

        assertEquals(Optional.empty(), result);
        verify(contextProvider, never()).getElementDefinition(anyString());
        verify(contextProvider, never()).getResourceDefinition(anyString());
    }

    @Test
    public void testDetermineTypeConsultsContextProviderForHl7StructureDefinition() {
        final URI uri = URI.create(PATIENT_PROFILE_URI);

        final Optional<TypeName> result = locator.determineType(uri);

        assertEquals(Optional.empty(), result);
        verify(contextProvider).getElementDefinition("Patient");
        verify(contextProvider).getResourceDefinition("Patient");
    }

    @Test
    public void testDetermineTypeReturnsEmptyForHl7PrefixWithoutDefinitions() {
        final URI uri = URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "SomeUnknownThing");

        assertEquals(Optional.empty(), locator.determineType(uri));
    }

    // ------------------------------------------------------------------
    // makeAbsoluteStructureDefinitionReference
    // ------------------------------------------------------------------

    @Test
    public void testMakeAbsoluteStructureDefinitionReferenceKeepsAbsoluteReferences()
            throws URISyntaxException {
        final URI absolute = URI.create("https://example.com/StructureDefinition/Foo");

        assertEquals(absolute, locator.makeAbsoluteStructureDefinitionReference(absolute.toString()));
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReferenceAddsPrefix() throws URISyntaxException {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"),
                locator.makeAbsoluteStructureDefinitionReference("Patient"));
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReferenceThrowsForInvalidReference() {
        try {
            locator.makeAbsoluteStructureDefinitionReference("Patient Profile");
            fail("Expected a URISyntaxException");
        } catch (final URISyntaxException e) {
            assertNotNull(e);
        }
    }

    // ------------------------------------------------------------------
    // makeAbsoluteValueSetReference
    // ------------------------------------------------------------------

    @Test
    public void testMakeAbsoluteValueSetReferenceKeepsAbsoluteReferences() throws URISyntaxException {
        final URI absolute = URI.create("https://example.com/ValueSet/Foo");

        assertEquals(absolute, locator.makeAbsoluteValueSetReference(absolute.toString()));
    }

    @Test
    public void testMakeAbsoluteValueSetReferenceAddsPrefix() throws URISyntaxException {
        assertEquals(URI.create("http://hl7.org/fhir/ValueSet/AdministrativeGender"),
                locator.makeAbsoluteValueSetReference("AdministrativeGender"));
    }

    @Test
    public void testMakeAbsoluteValueSetReferenceThrowsForInvalidReference() {
        try {
            locator.makeAbsoluteValueSetReference("Admin Gender");
            fail("Expected a URISyntaxException");
        } catch (final URISyntaxException e) {
            assertNotNull(e);
        }
    }

    // ------------------------------------------------------------------
    // determineModelTypes - no type information
    // ------------------------------------------------------------------

    @Test
    public void testDetermineModelTypesWithoutTypesReturnsEmpty() throws TypeLocatorException {
        final IElementDefinitionAccessor element =
                elementDefinition("Questionnaire.item.link", new IElementTypeRefComponentAccessor[0]);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testDetermineModelTypesWithoutTypesAndWithoutIdReturnsEmpty() throws TypeLocatorException {
        final IElementDefinitionAccessor element =
                elementDefinition(null, new IElementTypeRefComponentAccessor[0]);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testDetermineModelTypesWithoutTypeCodeReturnsEmpty() throws TypeLocatorException {
        final IElementDefinitionAccessor element =
                elementDefinition("Observation.value", typeRef(Optional.empty()));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertTrue(result.isEmpty());
    }

    // ------------------------------------------------------------------
    // determineModelTypes - resolution via type code
    // ------------------------------------------------------------------

    @Test
    public void testDetermineModelTypesUsesWiredTypeForTypeCode() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string", STRING_TYPE);
        final IElementDefinitionAccessor element =
                elementDefinition("Observation.value", typeRef(Optional.of("string")));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        final IMappedType mapped = only(result);
        assertEquals(Optional.of("string"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(
                        "http://hl7.org/fhir/StructureDefinition/string")), mapped.getTypeCodeURI());
        assertEquals(Optional.of(STRING_TYPE), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getPreferredType());
        assertEquals(Optional.empty(), mapped.getProfile());
        assertEquals(Optional.empty(), mapped.getProfileURI());
    }

    @Test
    public void testDetermineModelTypesUsesPreferredTypeForTypeCode() throws TypeLocatorException {
        final Function<URI, Optional<TypeName>> mapper = uri ->
                uri.toString().endsWith("integer") ? Optional.of(INTEGER_TYPE) : Optional.empty();
        final IElementDefinitionAccessor element =
                elementDefinition("Observation.count", typeRef(Optional.of("integer")));

        final ImmutableCollection<IMappedType> result =
                locator.determineModelTypes(element, mapper);

        final IMappedType mapped = only(result);
        assertEquals(Optional.of("integer"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(
                        "http://hl7.org/fhir/StructureDefinition/integer")), mapped.getTypeCodeURI());
        assertEquals(Optional.of(INTEGER_TYPE), mapped.getPreferredType());
        assertEquals(Optional.empty(), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getProfile());
    }

    @Test
    public void testDetermineModelTypesIgnoresUnknownTypeCode() throws TypeLocatorException {
        final IElementDefinitionAccessor element =
                elementDefinition("Observation.value", typeRef(Optional.of("someUnknownCode")));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertTrue(result.isEmpty());
        verify(contextProvider).getElementDefinition("someUnknownCode");
        verify(contextProvider).getResourceDefinition("someUnknownCode");
    }

    @Test
    public void testSingleArgumentDetermineModelTypesDelegatesWithEmptyPreferredTypeMapper()
            throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "boolean", BOOLEAN_PLACEHOLDER);
        final IElementDefinitionAccessor element =
                elementDefinition("Observation.enabled", typeRef(Optional.of("boolean")));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        final IMappedType mapped = only(result);
        assertEquals(Optional.of("boolean"), mapped.getTypeCode());
        assertEquals(Optional.of(BOOLEAN_PLACEHOLDER), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getPreferredType());
    }

    private static final TypeName BOOLEAN_PLACEHOLDER = OTHER_TYPE;

    // ------------------------------------------------------------------
    // determineModelTypes - resolution via profiles
    // ------------------------------------------------------------------

    @Test
    public void testDetermineModelTypesUsesPreferredTypeForProfile() throws TypeLocatorException {
        final Function<URI, Optional<TypeName>> mapper = uri ->
                PATIENT_PROFILE_URI.equals(uri.toString()) ? Optional.of(WIRED_TYPE) : Optional.empty();
        final IElementDefinitionAccessor element = elementDefinition(
                "Observation.subject", typeRef(Optional.of("Reference"), PATIENT_PROFILE_URI));

        final ImmutableCollection<IMappedType> result =
                locator.determineModelTypes(element, mapper);

        final IMappedType mapped = only(result);
        assertEquals(Optional.of(PATIENT_PROFILE_URI), mapped.getProfile());
        assertEquals(Optional.of(URI.create(PATIENT_PROFILE_URI)), mapped.getProfileURI());
        assertEquals(Optional.of("Reference"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(
                        "http://hl7.org/fhir/StructureDefinition/Reference")), mapped.getTypeCodeURI());
        assertEquals(Optional.of(WIRED_TYPE), mapped.getPreferredType());
        assertEquals(Optional.empty(), mapped.getFrameworkType());
    }

    @Test
    public void testDetermineModelTypesUsesFrameworkTypeForProfile() throws TypeLocatorException {
        locator.wire(PATIENT_PROFILE_URI, WIRED_TYPE);
        final IElementDefinitionAccessor element = elementDefinition(
                "Observation.subject", typeRef(Optional.of("Reference"), PATIENT_PROFILE_URI));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        final IMappedType mapped = only(result);
        assertEquals(Optional.of(PATIENT_PROFILE_URI), mapped.getProfile());
        assertEquals(Optional.of(URI.create(PATIENT_PROFILE_URI)), mapped.getProfileURI());
        assertEquals(Optional.of("Reference"), mapped.getTypeCode());
        assertEquals(Optional.of(WIRED_TYPE), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getPreferredType());
    }

    @Test
    public void testDetermineModelTypesFallsBackToTypeCodeWhenProfileUnresolvable()
            throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string", STRING_TYPE);
        final IElementDefinitionAccessor element = elementDefinition(
                "Observation.value",
                typeRef(Optional.of("string"),
                        FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "UnknownProfile"));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        final IMappedType mapped = only(result);
        assertEquals(Optional.of("string"), mapped.getTypeCode());
        assertEquals(Optional.of(STRING_TYPE), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getProfile());
    }

    @Test
    public void testDetermineModelTypesHandlesMultipleTypes() throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string", STRING_TYPE);
        locator.wire(PATIENT_PROFILE_URI, WIRED_TYPE);
        final IElementDefinitionAccessor element = elementDefinition(
                "Observation.value",
                typeRef(Optional.of("string")),
                typeRef(Optional.of("Reference"), PATIENT_PROFILE_URI));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        assertEquals(2, result.size());
        boolean sawTypeCodeMapping = false;
        boolean sawProfileMapping = false;
        for (final IMappedType mapped : result) {
            if (mapped.getProfile().isPresent()) {
                sawProfileMapping = true;
                assertEquals(Optional.of(PATIENT_PROFILE_URI), mapped.getProfileURI());
                assertEquals(Optional.of(WIRED_TYPE), mapped.getFrameworkType());
            } else {
                sawTypeCodeMapping = true;
                assertEquals(Optional.of("string"), mapped.getTypeCode());
                assertEquals(Optional.of(STRING_TYPE), mapped.getFrameworkType());
            }
        }
        assertTrue(sawTypeCodeMapping);
        assertTrue(sawProfileMapping);
    }

    // ------------------------------------------------------------------
    // determineModelTypes - invalid URIs
    // ------------------------------------------------------------------

    @Test
    public void testDetermineModelTypesThrowsForInvalidTypeCodeUri() {
        final IElementDefinitionAccessor element =
                elementDefinition("Observation.value", typeRef(Optional.of("Bad Code")));

        try {
            locator.determineModelTypes(element);
            fail("Expected a TypeLocatorException");
        } catch (final TypeLocatorException e) {
            assertTrue(e.getMessage().contains("invalid type code URI"));
            assertTrue(e.getMessage().contains("Observation.value"));
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void testDetermineModelTypesThrowsForInvalidProfileUri() {
        final IElementDefinitionAccessor element = elementDefinition(
                "Observation.subject",
                typeRef(Optional.of("Reference"),
                        FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Bad Profile"));

        try {
            locator.determineModelTypes(element);
            fail("Expected a TypeLocatorException");
        } catch (final TypeLocatorException e) {
            assertTrue(e.getMessage().contains("invalid type profile URI"));
            assertTrue(e.getMessage().contains("Observation.subject"));
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void testDetermineModelTypesToleratesInvalidTypeCodeWithValidProfiles()
            throws TypeLocatorException {
        locator.wire(PATIENT_PROFILE_URI, OTHER_TYPE);
        final IElementDefinitionAccessor element = elementDefinition(
                "Observation.subject", typeRef(Optional.of("Bad Code"), PATIENT_PROFILE_URI));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);

        final IMappedType mapped = only(result);
        assertEquals(Optional.of(PATIENT_PROFILE_URI), mapped.getProfile());
        assertEquals(Optional.of(OTHER_TYPE), mapped.getFrameworkType());
        assertEquals(Optional.of("Bad Code"), mapped.getTypeCode());
        assertEquals(Optional.empty(), mapped.getTypeCodeURI());
    }

    @Test
    public void testDetermineModelTypesWithExplicitEmptyPreferredTypeMapperMatchesDefaultBehaviour()
            throws TypeLocatorException {
        locator.wire(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string", STRING_TYPE);
        final IElementDefinitionAccessor element =
                elementDefinition("Observation.value", typeRef(Optional.of("string")));

        final ImmutableCollection<IMappedType> withMapper =
                locator.determineModelTypes(element, uri -> Optional.empty());

        assertEquals(locator.determineModelTypes(element), withMapper);
        assertEquals(Optional.of(STRING_TYPE), only(withMapper).getFrameworkType());
    }

    @Test
    public void testLocatorImplementsFrameworkTypeLocatorInterface() {
        Mockito.mock(IFrameworkTypeLocator.class);
        assertTrue(locator instanceof IFrameworkTypeLocator);
    }
}
