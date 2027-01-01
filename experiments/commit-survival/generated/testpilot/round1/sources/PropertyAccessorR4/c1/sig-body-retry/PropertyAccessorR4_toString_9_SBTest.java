package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR4_toString_9_SBTest {

    /**
     * Small bean that supplies the members (a field and a getter) which are handed over
     * to the accessor under test.
     */
    public static class Sample {

        private String value;

        public String getValue() {
            return this.value;
        }

        public void setValue(final String value) {
            this.value = value;
        }
    }

    @Test
    public void testToString() throws Exception {
        final Field field = Sample.class.getDeclaredField("value");
        final Method getter = Sample.class.getDeclaredMethod("getValue");

        final Object accessor = newAccessor(field, getter);
        assertNotNull("No PropertyAccessorR4 instance could be created", accessor);

        final Object property = readProperty(accessor);
        assertNotNull("The wrapped property of the PropertyAccessorR4 was not initialised", property);

        // PropertyAccessorR4#toString() delegates completely to the wrapped property.
        assertEquals(property.toString(), accessor.toString());
    }

    /**
     * Creates an instance of {@link PropertyAccessorR4} by filling every constructor
     * parameter with a plausible value; the constructor with the most parameters is
     * preferred.
     */
    private static Object newAccessor(final Field field, final Method getter) throws Exception {
        final List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(PropertyAccessorR4.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return right.getParameterCount() - left.getParameterCount();
            }
        });

        final StringBuilder problems = new StringBuilder();
        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            final Object[] arguments = argumentsFor(constructor.getParameterTypes(), field, getter);
            if (arguments == null) {
                problems.append(constructor).append(" -> unsupported parameter types\n");
                continue;
            }
            try {
                return constructor.newInstance(arguments);
            } catch (final InvocationTargetException e) {
                problems.append(constructor).append(" -> ").append(e.getCause()).append('\n');
            } catch (final IllegalArgumentException | InstantiationException | IllegalAccessException e) {
                problems.append(constructor).append(" -> ").append(e).append('\n');
            }
        }
        throw new AssertionError("Unable to instantiate PropertyAccessorR4:\n" + problems);
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes, final Field field, final Method getter) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> type = parameterTypes[i];
            if (Field.class.isAssignableFrom(type)) {
                arguments[i] = field;
            } else if (Method.class.isAssignableFrom(type)) {
                arguments[i] = getter;
            } else if (Class.class.equals(type)) {
                arguments[i] = Sample.class;
            } else if (String.class.equals(type) || CharSequence.class.isAssignableFrom(type)) {
                arguments[i] = field.getName();
            } else if (IAccessorCache.class.isAssignableFrom(type)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else if (boolean.class.equals(type) || Boolean.class.equals(type)) {
                arguments[i] = Boolean.FALSE;
            } else if (int.class.equals(type) || Integer.class.equals(type)) {
                arguments[i] = Integer.valueOf(0);
            } else if (long.class.equals(type) || Long.class.equals(type)) {
                arguments[i] = Long.valueOf(0L);
            } else if (Object.class.equals(type)) {
                arguments[i] = field;
            } else {
                // Anything else (e.g. org.hl7.fhir.r4.model.Property) is created reflectively.
                final Object created = createInstance(type, field, getter);
                if (created == null) {
                    return null;
                }
                arguments[i] = created;
            }
        }
        return arguments;
    }

    /**
     * Builds a usable instance for an arbitrary parameter type: mocks for interfaces and
     * abstract classes, empty arrays for arrays and otherwise a no-arg construction with
     * a few harmless setter calls.
     */
    private static Object createInstance(final Class<?> type, final Field field, final Method getter) {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (final Throwable ignored) {
                return null;
            }
        }
        if (type.isArray()) {
            return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            final Object instance = constructor.newInstance();
            fillSetters(instance, field, getter);
            return instance;
        } catch (final Throwable ignored) {
            return null;
        }
    }

    /**
     * Best effort initialisation of the freshly created object; every failure is ignored
     * because the object is still usable (and printable) without those values.
     */
    private static void fillSetters(final Object target, final Field field, final Method getter) {
        for (final Method method : target.getClass().getMethods()) {
            final String name = method.getName();
            if (method.getParameterTypes().length != 1) {
                continue;
            }
            if (!"setValue".equals(name) && !"setName".equals(name)
                    && !"setUrl".equals(name) && !"setKey".equals(name)) {
                continue;
            }
            final Object argument = valueFor(method.getParameterTypes()[0], field, getter);
            if (argument == null) {
                continue;
            }
            try {
                method.invoke(target, argument);
            } catch (final Throwable ignored) {
                // ignore - the object stays valid
            }
        }
    }

    private static Object valueFor(final Class<?> type, final Field field, final Method getter) {
        if (String.class.equals(type) || CharSequence.class.isAssignableFrom(type)) {
            return field.getName();
        }
        if (boolean.class.equals(type) || Boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (int.class.equals(type) || Integer.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type) || Long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (double.class.equals(type) || Double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        if (float.class.equals(type) || Float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (Class.class.equals(type)) {
            return Sample.class;
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        return null;
    }

    /**
     * Reads the {@code property} member (declared either on the class itself or on one of
     * its super classes) so that the expected {@code toString()} result is known.
     */
    private static Object readProperty(final Object accessor) throws Exception {
        for (Class<?> type = accessor.getClass(); type != null && !Object.class.equals(type); type = type.getSuperclass()) {
            try {
                final Field propertyField = type.getDeclaredField("property");
                propertyField.setAccessible(true);
                return propertyField.get(accessor);
            } catch (final NoSuchFieldException ignored) {
                // continue with the next super class
            }
        }
        return null;
    }
}
