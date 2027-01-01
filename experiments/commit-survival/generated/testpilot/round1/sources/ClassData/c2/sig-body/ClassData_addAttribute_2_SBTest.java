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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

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
        Class<?> attributeType = addAttribute.getParameterTypes()[0];

        // two distinct attribute instances (mocks of the declared parameter type)
        Object firstAttribute = Mockito.mock(attributeType);
        Object secondAttribute = Mockito.mock(attributeType);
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
     * Creates a ClassData instance using the constructor with the fewest parameters,
     * filling the parameters with sensible default values.
     */
    private static ClassData createClassData() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ClassData.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        if (constructor == null) {
            return null;
        }
        constructor.setAccessible(true);
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return (ClassData) constructor.newInstance(arguments);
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
                return Collections.emptyList();
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
