// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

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
     * Creates an instance of the given type, preferring a no arg constructor.
     */
    private static <T> T newInstance(Class<T> type) throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                chosen = constructor;
                break;
            }
            if (chosen == null || constructor.getParameterCount() < chosen.getParameterCount()) {
                chosen = constructor;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("No constructor found for " + type);
        }
        chosen.setAccessible(true);
        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return type.cast(chosen.newInstance(arguments));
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
