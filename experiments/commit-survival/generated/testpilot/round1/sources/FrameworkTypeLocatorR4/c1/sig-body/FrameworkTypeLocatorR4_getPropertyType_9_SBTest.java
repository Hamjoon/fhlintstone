// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getPropertyType()
// @Override
//     public TypeName getPropertyType() {
//         return ClassName.get(Property.class);
//     }
public class FrameworkTypeLocatorR4_getPropertyType_9_SBTest {

    @Test
    public void testGetPropertyType() {
        FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4();

        TypeName propertyType = locator.getPropertyType();

        // The locator must always deliver a type for the FHIR "Property" element.
        assertNotNull("getPropertyType() must not return null", propertyType);
        assertTrue("getPropertyType() must return a ClassName", propertyType instanceof ClassName);

        ClassName propertyClassName = (ClassName) propertyType;
        assertEquals("Property", propertyClassName.simpleName());
        assertThat(propertyType.toString(), Matchers.endsWith("Property"));

        // Calling the locator twice has to deliver the very same type.
        assertEquals("repeated calls must return the same type", propertyType, locator.getPropertyType());
    }
}
