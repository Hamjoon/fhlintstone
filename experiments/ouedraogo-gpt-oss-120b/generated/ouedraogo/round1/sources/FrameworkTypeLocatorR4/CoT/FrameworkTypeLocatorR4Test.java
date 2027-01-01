package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class FrameworkTypeLocatorR4Test {

    /** Minimal stub for {@link IContextProvider} – only the methods used by the constructor are needed. */
    private static class DummyContextProvider implements IContextProvider {
        @Override public Optional<FhirVersionEnum> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {}
        @Override public IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { return Optional.empty(); }
    }

    private final FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4(new DummyContextProvider());

    /* -------------------------------------------------
     *  Tests for getPrimitiveType(PrimitiveDatatype)
     * ------------------------------------------------- */

    @Test
    public void testGetPrimitiveType_allSupportedValues() {
        assertEquals(ClassName.get(BooleanType.class), locator.getPrimitiveType(PrimitiveDatatype.BOOLEAN));
        assertEquals(ClassName.get(IntegerType.class), locator.getPrimitiveType(PrimitiveDatatype.INTEGER));
        assertEquals(ClassName.get(StringType.class), locator.getPrimitiveType(PrimitiveDatatype.STRING));
        assertEquals(ClassName.get(DecimalType.class), locator.getPrimitiveType(PrimitiveDatatype.DECIMAL));
        assertEquals(ClassName.get(UriType.class), locator.getPrimitiveType(PrimitiveDatatype.URI));
        assertEquals(ClassName.get(UrlType.class), locator.getPrimitiveType(PrimitiveDatatype.URL));
        assertEquals(ClassName.get(CanonicalType.class), locator.getPrimitiveType(PrimitiveDatatype.CANONICAL));
        assertEquals(ClassName.get(Base64BinaryType.class), locator.getPrimitiveType(PrimitiveDatatype.BASE64BINARY));
        assertEquals(ClassName.get(InstantType.class), locator.getPrimitiveType(PrimitiveDatatype.INSTANT));
        assertEquals(ClassName.get(DateType.class), locator.getPrimitiveType(PrimitiveDatatype.DATE));
        assertEquals(ClassName.get(DateTimeType.class), locator.getPrimitiveType(PrimitiveDatatype.DATETIME));
        assertEquals(ClassName.get(TimeType.class), locator.getPrimitiveType(PrimitiveDatatype.TIME));
        assertEquals(ClassName.get(CodeType.class), locator.getPrimitiveType(PrimitiveDatatype.CODE));
        assertEquals(ClassName.get(OidType.class), locator.getPrimitiveType(PrimitiveDatatype.OID));
        assertEquals(ClassName.get(IdType.class), locator.getPrimitiveType(PrimitiveDatatype.ID));
        assertEquals(ClassName.get(MarkdownType.class), locator.getPrimitiveType(PrimitiveDatatype.MARKDOWN));
        assertEquals(ClassName.get(UnsignedIntType.class), locator.getPrimitiveType(PrimitiveDatatype.UNSIGNEDINT));
        assertEquals(ClassName.get(PositiveIntType.class), locator.getPrimitiveType(PrimitiveDatatype.POSITIVEINT));
        assertEquals(ClassName.get(UuidType.class), locator.getPrimitiveType(PrimitiveDatatype.UUID));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPrimitiveType_unsupportedEnumThrows() {
        // INTEGER64 is not handled by the switch‑statement -> should throw
        locator.getPrimitiveType(PrimitiveDatatype.INTEGER64);
    }

    @Test(expected = NullPointerException.class)
    public void testGetPrimitiveType_nullArgumentThrowsNPE() {
        locator.getPrimitiveType(null);
    }

    /* -------------------------------------------------
     *  Tests for simple getters (no logic)
     * ------------------------------------------------- */

    @Test
    public void testGetConfigurationType() {
        assertEquals(ClassName.get(Configuration.class), locator.getConfigurationType());
    }

    @Test
    public void testGetBackboneElementType() {
        assertEquals(ClassName.get(BackboneElement.class), locator.getBackboneElementType());
    }

    @Test
    public void testGetExtensionType() {
        assertEquals(ClassName.get(Extension.class), locator.getExtensionType());
    }

    @Test
    public void testGetBaseType() {
        assertEquals(ClassName.get(Base.class), locator.getBaseType());
    }

    @Test
    public void testGetGenericType() {
        assertEquals(ClassName.get(Type.class), locator.getGenericType());
    }

    @Test
    public void testGetCodingType() {
        assertEquals(ClassName.get(Coding.class), locator.getCodingType());
    }

    @Test
    public void testGetPropertyType() {
        assertEquals(ClassName.get(Property.class), locator.getPropertyType());
    }

    /* -------------------------------------------------
     *  Tests for isDerivedFromPrimitiveType(TypeName)
     * ------------------------------------------------- */

    @Test
    public void testIsDerivedFromPrimitiveType_trueForPrimitive() {
        TypeName booleanType = ClassName.get(BooleanType.class);
        assertTrue(locator.isDerivedFromPrimitiveType(booleanType));
    }

    @Test
    public void testIsDerivedFromPrimitiveType_falseForNonPrimitive() {
        TypeName addressType = ClassName.get(Address.class);
        assertFalse(locator.isDerivedFromPrimitiveType(addressType));
    }

    @Test
    public void testIsDerivedFromPrimitiveType_falseForUnresolvableClass() {
        // Create a ClassName that does not exist
        TypeName bogus = ClassName.get("com.example", "NonExistent");
        assertFalse(locator.isDerivedFromPrimitiveType(bogus));
    }

    @Test
    public void testIsDerivedFromPrimitiveType_nullArgumentReturnsFalse() {
        assertFalse(locator.isDerivedFromPrimitiveType(null));
    }

    /* -------------------------------------------------
     *  Tests for determinePrimitiveType(TypeName)
     * ------------------------------------------------- */

    @Test
    public void testDeterminePrimitiveType_knownMappings() {
        // BooleanType -> primitive boolean
        assertEquals(Optional.of(TypeName.BOOLEAN),
                locator.determinePrimitiveType(ClassName.get(BooleanType.class)));

        // IntegerType -> primitive int
        assertEquals(Optional.of(TypeName.INT),
                locator.determinePrimitiveType(ClassName.get(IntegerType.class)));

        // DecimalType -> java.math.BigDecimal
        assertEquals(Optional.of(ClassName.get(BigDecimal.class)),
                locator.determinePrimitiveType(ClassName.get(DecimalType.class)));

        // DateTimeType -> java.util.Date
        assertEquals(Optional.of(ClassName.get(Date.class)),
                locator.determinePrimitiveType(ClassName.get(DateTimeType.class)));

        // StringType -> java.lang.String
        assertEquals(Optional.of(ClassName.get(String.class)),
                locator.determinePrimitiveType(ClassName.get(StringType.class)));

        // Base64BinaryType -> byte[]
        assertEquals(Optional.of(ArrayTypeName.of(TypeName.BYTE)),
                locator.determinePrimitiveType(ClassName.get(Base64BinaryType.class)));
    }

    @Test
    public void testDeterminePrimitiveType_unknownReturnsEmpty() {
        // Use a type that is not in the mapping, e.g., Address
        assertEquals(Optional.empty(),
                locator.determinePrimitiveType(ClassName.get(Address.class)));
    }

    @Test
    public void testDeterminePrimitiveType_nullArgumentReturnsEmpty() {
        assertEquals(Optional.empty(), locator.determinePrimitiveType(null));
    }

    /* -------------------------------------------------
     *  Tests for getBaseCastingMethod(TypeName)
     * ------------------------------------------------- */

    @Test
    public void testGetBaseCastingMethod_knownTypes() {
        assertEquals(Optional.of("castToAddress"),
                locator.getBaseCastingMethod(ClassName.get(Address.class)));
        assertEquals(Optional.of("castToAnnotation"),
                locator.getBaseCastingMethod(ClassName.get(Annotation.class)));
        assertEquals(Optional.of("castToBoolean"),
                locator.getBaseCastingMethod(ClassName.get(BooleanType.class)));
        assertEquals(Optional.of("castToString"),
                locator.getBaseCastingMethod(ClassName.get(StringType.class)));
        assertEquals(Optional.of("castToXhtmlString"),
                locator.getBaseCastingMethod(ClassName.get(String.class)));
    }

    @Test
    public void testGetBaseCastingMethod_unknownReturnsEmpty() {
        // Use a type that is not listed, e.g., Bundle
        assertEquals(Optional.empty(),
                locator.getBaseCastingMethod(ClassName.get(org.hl7.fhir.r4.model.Bundle.class)));
    }

    @Test
    public void testGetBaseCastingMethod_nullArgumentReturnsEmpty() {
        assertEquals(Optional.empty(), locator.getBaseCastingMethod(null));
    }

    /* -------------------------------------------------
     *  Edge‑case tests for the constructor and inherited methods
     * ------------------------------------------------- */

    @Test
    public void testConstructor_acceptsNonNullContextProvider() {
        FrameworkTypeLocatorR4 loc = new FrameworkTypeLocatorR4(new DummyContextProvider());
        assertNotNull(loc);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullContextProviderThrows() {
        new FrameworkTypeLocatorR4(null);
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReference_handlesValidReference() throws URISyntaxException {
        // The base implementation lives in FrameworkTypeLocatorBase.
        // Verify that the method does not throw for a well‑formed reference.
        java.net.URI uri = locator.makeAbsoluteStructureDefinitionReference("http://hl7.org/fhir/StructureDefinition/Patient");
        assertThat(uri.toString(), Matchers.endsWith("/StructureDefinition/Patient"));
    }

    @Test(expected = URISyntaxException.class)
    public void testMakeAbsoluteStructureDefinitionReference_invalidReferenceThrows() throws URISyntaxException {
        locator.makeAbsoluteStructureDefinitionReference("not a valid uri");
    }
}
