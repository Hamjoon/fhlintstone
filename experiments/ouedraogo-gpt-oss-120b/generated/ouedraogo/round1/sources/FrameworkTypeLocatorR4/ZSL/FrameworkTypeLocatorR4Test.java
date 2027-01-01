package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Annotation;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ContactDetail;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Contributor;
import org.hl7.fhir.r4.model.DataRequirement;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Dosage;
import org.hl7.fhir.r4.model.Duration;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Expression;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.MarketingStatus;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Money;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.ParameterDefinition;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.Population;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.ProdCharacteristic;
import org.hl7.fhir.r4.model.ProductShelfLife;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Range;
import org.hl7.fhir.r4.model.Ratio;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.RelatedArtifact;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.SampledData;
import org.hl7.fhir.r4.model.Signature;
import org.hl7.fhir.r4.model.SimpleQuantity;
import org.hl7.fhir.r4.model.SubstanceAmount;
import org.hl7.fhir.r4.model.Timing;
import org.hl7.fhir.r4.model.TriggerDefinition;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UsageContext;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.hl7.fhir.utilities.xhtml.XhtmlNode;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FrameworkTypeLocatorR4Test {

    /** Minimal stub implementation of {@link IContextProvider} – all methods return empty / default values. */
    private static class DummyContextProvider implements IContextProvider {
        @Override public Optional<?> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(Object fhirVersion) {}
        @Override public Object newJsonParser() { return null; }
        @Override public Optional<?> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<?> getElementDefinition(Class<? extends Object> theElementType) { return Optional.empty(); }
        @Override public Optional<?> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<?> getResourceDefinition(Object theResource) { return Optional.empty(); }
    }

    private final FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4(new DummyContextProvider());

    /* ----------------------------------------------------------------------
     * Tests for getPrimitiveType(PrimitiveDatatype)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetPrimitiveType_allSupported() {
        assertEquals(ClassName.get(Base64BinaryType.class),
                locator.getPrimitiveType(PrimitiveDatatype.BASE64BINARY));
        assertEquals(ClassName.get(BooleanType.class),
                locator.getPrimitiveType(PrimitiveDatatype.BOOLEAN));
        assertEquals(ClassName.get(CanonicalType.class),
                locator.getPrimitiveType(PrimitiveDatatype.CANONICAL));
        assertEquals(ClassName.get(CodeType.class),
                locator.getPrimitiveType(PrimitiveDatatype.CODE));
        assertEquals(ClassName.get(DateType.class),
                locator.getPrimitiveType(PrimitiveDatatype.DATE));
        assertEquals(ClassName.get(DateTimeType.class),
                locator.getPrimitiveType(PrimitiveDatatype.DATETIME));
        assertEquals(ClassName.get(DecimalType.class),
                locator.getPrimitiveType(PrimitiveDatatype.DECIMAL));
        assertEquals(ClassName.get(UriType.class),
                locator.getPrimitiveType(PrimitiveDatatype.URI));
        assertEquals(ClassName.get(UrlType.class),
                locator.getPrimitiveType(PrimitiveDatatype.URL));
        assertEquals(ClassName.get(IdType.class),
                locator.getPrimitiveType(PrimitiveDatatype.ID));
        assertEquals(ClassName.get(InstantType.class),
                locator.getPrimitiveType(PrimitiveDatatype.INSTANT));
        assertEquals(ClassName.get(IntegerType.class),
                locator.getPrimitiveType(PrimitiveDatatype.INTEGER));
        assertEquals(ClassName.get(MarkdownType.class),
                locator.getPrimitiveType(PrimitiveDatatype.MARKDOWN));
        assertEquals(ClassName.get(OidType.class),
                locator.getPrimitiveType(PrimitiveDatatype.OID));
        assertEquals(ClassName.get(PositiveIntType.class),
                locator.getPrimitiveType(PrimitiveDatatype.POSITIVEINT));
        assertEquals(ClassName.get(StringType.class),
                locator.getPrimitiveType(PrimitiveDatatype.STRING));
        assertEquals(ClassName.get(TimeType.class),
                locator.getPrimitiveType(PrimitiveDatatype.TIME));
        assertEquals(ClassName.get(UnsignedIntType.class),
                locator.getPrimitiveType(PrimitiveDatatype.UNSIGNEDINT));
        assertEquals(ClassName.get(UuidType.class),
                locator.getPrimitiveType(PrimitiveDatatype.UUID));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPrimitiveType_unsupportedThrows() {
        // INTEGER64 is not covered by the switch – should raise IllegalArgumentException
        locator.getPrimitiveType(PrimitiveDatatype.INTEGER64);
    }

    /* ----------------------------------------------------------------------
     * Tests for simple type getters
     * ---------------------------------------------------------------------- */
    @Test
    public void testSimpleTypeGetters() {
        assertEquals(ClassName.get(Configuration.class), locator.getConfigurationType());
        assertEquals(ClassName.get(BackboneElement.class), locator.getBackboneElementType());
        assertEquals(ClassName.get(Extension.class), locator.getExtensionType());
        assertEquals(ClassName.get(Base.class), locator.getBaseType());
        assertEquals(ClassName.get(Type.class), locator.getGenericType());
        assertEquals(ClassName.get(Coding.class), locator.getCodingType());
        assertEquals(ClassName.get(Property.class), locator.getPropertyType());
    }

    /* ----------------------------------------------------------------------
     * Tests for isDerivedFromPrimitiveType
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsDerivedFromPrimitiveType_true() {
        // BooleanType extends PrimitiveType – should be true
        TypeName tn = ClassName.get(BooleanType.class);
        assertTrue(locator.isDerivedFromPrimitiveType(tn));
    }

    @Test
    public void testIsDerivedFromPrimitiveType_false_nonPrimitive() {
        // Address does NOT extend PrimitiveType – should be false
        TypeName tn = ClassName.get(Address.class);
        assertFalse(locator.isDerivedFromPrimitiveType(tn));
    }

    @Test
    public void testIsDerivedFromPrimitiveType_false_notClassName() {
        // ParameterizedTypeName is not a ClassName – should be false
        TypeName tn = ParameterizedTypeName.get(ClassName.get(Enumeration.class), ClassName.get(AdministrativeGender.class));
        assertFalse(locator.isDerivedFromPrimitiveType(tn));
    }

    /* ----------------------------------------------------------------------
     * Tests for determinePrimitiveType
     * ---------------------------------------------------------------------- */
    @Test
    public void testDeterminePrimitiveType_mappings() {
        // BYTE array
        Optional<TypeName> opt = locator.determinePrimitiveType(ClassName.get(Base64BinaryType.class));
        assertTrue(opt.isPresent());
        assertEquals(ArrayTypeName.of(TypeName.BYTE), opt.get());

        // BOOLEAN
        assertEquals(Optional.of(TypeName.BOOLEAN),
                locator.determinePrimitiveType(ClassName.get(BooleanType.class)));

        // STRING (canonical, code, id, markdown, oid, string, time, uri, uuid)
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(CanonicalType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(CodeType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(IdType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(MarkdownType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(OidType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(StringType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(TimeType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(UriType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(UuidType.class)));

        // DATE (date, dateTime, instant)
        assertEquals(Optional.of(ClassName.get(Date.class)),
                locator.determinePrimitiveType(ClassName.get(DateType.class)));
        assertEquals(Optional.of(ClassName.get(Date.class)),
                locator.determinePrimitiveType(ClassName.get(DateTimeType.class)));
        assertEquals(Optional.of(ClassName.get(Date.class)),
                locator.determinePrimitiveType(ClassName.get(InstantType.class)));

        // BIG_DECIMAL
        assertEquals(Optional.of(ClassName.get(BigDecimal.class)),
                locator.determinePrimitiveType(ClassName.get(DecimalType.class)));

        // INT (integer, positiveInt, unsignedInt)
        assertEquals(Optional.of(TypeName.INT),
                locator.determinePrimitiveType(ClassName.get(IntegerType.class)));
        assertEquals(Optional.of(TypeName.INT),
                locator.determinePrimitiveType(ClassName.get(PositiveIntType.class)));
        assertEquals(Optional.of(TypeName.INT),
                locator.determinePrimitiveType(ClassName.get(UnsignedIntType.class)));
    }

    @Test
    public void testDeterminePrimitiveType_unknownReturnsEmpty() {
        // A type not listed – e.g., Address
        Optional<TypeName> result = locator.determinePrimitiveType(ClassName.get(Address.class));
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getBaseCastingMethod
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetBaseCastingMethod_knownMappings() {
        assertEquals(Optional.of("castToAddress"),
                locator.getBaseCastingMethod(ClassName.get(Address.class)));
        assertEquals(Optional.of("castToAnnotation"),
                locator.getBaseCastingMethod(ClassName.get(Annotation.class)));
        assertEquals(Optional.of("castToAttachment"),
                locator.getBaseCastingMethod(ClassName.get(Attachment.class)));
        assertEquals(Optional.of("castToBase64Binary"),
                locator.getBaseCastingMethod(ClassName.get(Base64BinaryType.class)));
        assertEquals(Optional.of("castToBoolean"),
                locator.getBaseCastingMethod(ClassName.get(BooleanType.class)));
        assertEquals(Optional.of("castToCanonical"),
                locator.getBaseCastingMethod(ClassName.get(CanonicalType.class)));
        assertEquals(Optional.of("castToCodeableConcept"),
                locator.getBaseCastingMethod(ClassName.get(CodeableConcept.class)));
        assertEquals(Optional.of("castToCode"),
                locator.getBaseCastingMethod(ClassName.get(CodeType.class)));
        assertEquals(Optional.of("castToCoding"),
                locator.getBaseCastingMethod(ClassName.get(Coding.class)));
        assertEquals(Optional.of("castToContactDetail"),
                locator.getBaseCastingMethod(ClassName.get(ContactDetail.class)));
        assertEquals(Optional.of("castToContactPoint"),
                locator.getBaseCastingMethod(ClassName.get(ContactPoint.class)));
        assertEquals(Optional.of("castToContributor"),
                locator.getBaseCastingMethod(ClassName.get(Contributor.class)));
        assertEquals(Optional.of("castToDataRequirement"),
                locator.getBaseCastingMethod(ClassName.get(DataRequirement.class)));
        assertEquals(Optional.of("castToDateTime"),
                locator.getBaseCastingMethod(ClassName.get(DateTimeType.class)));
        assertEquals(Optional.of("castToDate"),
                locator.getBaseCastingMethod(ClassName.get(DateType.class)));
        assertEquals(Optional.of("castToDecimal"),
                locator.getBaseCastingMethod(ClassName.get(DecimalType.class)));
        assertEquals(Optional.of("castToDosage"),
                locator.getBaseCastingMethod(ClassName.get(Dosage.class)));
        assertEquals(Optional.of("castToDuration"),
                locator.getBaseCastingMethod(ClassName.get(Duration.class)));
        assertEquals(Optional.of("castToElementDefinition"),
                locator.getBaseCastingMethod(ClassName.get(ElementDefinition.class)));
        assertEquals(Optional.of("castToExpression"),
                locator.getBaseCastingMethod(ClassName.get(Expression.class)));
        assertEquals(Optional.of("castToExtension"),
                locator.getBaseCastingMethod(ClassName.get(Extension.class)));
        assertEquals(Optional.of("castToHumanName"),
                locator.getBaseCastingMethod(ClassName.get(HumanName.class)));
        assertEquals(Optional.of("castToIdentifier"),
                locator.getBaseCastingMethod(ClassName.get(Identifier.class)));
        assertEquals(Optional.of("castToId"),
                locator.getBaseCastingMethod(ClassName.get(IdType.class)));
        assertEquals(Optional.of("castToInstant"),
                locator.getBaseCastingMethod(ClassName.get(InstantType.class)));
        assertEquals(Optional.of("castToInteger"),
                locator.getBaseCastingMethod(ClassName.get(IntegerType.class)));
        assertEquals(Optional.of("castToMarkdown"),
                locator.getBaseCastingMethod(ClassName.get(MarkdownType.class)));
        assertEquals(Optional.of("castToMarketingStatus"),
                locator.getBaseCastingMethod(ClassName.get(MarketingStatus.class)));
        assertEquals(Optional.of("castToMeta"),
                locator.getBaseCastingMethod(ClassName.get(Meta.class)));
        assertEquals(Optional.of("castToMoney"),
                locator.getBaseCastingMethod(ClassName.get(Money.class)));
        assertEquals(Optional.of("castToNarrative"),
                locator.getBaseCastingMethod(ClassName.get(Narrative.class)));
        assertEquals(Optional.of("castToOid"),
                locator.getBaseCastingMethod(ClassName.get(OidType.class)));
        assertEquals(Optional.of("castToParameterDefinition"),
                locator.getBaseCastingMethod(ClassName.get(ParameterDefinition.class)));
        assertEquals(Optional.of("castToPeriod"),
                locator.getBaseCastingMethod(ClassName.get(Period.class)));
        assertEquals(Optional.of("castToPopulation"),
                locator.getBaseCastingMethod(ClassName.get(Population.class)));
        assertEquals(Optional.of("castToPositiveInt"),
                locator.getBaseCastingMethod(ClassName.get(PositiveIntType.class)));
        assertEquals(Optional.of("castToProdCharacteristic"),
                locator.getBaseCastingMethod(ClassName.get(ProdCharacteristic.class)));
        assertEquals(Optional.of("castToProductShelfLife"),
                locator.getBaseCastingMethod(ClassName.get(ProductShelfLife.class)));
        assertEquals(Optional.of("castToQuantity"),
                locator.getBaseCastingMethod(ClassName.get(Quantity.class)));
        assertEquals(Optional.of("castToRange"),
                locator.getBaseCastingMethod(ClassName.get(Range.class)));
        assertEquals(Optional.of("castToRatio"),
                locator.getBaseCastingMethod(ClassName.get(Ratio.class)));
        assertEquals(Optional.of("castToReference"),
                locator.getBaseCastingMethod(ClassName.get(Reference.class)));
        assertEquals(Optional.of("castToRelatedArtifact"),
                locator.getBaseCastingMethod(ClassName.get(RelatedArtifact.class)));
        assertEquals(Optional.of("castToResource"),
                locator.getBaseCastingMethod(ClassName.get(Resource.class)));
        assertEquals(Optional.of("castToSampledData"),
                locator.getBaseCastingMethod(ClassName.get(SampledData.class)));
        assertEquals(Optional.of("castToSignature"),
                locator.getBaseCastingMethod(ClassName.get(Signature.class)));
        assertEquals(Optional.of("castToSimpleQuantity"),
                locator.getBaseCastingMethod(ClassName.get(SimpleQuantity.class)));
        assertEquals(Optional.of("castToXhtmlString"),
                locator.getBaseCastingMethod(ClassName.get(String.class)));
        assertEquals(Optional.of("castToString"),
                locator.getBaseCastingMethod(ClassName.get(StringType.class)));
        assertEquals(Optional.of("castToSubstanceAmount"),
                locator.getBaseCastingMethod(ClassName.get(SubstanceAmount.class)));
        assertEquals(Optional.of("castToTime"),
                locator.getBaseCastingMethod(ClassName.get(TimeType.class)));
        assertEquals(Optional.of("castToTiming"),
                locator.getBaseCastingMethod(ClassName.get(Timing.class)));
        assertEquals(Optional.of("castToTriggerDefinition"),
                locator.getBaseCastingMethod(ClassName.get(TriggerDefinition.class)));
        assertEquals(Optional.of("castToType"),
                locator.getBaseCastingMethod(ClassName.get(Type.class)));
        assertEquals(Optional.of("castToUnsignedInt"),
                locator.getBaseCastingMethod(ClassName.get(UnsignedIntType.class)));
        assertEquals(Optional.of("castToUri"),
                locator.getBaseCastingMethod(ClassName.get(UriType.class)));
        assertEquals(Optional.of("castToUrl"),
                locator.getBaseCastingMethod(ClassName.get(UrlType.class)));
        assertEquals(Optional.of("castToUsageContext"),
                locator.getBaseCastingMethod(ClassName.get(UsageContext.class)));
        assertEquals(Optional.of("castToXhtml"),
                locator.getBaseCastingMethod(ClassName.get(XhtmlNode.class)));
    }

    @Test
    public void testGetBaseCastingMethod_unknownReturnsEmpty() {
        // A type not covered – e.g., Configuration
        Optional<String> result = locator.getBaseCastingMethod(ClassName.get(Configuration.class));
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for the protected getWiredImplementation method via reflection.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetWiredImplementation_knownUris() throws Exception {
        java.lang.reflect.Method method = FrameworkTypeLocatorR4.class
                .getDeclaredMethod("getWiredImplementation", String.class);
        method.setAccessible(true);

        // Boolean primitive
        Optional<TypeName> bool = (Optional<TypeName>) method.invoke(locator,
                "http://hl7.org/fhir/StructureDefinition/boolean");
        assertTrue(bool.isPresent());
        assertEquals(ClassName.get(BooleanType.class), bool.get());

        // FHIRPath Boolean
        Optional<TypeName> fhirPathBool = (Optional<TypeName>) method.invoke(locator,
                "http://hl7.org/fhirpath/System.Boolean");
        assertTrue(fhirPathBool.isPresent());
        assertEquals(ClassName.get(BooleanType.class), fhirPathBool.get());

        // ValueSet example (administrative gender)
        Optional<TypeName> enumGender = (Optional<TypeName>) method.invoke(locator,
                "http://hl7.org/fhir/ValueSet/administrative-gender");
        assertTrue(enumGender.isPresent());
        TypeName expected = ParameterizedTypeName.get(
                ClassName.get(Enumeration.class), ClassName.get(AdministrativeGender.class));
        assertEquals(expected, enumGender.get());
    }

    @Test
    public void testGetWiredImplementation_unknownUriReturnsEmpty() throws Exception {
        java.lang.reflect.Method method = FrameworkTypeLocatorR4.class
                .getDeclaredMethod("getWiredImplementation", String.class);
        method.setAccessible(true);

        Optional<TypeName> result = (Optional<TypeName>) method.invoke(locator,
                "http://example.org/unknown");
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Simple sanity test for makeAbsoluteStructureDefinitionReference / makeAbsoluteValueSetReference
     * (these are implemented in the base class, but we can verify they work with a plain string).
     * ---------------------------------------------------------------------- */
    @Test
    public void testMakeAbsoluteReferences() throws URISyntaxException {
        // Relative reference – the base prefix constants are defined in the base class.
        URI structUri = locator.makeAbsoluteStructureDefinitionReference("StructureDefinition/Patient");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "StructureDefinition/Patient"), structUri);

        URI vsUri = locator.makeAbsoluteValueSetReference("ValueSet/administrative-gender");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "ValueSet/administrative-gender"), vsUri);
    }
}
