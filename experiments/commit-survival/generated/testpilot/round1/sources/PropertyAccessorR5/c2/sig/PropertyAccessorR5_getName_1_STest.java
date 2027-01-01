// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getName()
public class PropertyAccessorR5_getName_1_STest {

    /** The property name that is handed to the accessor whenever a String is accepted. */
    private static final String PROPERTY_NAME = "propertyName";

    @Test
    public void testGetName() throws Exception {
        PropertyAccessorR5 accessor = newPropertyAccessor();

        String name = accessor.getName();

        // getName() has to deliver the name of the property that is accessed.
        assertNotNull("PropertyAccessorR5#getName() must not return null", name);
        assertFalse("PropertyAccessorR5#getName() must not return an empty name", name.isEmpty());

        // The reported name is part of the accessor's state, therefore it stays stable.
        assertEquals("PropertyAccessorR5#getName() must return the same name on every call",
                name, accessor.getName());
    }

    /**
     * Builds a {@link PropertyAccessorR5} instance without depending on one exact constructor
     * signature: a constructor that accepts the property name directly is preferred, otherwise
     * the remaining constructors are filled with harmless dummy values.
     */
    private static PropertyAccessorR5 newPropertyAccessor() throws Exception {
        Constructor<?>[] constructors = PropertyAccessorR5.class.getConstructors();

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == String.class) {
                return cast(constructor.newInstance(PROPERTY_NAME));
            }
        }

        RuntimeException lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameters = constructor.getParameterTypes();
            Object[] arguments = new Object[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                arguments[i] = dummyValue(parameters[i]);
            }
            try {
                return cast(constructor.newInstance(arguments));
            } catch (Exception e) {
                lastFailure = new RuntimeException(e);
            }
        }

        throw new AssertionError("Could not create an instance of "
                + PropertyAccessorR5.class.getName(), lastFailure);
    }

    private static PropertyAccessorR5 cast(Object accessor) {
        return PropertyAccessorR5.class.cast(accessor);
    }

    private static Object dummyValue(Class<?> type) {
        if (type == String.class) {
            return PROPERTY_NAME;
        }
        if (type == Class.class) {
            return SampleBean.class;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    /** Simple bean used as a stand-in for whatever target type the accessor expects. */
    private static class SampleBean {

        private String propertyName = "sampleValue";

        public String getPropertyName() {
            return propertyName;
        }

        public void setPropertyName(String propertyName) {
            this.propertyName = propertyName;
        }
    }
}
