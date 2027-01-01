// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addAttribute(IClassAttribute attribute)
// public void addAttribute(IClassAttribute attribute) {
//         this.attributeList.add(attribute);
//     }
public class ClassData_addAttribute_2_SBTest {

    @Test
    public void testAddAttribute() throws Exception {
        ClassData classData = createClassData();
        assertNotNull("a ClassData instance is required for this test", classData);

        Method addAttribute = findAddAttributeMethod();
        assertNotNull("ClassData#addAttribute(...) was not found", addAttribute);
        addAttribute.setAccessible(true);
        Class<?> attributeType = addAttribute.getParameterTypes()[0];

        // make sure the internal container exists (needed when no constructor could be run)
        initializeAttributeContainer(classData);

        // two distinct attribute instances (mocks of the declared parameter type)
        Object firstAttribute = createAttributeInstance(attributeType);
        Object secondAttribute = createAttributeInstance(attributeType);
        assertNotNull(firstAttribute);
        assertNotNull(secondAttribute);

        Collection<?> attributesBefore = readAttributeList(classData);
        assertNotNull("the attribute container must exist", attributesBefore);
        int initialSize = attributesBefore.size();

        // adding one attribute stores exactly that instance
        addAttribute.invoke(classData, firstAttribute);

        Collection<?> afterFirst = readAttributeList(classData);
        assertNotNull(afterFirst);
        assertEquals("exactly one attribute should have been added", initialSize + 1, afterFirst.size());
        assertThat(new ArrayList<Object>(afterFirst), Matchers.hasItem(firstAttribute));

        // adding a second attribute appends it next to the first one
        addAttribute.invoke(classData, secondAttribute);

        Collection<?> afterSecond = readAttributeList(classData);
        assertNotNull(afterSecond);
        assertEquals("both attributes should be stored", initialSize + 2, afterSecond.size());
        assertThat(new ArrayList<Object>(afterSecond), Matchers.hasItems(firstAttribute, secondAttribute));

        // the very instances that were passed in are kept (no copies / no filtering)
        List<Object> stored = new ArrayList<Object>(afterSecond);
        assertTrue(stored.containsAll(Arrays.asList(firstAttribute, secondAttribute)));
    }

    /**
     * Creates an attribute instance for the given type. Prefers a mock, falls back to a
     * constructor based instantiation if mocking is not possible.
     */
    private static Object createAttributeInstance(Class<?> attributeType) throws Exception {
        try {
            Object mock = Mockito.mock(attributeType);
            if (mock != null) {
                return mock;
            }
        } catch (Throwable ignored) {
            // fall through to the reflective instantiation below
        }

        for (Constructor<?> candidate : attributeType.getDeclaredConstructors()) {
            try {
                candidate.setAccessible(true);
                Class<?>[] parameterTypes = candidate.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                }
                return candidate.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        return null;
    }

    /**
     * Creates a ClassData instance. First every declared constructor is tried (fewest
     * parameters first). If none of them can be used (e.g. the class is abstract or the
     * constructors require special arguments) an instance is created without executing any
     * constructor, so that the real addAttribute(...) implementation can still be exercised.
     */
    private static ClassData createClassData() throws Exception {
        List<Constructor<?>> ordered = new ArrayList<Constructor<?>>();
        for (Constructor<?> candidate : ClassData.class.getDeclaredConstructors()) {
            ordered.add(candidate);
        }
        // simple bubble sort by parameter count (fewest parameters first)
        for (int i = 0; i < ordered.size(); i++) {
            for (int j = 0; j < ordered.size() - 1 - i; j++) {
                if (ordered.get(j).getParameterCount() > ordered.get(j + 1).getParameterCount()) {
                    Constructor<?> tmp = ordered.get(j);
                    ordered.set(j, ordered.get(j + 1));
                    ordered.set(j + 1, tmp);
                }
            }
        }

        boolean declaringClassUsable = !Modifier.isAbstract(ClassData.class.getModifiers());
        if (declaringClassUsable) {
            for (Constructor<?> constructor : ordered) {
                try {
                    constructor.setAccessible(true);
                    Class<?>[] parameterTypes = constructor.getParameterTypes();
                    Object[] arguments = new Object[parameterTypes.length];
                    for (int i = 0; i < parameterTypes.length; i++) {
                        arguments[i] = defaultValue(parameterTypes[i]);
                    }
                    Object instance = constructor.newInstance(arguments);
                    if (instance instanceof ClassData) {
                        return (ClassData) instance;
                    }
                } catch (Throwable ignored) {
                    // try the next candidate constructor
                }
            }
        }

        return createInstanceWithoutConstructor();
    }

    /**
     * Creates a ClassData instance without running any constructor and prepares the internal
     * attribute container so that the real addAttribute(...) logic can be tested.
     */
    private static ClassData createInstanceWithoutConstructor() {
        try {
            ClassData instance = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);
            if (instance == null) {
                return null;
            }
            initializeAttributeContainer(instance);
            return instance;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf((char) 0);
        }
        return null;
    }

    /**
     * Locates the single parameterized addAttribute method of ClassData.
     */
    private static Method findAddAttributeMethod() {
        Method fallback = null;
        for (Method method : ClassData.class.getMethods()) {
            if (!"addAttribute".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            Class<?> parameterType = method.getParameterTypes()[0];
            if (parameterType.getName().contains("Attribute")) {
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        return fallback;
    }

    /**
     * Makes sure the internal attribute container of the given instance exists.
     */
    private static void initializeAttributeContainer(Object target) throws Exception {
        Class<?> current = target.getClass();
        while (current != null && current != Object.class) {
            try {
                Field field = current.getDeclaredField("attributeList");
                field.setAccessible(true);
                if (field.get(target) == null) {
                    Object replacement = newEmptyCollection(field.getType());
                    if (replacement != null) {
                        field.set(target, replacement);
                    }
                }
                return;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
    }

    private static Object newEmptyCollection(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        return null;
    }

    /**
     * Reads the internal attribute container that addAttribute(...) writes to.
     */
    private static Collection<?> readAttributeList(Object target) throws Exception {
        Class<?> current = target.getClass();
        while (current != null && current != Object.class) {
            try {
                Field field = current.getDeclaredField("attributeList");
                field.setAccessible(true);
                Object value = field.get(target);
                if (value instanceof Collection) {
                    List<Object> copy = new ArrayList<Object>();
                    copy.addAll((Collection<?>) value);
                    return copy;
                }
                if (value instanceof Object[]) {
                    return Arrays.asList((Object[]) value);
                }
                if (value != null) {
                    return Collections.emptyList();
                }
                return null;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
