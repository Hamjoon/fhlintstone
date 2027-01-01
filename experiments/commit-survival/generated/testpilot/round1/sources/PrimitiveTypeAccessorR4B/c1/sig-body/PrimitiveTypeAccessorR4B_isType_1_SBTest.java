// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;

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
import org.hl7.fhir.r4b.model.Type;
import org.hl7.fhir.r4b.model.UnsignedIntType;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.UrlType;
import org.hl7.fhir.r4b.model.UuidType;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PrimitiveTypeAccessorR4B_isType_1_SBTest {

    @Test
    public void testIsType() {
        // Every supported primitive datatype mapped onto a matching R4B model type.
        Map<PrimitiveDatatype, Type> expectedAssignments = new LinkedHashMap<>();
        expectedAssignments.put(PrimitiveDatatype.BASE64BINARY, new Base64BinaryType());
        expectedAssignments.put(PrimitiveDatatype.BOOLEAN, new BooleanType());
        expectedAssignments.put(PrimitiveDatatype.CANONICAL, new CanonicalType());
        expectedAssignments.put(PrimitiveDatatype.CODE, new CodeType());
        expectedAssignments.put(PrimitiveDatatype.DATE, new DateType());
        expectedAssignments.put(PrimitiveDatatype.DATETIME, new DateTimeType());
        expectedAssignments.put(PrimitiveDatatype.DECIMAL, new DecimalType());
        expectedAssignments.put(PrimitiveDatatype.ID, new IdType());
        expectedAssignments.put(PrimitiveDatatype.INSTANT, new InstantType());
        expectedAssignments.put(PrimitiveDatatype.INTEGER, new IntegerType());
        expectedAssignments.put(PrimitiveDatatype.INTEGER64, new Integer64Type());
        expectedAssignments.put(PrimitiveDatatype.MARKDOWN, new MarkdownType());
        expectedAssignments.put(PrimitiveDatatype.OID, new OidType());
        expectedAssignments.put(PrimitiveDatatype.POSITIVEINT, new PositiveIntType());
        expectedAssignments.put(PrimitiveDatatype.STRING, new StringType());
        expectedAssignments.put(PrimitiveDatatype.TIME, new TimeType());
        expectedAssignments.put(PrimitiveDatatype.UNSIGNEDINT, new UnsignedIntType());
        expectedAssignments.put(PrimitiveDatatype.URI, new UriType());
        expectedAssignments.put(PrimitiveDatatype.URL, new UrlType());
        expectedAssignments.put(PrimitiveDatatype.UUID, new UuidType());

        for (Map.Entry<PrimitiveDatatype, Type> assignment : expectedAssignments.entrySet()) {
            PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(assignment.getValue());
            String typeName = assignment.getValue().getClass().getSimpleName();

            for (Map.Entry<PrimitiveDatatype, Type> candidate : expectedAssignments.entrySet()) {
                String message = "isType(" + candidate.getKey() + ") on " + typeName;
                if (candidate.getKey() == assignment.getKey()) {
                    // the accessor must recognise the datatype it wraps
                    assertTrue(message, accessor.isType(candidate.getKey()));
                } else {
                    // ... and must not claim any other datatype
                    assertFalse(message, accessor.isType(candidate.getKey()));
                }
            }
        }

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
}
