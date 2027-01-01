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
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.ContactDetail;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Contributor;
import org.hl7.fhir.r4.model.DataRequirement;
import org.hl7.fhir.r4.model.Dosage;
import org.hl7.fhir.r4.model.Duration;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Expression;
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
import org.hl7.fhir.r4.model.UsageContext;
import org.hl7.fhir.utilities.xhtml.XhtmlNode;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FrameworkTypeLocatorR4Test {

    /** Minimal stub for IContextProvider – all methods return empty / default values. */
    private static class DummyContextProvider implements IContextProvider {
        @Override public Optional<Object> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(Object fhirVersion) {}
        @Override public Object newJsonParser() { return null; }
        @Override public Optional<Object> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<Object> getElementDefinition(Class<? extends Object> theElementType) { return Optional.empty(); }
        @Override public Optional<Object> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<Object> getResourceDefinition(Object theResource) { return Optional.empty(); }
    }

    private final FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4(new DummyContextProvider());

    /* --------------------------------------------------------------
     * Tests for the public mapping methods (determineType via getWiredImplementation)
     * -------------------------------------------------------------- */
    @Test
    public void testDetermineType_PrimitiveBoolean() throws URISyntaxException {
        URI uri = new URI("http://hl7.org/fhir/StructureDefinition/boolean");
        Optional<TypeName> opt = locator.determineType(uri);
        assertTrue(opt.isPresent());
        assertEquals(ClassName.get(BooleanType.class), opt.get());
    }

    @Test
    public void testDetermineType_FhirPathString() throws URISyntaxException {
        URI uri = new URI("http://hl7.org/fhirpath/System.String");
        Optional<TypeName> opt = locator.determineType(uri);
        assertTrue(opt.isPresent());
        assertEquals(ClassName.get(String.class), opt.get()); // STRING constant maps to java.lang.String
    }

    @Test
    public void testDetermineType_StructureDefinitionBackboneElement() throws URISyntaxException {
        URI uri = new URI("http://hl7.org/fhir/StructureDefinition/BackboneElement");
        Optional<TypeName> opt = locator.determineType(uri);
        assertTrue(opt.isPresent());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.BackboneElement.class), opt.get());
    }

    @Test
    public void testDetermineType_ValueSetAdministrativeGender() throws URISyntaxException {
        URI uri = new URI("http://hl7.org/fhir/ValueSet/administrative-gender");
        Optional<TypeName> opt = locator.determineType(uri);
        assertTrue(opt.isPresent());
        ParameterizedTypeName expected = ParameterizedTypeName.get(
                org.hl7.fhir.r4.model.Enumeration.class,
                org.hl7.fhir.r4.model.Enumerations.AdministrativeGender.class);
        assertEquals(expected, opt.get());
    }

    @Test
    public void testDetermineType_UnsupportedUri() throws URISyntaxException {
        URI uri = new URI("http://example.org/unknown");
        Optional<TypeName> opt = locator.determineType(uri);
        assertFalse(opt.isPresent());
    }

    /* --------------------------------------------------------------
     * Tests for getPrimitiveType – one test per enum value plus illegal case
     * -------------------------------------------------------------- */
    @Test
    public void testGetPrimitiveType_AllSupported() {
        assertEquals(ClassName.get(Base64BinaryType.class), locator.getPrimitiveType(PrimitiveDatatype.BASE64BINARY));
        assertEquals(ClassName.get(BooleanType.class), locator.getPrimitiveType(PrimitiveDatatype.BOOLEAN));
        assertEquals(ClassName.get(CanonicalType.class), locator.getPrimitiveType(PrimitiveDatatype.CANONICAL));
        assertEquals(ClassName.get(CodeType.class), locator.getPrimitiveType(PrimitiveDatatype.CODE));
        assertEquals(ClassName.get(DateType.class), locator.getPrimitiveType(PrimitiveDatatype.DATE));
        assertEquals(ClassName.get(DateTimeType.class), locator.getPrimitiveType(PrimitiveDatatype.DATETIME));
        assertEquals(ClassName.get(DecimalType.class), locator.getPrimitiveType(PrimitiveDatatype.DECIMAL));
        assertEquals(ClassName.get(IdType.class), locator.getPrimitiveType(PrimitiveDatatype.ID));
        assertEquals(ClassName.get(InstantType.class), locator.getPrimitiveType(PrimitiveDatatype.INSTANT));
        assertEquals(ClassName.get(IntegerType.class), locator.getPrimitiveType(PrimitiveDatatype.INTEGER));
        assertEquals(ClassName.get(MarkdownType.class), locator.getPrimitiveType(PrimitiveDatatype.MARKDOWN));
        assertEquals(ClassName.get(OidType.class), locator.getPrimitiveType(PrimitiveDatatype.OID));
        assertEquals(ClassName.get(PositiveIntType.class), locator.getPrimitiveType(PrimitiveDatatype.POSITIVEINT));
        assertEquals(ClassName.get(StringType.class), locator.getPrimitiveType(PrimitiveDatatype.STRING));
        assertEquals(ClassName.get(TimeType.class), locator.getPrimitiveType(PrimitiveDatatype.TIME));
        assertEquals(ClassName.get(UnsignedIntType.class), locator.getPrimitiveType(PrimitiveDatatype.UNSIGNEDINT));
        assertEquals(ClassName.get(UriType.class), locator.getPrimitiveType(PrimitiveDatatype.URI));
        assertEquals(ClassName.get(UrlType.class), locator.getPrimitiveType(PrimitiveDatatype.URL));
        assertEquals(ClassName.get(UuidType.class), locator.getPrimitiveType(PrimitiveDatatype.UUID));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPrimitiveType_Unsupported() {
        // PrimitiveDatatype.INTEGER64 is not handled in the switch – should throw
        locator.getPrimitiveType(PrimitiveDatatype.INTEGER64);
    }

    /* --------------------------------------------------------------
     * Simple getters – verify they return the expected ClassName instances
     * -------------------------------------------------------------- */
    @Test
    public void testSimpleGetters() {
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Configuration.class), locator.getConfigurationType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.BackboneElement.class), locator.getBackboneElementType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Extension.class), locator.getExtensionType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Base.class), locator.getBaseType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Type.class), locator.getGenericType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Coding.class), locator.getCodingType());
        assertEquals(ClassName.get(org.hl7.fhir.r4.model.Property.class), locator.getPropertyType());
    }

    /* --------------------------------------------------------------
     * isDerivedFromPrimitiveType – true for PrimitiveType subclasses, false otherwise
     * -------------------------------------------------------------- */
    @Test
    public void testIsDerivedFromPrimitiveType_Primitive() {
        // StringType extends PrimitiveType
        TypeName tn = ClassName.get(StringType.class);
        assertTrue(locator.isDerivedFromPrimitiveType(tn));
    }

    @Test
    public void testIsDerivedFromPrimitiveType_NonPrimitive() {
        // Address does NOT extend PrimitiveType
        TypeName tn = ClassName.get(Address.class);
        assertFalse(locator.isDerivedFromPrimitiveType(tn));
    }

    @Test
    public void testIsDerivedFromPrimitiveType_NotAClassName() {
        // An ArrayTypeName should immediately return false
        TypeName tn = ArrayTypeName.of(TypeName.INT);
        assertFalse(locator.isDerivedFromPrimitiveType(tn));
    }

    /* --------------------------------------------------------------
     * determinePrimitiveType – verify mapping for each known framework type
     * -------------------------------------------------------------- */
    @Test
    public void testDeterminePrimitiveType_Mappings() {
        assertEquals(Optional.of(ArrayTypeName.of(TypeName.BYTE)), locator.determinePrimitiveType(FrameworkTypeLocatorR4.BASE64_BINARY_TYPE));
        assertEquals(Optional.of(TypeName.BOOLEAN), locator.determinePrimitiveType(FrameworkTypeLocatorR4.BOOLEAN_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.CANONICAL_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.CODE_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.DATE), locator.determinePrimitiveType(FrameworkTypeLocatorR4.DATE_TIME_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.DATE), locator.determinePrimitiveType(FrameworkTypeLocatorR4.DATE_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.BIG_DECIMAL), locator.determinePrimitiveType(FrameworkTypeLocatorR4.DECIMAL_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.ID_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.DATE), locator.determinePrimitiveType(FrameworkTypeLocatorR4.INSTANT_TYPE));
        assertEquals(Optional.of(TypeName.INT), locator.determinePrimitiveType(FrameworkTypeLocatorR4.INTEGER_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.MARKDOWN_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.OID_TYPE));
        assertEquals(Optional.of(TypeName.INT), locator.determinePrimitiveType(FrameworkTypeLocatorR4.POSITIVE_INT_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.STRING_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.TIME_TYPE));
        assertEquals(Optional.of(TypeName.INT), locator.determinePrimitiveType(FrameworkTypeLocatorR4.UNSIGNED_INT_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.URI_TYPE));
        assertEquals(Optional.of(FrameworkTypeLocatorR4.STRING), locator.determinePrimitiveType(FrameworkTypeLocatorR4.UUID_TYPE));
    }

    @Test
    public void testDeterminePrimitiveType_Unmapped() {
        // Use a type that is not listed – e.g., ADDRESS
        assertEquals(Optional.empty(), locator.determinePrimitiveType(FrameworkTypeLocatorR4.ADDRESS));
    }

    /* --------------------------------------------------------------
     * getBaseCastingMethod – verify known mappings and unknown case
     * -------------------------------------------------------------- */
    @Test
    public void testGetBaseCastingMethod_Known() {
        assertEquals(Optional.of("castToAddress"), locator.getBaseCastingMethod(FrameworkTypeLocatorR4.ADDRESS));
        assertEquals(Optional.of("castToBoolean"), locator.getBaseCastingMethod(FrameworkTypeLocatorR4.BOOLEAN_TYPE));
        assertEquals(Optional.of("castToString"), locator.getBaseCastingMethod(FrameworkTypeLocatorR4.STRING_TYPE));
        assertEquals(Optional.of("castToXhtmlString"), locator.getBaseCastingMethod(FrameworkTypeLocatorR4.STRING));
    }

    @Test
    public void testGetBaseCastingMethod_Unknown() {
        // Use a type that is not in the long if‑else chain, e.g., BIG_DECIMAL
        assertEquals(Optional.empty(), locator.getBaseCastingMethod(FrameworkTypeLocatorR4.BIG_DECIMAL));
    }

    /* --------------------------------------------------------------
     * Additional sanity check: makeAbsoluteStructureDefinitionReference /
     * makeAbsoluteValueSetReference (inherited from base) – they delegate to
     * static prefixes, so simple URI concatenation is verified.
     * -------------------------------------------------------------- */
    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws URISyntaxException {
        URI result = locator.makeAbsoluteStructureDefinitionReference("Patient");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"), result);
    }

    @Test
    public void testMakeAbsoluteValueSetReference() throws URISyntaxException {
        URI result = locator.makeAbsoluteValueSetReference("administrative-gender");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "administrative-gender"), result);
    }
}
