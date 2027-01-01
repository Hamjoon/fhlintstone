// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.property.hasCode()) {
//             return Optional.of(this.property.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptPropertyComponentAccessorR4_getCode_1_SBTest {

    @Test
    public void testGetCode() throws Exception {
        // Create the accessor without running its construction logic and inject a
        // stand-in for the wrapped property object (the only collaborator of getCode()).
        ConceptPropertyComponentAccessorR4 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        Field propertyField = null;
        for (Class<?> c = ConceptPropertyComponentAccessorR4.class; c != null; c = c.getSuperclass()) {
            try {
                propertyField = c.getDeclaredField("property");
                break;
            } catch (NoSuchFieldException ignore) {
                // look for the field in the super classes as well
            }
        }
        assertNotNull("ConceptPropertyComponentAccessorR4 must hold a 'property' field", propertyField);
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);
        propertyField.set(accessor, property);

        Method hasCode = propertyType.getMethod("hasCode");
        Method getCode = propertyType.getMethod("getCode");

        // 1st branch: the property does carry a code -> the code is wrapped in an Optional
        Mockito.when((Boolean) hasCode.invoke(property)).thenReturn(true);
        Mockito.when((String) getCode.invoke(property)).thenReturn("http://loinc.org#8867-4");

        Optional<String> code = accessor.getCode();
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when the property has a code", code.isPresent());
        assertThat(code.get(), Matchers.equalTo("http://loinc.org#8867-4"));

        // 2nd branch: the property carries no code -> Optional.empty()
        Mockito.when((Boolean) hasCode.invoke(property)).thenReturn(false);

        Optional<String> emptyCode = accessor.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));
    }
}
