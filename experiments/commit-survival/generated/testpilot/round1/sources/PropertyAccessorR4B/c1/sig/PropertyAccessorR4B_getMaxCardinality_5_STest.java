// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public int getMaxCardinality()
public class PropertyAccessorR4B_getMaxCardinality_5_STest {

    @Test
    public void testGetMaxCardinality() throws Exception {
        // Resolve the accessor method exactly as declared on the class under test.
        Method getMaxCardinality = PropertyAccessorR4B.class.getMethod("getMaxCardinality");

        assertNotNull("PropertyAccessorR4B must expose getMaxCardinality()", getMaxCardinality);

        // The method has to be provided by PropertyAccessorR4B itself.
        assertEquals("getMaxCardinality() must be declared by PropertyAccessorR4B",
                PropertyAccessorR4B.class, getMaxCardinality.getDeclaringClass());

        // Signature: no parameters, 'int' result.
        assertEquals("getMaxCardinality() must not take any arguments",
                0, getMaxCardinality.getParameterCount());
        assertEquals("getMaxCardinality() must return an int",
                int.class, getMaxCardinality.getReturnType());

        // Visibility / binding: public instance method (callable on an accessor instance).
        assertTrue("getMaxCardinality() must be public",
                Modifier.isPublic(getMaxCardinality.getModifiers()));
        assertFalse("getMaxCardinality() must be an instance method",
                Modifier.isStatic(getMaxCardinality.getModifiers()));
        assertFalse("getMaxCardinality() must not be hidden behind package visibility",
                getMaxCardinality.isSynthetic());
    }
}
