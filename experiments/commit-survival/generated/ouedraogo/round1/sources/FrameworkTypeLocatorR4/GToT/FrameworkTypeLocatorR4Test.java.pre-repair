/*
 * Tests for FrameworkTypeLocatorR4.
 *
 * The class under test is package private, therefore this test lives in the very same package
 * (which additionally grants access to the protected getWiredImplementation(..) method).
 */
package de.fhlintstone.accessors.implementations;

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
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Coverage;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Reference;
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

/**
 * Unit tests for {@link FrameworkTypeLocatorR4}.
 *
 * <p>Note on instantiation: {@code FrameworkTypeLocatorBase} merely stores the supplied
 * {@code IContextProvider}; none of the methods exercised here dereference it. Mocking library
 * interfaces is deliberately avoided, so {@code null} is handed to the constructor.</p>
 *
 * <p>Note on constants: {@code determinePrimitiveType(..)} and {@code getBaseCastingMethod(..)}
 * compare {@link TypeName}s by reference ({@code ==}). Building an "equal" {@code ClassName} is
 * therefore not sufficient - the tests read the very instances held by the private static
 * constants of the class under test.</p>
 */
public class FrameworkTypeLocatorR4Test {

    private static final String SD = "http://hl7.org/fhir/StructureDefinition/";
    private static final String VS = "http://hl7.org/fhir/ValueSet/";
    private static final String FP = "http://hl7.org/fhirpath/System.";

    private static final FrameworkTypeLocatorR4 LOCATOR = new FrameworkTypeLocatorR4(null);

    // ------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------

    /** Reads one of the private static TypeName constants of the class under test. */
    private static TypeName constant(final String fieldName) {
        try {
            final Field field = FrameworkTypeLocatorR4.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return (TypeName) field.get(null);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to read constant '" + fieldName + "'", e);
        }
    }

    private static TypeName wiredType(final String resourceUri) {
        final Optional<TypeName> result = LOCATOR.getWiredImplementation(resourceUri);
        assertTrue("expected a wired type for " + resourceUri, result.isPresent());
        return result.get();
    }

    private static TypeName primitiveOf(final String constantName) {
        final Optional<TypeName> result = LOCATOR.determinePrimitiveType(constant(constantName));
        assertTrue("expected a java type for " + constantName, result.isPresent());
        return result.get();
    }

    private static String castMethod(final String constantName) {
        final Optional<String> result = LOCATOR.getBaseCastingMethod(constant(constantName));
        assertTrue("expected a casting method for " + constantName, result.isPresent());
        return result.get();
    }

    // ------------------------------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------------------------------

    @Test
    public void constructorCreatesLocatorImplementingThePublicContract() {
        assertNotNull(LOCATOR);
        assertTrue(LOCATOR instanceof FrameworkTypeLocatorBase);
        assertTrue(LOCATOR instanceof IFrameworkTypeLocator);
    }

    // ------------------------------------------------------------------------------------------
    // getPrimitiveType(PrimitiveDatatype)
    // ------------------------------------------------------------------------------------------

    @Test
    public void getPrimitiveTypeMapsEverySupportedDatatypeToItsR4Counterpart() {
        assertEquals(Base64BinaryType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.BASE64BINARY).canonicalName());
        assertEquals(BooleanType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.BOOLEAN).canonicalName());
        assertEquals(CanonicalType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.CANONICAL).canonicalName());
        assertEquals(CodeType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.CODE).canonicalName());
        assertEquals(DateType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.DATE).canonicalName());
        assertEquals(DateTimeType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.DATETIME).canonicalName());
        assertEquals(DecimalType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.DECIMAL).canonicalName());
        assertEquals(IdType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.ID).canonicalName());
        assertEquals(InstantType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.INSTANT).canonicalName());
        assertEquals(IntegerType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.INTEGER).canonicalName());
        assertEquals(MarkdownType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.MARKDOWN).canonicalName());
        assertEquals(OidType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.OID).canonicalName());
        assertEquals(StringType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.STRING).canonicalName());
        assertEquals(TimeType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.TIME).canonicalName());
        assertEquals(UnsignedIntType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.UNSIGNEDINT).canonicalName());
        assertEquals(UriType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.URI).canonicalName());
        assertEquals(UrlType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.URL).canonicalName());
        assertEquals(UuidType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.UUID).canonicalName());
    }

    @Test
    public void getPrimitiveTypeResolvesPositiveIntToTheImportedDstu2Type() {
        // FrameworkTypeLocatorR4 imports org.hl7.fhir.dstu2.model.PositiveIntType, hence both
        // getPrimitiveType(..) and the POSITIVE_INT_TYPE constant point at the DSTU2 class.
        assertEquals(PositiveIntType.class.getName(),
                LOCATOR.getPrimitiveType(PrimitiveDatatype.POSITIVEINT).canonicalName());
        assertEquals(ClassName.get(PositiveIntType.class), constant("POSITIVE_INT_TYPE"));
    }

    @Test
    public void getPrimitiveTypeRejectsInteger64() {
        try {
            LOCATOR.getPrimitiveType(PrimitiveDatatype.INTEGER64);
            fail("Expected an IllegalArgumentException for PrimitiveDatatype.INTEGER64");
        } catch (final IllegalArgumentException e) {
            assertTrue(String.valueOf(e.getMessage()), e.getMessage().contains("INTEGER64"));
            assertTrue(String.valueOf(e.getMessage()), e.getMessage().contains("not supported"));
        }
    }

    @Test
    public void getPrimitiveTypeRejectsNull() {
        try {
            LOCATOR.getPrimitiveType(null);
            fail("Expected a NullPointerException for a null PrimitiveDatatype");
        } catch (final NullPointerException e) {
            // the enum switch dereferences the selector before any mapping is performed
        }
    }

    // ------------------------------------------------------------------------------------------
    // simple type accessors
    // ------------------------------------------------------------------------------------------

    @Test
    public void typeAccessorsReturnTheExpectedR4Types() {
        assertEquals(Configuration.class.getName(), LOCATOR.getConfigurationType().canonicalName());
        assertEquals(BackboneElement.class.getName(), LOCATOR.getBackboneElementType().canonicalName());
        assertEquals(Extension.class.getName(), LOCATOR.getExtensionType().canonicalName());
        assertEquals(Base.class.getName(), LOCATOR.getBaseType().canonicalName());
        assertEquals(Type.class.getName(), LOCATOR.getGenericType().canonicalName());
        assertEquals(Coding.class.getName(), LOCATOR.getCodingType().canonicalName());
        assertEquals(Property.class.getName(), LOCATOR.getPropertyType().canonicalName());
    }

    @Test
    public void allTypeAccessorsReturnDistinctTypeNames() {
        final List<String> canonicalNames = Arrays.asList(
                LOCATOR.getConfigurationType().canonicalName(),
                LOCATOR.getBackboneElementType().canonicalName(),
                LOCATOR.getExtensionType().canonicalName(),
                LOCATOR.getBaseType().canonicalName(),
                LOCATOR.getGenericType().canonicalName(),
                LOCATOR.getCodingType().canonicalName(),
                LOCATOR.getPropertyType().canonicalName());
        assertEquals(7, new HashSet<>(canonicalNames).size());
    }

    @Test
    public void repeatedAccessorCallsAreStable() {
        assertEquals(LOCATOR.getConfigurationType(), LOCATOR.getConfigurationType());
        assertEquals(wiredType(SD + "string"), wiredType(SD + "string"));
    }

    // ------------------------------------------------------------------------------------------
    // isDerivedFromPrimitiveType(TypeName)
    // ------------------------------------------------------------------------------------------

    @Test
    public void isDerivedFromPrimitiveTypeIsTrueForR4PrimitiveTypes() {
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Base64BinaryType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(CanonicalType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(CodeType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(DateType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(DateTimeType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(DecimalType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(IdType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(InstantType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(IntegerType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(MarkdownType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(OidType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(StringType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(TimeType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(UnsignedIntType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(UriType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(UrlType.class)));
        assertTrue(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(UuidType.class)));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIsFalseForComplexTypes() {
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Address.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(BackboneElement.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(CodeableConcept.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Element.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(HumanName.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Meta.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Narrative.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Period.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Property.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Quantity.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Reference.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Resource.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Type.class)));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIsFalseForUnknownClasses() {
        final ClassName unknown =
                ClassName.get("de.fhlintstone.accessors.implementations.missing", "NoSuchType");
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(unknown));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIsFalseForNestedClassNames() {
        // canonicalName() renders nested classes with dots, Class.forName(..) would need a '$';
        // in either case a Bundle enumeration is not a FHIR primitive type.
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ClassName.get(Bundle.BundleType.class)));
    }

    @Test
    public void isDerivedFromPrimitiveTypeIsFalseForParameterizedAndArrayTypes() {
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(
                ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class)));
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(ArrayTypeName.of(TypeName.BYTE)));
    }

    @Test
    public void isDerivedFromPrimitiveTypeHandlesNull() {
        assertFalse(LOCATOR.isDerivedFromPrimitiveType(null));
    }

    // ------------------------------------------------------------------------------------------
    // determinePrimitiveType(TypeName)
    // ------------------------------------------------------------------------------------------

    @Test
    public void determinePrimitiveTypeMapsBooleansAndIntegers() {
        assertEquals(TypeName.BOOLEAN, primitiveOf("BOOLEAN_TYPE"));
        assertEquals(TypeName.INT, primitiveOf("INTEGER_TYPE"));
        assertEquals(TypeName.INT, primitiveOf("POSITIVE_INT_TYPE"));
        assertEquals(TypeName.INT, primitiveOf("UNSIGNED_INT_TYPE"));
    }

    @Test
    public void determinePrimitiveTypeMapsDateLikeTypesToUtilDate() {
        assertEquals(ClassName.get(Date.class), primitiveOf("DATE_TYPE"));
        assertEquals(ClassName.get(Date.class), primitiveOf("DATE_TIME_TYPE"));
        assertEquals(ClassName.get(Date.class), primitiveOf("INSTANT_TYPE"));
    }

    @Test
    public void determinePrimitiveTypeMapsDecimalToBigDecimal() {
        assertEquals(ClassName.get(BigDecimal.class), primitiveOf("DECIMAL_TYPE"));
    }

    @Test
    public void determinePrimitiveTypeMapsBase64BinaryToByteArray() {
        assertEquals(ArrayTypeName.of(TypeName.BYTE), primitiveOf("BASE64_BINARY_TYPE"));
    }

    @Test
    public void determinePrimitiveTypeMapsRemainingPrimitivesToString() {
        final List<String> stringBacked = Arrays.asList("CANONICAL_TYPE", "CODE_TYPE", "ID_TYPE",
                "MARKDOWN_TYPE", "OID_TYPE", "STRING_TYPE", "TIME_TYPE", "URI_TYPE", "UUID_TYPE");
        for (final String fieldName : stringBacked) {
            assertEquals("unexpected java type for " + fieldName,
                    ClassName.get(String.class), primitiveOf(fieldName));
        }
    }

    @Test
    public void determinePrimitiveTypeIsEmptyForNonPrimitiveTypes() {
        assertFalse(LOCATOR.determinePrimitiveType(constant("ADDRESS")).isPresent());
        assertFalse(LOCATOR.determinePrimitiveType(constant("BACKBONE_ELEMENT")).isPresent());
        assertFalse(LOCATOR.determinePrimitiveType(constant("ELEMENT")).isPresent());
        assertFalse(LOCATOR.determinePrimitiveType(constant("RESOURCE")).isPresent());
        assertFalse(LOCATOR.determinePrimitiveType(constant("XHTML_NODE")).isPresent());
    }

    @Test
    public void determinePrimitiveTypeHandlesNull() {
        assertFalse(LOCATOR.determinePrimitiveType(null).isPresent());
    }

    // ------------------------------------------------------------------------------------------
    // getBaseCastingMethod(TypeName)
    // ------------------------------------------------------------------------------------------

    @Test
    public void getBaseCastingMethodReturnsTheExpectedMethodNames() {
        assertEquals("castToAddress", castMethod("ADDRESS"));
        assertEquals("castToAnnotation", castMethod("ANNOTATION"));
        assertEquals("castToAttachment", castMethod("ATTACHMENT"));
        assertEquals("castToBase64Binary", castMethod("BASE64_BINARY_TYPE"));
        assertEquals("castToBoolean", castMethod("BOOLEAN_TYPE"));
        assertEquals("castToCanonical", castMethod("CANONICAL_TYPE"));
        assertEquals("castToCodeableConcept", castMethod("CODEABLE_CONCEPT"));
        assertEquals("castToCode", castMethod("CODE_TYPE"));
        assertEquals("castToCoding", castMethod("CODING"));
        assertEquals("castToContactDetail", castMethod("CONTACT_DETAIL"));
        assertEquals("castToContactPoint", castMethod("CONTACT_POINT"));
        assertEquals("castToContributor", castMethod("CONTRIBUTOR"));
        assertEquals("castToDataRequirement", castMethod("DATA_REQUIREMENT"));
        assertEquals("castToDate", castMethod("DATE_TYPE"));
        assertEquals("castToDateTime", castMethod("DATE_TIME_TYPE"));
        assertEquals("castToDecimal", castMethod("DECIMAL_TYPE"));
        assertEquals("castToDosage", castMethod("DOSAGE"));
        assertEquals("castToDuration", castMethod("DURATION"));
        assertEquals("castToElementDefinition", castMethod("ELEMENT_DEFINITION"));
        assertEquals("castToExpression", castMethod("EXPRESSION"));
        assertEquals("castToExtension", castMethod("EXTENSION"));
        assertEquals("castToHumanName", castMethod("HUMAN_NAME"));
        assertEquals("castToIdentifier", castMethod("IDENTIFIER"));
        assertEquals("castToId", castMethod("ID_TYPE"));
        assertEquals("castToInstant", castMethod("INSTANT_TYPE"));
        assertEquals("castToInteger", castMethod("INTEGER_TYPE"));
        assertEquals("castToMarkdown", castMethod("MARKDOWN_TYPE"));
        assertEquals("castToMarketingStatus", castMethod("MARKETING_STATUS"));
        assertEquals("castToMeta", castMethod("META"));
        assertEquals("castToMoney", castMethod("MONEY"));
        assertEquals("castToNarrative", castMethod("NARRATIVE"));
        assertEquals("castToOid", castMethod("OID_TYPE"));
        assertEquals("castToParameterDefinition", castMethod("PARAMETER_DEFINITION"));
        assertEquals("castToPeriod", castMethod("PERIOD"));
        assertEquals("castToPopulation", castMethod("POPULATION"));
        assertEquals("castToPositiveInt", castMethod("POSITIVE_INT_TYPE"));
        assertEquals("castToProdCharacteristic", castMethod("PROD_CHARACTERISTIC"));
        assertEquals("castToProductShelfLife", castMethod("PRODUCT_SHELF_LIFE"));
        assertEquals("castToQuantity", castMethod("QUANTITY"));
        assertEquals("castToRange", castMethod("RANGE"));
        assertEquals("castToRatio", castMethod("RATIO"));
        assertEquals("castToReference", castMethod("REFERENCE"));
        assertEquals("castToRelatedArtifact", castMethod("RELATED_ARTIFACT"));
        assertEquals("castToResource", castMethod("RESOURCE"));
        assertEquals("castToSampledData", castMethod("SAMPLED_DATA"));
        assertEquals("castToSignature", castMethod("SIGNATURE"));
        assertEquals("castToSimpleQuantity", castMethod("SIMPLE_QUANTITY"));
        assertEquals("castToString", castMethod("STRING_TYPE"));
        assertEquals("castToSubstanceAmount", castMethod("SUBSTANCE_AMOUNT"));
        assertEquals("castToTime", castMethod("TIME_TYPE"));
        assertEquals("castToTiming", castMethod("TIMING"));
        assertEquals("castToTriggerDefinition", castMethod("TRIGGER_DEFINITION"));
        assertEquals("castToType", castMethod("TYPE"));
        assertEquals("castToUnsignedInt", castMethod("UNSIGNED_INT_TYPE"));
        assertEquals("castToUri", castMethod("URI_TYPE"));
        assertEquals("castToUrl", castMethod("URL_TYPE"));
        assertEquals("castToUsageContext", castMethod("USAGE_CONTEXT"));
    }

    @Test
    public void getBaseCastingMethodUsesXhtmlForPlainStrings() {
        assertEquals("castToXhtml", castMethod("XHTML_NODE"));
        assertEquals("castToXhtmlString", castMethod("STRING"));
        assertEquals("castToString", castMethod("STRING_TYPE"));
    }

    @Test
    public void getBaseCastingMethodIsEmptyForUnmappedTypes() {
        assertFalse(LOCATOR.getBaseCastingMethod(constant("BACKBONE_ELEMENT")).isPresent());
        assertFalse(LOCATOR.getBaseCastingMethod(constant("BIG_DECIMAL")).isPresent());
        assertFalse(LOCATOR.getBaseCastingMethod(constant("ELEMENT")).isPresent());
    }

    @Test
    public void getBaseCastingMethodHandlesNull() {
        assertFalse(LOCATOR.getBaseCastingMethod(null).isPresent());
    }

    // ------------------------------------------------------------------------------------------
    // getWiredImplementation(String)
    // ------------------------------------------------------------------------------------------

    @Test
    public void getWiredImplementationMapsPrimitiveStructureDefinitions() {
        assertEquals(ClassName.get(BooleanType.class), wiredType(SD + "boolean"));
        assertEquals(ClassName.get(IntegerType.class), wiredType(SD + "integer"));
        assertEquals(ClassName.get(StringType.class), wiredType(SD + "string"));
        assertEquals(ClassName.get(DecimalType.class), wiredType(SD + "decimal"));
        assertEquals(ClassName.get(UriType.class), wiredType(SD + "uri"));
        assertEquals(ClassName.get(UrlType.class), wiredType(SD + "url"));
        assertEquals(ClassName.get(CanonicalType.class), wiredType(SD + "canonical"));
        assertEquals(ClassName.get(Base64BinaryType.class), wiredType(SD + "base64Binary"));
        assertEquals(ClassName.get(InstantType.class), wiredType(SD + "instant"));
        assertEquals(ClassName.get(DateType.class), wiredType(SD + "date"));
        assertEquals(ClassName.get(DateTimeType.class), wiredType(SD + "dateTime"));
        assertEquals(ClassName.get(TimeType.class), wiredType(SD + "time"));
        assertEquals(ClassName.get(CodeType.class), wiredType(SD + "code"));
        assertEquals(ClassName.get(OidType.class), wiredType(SD + "oid"));
        assertEquals(ClassName.get(IdType.class), wiredType(SD + "id"));
        assertEquals(ClassName.get(MarkdownType.class), wiredType(SD + "markdown"));
        assertEquals(ClassName.get(UnsignedIntType.class), wiredType(SD + "unsignedInt"));
        assertEquals(ClassName.get(PositiveIntType.class), wiredType(SD + "positiveInt"));
        assertEquals(ClassName.get(UuidType.class), wiredType(SD + "uuid"));
    }

    @Test
    public void getWiredImplementationMapsFhirPathSystemTypes() {
        assertEquals(ClassName.get(BooleanType.class), wiredType(FP + "Boolean"));
        assertEquals(ClassName.get(StringType.class), wiredType(FP + "String"));
        assertEquals(ClassName.get(IntegerType.class), wiredType(FP + "Integer"));
        assertEquals(ClassName.get(DecimalType.class), wiredType(FP + "Decimal"));
        assertEquals(ClassName.get(DateTimeType.class), wiredType(FP + "DateTime"));
        assertEquals(ClassName.get(TimeType.class), wiredType(FP + "Time"));
    }

    @Test
    public void getWiredImplementationMapsCoreStructureDefinitions() {
        assertEquals(ClassName.get(BackboneElement.class), wiredType(SD + "BackboneElement"));
        assertEquals(ClassName.get(Element.class), wiredType(SD + "Element"));
        assertEquals(ClassName.get(Resource.class), wiredType(SD + "Resource"));
    }

    @Test
    public void getWiredImplementationMapsValueSetsToEnumerations() {
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class),
                wiredType(VS + "administrative-gender"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Bundle.BundleType.class),
                wiredType(VS + "bundle-type"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, CompositionAttestationMode.class),
                wiredType(VS + "composition-attestation-mode"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.CompositionStatus.class),
                wiredType(VS + "composition-status"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointSystem.class),
                wiredType(VS + "contact-point-system"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointUse.class),
                wiredType(VS + "contact-point-use"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.DocumentRelationshipType.class),
                wiredType(VS + "document-relationship-type"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Coverage.CoverageStatus.class),
                wiredType(VS + "fm-status"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Bundle.HTTPVerb.class),
                wiredType(VS + "http-verb"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Identifier.IdentifierUse.class),
                wiredType(VS + "identifier-use"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Patient.LinkType.class),
                wiredType(VS + "link-type"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.SectionMode.class),
                wiredType(VS + "list-mode"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, HumanName.NameUse.class),
                wiredType(VS + "name-use"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Bundle.SearchEntryMode.class),
                wiredType(VS + "search-entry-mode"));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.DocumentConfidentiality.class),
                wiredType("http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification"));
    }

    @Test
    public void getWiredImplementationMapsResourceTypesValueSetToUriType() {
        assertEquals(ClassName.get(UriType.class), wiredType(VS + "resource-types"));
    }

    @Test
    public void getWiredImplementationIsEmptyForUnmappedReferences() {
        assertFalse(LOCATOR.getWiredImplementation(SD + "Mystery").isPresent());
        assertFalse(LOCATOR.getWiredImplementation(VS + "marital-status").isPresent());
        assertFalse(LOCATOR.getWiredImplementation(VS + "languages").isPresent());
        assertFalse(LOCATOR.getWiredImplementation("http://example.com/StructureDefinition/Patient").isPresent());
        assertFalse(LOCATOR.getWiredImplementation("").isPresent());
        assertFalse(LOCATOR.getWiredImplementation("string").isPresent());
    }

    @Test
    public void getWiredImplementationThrowsOnNull() {
        try {
            LOCATOR.getWiredImplementation(null);
            fail("Expected a NullPointerException for a null resourceURI");
        } catch (final NullPointerException e) {
            // the switch expression dereferences the selector
        }
    }
}
