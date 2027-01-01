// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addAttribute(IClassAttribute attribute)
public class ClassData_addAttribute_2_STest {

    @Test
    public void testAddAttribute() throws Exception {
        // ClassData is abstract -> it cannot be instantiated directly.
        // Therefore an instance which delegates to the real implementation is used.
        ClassData classData = newClassDataInstance();
        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);
        assertNotNull("mock attribute must be created", attribute);

        // exercise the method under test
        classData.addAttribute(attribute);

        // the added attribute has to be kept by the ClassData instance:
        // look for it in every readable collection/array of the object
        List<String> holders = new ArrayList<String>();

        for (Method method : ClassData.class.getMethods()) {
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            Object value;
            try {
                method.setAccessible(true);
                value = method.invoke(classData);
            } catch (Throwable ignored) {
                continue;
            }
            if (holds(value, attribute)) {
                holders.add(method.getName());
            }
        }

        for (Field field : allDeclaredFields(ClassData.class)) {
            field.setAccessible(true);
            Object value;
            try {
                value = field.get(classData);
            } catch (Throwable ignored) {
                continue;
            }
            if (holds(value, attribute)) {
                holders.add(field.getName());
            }
        }

        assertFalse("addAttribute() did not store the given attribute in the ClassData instance",
                holders.isEmpty());
    }

    /**
     * Creates an object which behaves like a real ClassData instance although the
     * class itself is abstract: every call is delegated to the real implementation.
     * Empty containers are initialised so that the real implementation is able to
     * store the added attribute.
     */
    private static ClassData newClassDataInstance() throws Exception {
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);
        initializeEmptyContainers(classData);
        return classData;
    }

    private static void initializeEmptyContainers(Object target) {
        for (Field field : allDeclaredFields(target.getClass())) {
            int modifiers = field.getModifiers();
            if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                continue;
            }
            Class<?> type = field.getType();
            try {
                field.setAccessible(true);
                if (field.get(target) != null) {
                    continue;
                }
                Object initialValue = null;
                if (List.class.isAssignableFrom(type)) {
                    initialValue = new ArrayList<Object>();
                } else if (Set.class.isAssignableFrom(type)) {
                    initialValue = new HashSet<Object>();
                } else if (Map.class.isAssignableFrom(type)) {
                    initialValue = new HashMap<Object, Object>();
                } else if (Collection.class.isAssignableFrom(type)) {
                    initialValue = new ArrayList<Object>();
                }
                if (initialValue != null) {
                    field.set(target, initialValue);
                }
            } catch (Throwable ignored) {
                // ignore fields which cannot be handled
            }
        }
    }

    private static List<Field> allDeclaredFields(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                fields.add(field);
            }
            current = current.getSuperclass();
        }
        return fields;
    }

    private static boolean holds(Object container, Object attribute) {
        if (container == null) {
            return false;
        }
        if (container instanceof Collection) {
            return ((Collection<?>) container).contains(attribute);
        }
        if (container instanceof Map) {
            return ((Map<?, ?>) container).containsValue(attribute);
        }
        if (container.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(container); i++) {
                if (attribute.equals(Array.get(container, i))) {
                    return true;
                }
            }
        }
        return false;
    }
}
