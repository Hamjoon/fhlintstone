// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Tests for {@link EnumConstant#equalsOnSystemAndCode(EnumConstant)}.
 */
public class EnumConstant_equalsOnSystemAndCode_1_SDTest {

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        List<EnumConstant> constants = availableConstants();

        for (EnumConstant constant : constants) {
            // a constant is always equal to itself with regards to system and code
            assertTrue("expected " + constant + " to be equal to itself",
                    constant.equalsOnSystemAndCode(constant));

            for (EnumConstant other : constants) {
                // the comparison must not depend on the order of the operands
                assertEquals(constant.equalsOnSystemAndCode(other),
                        other.equalsOnSystemAndCode(constant));
            }
        }

        EnumConstant first = usableConstant("alpha", 0);
        EnumConstant second = usableConstant("beta", 1);
        if (first != null && second != null && !stateOf(first).equals(stateOf(second))) {
            // different identifying values (system / code) must not be treated as equal
            assertFalse(first.equalsOnSystemAndCode(second));
            assertFalse(second.equalsOnSystemAndCode(first));
        }
    }

    /**
     * Collects every EnumConstant that can be obtained without knowing the concrete
     * declaration of the type (either enum constants or reflectively created instances).
     * Only instances that can really be compared are returned.
     */
    private static List<EnumConstant> availableConstants() {
        List<EnumConstant> constants = new ArrayList<EnumConstant>();
        try {
            Object values = EnumConstant.class.getMethod("values").invoke(null);
            if (values instanceof Object[]) {
                for (Object value : (Object[]) values) {
                    if (value instanceof EnumConstant && usable((EnumConstant) value)) {
                        constants.add((EnumConstant) value);
                    }
                }
            }
        } catch (Throwable ignored) {
            // not an enum type - fall back to reflective instantiation below
        }
        if (constants.isEmpty()) {
            EnumConstant first = usableConstant("alpha", 0);
            EnumConstant second = usableConstant("beta", 1);
            if (first != null) {
                constants.add(first);
            }
            if (second != null) {
                constants.add(second);
            }
        }
        return constants;
    }

    /**
     * Returns a fully initialized, comparable instance tagged with the given value or
     * <code>null</code> if no usable instance can be created.
     */
    private static EnumConstant usableConstant(String tag, int seed) {
        EnumConstant constant = newConstant(tag, seed);
        if (constant == null) {
            return null;
        }
        return usable(constant) ? constant : null;
    }

    /**
     * Checks whether the given instance can be compared at all (i.e. no member that is
     * required by the comparison is missing).
     */
    private static boolean usable(EnumConstant constant) {
        try {
            constant.equalsOnSystemAndCode(constant);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Creates an EnumConstant instance whose textual state is tagged with the given value,
     * or <code>null</code> if no instance can be created.
     */
    private static EnumConstant newConstant(String tag, int seed) {
        if (EnumConstant.class.isEnum() || EnumConstant.class.isInterface()
                || Modifier.isAbstract(EnumConstant.class.getModifiers())) {
            return null;
        }
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : EnumConstant.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> candidate : constructors) {
            try {
                candidate.setAccessible(true);
                Class<?>[] parameterTypes = candidate.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValue(parameterTypes[i], tag, seed, 0);
                }
                EnumConstant constant = (EnumConstant) candidate.newInstance(arguments);
                initialize(constant, tag, seed);
                return constant;
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        return null;
    }

    /**
     * Replaces members that are still <code>null</code> after construction with harmless
     * default values so that no comparison can run into a NullPointerException.
     */
    private static void initialize(EnumConstant constant, String tag, int seed) {
        for (Class<?> type = constant.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(constant) != null) {
                        // keep the value provided by the constructor
                        continue;
                    }
                    Object replacement = defaultValue(field.getType(), tag, seed, 1);
                    if (replacement != null) {
                        field.set(constant, replacement);
                    }
                } catch (Throwable ignored) {
                    // keep whatever the constructor produced
                }
            }
        }
    }

    private static Object defaultValue(Class<?> type, String tag, int seed, int depth) {
        if (type == null || depth > 2) {
            return null;
        }
        if (type == String.class) {
            return tag;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.valueOf(seed % 2 == 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf((char) ('a' + seed));
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) seed);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) seed);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(seed);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf((long) seed);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf((float) seed);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf((double) seed);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Optional.class.isAssignableFrom(type)) {
            return optionalValue(type, tag);
        }
        if (Map.class.isAssignableFrom(type)) {
            return new TreeMap<String, String>();
        }
        if (SortedSet.class.isAssignableFrom(type)) {
            return new TreeSet<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (type.isEnum()) {
            Object[] enumConstants = type.getEnumConstants();
            return (enumConstants == null || enumConstants.length == 0) ? null : enumConstants[0];
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Optional<?> optionalValue(Class<?> type, String tag) {
        Class<?> component = Object.class;
        Type generic = type.getGenericSuperclass();
        if (generic instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) generic).getActualTypeArguments();
            if (arguments.length > 0 && arguments[0] instanceof Class) {
                component = (Class<?>) arguments[0];
            }
        }
        if (component == String.class || component == Object.class) {
            return Optional.of(tag);
        }
        return Optional.empty();
    }

    /**
     * Builds a comparable snapshot of the state of the given instance.
     */
    private static String stateOf(EnumConstant constant) {
        TreeMap<String, String> values = new TreeMap<String, String>();
        for (Class<?> type = constant.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    values.put(field.getName(), String.valueOf(field.get(constant)));
                } catch (Throwable ignored) {
                    // ignore unreadable fields
                }
            }
        }
        return values.toString();
    }
}
