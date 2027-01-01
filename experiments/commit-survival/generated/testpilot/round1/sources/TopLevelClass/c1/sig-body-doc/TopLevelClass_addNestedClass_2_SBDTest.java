// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;

/**
 * Tests {@link TopLevelClass#addNestedClass(Object)} - the method simply appends the
 * handed in nested class to the internal collection of nested classes.
 */
public class TopLevelClass_addNestedClass_2_SBDTest {

    @Test
    public void testAddNestedClass() throws Exception {
        // given - an empty top level class
        TopLevelClass topLevelClass = newTopLevelClass();
        Field nestedClassListField = prepareNestedClassList(topLevelClass);

        // and - a stubbed nested class
        Object nestedClass = Mockito.mock(findNestedClassType());

        // when - the nested class is added
        Method addNestedClass = findAddNestedClassMethod();
        addNestedClass.invoke(topLevelClass, nestedClass);

        // then - exactly the added instance is stored in the collection of nested classes
        Object storedValue = nestedClassListField.get(topLevelClass);
        assertThat("the nested classes are kept in a collection",
                storedValue, Matchers.instanceOf(Collection.class));

        Collection<?> storedNestedClasses = (Collection<?>) storedValue;
        assertThat("exactly one nested class was added", storedNestedClasses, Matchers.hasSize(1));
        assertTrue("the very same nested class instance was stored",
                storedNestedClasses.contains(nestedClass));
    }

    /**
     * Creates a {@link TopLevelClass} instance using the constructor with the fewest parameters.
     */
    private static TopLevelClass newTopLevelClass() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : TopLevelClass.class.getDeclaredConstructors()) {
            if (constructor == null
                    || candidate.getParameterTypes().length < constructor.getParameterTypes().length) {
                constructor = candidate;
            }
        }
        assertNotNull("TopLevelClass declares no constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return (TopLevelClass) constructor.newInstance(arguments);
    }

    /**
     * Makes sure the collection holding the nested classes exists and returns it.
     */
    private static Field prepareNestedClassList(TopLevelClass topLevelClass) throws Exception {
        Field field = findNestedClassListField();
        assertNotNull("TopLevelClass has no collection of nested classes", field);
        field.setAccessible(true);
        if (field.get(topLevelClass) == null) {
            field.set(topLevelClass, new ArrayList<Object>());
        }
        return field;
    }

    private static Field findNestedClassListField() {
        Field fallback = null;
        for (Class<?> type = TopLevelClass.class; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Collection.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                if (field.getName().toLowerCase().contains("nested")) {
                    return field;
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    private static Method findAddNestedClassMethod() {
        for (Method method : TopLevelClass.class.getMethods()) {
            if ("addNestedClass".equals(method.getName())
                    && method.getParameterTypes().length == 1) {
                method.setAccessible(true);
                return method;
            }
        }
        fail("TopLevelClass#addNestedClass(INestedClass) not found");
        return null;
    }

    private static Class<?> findNestedClassType() {
        for (Method method : TopLevelClass.class.getMethods()) {
            if ("addNestedClass".equals(method.getName())
                    && method.getParameterTypes().length == 1) {
                return method.getParameterTypes()[0];
            }
        }
        fail("TopLevelClass#addNestedClass(INestedClass) not found");
        return Object.class;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return type == String.class ? "" : null;
        }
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
            return Character.valueOf((char) 0);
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
        return Double.valueOf(0d);
    }
}
