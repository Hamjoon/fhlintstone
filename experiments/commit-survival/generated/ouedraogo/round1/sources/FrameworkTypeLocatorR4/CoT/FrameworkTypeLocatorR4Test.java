/*
 * Unit tests for FrameworkTypeLocatorR4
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
import de.fhlintstone.process.IContextProvider;
import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Annotation;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.ContactDetail;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Contributor;
import org.hl7.fhir.r4.model.Coverage;
import org.hl7.fhir.r4.model.DataRequirement;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Dosage;
import org.hl7.fhir.r4.model.Duration;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.Expression;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.MarketingStatus;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Money;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.ParameterDefinition;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.Population;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.ProdCharacteristic;
import org.hl7.fhir.r4.model.ProductShelfLife;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Range;
import org.hl7.fhir.r4.model.Ratio;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.RelatedArtifact;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.SampledData;
import org.hl7.fhir.r4.model.Signature;
import org.hl7.fhir.r4.model.SimpleQuantity;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.SubstanceAmount;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.Timing;
import org.hl7.fhir.r4.model.TriggerDefinition;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UsageContext;
import org.hl7.fhir.r4.model.UuidType;
import org.hl7.fhir.r4.model.codesystems.CompositionAttestationMode;
import org.hl7.fhir.utilities.xhtml.XhtmlNode;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link FrameworkTypeLocatorR4}.
 */
public class FrameworkTypeLocatorR4Test {

    private static final String STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";
    private static final String FHIRPATH_PREFIX = "http://hl7.org/fhirpath/";
    private static final String VALUE_SET_PREFIX = "http://hl7.org/fhir/ValueSet/";

    private IContextProvider contextProvider;
    private FrameworkTypeLocatorR4 testObject;

    @Before
    public void setUp() {
        contextProvider = Mockito.mock(IContextProvider.class);
        testObject = new FrameworkTypeLocatorR4(contextProvider);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static void assertCanonicalName(final String expectedCanonicalName, final TypeName actual) {
        assertNotNull("Expected a TypeName but got null", actual);
        assertEquals(expectedCanonicalName, actual.toString());
    }

    private static TypeName enumerationOf(final Class<?> enumType) {
        return ParameterizedTypeName.get(ClassName.get(Enumeration.class), ClassName.get(enumType));
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstanceOfBaseAndInterface() {
        assertNotNull(testObject);
        assertTrue("FrameworkTypeLocatorR4 must extend FrameworkTypeLocatorBase",
                testObject instanceof FrameworkTypeLocatorBase);
        assertTrue("FrameworkTypeLocatorR4 must implement IFrameworkTypeLocator",
                testObject instanceof IFrameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // getPrimitiveType(PrimitiveDatatype)
    // ------------------------------------------------------------------

    @Test
    public void testGetPrimitiveTypeForAllSupportedDatatypes() {
        final Map<PrimitiveDatatype, Class<?>> expected = new LinkedHashMap<>();
        expected.put(PrimitiveDatatype.BASE64BINARY, Base64BinaryType.class);
        expected.put(PrimitiveDatatype.BOOLEAN, BooleanType.class);
        expected.put(PrimitiveDatatype.CANONICAL, CanonicalType.class);
        expected.put(PrimitiveDatatype.CODE, CodeType.class);
        expected.put(PrimitiveDatatype.DATE, DateType.class);
        expected.put(PrimitiveDatatype.DATETIME, DateTimeType.class);
        expected.put(PrimitiveDatatype.DECIMAL, DecimalType.class);
        expected.put(PrimitiveDatatype.ID, IdType.class);
        expected.put(PrimitiveDatatype.INSTANT, InstantType.class);
        expected.put(PrimitiveDatatype.INTEGER, IntegerType.class);
        expected.put(PrimitiveDatatype.MARKDOWN, MarkdownType.class);
        expected.put(PrimitiveDatatype.OID, OidType.class);
        // NOTE: the implementation maps POSITIVEINT to the DSTU2 PositiveIntType
        expected.put(PrimitiveDatatype.POSITIVEINT, PositiveIntType.class);
        expected.put(PrimitiveDatatype.STRING, StringType.class);
        expected.put(PrimitiveDatatype.TIME, TimeType.class);
        expected.put(PrimitiveDatatype.UNSIGNEDINT, UnsignedIntType.class);
        expected.put(PrimitiveDatatype.URI, UriType.class);
        expected.put(PrimitiveDatatype.URL, UrlType.class);
        expected.put(PrimitiveDatatype.UUID, UuidType.class);

        for (final Map.Entry<PrimitiveDatatype, Class<?>> entry : expected.entrySet()) {
            final TypeName actual = testObject.getPrimitiveType(entry.getKey());
            assertNotNull("No type returned for " + entry.getKey(), actual);
            assertEquals("Wrong type for " + entry.getKey(),
                    entry.getValue().getCanonicalName(), actual.toString());
        }
    }

    @Test
    public void testGetPrimitiveTypeIsMappedForEveryDatatypeExceptInteger64() {
        for (final PrimitiveDatatype type : PrimitiveDatatype.values()) {
            if (PrimitiveDatatype.INTEGER64 == type) {
                continue;
            }
            assertNotNull("No mapping found for " + type, testObject.getPrimitiveType(type));
        }
    }

    @Test
    public void testGetPrimitiveTypeThrowsIllegalArgumentExceptionForInteger64() {
        try {
            testObject.getPrimitiveType(PrimitiveDatatype.INTEGER64);
            fail("Expected an IllegalArgumentException for INTEGER64");
        } catch (final IllegalArgumentException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("INTEGER64"));
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("not supported"));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testGetPrimitiveTypeThrowsNullPointerExceptionForNull() {
        testObject.getPrimitiveType(null);
    }

    // ------------------------------------------------------------------
    // simple type accessors
    // ------------------------------------------------------------------

    @Test
    public void testGetConfigurationType() {
        assertCanonicalName("org.hl7.fhir.r4.model.Configuration", testObject.getConfigurationType());
    }

    @Test
    public void testGetBackboneElementType() {
        assertCanonicalName("org.hl7.fhir.r4.model.BackboneElement", testObject.getBackboneElementType());
    }

    @Test
    public void testGetExtensionType() {
        assertCanonicalName("org.hl7.fhir.r4.model.Extension", testObject.getExtensionType());
    }

    @Test
    public void testGetBaseType() {
        assertCanonicalName("org.hl7.fhir.r4.model.Base", testObject.getBaseType());
    }

    @Test
    public void testGetGenericType() {
        assertCanonicalName("org.hl7.fhir.r4.model.Type", testObject.getGenericType());
    }

    @Test
    public void testGetCodingType() {
        assertCanonicalName("org.hl7.fhir.r4.model.Coding", testObject.getCodingType());
    }

    @Test
    public void testGetPropertyType() {
        assertCanonicalName("org.hl7.fhir.r4.model.Property", testObject.getPropertyType());
    }

    // ------------------------------------------------------------------
    // isDerivedFromPrimitiveType(TypeName)
    // ------------------------------------------------------------------

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsTrueForPrimitiveTypes() {
        final Class<?>[] primitives = {
            Base64BinaryType.class, BooleanType.class, CanonicalType.class, CodeType.class,
            DateType.class, DateTimeType.class, DecimalType.class, IdType.class, InstantType.class,
            IntegerType.class, MarkdownType.class, OidType.class, StringType.class, TimeType.class,
            UnsignedIntType.class, UriType.class, UrlType.class, UuidType.class, PrimitiveType.class
        };
        for (final Class<?> clazz : primitives) {
            assertTrue("Expected " + clazz.getName() + " to be a primitive type",
                    testObject.isDerivedFromPrimitiveType(ClassName.get(clazz)));
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseForComplexTypes() {
        final Class<?>[] complexTypes = {
            CodeableConcept.class, Resource.class, BackboneElement.class, Element.class,
            Extension.class, Configuration.class, HumanName.class, Coding.class,
            String.class, Date.class, BigDecimal.class
        };
        for (final Class<?> clazz : complexTypes) {
            assertFalse("Expected " + clazz.getName() + " NOT to be a primitive type",
                    testObject.isDerivedFromPrimitiveType(ClassName.get(clazz)));
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseForDstu2PrimitiveType() {
        // the DSTU2 PositiveIntType belongs to a different type hierarchy (different PrimitiveType)
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get(PositiveIntType.class)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseForNonClassTypeNames() {
        assertFalse(testObject.isDerivedFromPrimitiveType(
                enumerationOf(Enumerations.AdministrativeGender.class)));
        assertFalse(testObject.isDerivedFromPrimitiveType(ArrayTypeName.of(TypeName.BYTE)));
        assertFalse(testObject.isDerivedFromPrimitiveType(TypeName.INT));
        assertFalse(testObject.isDerivedFromPrimitiveType(TypeName.BOOLEAN));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseForUnresolvableClass() {
        assertFalse(testObject.isDerivedFromPrimitiveType(
                ClassName.get("de.fhlintstone.accessors.implementations", "NoSuchClassForTesting")));
        assertFalse(testObject.isDerivedFromPrimitiveType(ClassName.get("java.lang", "NoSuchClassEither")));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeReturnsFalseForNull() {
        assertFalse(testObject.isDerivedFromPrimitiveType(null));
    }

    // ------------------------------------------------------------------
    // determinePrimitiveType(TypeName)
    // ------------------------------------------------------------------

    @Test
    public void testDeterminePrimitiveTypeForAllSupportedFrameworkTypes() {
        final Map<TypeName, String> expected = new LinkedHashMap<>();
        expected.put(ClassName.get(Base64BinaryType.class), "byte[]");
        expected.put(ClassName.get(BooleanType.class), "boolean");
        expected.put(ClassName.get(CanonicalType.class), "java.lang.String");
        expected.put(ClassName.get(CodeType.class), "java.lang.String");
        expected.put(ClassName.get(DateTimeType.class), "java.util.Date");
        expected.put(ClassName.get(DateType.class), "java.util.Date");
        expected.put(ClassName.get(DecimalType.class), "java.math.BigDecimal");
        expected.put(ClassName.get(IdType.class), "java.lang.String");
        expected.put(ClassName.get(InstantType.class), "java.util.Date");
        expected.put(ClassName.get(IntegerType.class), "int");
        expected.put(ClassName.get(MarkdownType.class), "java.lang.String");
        expected.put(ClassName.get(OidType.class), "java.lang.String");
        expected.put(ClassName.get(PositiveIntType.class), "int");
        expected.put(ClassName.get(StringType.class), "java.lang.String");
        expected.put(ClassName.get(TimeType.class), "java.lang.String");
        expected.put(ClassName.get(UnsignedIntType.class), "int");
        expected.put(ClassName.get(UriType.class), "java.lang.String");
        expected.put(ClassName.get(UuidType.class), "java.lang.String");

        for (final Map.Entry<TypeName, String> entry : expected.entrySet()) {
            final Optional<TypeName> actual = testObject.determinePrimitiveType(entry.getKey());
            assertTrue("Expected a primitive type for " + entry.getKey(), actual.isPresent());
            assertEquals("Wrong primitive type for " + entry.getKey(),
                    entry.getValue(), actual.get().toString());
        }
    }

    @Test
    public void testDeterminePrimitiveTypeMapsDateLikeTypesToDate() {
        assertEquals("java.util.Date",
                testObject.determinePrimitiveType(ClassName.get(DateType.class)).orElseThrow().toString());
        assertEquals("java.util.Date",
                testObject.determinePrimitiveType(ClassName.get(DateTimeType.class)).orElseThrow().toString());
        assertEquals("java.util.Date",
                testObject.determinePrimitiveType(ClassName.get(InstantType.class)).orElseThrow().toString());
    }

    @Test
    public void testDeterminePrimitiveTypeReturnsEmptyForNonPrimitiveTypes() {
        assertFalse(testObject.determinePrimitiveType(ClassName.get(CodeableConcept.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ClassName.get(Resource.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ClassName.get(Element.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ClassName.get(Configuration.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ClassName.get(HumanName.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(
                enumerationOf(Enumerations.AdministrativeGender.class)).isPresent());
        assertFalse(testObject.determinePrimitiveType(ArrayTypeName.of(TypeName.BYTE)).isPresent());
    }

    @Test
    public void testDeterminePrimitiveTypeReturnsEmptyForNull() {
        final Optional<TypeName> result = testObject.determinePrimitiveType(null);
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // getBaseCastingMethod(TypeName)
    // ------------------------------------------------------------------

    @Test
    public void testGetBaseCastingMethodForAllMappedTypes() {
        final Map<Class<?>, String> expected = new LinkedHashMap<>();
        expected.put(Address.class, "castToAddress");
        expected.put(Annotation.class, "castToAnnotation");
        expected.put(Attachment.class, "castToAttachment");
        expected.put(Base64BinaryType.class, "castToBase64Binary");
        expected.put(BooleanType.class, "castToBoolean");
        expected.put(CanonicalType.class, "castToCanonical");
        expected.put(CodeableConcept.class, "castToCodeableConcept");
        expected.put(CodeType.class, "castToCode");
        expected.put(Coding.class, "castToCoding");
        expected.put(ContactDetail.class, "castToContactDetail");
        expected.put(ContactPoint.class, "castToContactPoint");
        expected.put(Contributor.class, "castToContributor");
        expected.put(DataRequirement.class, "castToDataRequirement");
        expected.put(DateTimeType.class, "castToDateTime");
        expected.put(DateType.class, "castToDate");
        expected.put(DecimalType.class, "castToDecimal");
        expected.put(Dosage.class, "castToDosage");
        expected.put(Duration.class, "castToDuration");
        expected.put(ElementDefinition.class, "castToElementDefinition");
        expected.put(Expression.class, "castToExpression");
        expected.put(Extension.class, "castToExtension");
        expected.put(HumanName.class, "castToHumanName");
        expected.put(Identifier.class, "castToIdentifier");
        expected.put(IdType.class, "castToId");
        expected.put(InstantType.class, "castToInstant");
        expected.put(IntegerType.class, "castToInteger");
        expected.put(MarkdownType.class, "castToMarkdown");
        expected.put(MarketingStatus.class, "castToMarketingStatus");
        expected.put(Meta.class, "castToMeta");
        expected.put(Money.class, "castToMoney");
        expected.put(Narrative.class, "castToNarrative");
        expected.put(OidType.class, "castToOid");
        expected.put(ParameterDefinition.class, "castToParameterDefinition");
        expected.put(Period.class, "castToPeriod");
        expected.put(Population.class, "castToPopulation");
        expected.put(PositiveIntType.class, "castToPositiveInt");
        expected.put(ProdCharacteristic.class, "castToProdCharacteristic");
        expected.put(ProductShelfLife.class, "castToProductShelfLife");
        expected.put(Quantity.class, "castToQuantity");
        expected.put(Range.class, "castToRange");
        expected.put(Ratio.class, "castToRatio");
        expected.put(Reference.class, "castToReference");
        expected.put(RelatedArtifact.class, "castToRelatedArtifact");
        expected.put(Resource.class, "castToResource");
        expected.put(SampledData.class, "castToSampledData");
        expected.put(Signature.class, "castToSignature");
        expected.put(SimpleQuantity.class, "castToSimpleQuantity");
        expected.put(String.class, "castToXhtmlString");
        expected.put(StringType.class, "castToString");
        expected.put(SubstanceAmount.class, "castToSubstanceAmount");
        expected.put(TimeType.class, "castToTime");
        expected.put(Timing.class, "castToTiming");
        expected.put(TriggerDefinition.class, "castToTriggerDefinition");
        expected.put(Type.class, "castToType");
        expected.put(UnsignedIntType.class, "castToUnsignedInt");
        expected.put(UriType.class, "castToUri");
        expected.put(UrlType.class, "castToUrl");
        expected.put(UsageContext.class, "castToUsageContext");
        expected.put(XhtmlNode.class, "castToXhtml");

        for (final Map.Entry<Class<?>, String> entry : expected.entrySet()) {
            final Optional<String> actual = testObject.getBaseCastingMethod(ClassName.get(entry.getKey()));
            assertTrue("Expected a casting method for " + entry.getKey(), actual.isPresent());
            assertEquals("Wrong casting method for " + entry.getKey(),
                    entry.getValue(), actual.get());
        }
    }

    @Test
    public void testGetBaseCastingMethodDistinguishesStringAndStringType() {
        assertEquals("castToXhtmlString",
                testObject.getBaseCastingMethod(ClassName.get(String.class)).orElseThrow());
        assertEquals("castToString",
                testObject.getBaseCastingMethod(ClassName.get(StringType.class)).orElseThrow());
        assertEquals("castToXhtml",
                testObject.getBaseCastingMethod(ClassName.get(XhtmlNode.class)).orElseThrow());
    }

    @Test
    public void testGetBaseCastingMethodReturnsEmptyForUnmappedTypes() {
        assertFalse(testObject.getBaseCastingMethod(ClassName.get(BackboneElement.class)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(ClassName.get(Element.class)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(ClassName.get(Configuration.class)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(ClassName.get(Property.class)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(
                enumerationOf(Enumerations.AdministrativeGender.class)).isPresent());
        assertFalse(testObject.getBaseCastingMethod(ArrayTypeName.of(TypeName.BYTE)).isPresent());
    }

    @Test
    public void testGetBaseCastingMethodReturnsEmptyForNull() {
        final Optional<String> result = testObject.getBaseCastingMethod(null);
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // getWiredImplementation(String)
    // ------------------------------------------------------------------

    private Map<String, TypeName> wiredExpectations() {
        final Map<String, TypeName> expected = new LinkedHashMap<>();

        // HL7 FHIR primitives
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

        // StructureDefinitions
        expected.put(STRUCTURE_DEFINITION_PREFIX + "BackboneElement", ClassName.get(BackboneElement.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "Element", ClassName.get(Element.class));
        expected.put(STRUCTURE_DEFINITION_PREFIX + "Resource", ClassName.get(Resource.class));

        // FHIRPath types
        expected.put(FHIRPATH_PREFIX + "System.Boolean", ClassName.get(BooleanType.class));
        expected.put(FHIRPATH_PREFIX + "System.String", ClassName.get(StringType.class));
        expected.put(FHIRPATH_PREFIX + "System.Integer", ClassName.get(IntegerType.class));
        expected.put(FHIRPATH_PREFIX + "System.Decimal", ClassName.get(DecimalType.class));
        expected.put(FHIRPATH_PREFIX + "System.DateTime", ClassName.get(DateTimeType.class));
        expected.put(FHIRPATH_PREFIX + "System.Time", ClassName.get(TimeType.class));

        // ValueSets
        expected.put(VALUE_SET_PREFIX + "administrative-gender",
                enumerationOf(Enumerations.AdministrativeGender.class));
        expected.put(VALUE_SET_PREFIX + "bundle-type", enumerationOf(Bundle.BundleType.class));
        expected.put(VALUE_SET_PREFIX + "composition-attestation-mode",
                enumerationOf(CompositionAttestationMode.class));
        expected.put(VALUE_SET_PREFIX + "composition-status",
                enumerationOf(Composition.CompositionStatus.class));
        expected.put(VALUE_SET_PREFIX + "contact-point-system",
                enumerationOf(ContactPoint.ContactPointSystem.class));
        expected.put(VALUE_SET_PREFIX + "contact-point-use",
                enumerationOf(ContactPoint.ContactPointUse.class));
        expected.put(VALUE_SET_PREFIX + "document-relationship-type",
                enumerationOf(Composition.DocumentRelationshipType.class));
        expected.put(VALUE_SET_PREFIX + "fm-status", enumerationOf(Coverage.CoverageStatus.class));
        expected.put(VALUE_SET_PREFIX + "http-verb", enumerationOf(Bundle.HTTPVerb.class));
        expected.put(VALUE_SET_PREFIX + "identifier-use",
                enumerationOf(Identifier.IdentifierUse.class));
        expected.put(VALUE_SET_PREFIX + "link-type", enumerationOf(Patient.LinkType.class));
        expected.put(VALUE_SET_PREFIX + "list-mode", enumerationOf(Composition.SectionMode.class));
        expected.put(VALUE_SET_PREFIX + "name-use", enumerationOf(HumanName.NameUse.class));
        expected.put(VALUE_SET_PREFIX + "resource-types", ClassName.get(UriType.class));
        expected.put(VALUE_SET_PREFIX + "search-entry-mode",
                enumerationOf(Bundle.SearchEntryMode.class));
        expected.put("http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification",
                enumerationOf(Composition.DocumentConfidentiality.class));

        return expected;
    }

    @Test
    public void testGetWiredImplementationForAllKnownResourceUris() {
        for (final Map.Entry<String, TypeName> entry : wiredExpectations().entrySet()) {
            final Optional<TypeName> actual = testObject.getWiredImplementation(entry.getKey());
            assertTrue("Expected a wired type for " + entry.getKey(), actual.isPresent());
            assertEquals("Wrong wired type for " + entry.getKey(),
                    entry.getValue().toString(), actual.get().toString());
        }
    }

    @Test
    public void testGetWiredImplementationForPrimitiveTypes() {
        assertEquals("org.hl7.fhir.r4.model.StringType",
                testObject.getWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "string")
                        .orElseThrow().toString());
        assertEquals("org.hl7.fhir.dstu2.model.PositiveIntType",
                testObject.getWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "positiveInt")
                        .orElseThrow().toString());
        assertEquals("org.hl7.fhir.r4.model.BooleanType",
                testObject.getWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "boolean")
                        .orElseThrow().toString());
    }

    @Test
    public void testGetWiredImplementationForValueSetReturnsParameterizedEnumeration() {
        final Optional<TypeName> actual =
                testObject.getWiredImplementation(VALUE_SET_PREFIX + "administrative-gender");
        assertTrue(actual.isPresent());
        assertTrue("Expected a parameterized type", actual.get() instanceof ParameterizedTypeName);
        assertEquals(enumerationOf(Enumerations.AdministrativeGender.class).toString(),
                actual.get().toString());
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForUnknownUri() {
        assertFalse(testObject.getWiredImplementation("http://hl7.org/fhir/StructureDefinition/Nope").isPresent());
        assertFalse(testObject.getWiredImplementation("http://example.org/StructureDefinition/string")
                .isPresent());
        assertFalse(testObject.getWiredImplementation("some random text").isPresent());
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForRelativeReference() {
        // relative references (e.g. "string") are not resolved by the wired implementation
        assertFalse(testObject.getWiredImplementation("string").isPresent());
        assertFalse(testObject.getWiredImplementation("Patient").isPresent());
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForEmptyString() {
        final Optional<TypeName> result = testObject.getWiredImplementation("");
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void testGetWiredImplementationThrowsNullPointerExceptionForNull() {
        testObject.getWiredImplementation(null);
    }

    @Test
    public void testWiredPrimitiveTypeIsConsistentWithDeterminePrimitiveType() {
        final Optional<TypeName> wired =
                testObject.getWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "string");
        assertTrue(wired.isPresent());

        final Optional<TypeName> primitive = testObject.determinePrimitiveType(wired.get());
        assertTrue(primitive.isPresent());
        assertEquals("java.lang.String", primitive.get().toString());

        final Optional<String> casting = testObject.getBaseCastingMethod(wired.get());
        assertTrue(casting.isPresent());
        assertEquals("castToString", casting.get());
    }

    @Test
    public void testWiredBooleanTypeIsConsistentWithIsDerivedFromPrimitiveType() {
        final Optional<TypeName> wired =
                testObject.getWiredImplementation(STRUCTURE_DEFINITION_PREFIX + "boolean");
        assertTrue(wired.isPresent());
        assertTrue(testObject.isDerivedFromPrimitiveType(wired.get()));
        assertTrue(testObject.determinePrimitiveType(wired.get()).isPresent());
    }
}
