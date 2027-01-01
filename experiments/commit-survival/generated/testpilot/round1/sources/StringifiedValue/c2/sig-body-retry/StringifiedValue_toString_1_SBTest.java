// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// de.fhlintstone.accessors.model.StringifiedValue
// public String toString()
// @Override
//     public String toString() {
//         return "StringifiedValue [datatype=" + this.datatype + ", value=" + this.value + "]";
//     }
public class StringifiedValue_toString_1_SBTest {

    private static final String DATATYPE = "xs:string";
    private static final String VALUE = "hello world";

    @Test
    public void testToString() throws Exception {
        StringifiedValue instance = createInstance(DATATYPE, VALUE);

        assertNotNull("instance under test must not be null", instance);

        String expected = "StringifiedValue [datatype=" + DATATYPE + ", value=" + VALUE + "]";
        String actual = instance.toString();

        assertEquals(expected, actual);
        assertThat(actual, Matchers.containsString("StringifiedValue"));
        assertThat(actual, Matchers.containsString("datatype=" + DATATYPE));
        assertThat(actual, Matchers.containsString("value=" + VALUE));
    }

    /**
     * Builds a StringifiedValue carrying the given datatype/value pair.
     *
     * <p>The class under test does not necessarily expose a two argument (or even a no argument)
     * constructor, therefore every declared constructor is attempted - starting with the one
     * having the fewest parameters - using best effort arguments. Afterwards the {@code datatype}
     * and {@code value} fields are written reflectively so that the resulting state is correct
     * independently of what the chosen constructor did. If no constructor can be invoked at all,
     * the instance is allocated without running any constructor.</p>
     */
    private static StringifiedValue createInstance(String datatype, String value) throws Exception {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(StringifiedValue.class.getDeclaredConstructors()));
        constructors.sort((a, b) -> Integer.compare(a.getParameterCount(), b.getParameterCount()));

        List<Exception> failures = new ArrayList<>();
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Object[] args = argumentsFor(constructor.getParameterTypes());
                StringifiedValue instance = (StringifiedValue) constructor.newInstance(args);
                applyFields(instance, datatype, value);
                return instance;
            } catch (Throwable t) {
                failures.add(new Exception("constructor " + Arrays.toString(constructor.getParameterTypes())
                        + " could not be used", t));
            }
        }

        // Last resort: create the object without executing any constructor.
        try {
            StringifiedValue instance = allocateWithoutConstructor();
            applyFields(instance, datatype, value);
            return instance;
        } catch (Throwable t) {
            failures.add(new Exception("could not allocate an instance without a constructor", t));
        }

        AssertionError error = new AssertionError(
                "Unable to create a StringifiedValue instance for the test");
        for (Exception failure : failures) {
            error.addSuppressed(failure);
        }
        throw error;
    }

    /** Best effort argument list for the given parameter types. */
    private static Object[] argumentsFor(Class<?>[] parameterTypes) {
        Object[] args = new Object[parameterTypes.length];
        int stringSlot = 0;
        for (int i = 0; i < parameterTypes.length; i++) {
            args[i] = argumentFor(parameterTypes[i], stringSlot);
            if (isStringLike(parameterTypes[i])) {
                stringSlot++;
            }
        }
        return args;
    }

    private static boolean isStringLike(Class<?> type) {
        return type == String.class || type == Object.class || CharSequence.class.isAssignableFrom(type);
    }

    private static Object argumentFor(Class<?> type, int stringSlot) {
        if (isStringLike(type)) {
            return stringSlot == 0 ? DATATYPE : VALUE;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        return null;
    }

    private static void applyFields(StringifiedValue target, String datatype, String value) {
        setFieldQuietly(target, "datatype", datatype);
        setFieldQuietly(target, "value", value);
    }

    private static void setFieldQuietly(Object target, String fieldName, Object fieldValue) {
        try {
            Field field = findField(target.getClass(), fieldName);
            field.setAccessible(true);
            field.set(target, fieldValue);
        } catch (Throwable ignored) {
            // the constructor may already have provided a usable value
        }
    }

    /** Allocates an instance without invoking any constructor. */
    private static StringifiedValue allocateWithoutConstructor() throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        return (StringifiedValue) allocateInstance.invoke(unsafe, StringifiedValue.class);
    }

    private static Field findField(Class<?> type, String fieldName) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
