/*
 *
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
 *
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.TypeAccessorR4;
import java.math.BigDecimal;
import java.util.Optional;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link PrimitiveTypeAccessorR4}.
 */
public class PrimitiveTypeAccessorR4Test {

    /** cache used for all accessors created within these tests. */
    private static final IAccessorCache CACHE = Mockito.mock(IAccessorCache.class);

    /**
     * Helper to create an accessor for the given FHIR primitive type.
     *
     * @param type the FHIR primitive type to wrap
     * @return the newly created accessor
     */
    private static <T> PrimitiveTypeAccessorR4<T> accessorOf(final PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4<T>(CACHE, type);
    }

    /**
     * Asserts that the given accessor reports an unsupported type during string conversion.
     *
     * @param accessor the accessor to check
     */
    private static void assertUnsupportedForStringConversion(final IPrimitiveTypeAccessor accessor) {
        try {
            accessor.getStringifiedValue();
            fail("expected an UnsupportedTypeException to be thrown");
        } catch (final UnsupportedTypeException expected) {
            assertThat(expected, org.hamcrest.Matchers.notNullValue());
        }
    }

    /**
     * Asserts that the given accessor delivers a usable stringified value.
     *
     * @param accessor the accessor to check
     */
    private static void assertStringifiedValueAvailable(final IPrimitiveTypeAccessor accessor) {
        final Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertTrue("expected a stringified value to be present", result.isPresent());
        final StringifiedValue value = result.get();
        assertNotNull("expected a stringified value instance", value);
        assertNotNull("expected the string representation to exist", value.toString());
        assertFalse("expected a non empty string representation", value.toString().isEmpty());
    }

    // ------------------------------------------------------------------
    // construction / inheritance
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesFullyFledgedAccessor() {
        final PrimitiveTypeAccessorR4<?> accessor = accessorOf(new StringType("test"));

        assertNotNull(accessor);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testConstructorAcceptsVariousPrimitiveTypes() {
        assertNotNull(accessorOf(new BooleanType()));
        assertNotNull(accessorOf(new IntegerType()));
        assertNotNull(accessorOf(new DecimalType()));
        assertNotNull(accessorOf(new StringType()));
        assertNotNull(accessorOf(new MarkdownType()));
        assertNotNull(accessorOf(new CodeType()));
        assertNotNull(accessorOf(new CanonicalType()));
        assertNotNull(accessorOf(new UriType()));
        assertNotNull(accessorOf(new UrlType()));
        assertNotNull(accessorOf(new OidType()));
        assertNotNull(accessorOf(new UuidType()));
        assertNotNull(accessorOf(new DateType()));
        assertNotNull(accessorOf(new DateTimeType()));
        assertNotNull(accessorOf(new InstantType()));
        assertNotNull(accessorOf(new TimeType()));
        assertNotNull(accessorOf(new Base64BinaryType()));
    }

    // ------------------------------------------------------------------
    // isType(...)
    // ------------------------------------------------------------------

    @Test
    public void testIsTypeRecognizesBoolean() {
        final PrimitiveTypeAccessorR4<?> accessor = accessorOf(new BooleanType());

        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsTypeRecognizesStringLikeTypes() {
        final PrimitiveTypeAccessorR4<?> stringAccessor = accessorOf(new StringType());
        assertTrue(stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> markdownAccessor = accessorOf(new MarkdownType());
        assertTrue(markdownAccessor.isType(PrimitiveDatatype.MARKDOWN));
        assertFalse(markdownAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> codeAccessor = accessorOf(new CodeType());
        assertTrue(codeAccessor.isType(PrimitiveDatatype.CODE));
        assertFalse(codeAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> canonicalAccessor = accessorOf(new CanonicalType());
        assertTrue(canonicalAccessor.isType(PrimitiveDatatype.CANONICAL));
        assertFalse(canonicalAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> oidAccessor = accessorOf(new OidType());
        assertTrue(oidAccessor.isType(PrimitiveDatatype.OID));
        assertFalse(oidAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> uuidAccessor = accessorOf(new UuidType());
        assertTrue(uuidAccessor.isType(PrimitiveDatatype.UUID));
        assertFalse(uuidAccessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsTypeRecognizesUriAndUrl() {
        final PrimitiveTypeAccessorR4<?> uriAccessor = accessorOf(new UriType());
        assertTrue(uriAccessor.isType(PrimitiveDatatype.URI));
        assertFalse(uriAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> urlAccessor = accessorOf(new UrlType());
        assertTrue(urlAccessor.isType(PrimitiveDatatype.URL));
        assertFalse(urlAccessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsTypeRecognizesNumericTypes() {
        final PrimitiveTypeAccessorR4<?> integerAccessor = accessorOf(new IntegerType());
        assertTrue(integerAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(integerAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> positiveIntAccessor = accessorOf(new PositiveIntType());
        assertTrue(positiveIntAccessor.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(positiveIntAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> unsignedIntAccessor = accessorOf(new UnsignedIntType());
        assertTrue(unsignedIntAccessor.isType(PrimitiveDatatype.UNSIGNEDINT));
        assertFalse(unsignedIntAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> decimalAccessor = accessorOf(new DecimalType());
        assertTrue(decimalAccessor.isType(PrimitiveDatatype.DECIMAL));
        assertFalse(decimalAccessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsTypeRecognizesDateLikeTypes() {
        final PrimitiveTypeAccessorR4<?> dateAccessor = accessorOf(new DateType());
        assertTrue(dateAccessor.isType(PrimitiveDatatype.DATE));
        assertFalse(dateAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> dateTimeAccessor = accessorOf(new DateTimeType());
        assertTrue(dateTimeAccessor.isType(PrimitiveDatatype.DATETIME));
        assertFalse(dateTimeAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> instantAccessor = accessorOf(new InstantType());
        assertTrue(instantAccessor.isType(PrimitiveDatatype.INSTANT));
        assertFalse(instantAccessor.isType(PrimitiveDatatype.BOOLEAN));

        final PrimitiveTypeAccessorR4<?> timeAccessor = accessorOf(new TimeType());
        assertTrue(timeAccessor.isType(PrimitiveDatatype.TIME));
        assertFalse(timeAccessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsTypeRecognizesBase64Binary() {
        final PrimitiveTypeAccessorR4<?> accessor = accessorOf(new Base64BinaryType());

        assertTrue(accessor.isType(PrimitiveDatatype.BASE64BINARY));
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsTypeDoesNotMatchAnyOtherDatatype() {
        final PrimitiveTypeAccessorR4<?> accessor = accessorOf(new BooleanType());

        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (PrimitiveDatatype.BOOLEAN.equals(datatype) || PrimitiveDatatype.INTEGER64.equals(datatype)) {
                // the matching datatype is checked above, INTEGER64 is not supported at all
                continue;
            }
            assertFalse("did not expect a match for " + datatype, accessor.isType(datatype));
        }
    }

    @Test
    public void testIsTypeIsStableAcrossInvocations() {
        final PrimitiveTypeAccessorR4<?> accessor = accessorOf(new StringType("Patient/name"));

        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }

    @Test
    public void testIsTypeThrowsForUnsupportedDatatype() {
        final PrimitiveTypeAccessorR4<?> accessor = accessorOf(new StringType("whatever"));

        try {
            accessor.isType(PrimitiveDatatype.INTEGER64);
            fail("expected an IllegalArgumentException for the unsupported datatype INTEGER64");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("INTEGER64"));
        }
    }

    @Test
    public void testIsTypeReportsFalseForIdOnNonIdType() {
        final PrimitiveTypeAccessorR4<?> accessor = accessorOf(new StringType("some-id"));

        assertFalse(accessor.isType(PrimitiveDatatype.ID));
    }

    // ------------------------------------------------------------------
    // getStringifiedValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetStringifiedValueIsEmptyIfPrimitiveTypeHasNoValue() {
        assertFalse(accessorOf(new StringType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new BooleanType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new IntegerType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new PositiveIntType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new UnsignedIntType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new DecimalType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new MarkdownType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new CodeType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new CanonicalType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new UriType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new UrlType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new OidType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new UuidType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new Base64BinaryType()).getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueIsEmptyWithoutThrowingForUnsupportedEmptyTypes() {
        // the empty shortcut is evaluated before the datatype switch is entered
        assertFalse(accessorOf(new DateType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new DateTimeType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new InstantType()).getStringifiedValue().isPresent());
        assertFalse(accessorOf(new TimeType()).getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueForBooleanType() {
        assertStringifiedValueAvailable(accessorOf(new BooleanType(true)));
        assertStringifiedValueAvailable(accessorOf(new BooleanType(false)));
    }

    @Test
    public void testGetStringifiedValueForStringLikeTypes() {
        assertStringifiedValueAvailable(accessorOf(new StringType("Patient")));
        assertStringifiedValueAvailable(accessorOf(new MarkdownType("**important**")));
        assertStringifiedValueAvailable(accessorOf(new CodeType("active")));
        assertStringifiedValueAvailable(accessorOf(new CanonicalType("StructureDefinition/patient")));
        assertStringifiedValueAvailable(accessorOf(new OidType("1.2.3.4")));
        assertStringifiedValueAvailable(accessorOf(new UuidType("5cbb5dc0-b7c8-4d5a-a2f3-9b9e2a3f8f6a")));
    }

    @Test
    public void testGetStringifiedValueForUriLikeTypes() {
        assertStringifiedValueAvailable(accessorOf(new UriType("http://example.com/fhir/Patient")));
        assertStringifiedValueAvailable(accessorOf(new UrlType("https://example.com/fhir")));
    }

    @Test
    public void testGetStringifiedValueForNumericTypes() {
        assertStringifiedValueAvailable(accessorOf(new IntegerType(42)));
        assertStringifiedValueAvailable(accessorOf(new IntegerType(-7)));
        assertStringifiedValueAvailable(accessorOf(new PositiveIntType(7)));
        assertStringifiedValueAvailable(accessorOf(new UnsignedIntType(9)));
        assertStringifiedValueAvailable(accessorOf(new DecimalType(new BigDecimal("1.5"))));
    }

    @Test
    public void testGetStringifiedValueThrowsForDateLikeTypes() {
        assertUnsupportedForStringConversion(accessorOf(new DateType("2024-01-01")));
        assertUnsupportedForStringConversion(accessorOf(new DateTimeType("2024-01-01T10:00:00Z")));
        assertUnsupportedForStringConversion(accessorOf(new InstantType("2024-01-01T10:00:00Z")));
        assertUnsupportedForStringConversion(accessorOf(new TimeType("10:30:00")));
    }

    @Test
    public void testGetStringifiedValueDeliversValueAfterItHasBeenAssigned() {
        final StringType type = new StringType();
        final PrimitiveTypeAccessorR4<String> accessor = accessorOf(type);

        assertFalse(accessor.getStringifiedValue().isPresent());

        type.setValue("assigned-later");

        final Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertTrue(result.isPresent());
        assertNotNull(result.get().toString());
        assertFalse(result.get().toString().isEmpty());
    }

    @Test
    public void testGetStringifiedValueIsRepeatable() {
        final PrimitiveTypeAccessorR4<Integer> accessor = accessorOf(new IntegerType(123));

        final Optional<StringifiedValue> first = accessor.getStringifiedValue();
        final Optional<StringifiedValue> second = accessor.getStringifiedValue();

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertEquals(first.get().toString(), second.get().toString());
    }

    @Test
    public void testGetStringifiedValueForEverySupportedDatatype() {
        final IPrimitiveTypeAccessor[] accessors = new IPrimitiveTypeAccessor[] {
                accessorOf(new BooleanType(true)),
                accessorOf(new StringType("text")),
                accessorOf(new MarkdownType("markdown")),
                accessorOf(new CodeType("code")),
                accessorOf(new CanonicalType("Canonical/value")),
                accessorOf(new UriType("http://example.com")),
                accessorOf(new UrlType("https://example.com")),
                accessorOf(new OidType("1.2.3.4")),
                accessorOf(new UuidType("5cbb5dc0-b7c8-4d5a-a2f3-9b9e2a3f8f6a")),
                accessorOf(new IntegerType(1)),
                accessorOf(new PositiveIntType(2)),
                accessorOf(new UnsignedIntType(3)),
                accessorOf(new DecimalType(new BigDecimal("4.5")))
        };

        for (final IPrimitiveTypeAccessor accessor : accessors) {
            assertStringifiedValueAvailable(accessor);
        }
    }
}
