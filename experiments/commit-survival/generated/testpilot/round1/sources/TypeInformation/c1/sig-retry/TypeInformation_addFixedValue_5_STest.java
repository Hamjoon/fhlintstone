package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests {@code TypeInformation#addFixedValue(ITypeFixedValue)}.
 *
 * <p>The test verifies that a fixed value handed over to {@code addFixedValue} really is
 * taken over by the {@link TypeInformation} instance (and therefore that the instance is
 * modified by the call).</p>
 */
public class TypeInformation_addFixedValue_5_STest {

    @Test
    public void testAddFixedValue() throws Exception {
        TypeInformation typeInformation = newTypeInformation();
        assertNotNull("Unable to create a TypeInformation instance for the test.", typeInformation);

        ITypeFixedValue fixedValue = Mockito.mock(ITypeFixedValue.class);
        assertNotNull(fixedValue);

        // make sure every writable container field can receive entries
        initialiseWritableFields(typeInformation);

        String stateBefore = describeState(typeInformation);

        typeInformation.addFixedValue(fixedValue);

        String stateAfter = describeState(typeInformation);

        assertTrue("addFixedValue(...) did not take over the given fixed value.",
                stores(typeInformation, fixedValue) || !stateBefore.equals(stateAfter));
    }

    /**
     * Creates a {@link TypeInformation} instance: first by using one of the declared
     * constructors (simplest signature first), as a last resort without invoking a
     * constructor at all.
     */
    private static TypeInformation newTypeInformation() {
        List<Constructor<?>> constructors = new ArrayList<>();
        for (Constructor<?> constructor : TypeInformation.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createArgument(parameterTypes[i]);
                }
                return (TypeInformation) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        try {
            return Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Builds a usable argument for a constructor parameter. Interfaces are mocked, but
     * collection/map/array types get real (empty) instances, because a mock would never
     * really store anything and a {@code null} would break the object under test.
     */
    private static Object createArgument(final Class<?> type) {
        try {
            if (type.isPrimitive()) {
                return primitiveDefault(type);
            }
            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }
            if (type.isEnum()) {
                final Object[] constants = type.getEnumConstants();
                if (constants != null && constants.length > 0) {
                    return constants[0];
                }
                return null;
            }
            if (type == String.class) {
                return "";
            }
            if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
                final Object empty = createEmptyContainer(type);
                if (empty != null) {
                    return empty;
                }
                return Mockito.mock(type);
            }
            try {
                final Constructor<?> noArg = type.getDeclaredConstructor();
                noArg.setAccessible(true);
                return noArg.newInstance();
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object createEmptyContainer(final Class<?> type) {
        if (type.isArray() && !type.isPrimitive()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        return null;
    }

    private static Object primitiveDefault(final Class<?> type) {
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
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    /**
     * Fills every container field that is still {@code null} with an empty container.
     * Final (non static) fields are handled as well, because otherwise a list that was
     * assigned {@code null} by a constructor could never be repaired.
     */
    private static void initialiseWritableFields(final TypeInformation target) {
        for (Field field : declaredFields(target.getClass())) {
            final int modifiers = field.getModifiers();
            if (field.isSynthetic()) {
                continue;
            }
            try {
                field.setAccessible(true);
                if (field.get(target) != null) {
                    continue;
                }
                final Object replacement = createEmptyContainer(field.getType());
                if (replacement == null) {
                    continue;
                }
                final Object receiver = Modifier.isStatic(modifiers) ? null : target;
                field.set(receiver, replacement);
            } catch (Throwable ignored) {
                // ignore fields that cannot be initialised
            }
        }
    }

    private static boolean stores(final TypeInformation target, final Object fixedValue) {
        for (Field field : declaredFields(target.getClass())) {
            if (field.isSynthetic()) {
                continue;
            }
            try {
                field.setAccessible(true);
                if (holds(field.get(target), fixedValue)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // ignore unreadable fields
            }
        }
        return false;
    }

    private static boolean holds(final Object container, final Object fixedValue) {
        if (container == fixedValue) {
            return true;
        }
        if (container instanceof Collection) {
            return ((Collection<?>) container).contains(fixedValue);
        }
        if (container instanceof Map) {
            return ((Map<?, ?>) container).containsValue(fixedValue);
        }
        if (container != null && container.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(container); i++) {
                if (Array.get(container, i) == fixedValue) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String describeState(final TypeInformation target) {
        final StringBuilder description = new StringBuilder(target.getClass().getName());
        for (Field field : declaredFields(target.getClass())) {
            if (field.isSynthetic()) {
                continue;
            }
            description.append('\n').append(field.getName()).append('=');
            try {
                field.setAccessible(true);
                final Object value = field.get(target);
                if (value instanceof Collection) {
                    description.append("collection(").append(((Collection<?>) value).size()).append(')');
                } else if (value instanceof Map) {
                    description.append("map(").append(((Map<?, ?>) value).size()).append(')');
                } else if (value != null && value.getClass().isArray()) {
                    description.append("array(").append(Array.getLength(value)).append(')');
                } else {
                    description.append(value);
                }
            } catch (Throwable ignored) {
                description.append("<unreadable>");
            }
        }
        return description.toString();
    }

    private static List<Field> declaredFields(final Class<?> type) {
        final List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                fields.add(field);
            }
        }
        return fields;
    }
}
