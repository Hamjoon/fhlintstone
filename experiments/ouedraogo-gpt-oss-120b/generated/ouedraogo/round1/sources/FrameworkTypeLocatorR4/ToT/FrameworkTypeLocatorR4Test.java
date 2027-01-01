package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FrameworkTypeLocatorR4Test {

    /** Simple stub implementation of {@link IContextProvider}. */
    private static class DummyContextProvider implements IContextProvider {
        @Override public Optional<FhirVersionEnum> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {}
        @Override public IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { return Optional.empty(); }
    }

    private FrameworkTypeLocatorR4 locator;

    @Before
    public void setUp() {
        locator = new FrameworkTypeLocatorR4(new DummyContextProvider());
    }

    /* ----------------------------------------------------------------------
     *  Tests for getWiredImplementation (the big switch on resource URI)
     * ---------------------------------------------------------------------- */
    @Test
    public void getWiredImplementation_knownPrimitive_boolean() {
        Optional<TypeName> result = invokeGetWiredImplementation(
                "http://hl7.org/fhir/StructureDefinition/boolean");
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(BooleanType.class), result.get());
    }

    @Test
    public void getWiredImplementation_knownValueSet_administrativeGender() {
        Optional<TypeName> result = invokeGetWiredImplementation(
                "http://hl7.org/fhir/ValueSet/administrative-gender");
        assertTrue(result.isPresent());
        // The expected type is ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class)
        assertThat(result.get().toString(),
                containsString("Enumeration<org.hl7.fhir.r4.model.Enumerations$AdministrativeGender>"));
    }

    @Test
    public void getWiredImplementation_unknownUri_returnsEmpty() {
        Optional<TypeName> result = invokeGetWiredImplementation(
                "http://hl7.org/fhir/StructureDefinition/unknown-type");
        assertFalse(result.isPresent());
    }

    /** Helper to call the protected method via reflection (JUnit 4 cannot access it directly). */
    private Optional<TypeName> invokeGetWiredImplementation(String uri) {
        try {
            java.lang.reflect.Method m = FrameworkTypeLocatorR4.class
                    .getDeclaredMethod("getWiredImplementation", String.class);
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            Optional<TypeName> opt = (Optional<TypeName>) m.invoke(locator, uri);
            return opt;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for getPrimitiveType
     * ---------------------------------------------------------------------- */
    @Test
    public void getPrimitiveType_allSupportedValues() {
        // map each enum constant to the expected ClassName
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
        assertEquals(ClassName.get(UriType.class),
                locator.getPrimitiveType(PrimitiveDatatype.URI));
        assertEquals(ClassName.get(UrlType.class),
                locator.getPrimitiveType(PrimitiveDatatype.URL));
        assertEquals(ClassName.get(UuidType.class),
                locator.getPrimitiveType(PrimitiveDatatype.UUID));
    }

    @Test(expected = IllegalArgumentException.class)
    public void getPrimitiveType_unsupportedEnum_throws() {
        // The enum does not contain a case for INTEGER64 – we pass a null to trigger the default branch.
        locator.getPrimitiveType(null);
    }

    /* ----------------------------------------------------------------------
     *  Simple getters – verify they return the exact constant defined in the class
     * ---------------------------------------------------------------------- */
    @Test
    public void getConfigurationType_returnsConfigurationClass() {
        assertEquals(ClassName.get(Configuration.class), locator.getConfigurationType());
    }

    @Test
    public void getBackboneElementType_returnsBackboneElementClass() {
        assertEquals(ClassName.get(BackboneElement.class), locator.getBackboneElementType());
    }

    @Test
    public void getExtensionType_returnsExtensionClass() {
        assertEquals(ClassName.get(Extension.class), locator.getExtensionType());
    }

    @Test
    public void getBaseType_returnsBaseClass() {
        assertEquals(ClassName.get(Base.class), locator.getBaseType());
    }

    @Test
    public void getGenericType_returnsTypeClass() {
        assertEquals(ClassName.get(Type.class), locator.getGenericType());
    }

    @Test
    public void getCodingType_returnsCodingClass() {
        assertEquals(ClassName.get(Coding.class), locator.getCodingType());
    }

    @Test
    public void getPropertyType_returnsPropertyClass() {
        assertEquals(ClassName.get(Property.class), locator.getPropertyType());
    }

    /* ----------------------------------------------------------------------
     *  Tests for isDerivedFromPrimitiveType
     * ---------------------------------------------------------------------- */
    @Test
    public void isDerivedFromPrimitiveType_primitiveSubclass_returnsTrue() {
        // BooleanType extends PrimitiveType
        TypeName booleanType = ClassName.get(BooleanType.class);
        assertTrue(locator.isDerivedFromPrimitiveType(booleanType));
    }

    @Test
    public void isDerivedFromPrimitiveType_nonPrimitive_returnsFalse() {
        // Address does NOT extend PrimitiveType
        TypeName address = ClassName.get(Address.class);
        assertFalse(locator.isDerivedFromPrimitiveType(address));
    }

    @Test
    public void isDerivedFromPrimitiveType_unknownClass_returnsFalse() {
        TypeName unknown = ClassName.get("com.example", "NonExistent");
        assertFalse(locator.isDerivedFromPrimitiveType(unknown));
    }

    @Test
    public void isDerivedFromPrimitiveType_nonClassName_returnsFalse() {
        // Passing a ParameterizedTypeName (which is not a ClassName) should yield false
        TypeName param = com.palantir.javapoet.ParameterizedTypeName.get(
                ClassName.get(Enumeration.class), ClassName.get(AdministrativeGender.class));
        assertFalse(locator.isDerivedFromPrimitiveType(param));
    }

    /* ----------------------------------------------------------------------
     *  Tests for determinePrimitiveType (framework -> JDK primitive/wrapper)
     * ---------------------------------------------------------------------- */
    @Test
    public void determinePrimitiveType_knownMappings() {
        assertEquals(Optional.of(ArrayTypeName.of(TypeName.BYTE)),
                locator.determinePrimitiveType(ClassName.get(Base64BinaryType.class)));
        assertEquals(Optional.of(TypeName.BOOLEAN),
                locator.determinePrimitiveType(ClassName.get(BooleanType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(CanonicalType.class)));
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(CodeType.class)));
        assertEquals(Optional.of(ClassName.get(Date.class)),
                locator.determinePrimitiveType(ClassName.get(DateTimeType.class)));
        assertEquals(Optional.of(ClassName.get(BigDecimal.class)),
                locator.determinePrimitiveType(ClassName.get(DecimalType.class)));
        assertEquals(Optional.of(TypeName.INT),
                locator.determinePrimitiveType(ClassName.get(IntegerType.class)));
        // a few more random checks
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(UriType.class)));
        assertEquals(Optional.of(TypeName.INT),
                locator.determinePrimitiveType(ClassName.get(UnsignedIntType.class)));
    }

    @Test
    public void determinePrimitiveType_unknownFrameworkType_returnsEmpty() {
        // e.g., Address is not a primitive mapping
        assertEquals(Optional.empty(),
                locator.determinePrimitiveType(ClassName.get(Address.class)));
    }

    /* ----------------------------------------------------------------------
     *  Tests for getBaseCastingMethod
     * ---------------------------------------------------------------------- */
    @Test
    public void getBaseCastingMethod_knownTarget_returnsMethodName() {
        assertEquals(Optional.of("castToBoolean"),
                locator.getBaseCastingMethod(ClassName.get(BooleanType.class)));
        assertEquals(Optional.of("castToAddress"),
                locator.getBaseCastingMethod(ClassName.get(Address.class)));
        assertEquals(Optional.of("castToString"),
                locator.getBaseCastingMethod(ClassName.get(StringType.class)));
    }

    @Test
    public void getBaseCastingMethod_unknownTarget_returnsEmpty() {
        // e.g., BigDecimal is not a FHIR base type
        assertEquals(Optional.empty(),
                locator.getBaseCastingMethod(ClassName.get(BigDecimal.class)));
    }

    /* ----------------------------------------------------------------------
     *  Tests for the URI helper methods inherited from FrameworkTypeLocatorBase
     * ---------------------------------------------------------------------- */
    @Test
    public void makeAbsoluteStructureDefinitionReference_prefixesCorrectly() throws URISyntaxException {
        // The base class defines HL7_STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/"
        // Using the public method through the concrete subclass.
        URI result = locator.makeAbsoluteStructureDefinitionReference("Patient");
        assertEquals(new URI("http://hl7.org/fhir/StructureDefinition/Patient"), result);
    }

    @Test
    public void makeAbsoluteValueSetReference_prefixesCorrectly() throws URISyntaxException {
        URI result = locator.makeAbsoluteValueSetReference("administrative-gender");
        assertEquals(new URI("http://hl7.org/fhir/ValueSet/administrative-gender"), result);
    }

    @Test(expected = URISyntaxException.class)
    public void makeAbsoluteStructureDefinitionReference_invalidReference_throws() throws URISyntaxException {
        // The method concatenates the prefix; a malformed reference leads to URISyntaxException.
        locator.makeAbsoluteStructureDefinitionReference("://bad_uri");
    }
}
