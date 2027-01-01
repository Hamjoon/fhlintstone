// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        initAttributeLists(classData);

        Collection<Object> attributesBefore = readAttributeList(classData);
        int sizeBefore = (attributesBefore == null) ? 0 : attributesBefore.size();

        classData.addAttribute(attribute);

        Collection<Object> attributesAfter = readAttributeList(classData);
        assertNotNull("ClassData does not expose any attribute collection", attributesAfter);
        assertEquals("exactly one attribute must have been added", sizeBefore + 1, attributesAfter.size());
        assertThat(attributesAfter, hasItem(attribute));
    }

    // ------------------------------------------------------------------
    // instance creation
    // ------------------------------------------------------------------

    /** Creates a {@link ClassData} instance, no matter which constructors are available. */
    private static ClassData newClassData() throws Exception {
        List<ClassData> candidates = new ArrayList<ClassData>();

        // 1) the no argument constructor, if there is one
        try {
            Constructor<?> constructor = ClassData.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            candidates.add((ClassData) constructor.newInstance(new Object[0]));
        } catch (Throwable ignored) {
            // no usable default constructor
        }

        // 2) every declared constructor with several dummy argument sets
        for (Constructor<?> constructor : ClassData.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (Object[] arguments : argumentCandidates(parameterTypes)) {
                try {
                    candidates.add((ClassData) constructor.newInstance(arguments));
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }

        // 3) allocate the instance without executing any constructor at all
        ClassData allocated = allocateWithoutConstructor();
        if (allocated != null) {
            candidates.add(allocated);
        }

        // 4) last resort: a partial mock which delegates to the real implementation
        try {
            candidates.add(Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS));
        } catch (Throwable ignored) {
            // mocking is not possible
        }

        for (ClassData candidate : candidates) {
            if (hasAttributeStorage(candidate)) {
                return candidate;
            }
        }
        if (!candidates.isEmpty()) {
            return candidates.get(0);
        }

        throw new AssertionError("Could not create an instance of ClassData for this test");
    }

    /** Builds a couple of alternative argument sets for the given parameter types. */
    private static List<Object[]> argumentCandidates(Class<?>[] parameterTypes) {
        List<Object[]> candidates = new ArrayList<Object[]>();
        for (int profile = 0; profile < 4; profile++) {
            Object[] arguments = new Object[parameterTypes.length];
            boolean creatable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = dummyValue(parameterTypes[i], profile);
                creatable = creatable && (arguments[i] != NOT_CREATABLE);
            }
            if (creatable) {
                candidates.add(arguments);
            }
        }
        return candidates;
    }

    /** Creates a dummy value for the given parameter type. */
    private static Object dummyValue(Class<?> type, int profile) {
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
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            switch (profile) {
                case 1:
                    return "TestClass";
                case 2:
                    return "com.example.TestClass";
                case 3:
                    return null;
                default:
                    return "";
            }
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type == Class.class) {
            return Object.class;
        }
        if (profile == 3) {
            // simply pass null for every remaining reference type
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            // the type cannot be mocked (e.g. a final class) - try to instantiate it directly
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable t) {
            return NOT_CREATABLE;
        }
    }

    /** Creates an instance without running any constructor (Objenesis or Unsafe). */
    private static ClassData allocateWithoutConstructor() {
        ClassData instance = allocateWithObjenesis();
        if (instance != null) {
            return instance;
        }
        return allocateWithUnsafe();
    }

    private static ClassData allocateWithObjenesis() {
        try {
            Class<?> factoryClass = Class.forName("org.objenesis.ObjenesisStd");
            Object factory = factoryClass.getDeclaredConstructor().newInstance();
            Object instance = factoryClass.getMethod("newInstance", Class.class)
                    .invoke(factory, ClassData.class);
            return (ClassData) instance;
        } catch (Throwable t) {
            return null;
        }
    }

    private static ClassData allocateWithUnsafe() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field field = unsafeClass.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            Object unsafe = field.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (ClassData) allocateInstance.invoke(unsafe, ClassData.class);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Checks whether the given instance provides some place to store attributes. */
    private static boolean hasAttributeStorage(ClassData classData) {
        for (Field field : declaredFields(classData.getClass())) {
            if (isAttributeField(field)) {
                return true;
            }
        }
        for (Class<?> current = classData.getClass();
             current != null && current != Object.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getParameterTypes().length != 0) {
                    continue;
                }
                if (!Collection.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                if (!method.getName().toLowerCase().contains("attribut")) {
                    continue;
                }
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Makes sure that the attribute collection exists before the attribute is added. */
    private static void initAttributeLists(ClassData classData) {
        for (Field field : declaredFields(classData.getClass())) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                continue;
            }
            try {
                if (field.get(classData) != null) {
                    continue;
                }
                if (Collection.class.isAssignableFrom(field.getType())) {
                    field.set(classData, newCollectionFor(field));
                } else if (Map.class.isAssignableFrom(field.getType())) {
                    field.set(classData, new Map.class.isAssignableFrom(field.getType())
                            ? new LinkedHashMap<Object, Object>() : new HashMap<Object, Object>());
                }
            } catch (Throwable ignored) {
                // the production code is expected to initialise the collection itself
            }
        }
    }

    private static Collection<Object> newCollectionFor(Field field) {
        Class<?> type = field.getType();
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        return new ArrayList<Object>();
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

        for (Class<?> current = classData.getClass();
             current != null && current != Object.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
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
        }

        for (Field field : declaredFields(classData.getClass())) {
            if (isAttributeField(field)) {
                Object value = field.get(classData);
                return (value == null) ? null : (Collection<Object>) value;
            }
        }
        return null;
    }

    private static List<Field> declaredFields(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }

    private static boolean isAttributeField(Field field) {
        if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
            return false;
        }
        if (!Collection.class.isAssignableFrom(field.getType())) {
            return false;
        }
        return field.getName().toLowerCase().contains("attribut");
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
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
}
