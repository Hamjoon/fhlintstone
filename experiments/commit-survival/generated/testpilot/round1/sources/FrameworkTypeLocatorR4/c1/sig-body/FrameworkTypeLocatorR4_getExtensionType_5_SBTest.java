// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.hl7.fhir.r4.model.Extension;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getExtensionType()
// @Override
//     public TypeName getExtensionType() {
//         return ClassName.get(Extension.class);
//     }
public class FrameworkTypeLocatorR4_getExtensionType_5_SBTest {

    @Test
    public void testGetExtensionType() {
        FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4();

        TypeName extensionType = locator.getExtensionType();

        // The locator must always deliver a type name for the FHIR R4 Extension class.
        assertThat(extensionType, Matchers.notNullValue());

        // It has to be exactly the JavaPoet representation of org.hl7.fhir.r4.model.Extension.
        assertThat(extensionType, Matchers.is(ClassName.get(Extension.class)));
        assertEquals(ClassName.get(Extension.class), extensionType);

        // Sanity checks on the produced type name.
        assertTrue(extensionType instanceof ClassName);
        ClassName expected = (ClassName) extensionType;
        assertEquals("org.hl7.fhir.r4.model", expected.packageName());
        assertEquals("Extension", expected.simpleName());
        assertEquals("org.hl7.fhir.r4.model.Extension", expected.className());
        assertEquals(Extension.class.getName(), expected.className());
    }
}
