
/*
 * Fhlintstone FHIR implementation generator
 *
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
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.DateType;
import org.hl7.fhir.r5.model.DecimalType;
import org.hl7.fhir.r5.model.IdType;
import org.hl7.fhir.r5.model.InstantType;
import org.hl7.fhir.r5.model.Integer64Type;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.MarkdownType;
import org.hl7.fhir.r5.model.OidType;
import org.hl7.fhir.r5.model.PositiveIntType;
import org.hl7.fhir.r5.model.PrimitiveType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.TimeType;
import org.hl7.fhir.r5.model.UnsignedIntType;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.UrlType;
import org.hl7.fhir.r5.model.UuidType;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test suite for {@link PrimitiveTypeAccessorR5}.
 *
 * <p>Only the published API is exercised: the accessor is built from real HAPI R5 primitive
 * objects, the cache collaborator is a trivial no-op fixture (mocking library interfaces is
 * forbidden) and {@link StringifiedValue} is asserted through the presence/absence of the
 * returned {@link Optional} plus its published {@code toString()}.</p>
 */
public class PrimitiveTypeAccessorR5Test {

    /** The accessor merely keeps a reference to its cache, so a no-op instance is sufficient. */
    private static final IAccessorCache CACHE = new NoOpAccessorCache();

    // -----------------------------------------------------------------------------------------
    // fixtures / helpers
    // -----------------------------------------------------------------------------------------

    /** Minimal, behaviour neutral {@link IAccessorCache} fixture. */
    private static final class NoOpAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private static <T> PrimitiveTypeAccessorR5<T> accessorFor(PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR5<>(CACHE, type);
    }

    /**
     * Assigns a primitive value without binding the test to the generic value type of the
     * concrete FHIR type (keeps the suite independent of the release specific type parameter).
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void assignValue(PrimitiveType type, Object value) {
        type.setValue(value);
    }

    private static void assertStringifiedValueIsPresent(PrimitiveType<?> type)
            throws UnsupportedTypeException {
        Optional<StringifiedValue> result = accessorFor(type).getStringifiedValue();
        assertTrue("expected a StringifiedValue for " + type.getClass().getSimpleName(),
                result.isPresent());
        assertNotNull("expected a rendered StringifiedValue", result.get().toString());
    }

    private static void assertStringifiedValueIsAbsent(PrimitiveType<?> type)
            throws UnsupportedTypeException {
        Optional<StringifiedValue> result = accessorFor(type).getStringifiedValue();
        assertFalse("expected an empty Optional for " + type.getClass().getSimpleName(),
                result.isPresent());
    }

    private static void assertStringifiedValueThrows(PrimitiveType<?> type)
            throws UnsupportedTypeException {
        try {
            accessorFor(type).getStringifiedValue();
            fail("expected an UnsupportedTypeException for " + type.getClass().getSimpleName());
        } catch (UnsupportedTypeException expected) {
            assertNotNull(expected.toString());
            assertTrue("UnsupportedTypeException must be unchecked",
                    expected instanceof RuntimeException);
        }
    }

    // -----------------------------------------------------------------------------------------
    // constructor
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorWrapsTheGivenPrimitiveType() {
        StringType stringType = new StringType();
        stringType.setValue("wrapped");

        PrimitiveTypeAccessorR5<String> accessor = accessorFor(stringType);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
    }

    // -----------------------------------------------------------------------------------------
    // isType(PrimitiveDatatype)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testIsTypeRecognisesTheMatchingDatatypeOfStringType() {
        PrimitiveTypeAccessorR5<String> accessor = accessorFor(new StringType("some text"));

        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsTypeCoversEverySupportedPrimitiveDatatype() {
        assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
        assertTrue(accessorFor(new BooleanType()).isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(accessorFor(new CanonicalType()).isType(PrimitiveDatatype.CANONICAL));
        assertTrue(accessorFor(new CodeType()).isType(PrimitiveDatatype.CODE));
        assertTrue(accessorFor(new DateType()).isType(PrimitiveDatatype.DATE));
        assertTrue(accessorFor(new DateTimeType()).isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessorFor(new DecimalType()).isType(PrimitiveDatatype.DECIMAL));
        assertTrue(accessorFor(new IdType()).isType(PrimitiveDatatype.ID));
        assertTrue(accessorFor(new InstantType()).isType(PrimitiveDatatype.INSTANT));
        assertTrue(accessorFor(new Integer64Type()).isType(PrimitiveDatatype.INTEGER64));
        assertTrue(accessorFor(new IntegerType()).isType(PrimitiveDatatype.INTEGER));
        assertTrue(accessorFor(new MarkdownType()).isType(PrimitiveDatatype.MARKDOWN));
        assertTrue(accessorFor(new OidType()).isType(PrimitiveDatatype.OID));
        assertTrue(accessorFor(new PositiveIntType()).isType(PrimitiveDatatype.POSITIVEINT));
        assertTrue(accessorFor(new StringType()).isType(PrimitiveDatatype.STRING));
        assertTrue(accessorFor(new TimeType()).isType(PrimitiveDatatype.TIME));
        assertTrue(accessorFor(new UnsignedIntType()).isType(PrimitiveDatatype.UNSIGNEDINT));
        assertTrue(accessorFor(new UriType()).isType(PrimitiveDatatype.URI));
        assertTrue(accessorFor(new UrlType()).isType(PrimitiveDatatype.URL));
        assertTrue(accessorFor(new UuidType()).isType(PrimitiveDatatype.UUID));
    }

    @Test
    public void testIsTypeRejectsUnrelatedDatatypes() {
        PrimitiveTypeAccessorR5<String> accessor = accessorFor(new StringType("plain text"));

        assertFalse(accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessor.isType(PrimitiveDatatype.CODE));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.DECIMAL));
        assertFalse(accessor.isType(PrimitiveDatatype.UUID));
        assertFalse(accessor.isType(PrimitiveDatatype.BASE64BINARY));
    }

    @Test
    public void testIsTypeDistinguishesTheIntegralTypes() {
        PrimitiveTypeAccessorR5<Integer> accessor = accessorFor(new IntegerType());

        assertTrue(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.DECIMAL));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER64));
        assertFalse(accessor.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(accessor.isType(PrimitiveDatatype.UNSIGNEDINT));
    }

    @Test
    public void testIsTypeOfBooleanType() {
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.TRUE);

        PrimitiveTypeAccessorR5<Boolean> accessor = accessorFor(booleanType);

        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }

    @Test(expected = NullPointerException.class)
    public void testIsTypeWithNullDatatypeThrowsNullPointerException() {
        accessorFor(new StringType("text")).isType(null);
    }

    // -----------------------------------------------------------------------------------------
    // getStringifiedValue()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetStringifiedValueIsEmptyForAnEmptyStringType() throws UnsupportedTypeException {
        assertStringifiedValueIsAbsent(new StringType());
    }

    @Test
    public void testGetStringifiedValueIsEmptyForAnEmptyStringValue() throws UnsupportedTypeException {
        StringType stringType = new StringType();
        stringType.setValue("");

        assertStringifiedValueIsAbsent(stringType);
    }

    @Test
    public void testGetStringifiedValueIsEmptyForEmptyNumericAndBooleanTypes()
            throws UnsupportedTypeException {
        assertStringifiedValueIsAbsent(new IntegerType());
        assertStringifiedValueIsAbsent(new DecimalType());
        assertStringifiedValueIsAbsent(new BooleanType());
    }

    @Test
    public void testGetStringifiedValueIsShortCircuitedForEmptyDateLikeTypes()
            throws UnsupportedTypeException {
        // the isEmpty() guard is evaluated before the type switch, therefore no exception
        assertStringifiedValueIsAbsent(new DateType());
        assertStringifiedValueIsAbsent(new DateTimeType());
        assertStringifiedValueIsAbsent(new TimeType());
        assertStringifiedValueIsAbsent(new InstantType());
        assertStringifiedValueIsAbsent(new Base64BinaryType());
    }

    @Test
    public void testGetStringifiedValueForStringType() throws UnsupportedTypeException {
        StringType stringType = new StringType();
        stringType.setValue("Hello world");

        Optional<StringifiedValue> result = accessorFor(stringType).getStringifiedValue();

        assertTrue(result.isPresent());
        assertNotNull(result.get().toString());
    }

    @Test
    public void testGetStringifiedValueForBooleanType() throws UnsupportedTypeException {
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.FALSE);

        Optional<StringifiedValue> result = accessorFor(booleanType).getStringifiedValue();

        assertTrue(result.isPresent());
        assertNotNull(result.get().toString());
    }

    @Test
    public void testGetStringifiedValueIsSupportedForAllStringifiableDatatypes()
            throws UnsupportedTypeException {
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.TRUE);
        assertStringifiedValueIsPresent(booleanType);

        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("StructureDefinition/example");
        assertStringifiedValueIsPresent(canonicalType);

        CodeType codeType = new CodeType();
        codeType.setValue("active");
        assertStringifiedValueIsPresent(codeType);

        DecimalType decimalType = new DecimalType();
        decimalType.setValue(new BigDecimal("3.1415"));
        assertStringifiedValueIsPresent(decimalType);

        IdType idType = new IdType();
        idType.setValue("Patient/123");
        assertStringifiedValueIsPresent(idType);

        MarkdownType markdownType = new MarkdownType();
        markdownType.setValue("**bold**");
        assertStringifiedValueIsPresent(markdownType);

        OidType oidType = new OidType();
        oidType.setValue("1.2.276.0.76.11.999");
        assertStringifiedValueIsPresent(oidType);

        PositiveIntType positiveIntType = new PositiveIntType();
        positiveIntType.setValue(42);
        assertStringifiedValueIsPresent(positiveIntType);

        UnsignedIntType unsignedIntType = new UnsignedIntType();
        unsignedIntType.setValue(7);
        assertStringifiedValueIsPresent(unsignedIntType);

        UrlType urlType = new UrlType();
        urlType.setValue("https://example.org/fhir/Patient/123");
        assertStringifiedValueIsPresent(urlType);

        UuidType uuidType = new UuidType();
        uuidType.setValue("5f4dcc3b5aa765d61d8327deb882cf99");
        assertStringifiedValueIsPresent(uuidType);

        StringType stringType = new StringType();
        stringType.setValue("plain text");
        assertStringifiedValueIsPresent(stringType);

        Integer64Type integer64Type = new Integer64Type();
        assignValue(integer64Type, Long.valueOf(9007199254740993L));
        assertStringifiedValueIsPresent(integer64Type);

        IntegerType integerType = new IntegerType();
        integerType.setValue(-17);
        assertStringifiedValueIsPresent(integerType);

        UriType uriType = new UriType();
        uriType.setValue("https://example.org/fhir");
        assertStringifiedValueIsPresent(uriType);
    }

    @Test
    public void testGetStringifiedValueHandlesBoundaryValues() throws UnsupportedTypeException {
        IntegerType minValue = new IntegerType();
        minValue.setValue(Integer.MIN_VALUE);
        assertStringifiedValueIsPresent(minValue);

        PositiveIntType smallestPositiveInt = new PositiveIntType();
        smallestPositiveInt.setValue(1);
        assertStringifiedValueIsPresent(smallestPositiveInt);

        UnsignedIntType zero = new UnsignedIntType();
        zero.setValue(0);
        assertStringifiedValueIsPresent(zero);

        DecimalType tinyNegative = new DecimalType();
        tinyNegative.setValue(new BigDecimal("-0.0001"));
        assertStringifiedValueIsPresent(tinyNegative);
    }

    @Test
    public void testGetStringifiedValueHandlesSpecialCharacters() throws UnsupportedTypeException {
        StringType stringType = new StringType();
        stringType.setValue("\u00dcn\u00efc\u00f6d\u00e9 \"\u00e4\" \\ \u2013 <>&");

        assertStringifiedValueIsPresent(stringType);
    }

    @Test
    public void testGetStringifiedValueReflectsValuesAssignedAfterConstruction()
            throws UnsupportedTypeException {
        StringType stringType = new StringType();
        PrimitiveTypeAccessorR5<String> accessor = accessorFor(stringType);

        assertFalse(accessor.getStringifiedValue().isPresent());

        stringType.setValue("assigned later");

        assertTrue(accessor.getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueIsIdempotent() throws UnsupportedTypeException {
        StringType stringType = new StringType();
        stringType.setValue("stable");
        PrimitiveTypeAccessorR5<String> accessor = accessorFor(stringType);

        Optional<StringifiedValue> first = accessor.getStringifiedValue();
        Optional<StringifiedValue> second = accessor.getStringifiedValue();

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertNotNull(second.get().toString());
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForBase64BinaryType()
            throws UnsupportedTypeException {
        Base64BinaryType base64BinaryType = new Base64BinaryType();
        assignValue(base64BinaryType, "SGVsbG8gV29ybGQ=".getBytes());

        assertStringifiedValueThrows(base64BinaryType);
    }

    @Test
    public void testGetStringifiedValueThrowsConsistentlyForUnsupportedType()
            throws UnsupportedTypeException {
        Base64BinaryType base64BinaryType = new Base64BinaryType();
        assignValue(base64BinaryType, new byte[] { 1, 2, 3 });
        PrimitiveTypeAccessorR5<?> accessor = accessorFor(base64BinaryType);

        for (int i = 0; i < 2; i++) {
            try {
                accessor.getStringifiedValue();
                fail("expected an UnsupportedTypeException on invocation " + (i + 1));
            } catch (UnsupportedTypeException expected) {
                assertNotNull(expected.toString());
            }
        }
    }
}

