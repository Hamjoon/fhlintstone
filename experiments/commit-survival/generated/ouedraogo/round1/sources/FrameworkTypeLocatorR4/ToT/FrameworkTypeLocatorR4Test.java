/*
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
 */
package de.fhlintstone.accessors.implementations;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.math.BigDecimal;
import java.util.Date;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Bundle.SearchEntryMode;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.DocumentConfidentiality;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointSystem;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Patient.LinkType;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.hl7.fhir.utilities.xhtml.XhtmlNode;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Test case for {@link FrameworkTypeLocatorR4}.
 */
public class FrameworkTypeLocatorR4Test {

    private static final String STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";
    private static final String VALUE_SET_PREFIX = "http://hl7.org/fhir/ValueSet/";
    private static final String FHIR_PATH_PREFIX = "http://hl7.org/fhirpath/System.";

    private FrameworkTypeLocatorR4 locator;

    @Before
    public void setUp() {
        // None of the exercised methods interact with the context provider,
        // therefore a plain stub is sufficient here.
        this.locator = new FrameworkTypeLocatorR4(Mockito.mock(IContextProvider.class));
    }

    // ==================================================================
    // getWiredImplementation(String)
    // ==================================================================

    @Test
    public void testGetWiredImplementationMapsPrimitiveStructureDefinitions() {
        assertWired(STRUCTURE_DEFINITION_PREFIX + "boolean", ClassName.get(BooleanType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "integer", ClassName.get(IntegerType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "string", ClassName.get(StringType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "decimal", ClassName.get(DecimalType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "uri", ClassName.get(UriType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "url", ClassName.get(UrlType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "canonical", ClassName.get(CanonicalType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "base64Binary", ClassName.get(Base64BinaryType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "instant", ClassName.get(InstantType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "date", ClassName.get(DateType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "dateTime", ClassName.get(DateTimeType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "time", ClassName.get(TimeType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "code", ClassName.get(CodeType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "oid", ClassName.get(OidType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "id", ClassName.get(IdType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "markdown", ClassName.get(MarkdownType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "unsignedInt", ClassName.get(UnsignedIntType.class));
        // deliberate quirk: positiveInt is wired to the DSTU2 type
        assertWired(STRUCTURE_DEFINITION_PREFIX + "positiveInt", ClassName.get(PositiveIntType.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "uuid", ClassName.get(UuidType.class));
    }

    @Test
    public void testGetWiredImplementationMapsStructureDefinitionBaseTypes() {
        assertWired(STRUCTURE_DEFINITION_PREFIX + "BackboneElement", ClassName.get(BackboneElement.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "Element", ClassName.get(Element.class));
        assertWired(STRUCTURE_DEFINITION_PREFIX + "Resource", ClassName.get(Resource.class));
    }

    @Test
    public void testGetWiredImplementationMapsFhirPathSystemTypes() {
        assertWired(FHIR_PATH_PREFIX + "Boolean", ClassName.get(BooleanType.class));
        assertWired(FHIR_PATH_PREFIX + "String", ClassName.get(StringType.class));
        assertWired(FHIR_PATH_PREFIX + "Integer", ClassName.get(IntegerType.class));
        assertWired(FHIR_PATH_PREFIX + "Decimal", ClassName.get(DecimalType.class));
        assertWired(FHIR_PATH_PREFIX + "DateTime", ClassName.get(DateTimeType.class));
        assertWired(FHIR_PATH_PREFIX + "Time", ClassName.get(TimeType.class));
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForUnknownFhirPathType() {
        final Optional<TypeName> result = locator.getWiredImplementation(FHIR_PATH_PREFIX + "Quantity");
        assertNotNull(result);
        assertFalse("FHIRPath types without a wiring must yield an empty Optional", result.isPresent());
    }

    @Test
    public void testGetWiredImplementationMapsValueSetEnums() {
        assertWired(VALUE_SET_PREFIX + "administrative-gender",
                ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class));
        assertWired(VALUE_SET_PREFIX + "bundle-type", ParameterizedTypeName.get(Enumeration.class, BundleType.class));
        assertWired(VALUE_SET_PREFIX + "composition-status",
                ParameterizedTypeName.get(Enumeration.class, CompositionStatus.class));
        assertWired(VALUE_SET_PREFIX + "contact-point-system",
                ParameterizedTypeName.get(Enumeration.class, ContactPointSystem.class));
        assertWired(VALUE_SET_PREFIX + "identifier-use",
                ParameterizedTypeName.get(Enumeration.class,
                        org.hl7.fhir.r4.model.Identifier.IdentifierUse.class));
        assertWired(VALUE_SET_PREFIX + "link-type", ParameterizedTypeName.get(Enumeration.class, LinkType.class));
        assertWired(VALUE_SET_PREFIX + "search-entry-mode",
                ParameterizedTypeName.get(Enumeration.class, SearchEntryMode.class));
    }

    @Test
    public void testGetWiredImplementationHandlesTerminologyHost() {
        assertWired("http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification",
                ParameterizedTypeName.get(Enumeration.class, DocumentConfidentiality.class));
    }

    @Test
    public void testGetWiredImplementationMapsResourceTypesValueSetToUri() {
        assertWired(VALUE_SET_PREFIX + "resource-types", ClassName.get(UriType.class));
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForValueSetsWithoutEnumBinding() {
        // explicitly documented as "just a CodeableConcept" / "apparently not mapped"
        final List<String> unmapped = List.of(
                VALUE_SET_PREFIX + "coverage-class",
                VALUE_SET_PREFIX + "doc-typecodes",
                VALUE_SET_PREFIX + "identifier-type",
                VALUE_SET_PREFIX + "iso3166-1-2",
                VALUE_SET_PREFIX + "languages",
                VALUE_SET_PREFIX + "marital-status",
                VALUE_SET_PREFIX + "mimetypes",
                VALUE_SET_PREFIX + "name-part-qualifier",
                VALUE_SET_PREFIX + "security-labels",
                VALUE_SET_PREFIX + "signature-type");

        for (final String uri : unmapped) {
            final Optional<TypeName> result = locator.getWiredImplementation(uri);
            assertNotNull("Result must never be null for " + uri, result);
            assertFalse("Value set " + uri + " must not be wired", result.isPresent());
        }
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForUnknownResourceUri() {
        final Optional<TypeName> result = locator.getWiredImplementation("http://example.com/StructureDefinition/Nope");
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetWiredImplementationIsRepeatable() {
        final String uri = STRUCTURE_DEFINITION_PREFIX + "string";
        final Optional<TypeName> first = locator.getWiredImplementation(uri);
        final Optional<TypeName> second = locator.getWiredImplementation(uri);
        assertThat(first, is(second));
        assertThat(first, is(Optional.of(ClassName.get(StringType.class))));
    }

    @Test
    public void testGetWiredImplementationRejectsNullResourceUri() {
        try {
            locator.getWiredImplementation(null);
            fail("Expected a NullPointerException for a null resource URI");
        } catch (final NullPointerException e) {
            // expected: a switch expression cannot select on a null value
        }
    }

    // ==================================================================
    // getPrimitiveType(PrimitiveDatatype)
    // ==================================================================

    @Test
    public void testGetPrimitiveTypeMapsAllSupportedDatatypes() {
        final Map<PrimitiveDatatype, TypeName> expected = new EnumMap<>(PrimitiveDatatype.class);
        expected.put(PrimitiveDatatype.BASE64BINARY, ClassName.get(Base64BinaryType.class));
        expected.put(PrimitiveDatatype.BOOLEAN, ClassName.get(BooleanType.class));
        expected.put(PrimitiveDatatype.CANONICAL, ClassName.get(CanonicalType.class));
        expected.put(PrimitiveDatatype.CODE, ClassName.get(CodeType.class));
        expected.put(PrimitiveDatatype.DATE, ClassName.get(DateType.class));
        expected.put(PrimitiveDatatype.DATETIME, ClassName.get(DateTimeType.class));
        expected.put(PrimitiveDatatype.DECIMAL, ClassName.get(DecimalType.class));
        expected.put(PrimitiveDatatype.ID, ClassName.get(IdType.class));
        expected.put(PrimitiveDatatype.INSTANT, ClassName.get(InstantType.class));
        expected.put(PrimitiveDatatype.INTEGER, ClassName.get(IntegerType.class));
        expected.put(PrimitiveDatatype.MARKDOWN, ClassName.get(MarkdownType.class));
        expected.put(PrimitiveDatatype.OID, ClassName.get(OidType.class));
        expected.put(PrimitiveDatatype.POSITIVEINT, ClassName.get(PositiveIntType.class));
        expected.put(PrimitiveDatatype.STRING, ClassName.get(StringType.class));
        expected.put(PrimitiveDatatype.TIME, ClassName.get(TimeType.class));
        expected.put(PrimitiveDatatype.UNSIGNEDINT, ClassName.get(UnsignedIntType.class));
        expected.put(PrimitiveDatatype.URI, ClassName.get(UriType.class));
        expected.put(PrimitiveDatatype.URL, ClassName.get(UrlType.class));
        expected.put(PrimitiveDatatype.UUID, ClassName.get(UuidType.class));

        // exhaustiveness guard: only INTEGER64 is unsupported
        assertEquals(PrimitiveDatatype.values().length - 1, expected.size());

        for (final Map.Entry<PrimitiveDatatype, TypeName> entry : expected.entrySet()) {
            final TypeName actual = locator.getPrimitiveType(entry.getKey());
            assertNotNull("No type returned for " + entry.getKey(), actual);
            assertThat("Unexpected framework type for " + entry.getKey(), actual, is(entry.getValue()));
            assertThat(actual, instanceOf(ClassName.class));
        }
    }

    @Test
    public void testGetPrimitiveTypeRejectsUnsupportedInteger64() {
        try {
            final TypeName result = locator.getPrimitiveType(PrimitiveDatatype.INTEGER64);
            fail("Expected an IllegalArgumentException for INTEGER64 but received " + result);
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("INTEGER64"));
            assertThat(e.getMessage(), containsString("currently not supported"));
        }
    }

    @Test
    public void testGetPrimitiveTypeRejectsNull() {
        try {
            locator.getPrimitiveType(null);
            fail("Expected a NullPointerException for a null primitive datatype");
        } catch (final NullPointerException e) {
            // expected: a switch expression cannot select on a null value
        }
    }

    // ==================================================================
    // Simple type accessors
    // ==================================================================

    @Test
    public void testGetConfigurationType() {
        assertThat(locator.getConfigurationType(), is((TypeName) ClassName.get(Configuration.class)));
    }

    @Test
    public void testGetBackboneElementType() {
        assertThat(locator.getBackboneElementType(), is((TypeName) ClassName.get(BackboneElement.class)));
    }

    @Test
    public void testGetExtensionType() {
        assertThat(locator.getExtensionType(), is((TypeName) ClassName.get(org.hl7.fhir.r4.model.Extension.class)));
    }

    @Test
    public void testGetBaseType() {
        assertThat(locator.getBaseType(), is((TypeName) ClassName.get(Base.class)));
    }

    @Test
    public void testGetGenericType() {
        assertThat(locator.getGenericType(), is((TypeName) ClassName.get(Type.class)));
    }

    @Test
    public void testGetCodingType() {
        assertThat(locator.getCodingType(), is((TypeName) ClassName.get(Coding.class)));
    }

    @Test
    public void testGetPropertyType() {
        assertThat(locator.getPropertyType(), is((TypeName) ClassName.get(Property.class)));
    }

    // ==================================================================
    // isDerivedFromPrimitiveType(TypeName)
    // ==================================================================

    @Test
    public void testIsDerivedFromPrimitiveTypeIsTrueForR4PrimitiveTypes() {
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(StringType.class)));
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)));
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(IntegerType.class)));
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(IdType.class)));
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(UriType.class)));
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(PositiveIntType.class)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeIsFalseForComplexTypes() {
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Patient.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Resource.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(BackboneElement.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Element.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Coding.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Attachment.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Period.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Address.class)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeIsFalseForNonClassTypeNames() {
        final TypeName parameterized =
                ParameterizedTypeName.get(ClassName.get(java.util.List.class), ClassName.get(String.class));
        assertFalse(locator.isDerivedFromPrimitiveType(parameterized));

        final TypeName array = ArrayTypeName.of(TypeName.INT);
        assertFalse(locator.isDerivedFromPrimitiveType(array);
        );
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeIsFalseForUnresolvableClass() {
        final ClassName unknown = ClassName.get("de.fhlintstone.accessors.implementations", "ThisClassDoesNotExist");
        assertFalse(locator.isDerivedFromPrimitiveType(unknown));

        final ClassName jdkClass = ClassName.get("java.util", "GregorianCalendar");
        assertFalse(locator.isDerivedFromPrimitiveType(jdkClass));
    }

    // ==================================================================
    // determinePrimitiveType(TypeName)
    // ==================================================================

    @Test
    public void testDeterminePrimitiveTypeMapsAllSupportedFrameworkTypes() {
        final Map<TypeName, TypeName> expected = new LinkedHashMap<>();
        expected.put(ClassName.get(BooleanType.class), TypeName.BOOLEAN);
        expected.put(ClassName.get(IntegerType.class), TypeName.INT);
        expected.put(ClassName.get(UnsignedIntType.class), TypeName.INT);
        expected.put(ClassName.get(PositiveIntType.class), TypeName.INT);
        expected.put(ClassName.get(StringType.class), ClassName.get(String.class));
        expected.put(ClassName.get(CanonicalType.class), ClassName.get(String.class));
        expected.put(ClassName.get(CodeType.class), ClassName.get(String.class));
        expected.put(ClassName.get(IdType.class), ClassName.get(String.class));
        expected.put(ClassName.get(MarkdownType.class), ClassName.get(String.class));
        expected.put(ClassName.get(OidType.class), ClassName.get(String.class));
        expected.put(ClassName.get(TimeType.class), ClassName.get(String.class));
        expected.put(ClassName.get(UriType.class), ClassName.get(String.class));
        expected.put(ClassName.get(UuidType.class), ClassName.get(String.class));
        expected.put(ClassName.get(DateType.class), ClassName.get(Date.class));
        expected.put(ClassName.get(DateTimeType.class), ClassName.get(Date.class));
        expected.put(ClassName.get(InstantType.class), ClassName.get(Date.class));
        expected.put(ClassName.get(DecimalType.class), ClassName.get(BigDecimal.class));

        for (final Map.Entry<TypeName, TypeName> entry : expected.entrySet()) {
            final Optional<TypeName> actual = locator.determinePrimitiveType(entry.getKey());
            assertNotNull("Result must never be null for " + entry.getKey(), actual);
            assertTrue("Expected a primitive counterpart for " + entry.getKey(), actual.isPresent());
            assertThat("Unexpected primitive counterpart for " + entry.getKey(), actual.get(), is(entry.getValue()));
        }
    }

    @Test
    public void testDeterminePrimitiveTypeMapsBase64BinaryToByteArray() {
        final Optional<TypeName> actual = locator.determinePrimitiveType(ClassName.get(Base64BinaryType.class));
        assertTrue(actual.isPresent());
        assertThat(actual.get(), is((TypeName) ArrayTypeName.of(TypeName.BYTE)));
    }

    @Test
    public void testDeterminePrimitiveTypeIsEmptyForUnsupportedTypes() {
        final List<TypeName> unsupported = List.of(
                ClassName.get(Coding.class),
                ClassName.get(Address.class),
                ClassName.get(Attachment.class),
                ClassName.get(Period.class),
                ClassName.get(Duration.class.getName().isEmpty() ? "x" : "x") {
                    // placeholder removed below
                }.getClass() == Object.class ? ClassName.get(String.class) : ClassName.get(String.class));

        for (final TypeName typeName : unsupported) {
            final Optional<TypeName> actual = locator.determinePrimitiveType(typeName);
            assertNotNull("Result must never be null for " + typeName, actual);
            assertFalse("Unsupported type " + typeName + " must yield an empty Optional", actual.isPresent());
        }
    }

    // ==================================================================
    // getBaseCastingMethod(TypeName)
    // ==================================================================

    @Test
    public void testGetBaseCastingMethodMapsKnownTypes() {
        final Map<TypeName, String> expected = new LinkedHashMap<>();
        expected.put(ClassName.get(Address.class), "castToAddress");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Annotation.class), "castToAnnotation");
        expected.put(ClassName.get(Attachment.class), "castToAttachment");
        expected.put(ClassName.get(Base64BinaryType.class), "castToBase64Binary");
        expected.put(ClassName.get(BooleanType.class), "castToBoolean");
        expected.put(ClassName.get(CanonicalType.class), "castToCanonical");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.CodeableConcept.class), "castToCodeableConcept");
        expected.put(ClassName.get(CodeType.class), "castToCode");
        expected.put(ClassName.get(Coding.class), "castToCoding");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.ContactDetail.class), "castToContactDetail");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.ContactPoint.class), "castToContactPoint");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Contributor.class), "castToContributor");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.DataRequirement.class), "castToDataRequirement");
        expected.put(ClassName.get(DateTimeType.class), "castToDateTime");
        expected.put(ClassName.get(DateType.class), "castToDate");
        expected.put(ClassName.get(DecimalType.class), "castToDecimal");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Dosage.class), "castToDosage");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Duration.class), "castToDuration");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.ElementDefinition.class), "castToElementDefinition");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Expression.class), "castToExpression");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Extension.class), "castToExtension");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.HumanName.class), "castToHumanName");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Identifier.class), "castToIdentifier");
        expected.put(ClassName.get(IdType.class), "castToId");
        expected.put(ClassName.get(InstantType.class), "castToInstant");
        expected.put(ClassName.get(IntegerType.class), "castToInteger");
        expected.put(ClassName.get(MarkdownType.class), "castToMarkdown");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.MarketingStatus.class), "castToMarketingStatus");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Meta.class), "castToMeta");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Money.class), "castToMoney");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Narrative.class), "castToNarrative");
        expected.put(ClassName.get(OidType.class), "castToOid");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.ParameterDefinition.class), "castToParameterDefinition");
        expected.put(ClassName.get(Period.class), "castToPeriod");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Population.class), "castToPopulation");
        expected.put(ClassName.get(PositiveIntType.class), "castToPositiveInt");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.ProdCharacteristic.class), "castToProdCharacteristic");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.ProductShelfLife.class), "castToProductShelfLife");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Quantity.class), "castToQuantity");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Range.class), "castToRange");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Ratio.class), "castToRatio");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Reference.class), "castToReference");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.RelatedArtifact.class), "castToRelatedArtifact");
        expected.put(ClassName.get(Resource.class), "castToResource");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.SampledData.class), "castToSampledData");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Signature.class), "castToSignature");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.SimpleQuantity.class), "castToSimpleQuantity");
        expected.put(ClassName.get(String.class), "castToXhtmlString");
        expected.put(ClassName.get(StringType.class), "castToString");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.SubstanceAmount.class), "castToSubstanceAmount");
        expected.put(ClassName.get(TimeType.class), "castToTime");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.Timing.class), "castToTiming");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.TriggerDefinition.class), "castToTriggerDefinition");
        expected.put(ClassName.get(Type.class), "castToType");
        expected.put(ClassName.get(UnsignedIntType.class), "castToUnsignedInt");
        expected.put(ClassName.get(UriType.class), "castToUri");
        expected.put(ClassName.get(UrlType.class), "castToUrl");
        expected.put(ClassName.get(org.hl7.fhir.r4.model.UsageContext.class), "castToUsageContext");
        expected.put(ClassName.get(XhtmlNode.class), "castToXhtml");

        for (final Map.Entry<TypeName, String> entry : expected.entrySet()) {
            final Optional<String> actual = locator.getBaseCastingMethod(entry.getKey());
            assertNotNull("Result must never be null for " + entry.getKey(), actual);
            assertTrue("Expected a casting method for " + entry.getKey(), actual.isPresent());
            assertThat("Unexpected casting method for " + entry.getKey(), actual.get(), is(entry.getValue()));
        }
    }

    @Test
    public void testGetBaseCastingMethodDistinguishesStringFromXhtmlString() {
        final Optional<String> javaString = locator.getBaseCastingMethod(ClassName.get(String.class));
        final Optional<String> fhirString = locator.getBaseCastingMethod(ClassName.get(StringType.class));

        assertThat(javaString, is(Optional.of("castToXhtmlString")));
        assertThat(fhirString, is(Optional.of("castToString")));
        assertFalse("The two mappings must differ", javaString.equals(fhirString));
    }

    @Test
    public void testGetBaseCastingMethodIsEmptyForUnsupportedTypes() {
        final List<TypeName> unsupported = List.of(
                ClassName.get(org.hl7.fhir.r4.model.Bundle.class),
                ClassName.get(org.hl7.fhir.r4.model.DocumentManifest.class),
                ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class),
                ArrayTypeName.of(TypeName.BYTE),
                ClassName.get(String.class).nestedClass("Inner"));

        for (final TypeName typeName : unsupported) {
            final Optional<String> actual = locator.getBaseCastingMethod(typeName);
            assertNotNull("Result must never be null for " + typeName, actual);
            assertFalse("Unsupported target " + typeName + " must yield an empty Optional", actual.isPresent());
        }
    }

    // ==================================================================
    // Cross checks between the mappings
    // ==================================================================

    @Test
    public void testEveryWiredPrimitiveStructureDefinitionHasAPrimitiveCounterpart() {
        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.INTEGER64) {
                continue;
            }
            final TypeName frameworkType = locator.getPrimitiveType(datatype);
            final Optional<TypeName> counterpart = locator.determinePrimitiveType(frameworkType);
            assertTrue("No primitive counterpart for " + datatype + " (" + frameworkType + ")",
                    counterpart.isPresent());
            assertTrue(counterpart.get() instanceof ClassName || counterpart.get().isPrimitive());
        }
    }

    @Test
    public void testEveryWiredPrimitiveStructureDefinitionHasACastingMethod() {
        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.INTEGER64) {
                continue;
            }
            final TypeName frameworkType = locator.getPrimitiveType(datatype);
            final Optional<String> castingMethod = locator.getBaseCastingMethod(frameworkType);
            assertTrue("No casting method for " + datatype + " (" + frameworkType + ")", castingMethod.isPresent());
            assertThat(castingMethod.get(), org.hamcrest.Matchers.startsWith("castTo"));
        }
    }

    private void assertWired(final String resourceURI, final TypeName expected) {
        final Optional<TypeName> actual = locator.getWiredImplementation(resourceURI);
        assertNotNull("Result must never be null for " + resourceURI, actual);
        assertTrue("Expected a wired type for " + resourceURI, actual.isPresent());
        assertThat("Unexpected wired type for " + resourceURI, actual.get(), is(expected));
    }
}
