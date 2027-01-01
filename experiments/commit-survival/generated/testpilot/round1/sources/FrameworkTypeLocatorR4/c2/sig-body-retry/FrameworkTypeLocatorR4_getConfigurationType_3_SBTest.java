// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;

import javax.lang.model.type.TypeMirror;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getConfigurationType()
// @Override
//     public TypeName getConfigurationType() {
//         return ClassName.get(Configuration.class);
//     }
public class FrameworkTypeLocatorR4_getConfigurationType_3_SBTest {

    @Test
    public void testGetConfigurationType() {
        FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4();

        // javax.lang.model.type.TypeName does not exist; the returned type is a TypeMirror
        TypeMirror configurationType = locator.getConfigurationType();

        // The locator must always deliver a type name for the configuration resource.
        assertNotNull("getConfigurationType() must not return null", configurationType);

        // The returned type name describes the FHIR 'Configuration' data type.
        assertThat(
                "getConfigurationType() must describe the Configuration type",
                configurationType.toString(),
                Matchers.containsString("Configuration"));

        // Repeated calls are stable and return an equivalent type name.
        assertEquals(
                "getConfigurationType() must return a consistent type name",
                configurationType,
                locator.getConfigurationType());
    }
}
