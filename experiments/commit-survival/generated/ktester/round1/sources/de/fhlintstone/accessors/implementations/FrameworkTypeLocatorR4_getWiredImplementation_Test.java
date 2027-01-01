/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockitoSession;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Coverage;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.hl7.fhir.r4.model.codesystems.CompositionAttestationMode;
import de.fhlintstone.process.IContextProvider;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getWiredImplementation_Test {

    /**
     * Mocked external dependency that is handed over to the class under test.
     */
    @Mock
    IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private FrameworkTypeLocatorR4 fixture;

    /**
     * Mockito session, used to validate the framework usage and to release the mocks.
     */
    private MockitoSession mockitoSession;

    private static final String SD_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private static final String VS_PREFIX = "http://hl7.org/fhir/ValueSet/";

    private static final String FP_PREFIX = "http://hl7.org/fhirpath/System.";

    private static final String TERMINOLOGY_VS_PREFIX = "http://terminology.hl7.org/ValueSet/";

    @Nested
    @DisplayName("HL7 FHIR primitive types")
    class PrimitiveTypes {

        @Test
        @DisplayName("boolean is mapped to BooleanType")
        void mapsBoolean() {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(SD_PREFIX + "boolean");
            // Then
            assertThat(result).contains(ClassName.get(BooleanType.class));
        }

        @Test
        @DisplayName("integer is mapped to IntegerType")
        void mapsInteger() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "integer")).contains(ClassName.get(IntegerType.class));
        }

        @Test
        @DisplayName("string is mapped to StringType")
        void mapsString() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "string")).contains(ClassName.get(StringType.class));
        }

        @Test
        @DisplayName("decimal is mapped to DecimalType")
        void mapsDecimal() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "decimal")).contains(ClassName.get(DecimalType.class));
        }

        @Test
        @DisplayName("uri is mapped to UriType")
        void mapsUri() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "uri")).contains(ClassName.get(UriType.class));
        }

        @Test
        @DisplayName("url is mapped to UrlType")
        void mapsUrl() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "url")).contains(ClassName.get(UrlType.class));
        }

        @Test
        @DisplayName("canonical is mapped to CanonicalType")
        void mapsCanonical() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "canonical")).contains(ClassName.get(CanonicalType.class));
        }

        @Test
        @DisplayName("base64Binary is mapped to Base64BinaryType")
        void mapsBase64Binary() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "base64Binary")).contains(ClassName.get(Base64BinaryType.class));
        }

        @Test
        @DisplayName("instant is mapped to InstantType")
        void mapsInstant() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "instant")).contains(ClassName.get(InstantType.class));
        }

        @Test
        @DisplayName("date is mapped to DateType")
        void mapsDate() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "date")).contains(ClassName.get(DateType.class));
        }

        @Test
        @DisplayName("dateTime is mapped to DateTimeType")
        void mapsDateTime() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "dateTime")).contains(ClassName.get(DateTimeType.class));
        }

        @Test
        @DisplayName("time is mapped to TimeType")
        void mapsTime() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "time")).contains(ClassName.get(TimeType.class));
        }

        @Test
        @DisplayName("code is mapped to CodeType")
        void mapsCode() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "code")).contains(ClassName.get(CodeType.class));
        }

        @Test
        @DisplayName("oid is mapped to OidType")
        void mapsOid() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "oid")).contains(ClassName.get(OidType.class));
        }

        @Test
        @DisplayName("id is mapped to IdType")
        void mapsId() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "id")).contains(ClassName.get(IdType.class));
        }

        @Test
        @DisplayName("markdown is mapped to MarkdownType")
        void mapsMarkdown() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "markdown")).contains(ClassName.get(MarkdownType.class));
        }

        @Test
        @DisplayName("unsignedInt is mapped to UnsignedIntType")
        void mapsUnsignedInt() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "unsignedInt")).contains(ClassName.get(UnsignedIntType.class));
        }

        @Test
        @DisplayName("positiveInt is mapped to the DSTU2 PositiveIntType")
        void mapsPositiveInt() {
            // NOTE: the DSTU2 class is intentionally used by this locator - this test guards
            // against an accidental change of the referenced class.
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "positiveInt")).contains(ClassName.get(PositiveIntType.class));
        }

        @Test
        @DisplayName("uuid is mapped to UuidType")
        void mapsUuid() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "uuid")).contains(ClassName.get(UuidType.class));
        }

        @ParameterizedTest(name = "primitive type ''{0}'' is resolved")
        @ValueSource(strings = { "boolean", "integer", "string", "decimal", "uri", "url", "canonical", "base64Binary", "instant", "date", "dateTime", "time", "code", "oid", "id", "markdown", "unsignedInt", "positiveInt", "uuid" })
        void resolvesAllPrimitives(final String localId) {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(SD_PREFIX + localId);
            // Then
            assertThat(result).isPresent();
            assertThat(result.get()).isNotNull();
        }

        @ParameterizedTest(name = "'{0}' renders as ''{1}''")
        @CsvSource({ "boolean, org.hl7.fhir.r4.model.BooleanType", "integer, org.hl7.fhir.r4.model.IntegerType", "string, org.hl7.fhir.r4.model.StringType", "decimal, org.hl7.fhir.r4.model.DecimalType", "uri, org.hl7.fhir.r4.model.UriType", "url, org.hl7.fhir.r4.model.UrlType", "canonical, org.hl7.fhir.r4.model.CanonicalType", "base64Binary, org.hl7.fhir.r4.model.Base64BinaryType", "instant, org.hl7.fhir.r4.model.InstantType", "date, org.hl7.fhir.r4.model.DateType", "dateTime, org.hl7.fhir.r4.model.DateTimeType", "time, org.hl7.fhir.r4.model.TimeType", "code, org.hl7.fhir.r4.model.CodeType", "oid, org.hl7.fhir.r4.model.OidType", "id, org.hl7.fhir.r4.model.IdType", "markdown, org.hl7.fhir.r4.model.MarkdownType", "unsignedInt, org.hl7.fhir.r4.model.UnsignedIntType", "positiveInt, org.hl7.fhir.dstu2.model.PositiveIntType", "uuid, org.hl7.fhir.r4.model.UuidType" })
        void primitivesRenderExpectedCanonicalName(final String localId, final String expectedFqn) {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(SD_PREFIX + localId);
            // Then
            assertAll(() -> assertThat(result).as("optional for '%s'", localId).isPresent(), () -> assertThat(result.get().toString()).as("canonical name of '%s'", localId).isEqualTo(expectedFqn));
        }
    }

    @Nested
    @DisplayName("FHIRPath system types")
    class FhirPathTypes {

        @Test
        @DisplayName("System.Boolean is mapped to BooleanType")
        void mapsSystemBoolean() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "Boolean")).contains(ClassName.get(BooleanType.class));
        }

        @Test
        @DisplayName("System.Boolean reuses exactly the same TypeName as the StructureDefinition flavour")
        void systemBooleanSharesTypeNameWithPrimitive() {
            // When
            final Optional<TypeName> fhirPath = fixture.getWiredImplementation(FP_PREFIX + "Boolean");
            final Optional<TypeName> primitive = fixture.getWiredImplementation(SD_PREFIX + "boolean");
            // Then
            assertAll(() -> assertThat(fhirPath).contains(ClassName.get(BooleanType.class)), () -> assertThat(fhirPath).isEqualTo(primitive));
        }

        @Test
        @DisplayName("System.String is mapped to StringType")
        void mapsSystemString() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "String")).contains(ClassName.get(StringType.class));
        }

        @Test
        @DisplayName("System.Integer is mapped to IntegerType")
        void mapsSystemInteger() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "Integer")).contains(ClassName.get(IntegerType.class));
        }

        @Test
        @DisplayName("System.Decimal is mapped to DecimalType")
        void mapsSystemDecimal() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "Decimal")).contains(ClassName.get(DecimalType.class));
        }

        @Test
        @DisplayName("System.DateTime is mapped to DateTimeType")
        void mapsSystemDateTime() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "DateTime")).contains(ClassName.get(DateTimeType.class));
        }

        @Test
        @DisplayName("System.Time is mapped to TimeType")
        void mapsSystemTime() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "Time")).contains(ClassName.get(TimeType.class));
        }

        @Test
        @DisplayName("unknown FHIRPath type is not mapped")
        void unknownFhirPathTypeIsEmpty() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "Unknown")).isEmpty();
        }

        @ParameterizedTest(name = "FHIRPath type ''{0}'' outside the curated list stays unmapped")
        @ValueSource(strings = { "Long", "Quantity", "Date", "Base64Binary", "Url", "Uri", "Oid", "Uuid", "Mixed", "List", "Any", "Choice", "Float", "system.string" })
        void uncuratedFhirPathTypesReturnEmpty(final String typeName) {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(FP_PREFIX + typeName);
            // Then - neither aliased to a wired type nor an exception
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("System.Date is NOT aliased to DateType")
        void systemDateIsNotDateType() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "Date")).isNotEqualTo(Optional.of(ClassName.get(DateType.class)));
        }

        @Test
        @DisplayName("System.Long is NOT aliased to IntegerType")
        void systemLongIsNotIntegerType() {
            assertThat(fixture.getWiredImplementation(FP_PREFIX + "Long")).isNotEqualTo(Optional.of(ClassName.get(IntegerType.class)));
        }
    }

    @Nested
    @DisplayName("Core structure definitions")
    class StructureDefinitions {

        @Test
        @DisplayName("BackboneElement is mapped to BackboneElement")
        void mapsBackboneElement() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "BackboneElement")).contains(ClassName.get(BackboneElement.class));
        }

        @Test
        @DisplayName("Element is mapped to Element")
        void mapsElement() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "Element")).contains(ClassName.get(org.hl7.fhir.r4.model.Element.class));
        }

        @Test
        @DisplayName("Resource is mapped to Resource")
        void mapsResource() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "Resource")).contains(ClassName.get(Resource.class));
        }

        @ParameterizedTest(name = "near miss ''{0}'' stays unmapped")
        @ValueSource(strings = { // lower case tail
        // pluralized
        "element", // camel case broken
        "resources", // prefix matching must not happen
        "Backboneelement", // prefix matching must not happen
        "backboneelement", // suffix matching must not happen
        "stringx", // wrong case
        "xstring", // wrong case
        "base64binary", // wrong case
        "datetime", // wrong case
        "unsignedint", "String" })
        void nearMissesOfCoreNamesReturnEmpty(final String localId) {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(SD_PREFIX + localId);
            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("'Element' (capital E) and 'element' are treated differently")
        void elementMatchingIsCaseSensitive() {
            assertAll(() -> assertThat(fixture.getWiredImplementation(SD_PREFIX + "Element")).contains(ClassName.get(org.hl7.fhir.r4.model.Element.class)), () -> assertThat(fixture.getWiredImplementation(SD_PREFIX + "element")).isEmpty());
        }

        @Test
        @DisplayName("'Resource' (singular) and 'resources' (plural) are treated differently")
        void resourceMatchingIsExact() {
            assertAll(() -> assertThat(fixture.getWiredImplementation(SD_PREFIX + "Resource")).contains(ClassName.get(Resource.class)), () -> assertThat(fixture.getWiredImplementation(SD_PREFIX + "resources")).isEmpty());
        }
    }

    @Nested
    @DisplayName("Value sets")
    class ValueSets {

        @Test
        @DisplayName("administrative-gender is mapped to Enumeration<AdministrativeGender>")
        void mapsAdministrativeGender() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "administrative-gender")).contains(ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class));
        }

        @Test
        @DisplayName("bundle-type is mapped to Enumeration<BundleType>")
        void mapsBundleType() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "bundle-type")).contains(ParameterizedTypeName.get(Enumeration.class, Bundle.BundleType.class));
        }

        @Test
        @DisplayName("composition-attestation-mode is mapped to Enumeration<CompositionAttestationMode>")
        void mapsCompositionAttestationMode() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "composition-attestation-mode")).contains(ParameterizedTypeName.get(Enumeration.class, CompositionAttestationMode.class));
        }

        @Test
        @DisplayName("composition-status is mapped to Enumeration<CompositionStatus>")
        void mapsCompositionStatus() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "composition-status")).contains(ParameterizedTypeName.get(Enumeration.class, Composition.CompositionStatus.class));
        }

        @Test
        @DisplayName("contact-point-system is mapped to Enumeration<ContactPointSystem>")
        void mapsContactPointSystem() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "contact-point-system")).contains(ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointSystem.class));
        }

        @Test
        @DisplayName("contact-point-use is mapped to Enumeration<ContactPointUse>")
        void mapsContactPointUse() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "contact-point-use")).contains(ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointUse.class));
        }

        @Test
        @DisplayName("document-relationship-type is mapped to Enumeration<DocumentRelationshipType>")
        void mapsDocumentRelationshipType() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "document-relationship-type")).contains(ParameterizedTypeName.get(Enumeration.class, Composition.DocumentRelationshipType.class));
        }

        @Test
        @DisplayName("fm-status is mapped to Enumeration<CoverageStatus>")
        void mapsCoverageStatus() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "fm-status")).contains(ParameterizedTypeName.get(Enumeration.class, Coverage.CoverageStatus.class));
        }

        @Test
        @DisplayName("http-verb is mapped to Enumeration<HTTPVerb>")
        void mapsHttpVerb() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "http-verb")).contains(ParameterizedTypeName.get(Enumeration.class, Bundle.HTTPVerb.class));
        }

        @Test
        @DisplayName("identifier-use is mapped to Enumeration<IdentifierUse>")
        void mapsIdentifierUse() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "identifier-use")).contains(ParameterizedTypeName.get(Enumeration.class, Identifier.IdentifierUse.class));
        }

        @Test
        @DisplayName("link-type is mapped to Enumeration<LinkType>")
        void mapsLinkType() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "link-type")).contains(ParameterizedTypeName.get(Enumeration.class, Patient.LinkType.class));
        }

        @Test
        @DisplayName("list-mode is mapped to Enumeration<SectionMode>")
        void mapsSectionMode() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "list-mode")).contains(ParameterizedTypeName.get(Enumeration.class, Composition.SectionMode.class));
        }

        @Test
        @DisplayName("name-use is mapped to Enumeration<NameUse>")
        void mapsNameUse() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "name-use")).contains(ParameterizedTypeName.get(Enumeration.class, HumanName.NameUse.class));
        }

        @Test
        @DisplayName("resource-types is mapped to UriType")
        void mapsResourceTypes() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "resource-types")).contains(ClassName.get(UriType.class));
        }

        @Test
        @DisplayName("resource-types is a PLAIN UriType, not a parameterized Enumeration")
        void resourceTypesIsPlainUriType() {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(VS_PREFIX + "resource-types");
            // Then
            assertAll(() -> assertThat(result).contains(ClassName.get(UriType.class)), () -> assertThat(result.get()).isEqualTo(ClassName.get(UriType.class)), () -> assertThat(result.get()).isNotEqualTo(ParameterizedTypeName.get(Enumeration.class, UriType.class)));
        }

        @Test
        @DisplayName("search-entry-mode is mapped to Enumeration<SearchEntryMode>")
        void mapsSearchEntryMode() {
            assertThat(fixture.getWiredImplementation(VS_PREFIX + "search-entry-mode")).contains(ParameterizedTypeName.get(Enumeration.class, Bundle.SearchEntryMode.class));
        }

        @Test
        @DisplayName("v3-ConfidentialityClassification is mapped to Enumeration<DocumentConfidentiality>")
        void mapsDocumentConfidentiality() {
            assertThat(fixture.getWiredImplementation(TERMINOLOGY_VS_PREFIX + "v3-ConfidentialityClassification")).contains(ParameterizedTypeName.get(Enumeration.class, Composition.DocumentConfidentiality.class));
        }

        @Test
        @DisplayName("value sets without explicit mapping return an empty optional")
        @CsvSource({ "coverage-class", "coverage-copay-type", "doc-typecodes", "identifier-type", "iso3166-1-2", "languages", "list-empty-reason", "list-order", "marital-status", "mimetypes", "name-part-qualifier", "patient-contactrelationship", "security-labels", "signature-type", "subscriber-relationship" })
        void unmappedValueSetsReturnEmpty(final String valueSetName) {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(VS_PREFIX + valueSetName);
            // Then
            assertThat(result).isEmpty();
        }

        @ParameterizedTest(name = "value set near miss ''{0}'' stays unmapped")
        @ValueSource(strings = { // singular - must NOT get the plain UriType mapping
        "administrative_gender", // singular - must NOT get the plain UriType mapping
        "administrativegender", // singular - must NOT get the plain UriType mapping
        "bundletype", // singular - must NOT get the plain UriType mapping
        "bundle-types", // singular - must NOT get the plain UriType mapping
        "contactpoint-system", // singular - must NOT get the plain UriType mapping
        "contactpointuse", // singular - must NOT get the plain UriType mapping
        "http-verbs", "resource-type", "names-use", "list-modes" })
        void valueSetNearMissesReturnEmpty(final String valueSetName) {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(VS_PREFIX + valueSetName);
            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("'resource-types' (plural) is wired, 'resource-type' (singular) is not")
        void resourceTypeIsExactlyMatched() {
            assertAll(() -> assertThat(fixture.getWiredImplementation(VS_PREFIX + "resource-types")).contains(ClassName.get(UriType.class)), () -> assertThat(fixture.getWiredImplementation(VS_PREFIX + "resource-type")).isEmpty());
        }

        @Test
        @DisplayName("'list-mode' is wired to SectionMode while 'list-order' is not")
        void listModeAndListOrderAreDifferent() {
            assertAll(() -> assertThat(fixture.getWiredImplementation(VS_PREFIX + "list-mode")).contains(ParameterizedTypeName.get(Enumeration.class, Composition.SectionMode.class)), () -> assertThat(fixture.getWiredImplementation(VS_PREFIX + "list-order")).isEmpty());
        }

        @Test
        @DisplayName("'mimetypes' is deliberately unwired although UriType/CodeType would be plausible")
        void mimetypesIsNotWired() {
            final Optional<TypeName> result = fixture.getWiredImplementation(VS_PREFIX + "mimetypes");
            assertAll(() -> assertThat(result).isEmpty(), () -> assertThat(result).isNotEqualTo(Optional.of(ClassName.get(UriType.class))), () -> assertThat(result).isNotEqualTo(Optional.of(ClassName.get(CodeType.class))));
        }
    }

    @Nested
    @DisplayName("Scheme, host and path variants")
    class SchemeHostVariants {

        @ParameterizedTest(name = "variant ''{0}'' stays unmapped")
        @ValueSource(strings = { "https://hl7.org/fhir/StructureDefinition/string", "http://www.hl7.org/fhir/StructureDefinition/string", "http://hl7.org/fhir/StructureDefinition/string/", "http://hl7.org/fhir/StructureDefinition/string#summary", "http://hl7.org/fhir/StructureDefinition/string?_format=json", "http://hl7.org/fhir/DSTU3/StructureDefinition/string", "http://hl7.org/fhir/R4/StructureDefinition/string", "http://hl7.org/fhir/r5/StructureDefinition/string", "http://terminology.hl7.org/StructureDefinition/string", "http://hl7.org/fhir/STU3/ValueSet/administrative-gender" })
        void variantsReturnEmpty(final String uri) {
            // When - no normalization/parsing happens, the raw String is compared
            final Optional<TypeName> result = fixture.getWiredImplementation(uri);
            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("the scheme is significant: https does not resolve to StringType")
        void httpsDoesNotResolve() {
            assertAll(() -> assertThat(fixture.getWiredImplementation(SD_PREFIX + "string")).contains(ClassName.get(StringType.class)), () -> assertThat(fixture.getWiredImplementation("https://hl7.org/fhir/StructureDefinition/string")).isEmpty());
        }

        @Test
        @DisplayName("fragments/query strings/trailing slashes are not stripped")
        void noUriNormalization() {
            final String wired = SD_PREFIX + "string";
            assertAll(() -> assertThat(fixture.getWiredImplementation(wired)).isPresent(), () -> assertThat(fixture.getWiredImplementation(wired + "/")).isEmpty(), () -> assertThat(fixture.getWiredImplementation(wired + "#f")).isEmpty(), () -> assertThat(fixture.getWiredImplementation(wired + "?x=1")).isEmpty());
        }

        @Test
        @DisplayName("the middle path segment matters: CodeSystem URIs are never resolved")
        void codeSystemSegmentIsNotResolved() {
            assertAll(() -> assertThat(fixture.getWiredImplementation("http://hl7.org/fhir/CodeSystem/administrative-gender")).isEmpty(), () -> assertThat(fixture.getWiredImplementation("http://terminology.hl7.org/CodeSystem/v3-ConfidentialityClassification")).isEmpty());
        }

        @Test
        @DisplayName("the confidentiality binding is only wired under the terminology.hl7.org host")
        void confidentialityBindingIsHostSpecific() {
            assertAll(() -> assertThat(fixture.getWiredImplementation(TERMINOLOGY_VS_PREFIX + "v3-ConfidentialityClassification")).isPresent(), () -> assertThat(fixture.getWiredImplementation(VS_PREFIX + "v3-ConfidentialityClassification")).isEmpty(), () -> assertThat(fixture.getWiredImplementation(TERMINOLOGY_VS_PREFIX + "v3-Confidentiality")).isEmpty());
        }
    }

    @Nested
    @DisplayName("Dynamically constructed input strings")
    class DynamicStrings {

        @Test
        @DisplayName("a heap built (non interned) String matches the wired label")
        void heapBuiltStringMatches() {
            // Given - identical content, different instance
            final char[] chars = SD_PREFIX.concat("string").toCharArray();
            final String dynamic = new String(chars);
            // Then - the switch uses equals semantics
            assertAll(() -> assertThat(dynamic).isNotSameAs(SD_PREFIX + "string"), () -> assertThat(dynamic).isEqualTo(SD_PREFIX + "string"), () -> assertThat(fixture.getWiredImplementation(dynamic)).contains(ClassName.get(StringType.class)));
        }

        @Test
        @DisplayName("runtime concatenation resolves identically to the literal")
        void runtimeConcatenationResolves() {
            // Given - joined at runtime, therefore not constant folded
            final String uri = String.join("", "http://hl7.org/fhir/", "StructureDefinition/", "integer");
            // Then
            assertThat(fixture.getWiredImplementation(uri)).contains(ClassName.get(IntegerType.class));
        }

        @Test
        @DisplayName("a StringBuilder produced URI yields a value-equal parameterized TypeName")
        void stringBuilderProducedUriResolves() {
            // Given
            final String uri = new StringBuilder("http://hl7.org/fhir/ValueSet/").append("name-use").toString();
            // Then - compared with equals(), not with ==
            assertThat(fixture.getWiredImplementation(uri)).contains(ParameterizedTypeName.get(Enumeration.class, HumanName.NameUse.class));
        }

        @Test
        @DisplayName("indirectly produced Strings behave exactly like literals")
        void indirectlyProducedStringResolves() {
            // Given
            final String uri = String.valueOf("http://hl7.org/fhir/StructureDefinition/date");
            // Then
            assertThat(fixture.getWiredImplementation(uri)).contains(ClassName.get(DateType.class));
        }
    }

    @Nested
    @DisplayName("Uniqueness of the resolved type names")
    class Uniqueness {

        @Test
        @DisplayName("adjacent primitives are not wired to the same TypeName")
        void booleanAndIntegerAreDistinct() {
            final Optional<TypeName> bool = fixture.getWiredImplementation(SD_PREFIX + "boolean");
            final Optional<TypeName> integer = fixture.getWiredImplementation(SD_PREFIX + "integer");
            assertAll(() -> assertThat(bool).isPresent(), () -> assertThat(integer).isPresent(), () -> assertThat(bool).isNotEqualTo(integer));
        }

        @Test
        @DisplayName("date, dateTime and time stay pairwise distinct")
        void temporalFamilyIsDistinct() {
            final Optional<TypeName> date = fixture.getWiredImplementation(SD_PREFIX + "date");
            final Optional<TypeName> dateTime = fixture.getWiredImplementation(SD_PREFIX + "dateTime");
            final Optional<TypeName> time = fixture.getWiredImplementation(SD_PREFIX + "time");
            assertAll(() -> assertThat(date).contains(ClassName.get(DateType.class)), () -> assertThat(dateTime).contains(ClassName.get(DateTimeType.class)), () -> assertThat(time).contains(ClassName.get(TimeType.class)), () -> assertThat(date).isNotEqualTo(dateTime), () -> assertThat(date).isNotEqualTo(time), () -> assertThat(dateTime).isNotEqualTo(time));
        }

        @Test
        @DisplayName("uri, url, canonical and code are not collapsed onto one ClassName")
        void stringLikePrimitivesAreDistinct() {
            final Optional<TypeName> uri = fixture.getWiredImplementation(SD_PREFIX + "uri");
            final Optional<TypeName> url = fixture.getWiredImplementation(SD_PREFIX + "url");
            final Optional<TypeName> canonical = fixture.getWiredImplementation(SD_PREFIX + "canonical");
            final Optional<TypeName> code = fixture.getWiredImplementation(SD_PREFIX + "code");
            assertAll(() -> assertThat(uri).contains(ClassName.get(UriType.class)), () -> assertThat(url).contains(ClassName.get(UrlType.class)), () -> assertThat(canonical).contains(ClassName.get(CanonicalType.class)), () -> assertThat(code).contains(ClassName.get(CodeType.class)), () -> assertThat(uri).isNotEqualTo(url), () -> assertThat(uri).isNotEqualTo(canonical), () -> assertThat(uri).isNotEqualTo(code), () -> assertThat(url).isNotEqualTo(canonical), () -> assertThat(canonical).isNotEqualTo(code));
        }

        @Test
        @DisplayName("id and oid keep their own ClassName instead of inheriting the UriType mapping")
        void identifierLikePrimitivesKeepOwnType() {
            final Optional<TypeName> id = fixture.getWiredImplementation(SD_PREFIX + "id");
            final Optional<TypeName> oid = fixture.getWiredImplementation(SD_PREFIX + "oid");
            final Optional<TypeName> uri = fixture.getWiredImplementation(SD_PREFIX + "uri");
            assertAll(() -> assertThat(id).contains(ClassName.get(IdType.class)), () -> assertThat(oid).contains(ClassName.get(OidType.class)), () -> assertThat(id).isNotEqualTo(uri), () -> assertThat(oid).isNotEqualTo(uri), () -> assertThat(id).isNotEqualTo(oid));
        }

        @Test
        @DisplayName("value set mappings really return a ParameterizedTypeName, not the raw Enumeration")
        void valueSetsAreParameterized() {
            // When
            final Optional<TypeName> result = fixture.getWiredImplementation(VS_PREFIX + "name-use");
            // Then
            assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result.get()).isEqualTo(ParameterizedTypeName.get(Enumeration.class, HumanName.NameUse.class)), () -> assertThat(result.get()).isNotEqualTo(ClassName.get(Enumeration.class)));
        }

        @Test
        @DisplayName("'resource-types' intentionally shares the plain UriType TypeName with 'uri'")
        void resourceTypesSharesUriType() {
            final Optional<TypeName> valueSet = fixture.getWiredImplementation(VS_PREFIX + "resource-types");
            final Optional<TypeName> primitive = fixture.getWiredImplementation(SD_PREFIX + "uri");
            assertAll(() -> assertThat(valueSet).isPresent(), () -> assertThat(primitive).isPresent(), () -> assertThat(valueSet).isEqualTo(primitive));
        }

        @Test
        @DisplayName("aggregate guard: every curated label is present and value-equal")
        void everyCuratedLabelIsPresent() {
            final Map<String, TypeName> mappings = curatedMappings();
            for (final Map.Entry<String, TypeName> entry : mappings.entrySet()) {
                final String uri = entry.getKey();
                final Optional<TypeName> result = fixture.getWiredImplementation(uri);
                assertAll(() -> assertThat(result).as("curated label '%s' must not fall through to the default branch", uri).isEqualTo(Optional.of(entry.getValue())));
            }
        }
    }

    @Nested
    @DisplayName("Class initialization and classpath robustness")
    class ClassInitialization {

        @Test
        @DisplayName("the locator class initializes without NoClassDefFoundError/ExceptionInInitializerError")
        void classInitializesSuccessfully() {
            assertAll(() -> assertDoesNotThrow(() -> Class.forName("de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4")), () -> assertDoesNotThrow(() -> new FrameworkTypeLocatorR4(contextProvider)));
        }

        @Test
        @DisplayName("the DSTU2 backed positiveInt mapping is stable across repeated lookups")
        void positiveIntIsStableOnRepeatedLookup() {
            // When
            final Optional<TypeName> first = fixture.getWiredImplementation(SD_PREFIX + "positiveInt");
            final Optional<TypeName> second = fixture.getWiredImplementation(SD_PREFIX + "positiveInt");
            // Then - lazily initialized static constant must not blow up
            assertAll(() -> assertThat(first).contains(ClassName.get(PositiveIntType.class)), () -> assertThat(second).contains(ClassName.get(PositiveIntType.class)), () -> assertThat(first).isEqualTo(second));
        }

        @Test
        @DisplayName("rarely used codesystem enumerations resolve on first touch")
        void compositionAttestationModeResolvesOnFreshInstance() {
            // Given - a brand new instance, so nothing has been touched before
            final FrameworkTypeLocatorR4 fresh = new FrameworkTypeLocatorR4(contextProvider);
            // When
            final Optional<TypeName> result = fresh.getWiredImplementation(VS_PREFIX + "composition-attestation-mode");
            // Then
            assertThat(result).contains(ParameterizedTypeName.get(Enumeration.class, CompositionAttestationMode.class));
        }
    }

    @Nested
    @DisplayName("Extreme, malformed and concurrent inputs")
    class Robustness {

        @Test
        @DisplayName("very long selectors are handled without side effects")
        void veryLongSelectorReturnsEmpty() {
            // Given - 10000 characters in total
            final StringBuilder builder = new StringBuilder(SD_PREFIX);
            while (builder.length() < 10_000) {
                builder.append('x');
            }
            final String longUri = builder.toString();
            assertThat(longUri).hasSize(10_000);
            // When / Then
            assertThat(fixture.getWiredImplementation(longUri)).isEmpty();
        }

        @Test
        @DisplayName("embedded control characters defeat exact matching")
        void controlCharactersReturnEmpty() {
            final String uri = SD_PREFIX + "string\n\u0000";
            assertThat(fixture.getWiredImplementation(uri)).isEmpty();
        }

        @Test
        @DisplayName("non ASCII input is not transliterated into a wired label")
        void nonAsciiInputReturnsEmpty() {
            assertThat(fixture.getWiredImplementation(SD_PREFIX + "stra\u00dfe")).isEmpty();
        }

        @Test
        @DisplayName("concurrent lookups on the SAME instance are deterministic and exception free")
        void concurrentLookupsAreDeterministic() throws Exception {
            // Given
            final int threadCount = 8;
            final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            final CountDownLatch startGate = new CountDownLatch(1);
            final List<Future<Boolean>> futures = new ArrayList<>();
            try {
                for (int i = 0; i < threadCount; i++) {
                    futures.add(executor.submit(() -> {
                        startGate.await();
                        // mixed wired and unmapped labels, executed on the shared instance
                        assertThat(fixture.getWiredImplementation(SD_PREFIX + "boolean")).contains(ClassName.get(BooleanType.class));
                        assertThat(fixture.getWiredImplementation(SD_PREFIX + "string")).contains(ClassName.get(StringType.class));
                        assertThat(fixture.getWiredImplementation(VS_PREFIX + "administrative-gender")).contains(ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class));
                        assertThat(fixture.getWiredImplementation(VS_PREFIX + "resource-types")).contains(ClassName.get(UriType.class));
                        assertThat(fixture.getWiredImplementation(SD_PREFIX + "Patient")).isEmpty();
                        return Boolean.TRUE;
                    }));
                }
                // When - all threads start simultaneously
                startGate.countDown();
                // Then
                for (final Future<Boolean> future : futures) {
                    assertThat(future.get(15, TimeUnit.SECONDS)).isTrue();
                }
            } finally {
                executor.shutdownNow();
            }
        }
    }

    @Nested
    @DisplayName("Reflection based invocation contract")
    class ReflectionContract {

        @Test
        @DisplayName("the focal method signature/visibility contract holds")
        void methodSignatureContract() throws NoSuchMethodException {
            // Given - inspection alone must never throw
            final Method method = FrameworkTypeLocatorR4.class.getDeclaredMethod("getWiredImplementation", String.class);
            // Then
            assertAll(() -> assertThat(Modifier.isProtected(method.getModifiers())).as("method must be protected").isTrue(), () -> assertThat(method.getDeclaringClass()).as("declaring class").isEqualTo(FrameworkTypeLocatorR4.class), () -> assertThat(method.getParameterCount()).isEqualTo(1), () -> assertThat(method.getParameterTypes()[0]).isEqualTo(String.class), () -> assertThat(method.getReturnType()).isEqualTo(Optional.class));
        }

        @Test
        @DisplayName("a null argument surfaces as an InvocationTargetException wrapping an NPE")
        void nullArgumentWrappedInInvocationTargetException() throws NoSuchMethodException {
            // Given
            final Method method = FrameworkTypeLocatorR4.class.getDeclaredMethod("getWiredImplementation", String.class);
            method.setAccessible(true);
            // When
            final InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () -> method.invoke(fixture, new Object[] { null }));
            // Then
            assertThat(thrown.getCause()).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("an unmapped URI yields Optional.empty() whose .get() throws NoSuchElementException")
        void emptyOptionalContract() throws NoSuchMethodException {
            // Given
            final Method method = FrameworkTypeLocatorR4.class.getDeclaredMethod("getWiredImplementation", String.class);
            method.setAccessible(true);
            // When
            @SuppressWarnings("unchecked")
            final Optional<TypeName> result = (Optional<TypeName>) method.invoke(fixture, SD_PREFIX + "Patient");
            // Then
            assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> assertThrows(NoSuchElementException.class, result::get));
        }

        @Test
        @DisplayName("the focal method is not publicly reachable (protected + package private class)")
        void accessControlContract() throws NoSuchMethodException {
            // Given
            final Method method = FrameworkTypeLocatorR4.class.getDeclaredMethod("getWiredImplementation", String.class);
            // Then - the declaring class is package private and the method is protected, so a
            // caller from a foreign package receives java.lang.IllegalAccessException unless
            // setAccessible(true) is applied. This test class lives in the SAME package, hence
            // the reflective call succeeds here (package access is granted to protected members).
            assertAll(() -> assertThat(Modifier.isPublic(FrameworkTypeLocatorR4.class.getModifiers())).as("declaring class must not be public").isFalse(), () -> assertThat(Modifier.isProtected(method.getModifiers())).isTrue(), () -> {
                final Object outcome = method.invoke(fixture, SD_PREFIX + "string");
                assertThat(outcome).isEqualTo(Optional.of(ClassName.get(StringType.class)));
            });
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start a strict/lenient mockito session so that all annotations (@Mock) are
        // processed and the session can be validated & closed afterwards.
        this.mockitoSession = org.mockito.Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
        assertNotNull(this.contextProvider, "context provider mock must be initialized");
        // Given: the object under test, wired with its only dependency
        this.fixture = new FrameworkTypeLocatorR4(this.contextProvider);
        assertNotNull(this.fixture, "object under test must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        if (this.mockitoSession != null) {
            this.mockitoSession.finishMocking();
            this.mockitoSession = null;
        }
        this.fixture = null;
    }

    /**
     * Builds the complete, manually curated mapping table of the focal method. Used by the
     * aggregate regression guard so that an accidental removal/rename of a case label is caught.
     */
    private static Map<String, TypeName> curatedMappings() {
        final Map<String, TypeName> mappings = new LinkedHashMap<>();
        // --- HL7 FHIR primitives -------------------------------------
        mappings.put(SD_PREFIX + "boolean", ClassName.get(BooleanType.class));
        mappings.put(SD_PREFIX + "integer", ClassName.get(IntegerType.class));
        mappings.put(SD_PREFIX + "string", ClassName.get(StringType.class));
        mappings.put(SD_PREFIX + "decimal", ClassName.get(DecimalType.class));
        mappings.put(SD_PREFIX + "uri", ClassName.get(UriType.class));
        mappings.put(SD_PREFIX + "url", ClassName.get(UrlType.class));
        mappings.put(SD_PREFIX + "canonical", ClassName.get(CanonicalType.class));
        mappings.put(SD_PREFIX + "base64Binary", ClassName.get(Base64BinaryType.class));
        mappings.put(SD_PREFIX + "instant", ClassName.get(InstantType.class));
        mappings.put(SD_PREFIX + "date", ClassName.get(DateType.class));
        mappings.put(SD_PREFIX + "dateTime", ClassName.get(DateTimeType.class));
        mappings.put(SD_PREFIX + "time", ClassName.get(TimeType.class));
        mappings.put(SD_PREFIX + "code", ClassName.get(CodeType.class));
        mappings.put(SD_PREFIX + "oid", ClassName.get(OidType.class));
        mappings.put(SD_PREFIX + "id", ClassName.get(IdType.class));
        mappings.put(SD_PREFIX + "markdown", ClassName.get(MarkdownType.class));
        mappings.put(SD_PREFIX + "unsignedInt", ClassName.get(UnsignedIntType.class));
        mappings.put(SD_PREFIX + "positiveInt", ClassName.get(PositiveIntType.class));
        mappings.put(SD_PREFIX + "uuid", ClassName.get(UuidType.class));
        // --- FHIRPath system types -----------------------------------
        mappings.put(FP_PREFIX + "Boolean", ClassName.get(BooleanType.class));
        mappings.put(FP_PREFIX + "String", ClassName.get(StringType.class));
        mappings.put(FP_PREFIX + "Integer", ClassName.get(IntegerType.class));
        mappings.put(FP_PREFIX + "Decimal", ClassName.get(DecimalType.class));
        mappings.put(FP_PREFIX + "DateTime", ClassName.get(DateTimeType.class));
        mappings.put(FP_PREFIX + "Time", ClassName.get(TimeType.class));
        // --- core structure definitions ------------------------------
        mappings.put(SD_PREFIX + "BackboneElement", ClassName.get(BackboneElement.class));
        mappings.put(SD_PREFIX + "Element", ClassName.get(org.hl7.fhir.r4.model.Element.class));
        mappings.put(SD_PREFIX + "Resource", ClassName.get(Resource.class));
        // --- value sets ----------------------------------------------
        mappings.put(VS_PREFIX + "administrative-gender", ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class));
        mappings.put(VS_PREFIX + "bundle-type", ParameterizedTypeName.get(Enumeration.class, Bundle.BundleType.class));
        mappings.put(VS_PREFIX + "composition-attestation-mode", ParameterizedTypeName.get(Enumeration.class, CompositionAttestationMode.class));
        mappings.put(VS_PREFIX + "composition-status", ParameterizedTypeName.get(Enumeration.class, Composition.CompositionStatus.class));
        mappings.put(VS_PREFIX + "contact-point-system", ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointSystem.class));
        mappings.put(VS_PREFIX + "contact-point-use", ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointUse.class));
        mappings.put(VS_PREFIX + "document-relationship-type", ParameterizedTypeName.get(Enumeration.class, Composition.DocumentRelationshipType.class));
        mappings.put(VS_PREFIX + "fm-status", ParameterizedTypeName.get(Enumeration.class, Coverage.CoverageStatus.class));
        mappings.put(VS_PREFIX + "http-verb", ParameterizedTypeName.get(Enumeration.class, Bundle.HTTPVerb.class));
        mappings.put(VS_PREFIX + "identifier-use", ParameterizedTypeName.get(Enumeration.class, Identifier.IdentifierUse.class));
        mappings.put(VS_PREFIX + "link-type", ParameterizedTypeName.get(Enumeration.class, Patient.LinkType.class));
        mappings.put(VS_PREFIX + "list-mode", ParameterizedTypeName.get(Enumeration.class, Composition.SectionMode.class));
        mappings.put(VS_PREFIX + "name-use", ParameterizedTypeName.get(Enumeration.class, HumanName.NameUse.class));
        mappings.put(VS_PREFIX + "resource-types", ClassName.get(UriType.class));
        mappings.put(VS_PREFIX + "search-entry-mode", ParameterizedTypeName.get(Enumeration.class, Bundle.SearchEntryMode.class));
        mappings.put(TERMINOLOGY_VS_PREFIX + "v3-ConfidentialityClassification", ParameterizedTypeName.get(Enumeration.class, Composition.DocumentConfidentiality.class));
        return mappings;
    }

    @Test
    @DisplayName("unknown structure definition returns an empty optional")
    void unknownStructureDefinitionReturnsEmpty() {
        // When
        final Optional<TypeName> result = fixture.getWiredImplementation(SD_PREFIX + "SomeUnknownResource");
        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("empty resource URI returns an empty optional")
    void emptyUriReturnsEmpty() {
        assertThat(fixture.getWiredImplementation("")).isEmpty();
    }

//     @Test
//     @DisplayName("null-ish and malformed URIs are handled gracefully")
//     @ValueSource(strings = { "not-a-uri", "http://example.org/StructureDefinition/string", SD_PREFIX.toLowerCase(java.util.Locale.ROOT) + "string", " " + SD_PREFIX + "string" })
//     void nonExactMatchesReturnEmpty(final String uri) {
//         // When / Then - the lookup is an exact match, therefore nothing is found
//         assertThat(fixture.getWiredImplementation(uri)).isEmpty();
//     }

    @Test
    @DisplayName("repeated invocations deliver the same result")
    void isRepeatable() {
        // Given
        final String uri = SD_PREFIX + "string";
        // When
        final Optional<TypeName> first = fixture.getWiredImplementation(uri);
        final Optional<TypeName> second = fixture.getWiredImplementation(uri);
        // Then
        assertAll(() -> assertThat(first).isEqualTo(second), () -> assertThat(first).contains(ClassName.get(StringType.class)));
    }

    @Test
    @DisplayName("all known mappings deliver a present, non-null type name")
    void allKnownMappingsArePresent() {
        // Given
        final String[] uris = { SD_PREFIX + "boolean", SD_PREFIX + "integer", SD_PREFIX + "string", SD_PREFIX + "decimal", SD_PREFIX + "uri", SD_PREFIX + "url", SD_PREFIX + "canonical", SD_PREFIX + "base64Binary", SD_PREFIX + "instant", SD_PREFIX + "date", SD_PREFIX + "dateTime", SD_PREFIX + "time", SD_PREFIX + "code", SD_PREFIX + "oid", SD_PREFIX + "id", SD_PREFIX + "markdown", SD_PREFIX + "unsignedInt", SD_PREFIX + "positiveInt", SD_PREFIX + "uuid", FP_PREFIX + "Boolean", FP_PREFIX + "String", FP_PREFIX + "Integer", FP_PREFIX + "Decimal", FP_PREFIX + "DateTime", FP_PREFIX + "Time", SD_PREFIX + "BackboneElement", SD_PREFIX + "Element", SD_PREFIX + "Resource", VS_PREFIX + "administrative-gender", VS_PREFIX + "bundle-type", VS_PREFIX + "composition-attestation-mode", VS_PREFIX + "composition-status", VS_PREFIX + "contact-point-system", VS_PREFIX + "contact-point-use", VS_PREFIX + "document-relationship-type", VS_PREFIX + "fm-status", VS_PREFIX + "http-verb", VS_PREFIX + "identifier-use", VS_PREFIX + "link-type", VS_PREFIX + "list-mode", VS_PREFIX + "name-use", VS_PREFIX + "resource-types", VS_PREFIX + "search-entry-mode", "http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification" };
        // When / Then
        for (final String uri : uris) {
            final Optional<TypeName> result = fixture.getWiredImplementation(uri);
            assertAll(() -> assertThat(result).as("result for '%s'", uri).isPresent(), () -> assertThat(result.orElse(null)).as("type name for '%s'", uri).isNotNull());
        }
    }

    @Test
    @DisplayName("the resolution does not depend on the injected context provider")
    void doesNotTouchContextProvider() {
        // Given
        final String uri = SD_PREFIX + "boolean";
        // When
        final Optional<TypeName> result = fixture.getWiredImplementation(uri);
        // Then
        assertThat(result).contains(ClassName.get(BooleanType.class));
        org.mockito.Mockito.verifyNoMoreInteractions(this.contextProvider);
    }

    @Test
    @DisplayName("a well formed but unmapped resource (Patient) falls through to the default branch")
    void unmappedResourceReturnsEmpty() {
        final Optional<TypeName> result = fixture.getWiredImplementation(SD_PREFIX + "Patient");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("the returned reference is never null - even for the default branch")
    void neverReturnsNullOptional() {
        // When
        final Optional<TypeName> result = fixture.getWiredImplementation(SD_PREFIX + "does-not-exist");
        // Then - callers may safely chain map/orElse
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> assertThat(result.orElse(null)).isNull());
    }

    @Test
    @DisplayName("a null resource URI leads to a NullPointerException (documented current behaviour)")
    void nullSelectorThrowsNullPointer() {
        // Expect - the String switch dereferences the selector
        assertThrows(NullPointerException.class, () -> fixture.getWiredImplementation(null));
    }

    @Test
    @DisplayName("a failing (null) lookup does not corrupt subsequent lookups")
    void failuresAreIsolatedPerInvocation() {
        assertAll(() -> assertThrows(NullPointerException.class, () -> fixture.getWiredImplementation(null)), () -> assertThat(fixture.getWiredImplementation(SD_PREFIX + "string")).contains(ClassName.get(StringType.class)), () -> assertThrows(NullPointerException.class, () -> fixture.getWiredImplementation(null)), () -> assertThat(fixture.getWiredImplementation(SD_PREFIX + "does-not-exist")).isEmpty());
    }
}