/*
 * Tests for FrameworkTypeLocatorR4
 */
package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.Bundle.SearchEntryMode;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.DocumentConfidentiality;
import org.hl7.fhir.r4.model.Composition.DocumentRelationshipType;
import org.hl7.fhir.r4.model.Composition.SectionMode;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointSystem;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointUse;
import org.hl7.fhir.r4.model.Coverage.CoverageStatus;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName.NameUse;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Identifier.IdentifierUse;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.Patient.LinkType;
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
import org.hl7.fhir.r4.model.codesystems.CompositionAttestationMode;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;

/**
 * Test class covering all methods of {@link FrameworkTypeLocatorR4}.
 */
public class FrameworkTypeLocatorR4Test {

    private static final String STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";
    private static final String VALUE_SET_PREFIX = "http://hl7.org/fhir/ValueSet/";

    private final FrameworkTypeLocatorR4 testObject =
            new FrameworkTypeLocatorR4(Mockito.mock(IContextProvider.class));

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Reads one of the privately held {@code TypeName} constants of the class under test. Those constants are
     * compared with {@code ==} inside the implementation, therefore the very same instances are required here.
     */
    private static TypeName frameworkTypeConstant(final String fieldName) {
        try {
            final Field field = FrameworkTypeLocatorR4.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return (TypeName) field.get(null);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new AssertionError("Unable to read type constant '" + fieldName + "'", e);
        }
    }

    private static Map<PrimitiveDatatype, TypeName> expectedPrimitiveTypes() {
        final Map<PrimitiveDatatype, TypeName> expected = new LinkedHashMap<>();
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
        return expected;
    }

    private static Map<TypeName, Optional<TypeName>> expectedDeterminablePrimitiveTypes() {
        final Map<TypeName, Optional<TypeName>> expected = new LinkedHashMap<>();
        expected.put(frameworkTypeConstant("BASE64_BINARY_TYPE"), Optional.of(ArrayTypeName.of(TypeName.BYTE)));
        expected.put(frameworkTypeConstant("BOOLEAN_TYPE"), Optional.of(TypeName.BOOLEAN));
        expected.put(frameworkTypeConstant("CANONICAL_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("CODE_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("DATE_TIME_TYPE"), Optional.of(ClassName.get(Date.class)));
        expected.put(frameworkTypeConstant("DATE_TYPE"), Optional.of(ClassName.get(Date.class)));
        expected.put(frameworkTypeConstant("DECIMAL_TYPE"), Optional.of(ClassName.get(BigDecimal.class)));
        expected.put(frameworkTypeConstant("ID_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("INSTANT_TYPE"), Optional.of(ClassName.get(Date.class)));
        expected.put(frameworkTypeConstant("INTEGER_TYPE"), Optional.of(TypeName.INT));
        expected.put(frameworkTypeConstant("MARKDOWN_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("OID_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("POSITIVE_INT_TYPE"), Optional.of(TypeName.INT));
        expected.put(frameworkTypeConstant("STRING_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("TIME_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("UNSIGNED_INT_TYPE"), Optional.of(TypeName.INT));
        expected.put(frameworkTypeConstant("URI_TYPE"), Optional.of(ClassName.get(String.class)));
        expected.put(frameworkTypeConstant("UUID_TYPE"), Optional.of(ClassName.get(String.class)));
        return expected;
    }

    private static Map<TypeName, String> expectedCastingMethods() {
        final Map<TypeName, String> expected = new LinkedHashMap<>();
        expected.put(frameworkTypeConstant("ADDRESS"), "castToAddress");
        expected.put(frameworkTypeConstant("ANNOTATION"), "castToAnnotation");
        expected.put(frameworkTypeConstant("ATTACHMENT"), "castToAttachment");
        expected.put(frameworkTypeConstant("BASE64_BINARY_TYPE"), "castToBase64Binary");
        expected.put(frameworkTypeConstant("BOOLEAN_TYPE"), "castToBoolean");
        expected.put(frameworkTypeConstant("CANONICAL_TYPE"), "castToCanonical");
        expected.put(frameworkTypeConstant("CODEABLE_CONCEPT"), "castToCodeableConcept");
        expected.put(frameworkTypeConstant("CODE_TYPE"), "castToCode");
        expected.put(frameworkTypeConstant("CODING"), "castToCoding");
        expected.put(frameworkTypeConstant("CONTACT_DETAIL"), "castToContactDetail");
        expected.put(frameworkTypeConstant("CONTACT_POINT"), "castToContactPoint");
        expected.put(frameworkTypeConstant("CONTRIBUTOR"), "castToContributor");
        expected.put(frameworkTypeConstant("DATA_REQUIREMENT"), "castToDataRequirement");
        expected.put(frameworkTypeConstant("DATE_TIME_TYPE"), "castToDateTime");
        expected.put(frameworkTypeConstant("DATE_TYPE"), "castToDate");
        expected.put(frameworkTypeConstant("DECIMAL_TYPE"), "castToDecimal");
        expected.put(frameworkTypeConstant("DOSAGE"), "castToDosage");
        expected.put(frameworkTypeConstant("DURATION"), "castToDuration");
        expected.put(frameworkTypeConstant("ELEMENT_DEFINITION"), "castToElementDefinition");
        expected.put(frameworkTypeConstant("EXPRESSION"), "castToExpression");
        expected.put(frameworkTypeConstant("EXTENSION"), "castToExtension");
        expected.put(frameworkTypeConstant("HUMAN_NAME"), "castToHumanName");
        expected.put(frameworkTypeConstant("IDENTIFIER"), "castToIdentifier");
        expected.put(frameworkTypeConstant("ID_TYPE"), "castToId");
        expected.put(frameworkTypeConstant("INSTANT_TYPE"), "castToInstant");
        expected.put(frameworkTypeConstant("INTEGER_TYPE"), "castToInteger");
        expected.put(frameworkTypeConstant("MARKDOWN_TYPE"), "castToMarkdown");
        expected.put(frameworkTypeConstant("MARKETING_STATUS"), "castToMarketingStatus");
        expected.put(frameworkTypeConstant("META"), "castToMeta");
        expected.put(frameworkTypeConstant("MONEY"), "castToMoney");
        expected.put(frameworkTypeConstant("NARRATIVE"), "castToNarrative");
        expected.put(frameworkTypeConstant("OID_TYPE"), "castToOid");
        expected.put(frameworkTypeConstant("PARAMETER_DEFINITION"), "castToParameterDefinition");
        expected.put(frameworkTypeConstant("PERIOD"), "castToPeriod");
        expected.put(frameworkTypeConstant("POPULATION"), "castToPopulation");
        expected.put(frameworkTypeConstant("POSITIVE_INT_TYPE"), "castToPositiveInt");
        expected.put(frameworkTypeConstant("PROD_CHARACTERISTIC"), "castToProdCharacteristic");
        expected.put(frameworkTypeConstant("PRODUCT_SHELF_LIFE"), "castToProductShelfLife");
        expected.put(frameworkTypeConstant("QUANTITY"), "castToQuantity");
        expected.put(frameworkTypeConstant("RANGE"), "castToRange");
        expected.put(frameworkTypeConstant("RATIO"), "castToRatio");
        expected.put(frameworkTypeConstant("REFERENCE"), "castToReference");
        expected.put(frameworkTypeConstant("RELATED_ARTIFACT"), "castToRelatedArtifact");
        expected.put(frameworkTypeConstant("RESOURCE"), "castToResource");
        expected.put(frameworkTypeConstant("SAMPLED_DATA"), "castToSampledData");
        expected.put(frameworkTypeConstant("SIGNATURE"), "castToSignature");
        expected.put(frameworkTypeConstant("SIMPLE_QUANTITY"), "castToSimpleQuantity");
        expected.put(frameworkTypeConstant("STRING"), "castToXhtmlString");
        expected.put(frameworkTypeConstant("STRING_TYPE"), "castToString");
        expected.put(frameworkTypeConstant("SUBSTANCE_AMOUNT"), "castToSubstanceAmount");
        expected.put(frameworkTypeConstant("TIME_TYPE"), "castToTime");
        expected.put(frameworkTypeConstant("TIMING"), "castToTiming");
        expected.put(frameworkTypeConstant("TRIGGER_DEFINITION"), "castToTriggerDefinition");
        expected.put(frameworkTypeConstant("TYPE"), "castToType");
        expected.put(frameworkTypeConstant("UNSIGNED_INT_TYPE"), "castToUnsignedInt");
        expected.put(frameworkTypeConstant("URI_TYPE"), "castToUri");
        expected.put(frameworkTypeConstant("URL_TYPE"), "castToUrl");
        expected.put(frameworkTypeConstant("USAGE_CONTEXT"), "castToUsageContext");
        expected.put(frameworkTypeConstant("XHTML_NODE"), "castToXhtml");
        return expected;
    }

    private void assertWiredImplementation(final String resourceURI, final TypeName expectedType) {
        final Optional<TypeName> actual = testObject.getWiredImplementation(resourceURI);
        assertTrue("No wired implementation returned for '" + resourceURI + "'", actual.isPresent());
        assertThat("Unexpected type for '" + resourceURI + "'", actual.get(), Matchers.equalTo(expectedType));
    }

    // ------------------------------------------------------------------
    // constructor / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testCreatedInstanceIsAFrameworkTypeLocator() {
        assertTrue("Expected an instance of FrameworkTypeLocatorR4",
                testObject instanceof FrameworkTypeLocatorR4);
        assertTrue("Expected an instance of FrameworkTypeLocatorBase",
                testObject instanceof FrameworkTypeLocatorBase);
        assertTrue("Expected an instance of IFrameworkTypeLocator",
                testObject instanceof IFrameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // getWiredImplementation
    // ------------------------------------------------------------------

    @Test
    public void testGetWiredImplementationForPrimitiveStructureDefinitions() {
        final Map<String, TypeName> expected = new LinkedHashMap<>();
        expected.put(STRUCTURE_DEFINITION_PREFIX + "boolean", ClassName.get(BooleanType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "integer", ClassName.get(IntegerType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "string", ClassName.get(StringType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "decimal", ClassName.get(DecimalType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "uri", ClassName.get(UriType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "url", ClassName.get(UrlType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "canonical", ClassName.get(CanonicalType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "base64Binary", ClassName.get(Base64BinaryType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "instant", ClassName.get(InstantType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "date", ClassName.get(DateType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "dateTime", ClassName.get(DateTimeType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "time", ClassName.get(TimeType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "code", ClassName.get(CodeType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "oid", ClassName.get(OidType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "id", ClassName.get(IdType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "markdown", ClassName.get(MarkdownType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "unsignedInt", ClassName.get(UnsignedIntType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "positiveInt", ClassName.get(PositiveIntType.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "uuid", ClassName.get(UuidType.class));

        for (final Map.Entry<String, TypeName> entry : expected.entrySet()) {
            assertWiredImplementation(entry.getKey(), entry.getValue());
        }
    }

    @Test
    public void testGetWiredImplementationForFhirPathTypes() {
        assertWiredImplementation("http://hl7.org/fhirpath/System.Boolean", ClassName.get(BooleanType.class));
        assertWiredImplementation("http://hl7.org/fhirpath/System.String", ClassName.get(StringType.class));
        assertWiredImplementation("http://hl7.org/fhirpath/System.Integer", ClassName.get(IntegerType.class));
        assertWiredImplementation("http://hl7.org/fhirpath/System.Decimal", ClassName.get(DecimalType.class));
        assertWiredImplementation("http://hl7.org/fhirpath/System.DateTime", ClassName.get(DateTimeType.class));
        assertWiredImplementation("http://hl7.org/fhirpath/System.Time", ClassName.get(TimeType.class));
    }

    @Test
    public void testGetWiredImplementationForCommonStructureDefinitions() {
        assertWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "BackboneElement",
                ClassName.get(BackboneElement.class));
        assertWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "Element", ClassName.get(Element.class));
        assertWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "Resource", ClassName.get(Resource.class));
    }

    @Test
    public void testGetWiredImplementationForValueSets() {
        assertWiredImplementation(VALUE_SET_PREFIX + "administrative-gender",
                ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "bundle-type",
                ParameterizedTypeName.get(Enumeration.class, BundleType.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "composition-attestation-mode",
                ParameterizedTypeName.get(Enumeration.class, CompositionAttestationMode.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "composition-status",
                ParameterizedTypeName.get(Enumeration.class, CompositionStatus.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "contact-point-system",
                ParameterizedTypeName.get(Enumeration.class, ContactPointSystem.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "contact-point-use",
                ParameterizedTypeName.get(Enumeration.class, ContactPointUse.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "document-relationship-type",
                ParameterizedTypeName.get(Enumeration.class, DocumentRelationshipType.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "fm-status",
                ParameterizedTypeName.get(Enumeration.class, CoverageStatus.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "http-verb",
                ParameterizedTypeName.get(Enumeration.class, HTTPVerb.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "identifier-use",
                ParameterizedTypeName.get(Enumeration.class, IdentifierUse.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "link-type",
                ParameterizedTypeName.get(Enumeration.class, LinkType.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "list-mode",
                ParameterizedTypeName.get(Enumeration.class, SectionMode.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "name-use",
                ParameterizedTypeName.get(Enumeration.class, NameUse.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "resource-types", ClassName.get(UriType.class));
        assertWiredImplementation(VALUE_SET_PREFIX + "search-entry-mode",
                ParameterizedTypeName.get(Enumeration.class, SearchEntryMode.class));
        assertWiredImplementation("http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification",
                ParameterizedTypeName.get(Enumeration.class, DocumentConfidentiality.class));
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForUnknownReferences() {
        final String[] unknownReferences = {
            STRUCTURE_DEFINITION_PREFIX + "Patient",
            STRUCTURE_DEFINITION_PREFIX + "SomeCustomDatatype",
            VALUE_SET_PREFIX + "some-value-set",
            "http://example.com/not/fhir/at/all",
            "boolean",
            "",
            "   ",
        };
        for (final String unknownReference : unknownReferences) {
            final Optional<TypeName> actual = testObject.getWiredImplementation(unknownReference);
            assertFalse("Expected empty result for '" + unknownReference + "'", actual.isPresent());
            assertEquals(Optional.empty(), actual);
        }
    }

    // ------------------------------------------------------------------
    // getPrimitiveType
    // ------------------------------------------------------------------

    @Test
    public void testGetPrimitiveTypeForAllSupportedDatatypes() {
        final Map<PrimitiveDatatype, TypeName> expected = expectedPrimitiveTypes();
        for (final Map.Entry<PrimitiveDatatype, TypeName> entry : expected.entrySet()) {
            final TypeName actual = testObject.getPrimitiveType(entry.getKey());
            assertThat("Unexpected primitive type for " + entry.getKey(),
                    actual, Matchers.equalTo(entry.getValue()));
        }
    }

    @Test
    public void testGetPrimitiveTypeIsCoveredForEveryDatatypeExceptInteger64() {
        final Map<PrimitiveDatatype, TypeName> expected = expectedPrimitiveTypes();
        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.INTEGER64) {
                continue;
            }
            assertTrue("No expectation defined for " + datatype, expected.containsKey(datatype));
        }
        assertEquals(PrimitiveDatatype.values().length - 1, expected.size());
    }

    @Test
    public void testGetPrimitiveTypeThrowsForInteger64() {
        try {
            testObject.getPrimitiveType(PrimitiveDatatype.INTEGER64);
            fail("Expected an IllegalArgumentException for PrimitiveDatatype.INTEGER64");
        } catch (final IllegalArgumentException e) {
            assertEquals("Type INTEGER64 is currently not supported.", e.getMessage());
        }
    }

    @Test
    public void testGetPrimitiveTypeMatchesWiredImplementation() {
        assertEquals(ClassName.get(BooleanType.class),
                testObject.getPrimitiveType(PrimitiveDatatype.BOOLEAN));
        assertEquals(testObject.getWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "boolean"),
                Optional.of(testObject.getPrimitiveType(PrimitiveDatatype.BOOLEAN)));
        assertEquals(testObject.getWiredImplementation("http://hl7.org/fhirpath/System.String"),
                Optional.of(testObject.getPrimitiveType(PrimitiveDatatype.STRING)));
    }

    // ------------------------------------------------------------------
    // simple type accessors
    // ------------------------------------------------------------------

    @Test
    public void testGetConfigurationType() {
        assertEquals(ClassName.get(Configuration.class), testObject.getConfigurationType());
    }

    @Test
    public void testGetBackboneElementType() {
        assertEquals(ClassName.get(BackboneElement.class), testObject.getBackboneElementType());
        assertEquals(testObject.getWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "BackboneElement"),
                Optional.of(testObject.getBackboneElementType()));
    }

    @Test
    public void testGetExtensionType() {
        assertEquals(ClassName.get(Extension.class), testObject.getExtensionType());
    }

    @Test
    public void testGetBaseType() {
        assertEquals(ClassName.get(Base.class), testObject.getBaseType());
    }

    @Test
    public void testGetGenericType() {
        assertEquals(ClassName.get(Type.class), testObject.getGenericType());
    }

    @Test
    public void testGetCodingType() {
        assertEquals(ClassName.get(Coding.class), testObject.getCodingType());
    }

    @Test
    public void testGetPropertyType() {
        assertEquals(ClassName.get(Property.class), testObject.getPropertyType());
    }

    // ------------------------------------------------------------------
    // isDerivedFromPrimitiveType
    // ------------------------------------------------------------------

    @Test
    public void testIsDerivedFromPrimitiveTypeForPrimitiveTypes() {
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(StringType.class)));
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)));
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(IntegerType.class)));
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(DecimalType.class)));
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(UriType.class)));
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(Base64BinaryType.class)));
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(PositiveIntType.class)));
        assertTrue(testObject.isDerivedFromPrimitiveType(ClassName.get(PrimitiveType.class)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeForNonPrimitiveClasses() {
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(Address.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(Element.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(BackboneElement.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(Coding.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(Resource.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(String.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(BigDecimal.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(Date.class)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeForNonClassNames() {
        assertFalse(testObject.isDerivedFromPrimitiveType(ArrayTypeName.of(TypeName.BYTE)));
        assertFalse(testObject.isDerivedFromPrimitiveType(
                ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(TypeName.BOOLEAN));
        assertFalse(testObject.isDerivedFromPrimitiveType(TypeName.INT));
    }

    // ------------------------------------------------------------------
    // determinePrimitiveType
    // ------------------------------------------------------------------

    @Test
    public void testDeterminePrimitiveTypeForAllSupportedTypes() {
        final Map<TypeName, Optional<TypeName>> expected = expectedDeterminablePrimitiveTypes();
        for (final Map.Entry<TypeName, Optional<TypeName>> entry : expected.entrySet()) {
            final Optional<TypeName> actual = testObject.determinePrimitiveType(entry.getKey());
            assertThat("Unexpected primitive determination for " + entry.getKey(),
                    actual, Matchers.equalTo(entry.getValue()));
        }
    }

    @Test
    public void testDeterminePrimitiveTypeSpecialCases() {
        assertEquals(Optional.of(ArrayTypeName.of(TypeName.BYTE)),
                testObject.determinePrimitiveType(frameworkTypeConstant("BASE64_BINARY_TYPE")));
        assertEquals(Optional.of(TypeName.BOOLEAN),
                testObject.determinePrimitiveType(frameworkTypeConstant("BOOLEAN_TYPE")));
        assertEquals(Optional.of(TypeName.INT),
                testObject.determinePrimitiveType(frameworkTypeConstant("POSITIVE_INT_TYPE")));
        assertEquals(Optional.of(ClassName.get(String.class)),
                testObject.determinePrimitiveType(frameworkTypeConstant("STRING_TYPE")));
        assertEquals(Optional.of(ClassName.get(Date.class)),
                testObject.determinePrimitiveType(frameworkTypeConstant("DATE_TYPE")));
    }

    @Test
    public void testDeterminePrimitiveTypeReturnsEmptyForUnsupportedTypes() {
        // url has no dedicated java mapping in the implementation
        assertFalse(testObject.determinePrimitiveType(frameworkTypeConstant("URL_TYPE")).isPresent());
        assertEquals(Optional.empty(), testObject.determinePrimitiveType(frameworkTypeConstant("URL_TYPE")));

        assertFalse(testObject.determinePrimitiveType(ClassName.get(Address.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ClassName.get(Element.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ClassName.get(Configuration.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ArrayTypeName.of(TypeName.BYTE)).isPresent());
        assertFalse(testObject.determinePrimitiveType(
                ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class)).isPresent());
    }

    // ------------------------------------------------------------------
    // getBaseCastingMethod
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseCastingMethodForAllSupportedTypes() {
        final Map<TypeName, String> expected = expectedCastingMethods();
        for (final Map.Entry<TypeName, String> entry : expected.entrySet()) {
            final Optional<String> actual = testObject.getBaseCastingMethod(entry.getKey());
            assertTrue("No casting method returned for " + entry.getKey(), actual.isPresent());
            assertThat("Unexpected casting method for " + entry.getKey(),
                    actual, Matchers.equalTo(Optional.of(entry.getValue())));
        }
    }

    @Test
    public void testGetBaseCastingMethodSpecialCases() {
        assertEquals(Optional.of("castToXhtmlString"),
                testObject.getBaseCastingMethod(frameworkTypeConstant("STRING")));
        assertEquals(Optional.of("castToXhtml"),
                testObject.getBaseCastingMethod(frameworkTypeConstant("XHTML_NODE")));
        assertEquals(Optional.of("castToString"),
                testObject.getBaseCastingMethod(frameworkTypeConstant("STRING_TYPE")));
        assertEquals(Optional.of("castToResource"),
                testObject.getBaseCastingMethod(frameworkTypeConstant("RESOURCE")));
        assertEquals(Optional.of("castToDate"),
                testObject.getBaseCastingMethod(frameworkTypeConstant("DATE_TYPE")));
        assertEquals(Optional.of("castToDateTime"),
                testObject.getBaseCastingMethod(frameworkTypeConstant("DATE_TIME_TYPE")));
    }

    @Test
    public void testGetBaseCastingMethodReturnsEmptyForUnsupportedTypes() {
        assertEquals(Optional.empty(), testObject.getBaseCastingMethod(ClassName.get(Configuration.class)));
        assertFalse(testObject.getBaseCastingMethod(ClassName.get(Configuration.class)).isPresent());

        assertFalse(testObject.getBaseCastingMethod(ClassName.get(PrimitiveType.class)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(ArrayTypeName.of(TypeName.BYTE)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(
                ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(TypeName.STRING).isPresent());
    }
}
