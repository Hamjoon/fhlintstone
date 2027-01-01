// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;

import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.StringType;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5
// // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType)
// @Override
//     @SuppressWarnings("java:S1541") // this method is not complex, just long
//     public boolean isType(PrimitiveDatatype checkType) {
//         logger.entry(checkType);
//         boolean result;
//         switch (checkType) {
//             case BASE64BINARY -> result = this.primitiveType instanceof Base64BinaryType;
//             case BOOLEAN -> result = this.primitiveType instanceof BooleanType;
//             case CANONICAL -> result = this.primitiveType instanceof CanonicalType;
//             case CODE -> result = this.primitiveType instanceof CodeType;
//             case DATE -> result = this.primitiveType instanceof DateType;
//             case DATETIME -> result = this.primitiveType instanceof DateTimeType;
//             case DECIMAL -> result = this.primitiveType instanceof DecimalType;
//             case ID -> result = this.primitiveType instanceof IdType;
//             case INSTANT -> result = this.primitiveType instanceof InstantType;
//             case INTEGER64 -> result = this.primitiveType instanceof Integer64Type;
//             case INTEGER -> result = this.primitiveType instanceof IntegerType;
//             case MARKDOWN -> result = this.primitiveType instanceof MarkdownType;
//             case OID -> result = this.primitiveType instanceof OidType;
//             case POSITIVEINT -> result = this.primitiveType instanceof PositiveIntType;
//             case STRING -> result = this.primitiveType instanceof StringType;
//             case TIME -> result = this.primitiveType instanceof TimeType;
//             case UNSIGNEDINT -> result = this.primitiveType instanceof UnsignedIntType;
//             case URI -> result = this.primitiveType instanceof UriType;
//             case URL -> result = this.primitiveType instanceof UrlType;
//             case UUID -> result = this.primitiveType instanceof UuidType;
//             default -> throw new IllegalArgumentException(
//                     String.format("Type %s is currently not supported.", checkType));
//         }
//         return logger.exit(result);
//     }
public class PrimitiveTypeAccessorR5_isType_1_SBTest {

    @Test
    public void testIsType() {
        // accessor bound to a StringType
        PrimitiveTypeAccessorR5 stringAccessor = new PrimitiveTypeAccessorR5(new StringType());
        assertTrue("StringType must be reported as PrimitiveDatatype.STRING",
                stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse("StringType must not be reported as PrimitiveDatatype.INTEGER",
                stringAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse("StringType must not be reported as PrimitiveDatatype.BOOLEAN",
                stringAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse("StringType must not be reported as PrimitiveDatatype.URI",
                stringAccessor.isType(PrimitiveDatatype.URI));

        // accessor bound to an IntegerType
        PrimitiveTypeAccessorR5 integerAccessor = new PrimitiveTypeAccessorR5(new IntegerType());
        assertTrue("IntegerType must be reported as PrimitiveDatatype.INTEGER",
                integerAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse("IntegerType must not be reported as PrimitiveDatatype.STRING",
                integerAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse("IntegerType must not be reported as PrimitiveDatatype.DECIMAL",
                integerAccessor.isType(PrimitiveDatatype.DECIMAL));

        // accessor bound to a BooleanType
        PrimitiveTypeAccessorR5 booleanAccessor = new PrimitiveTypeAccessorR5(new BooleanType());
        assertTrue("BooleanType must be reported as PrimitiveDatatype.BOOLEAN",
                booleanAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse("BooleanType must not be reported as PrimitiveDatatype.STRING",
                booleanAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse("BooleanType must not be reported as PrimitiveDatatype.CODE",
                booleanAccessor.isType(PrimitiveDatatype.CODE));
    }
}
