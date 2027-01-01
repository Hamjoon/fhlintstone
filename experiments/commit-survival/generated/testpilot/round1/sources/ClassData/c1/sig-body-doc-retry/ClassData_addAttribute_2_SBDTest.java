// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

public class ClassData_addAttribute_2_SBDTest {

    @Test
    public void testAddAttribute() throws Exception {
        // Create the object under test without relying on one concrete constructor signature.
        ClassData classData = createClassData();
        assertNotNull("An instance of ClassData could not be created", classData);

        // read the internal attribute collection of the class under test
        Field attributeListField = findAttributeListField();
        assertNotNull("ClassData has to keep its attributes in a list", attributeListField);
        attributeListField.setAccessible(true);

        if (attributeListField.get(classData) == null) {
            // an instance created without running a constructor has no initialised list
            try {
                attributeListField.set(classData, new ArrayList<IClassAttribute>());
            } catch (Exception ignored) {
                // the assertions below will report the problem
            }
        }

        IClassAttribute firstAttribute = mock(IClassAttribute.class);
        IClassAttribute secondAttribute = mock(IClassAttribute.class);

        // exercise the method under test
        classData.addAttribute(firstAttribute);
        classData.addAttribute(secondAttribute);

        @SuppressWarnings("unchecked")
        List<IClassAttribute> attributeList = (List<IClassAttribute>) attributeListField.get(classData);

        assertNotNull("The attribute list must be initialised", attributeList);
        assertThat("both added attributes have to be stored", attributeList, hasSize(2));
        assertThat(attributeList, hasItems(firstAttribute, secondAttribute));
    }

    /**
     * Tries every declared constructor of {@link ClassData} (fewest parameters first) and returns
     * the first instance that can be created. As a last resort an instance is created without
     * running any constructor, so that the real implementation of the tested method is still used.
     */
    private static ClassData createClassData() {
        List<Constructor<?>> candidates =
                new ArrayList<>(Arrays.asList(ClassData.class.getDeclaredConstructors()));
        candidates.sort((left, right) ->
                Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (Constructor<?> candidate : candidates) {
            try {
                candidate.setAccessible(true);
                Class<?>[] parameterTypes = candidate.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createArgument(parameterTypes[i]);
                }
                return (ClassData) candidate.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next constructor
            }
        }

        return mock(ClassData.class, CALLS_REAL_METHODS);
    }

    private static Object createArgument(Class<?> type) {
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
            return Character.valueOf(' ');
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
        if (type == String.class) {
            return "TestStructureDefinition";
        }
        if (type == Class.class) {
            return Object.class;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type) || List.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (type.isInterface()) {
            return createMock(type);
        }
        if (!Modifier.isAbstract(type.getModifiers()) && !type.isPrimitive()) {
            try {
                Constructor<?> defaultConstructor = type.getDeclaredConstructor();
                defaultConstructor.setAccessible(true);
                return defaultConstructor.newInstance();
            } catch (Exception ignored) {
                // fall through and try a mock
            }
            return createMock(type);
        }
        return null;
    }

    private static Object createMock(Class<?> type) {
        try {
            return mock(type);
        } catch (Exception | LinkageError ignored) {
            return null;
        }
    }

    private static Field findAttributeListField() {
        for (Class<?> type = ClassData.class; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if ("attributeList".equals(field.getName())) {
                    return field;
                }
            }
        }
        for (Class<?> type = ClassData.class; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())
                        && field.getName().toLowerCase().contains("attribute")) {
                    return field;
                }
            }
        }
        return null;
    }
}
