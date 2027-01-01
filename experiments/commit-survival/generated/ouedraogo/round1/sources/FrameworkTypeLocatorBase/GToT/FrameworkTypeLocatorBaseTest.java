package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.model.runtime.BaseRuntimeElementDefinition;
import ca.uhn.fhir.model.runtime.RuntimeResourceDefinition;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link FrameworkTypeLocatorBase}.
 *
 * <p>The class under test is package private and abstract, therefore a minimal recording subclass is
 * used to expose it. All collaborators are supplied as doubles because the library offers no public
 * factories for them.</p>
 */
public class FrameworkTypeLocatorBaseTest {

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    /** Stand-in for a generated (HAPI backed) FHIR type. */
    static class GeneratedDummyType {
    }

    /** Second stand-in, used to distinguish preferred from framework types. */
    static class OtherDummyType {
    }

    /** Minimal concrete implementation of the class under test. */
    private static final class RecordingTypeLocator extends FrameworkTypeLocatorBase {

        private final Map<String, TypeName> wiredTypes;
        private final List<String> requestedUris = new ArrayList<>();

        private RecordingTypeLocator(final IContextProvider contextProvider,
                final Map<String, TypeName> wiredTypes) {
            super(contextProvider);
            this.wiredTypes = new LinkedHashMap<>(wiredTypes);
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(final String resourceURI) {
            requestedUris.add(resourceURI);
            return Optional.ofNullable(wiredTypes.get(resourceURI));
        }

        private List<String> getRequestedUris() {
            return requestedUris;
        }
    }

    private static IContextProvider emptyContextProvider() {
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getElementDefinition(Mockito.anyString())).thenReturn(Optional.empty());
        Mockito.when(contextProvider.getResourceDefinition(Mockito.anyString())).thenReturn(Optional.empty());
        return contextProvider;
    }

    private static RecordingTypeLocator locator(final Map<String, TypeName> wiredTypes) {
        return new RecordingTypeLocator(emptyContextProvider(), wiredTypes);
    }

    private static RecordingTypeLocator locatorWithWiring(final String uri, final TypeName typeName) {
        return locator(Collections.singletonMap(uri, typeName));
    }

    private static IElementDefinitionAccessor element(final String id,
            final IElementTypeRefComponentAccessor... types) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        Mockito.when(element.getType()).thenReturn(ImmutableList.copyOf(types));
        return element;
    }

    private static IElementTypeRefComponentAccessor typeRef(final Optional<String> code,
            final ICanonicalTypeAccessor... profiles) {
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(typeRef.getCode()).thenReturn(code);
        Mockito.when(typeRef.getProfile()).thenReturn(ImmutableList.copyOf(profiles));
        return typeRef;
    }

    private static ICanonicalTypeAccessor profile(final String url) {
        final ICanonicalTypeAccessor profile = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(profile.getValue()).thenReturn(Optional.of(url));
        return profile;
    }

    @SuppressWarnings("unchecked")
    private static BaseRuntimeElementDefinition<?> mockElementDefinition(final Class<?> implementingClass) {
        final BaseRuntimeElementDefinition<?> definition = Mockito.mock(BaseRuntimeElementDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        return definition;
    }

    private static RuntimeResourceDefinition mockResourceDefinition(final Class<?> implementingClass) {
        final RuntimeResourceDefinition definition = Mockito.mock(RuntimeResourceDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        return definition;
    }

    // ------------------------------------------------------------------
    // Constants / constructor
    // ------------------------------------------------------------------

    @Test
    public void hl7PrefixConstantsAreExposed() {
        assertEquals("http://hl7.org/fhir/StructureDefinition/",
                FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX);
        assertEquals("http://hl7.org/fhir/ValueSet/", FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX);
    }

    // ------------------------------------------------------------------
    // determineType(URI)
    // ------------------------------------------------------------------

    @Test
    public void determineTypeReturnsWiredImplementation() {
        final URI resourceUri = URI.create("https://example.org/fhir/StructureDefinition/my-extension");
        final TypeName expected = ClassName.get(GeneratedDummyType.class);
        final IFrameworkTypeLocator locator = locatorWithWiring(resourceUri.toString(), expected);

        final Optional<TypeName> result = locator.determineType(resourceUri);

        assertThat(result, Matchers.equalTo(Optional.of(expected)));
    }

    @Test
    public void determineTypeReturnsEmptyForUnmappedNonHl7Uri() {
        final IContextProvider contextProvider = emptyContextProvider();
        final RecordingTypeLocator locator = new RecordingTypeLocator(contextProvider, Collections.emptyMap());
        final URI resourceUri = URI.create("https://example.org/fhir/ValueSet/some-valueset");

        final Optional<TypeName> result = locator.determineType(resourceUri);

        assertThat(result, Matchers.equalTo(Optional.empty()));
        assertThat(locator.getRequestedUris(), Matchers.contains(resourceUri.toString()));
        Mockito.verify(contextProvider, Mockito.never()).getElementDefinition(Mockito.anyString());
        Mockito.verify(contextProvider, Mockito.never()).getResourceDefinition(Mockito.anyString());
    }

    @Test
    public void determineTypeResolvesHl7ElementDefinition() {
        final IContextProvider contextProvider = emptyContextProvider();
        Mockito.when(contextProvider.getElementDefinition("Observation"))
                .thenReturn(Optional.of(mockElementDefinition(GeneratedDummyType.class)));
        final IFrameworkTypeLocator locator = new RecordingTypeLocator(contextProvider, Collections.emptyMap());

        final Optional<TypeName> result = locator
                .determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Observation"));

        assertThat(result, Matchers.equalTo(Optional.of(ClassName.get(GeneratedDummyType.class))));
    }

    @Test
    public void determineTypeFallsBackToResourceDefinition() {
        final IContextProvider contextProvider = emptyContextProvider();
        Mockito.when(contextProvider.getResourceDefinition("Patient"))
                .thenReturn(Optional.of(mockResourceDefinition(OtherDummyType.class)));
        final IFrameworkTypeLocator locator = new RecordingTypeLocator(contextProvider, Collections.emptyMap());

        final Optional<TypeName> result = locator
                .determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"));

        assertThat(result, Matchers.equalTo(Optional.of(ClassName.get(OtherDummyType.class))));
        Mockito.verify(contextProvider).getElementDefinition("Patient");
    }

    @Test
    public void determineTypeReturnsEmptyForUnknownHl7Type() {
        final IContextProvider contextProvider = emptyContextProvider();
        final IFrameworkTypeLocator locator = new RecordingTypeLocator(contextProvider, Collections.emptyMap());

        final Optional<TypeName> result = locator
                .determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "NoSuchThing"));

        assertThat(result, Matchers.equalTo(Optional.empty()));
        Mockito.verify(contextProvider).getElementDefinition("NoSuchThing");
        Mockito.verify(contextProvider).getResourceDefinition("NoSuchThing");
    }

    @Test
    public void determineTypePrefersWiredImplementationOverContextLookups() {
        final IContextProvider contextProvider = emptyContextProvider();
        final String hl7Uri = FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient";
        final TypeName expected = ClassName.get(OtherDummyType.class);
        final IFrameworkTypeLocator locator =
                new RecordingTypeLocator(contextProvider, Collections.singletonMap(hl7Uri, expected));

        final Optional<TypeName> result = locator.determineType(URI.create(hl7Uri));

        assertThat(result, Matchers.equalTo(Optional.of(expected)));
        Mockito.verify(contextProvider, Mockito.never()).getElementDefinition(Mockito.anyString());
        Mockito.verify(contextProvider, Mockito.never()).getResourceDefinition(Mockito.anyString());
    }

    @Test(expected = NullPointerException.class)
    public void determineTypeRejectsNullUri() {
        locator(Collections.emptyMap()).determineType(null);
    }

    // ------------------------------------------------------------------
    // makeAbsoluteStructureDefinitionReference(String)
    // ------------------------------------------------------------------

    @Test
    public void makeAbsoluteStructureDefinitionReferencePrefixesRelativeReference() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final URI result = locator.makeAbsoluteStructureDefinitionReference("MyObservation");

        assertTrue(result.isAbsolute());
        assertEquals(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyObservation",
                result.toString());
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceKeepsAbsoluteReference() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());
        final URI absolute = URI.create("http://example.org/StructureDefinition/other");

        assertEquals(absolute, locator.makeAbsoluteStructureDefinitionReference(absolute.toString()));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceHandlesEmptyReference() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final URI result = locator.makeAbsoluteStructureDefinitionReference("");

        assertEquals(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX, result.toString());
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceKeepsUrnReference() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final URI result = locator.makeAbsoluteStructureDefinitionReference("urn:oid:1.2.3.4");

        assertTrue(result.isAbsolute());
        assertEquals("urn:oid:1.2.3.4", result.toString());
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceRejectsMalformedReference() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        try {
            locator.makeAbsoluteStructureDefinitionReference("not a valid uri");
            fail("Expected a URISyntaxException for a malformed reference");
        } catch (final URISyntaxException e) {
            assertNotNullCause(e);
        }
    }

    @Test(expected = NullPointerException.class)
    public void makeAbsoluteStructureDefinitionReferenceRejectsNullReference() throws Exception {
        locator(Collections.emptyMap()).makeAbsoluteStructureDefinitionReference(null);
    }

    // ------------------------------------------------------------------
    // makeAbsoluteValueSetReference(String)
    // ------------------------------------------------------------------

    @Test
    public void makeAbsoluteValueSetReferencePrefixesRelativeReference() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final URI result = locator.makeAbsoluteValueSetReference("administrative-gender");

        assertTrue(result.isAbsolute());
        assertEquals(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "administrative-gender",
                result.toString());
    }

    @Test
    public void makeAbsoluteValueSetReferenceKeepsAbsoluteReference() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());
        final URI absolute = URI.create("http://example.org/ValueSet/local-codes");

        assertEquals(absolute, locator.makeAbsoluteValueSetReference(absolute.toString()));
    }

    @Test
    public void makeAbsoluteValueSetReferenceUsesValueSetPrefixOnly() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final URI result = locator.makeAbsoluteValueSetReference("Patient-administrative-gender");

        assertFalse(result.toString().contains("StructureDefinition"));
        assertEquals(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "Patient-administrative-gender",
                result.toString());
    }

    @Test(expected = URISyntaxException.class)
    public void makeAbsoluteValueSetReferenceRejectsMalformedReference() throws Exception {
        locator(Collections.emptyMap()).makeAbsoluteValueSetReference("not a valid uri");
    }

    @Test(expected = NullPointerException.class)
    public void makeAbsoluteValueSetReferenceRejectsNullReference() throws Exception {
        locator(Collections.emptyMap()).makeAbsoluteValueSetReference(null);
    }

    // ------------------------------------------------------------------
    // determineModelTypes(IElementDefinitionAccessor[, Function])
    // ------------------------------------------------------------------

    @Test
    public void determineModelTypesReturnsEmptyCollectionForElementWithoutTypes() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(element(null));

        assertThat(result, Matchers.empty());
        assertTrue(result.isEmpty());
    }

    @Test
    public void determineModelTypesResolvesRelativeProfileViaContextProvider() throws Exception {
        final IContextProvider contextProvider = emptyContextProvider();
        Mockito.when(contextProvider.getElementDefinition("my-profile"))
                .thenReturn(Optional.of(mockElementDefinition(GeneratedDummyType.class)));
        final IFrameworkTypeLocator locator = new RecordingTypeLocator(contextProvider, Collections.emptyMap());

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("backbone-element"), profile("my-profile"))),
                uri -> Optional.empty());

        assertThat(result.size(), Matchers.equalTo(1));
        final IMappedType mappedType = result.iterator().next();
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.of("my-profile")));
        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.of(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "my-profile"))));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("backbone-element")));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.of(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "backbone-element"))));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(ClassName.get(GeneratedDummyType.class))));
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void determineModelTypesUsesPreferredTypeMapperForProfiles() throws Exception {
        final TypeName preferred = ClassName.get(OtherDummyType.class);
        final Function<URI, Optional<TypeName>> mapper = uri -> Optional.of(preferred);
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("backbone-element"), profile("my-profile"))),
                mapper);

        assertThat(result.size(), Matchers.equalTo(1));
        final IMappedType mappedType = result.iterator().next();
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.of(preferred)));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.empty()));
        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.of(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "my-profile"))));
    }

    @Test
    public void determineModelTypesKeepsAbsoluteProfileUrl() throws Exception {
        final String absoluteProfile = "https://example.org/fhir/StructureDefinition/custom-profile";
        final TypeName expected = ClassName.get(GeneratedDummyType.class);
        final IFrameworkTypeLocator locator = locatorWithWiring(absoluteProfile, expected);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.empty(), profile(absoluteProfile))),
                uri -> Optional.empty());

        assertThat(result.size(), Matchers.equalTo(1));
        final IMappedType mappedType = result.iterator().next();
        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.of(URI.create(absoluteProfile))));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.empty()));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.empty()));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(expected)));
    }

    @Test
    public void determineModelTypesFallsBackToTypeCodeWhenProfileIsUnresolvable() throws Exception {
        final URI codeUri =
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "backbone-element");
        final TypeName expected = ClassName.get(GeneratedDummyType.class);
        final RecordingTypeLocator locator = locatorWithWiring(codeUri.toString(), expected);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("backbone-element"), profile("unknown-profile"))),
                uri -> Optional.empty());

        assertThat(result.size(), Matchers.equalTo(1));
        final IMappedType mappedType = result.iterator().next();
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.empty()));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("backbone-element")));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.of(codeUri)));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(expected)));
        assertThat(locator.getRequestedUris(), Matchers.contains(
                FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "unknown-profile",
                codeUri.toString()));
    }

    @Test
    public void determineModelTypesUsesPreferredTypeMapperForTypeCode() throws Exception {
        final URI codeUri = URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string");
        final TypeName preferred = ClassName.get(OtherDummyType.class);
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("string"))),
                uri -> Optional.of(preferred));

        assertThat(result.size(), Matchers.equalTo(1));
        final IMappedType mappedType = result.iterator().next();
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.of(preferred)));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.empty()));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.of(codeUri)));
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void determineModelTypesReturnsEmptyWhenNothingCanBeResolved() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("unknown-code"), profile("unknown-profile"))),
                uri -> Optional.empty());

        assertThat(result, Matchers.empty());
    }

    @Test
    public void determineModelTypesCollectsOneMappedTypePerDeclaredType() throws Exception {
        final URI profileUri =
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "profile-a");
        final URI codeUri = URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string");
        final Map<String, TypeName> wiring = new LinkedHashMap<>();
        wiring.put(profileUri.toString(), ClassName.get(GeneratedDummyType.class));
        wiring.put(codeUri.toString(), ClassName.get(OtherDummyType.class));
        final IFrameworkTypeLocator locator = locator(wiring);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value",
                        typeRef(Optional.of("backbone-element"), profile("profile-a")),
                        typeRef(Optional.of("string"))),
                uri -> Optional.empty());

        assertThat(result.size(), Matchers.equalTo(2));
        final List<String> profiles = new ArrayList<>();
        final List<String> typeCodes = new ArrayList<>();
        for (final IMappedType mappedType : result) {
            mappedType.getProfile().ifPresent(profiles::add);
            mappedType.getTypeCode().ifPresent(typeCodes::add);
        }
        assertThat(profiles, Matchers.contains("profile-a"));
        assertThat(typeCodes, Matchers.contains("string"));
    }

    @Test
    public void determineModelTypesToleratesMalformedTypeCodeWhenProfileResolves() throws Exception {
        final URI profileUri =
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "profile-a");
        final TypeName expected = ClassName.get(GeneratedDummyType.class);
        final IFrameworkTypeLocator locator = locatorWithWiring(profileUri.toString(), expected);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("not a valid code"), profile("profile-a"))),
                uri -> Optional.empty());

        assertThat(result.size(), Matchers.equalTo(1));
        final IMappedType mappedType = result.iterator().next();
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("not a valid code")));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.empty()));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(expected)));
    }

    @Test
    public void determineModelTypesThrowsForInvalidProfileUri() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        try {
            locator.determineModelTypes(
                    element("Observation.value",
                            typeRef(Optional.of("backbone-element"), profile("not a valid profile"))),
                    uri -> Optional.empty());
            fail("Expected a TypeLocatorException for an invalid type profile URI");
        } catch (final TypeLocatorException e) {
            assertEquals("Element Observation.value has an invalid type profile URI", e.getMessage());
            assertTrue(e.getCause() instanceof URISyntaxException);
        }
    }

    @Test
    public void determineModelTypesThrowsForInvalidTypeCodeUri() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        try {
            locator.determineModelTypes(
                    element("Observation.value", typeRef(Optional.of("not a valid code"))),
                    uri -> Optional.empty());
            fail("Expected a TypeLocatorException for an invalid type code URI");
        } catch (final TypeLocatorException e) {
            assertEquals("Element Observation.value has an invalid type code URI", e.getMessage());
            assertTrue(e.getCause() instanceof URISyntaxException);
        }
    }

    @Test
    public void determineModelTypesReportsMissingElementId() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        try {
            locator.determineModelTypes(
                    element(null, typeRef(Optional.of("code"), profile("not a valid profile"))),
                    uri -> Optional.empty());
            fail("Expected a TypeLocatorException");
        } catch (final TypeLocatorException e) {
            assertEquals("Element (no ID) has an invalid type profile URI", e.getMessage());
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void determineModelTypesFailsForProfileWithoutValue() throws Exception {
        final ICanonicalTypeAccessor valuelessProfile = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(valuelessProfile.getValue()).thenReturn(Optional.empty());
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("code"), valuelessProfile)),
                uri -> Optional.empty());
    }

    @Test(expected = IllegalStateException.class)
    public void determineModelTypesPropagatesExceptionsFromPreferredTypeMapper() throws Exception {
        final IFrameworkTypeLocator locator = locator(Collections.emptyMap());

        locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("string"), profile("some-profile"))),
                uri -> {
                    throw new IllegalStateException("mapping failed");
                });
    }

    @Test
    public void determineModelTypesSingleArgumentVariantDoesNotUsePreferredTypeMapper() throws Exception {
        final IContextProvider contextProvider = emptyContextProvider();
        Mockito.when(contextProvider.getElementDefinition("my-profile"))
                .thenReturn(Optional.of(mockElementDefinition(GeneratedDummyType.class)));
        final IFrameworkTypeLocator locator = new RecordingTypeLocator(contextProvider, Collections.emptyMap());

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                element("Observation.value", typeRef(Optional.of("backbone-element"), profile("my-profile"))));

        assertThat(result.size(), Matchers.equalTo(1));
        final IMappedType mappedType = result.iterator().next();
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.empty()));
        assertThat(mappedType.getFrameworkType(),
                Matchers.equalTo(Optional.of(ClassName.get(GeneratedDummyType.class))));
    }

    private static void assertNotNullCause(final Throwable throwable) {
        assertTrue("Expected a cause", throwable.getCause() != null);
    }
}
