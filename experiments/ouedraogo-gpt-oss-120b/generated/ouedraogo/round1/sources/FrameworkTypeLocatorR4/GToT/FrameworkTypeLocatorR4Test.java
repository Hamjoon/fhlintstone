package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Annotation;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeableConcept;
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
import org.hl7.fhir.r4.model.ProdCharacteristic;
import org.hl7.fhir.r4.model.ProductShelfLife;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Range;
import org.hl7.fhir.r4.model.Ratio;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.RelatedArtifact;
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
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.Configuration;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FrameworkTypeLocatorR4Test {

    /** Helper to create a locator with a mocked context provider. */
    private FrameworkTypeLocatorR4 createLocator() {
        IContextProvider mockProvider = Mockito.mock(IContextProvider.class);
        return new FrameworkTypeLocatorR4(mockProvider);
    }

    /* ----------------------------------------------------------------------
     * Tests for getPrimitiveType(PrimitiveDatatype)
     * ---------------------------------------------------------------------- */

    @Test
    public void getPrimitiveType_mapsAllSupportedEnums() {
        FrameworkTypeLocatorR4 locator = createLocator();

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
        assertEquals(ClassName.get(Identifier.class).nestedClass("IdType"),
                locator.getPrimitiveType(PrimitiveDatatype.ID)); // IdType is a subclass of Identifier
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
        assertEquals(ClassName.get(UriType.class),
                locator.getPrimitiveType(PrimitiveDatatype.URI));
        assertEquals(ClassName.get(UrlType.class),
                locator.getPrimitiveType(PrimitiveDatatype.URL));
        assertEquals(ClassName.get(UuidType.class),
                locator.getPrimitiveType(PrimitiveDatatype.UUID));
    }

    @Test(expected = IllegalArgumentException.class)
    public void getPrimitiveType_unsupportedEnum_throws() {
        FrameworkTypeLocatorR4 locator = createLocator();
        // INTEGER64 is not covered by the switch‑case, should trigger the default branch
        locator.getPrimitiveType(PrimitiveDatatype.INTEGER64);
    }

    /* ----------------------------------------------------------------------
     * Tests for simple accessor methods (returning constant TypeName)
     * ---------------------------------------------------------------------- */

    @Test
    public void accessorMethods_returnExpectedTypeNames() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertEquals(ClassName.get(Configuration.class), locator.getConfigurationType());
        // BACKBONE_ELEMENT is a private constant; we compare by class name equality
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.BackboneElement.class), locator.getBackboneElementType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Extension.class), locator.getExtensionType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Base.class), locator.getBaseType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Type.class), locator.getGenericType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Coding.class), locator.getCodingType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Property.class), locator.getPropertyType());
    }

    /* ----------------------------------------------------------------------
     * Tests for isDerivedFromPrimitiveType(TypeName)
     * ---------------------------------------------------------------------- */

    @Test
    public void isDerivedFromPrimitiveType_trueForPrimitiveSubclasses() {
        FrameworkTypeLocatorR4 locator = createLocator();

        // BooleanType extends PrimitiveType
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)));
        // StringType also extends PrimitiveType
        assertTrue(locator.isDerivedFromPrimitiveType(ClassName.get(StringType.class)));
    }

    @Test
    public void isDerivedFromPrimitiveType_falseForNonPrimitiveTypes() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertFalse(locator.isDerivedFromPrimitiveType(ClassName.get(Address.class)));
        assertFalse(locator.isDerivedFromPrimitiveType(TypeName.INT));
    }

    @Test
    public void isDerivedFromPrimitiveType_nullInput_returnsFalse() {
        FrameworkTypeLocatorR4 locator = createLocator();
        assertFalse(locator.isDerivedFromPrimitiveType(null));
    }

    /* ----------------------------------------------------------------------
     * Tests for determinePrimitiveType(TypeName)
     * ---------------------------------------------------------------------- */

    @Test
    public void determinePrimitiveType_mapsKnownFrameworkTypes() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertEquals(Optional.of(ArrayTypeName.of(TypeName.BYTE)),
                locator.determinePrimitiveType(ClassName.get(Base64BinaryType.class)));
        assertEquals(Optional.of(TypeName.BOOLEAN),
                locator.determinePrimitiveType(ClassName.get(BooleanType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(CanonicalType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(CodeType.class)));
        assertEquals(Optional.of(ClassName.get(java.util.Date.class)),
                locator.determinePrimitiveType(ClassName.get(DateTimeType.class)));
        assertEquals(Optional.of(ClassName.get(java.util.Date.class)),
                locator.determinePrimitiveType(ClassName.get(DateType.class)));
        assertEquals(Optional.of(ClassName.get(java.math.BigDecimal.class)),
                locator.determinePrimitiveType(ClassName.get(DecimalType.class)));
        assertEquals(Optional.of(TypeName.INT),
                locator.determinePrimitiveType(ClassName.get(IntegerType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(StringType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(UriType.class)));
        // ... additional mappings can be verified similarly
    }

    @Test
    public void determinePrimitiveType_unknownFrameworkType_returnsEmpty() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertEquals(Optional.empty(),
                locator.determinePrimitiveType(ClassName.get(Address.class)));
    }

    @Test
    public void determinePrimitiveType_nullInput_returnsEmpty() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertEquals(Optional.empty(),
                locator.determinePrimitiveType(null));
    }

    /* ----------------------------------------------------------------------
     * Tests for getBaseCastingMethod(TypeName)
     * ---------------------------------------------------------------------- */

    @Test
    public void getBaseCastingMethod_knownTarget_returnsMethodName() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertEquals(Optional.of("castToAddress"),
                locator.getBaseCastingMethod(ClassName.get(Address.class)));
        assertEquals(Optional.of("castToAnnotation"),
                locator.getBaseCastingMethod(ClassName.get(Annotation.class)));
        assertEquals(Optional.of("castToBoolean"),
                locator.getBaseCastingMethod(ClassName.get(BooleanType.class)));
        assertEquals(Optional.of("castToString"),
                locator.getBaseCastingMethod(ClassName.get(StringType.class)));
        assertEquals(Optional.of("castToXhtml"),
                locator.getBaseCastingMethod(ClassName.get(org.hl7.fhir.utilities.xhtml.XhtmlNode.class)));
    }

    @Test
    public void getBaseCastingMethod_unknownTarget_returnsEmpty() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertEquals(Optional.empty(),
                locator.getBaseCastingMethod(ClassName.get(java.util.Date.class)));
    }

    @Test
    public void getBaseCastingMethod_nullInput_returnsEmpty() {
        FrameworkTypeLocatorR4 locator = createLocator();

        assertEquals(Optional.empty(),
                locator.getBaseCastingMethod(null));
    }

    /* ----------------------------------------------------------------------
     * Tests for determineType(URI) – indirect test of getWiredImplementation()
     * ---------------------------------------------------------------------- */

    @Test
    public void determineType_knownStructureDefinition_returnsCorrectClass() throws URISyntaxException {
        FrameworkTypeLocatorR4 locator = createLocator();

        URI uri = new URI("http://hl7.org/fhir/StructureDefinition/boolean");
        Optional<TypeName> result = locator.determineType(uri);
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(BooleanType.class), result.get());
    }

    @Test
    public void determineType_knownValueSet_returnsParameterizedEnum() throws URISyntaxException {
        FrameworkTypeLocatorR4 locator = createLocator();

        URI uri = new URI("http://hl7.org/fhir/ValueSet/administrative-gender");
        Optional<TypeName> result = locator.determineType(uri);
        assertTrue(result.isPresent());

        // The expected type is ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class)
        // We cannot construct the exact instance without the library, but we can verify the raw type.
        TypeName tn = result.get();
        assertTrue(tn instanceof com.palantir.javapoet.ParameterizedTypeName);
        com.palantir.javapoet.ParameterizedTypeName ptn = (com.palantir.javapoet.ParameterizedTypeName) tn;
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Enumeration.class), ptn.rawType);
        assertThat(ptn.typeArguments, hasItem(ClassName.get(org.hl7.fhir.r4.model.Enumerations.AdministrativeGender.class)));
    }

    @Test
    public void determineType_unknownReference_returnsEmpty() throws URISyntaxException {
        FrameworkTypeLocatorR4 locator = createLocator();

        URI uri = new URI("http://hl7.org/fhir/StructureDefinition/unknown-type");
        Optional<TypeName> result = locator.determineType(uri);
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for makeAbsoluteStructureDefinitionReference & makeAbsoluteValueSetReference
     * (inherited from the base class – they just delegate to the base implementation)
     * ---------------------------------------------------------------------- */

    @Test
    public void makeAbsoluteStructureDefinitionReference_worksForRelativeReference() throws Exception {
        FrameworkTypeLocatorR4 locator = createLocator();

        URI result = locator.makeAbsoluteStructureDefinitionReference("StructureDefinition/Patient");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "StructureDefinition/Patient"), result);
    }

    @Test
    public void makeAbsoluteValueSetReference_worksForRelativeReference() throws Exception {
        FrameworkTypeLocatorR4 locator = createLocator();

        URI result = locator.makeAbsoluteValueSetReference("ValueSet/administrative-gender");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "ValueSet/administrative-gender"), result);
    }

    @Test(expected = URISyntaxException.class)
    public void makeAbsoluteStructureDefinitionReference_invalidUri_throws() throws Exception {
        FrameworkTypeLocatorR4 locator = createLocator();

        // This is not a valid relative URI for the helper method and should cause a URISyntaxException
        locator.makeAbsoluteStructureDefinitionReference("://bad_uri");
    }
}
