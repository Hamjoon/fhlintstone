// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

public class ConceptPropertyComponentAccessorR4_getCode_1_SBUTest {

    @Test
    public void testGetCode() throws Exception {
        final String expectedCode = "1234-5";

        // Create the accessor without running its constructor (so the wrapped property can be
        // injected afterwards) while making sure that the real implementation of getCode()
        // is executed instead of a stubbed one.
        final ConceptPropertyComponentAccessorR4 accessor = Mockito.mock(
                ConceptPropertyComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("the accessor could not be created", accessor);

        // getCode() evaluates this.property -> look that field up in the whole hierarchy.
        Field propertyField = null;
        for (Class<?> type = ConceptPropertyComponentAccessorR4.class;
             propertyField == null && type != null;
             type = type.getSuperclass()) {
            try {
                propertyField = type.getDeclaredField("property");
            } catch (final NoSuchFieldException ignored) {
                // keep searching in the super class
            }
        }
        assertNotNull("the accessor does not expose a 'property' field", propertyField);
        propertyField.setAccessible(true);

        final Class<?> propertyType = propertyField.getType();
        final Constructor<?> propertyConstructor = propertyType.getDeclaredConstructor();
        propertyConstructor.setAccessible(true);
        final Object property = propertyConstructor.newInstance();
        propertyField.set(accessor, property);

        // 1) the wrapped property carries no code -> Optional.empty()
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.<String>empty()));

        // 2) put a code onto the wrapped property
        Method stringCodeSetter = null;
        Method elementCodeSetter = null;
        for (final Method method : propertyType.getMethods()) {
            if (!"setCode".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            if (method.getParameterTypes()[0] == String.class) {
                stringCodeSetter = method;
            } else if (elementCodeSetter == null) {
                elementCodeSetter = method;
            }
        }

        if (stringCodeSetter != null) {
            stringCodeSetter.invoke(property, expectedCode);
        } else {
            // the code is kept in a dedicated element (e.g. a code/string type)
            assertNotNull("no suitable 'setCode' method found on " + propertyType.getName(),
                    elementCodeSetter);
            final Class<?> codeElementType = elementCodeSetter.getParameterTypes()[0];
            final Constructor<?> codeElementConstructor = codeElementType.getDeclaredConstructor();
            codeElementConstructor.setAccessible(true);
            final Object codeElement = codeElementConstructor.newInstance();

            Method valueWriter = null;
            for (final Method method : codeElementType.getMethods()) {
                if (method.getParameterCount() == 1
                        && method.getParameterTypes()[0] == String.class
                        && ("setValue".equals(method.getName())
                        || "setCode".equals(method.getName()))) {
                    valueWriter = method;
                    break;
                }
            }
            if (valueWriter != null) {
                valueWriter.invoke(codeElement, expectedCode);
            } else {
                Field valueField = null;
                for (Class<?> type = codeElementType;
                     valueField == null && type != null;
                     type = type.getSuperclass()) {
                    try {
                        valueField = type.getDeclaredField("value");
                    } catch (final NoSuchFieldException ignored) {
                        // keep searching in the super class
                    }
                }
                assertNotNull("no way to set a value on " + codeElementType.getName(), valueField);
                valueField.setAccessible(true);
                valueField.set(codeElement, expectedCode);
            }
            elementCodeSetter.invoke(property, codeElement);
        }

        // 3) the wrapped property carries a code -> Optional holding that code
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(expectedCode)));
    }
}
