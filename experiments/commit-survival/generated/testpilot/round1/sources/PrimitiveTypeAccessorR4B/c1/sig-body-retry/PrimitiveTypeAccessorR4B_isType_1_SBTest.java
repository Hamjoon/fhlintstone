// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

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
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.TimeType;
import org.hl7.fhir.r4b.model.UnsignedIntType;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.UrlType;
import org.hl7.fhir.r4b.model.UuidType;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PrimitiveTypeAccessorR4B_isType_1_SBTest {

    /**
     * Every supported primitive datatype that is checked below.
     */
    private static final List<PrimitiveDatatype> CANDIDATES = Arrays.asList(
            PrimitiveDatatype.BASE64BINARY,
            PrimitiveDatatype.BOOLEAN,
            PrimitiveDatatype.CANONICAL,
            PrimitiveDatatype.CODE,
            PrimitiveDatatype.DATE,
            PrimitiveDatatype.DATETIME,
            PrimitiveDatatype.DECIMAL,
            PrimitiveDatatype.ID,
            PrimitiveDatatype.INSTANT,
            PrimitiveDatatype.INTEGER,
            PrimitiveDatatype.INTEGER64,
            PrimitiveDatatype.MARKDOWN,
            PrimitiveDatatype.OID,
            PrimitiveDatatype.POSITIVEINT,
            PrimitiveDatatype.STRING,
            PrimitiveDatatype.TIME,
            PrimitiveDatatype.UNSIGNEDINT,
            PrimitiveDatatype.URI,
            PrimitiveDatatype.URL,
            PrimitiveDatatype.UUID);

    @Test
    public void testIsType() {
        // Every supported primitive datatype mapped onto a matching R4B model type.
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new Base64BinaryType()), PrimitiveDatatype.BASE64BINARY);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new BooleanType()), PrimitiveDatatype.BOOLEAN);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new CanonicalType()), PrimitiveDatatype.CANONICAL);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new CodeType()), PrimitiveDatatype.CODE);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new DateType()), PrimitiveDatatype.DATE);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new DateTimeType()), PrimitiveDatatype.DATETIME);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new DecimalType()), PrimitiveDatatype.DECIMAL);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new IdType()), PrimitiveDatatype.ID);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new InstantType()), PrimitiveDatatype.INSTANT);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new IntegerType()), PrimitiveDatatype.INTEGER);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new Integer64Type()), PrimitiveDatatype.INTEGER64);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new MarkdownType()), PrimitiveDatatype.MARKDOWN);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new OidType()), PrimitiveDatatype.OID);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new PositiveIntType()), PrimitiveDatatype.POSITIVEINT);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new StringType()), PrimitiveDatatype.STRING);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new TimeType()), PrimitiveDatatype.TIME);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new UnsignedIntType()), PrimitiveDatatype.UNSIGNEDINT);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new UriType()), PrimitiveDatatype.URI);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new UrlType()), PrimitiveDatatype.URL);
        assertRecognisesOnlyOwnDatatype(
                new PrimitiveTypeAccessorR4B(new UuidType()), PrimitiveDatatype.UUID);

        // Explicit checks for the pairs that are easiest to confuse.
        assertFalse(new PrimitiveTypeAccessorR4B(new StringType()).isType(PrimitiveDatatype.CODE));
        assertFalse(new PrimitiveTypeAccessorR4B(new StringType()).isType(PrimitiveDatatype.MARKDOWN));
        assertFalse(new PrimitiveTypeAccessorR4B(new UriType()).isType(PrimitiveDatatype.URL));
        assertFalse(new PrimitiveTypeAccessorR4B(new UrlType()).isType(PrimitiveDatatype.URI));
        assertFalse(new PrimitiveTypeAccessorR4B(new DateType()).isType(PrimitiveDatatype.DATETIME));
        assertFalse(new PrimitiveTypeAccessorR4B(new DateTimeType()).isType(PrimitiveDatatype.DATE));
        assertFalse(new PrimitiveTypeAccessorR4B(new IntegerType()).isType(PrimitiveDatatype.INTEGER64));
        assertFalse(new PrimitiveTypeAccessorR4B(new Integer64Type()).isType(PrimitiveDatatype.INTEGER));
        assertFalse(new PrimitiveTypeAccessorR4B(new CanonicalType()).isType(PrimitiveDatatype.URI));
        assertFalse(new PrimitiveTypeAccessorR4B(new OidType()).isType(PrimitiveDatatype.UUID));
    }

    /**
     * The accessor must recognise the datatype it wraps ...
     */
    private static void assertRecognisesOnlyOwnDatatype(PrimitiveTypeAccessorR4B accessor,
                                                        PrimitiveDatatype expected) {
        // ... and must not claim any other datatype.
        for (PrimitiveDatatype candidate : CANDIDATES) {
            String message = "isType(" + candidate + ") on accessor expecting " + expected;
            if (candidate == expected) {
                assertTrue(message, accessor.isType(candidate));
            } else {
                assertFalse(message, accessor.isType(candidate));
            }
        }
    }
}
