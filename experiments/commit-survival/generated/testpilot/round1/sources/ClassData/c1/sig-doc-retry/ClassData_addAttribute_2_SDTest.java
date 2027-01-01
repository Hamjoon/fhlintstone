// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassData_addAttribute_2_SDTest {

    @Test
    public void testAddAttribute() throws Exception {
        ClassData classData = newInstance(ClassData.class);
        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);

        classData.addAttribute(attribute);

        // the added attribute must be kept by the ClassData instance
        assertThat(collectStoredElements(classData), Matchers.hasItem((Object) attribute));
    }

    /**
     * Creates an instance of the given type.
     * <p>
     * If the type can be instantiated directly the constructor with the fewest
     * parameters is used. Types which cannot be instantiated (abstract classes,
     * interfaces, ...) are created without running any constructor and their
     * state is prepared afterwards, so that the real (concrete) methods of the
     * type can be executed on the created instance.
     */
    private static <T> T newInstance(Class<T> type) throws Exception {
        if (!type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
            Constructor<?> chosen = leastParameterConstructor(type);
            if (chosen != null) {
                try {
                    chosen.setAccessible(true);
                    Class<?>[] parameterTypes = chosen.getParameterTypes();
                    Object[] arguments = new Object[parameterTypes.length];
                    for (int i = 0; i < parameterTypes.length; i++) {
                        arguments[i] = defaultValue(parameterTypes[i]);
                    }
                    return type.cast(chosen.newInstance(arguments));
                } catch (RuntimeException | Error error) {
                    throw error;
                } catch (Exception ignored) {
                    // fall back to the constructor less creation below
                }
            }
        }
        return createWithoutConstructor(type);
    }

    private static Constructor<?> leastParameterConstructor(Class<?> type) {
        Constructor<?> chosen = null;
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                return constructor;
            }
            if (chosen == null || constructor.getParameterCount() < chosen.getParameterCount()) {
                chosen = constructor;
            }
        }
        return chosen;
    }

    /**
     * Creates an instance without calling any constructor and prepares the
     * (instance) fields so that the real methods can be used.
     */
    @SuppressWarnings("unchecked")
    private static <T> T createWithoutConstructor(Class<T> type) throws Exception {
        T instance = (T) Mockito.mock(type, Mockito.CALLS_REAL_METHODS);
        initializeFields(instance);
        return instance;
    }

    private static void initializeFields(Object target) {
        for (Class<?> current = target.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, initialValue(field.getType()));
                    }
                } catch (Throwable ignored) {
                    // fields which cannot be handled are simply left untouched
                }
            }
        }
    }

    private static Object initialValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (Map.class.isAssignableFrom(type)) {
            return new LinkedHashMap<Object, Object>();
        }
        if (Set.class.isAssignableFrom(type) || SortedSetLike(type)) {
            return new LinkedHashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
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
        return 0d;
    }

    private static boolean SortedSetLike(Class<?> type) {
        return false;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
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
        return 0d;
    }

    /**
     * Collects every element that is held by the (non static) fields of the given object.
     */
    private static List<Object> collectStoredElements(Object target) throws Exception {
        List<Object> elements = new ArrayList<Object>();
        for (Class<?> current = target.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                addElementsOf(field.get(target), elements);
            }
        }
        return elements;
    }

    private static void addElementsOf(Object value, List<Object> elements) {
        if (value == null) {
            return;
        }
        if (value instanceof Collection) {
            elements.addAll((Collection<?>) value);
            return;
        }
        if (value instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) value;
            elements.addAll(map.values());
            elements.addAll(map.keySet());
            return;
        }
        if (value instanceof Object[]) {
            elements.addAll(Arrays.asList((Object[]) value));
            return;
        }
        elements.add(value);
    }
}
