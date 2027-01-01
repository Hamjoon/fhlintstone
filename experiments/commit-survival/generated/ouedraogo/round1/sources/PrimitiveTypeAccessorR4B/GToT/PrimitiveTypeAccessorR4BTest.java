/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import org.hl7.fhir.r4b.model.Base64BinaryType;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeType;
import org.hl7.fhir.r4b.model.DateType;
import org.hl7.fhir.r4b.model.DateTimeType;
import org.hl7.fhir.r4b.model.DecimalType;
import org.hl7.fhir.r4b.model.IdType;
import org.hl7.fhir.r4b.model.InstantType;
import org.hl7.fhir.r4b.model.Integer64Type;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.MarkdownType;
import org.hl7.fhir.r4b.model.OidType;
import org.hl7.fhir.r4b.model.PositiveIntType;
import org.hl7.fhir.r4b.model.PrimitiveType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.TimeType;
import org.hl7.fhir.r4b.model.UnsignedIntType;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.UrlType;
import org.hl7.fhir.r4b.model.UuidType;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link PrimitiveTypeAccessorR4B}.
 *
 * <p>No library interface is mocked and no library class is subclassed: real FHIR R4B
 * primitive types are built through their public constructors/setters and the required
 * {@link IAccessorCache} is supplied by a passive test local implementation.</p>
 */
public class PrimitiveTypeAccessorR4BTest {

    /**
     * Passive cache implementation. It only counts the lookups performed by the accessor
     * infrastructure and never hands out an accessor of its own.
     */
    private static final class CountingAccessorCache implements IAccessorCache {

        private int lookups;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.lookups++;
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lookups++;
            return null;
        }
    }

    private static IAccessorCache newCache() {
        return new CountingAccessorCache();
    }

    /** Small helper so that tests read like "of(new StringType(), "abc")". */
    private static <T> PrimitiveType<T> of(PrimitiveType<T> type, T value) {
        type.setValue(value);
        return type;
    }

    private static <T> PrimitiveTypeAccessorR4B<T> accessorFor(PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4B<>(newCache(), type);
    }

    /** Version safe replacement for Assert#assertThrows (JUnit 4.13+). */
    private static UnsupportedTypeException expectUnsupportedType(PrimitiveType<?> type) {
        try {
            accessorFor(type).getStringifiedValue();
            fail("expected an UnsupportedTypeException for " + type.getClass().getSimpleName());
            return null; // unreachable, fail() always throws
        } catch (UnsupportedTypeException expected) {
            return expected;
        }
    }

    /** One representative instance per FHIR primitive datatype of release R4B. */
    private static Map<PrimitiveDatatype, PrimitiveType<?>> samplePrimitiveTypes() {
        Map<PrimitiveDatatype, PrimitiveType<?>> samples = new LinkedHashMap<>();
        // left empty on purpose: only the datatype identity matters for isType()
        samples.put(PrimitiveDatatype.BASE64BINARY, new Base64BinaryType());
        samples.put(PrimitiveDatatype.BOOLEAN, of(new BooleanType(), Boolean.TRUE));
        samples.put(PrimitiveDatatype.CANONICAL,
                of(new CanonicalType(), "http://example.org/fhir/StructureDefinition/patient"));
        samples.put(PrimitiveDatatype.CODE, of(new CodeType(), "active"));
        samples.put(PrimitiveDatatype.DATE, new DateType());
        samples.put(PrimitiveDatatype.DATETIME, new DateTimeType());
        samples.put(PrimitiveDatatype.DECIMAL, of(new DecimalType(), new BigDecimal("3.14")));
        samples.put(PrimitiveDatatype.ID, of(new IdType(), "example-id"));
        samples.put(PrimitiveDatatype.INSTANT, new InstantType());
        samples.put(PrimitiveDatatype.INTEGER64, of(new Integer64Type(), Long.valueOf(Long.MAX_VALUE)));
        samples.put(PrimitiveDatatype.INTEGER, of(new IntegerType(), Integer.valueOf(42)));
        samples.put(PrimitiveDatatype.MARKDOWN, of(new MarkdownType(), "**bold**"));
        samples.put(PrimitiveDatatype.OID, of(new OidType(), "1.2.276.0.76"));
        samples.put(PrimitiveDatatype.POSITIVEINT, of(new PositiveIntType(), Integer.valueOf(17)));
        samples.put(PrimitiveDatatype.STRING, of(new StringType(), "plain string"));
        samples.put(PrimitiveDatatype.TIME, new TimeType());
        samples.put(PrimitiveDatatype.UNSIGNEDINT, of(new UnsignedIntType(), Integer.valueOf(255)));
        samples.put(PrimitiveDatatype.URI, of(new UriType(), "http://example.org/fhir/Patient/1"));
        samples.put(PrimitiveDatatype.URL, of(new UrlType(), "https://example.org/fhir"));
        samples.put(PrimitiveDatatype.UUID, of(new UuidType(), "9a1a3a44-5d5e-4c1a-9f6b-2b8a5a3c1d0e"));
        return samples;
    }

    // -----------------------------------------------------------------------------------------
    // constructor
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorWiresUpTheWholeAccessorHierarchy() {
        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(of(new StringType(), "Patient/1"));

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(Accessor.class));
        assertThat(accessor, Matchers.instanceOf(BaseAccessorR4B.class));
        assertThat(accessor, Matchers.instanceOf(ElementAccessorR4B.class));
        assertThat(accessor, Matchers.instanceOf(TypeAccessorR4B.class));
        assertThat(accessor, Matchers.instanceOf(IBaseAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(ITypeAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IPrimitiveTypeAccessor.class));

        // the wrapped type is really kept -> it recognises itself
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testEqualsAndHashCodeFollowTheBasicContract() {
        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(of(new StringType(), "abc"));

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "abc");
    }

    // -----------------------------------------------------------------------------------------
    // isType(PrimitiveDatatype)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testIsTypeRecognisesItsOwnPrimitiveType() {
        assertTrue(accessorFor(of(new StringType(), "abc")).isType(PrimitiveDatatype.STRING));
        assertTrue(accessorFor(of(new BooleanType(), Boolean.TRUE)).isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(accessorFor(of(new IntegerType(), 42)).isType(PrimitiveDatatype.INTEGER));
        assertTrue(accessorFor(of(new UriType(), "urn:x")).isType(PrimitiveDatatype.URI));
    }

    @Test
    public void testIsTypeMatchesEverySupportedDatatype() {
        Map<PrimitiveDatatype, PrimitiveType<?>> samples = samplePrimitiveTypes();
        assertEquals("every FHIR primitive datatype must be covered by the samples",
                PrimitiveDatatype.values().length, samples.size());

        for (Map.Entry<PrimitiveDatatype, PrimitiveType<?>> entry : samples.entrySet()) {
            PrimitiveTypeAccessorR4B<?> accessor = accessorFor(entry.getValue());
            assertTrue("isType(" + entry.getKey() + ") must be true for "
                            + entry.getValue().getClass().getSimpleName(),
                    accessor.isType(entry.getKey()));
        }
    }

    @Test
    public void testIsTypeRejectsEveryOtherDatatype() {
        for (Map.Entry<PrimitiveDatatype, PrimitiveType<?>> entry : samplePrimitiveTypes().entrySet()) {
            PrimitiveTypeAccessorR4B<?> accessor = accessorFor(entry.getValue());
            for (PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
                if (candidate != entry.getKey()) {
                    assertFalse("a " + entry.getValue().getClass().getSimpleName() + " accessor must not claim "
                                    + candidate, accessor.isType(candidate));
                }
            }
        }
    }

    @Test
    public void testIsTypeIsIndependentOfTheWrappedValue() {
        PrimitiveTypeAccessorR4B<String> emptyAccessor = accessorFor(new StringType());

        assertTrue("an empty primitive still has a datatype", emptyAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(emptyAccessor.isType(PrimitiveDatatype.CODE));
    }

    @Test
    public void testIsTypeWithNullDatatypeThrowsNullPointerException() {
        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(of(new StringType(), "abc"));
        try {
            accessor.isType(null);
            fail("a null PrimitiveDatatype must not be accepted silently");
        } catch (NullPointerException expected) {
            // the compiled switch dereferences the enum constant, therefore the
            // IllegalArgumentException of the (dead) default branch cannot be reached
            assertNotNull(expected);
        }
    }

    // -----------------------------------------------------------------------------------------
    // getStringifiedValue()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetStringifiedValueForPopulatedPrimitives() throws UnsupportedTypeException {
        Optional<StringifiedValue> stringValue =
                accessorFor(of(new StringType(), "Hello world")).getStringifiedValue();
        assertTrue(stringValue.isPresent());
        assertNotNull(stringValue.get().toString());

        Optional<StringifiedValue> booleanValue =
                accessorFor(of(new BooleanType(), Boolean.FALSE)).getStringifiedValue();
        assertTrue(booleanValue.isPresent());
        assertNotNull(booleanValue.get().toString());

        Optional<StringifiedValue> decimalValue =
                accessorFor(of(new DecimalType(), new BigDecimal("-12.75"))).getStringifiedValue();
        assertTrue(decimalValue.isPresent());
        assertNotNull(decimalValue.get().toString());
    }

    @Test
    public void testGetStringifiedValueCoversExactlyTheSupportedDatatypes() throws UnsupportedTypeException {
        EnumSet<PrimitiveDatatype> expectedSupported = EnumSet.of(
                PrimitiveDatatype.BOOLEAN, PrimitiveDatatype.CANONICAL, PrimitiveDatatype.CODE,
                PrimitiveDatatype.DECIMAL, PrimitiveDatatype.ID, PrimitiveDatatype.MARKDOWN,
                PrimitiveDatatype.OID, PrimitiveDatatype.POSITIVEINT, PrimitiveDatatype.UNSIGNEDINT,
                PrimitiveDatatype.URL, PrimitiveDatatype.UUID, PrimitiveDatatype.STRING,
                PrimitiveDatatype.INTEGER64, PrimitiveDatatype.INTEGER, PrimitiveDatatype.URI);
        EnumSet<PrimitiveDatatype> allowedUnsupported = EnumSet.of(
                PrimitiveDatatype.BASE64BINARY, PrimitiveDatatype.DATE, PrimitiveDatatype.DATETIME,
                PrimitiveDatatype.INSTANT, PrimitiveDatatype.TIME);

        EnumSet<PrimitiveDatatype> produced = EnumSet.noneOf(PrimitiveDatatype.class);
        EnumSet<PrimitiveDatatype> rejected = EnumSet.noneOf(PrimitiveDatatype.class);

        for (Map.Entry<PrimitiveDatatype, PrimitiveType<?>> entry : samplePrimitiveTypes().entrySet()) {
            PrimitiveTypeAccessorR4B<?> accessor = accessorFor(entry.getValue());

            if (entry.getValue().isEmpty()) {
                assertFalse("an empty primitive must yield Optional.empty() for " + entry.getKey(),
                        accessor.getStringifiedValue().isPresent());
                continue;
            }

            try {
                Optional<StringifiedValue> value = accessor.getStringifiedValue();
                assertTrue("a populated " + entry.getKey() + " must be stringified", value.isPresent());
                assertNotNull(value.get().toString());
                produced.add(entry.getKey());
            } catch (UnsupportedTypeException expected) {
                rejected.add(entry.getKey());
            }
        }

        assertEquals("datatypes producing a StringifiedValue", expectedSupported, produced);
        assertTrue("unexpected datatypes reported as unsupported: " + rejected,
                allowedUnsupported.containsAll(rejected));
    }

    @Test
    public void testGetStringifiedValueIsEmptyForEmptyPrimitiveTypes() throws UnsupportedTypeException {
        StringType emptyString = new StringType();
        assertTrue("precondition: the FHIR type reports itself as empty", emptyString.isEmpty());
        assertFalse(accessorFor(emptyString).getStringifiedValue().isPresent());

        BooleanType emptyBoolean = new BooleanType();
        assertTrue(emptyBoolean.isEmpty());
        assertFalse(accessorFor(emptyBoolean).getStringifiedValue().isPresent());

        IntegerType emptyInteger = new IntegerType();
        assertTrue(emptyInteger.isEmpty());
        assertFalse(accessorFor(emptyInteger).getStringifiedValue().isPresent());
    }

    @Test
    public void testEmptyTypesShortCircuitBeforeTheDatatypeDispatch() throws UnsupportedTypeException {
        // the emptiness shortcut is evaluated before the datatype switch, therefore the
        // normally unsupported date/time types must not raise an exception here
        for (PrimitiveType<?> type : new PrimitiveType<?>[]{new DateType(), new DateTimeType(),
                new InstantType(), new TimeType(), new Base64BinaryType()}) {
            assertTrue("precondition: " + type.getClass().getSimpleName() + " is empty", type.isEmpty());
            assertFalse("empty " + type.getClass().getSimpleName() + " must yield Optional.empty()",
                    accessorFor(type).getStringifiedValue().isPresent());
        }
    }

    @Test
    public void testGetStringifiedValueThrowsForUnsupportedDatatype() {
        PrimitiveType<byte[]> base64Binary = of(new Base64BinaryType(), new byte[]{(byte) 0xCA, (byte) 0xFE});
        assertFalse("precondition: the type carries a value", base64Binary.isEmpty());

        UnsupportedTypeException error = expectUnsupportedType(base64Binary);
        assertNotNull(error);
        assertThat(error, Matchers.instanceOf(RuntimeException.class));
    }

    @Test
    public void testUnsupportedTypeExceptionIsRepeatableAndLeavesModelStateUntouched() {
        PrimitiveType<byte[]> type = of(new Base64BinaryType(), new byte[]{1, 2, 3});
        PrimitiveTypeAccessorR4B<byte[]> accessor = accessorFor(type);

        for (int i = 0; i < 3; i++) {
            assertNotNull(expectUnsupportedType(type));
        }
        assertNotSame(type, null);
        assertTrue("the failing call must not change the wrapped value", !type.isEmpty());
    }

    @Test
    public void testBlankButNonNullValueIsStillStringified() throws UnsupportedTypeException {
        StringType type = of(new StringType(), "   ");
        assertFalse("precondition: only a null value counts as empty here", type.isEmpty());

        Optional<StringifiedValue> value = accessorFor(type).getStringifiedValue();
        assertTrue(value.isPresent());
        assertNotNull(value.get().toString());
    }

    @Test
    public void testEmptinessDetectionIsDelegatedToTheFhirType() throws UnsupportedTypeException {
        StringType type = new StringType();
        type.setValue("");

        Optional<StringifiedValue> result = accessorFor(type).getStringifiedValue();
        if (type.isEmpty()) {
            assertFalse("an empty FHIR primitive must yield Optional.empty()", result.isPresent());
        } else {
            assertTrue("a non empty FHIR primitive must yield a StringifiedValue", result.isPresent());
        }
    }

    @Test
    public void testGetStringifiedValueDoesNotModifyTheWrappedPrimitiveType() throws UnsupportedTypeException {
        StringType type = of(new StringType(), "keep me");

        Optional<StringifiedValue> value = accessorFor(type).getStringifiedValue();
        assertTrue(value.isPresent());
        assertEquals("keep me", type.getValue());
        assertFalse(type.isEmpty());
        assertTrue("the accessor keeps working after the first call",
                accessorFor(type).getStringifiedValue().isPresent());
    }

    @Test
    public void testAccessorsForDifferentPrimitiveTypesAreIndependent() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> stringAccessor = accessorFor(of(new StringType(), "1"));
        PrimitiveTypeAccessorR4B<Integer> integerAccessor = accessorFor(of(new IntegerType(), 1));

        assertNotSame(stringAccessor, integerAccessor);
        assertTrue(stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.INTEGER));
        assertTrue(integerAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(integerAccessor.isType(PrimitiveDatatype.STRING));

        assertTrue(stringAccessor.getStringifiedValue().isPresent());
        assertTrue(integerAccessor.getStringifiedValue().isPresent());
    }
}
