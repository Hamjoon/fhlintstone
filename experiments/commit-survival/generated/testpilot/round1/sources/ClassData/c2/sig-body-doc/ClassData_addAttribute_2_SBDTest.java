// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

/**
 * Tests {@link ClassData#addAttribute(IClassAttribute)}.
 */
public class ClassData_addAttribute_2_SBDTest {

    /** Marker symbol indicating that no dummy value could be created for a constructor parameter. */
    private static final Object NOT_CREATABLE = new Object();

    @Test
    public void testAddAttribute() throws Exception {
        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);

        ClassData classData = newClassData();
        initAttributeList(classData);

        Collection<Object> attributesBefore = readAttributeList(classData);
        int sizeBefore = (attributesBefore == null) ? 0 : attributesBefore.size();

        classData.addAttribute(attribute);

        Collection<Object> attributesAfter = readAttributeList(classData);
        assertNotNull("ClassData does not expose any attribute collection", attributesAfter);
        assertEquals("exactly one attribute must have been added", sizeBefore + 1, attributesAfter.size());
        assertThat(attributesAfter, hasItem(attribute));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Creates a {@link ClassData} instance, no matter which constructors are available. */
    private static ClassData newClassData() throws Exception {
        try {
            Constructor<?> constructor = ClassData.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (ClassData) constructor.newInstance();
        } catch (NoSuchMethodException e) {
            // no default constructor available - try the declared ones below
        }

        for (Constructor<?> constructor : ClassData.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean creatable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = dummyValue(parameterTypes[i]);
                creatable = creatable && (arguments[i] != NOT_CREATABLE);
            }
            if (!creatable) {
                continue;
            }
            try {
                return (ClassData) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // try the next constructor
            }
        }

        // last resort: create the instance without executing any constructor
        try {
            Class<?> instancerClass = Class.forName("org.objenesis.ObjenesisStd");
            Object instancer = instancerClass.newInstance();
            Object instance = instancerClass.getMethod("newInstance", Class.class)
                    .invoke(instancer, ClassData.class);
            return (ClassData) instance;
        } catch (ReflectiveOperationException | RuntimeException e) {
            // objenesis is not available on the class path
        }

        throw new AssertionError("Could not create an instance of ClassData for this test");
    }

    /** Makes sure that the attribute collection exists before the attribute is added. */
    private static void initAttributeList(ClassData classData) {
        Field field = findField(ClassData.class, "attributeList");
        if (field == null) {
            return;
        }
        try {
            if (field.get(classData) == null) {
                field.set(classData, new ArrayList<Object>());
            }
        } catch (IllegalAccessException | RuntimeException e) {
            // the production code is expected to initialise the collection itself
        }
    }

    /** Reads the attribute collection of the given class, either via accessor or via the field. */
    @SuppressWarnings("unchecked")
    private static Collection<Object> readAttributeList(ClassData classData) throws Exception {
        for (String name : new String[] {"getAttributeList", "getAttributes", "getAttribute"}) {
            Method method = findNoArgMethod(classData.getClass(), name);
            if (method != null && Collection.class.isAssignableFrom(method.getReturnType())) {
                Object value = method.invoke(classData);
                return (value == null) ? null : (Collection<Object>) value;
            }
        }

        for (Method method : classData.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            if (!method.getName().toLowerCase().contains("attribut")) {
                continue;
            }
            if (!Collection.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            method.setAccessible(true);
            Object value = method.invoke(classData);
            return (value == null) ? null : (Collection<Object>) value;
        }

        Field field = findField(ClassData.class, "attributeList");
        if (field != null) {
            Object value = field.get(classData);
            return (value == null) ? null : (Collection<Object>) value;
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException e) {
                // look in the next class of the hierarchy
            }
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException e) {
                // look in the next class of the hierarchy
            }
        }
        return null;
    }

    /** Creates a dummy value for the given parameter type. */
    private static Object dummyValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            return "";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants.length > 0) ? constants[0] : null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return NOT_CREATABLE;
        }
    }
}
