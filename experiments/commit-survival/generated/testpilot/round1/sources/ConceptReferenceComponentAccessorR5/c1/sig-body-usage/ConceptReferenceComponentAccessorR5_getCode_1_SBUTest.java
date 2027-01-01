// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR5_getCode_1_SBUTest {

    @Test
    public void testGetCode() throws Exception {
        // Resolve the declared type of the wrapped component through reflection so the
        // test does not hard-code the concrete FHIR type name.
        java.lang.reflect.Field componentField =
                ConceptReferenceComponentAccessorR5.class.getDeclaredField("component");
        componentField.setAccessible(true);
        Class<?> componentType = componentField.getType();

        // Build a mock of the component that reports having a code.
        Object component = Mockito.mock(componentType);

        Object hasCodeResult = componentType.getMethod("hasCode").invoke(component);
        Mockito.when(hasCodeResult).thenReturn(true);

        Object codeResult = componentType.getMethod("getCode").invoke(component);
        Mockito.when(codeResult).thenReturn("LOINC#1234-5");

        // Instantiate the accessor, filling any additional constructor parameters.
        ConceptReferenceComponentAccessorR5 accessor = null;
        for (java.lang.reflect.Constructor<?> ctor :
                ConceptReferenceComponentAccessorR5.class.getConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 1 && params[0].isAssignableFrom(componentType)) {
                Object[] args = new Object[params.length];
                args[0] = component;
                for (int i = 1; i < params.length; i++) {
                    if (params[i] == IAccessorCache.class) {
                        args[i] = Mockito.mock(IAccessorCache.class);
                    } else {
                        args[i] = null;
                    }
                }
                accessor = (ConceptReferenceComponentAccessorR5) ctor.newInstance(args);
                break;
            }
        }
        assertNotNull("Could not instantiate the accessor under test", accessor);

        java.util.Optional<String> result = accessor.getCode();

        assertThat(result, Matchers.equalTo(java.util.Optional.of("LOINC#1234-5")));
    }
}
