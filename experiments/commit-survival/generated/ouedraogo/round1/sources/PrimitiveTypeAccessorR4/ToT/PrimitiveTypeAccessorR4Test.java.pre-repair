
/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.Base64BinaryType;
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
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;

import de.fhlintstone.accessors.UnsupportedTypeException;

/**
 * Tests for {@link PrimitiveTypeAccessorR4}.
 * <p>
 * Notes on the test setup:
 * <ul>
 * <li>No mocks are used: the {@code IAccessorCache} is only forwarded to the
 * {@code Accessor} constructor and is never touched by the code under test, therefore {@code null} is passed.
 * This keeps the "real objects only" rule intact.</li>
 * <li>{@link StringifiedValue} publicly exposes {@link Object#toString()} only, therefore the rendered
 * representation is inspected with Hamcrest matchers instead of getters.</li>
 * </ul>
 */
public class PrimitiveTypeAccessorR4Test {

    // ----------------------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------------------

    /**
     * Builds the accessor under test around the given FHIR primitive type.
     */
    private static <T> PrimitiveTypeAccessorR4<T> accessorFor(final PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4<>(null, type);
    }

    /**
     * Asserts that {@link PrimitiveTypeAccessorR4#getStringifiedValue()} refuses the given type.
     */
    private static void assertRejectedForStringConversion(final PrimitiveType<?> type) {
        try {
            accessorFor(type).getStringifiedValue();
            fail("Expected an UnsupportedTypeException for " + type.getClass().getSimpleName());
        } catch (final UnsupportedTypeException expected) {
            // the datatype is not part of the string conversion switch - as intended
        }
    }

    // ----------------------------------------------------------------------------------
    // isType(...)
    // ----------------------------------------------------------------------------------

    /**
     * Happy path: every FHIR R4 primitive type is reported as exactly the datatype it represents.
     * The wrapped values are irrelevant here, so empty primitives are sufficient.
     */
    @Test
    public void isTypeShouldMatchTheDeclaredDatatypeOfEveryFhirPrimitiveType() {
        assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
        assertTrue(accessorFor(new BooleanType()).isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(accessorFor(new CanonicalType()).isType(PrimitiveDatatype.CANONICAL));
        assertTrue(accessorFor(new CodeType()).isType(PrimitiveDatatype.CODE));
        assertTrue(accessorFor(new DateType()).isType(PrimitiveDatatype.DATE));
        assertTrue(accessorFor(new DateTimeType()).isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessorFor(new DecimalType()).isType(PrimitiveDatatype.DECIMAL));
        assertTrue(accessorFor(new IdType()).isType(PrimitiveDatatype.ID));
        assertTrue(accessorFor(new InstantType()).isType(PrimitiveDatatype.INSTANT));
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

    /**
     * Negative path: unrelated datatypes must never be reported, even for populated primitives.
     */
    @Test
    public void isTypeShouldReturnFalseForUnrelatedDatatypes() {
        final PrimitiveTypeAccessorR4<String> accessor = accessorFor(new StringType("an ordinary string"));

        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessor.isType(PrimitiveDatatype.URL));
        assertFalse(accessor.isType(PrimitiveDatatype.DECIMAL));

        assertFalse(accessorFor(new IntegerType(Integer.valueOf(42))).isType(PrimitiveDatatype.STRING));
        assertFalse(accessorFor(new BooleanType(Boolean.TRUE)).isType(PrimitiveDatatype.STRING));
        assertFalse(accessorFor(new DecimalType(new BigDecimal("3.5"))).isType(PrimitiveDatatype.INTEGER));
    }

    /**
     * Invariant: a plain primitive matches exactly one datatype of the enumeration
     * (INTEGER64 is skipped - it has no R4 counterpart and hits the default branch).
     */
    @Test
    public void isTypeShouldMatchExactlyOneDatatypeForPlainPrimitiveValues() {
        final PrimitiveTypeAccessorR4<String> accessor = accessorFor(new StringType("plain"));

        int matches = 0;
        PrimitiveDatatype matched = null;
        for (final PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
            if (candidate == PrimitiveDatatype.INTEGER64) {
                continue; // documented gap, covered by isTypeShouldRejectDatatypeWithoutImplementation
            }
            if (accessor.isType(candidate)) {
                matches++;
                matched = candidate;
            }
        }

        assertEquals("A StringType must match exactly one datatype", 1, matches);
        assertEquals(PrimitiveDatatype.STRING, matched);
    }

    /**
     * Error path: INTEGER64 is not covered by the switch and therefore rejected.
     */
    @Test
    public void isTypeShouldRejectDatatypeWithoutImplementation() {
        try {
            accessorFor(new StringType("value")).isType(PrimitiveDatatype.INTEGER64);
            fail("Expected an IllegalArgumentException for the datatype INTEGER64");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("INTEGER64"));
            assertThat(expected.getMessage(), Matchers.containsString("currently not supported"));
        }
    }

    /**
     * Error path: switching on a null datatype cannot work - fail fast with a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void isTypeShouldFailFastOnNullDatatype() {
        accessorFor(new StringType("value")).isType(null);
    }

    // ----------------------------------------------------------------------------------
    // getStringifiedValue()
    // ----------------------------------------------------------------------------------

    /**
     * Edge case: the isEmpty() shortcut is evaluated before the switch, so even datatypes
     * without a conversion (DATE) yield an empty Optional instead of an exception.
     */
    @Test
    public void getStringifiedValueShouldBeEmptyWhenThePrimitiveCarriesNoValue() {
        final Optional<StringifiedValue> emptyString = accessorFor(new StringType()).getStringifiedValue();
        assertFalse(emptyString.isPresent());

        assertFalse(accessorFor(new BooleanType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new IntegerType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new DecimalType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new DateType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new UrlType()).getStringifiedValue().isPresent());
    }

    /**
     * Typical use case: a populated string is rendered with the shared "setValue" setter.
     */
    @Test
    public void getStringifiedValueShouldRenderStringLikeValues() {
        final StringifiedValue value = accessorFor(new StringType("hello world")).getStringifiedValue().orElse(null);

        assertNotNull("An empty Optional is not expected for a populated primitive", value);
        assertThat(value.toString(), Matchers.containsString("setValue"));
        assertThat(value.toString(), Matchers.containsString("hello world"));
        assertThat(value.toString(), Matchers.containsString("STRING"));
    }

    /**
     * Typical use case: booleans are converted through their boxed value.
     */
    @Test
    public void getStringifiedValueShouldRenderBooleanValues() {
        final StringifiedValue value = accessorFor(new BooleanType(Boolean.TRUE)).getStringifiedValue().orElse(null);

        assertNotNull(value);
        assertThat(value.toString(), Matchers.containsString("setValue"));
        assertThat(value.toString(), Matchers.containsString("true"));
        assertThat(value.toString(), Matchers.containsString("BOOLEAN"));

        final StringifiedValue falsy = accessorFor(new BooleanType(Boolean.FALSE))
                .getStringifiedValue().orElse(null);
        assertNotNull(falsy);
        assertThat(falsy.toString(), Matchers.containsString("false"));
    }

    /**
     * Typical use case: all numeric datatypes are rendered as well.
     */
    @Test
    public void getStringifiedValueShouldRenderNumericValues() {
        final StringifiedValue integer = accessorFor(new IntegerType(Integer.valueOf(42)))
                .getStringifiedValue().orElse(null);
        assertNotNull(integer);
        assertThat(integer.toString(), Matchers.containsString("42"));
        assertThat(integer.toString(), Matchers.containsString("INTEGER"));

        final StringifiedValue decimal = accessorFor(new DecimalType(new BigDecimal("3.5")))
                .getStringifiedValue().orElse(null);
        assertNotNull(decimal);
        assertThat(decimal.toString(), Matchers.containsString("3.5"));
        assertThat(decimal.toString(), Matchers.containsString("DECIMAL"));

        final StringifiedValue positiveInt = accessorFor(new PositiveIntType(Integer.valueOf(7)))
                .getStringifiedValue().orElse(null);
        assertNotNull(positiveInt);
        assertThat(positiveInt.toString(), Matchers.containsString("7"));
        assertThat(positiveInt.toString(), Matchers.containsString("POSITIVEINT"));

        final StringifiedValue unsignedInt = accessorFor(new UnsignedIntType(Integer.valueOf(8)))
                .getStringifiedValue().orElse(null);
        assertNotNull(unsignedInt);
        assertThat(unsignedInt.toString(), Matchers.containsString("8"));
        assertThat(unsignedInt.toString(), Matchers.containsString("UNSIGNEDINT"));
    }

    /**
     * Reference/identifier types, including the places where the HAPI class hierarchy
     * forces the switch to decide between a super- and a sub-type (URL vs. URI, MARKDOWN vs. STRING).
     */
    @Test
    public void getStringifiedValueShouldRenderIdentifierAndReferenceValues() {
        final StringifiedValue canonical = accessorFor(new CanonicalType("Patient/example"))
                .getStringifiedValue().orElse(null);
        assertNotNull(canonical);
        assertThat(canonical.toString(), Matchers.containsString("Patient/example"));
        assertThat(canonical.toString(), Matchers.containsString("CANONICAL"));

        final StringifiedValue code = accessorFor(new CodeType("active")).getStringifiedValue().orElse(null);
        assertNotNull(code);
        assertThat(code.toString(), Matchers.containsString("active"));
        assertThat(code.toString(), Matchers.containsString("CODE"));

        final StringifiedValue id = accessorFor(new IdType("element-1")).getStringifiedValue().orElse(null);
        assertNotNull(id);
        assertThat(id.toString(), Matchers.containsString("element-1"));
        assertThat(id.toString(), Matchers.containsString("ID"));

        final StringifiedValue markdown = accessorFor(new MarkdownType("**bold**")).getStringifiedValue()
                .orElse(null);
        assertNotNull(markdown);
        assertThat(markdown.toString(), Matchers.containsString("**bold**"));
        assertThat(markdown.toString(), Matchers.containsString("MARKDOWN"));

        final StringifiedValue oid = accessorFor(new OidType("1.2.276.0.7230010.3"))
                .getStringifiedValue().orElse(null);
        assertNotNull(oid);
        assertThat(oid.toString(), Matchers.containsString("1.2.276.0.7230010.3"));
        assertThat(oid.toString(), Matchers.containsString("OID"));

        final StringifiedValue uri = accessorFor(new UriType("urn:oid:1.2.3")).getStringifiedValue().orElse(null);
        assertNotNull(uri);
        assertThat(uri.toString(), Matchers.containsString("urn:oid:1.2.3"));
        assertThat(uri.toString(), Matchers.containsString("URI"));

        final StringifiedValue url = accessorFor(new UrlType("http://example.org/fhir/Patient/1"))
                .getStringifiedValue().orElse(null);
        assertNotNull(url);
        assertThat(url.toString(), Matchers.containsString("http://example.org/fhir/Patient/1"));
        assertThat(url.toString(), Matchers.containsString("URL"));

        final StringifiedValue uuid = accessorFor(
                new UuidType("12345678-1234-5678-9012-123456789012")).getStringifiedValue().orElse(null);
        assertNotNull(uuid);
        assertThat(uuid.toString(), Matchers.containsString("12345678-1234-5678-9012-123456789012"));
        assertThat(uuid.toString(), Matchers.containsString("UUID"));
    }

    /**
     * Error path: date/time-like primitives are recognised by isType(...) but deliberately
     * have no string conversion - they must raise an UnsupportedTypeException.
     */
    @Test
    public void getStringifiedValueShouldRejectTypesWithoutConversionSupport() {
        assertRejectedForStringConversion(new DateType("2025-01-01"));
        assertRejectedForStringConversion(new DateTimeType("2025-01-01T12:00:00Z"));
    }

    /**
     * Repeated invocations must deliver the same result - the accessor is stateless
     * with respect to the string conversion.
     */
    @Test
    public void getStringifiedValueShouldBeRepeatable() {
        final PrimitiveType<String> type = new StringType("stable value");

        final Optional<StringifiedValue> first = accessorFor(type).getStringifiedValue();
        final Optional<StringifiedValue> second = accessorFor(type).getStringifiedValue();

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertEquals(first.get().toString(), second.get().toString());
    }

    // ----------------------------------------------------------------------------------
    // construction / contract
    // ----------------------------------------------------------------------------------

    /**
     * The wrapper must honour the whole accessor contract it advertises.
     */
    @Test
    public void accessorShouldImplementTheAdvertisedContracts() {
        final PrimitiveTypeAccessorR4<String> accessor = accessorFor(new StringType("contract check"));

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(IPrimitiveTypeAccessor.class));
        assertThat(accessor, Matchers.instanceOf(ITypeAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBaseAccessor.class));
        assertThat(accessor, Matchers.instanceOf(TypeAccessorR4.class));

        // the wrapped type is immediately usable
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }
}

