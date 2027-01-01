// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests {@link TypeInformation#addFixedValue(ITypeFixedValue)}.
 *
 * <p>The test only relies on the documented contract of the method under test:
 * every fixed value which is handed over to {@code addFixedValue(...)} has to be
 * kept by the corresponding type information.</p>
 */
public class TypeInformation_addFixedValue_5_SDTest {

    /** Maximum depth which is used while looking for the stored fixed values. */
    private static final int MAX_LOOKUP_DEPTH = 4;

    @Test
    public void testAddFixedValue() {
        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        TypeInformation typeInformation = newTypeInformation();

        typeInformation.addFixedValue(firstValue);
        assertTrue("addFixedValue(...) has to keep the given fixed value",
                isKept(typeInformation, firstValue));

        typeInformation.addFixedValue(secondValue);
        assertTrue("addFixedValue(...) has to keep the second given fixed value",
                isKept(typeInformation, secondValue));
        assertTrue("adding another fixed value must not drop an already added one",
                isKept(typeInformation, firstValue));
    }

    /**
     * Creates an instance of the class under test, using the constructor which
     * needs the least effort. If no constructor can be used, a partially mocked
     * instance (executing the real methods) is used as a fallback.
     */
    private static TypeInformation newTypeInformation() {
        Constructor<?>[] constructors = TypeInformation.class.getDeclaredConstructors();

        Constructor<?> preferred = null;
        for (Constructor<?> constructor : constructors) {
            if (preferred == null || constructor.getParameterCount() < preferred.getParameterCount()) {
                preferred = constructor;
            }
        }

        TypeInformation typeInformation = instantiate(preferred);
        if (typeInformation == null) {
            for (Constructor<?> constructor : constructors) {
                if (constructor != preferred) {
                    typeInformation = instantiate(constructor);
                    if (typeInformation != null) {
                        break;
                    }
                }
            }
        }
        if (typeInformation == null) {
            typeInformation = mockTypeInformation();
        }

        assertNotNull("an instance of " + TypeInformation.class.getName() + " is required", typeInformation);
        return typeInformation;
    }

    private static TypeInformation instantiate(Constructor<?> constructor) {
        if (constructor == null) {
            return null;
        }
        try {
            constructor.setAccessible(true);
            Object[] arguments = new Object[constructor.getParameterCount()];
            for (int i = 0; i < arguments.length; i++) {
                arguments[i] = defaultValueFor(constructor.getParameterTypes()[i]);
            }
            return (TypeInformation) constructor.newInstance(arguments);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static TypeInformation mockTypeInformation() {
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
        for (Field field : fieldsOf(TypeInformation.class)) {
            try {
                field.setAccessible(true);
                if (field.get(typeInformation) != null) {
                    continue;
                }
                if (Collection.class.isAssignableFrom(field.getType())) {
                    field.set(typeInformation, new ArrayList<Object>());
                } else if (Map.class.isAssignableFrom(field.getType())) {
                    field.set(typeInformation, new HashMap<Object, Object>());
                }
            } catch (Throwable ignored) {
                // fields which cannot be initialized are simply skipped
            }
        }
        return typeInformation;
    }

    private static Object defaultValueFor(Class<?> type) {
        if (type == String.class) {
            return "";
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
            return Float.valueOf(0.0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0D);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        return null;
    }

    /** Checks whether the given type information still refers to the given object. */
    private static boolean isKept(TypeInformation typeInformation, Object expected) {
        return containsReference(typeInformation, expected, MAX_LOOKUP_DEPTH);
    }

    private static boolean containsReference(Object candidate, Object expected, int depth) {
        if (candidate == null || depth <= 0) {
            return false;
        }
        if (candidate == expected) {
            return true;
        }
        if (candidate instanceof Collection<?>) {
            for (Object entry : (Collection<?>) candidate) {
                if (containsReference(entry, expected, depth - 1)) {
                    return true;
                }
            }
            return false;
        }
        if (candidate instanceof Map<?, ?>) {
            for (Object entry : ((Map<?, ?>) candidate).values()) {
                if (containsReference(entry, expected, depth - 1)) {
                    return true;
                }
            }
            return false;
        }
        if (candidate.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(candidate); i++) {
                if (containsReference(Array.get(candidate, i), expected, depth - 1)) {
                    return true;
                }
            }
            return false;
        }
        if (!isSearchable(candidate.getClass())) {
            return false;
        }
        for (Field field : fieldsOf(candidate.getClass())) {
            try {
                field.setAccessible(true);
                if (containsReference(field.get(candidate), expected, depth - 1)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // unreadable fields are skipped
            }
        }
        return false;
    }

    private static boolean isSearchable(Class<?> type) {
        String name = type.getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jdk.")
                || name.startsWith("sun.") || name.startsWith("org.mockito.")
                || name.startsWith("net.bytebuddy.") || name.startsWith("kotlin.")) {
            return false;
        }
        return !name.contains("MockitoMock") && !name.contains("$$");
    }

    private static List<Field> fieldsOf(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                fields.add(field);
            }
        }
        return fields;
    }
}
