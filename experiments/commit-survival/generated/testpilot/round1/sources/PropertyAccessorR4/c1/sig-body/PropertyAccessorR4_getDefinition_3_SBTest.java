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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getDefinition()
// @Override
//     public String getDefinition() {
//         return this.property.getDefinition();
//     }
public class PropertyAccessorR4_getDefinition_3_SBTest {

    private static final String DEFINITION = "r4-property-definition";

    @Test
    public void testGetDefinition() throws Exception {
        // the property the accessor delegates to
        Class<?> propertyType = propertyType();
        Object property = stubbedProperty(propertyType);

        // the accessor under test, wired with that property
        PropertyAccessorR4 accessor = newAccessor(property);

        // getDefinition() must simply forward to the property
        assertThat(accessor.getDefinition(), Matchers.equalTo(DEFINITION));
        assertEquals(DEFINITION, accessor.getDefinition());
    }

    /** The declared type of the {@code property} field of the accessor. */
    private static Class<?> propertyType() {
        Field field = propertyField();
        if (field != null) {
            return field.getType();
        }
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && !parameters[0].isPrimitive()) {
                return parameters[0];
            }
        }
        throw new AssertionError("Cannot determine the type of the property of "
                + PropertyAccessorR4.class.getName());
    }

    /** Looks up the (possibly inherited) {@code property} field. */
    private static Field propertyField() {
        for (Class<?> type = PropertyAccessorR4.class; type != null && type != Object.class;
             type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("property");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super class
            }
        }
        return null;
    }

    /** Creates a mock property whose {@code getDefinition()} returns {@link #DEFINITION}. */
    private static Object stubbedProperty(Class<?> propertyType) throws Exception {
        Object property = Mockito.mock(propertyType);
        Method getDefinition = method(propertyType, "getDefinition");
        assertNotNull("The property type must declare a getDefinition() method", getDefinition);
        Mockito.doReturn(DEFINITION).when(property);
        getDefinition.invoke(property); // records the stubbing
        return property;
    }

    /** Builds an accessor holding the given property (constructor first, partial mock as fallback). */
    private static PropertyAccessorR4 newAccessor(Object property) throws Exception {
        Field field = propertyField();

        Constructor<?>[] constructors = PropertyAccessorR4.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length,
                        right.getParameterTypes().length);
            }
        });

        for (Constructor<?> constructor : constructors) {
            Object[] arguments = argumentsFor(constructor, property);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                PropertyAccessorR4 accessor =
                        (PropertyAccessorR4) constructor.newInstance(arguments);
                if (field == null || property == field.get(accessor)) {
                    return accessor;
                }
            } catch (Exception ignored) {
                // try the next constructor
            }
        }

        // last resort: instantiate without running a constructor and inject the property
        PropertyAccessorR4 accessor =
                Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        if (field != null) {
            field.set(accessor, property);
        }
        return accessor;
    }

    /** Arguments for a constructor, or {@code null} if they cannot be built. */
    private static Object[] argumentsFor(Constructor<?> constructor, Object property) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isInstance(property)) {
                arguments[i] = property;
            } else if (parameterType.isPrimitive()) {
                arguments[i] = defaultValue(parameterType);
            } else if (parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else {
                return null;
            }
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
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
        if (type == char.class) {
            return '\u0000';
        }
        return null;
    }

    /** Finds a no-argument method in the type hierarchy. */
    private static Method method(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // keep searching
            }
        }
        return null;
    }
}
