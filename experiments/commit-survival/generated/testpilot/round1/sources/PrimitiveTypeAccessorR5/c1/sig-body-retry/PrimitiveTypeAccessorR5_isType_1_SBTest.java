// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PrimitiveTypeAccessorR5#isType(PrimitiveDatatype)}.
 *
 * <p>The accessor answers the question "does the wrapped primitive type belong to the
 * handed over {@link PrimitiveDatatype}?" - therefore every supported datatype has to be
 * mapped onto its corresponding model class.</p>
 */
public class PrimitiveTypeAccessorR5_isType_1_SBTest {

    @Test
    public void testIsType() {
        // given an accessor wrapping a string typed primitive
        PrimitiveTypeAccessorR5 stringAccessor = new PrimitiveTypeAccessorR5(new StringType());

        // when asking for the datatype of the wrapped primitive
        // then the matching datatype is reported ...
        assertTrue("STRING must be detected", stringAccessor.isType(PrimitiveDatatype.STRING));
        assertThat(stringAccessor.isType(PrimitiveDatatype.STRING), Matchers.is(true));

        // ... and every other datatype is rejected
        assertFalse("BOOLEAN must not be detected", stringAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse("BASE64BINARY must not be detected", stringAccessor.isType(PrimitiveDatatype.BASE64BINARY));
        assertFalse("CANONICAL must not be detected", stringAccessor.isType(PrimitiveDatatype.CANONICAL));
        assertFalse("CODE must not be detected", stringAccessor.isType(PrimitiveDatatype.CODE));
        assertFalse("DATE must not be detected", stringAccessor.isType(PrimitiveDatatype.DATE));
        assertFalse("DATETIME must not be detected", stringAccessor.isType(PrimitiveDatatype.DATETIME));
        assertFalse("DECIMAL must not be detected", stringAccessor.isType(PrimitiveDatatype.DECIMAL));
        assertFalse("ID must not be detected", stringAccessor.isType(PrimitiveDatatype.ID));
        assertFalse("INSTANT must not be detected", stringAccessor.isType(PrimitiveDatatype.INSTANT));
        assertFalse("INTEGER must not be detected", stringAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse("INTEGER64 must not be detected", stringAccessor.isType(PrimitiveDatatype.INTEGER64));
        assertFalse("MARKDOWN must not be detected", stringAccessor.isType(PrimitiveDatatype.MARKDOWN));
        assertFalse("OID must not be detected", stringAccessor.isType(PrimitiveDatatype.OID));
        assertFalse("POSITIVEINT must not be detected", stringAccessor.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse("TIME must not be detected", stringAccessor.isType(PrimitiveDatatype.TIME));
        assertFalse("UNSIGNEDINT must not be detected", stringAccessor.isType(PrimitiveDatatype.UNSIGNEDINT));
        assertFalse("URI must not be detected", stringAccessor.isType(PrimitiveDatatype.URI));
        assertFalse("URL must not be detected", stringAccessor.isType(PrimitiveDatatype.URL));
        assertFalse("UUID must not be detected", stringAccessor.isType(PrimitiveDatatype.UUID));

        // given a second accessor wrapping a boolean typed primitive
        PrimitiveTypeAccessorR5 booleanAccessor = new PrimitiveTypeAccessorR5(new BooleanType());

        // then the result depends on the wrapped primitive type only
        assertTrue("BOOLEAN must be detected", booleanAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse("STRING must not be detected for a boolean primitive",
                booleanAccessor.isType(PrimitiveDatatype.STRING));

        // and the repeated call stays stable (no side effects)
        assertTrue(booleanAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(booleanAccessor.isType(PrimitiveDatatype.URI));
    }
}
