// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PrimitiveTypeAccessorR4B_isType_1_SBTest {

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void testIsType() {
        // a StringType must report itself as STRING and nothing else
        PrimitiveTypeAccessorR4B stringAccessor =
                new PrimitiveTypeAccessorR4B(null, new StringType("some text"));
        assertTrue(stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.UUID));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.DATETIME));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.CODE));

        // a BooleanType must report itself as BOOLEAN
        PrimitiveTypeAccessorR4B booleanAccessor =
                new PrimitiveTypeAccessorR4B(null, new BooleanType(Boolean.TRUE));
        assertTrue(booleanAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(booleanAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(booleanAccessor.isType(PrimitiveDatatype.INTEGER));

        // a DateTimeType must report itself as DATETIME, not as DATE or INSTANT
        PrimitiveTypeAccessorR4B dateTimeAccessor =
                new PrimitiveTypeAccessorR4B(null, new DateTimeType());
        assertTrue(dateTimeAccessor.isType(PrimitiveDatatype.DATETIME));
        assertFalse(dateTimeAccessor.isType(PrimitiveDatatype.DATE));
        assertFalse(dateTimeAccessor.isType(PrimitiveDatatype.INSTANT));
        assertFalse(dateTimeAccessor.isType(PrimitiveDatatype.TIME));

        // an IntegerType must report itself as INTEGER, not as INTEGER64
        PrimitiveTypeAccessorR4B integerAccessor =
                new PrimitiveTypeAccessorR4B(null, new IntegerType(42));
        assertTrue(integerAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(integerAccessor.isType(PrimitiveDatatype.INTEGER64));
        assertFalse(integerAccessor.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(integerAccessor.isType(PrimitiveDatatype.UNSIGNEDINT));

        // a UuidType must report itself as UUID, not as ID
        PrimitiveTypeAccessorR4B uuidAccessor =
                new PrimitiveTypeAccessorR4B(null, new UuidType());
        assertTrue(uuidAccessor.isType(PrimitiveDatatype.UUID));
        assertFalse(uuidAccessor.isType(PrimitiveDatatype.ID));
        assertFalse(uuidAccessor.isType(PrimitiveDatatype.OID));
    }
}
