package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link PropertyAccessorR5#isList()}, which simply delegates the
 * "list" information to the wrapped property.
 *
 * <p>The type of the wrapped property is resolved reflectively, therefore this
 * test compiles and runs independently of the package that property type is
 * declared in.</p>
 */
public class PropertyAccessorR5_isList_8_SBTest {

    @Test
    public void testIsList() throws Throwable {
        Class<?> propertyType = resolvePropertyType(PropertyAccessorR5.class);
        Method isList = noArgMethod(propertyType, "isList");

        Object property = Mockito.mock(propertyType);

        // the wrapped property reports a list -> the accessor must report a list
        stubIsList(isList, property, true);
        PropertyAccessorR5 accessor = newAccessor(property, propertyType);
        assertTrue("isList() must delegate to the wrapped property", accessor.isList());

        // the wrapped property reports no list -> the accessor must report no list
        stubIsList(isList, property, false);
        assertFalse("isList() must delegate to the wrapped property", accessor.isList());

        // the accessor must have asked the wrapped property exactly twice
        isList.invoke(Mockito.verify(property, Mockito.times(2)));
    }

    // ------------------------------------------------------------- helpers

    /** Records a stubbing of {@code isList()} on the given mock. */
    private static void stubIsList(Method isList, Object mock, boolean value) throws Exception {
        Object recorded = isList.invoke(mock); // registers the invocation on the mock
        Mockito.when(recorded).thenReturn(value);
    }

    /** Creates the accessor with the mocked property injected. */
    private static PropertyAccessorR5 newAccessor(Object property, Class<?> propertyType) throws Exception {
        // 1) constructor that takes exactly the property
        for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && compatible(parameters[0], propertyType)) {
                constructor.setAccessible(true);
                return cast(constructor.newInstance(property));
            }
        }

        // 2) constructor that takes the property plus further arguments
        for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (containsProperty(parameters, propertyType)) {
                constructor.setAccessible(true);
                Object[] arguments = new Object[parameters.length];
                for (int i = 0; i < parameters.length; i++) {
                    arguments[i] = compatible(parameters[i], propertyType) ? property : defaultValue(parameters[i]);
                }
                return cast(constructor.newInstance(arguments));
            }
        }

        // 3) no argument constructor followed by field or setter injection
        try {
            Constructor<?> constructor = PropertyAccessorR5.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            PropertyAccessorR5 accessor = cast(constructor.newInstance());

            for (Field field : allFields(PropertyAccessorR5.class)) {
                if (compatible(field.getType(), propertyType)) {
                    field.setAccessible(true);
                    field.set(accessor, property);
                    return accessor;
                }
            }
            for (Method method : allMethods(PropertyAccessorR5.class)) {
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length == 1 && compatible(parameters[0], propertyType)) {
                    method.setAccessible(true);
                    method.invoke(accessor, property);
                    return accessor;
                }
            }
        } catch (NoSuchMethodException ignored) {
            // no default constructor available
        }

        throw new IllegalStateException("Unable to inject the mocked property into "
                + PropertyAccessorR5.class.getName());
    }

    /** Determines the type of the property wrapped by the accessor. */
    private static Class<?> resolvePropertyType(Class<?> accessorType) {
        for (Constructor<?> constructor : accessorType.getDeclaredConstructors()) {
            for (Class<?> parameter : constructor.getParameterTypes()) {
                if (isPropertyType(parameter)) {
                    return parameter;
                }
            }
        }
        for (Method method : allMethods(accessorType)) {
            for (Class<?> parameter : method.getParameterTypes()) {
                if (isPropertyType(parameter)) {
                    return parameter;
                }
            }
        }
        for (Field field : allFields(accessorType)) {
            if (isPropertyType(field.getType())) {
                return field.getType();
            }
        }
        throw new IllegalStateException("Unable to determine the type of the wrapped property of "
                + accessorType.getName());
    }

    private static boolean isPropertyType(Class<?> type) {
        if (type == null || type.isPrimitive() || type.isArray() || type.isEnum()) {
            return false;
        }
        String name = type.getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jakarta.")
                || name.startsWith("sun.") || name.startsWith("com.sun.")) {
            return false;
        }
        try {
            Class<?> returnType = noArgMethod(type, "isList").getReturnType();
            return boolean.class.equals(returnType) || Boolean.class.equals(returnType);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Method noArgMethod(Class<?> type, String name) throws NoSuchMethodException {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException ignored) {
            // fall back to a non public method of the hierarchy
        }
        for (Method method : allMethods(type)) {
            if (method.getName().equals(name) && method.getParameterTypes().length == 0) {
                return method;
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + name + "()");
    }

    private static boolean compatible(Class<?> declared, Class<?> actual) {
        return declared.isAssignableFrom(actual) || actual.isAssignableFrom(declared);
    }

    private static boolean containsProperty(Class<?>[] parameters, Class<?> propertyType) {
        for (Class<?> parameter : parameters) {
            if (compatible(parameter, propertyType)) {
                return true;
            }
        }
        return false;
    }

    private static Object defaultValue(Class<?> type) {
        if (boolean.class.equals(type) || Boolean.class.equals(type)) return Boolean.FALSE;
        if (byte.class.equals(type) || Byte.class.equals(type)) return Byte.valueOf((byte) 0);
        if (short.class.equals(type) || Short.class.equals(type)) return Short.valueOf((short) 0);
        if (int.class.equals(type) || Integer.class.equals(type)) return Integer.valueOf(0);
        if (long.class.equals(type) || Long.class.equals(type)) return Long.valueOf(0L);
        if (float.class.equals(type) || Float.class.equals(type)) return Float.valueOf(0F);
        if (double.class.equals(type) || Double.class.equals(type)) return Double.valueOf(0D);
        if (char.class.equals(type) || Character.class.equals(type)) return Character.valueOf(' ');
        if (String.class.equals(type)) return "";
        return null;
    }

    private static PropertyAccessorR5 cast(Object instance) {
        return (PropertyAccessorR5) instance;
    }

    private static List<Method> allMethods(Class<?> type) {
        List<Method> methods = new ArrayList<Method>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                methods.add(method);
            }
        }
        return methods;
    }

    private static List<Field> allFields(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                fields.add(field);
            }
        }
        return fields;
    }
}
