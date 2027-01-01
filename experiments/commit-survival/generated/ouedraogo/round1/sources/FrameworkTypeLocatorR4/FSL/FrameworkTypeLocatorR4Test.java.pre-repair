package de.fhlintstone.accessors.implementations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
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
 * Tests for {@link FrameworkTypeLocatorR4}.
 */
public class FrameworkTypeLocatorR4Test {

    private static final String SD_PREFIX = "http://hl7.org/fhir/StructureDefinition/";
    private static final String VS_PREFIX = "http://hl7.org/fhir/ValueSet/";

    private FrameworkTypeLocatorR4 locator;

    @Before
    public void setUp() {
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        this.locator = new FrameworkTypeLocatorR4(contextProvider);
    }

    // =====================================================================
    // instantiation / general contracts
    // =====================================================================

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(this.locator);
        assertTrue(this.locator instanceof FrameworkTypeLocatorBase);
        assertTrue(this.locator instanceof IFrameworkTypeLocator);
    }

    @Test
    public void testSimpleTypeAccessors() {
        assertEquals(ClassName.get(Configuration.class), this.locator.getConfigurationType());
        assertEquals(ClassName.get(BackboneElement.class), this.locator.getBackboneElementType());
        assertEquals(ClassName.get(Extension.class), this.locator.getExtensionType());
        assertEquals(ClassName.get(Base.class), this.locator.getBaseType());
        assertEquals(ClassName.get(Type.class), this.locator.getGenericType());
        assertEquals(ClassName.get(Coding.class), this.locator.getCodingType());
        assertEquals(ClassName.get(Property.class), this.locator.getPropertyType());
    }

    @Test
    public void testSimpleTypeAccessorsReturnConsistentInstances() {
        assertEquals(this.locator.getBackboneElementType(), ClassName.get(BackboneElement.class));
        assertEquals(this.locator.getBaseType(), this.locator.getBaseType());
        assertSame(TypeName.BYTE, TypeName.BYTE);
    }

    // =====================================================================
    // getWiredImplementation - HL7 FHIR primitive types
    // =====================================================================

    @Test
    public void testGetWiredImplementationForHl7Primitives() {
        assertEquals(ClassName.get(BooleanType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "boolean").orElse(null));
        assertEquals(ClassName.get(IntegerType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "integer").orElse(null));
        assertEquals(ClassName.get(StringType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "string").orElse(null));
        assertEquals(ClassName.get(DecimalType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "decimal").orElse(null));
        assertEquals(ClassName.get(UriType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "uri").orElse(null));
        assertEquals(ClassName.get(UrlType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "url").orElse(null));
        assertEquals(ClassName.get(CanonicalType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "canonical").orElse(null));
        assertEquals(ClassName.get(Base64BinaryType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "base64Binary").orElse(null));
        assertEquals(ClassName.get(InstantType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "instant").orElse(null));
        assertEquals(ClassName.get(DateType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "date").orElse(null));
        assertEquals(ClassName.get(DateTimeType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "dateTime").orElse(null));
        assertEquals(ClassName.get(TimeType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "time").orElse(null));
        assertEquals(ClassName.get(CodeType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "code").orElse(null));
        assertEquals(ClassName.get(OidType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "oid").orElse(null));
        assertEquals(ClassName.get(IdType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "id").orElse(null));
        assertEquals(ClassName.get(MarkdownType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "markdown").orElse(null));
        assertEquals(ClassName.get(UnsignedIntType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "unsignedInt").orElse(null));
        assertEquals(ClassName.get(PositiveIntType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "positiveInt").orElse(null));
        assertEquals(ClassName.get(UuidType.class),
                this.locator.getWiredImplementation(SD_PREFIX + "uuid").orElse(null));
    }

    @Test
    public void testGetWiredImplementationForFhirPathTypes() {
        assertEquals(ClassName.get(BooleanType.class),
                this.locator.getWiredImplementation("http://hl7.org/fhirpath/System.Boolean").orElse(null));
        assertEquals(ClassName.get(StringType.class),
                this.locator.getWiredImplementation("http://hl7.org/fhirpath/System.String").orElse(null));
        assertEquals(ClassName.get(IntegerType.class),
                this.locator.getWiredImplementation("http://hl7.org/fhirpath/System.Integer").orElse(null));
        assertEquals(ClassName.get(DecimalType.class),
                this.locator.getWiredImplementation("http://hl7.org/fhirpath/System.Decimal").orElse(null));
        assertEquals(ClassName.get(DateTimeType.class),
                this.locator.getWiredImplementation("http://hl7.org/fhirpath/System.DateTime").orElse(null));
        assertEquals(ClassName.get(TimeType.class),
                this.locator.getWiredImplementation("http://hl7.org/fhirpath/System.Time").orElse(null));
    }

    @Test
    public void testGetWiredImplementationForStructureDefinitions() {
        assertEquals(ClassName.get(BackboneElement.class),
                this.locator.getWiredImplementation(SD_PREFIX + "BackboneElement").orElse(null));
        assertEquals(ClassName.get(Element.class),
                this.locator.getWiredImplementation(SD_PREFIX + "Element").orElse(null));
        assertEquals(ClassName.get(Resource.class),
                this.locator.getWiredImplementation(SD_PREFIX + "Resource").orElse(null));
    }

    // =====================================================================
    // getWiredImplementation - value sets
    // =====================================================================

    @Test
    public void testGetWiredImplementationForValueSetsMappingToEnumerations() {
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class),
                this.locator.getWiredImplementation(VS_PREFIX + "administrative-gender").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Bundle.BundleType.class),
                this.locator.getWiredImplementation(VS_PREFIX + "bundle-type").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, CompositionAttestationMode.class),
                this.locator.getWiredImplementation(VS_PREFIX + "composition-attestation-mode").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.CompositionStatus.class),
                this.locator.getWiredImplementation(VS_PREFIX + "composition-status").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointSystem.class),
                this.locator.getWiredImplementation(VS_PREFIX + "contact-point-system").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, ContactPoint.ContactPointUse.class),
                this.locator.getWiredImplementation(VS_PREFIX + "contact-point-use").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.DocumentRelationshipType.class),
                this.locator.getWiredImplementation(VS_PREFIX + "document-relationship-type").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Coverage.CoverageStatus.class),
                this.locator.getWiredImplementation(VS_PREFIX + "fm-status").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Bundle.HTTPVerb.class),
                this.locator.getWiredImplementation(VS_PREFIX + "http-verb").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Identifier.IdentifierUse.class),
                this.locator.getWiredImplementation(VS_PREFIX + "identifier-use").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Patient.LinkType.class),
                this.locator.getWiredImplementation(VS_PREFIX + "link-type").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.SectionMode.class),
                this.locator.getWiredImplementation(VS_PREFIX + "list-mode").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, HumanName.NameUse.class),
                this.locator.getWiredImplementation(VS_PREFIX + "name-use").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Bundle.SearchEntryMode.class),
                this.locator.getWiredImplementation(VS_PREFIX + "search-entry-mode").orElse(null));
        assertEquals(ParameterizedTypeName.get(Enumeration.class, Composition.DocumentConfidentiality.class),
                this.locator
                        .getWiredImplementation("http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification")
                        .orElse(null));
    }

    @Test
    public void testGetWiredImplementationForValueSetResourceTypes() {
        assertEquals(ClassName.get(UriType.class),
                this.locator.getWiredImplementation(VS_PREFIX + "resource-types").orElse(null));
    }

    @Test
    public void testGetWiredImplementationReturnsEmptyForUnknownUri() {
        final Optional<TypeName> result = this.locator.getWiredImplementation(SD_PREFIX + "Patient");
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);

        final Optional<TypeName> unknown = this.locator.getWiredImplementation("http://example.com/not-known");
        assertFalse(unknown.isPresent());
    }

    // =====================================================================
    // getPrimitiveType
    // =====================================================================

    @Test
    public void testGetPrimitiveType() {
        assertEquals(ClassName.get(Base64BinaryType.class), this.locator.getPrimitiveType(PrimitiveDatatype.BASE64BINARY));
        assertEquals(ClassName.get(BooleanType.class), this.locator.getPrimitiveType(PrimitiveDatatype.BOOLEAN));
        assertEquals(ClassName.get(CanonicalType.class), this.locator.getPrimitiveType(PrimitiveDatatype.CANONICAL));
        assertEquals(ClassName.get(CodeType.class), this.locator.getPrimitiveType(PrimitiveDatatype.CODE));
        assertEquals(ClassName.get(DateType.class), this.locator.getPrimitiveType(PrimitiveDatatype.DATE));
        assertEquals(ClassName.get(DateTimeType.class), this.locator.getPrimitiveType(PrimitiveDatatype.DATETIME));
        assertEquals(ClassName.get(DecimalType.class), this.locator.getPrimitiveType(PrimitiveDatatype.DECIMAL));
        assertEquals(ClassName.get(IdType.class), this.locator.getPrimitiveType(PrimitiveDatatype.ID));
        assertEquals(ClassName.get(InstantType.class), this.locator.getPrimitiveType(PrimitiveDatatype.INSTANT));
        assertEquals(ClassName.get(IntegerType.class), this.locator.getPrimitiveType(PrimitiveDatatype.INTEGER));
        assertEquals(ClassName.get(MarkdownType.class), this.locator.getPrimitiveType(PrimitiveDatatype.MARKDOWN));
        assertEquals(ClassName.get(OidType.class), this.locator.getPrimitiveType(PrimitiveDatatype.OID));
        assertEquals(ClassName.get(PositiveIntType.class), this.locator.getPrimitiveType(PrimitiveDatatype.POSITIVEINT));
        assertEquals(ClassName.get(StringType.class), this.locator.getPrimitiveType(PrimitiveDatatype.STRING));
        assertEquals(ClassName.get(TimeType.class), this.locator.getPrimitiveType(PrimitiveDatatype.TIME));
        assertEquals(ClassName.get(UnsignedIntType.class), this.locator.getPrimitiveType(PrimitiveDatatype.UNSIGNEDINT));
        assertEquals(ClassName.get(UriType.class), this.locator.getPrimitiveType(PrimitiveDatatype.URI));
        assertEquals(ClassName.get(UrlType.class), this.locator.getPrimitiveType(PrimitiveDatatype.URL));
        assertEquals(ClassName.get(UuidType.class), this.locator.getPrimitiveType(PrimitiveDatatype.UUID));
    }

    @Test
    public void testGetPrimitiveTypeAllSupportedValuesArePresented() {
        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.INTEGER64) {
                continue;
            }
            final TypeName typeName = this.locator.getPrimitiveType(datatype);
            assertNotNull("Expected a type name for " + datatype, typeName);
            assertTrue(typeName instanceof ClassName);
            assertTrue(PrimitiveType.class.isAssignableFrom(((ClassName) typeName).rawClass()));
        }
    }

    @Test
    public void testGetPrimitiveTypeThrowsForUnsupportedType() {
        try {
            this.locator.getPrimitiveType(PrimitiveDatatype.INTEGER64);
            fail("Expected an IllegalArgumentException for INTEGER64.");
        } catch (final IllegalArgumentException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains(PrimitiveDatatype.INTEGER64.name()));
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("not supported"));
        }
    }

    // =====================================================================
    // isDerivedFromPrimitiveType
    // =====================================================================

    @Test
    public void testIsDerivedFromPrimitiveTypeForPrimitiveTypes() {
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)));
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(StringType.class)));
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(IntegerType.class)));
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(DecimalType.class)));
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(DateType.class)));
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(PositiveIntType.class)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeForComplexTypes() {
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(Address.class)));
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(CodeableConcept.class)));
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(Resource.class)));
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(Element.class)));
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(Narrative.class)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeForNonClassNames() {
        final TypeName parameterized =
                ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class);
        assertFalse(this.locator.isDerivedFromPrimitiveType(parameterized));
        assertFalse(this.locator.isDerivedFromPrimitiveType(ArrayTypeName.of(TypeName.BYTE)));
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeForUnresolvableClass() {
        final ClassName unknown = ClassName.get("org.hl7.fhir.r4.model", "ThisClassDoesNotExistAtAll");
        assertFalse(this.locator.isDerivedFromPrimitiveType(unknown));
    }

    // =====================================================================
    // determinePrimitiveType
    // =====================================================================

    @Test
    public void testDeterminePrimitiveTypeForStringLikeTypes() {
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(CanonicalType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(CodeType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(IdType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(MarkdownType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(OidType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(StringType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(TimeType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(UriType.class)));
        assertEquals(ClassName.get(String.class), this.determinePrimitiveType(ClassName.get(UuidType.class)));
    }

    @Test
    public void testDeterminePrimitiveTypeForNumericTypes() {
        assertEquals(TypeName.BOOLEAN, this.determinePrimitiveType(ClassName.get(BooleanType.class)));
        assertEquals(TypeName.INT, this.determinePrimitiveType(ClassName.get(IntegerType.class)));
        assertEquals(TypeName.INT, this.determinePrimitiveType(ClassName.get(UnsignedIntType.class)));
        assertEquals(TypeName.INT, this.determinePrimitiveType(ClassName.get(PositiveIntType.class)));
        assertEquals(ClassName.get(BigDecimal.class), this.determinePrimitiveType(ClassName.get(DecimalType.class)));
    }

    @Test
    public void testDeterminePrimitiveTypeForDateTypes() {
        assertEquals(ClassName.get(Date.class), this.determinePrimitiveType(ClassName.get(DateType.class)));
        assertEquals(ClassName.get(Date.class), this.determinePrimitiveType(ClassName.get(DateTimeType.class)));
        assertEquals(ClassName.get(Date.class), this.determinePrimitiveType(ClassName.get(InstantType.class)));
    }

    @Test
    public void testDeterminePrimitiveTypeForBase64Binary() {
        final Optional<TypeName> result = this.determinePrimitiveType(ClassName.get(Base64BinaryType.class));
        assertTrue(result.isPresent());
        assertEquals(ArrayTypeName.of(TypeName.BYTE), result.get());
    }

    @Test
    public void testDeterminePrimitiveTypeReturnsEmptyForNonPrimitives() {
        assertFalse(this.determinePrimitiveType(ClassName.get(Address.class)).isPresent());
        assertFalse(this.determinePrimitiveType(ClassName.get(Resource.class)).isPresent());
        assertFalse(this.determinePrimitiveType(ClassName.get(CodeableConcept.class)).isPresent());
        assertFalse(this.determinePrimitiveType(
                ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class)).isPresent());
    }

    private Optional<TypeName> determinePrimitiveType(final TypeName typeName) {
        return this.locator.determinePrimitiveType(typeName);
    }

    // =====================================================================
    // getBaseCastingMethod
    // =====================================================================

    @Test
    public void testGetBaseCastingMethodForComplexDatatypes() {
        assertEquals(Optional.of("castToAddress"), this.castOf(ClassName.get(Address.class)));
        assertEquals(Optional.of("castToAnnotation"), this.castOf(ClassName.get(Annotation.class)));
        assertEquals(Optional.of("castToAttachment"), this.castOf(ClassName.get(Attachment.class)));
        assertEquals(Optional.of("castToCodeableConcept"), this.castOf(ClassName.get(CodeableConcept.class)));
        assertEquals(Optional.of("castToCoding"), this.castOf(ClassName.get(Coding.class)));
        assertEquals(Optional.of("castToContactDetail"), this.castOf(ClassName.get(ContactDetail.class)));
        assertEquals(Optional.of("castToContactPoint"), this.castOf(ClassName.get(ContactPoint.class)));
        assertEquals(Optional.of("castToContributor"), this.castOf(ClassName.get(Contributor.class)));
        assertEquals(Optional.of("castToDataRequirement"), this.castOf(ClassName.get(DataRequirement.class)));
        assertEquals(Optional.of("castToDosage"), this.castOf(ClassName.get(Dosage.class)));
        assertEquals(Optional.of("castToDuration"), this.castOf(ClassName.get(Duration.class)));
        assertEquals(Optional.of("castToElementDefinition"), this.castOf(ClassName.get(ElementDefinition.class)));
        assertEquals(Optional.of("castToExpression"), this.castOf(ClassName.get(Expression.class)));
        assertEquals(Optional.of("castToExtension"), this.castOf(ClassName.get(Extension.class)));
        assertEquals(Optional.of("castToHumanName"), this.castOf(ClassName.get(HumanName.class)));
        assertEquals(Optional.of("castToIdentifier"), this.castOf(ClassName.get(Identifier.class)));
        assertEquals(Optional.of("castToMarketingStatus"), this.castOf(ClassName.get(MarketingStatus.class)));
        assertEquals(Optional.of("castToMeta"), this.castOf(ClassName.get(Meta.class)));
        assertEquals(Optional.of("castToMoney"), this.castOf(ClassName.get(Money.class)));
        assertEquals(Optional.of("castToNarrative"), this.castOf(ClassName.get(Narrative.class)));
        assertEquals(Optional.of("castToParameterDefinition"),
                this.castOf(ClassName.get(ParameterDefinition.class)));
        assertEquals(Optional.of("castToPeriod"), this.castOf(ClassName.get(Period.class)));
        assertEquals(Optional.of("castToPopulation"), this.castOf(ClassName.get(Population.class)));
        assertEquals(Optional.of("castToProdCharacteristic"), this.castOf(ClassName.get(ProdCharacteristic.class)));
        assertEquals(Optional.of("castToProductShelfLife"), this.castOf(ClassName.get(ProductShelfLife.class)));
        assertEquals(Optional.of("castToQuantity"), this.castOf(ClassName.get(Quantity.class)));
        assertEquals(Optional.of("castToRange"), this.castOf(ClassName.get(Range.class)));
        assertEquals(Optional.of("castToRatio"), this.castOf(ClassName.get(Ratio.class)));
        assertEquals(Optional.of("castToReference"), this.castOf(ClassName.get(Reference.class)));
        assertEquals(Optional.of("castToRelatedArtifact"), this.castOf(ClassName.get(RelatedArtifact.class)));
        assertEquals(Optional.of("castToSampledData"), this.castOf(ClassName.get(SampledData.class)));
        assertEquals(Optional.of("castToSignature"), this.castOf(ClassName.get(Signature.class)));
        assertEquals(Optional.of("castToSimpleQuantity"), this.castOf(ClassName.get(SimpleQuantity.class)));
        assertEquals(Optional.of("castToSubstanceAmount"), this.castOf(ClassName.get(SubstanceAmount.class)));
        assertEquals(Optional.of("castToTiming"), this.castOf(ClassName.get(Timing.class)));
        assertEquals(Optional.of("castToTriggerDefinition"), this.castOf(ClassName.get(TriggerDefinition.class)));
        assertEquals(Optional.of("castToUsageContext"), this.castOf(ClassName.get(UsageContext.class)));
        assertEquals(Optional.of("castToXhtml"), this.castOf(ClassName.get(XhtmlNode.class)));
    }

    @Test
    public void testGetBaseCastingMethodForPrimitiveTypes() {
        assertEquals(Optional.of("castToBase64Binary"), this.castOf(ClassName.get(Base64BinaryType.class)));
        assertEquals(Optional.of("castToBoolean"), this.castOf(ClassName.get(BooleanType.class)));
        assertEquals(Optional.of("castToCanonical"), this.castOf(ClassName.get(CanonicalType.class)));
        assertEquals(Optional.of("castToCode"), this.castOf(ClassName.get(CodeType.class)));
        assertEquals(Optional.of("castToDateTime"), this.castOf(ClassName.get(DateTimeType.class)));
        assertEquals(Optional.of("castToDate"), this.castOf(ClassName.get(DateType.class)));
        assertEquals(Optional.of("castToDecimal"), this.castOf(ClassName.get(DecimalType.class)));
        assertEquals(Optional.of("castToId"), this.castOf(ClassName.get(IdType.class)));
        assertEquals(Optional.of("castToInstant"), this.castOf(ClassName.get(InstantType.class)));
        assertEquals(Optional.of("castToInteger"), this.castOf(ClassName.get(IntegerType.class)));
        assertEquals(Optional.of("castToMarkdown"), this.castOf(ClassName.get(MarkdownType.class)));
        assertEquals(Optional.of("castToOid"), this.castOf(ClassName.get(OidType.class)));
        assertEquals(Optional.of("castToPositiveInt"), this.castOf(ClassName.get(PositiveIntType.class)));
        assertEquals(Optional.of("castToString"), this.castOf(ClassName.get(StringType.class)));
        assertEquals(Optional.of("castToTime"), this.castOf(ClassName.get(TimeType.class)));
        assertEquals(Optional.of("castToUnsignedInt"), this.castOf(ClassName.get(UnsignedIntType.class)));
        assertEquals(Optional.of("castToUri"), this.castOf(ClassName.get(UriType.class)));
        assertEquals(Optional.of("castToUrl"), this.castOf(ClassName.get(UrlType.class)));
    }

    @Test
    public void testGetBaseCastingMethodForSpecialTypes() {
        assertEquals(Optional.of("castToXhtmlString"), this.castOf(ClassName.get(String.class)));
        assertEquals(Optional.of("castToResource"), this.castOf(ClassName.get(Resource.class)));
        assertEquals(Optional.of("castToType"), this.castOf(ClassName.get(Type.class)));
    }

    @Test
    public void testGetBaseCastingMethodReturnsEmptyForUnknownTypes() {
        assertFalse(this.castOf(ClassName.get(BackboneElement.class)).isPresent());
        assertFalse(this.castOf(ClassName.get(Property.class)).isPresent());
        assertFalse(this.castOf(ClassName.get(Configuration.class)).isPresent());
        assertFalse(this.castOf(ParameterizedTypeName.get(Enumeration.class, Bundle.HTTPVerb.class)).isPresent());
        assertFalse(this.castOf(ArrayTypeName.of(TypeName.BYTE)).isPresent());
    }

    private Optional<String> castOf(final TypeName typeName) {
        return this.locator.getBaseCastingMethod(typeName);
    }
}
