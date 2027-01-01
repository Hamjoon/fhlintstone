// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// The type returned by FrameworkTypeLocatorR4#getConfigurationType() is the
// JavaPoet type name (ClassName extends TypeName), NOT javax.lang.model.type.TypeName
// (which does not exist - javax.lang.model.type only knows TypeMirror).
import com.squareup.javapoet.TypeName;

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

        TypeName configurationType = locator.getConfigurationType();

        // the locator must always deliver a configuration type
        assertNotNull("getConfigurationType() must not return null", configurationType);

        // the delivered type has to describe the FHIR 'Configuration' type
        String typeName = configurationType.toString();
        assertThat(typeName, Matchers.notNullValue());
        assertThat(typeName, Matchers.containsString("Configuration"));
        assertThat(typeName, Matchers.endsWith("Configuration"));

        // the reported configuration type is stable (no side effects, no random results)
        assertEquals(configurationType, locator.getConfigurationType());
        assertEquals(configurationType.toString(), locator.getConfigurationType().toString());
    }
}
