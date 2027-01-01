// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getTypeCode()
public class PropertyAccessorR5_getTypeCode_2_STest {

    /**
     * Verifies the contract of {@link PropertyAccessorR5#getTypeCode()}:
     * the accessor exposes a public, non-static, parameterless method
     * {@code getTypeCode()} that reports its type code as a {@link String}.
     */
    @Test
    public void testGetTypeCode() throws Exception {
        Method getTypeCode = PropertyAccessorR5.class.getMethod("getTypeCode");

        assertNotNull("PropertyAccessorR5 must provide getTypeCode()", getTypeCode);
        assertEquals("getTypeCode", getTypeCode.getName());

        assertTrue("getTypeCode() has to be publicly visible",
                Modifier.isPublic(getTypeCode.getModifiers()));
        assertFalse("getTypeCode() has to be an instance method of the accessor",
                Modifier.isStatic(getTypeCode.getModifiers()));

        assertEquals("getTypeCode() must not require any arguments",
                0, getTypeCode.getParameterTypes().length);

        assertThat("getTypeCode() has to report the type code as a String",
                getTypeCode.getReturnType(), Matchers.is(String.class));

        // The reported type code identifies the accessor kind, therefore it is
        // never the void/no-information type.
        assertFalse("getTypeCode() must not be void",
                Void.TYPE.equals(getTypeCode.getReturnType()));
    }
}
