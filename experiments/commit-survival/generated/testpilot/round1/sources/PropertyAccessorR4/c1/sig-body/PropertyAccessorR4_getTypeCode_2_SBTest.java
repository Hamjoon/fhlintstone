// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getTypeCode()
// @Override
//     public String getTypeCode() {
//         return this.property.getTypeCode();
//     }
public class PropertyAccessorR4_getTypeCode_2_SBTest {

    @Test
    public void testGetTypeCode() throws Exception {
        final String expectedTypeCode = "urn:fhlintstone:accessors:model:property-type-code";

        // getTypeCode() merely forwards to the property the accessor has been created with,
        // so a stubbed property is all that is needed to drive this method.
        Field propertyField = null;
        for (Class<?> current = PropertyAccessorR4.class;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                propertyField = current.getDeclaredField("property");
                break;
            } catch (NoSuchFieldException e) {
                // the collaborator is declared further up the class hierarchy
            }
        }
        assertNotNull("PropertyAccessorR4 is expected to hold a 'property' collaborator", propertyField);
        propertyField.setAccessible(true);

        final Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if ("getTypeCode".equals(invocation.getMethod().getName())) {
                    return expectedTypeCode;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        // Build the accessor under test with the stubbed property.
        PropertyAccessorR4 accessor = null;
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue;
            }
            Object[] arguments = new Object[parameterTypes.length];
            boolean takesProperty = false;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(propertyType)) {
                    arguments[i] = property;
                    takesProperty = true;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    arguments[i] = null;
                }
            }
            if (!takesProperty) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                accessor = (PropertyAccessorR4) constructor.newInstance(arguments);
                break;
            } catch (Exception e) {
                // try the next declared constructor
            }
        }

        if (accessor == null) {
            // Fall back to an instance that is created without running any constructor.
            accessor = Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
            propertyField.set(accessor, property);
        }

        // getTypeCode() must return exactly the type code of the wrapped property.
        assertEquals(expectedTypeCode, accessor.getTypeCode());
        assertThat(accessor.getTypeCode(), Matchers.is(expectedTypeCode));
    }
}
