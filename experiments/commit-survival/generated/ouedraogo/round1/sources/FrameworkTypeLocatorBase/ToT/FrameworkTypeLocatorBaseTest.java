
package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.model.api.BaseRuntimeElementDefinition;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 tests for {@link FrameworkTypeLocatorBase}.
 *
 * <p>{@code FrameworkTypeLocatorBase} is package private and abstract and the library publishes no
 * concrete implementation, therefore a minimal test only subclass ({@link TestTypeLocator}) living in
 * the same package is used to execute the behaviour of the base class. All collaborators are created
 * with Mockito because the library exposes no constructible implementations for them.</p>
 */
public class FrameworkTypeLocatorBaseTest {

    // ------------------------------------------------------------------ constants

    private static final TypeName WIRED_TYPE = ClassName.get("com.example.generated", "GeneratedType");
    private static final TypeName PREFERRED_TYPE = ClassName.get("com.example.preferred", "PreferredType");
    private static final TypeName UNUSED_TYPE = ClassName.get("com.example.unused", "UnusedType");

    private static final String SD_PATIENT =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient";
    private static final String SD_STRING =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string";
    private static final String SD_ID =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "id";
    private static final String SD_DECIMAL =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "decimal";
    private static final String SD_BOOLEAN =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "boolean";
    private static final String SD_BACKBONE_ELEMENT =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "BackboneElement";

    // ------------------------------------------------------------------ fixtures

    /**
     * Minimal concrete implementation of the class under test. Only {@code getWiredImplementation}
     * is relevant for the base class; the remaining members of {@link IFrameworkTypeLocator} are
     * stubbed out because the base class neither implements nor uses them.
     */
    private static final class TestTypeLocator extends FrameworkTypeLocatorBase {

        private final Map<String, TypeName> wiredImplementations = new LinkedHashMap<>();
        private final List<String> wiredLookups = new ArrayList<>();

        TestTypeLocator(final IContextProvider contextProvider) {
            super(contextProvider);
        }

        TestTypeLocator withWiredImplementation(final String resourceURI, final TypeName typeName) {
            wiredImplementations.put(resourceURI, typeName);
            return this;
        }

        List<String> getWiredLookups() {
            return wiredLookups;
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(final String resourceURI) {
            wiredLookups.add(resourceURI);
            return Optional.ofNullable(wiredImplementations.get(resourceURI));
        }

        // ---- irrelevant parts of IFrameworkTypeLocator ----

        @Override
        public TypeName getPrimitiveType(final PrimitiveDatatype type) {
            return UNUSED_TYPE;
        }

        @Override
        public TypeName getConfigurationType() {
            return UNUSED_TYPE;
        }

        @Override
        public TypeName getBackboneElementType() {
            return UNUSED_TYPE;
        }

        @Override
        public TypeName getExtensionType() {
            return UNUSED_TYPE;
        }

        @Override
        public TypeName getBaseType() {
            return UNUSED_TYPE;
        }

        @Override
        public TypeName getGenericType() {
            return UNUSED_TYPE;
        }

        @Override
        public TypeName getCodingType() {
            return UNUSED_TYPE;
        }

        @Override
        public TypeName getPropertyType() {
            return UNUSED_TYPE;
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
            return Optional.empty();
        }
    }

    // ------------------------------------------------------------------ helpers

    /** A provider that knows nothing about elements or resources. */
    private static IContextProvider newContextProvider() {
        final IContextProvider provider = Mockito.mock(IContextProvider.class);
        // a bare mock would return null for Optional returning methods -> stub explicitly
        Mockito.doReturn(Optional.empty()).when(provider).getElementDefinition(Mockito.anyString());
        Mockito.doReturn(Optional.empty()).when(provider).getResourceDefinition(Mockito.anyString());
        return provider;
    }

    private static TestTypeLocator newLocator() {
        return new TestTypeLocator(newContextProvider());
    }

    private static void givenElementDefinition(
            final IContextProvider provider, final String name, final Class<?> implementingClass) {
        final BaseRuntimeElementDefinition<?> definition =
                Mockito.mock(BaseRuntimeElementDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        Mockito.doReturn(Optional.of(definition)).when(provider).getElementDefinition(name);
    }

    private static void givenResourceDefinition(
            final IContextProvider provider, final String name, final Class<?> implementingClass) {
        final RuntimeResourceDefinition definition = Mockito.mock(RuntimeResourceDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        Mockito.doReturn(Optional.of(definition)).when(provider).getResourceDefinition(name);
    }

    private static IElementTypeRefComponentAccessor createTypeRef(
            final String typeCode, final String... profiles) {
        final IElementTypeRefComponentAccessor typeRef =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.doReturn(Optional.ofNullable(typeCode)).when(typeRef).getCode();

        final ImmutableList.Builder<ICanonicalTypeAccessor> profileBuilder = ImmutableList.builder();
        for (final String profile : profiles) {
            final ICanonicalTypeAccessor canonical = Mockito.mock(ICanonicalTypeAccessor.class);
            Mockito.doReturn(Optional.of(profile)).when(canonical).getValue();
            profileBuilder.add(canonical);
        }
        Mockito.doReturn(profileBuilder.build()).when(typeRef).getProfile();
        return typeRef;
    }

    private static IElementDefinitionAccessor createElement(
            final String id, final IElementTypeRefComponentAccessor... types) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.doReturn(Optional.ofNullable(id)).when(element).getId();
        Mockito.doReturn(ImmutableList.copyOf(types)).when(element).getType();
        return element;
    }

    private static IMappedType soleMappedType(final ImmutableCollection<IMappedType> types) {
        assertThat("expected exactly one mapped type", types.size(), Matchers.is(1));
        return types.iterator().next();
    }

    // ------------------------------------------------------------------ constants contract

    @Test
    public void hl7PrefixConstantsAreThePublishedFhirUrls() {
        assertThat(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX,
                Matchers.is("http://hl7.org/fhir/StructureDefinition/"));
        assertThat(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX,
                Matchers.is("http://hl7.org/fhir/ValueSet/"));
    }

    // ------------------------------------------------------------------ constructor

    @Test
    public void theConstructorStoresTheContextProviderWithoutValidatingIt() {
        final TestTypeLocator locator =
                new TestTypeLocator(null).withWiredImplementation("anything", WIRED_TYPE);

        // the null provider is tolerated as long as it is never needed
        assertThat(locator.determineType(URI.create("anything")),
                Matchers.equalTo(Optional.of(WIRED_TYPE)));
    }

    // ------------------------------------------------------------------ determineType

    @Test
    public void determineTypeReturnsTheWiredImplementationWithoutTouchingTheContextProvider() {
        final IContextProvider provider = newContextProvider();
        final TestTypeLocator locator =
                new TestTypeLocator(provider).withWiredImplementation(SD_BACKBONE_ELEMENT, WIRED_TYPE);

        final Optional<TypeName> result =
                locator.determineType(URI.create(SD_BACKBONE_ELEMENT));

        assertThat(result, Matchers.equalTo(Optional.of(WIRED_TYPE)));
        assertThat(locator.getWiredLookups().size(), Matchers.is(1));
        assertThat(locator.getWiredLookups().get(0), Matchers.is(SD_BACKBONE_ELEMENT));
        Mockito.verify(provider, Mockito.never()).getElementDefinition(Mockito.anyString());
        Mockito.verify(provider, Mockito.never()).getResourceDefinition(Mockito.anyString());
    }

    @Test
    public void determineTypeFallsBackToTheElementDefinitionOfTheContextProvider() {
        final IContextProvider provider = newContextProvider();
        givenElementDefinition(provider, "Patient", String.class);
        final TestTypeLocator locator = new TestTypeLocator(provider);

        final Optional<TypeName> result = locator.determineType(URI.create(SD_PATIENT));

        assertTrue("expected a framework type", result.isPresent());
        assertThat(result.get().toString(), Matchers.is("java.lang.String"));
        Mockito.verify(provider).getElementDefinition("Patient");
    }

    @Test
    public void determineTypeFallsBackToTheResourceDefinitionWhenNoElementDefinitionExists() {
        final IContextProvider provider = newContextProvider();
        givenResourceDefinition(provider, "Observation", Integer.class);
        final TestTypeLocator locator = new TestTypeLocator(provider);

        final Optional<TypeName> result =
                locator.determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX
                        + "Observation"));

        assertTrue("expected a framework type", result.isPresent());
        assertThat(result.get().toString(), Matchers.is("java.lang.Integer"));
        Mockito.verify(provider, Mockito.never()).getElementDefinition("Observation");
    }

    @Test
    public void determineTypePrefersTheElementDefinitionOverTheResourceDefinition() {
        final IContextProvider provider = newContextProvider();
        givenElementDefinition(provider, "Observation", String.class);
        givenResourceDefinition(provider, "Observation", Integer.class);
        final TestTypeLocator locator = new TestTypeLocator(provider);

        final Optional<TypeName> result =
                locator.determineType(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX
                        + "Observation"));

        assertThat(result.get().toString(), Matchers.is("java.lang.String"));
    }

    @Test
    public void determineTypeIsEmptyWhenNeitherAnElementNorAResourceDefinitionIsKnown() {
        final TestTypeLocator locator = newLocator();

        final Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "NoSuchThing"));

        assertThat(result, Matchers.equalTo(Optional.<TypeName>empty()));
    }

    @Test
    public void determineTypeIsEmptyForUrisOutsideTheHl7StructureDefinitionNamespace() {
        final IContextProvider provider = newContextProvider();
        final TestTypeLocator locator = new TestTypeLocator(provider);

        final Optional<TypeName> result =
                locator.determineType(URI.create("http://example.org/StructureDefinition/Patient"));

        assertThat(result, Matchers.equalTo(Optional.<TypeName>empty()));
        Mockito.verify(provider, Mockito.never()).getElementDefinition(Mockito.anyString());
    }

    @Test
    public void determineTypeIgnoresValueSetUris() {
        final TestTypeLocator locator = newLocator();

        final Optional<TypeName> result =
                locator.determineType(URI.create("http://hl7.org/fhir/ValueSet/administrative-gender"));

        assertThat(result, Matchers.equalTo(Optional.<TypeName>empty()));
    }

    @Test
    public void determineTypeUsesEverythingAfterThePrefixAsTheLookupName() {
        final IContextProvider provider = newContextProvider();
        givenElementDefinition(provider, "de-Patient", String.class);
        final TestTypeLocator locator = new TestTypeLocator(provider);

        final Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "de-Patient"));

        assertThat(result.get().toString(), Matchers.is("java.lang.String"));
        Mockito.verify(provider, Mockito.never()).getElementDefinition("Patient");
    }

    @Test
    public void determineTypeTreatsARelativeUriAsAPlainString() {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation("Patient", WIRED_TYPE);

        final Optional<TypeName> result = locator.determineType(URI.create("Patient"));

        assertThat(result, Matchers.equalTo(Optional.of(WIRED_TYPE)));
        assertThat(locator.getWiredLookups().get(0), Matchers.is("Patient"));
    }

    @Test(expected = NullPointerException.class)
    public void determineTypeRejectsANullUri() {
        newLocator().determineType(null);
    }

    // -------------------------------------------------- makeAbsoluteStructureDefinitionReference

    @Test
    public void makeAbsoluteStructureDefinitionReferencePrependsThePrefixForRelativeReferences()
            throws URISyntaxException {
        final URI result = newLocator().makeAbsoluteStructureDefinitionReference("Observation");

        assertThat(result.toString(),
                Matchers.is("http://hl7.org/fhir/StructureDefinition/Observation"));
        assertTrue(result.isAbsolute());
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceKeepsAlreadyAbsoluteReferences()
            throws URISyntaxException {
        final TestTypeLocator locator = newLocator();

        assertThat(locator.makeAbsoluteStructureDefinitionReference(
                        "http://example.org/StructureDefinition/custom-patient").toString(),
                Matchers.is("http://example.org/StructureDefinition/custom-patient"));
        assertThat(locator.makeAbsoluteStructureDefinitionReference("urn:oid:1.2.276").toString(),
                Matchers.is("urn:oid:1.2.276"));
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceRejectsMalformedReferences() {
        final TestTypeLocator locator = newLocator();

        try {
            locator.makeAbsoluteStructureDefinitionReference("Observation with spaces");
            fail("Expected a URISyntaxException for a malformed reference");
        } catch (final URISyntaxException e) {
            assertNotNull(e.getMessage());
        }
    }

    // -------------------------------------------------- makeAbsoluteValueSetReference

    @Test
    public void makeAbsoluteValueSetReferencePrependsTheValueSetPrefixForRelativeReferences()
            throws URISyntaxException {
        final URI result = newLocator().makeAbsoluteValueSetReference("administrative-gender");

        assertThat(result.toString(),
                Matchers.is("http://hl7.org/fhir/ValueSet/administrative-gender"));
        assertTrue(result.isAbsolute());
    }

    @Test
    public void makeAbsoluteValueSetReferenceKeepsAlreadyAbsoluteReferences()
            throws URISyntaxException {
        final TestTypeLocator locator = newLocator();

        assertThat(locator.makeAbsoluteValueSetReference(
                        "http://example.org/ValueSet/local-codes").toString(),
                Matchers.is("http://example.org/ValueSet/local-codes"));
        assertThat(locator.makeAbsoluteValueSetReference("urn:oid:2.16.724").toString(),
                Matchers.is("urn:oid:2.16.724"));
    }

    @Test
    public void makeAbsoluteValueSetReferenceRejectsMalformedReferences() {
        final TestTypeLocator locator = newLocator();

        try {
            locator.makeAbsoluteValueSetReference("gender\tcodes");
            fail("Expected a URISyntaxException for a malformed reference");
        } catch (final URISyntaxException e) {
            assertNotNull(e.getMessage());
        }
    }

    // -------------------------------------------------- determineModelTypes (single argument)

    @Test
    public void determineModelTypesReturnsAnEmptyCollectionForElementsWithoutTypes()
            throws TypeLocatorException {
        final TestTypeLocator locator = newLocator();

        final ImmutableCollection<IMappedType> result =
                locator.determineModelTypes(createElement("Patient.address"));

        assertNotNull(result);
        assertThat(result.isEmpty(), Matchers.is(true));
    }

    @Test
    public void determineModelTypesMapsAResolvableProfileToItsFrameworkType()
            throws TypeLocatorException {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation(SD_PATIENT, WIRED_TYPE);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Patient.name", createTypeRef("BackboneElement", "Patient")));

        final IMappedType mappedType = soleMappedType(result);
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.of("Patient")));
        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.of(URI.create(SD_PATIENT))));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("BackboneElement")));
        assertThat(mappedType.getTypeCodeURI(),
                Matchers.equalTo(Optional.of(URI.create(SD_BACKBONE_ELEMENT))));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(WIRED_TYPE)));
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.<TypeName>empty()));
    }

    @Test
    public void determineModelTypesMapsAPlainTypeCodeToItsFrameworkType()
            throws TypeLocatorException {
        final IContextProvider provider = newContextProvider();
        givenElementDefinition(provider, "boolean", Boolean.class);
        final TestTypeLocator locator = new TestTypeLocator(provider);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Repetition.required", createTypeRef("boolean")));

        final IMappedType mappedType = soleMappedType(result);
        assertThat(mappedType.getFrameworkType(),
                Matchers.equalTo(Optional.of(ClassName.get(Boolean.class))));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("boolean")));
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void determineModelTypesFallsBackToTheTypeCodeWhenTheProfileCannotBeResolved()
            throws TypeLocatorException {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation(SD_STRING, ClassName.get(String.class));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Patient.telecom",
                        createTypeRef("string", "http://example.org/StructureDefinition/unknown")));

        final IMappedType mappedType = soleMappedType(result);
        assertThat(mappedType.getFrameworkType(),
                Matchers.equalTo(Optional.of(ClassName.get(String.class))));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("string")));
        assertThat(mappedType.getTypeCodeURI(),
                Matchers.equalTo(Optional.of(URI.create(SD_STRING))));
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.<URI>empty()));
    }

    @Test
    public void determineModelTypesHandlesTypesWithoutATypeCode() throws TypeLocatorException {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation(SD_PATIENT, WIRED_TYPE);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Patient.name", createTypeRef(null, "Patient")));

        final IMappedType mappedType = soleMappedType(result);
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.<URI>empty()));
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.of("Patient")));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(WIRED_TYPE)));
    }

    @Test
    public void determineModelTypesCollectsOneMappedTypePerDeclaredType()
            throws TypeLocatorException {
        final TestTypeLocator locator = newLocator()
                .withWiredImplementation(SD_STRING, ClassName.get(String.class))
                .withWiredImplementation(SD_ID, ClassName.get(Integer.class));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Observation.text", createTypeRef("string"), createTypeRef("id")));

        // the result is an ImmutableSet, therefore the order is unspecified
        final List<String> typeCodes = new ArrayList<>();
        for (final IMappedType mappedType : result) {
            typeCodes.add(mappedType.getTypeCode().orElse("(none)"));
        }
        assertThat(typeCodes, Matchers.containsInAnyOrder("string", "id"));
    }

    @Test
    public void determineModelTypesCopesWithElementsWithoutAnId() throws TypeLocatorException {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation(SD_STRING, ClassName.get(String.class));

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement(null, createTypeRef("string")));

        assertThat(soleMappedType(result).getFrameworkType(),
                Matchers.equalTo(Optional.of(ClassName.get(String.class))));
    }

    @Test
    public void determineModelTypesReturnsAnEmptyCollectionWhenNothingCanBeResolved()
            throws TypeLocatorException {
        final TestTypeLocator locator = newLocator();

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Patient.unknown",
                        createTypeRef("unknown-code", "http://example.org/StructureDefinition/unknown")));

        assertThat(result.isEmpty(), Matchers.is(true));
    }

    @Test
    public void determineModelTypesToleratesAMalformedTypeCodeWhenAProfileResolves()
            throws TypeLocatorException {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation(SD_PATIENT, WIRED_TYPE);

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Patient.name", createTypeRef("broken code", "Patient")));

        final IMappedType mappedType = soleMappedType(result);
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("broken code")));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.<URI>empty()));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(WIRED_TYPE)));
    }

    @Test
    public void determineModelTypesFailsForAMalformedProfileUri() throws TypeLocatorException {
        final TestTypeLocator locator = newLocator();
        final IElementDefinitionAccessor element = createElement(
                "Patient.broken",
                createTypeRef("BackboneElement",
                        "http://hl7.org/fhir/StructureDefinition/broken profile"));

        try {
            locator.determineModelTypes(element);
            fail("Expected a TypeLocatorException for a malformed profile URI");
        } catch (final TypeLocatorException e) {
            assertThat(e.getMessage(), Matchers.containsString("invalid type profile URI"));
            assertThat(e.getMessage(), Matchers.containsString("Patient.broken"));
            assertThat(e.getCause(), Matchers.instanceOf(URISyntaxException.class));
        }
    }

    @Test
    public void determineModelTypesFailsForAMalformedTypeCodeUri() throws TypeLocatorException {
        final TestTypeLocator locator = newLocator();
        final IElementDefinitionAccessor element =
                createElement("Quantity.value", createTypeRef("broken code"));

        try {
            locator.determineModelTypes(element);
            fail("Expected a TypeLocatorException for a malformed type code URI");
        } catch (final TypeLocatorException e) {
            assertThat(e.getMessage(), Matchers.containsString("invalid type code URI"));
            assertThat(e.getMessage(), Matchers.containsString("Quantity.value"));
            assertThat(e.getCause(), Matchers.instanceOf(URISyntaxException.class));
        }
    }

    // --------------------------------------- determineModelTypes (with preferred type mapper)

    @Test
    public void determineModelTypesWithPreferredTypeMapperSkipsElementsWithoutTypes()
            throws TypeLocatorException {
        final AtomicInteger invocations = new AtomicInteger();
        final Function<URI, Optional<TypeName>> mapper = uri -> {
            invocations.incrementAndGet();
            return Optional.of(PREFERRED_TYPE);
        };

        final ImmutableCollection<IMappedType> result =
                newLocator().determineModelTypes(createElement("Patient.address"), mapper);

        assertThat(result.isEmpty(), Matchers.is(true));
        assertThat(invocations.get(), Matchers.is(0));
    }

    @Test
    public void determineModelTypesPrefersThePreferredTypeMapperOverTheFrameworkType()
            throws TypeLocatorException {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation(SD_PATIENT, WIRED_TYPE);
        final Function<URI, Optional<TypeName>> mapper = uri ->
                SD_PATIENT.equals(uri.toString())
                        ? Optional.of(PREFERRED_TYPE)
                        : Optional.<TypeName>empty();

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Patient.name", createTypeRef("BackboneElement", "Patient"), mapper));

        final IMappedType mappedType = soleMappedType(result);
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.of(PREFERRED_TYPE)));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.<TypeName>empty()));
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.of("Patient")));
        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.of(URI.create(SD_PATIENT))));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("BackboneElement")));
    }

    @Test
    public void determineModelTypesAppliesThePreferredTypeMapperToTheTypeCodeWhenNoProfileIsPresent()
            throws TypeLocatorException {
        final TestTypeLocator locator = newLocator();
        final Function<URI, Optional<TypeName>> mapper = uri ->
                SD_DECIMAL.equals(uri.toString())
                        ? Optional.of(PREFERRED_TYPE)
                        : Optional.<TypeName>empty();

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Quantity.value", createTypeRef("decimal")), mapper);

        final IMappedType mappedType = soleMappedType(result);
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.of(PREFERRED_TYPE)));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of("decimal")));
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.of(URI.create(SD_DECIMAL))));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.<TypeName>empty()));
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void determineModelTypesUsesTheFrameworkTypeWhenThePreferredTypeMapperDeclines()
            throws TypeLocatorException {
        final TestTypeLocator locator =
                newLocator().withWiredImplementation(SD_STRING, ClassName.get(String.class));
        final Function<URI, Optional<TypeName>> mapper = uri -> Optional.<TypeName>empty();

        final ImmutableCollection<IMappedType> result = locator.determineModelTypes(
                createElement("Patient.text", createTypeRef("string")), mapper);

        assertThat(soleMappedType(result).getFrameworkType(),
                Matchers.equalTo(Optional.of(ClassName.get(String.class))));
    }

    @Test
    public void determineModelTypesFailsForAMalformedProfileUriEvenWithAPreferredTypeMapper()
            throws TypeLocatorException {
        final TestTypeLocator locator = newLocator();
        final Function<URI, Optional<TypeName>> mapper = uri -> Optional.of(PREFERRED_TYPE);

        try {
            locator.determineModelTypes(
                    createElement("Patient.broken",
                            createTypeRef("BackboneElement",
                                    "http://hl7.org/fhir/StructureDefinition/broken profile"),
                            mapper);
            // unreachable - see the try block above being closed properly below
        } catch (final TypeLocatorException e) {
            assertThat(e.getMessage(), Matchers.containsString("invalid type profile URI"));
        }
    }
}

---

