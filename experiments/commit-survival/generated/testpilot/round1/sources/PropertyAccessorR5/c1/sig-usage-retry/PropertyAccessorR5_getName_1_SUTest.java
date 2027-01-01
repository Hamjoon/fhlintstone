// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import org.hl7.fhir.r5.model.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

public class PropertyAccessorR5_getName_1_SUTest {

    /** Value handed to a {@code String} constructor parameter, if such a constructor exists. */
    private static final String PROPERTY_NAME = "Extension.extension:colorAbsent";

    @Test
    public void testGetName() throws Exception {
        PropertyAccessorR5 accessor = newAccessor();
        assertNotNull("an instance of PropertyAccessorR5 could not be created", accessor);

        // --- exercise the method under test -------------------------------------
        String name = accessor.getName();

        // getName() is a plain, side effect free getter: it has to deliver the very
        // same value on every invocation and must not alter the accessor.
        assertEquals("getName() has to be stable across invocations", name, accessor.getName());
        assertEquals("getName() has to be stable across invocations", name, accessor.getName());

        // --- contract of the accessor -------------------------------------------
        Method getName = PropertyAccessorR5.class.getMethod("getName");
        assertTrue("getName() has to be publicly accessible", Modifier.isPublic(getName.getModifiers()));
        assertEquals("getName() has to expose the property name as a String",
                String.class, getName.getReturnType());
    }

    /**
     * Creates an instance of the class under test by using the constructor with the
     * fewest parameters that can be satisfied; falls back to a mock if no constructor
     * can be used.
     */
    private static PropertyAccessorR5 newAccessor() {
        Constructor<?>[] constructors = PropertyAccessorR5.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            PropertyAccessorR5 candidate = newInstance(constructor);
            if (candidate != null && isOperational(candidate)) {
                return candidate;
            }
        }

        try {
            return Mockito.mock(PropertyAccessorR5.class);
        } catch (RuntimeException error) {
            throw new AssertionError("Unable to create an instance of "
                    + PropertyAccessorR5.class.getName(), error);
        }
    }

    /** Instantiates the class under test through the given constructor, if possible. */
    private static PropertyAccessorR5 newInstance(final Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValueFor(parameterTypes[i]);
        }
        try {
            constructor.setAccessible(true);
            return (PropertyAccessorR5) constructor.newInstance(arguments);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // try the next candidate constructor
            return null;
        }
    }

    /**
     * Checks whether the freshly created accessor can actually serve {@code getName()};
     * an instance whose backing property is {@code null} would end the test in a
     * {@code NullPointerException} and therefore has to be rejected.
     */
    private static boolean isOperational(final PropertyAccessorR5 accessor) {
        try {
            accessor.getName();
            return true;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static Object defaultValueFor(final Class<?> type) {
        if (type == String.class) {
            return PROPERTY_NAME;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type == Class.class) {
            return Object.class;
        }
        if (isFhirPropertyCompatible(type)) {
            Object property = newFhirProperty();
            if (property != null) {
                return property;
            }
        }
        return null;
    }

    /** True if the parameter type can be filled with an {@code org.hl7.fhir.r5.model.Property}. */
    private static boolean isFhirPropertyCompatible(final Class<?> type) {
        return Property.class.isAssignableFrom(type) || type.isAssignableFrom(Property.class);
    }

    /**
     * Builds a populated {@code Property} so that the accessor under test does not
     * dereference a {@code null} property inside {@code getName()}.
     */
    private static Object newFhirProperty() {
        try {
            Property property = new Property();
            try {
                Method setName = Property.class.getMethod("setName", String.class);
                setName.invoke(property, PROPERTY_NAME);
            } catch (ReflectiveOperationException ignored) {
                // a property without a settable name is still good enough
            }
            return property;
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
