package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4b.model.Base64BinaryType;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeType;
import org.hl7.fhir.r4b.model.DecimalType;
import org.hl7.fhir.r4b.model.IdType;
import org.hl7.fhir.r4b.model.Integer64Type;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.MarkdownType;
import org.hl7.fhir.r4b.model.OidType;
import org.hl7.fhir.r4b.model.PositiveIntType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.UrlType;
import org.hl7.fhir.r4b.model.UuidType;
import org.hl7.fhir.r4b.model.UnsignedIntType;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link PrimitiveTypeAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct mapping of {@link PrimitiveDatatype} values in {@code isType}</li>
 *   <li>Successful conversion of supported primitive types to {@link StringifiedValue}</li>
 *   <li>Behaviour when the wrapped primitive has no value (empty Optional)</li>
 *   <li>Exception handling for unsupported primitive types</li>
 * </ul>
 */
public class PrimitiveTypeAccessorR4BTest {

    /**
     * Helper that creates a {@link PrimitiveTypeAccessorR4B} with a dummy {@link IAccessorCache}.
     */
    private PrimitiveTypeAccessorR4B createAccessor(org.hl7.fhir.r4b.model.PrimitiveType<?> primitive) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // The cache is not used by the methods under test, so a simple mock is sufficient.
        return new PrimitiveTypeAccessorR4B(cache, primitive);
    }

    /**
     * Verify that {@code isType} returns {@code true} for the matching {@link PrimitiveDatatype}
     * and {@code false} for a non‑matching one.
     */
    @Test
    public void testIsTypeMatchesCorrectly() {
        // BOOLEAN
        PrimitiveTypeAccessorR4B booleanAcc = createAccessor(new BooleanType(true));
        assertTrue(booleanAcc.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(booleanAcc.isType(PrimitiveDatatype.STRING));

        // STRING
        PrimitiveTypeAccessorR4B stringAcc = createAccessor(new StringType("hello"));
        assertTrue(stringAcc.isType(PrimitiveDatatype.STRING));
        assertFalse(stringAcc.isType(PrimitiveDatatype.BOOLEAN));

        // INTEGER
        PrimitiveTypeAccessorR4B intAcc = createAccessor(new IntegerType(42));
        assertTrue(intAcc.isType(PrimitiveDatatype.INTEGER));
        assertFalse(intAcc.isType(PrimitiveDatatype.UNSIGNEDINT));

        // POSITIVEINT
        PrimitiveTypeAccessorR4B posIntAcc = createAccessor(new PositiveIntType(7));
        assertTrue(posIntAcc.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(posIntAcc.isType(PrimitiveDatatype.INTEGER));

        // URL
        PrimitiveTypeAccessorR4B urlAcc = createAccessor(new UrlType("http://example.org"));
        assertTrue(urlAcc.isType(PrimitiveDatatype.URL));
        assertFalse(urlAcc.isType(PrimitiveDatatype.URI));

        // UUID
        PrimitiveTypeAccessorR4B uuidAcc = createAccessor(new UuidType("urn:uuid:1234"));
        assertTrue(uuidAcc.isType(PrimitiveDatatype.UUID));
        assertFalse(uuidAcc.isType(PrimitiveDatatype.URL));
    }

    /**
     * Test {@code getStringifiedValue()} for every primitive type that the accessor
     * explicitly supports.  The test checks that an {@link Optional} is present and that
     * the {@link StringifiedValue}'s {@code toString()} representation contains the
     * original value (this is a reasonable proxy because the real {@code StringifiedValue}
     * implementation includes the value in its {@code toString()} output).
     */
    @Test
    public void testGetStringifiedValueSupportedTypes() throws Exception {
        // BOOLEAN
        PrimitiveTypeAccessorR4B booleanAcc = createAccessor(new BooleanType(false));
        Optional<StringifiedValue> oBool = booleanAcc.getStringifiedValue();
        assertTrue(oBool.isPresent());
        assertThat(oBool.get().toString(), containsString("false"));

        // CANONICAL
        PrimitiveTypeAccessorR4B canonicalAcc = createAccessor(new CanonicalType("http://canonical"));
        Optional<StringifiedValue> oCan = canonicalAcc.getStringifiedValue();
        assertTrue(oCan.isPresent());
        assertThat(oCan.get().toString(), containsString("http://canonical"));

        // CODE
        PrimitiveTypeAccessorR4B codeAcc = createAccessor(new CodeType("myCode"));
        Optional<StringifiedValue> oCode = codeAcc.getStringifiedValue();
        assertTrue(oCode.isPresent());
        assertThat(oCode.get().toString(), containsString("myCode"));

        // DECIMAL
        PrimitiveTypeAccessorR4B decimalAcc = createAccessor(new DecimalType("12.34"));
        Optional<StringifiedValue> oDec = decimalAcc.getStringifiedValue();
        assertTrue(oDec.isPresent());
        assertThat(oDec.get().toString(), containsString("12.34"));

        // ID
        PrimitiveTypeAccessorR4B idAcc = createAccessor(new IdType("patient-1"));
        Optional<StringifiedValue> oId = idAcc.getStringifiedValue();
        assertTrue(oId.isPresent());
        assertThat(oId.get().toString(), containsString("patient-1"));

        // MARKDOWN
        PrimitiveTypeAccessorR4B mdAcc = createAccessor(new MarkdownType("# title"));
        Optional<StringifiedValue> oMd = mdAcc.getStringifiedValue();
        assertTrue(oMd.isPresent());
        assertThat(oMd.get().toString(), containsString("# title"));

        // OID
        PrimitiveTypeAccessorR4B oidAcc = createAccessor(new OidType("1.2.3.4"));
        Optional<StringifiedValue> oOid = oidAcc.getStringifiedValue();
        assertTrue(oOid.isPresent());
        assertThat(oOid.get().toString(), containsString("1.2.3.4"));

        // POSITIVEINT
        PrimitiveTypeAccessorR4B posIntAcc = createAccessor(new PositiveIntType(9));
        Optional<StringifiedValue> oPosInt = posIntAcc.getStringifiedValue();
        assertTrue(oPosInt.isPresent());
        assertThat(oPosInt.get().toString(), containsString("9"));

        // UNSIGNEDINT
        PrimitiveTypeAccessorR4B uIntAcc = createAccessor(new UnsignedIntType(123));
        Optional<StringifiedValue> oUInt = uIntAcc.getStringifiedValue();
        assertTrue(oUInt.isPresent());
        assertThat(oUInt.get().toString(), containsString("123"));

        // URL
        PrimitiveTypeAccessorR4B urlAcc = createAccessor(new UrlType("http://url"));
        Optional<StringifiedValue> oUrl = urlAcc.getStringifiedValue();
        assertTrue(oUrl.isPresent());
        assertThat(oUrl.get().toString(), containsString("http://url"));

        // UUID
        PrimitiveTypeAccessorR4B uuidAcc = createAccessor(new UuidType("urn:uuid:abcd"));
        Optional<StringifiedValue> oUuid = uuidAcc.getStringifiedValue();
        assertTrue(oUuid.isPresent());
        assertThat(oUuid.get().toString(), containsString("urn:uuid:abcd"));

        // STRING
        PrimitiveTypeAccessorR4B stringAcc = createAccessor(new StringType("some text"));
        Optional<StringifiedValue> oStr = stringAcc.getStringifiedValue();
        assertTrue(oStr.isPresent());
        assertThat(oStr.get().toString(), containsString("some text"));

        // INTEGER64
        PrimitiveTypeAccessorR4B int64Acc = createAccessor(new Integer64Type("9876543210"));
        Optional<StringifiedValue> oInt64 = int64Acc.getStringifiedValue();
        assertTrue(oInt64.isPresent());
        assertThat(oInt64.get().toString(), containsString("9876543210"));

        // INTEGER
        PrimitiveTypeAccessorR4B intAcc = createAccessor(new IntegerType(7));
        Optional<StringifiedValue> oInt = intAcc.getStringifiedValue();
        assertTrue(oInt.isPresent());
        assertThat(oInt.get().toString(), containsString("7"));

        // URI
        PrimitiveTypeAccessorR4B uriAcc = createAccessor(new UriType("http://uri"));
        Optional<StringifiedValue> oUri = uriAcc.getStringifiedValue();
        assertTrue(oUri.isPresent());
        assertThat(oUri.get().toString(), containsString("http://uri"));
    }

    /**
     * When the wrapped primitive type has no value (i.e. {@code isEmpty()} returns {@code true}),
     * {@code getStringifiedValue()} must return {@link Optional#empty()}.
     */
    @Test
    public void testGetStringifiedValueEmptyPrimitive() throws Exception {
        // BooleanType without a value is considered empty.
        PrimitiveTypeAccessorR4B emptyBoolAcc = createAccessor(new BooleanType());
        Optional<StringifiedValue> result = emptyBoolAcc.getStringifiedValue();
        assertFalse(result.isPresent());
    }

    /**
     * Types that are not part of the supported switch (e.g. Base64BinaryType) must cause an
     * {@link UnsupportedTypeException} to be thrown.
     */
    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedTypeThrows() throws Exception {
        // Base64BinaryType is deliberately not handled in the switch.
        Base64BinaryType binary = new Base64BinaryType("AQID");
        PrimitiveTypeAccessorR4B accessor = createAccessor(binary);
        accessor.getStringifiedValue(); // should throw
    }

    /**
     * Verify that {@code isType} throws {@link IllegalArgumentException} for an
     * unsupported {@link PrimitiveDatatype} value (i.e. a future enum constant not covered).
     * Since the enum is sealed in the library, we simulate this by passing {@code null}
     * which triggers the default case.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testIsTypeWithUnsupportedEnumThrows() {
        PrimitiveTypeAccessorR4B acc = createAccessor(new StringType("x"));
        acc.isType(null); // null is not a valid enum constant
    }
}
