// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getPropertyType()
// @Override
//     public TypeName getPropertyType() {
//         return ClassName.get(Property.class);
//     }
public class FrameworkTypeLocatorR4_getPropertyType_9_SBTest {

    @Test
    public void testGetPropertyType() throws Exception {
        // Create the locator without relying on its constructor signature:
        // the real implementation of getPropertyType() is executed.
        FrameworkTypeLocatorR4 locator =
                Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);

        TypeName propertyType = locator.getPropertyType();

        // The result must never be null and must be a concrete class name.
        assertThat("getPropertyType() must not return null", propertyType, Matchers.notNullValue());
        assertThat(propertyType, Matchers.instanceOf(ClassName.class));

        ClassName className = (ClassName) propertyType;

        // The referenced type is the "Property" type of the framework.
        assertEquals("Property", className.simpleName());
        assertTrue("Unexpected canonical name: " + className.canonicalName(),
                className.canonicalName().equals("Property")
                        || className.canonicalName().endsWith(".Property"));
        assertFalse("The property type must not be a primitive type", className.isPrimitive());

        // The returned type name really resolves to a class named "Property".
        Class<?> propertyClass = Class.forName(className.canonicalName());
        assertEquals("Property", propertyClass.getSimpleName());
        assertEquals(ClassName.get(propertyClass), className);

        // Repeated invocations deliver the very same (cached) type name.
        assertEquals(className, locator.getPropertyType());
    }
}
