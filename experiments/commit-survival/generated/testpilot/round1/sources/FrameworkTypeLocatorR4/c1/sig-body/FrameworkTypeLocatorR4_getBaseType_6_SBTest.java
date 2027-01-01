// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.hl7.fhir.r4.model.Base;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_getBaseType_6_SBTest {

    @Test
    public void testGetBaseType() {
        // Create an instance whose real implementation is used, so that the
        // production code of getBaseType() is executed (no constructor arguments needed).
        FrameworkTypeLocatorR4 locator =
                Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);

        TypeName baseType = locator.getBaseType();

        // The returned type name must not be null ...
        assertNotNull("getBaseType() must not return null", baseType);

        // ... and it must be the type name of org.hl7.fhir.r4.model.Base ...
        assertThat(baseType, Matchers.is((TypeName) ClassName.get(Base.class)));

        // ... which is verified additionally by its string representation.
        assertEquals("org.hl7.fhir.r4.model.Base", baseType.toString());
        assertTrue(baseType.equals(ClassName.get("org.hl7.fhir.r4.model", "Base")));
    }
}
