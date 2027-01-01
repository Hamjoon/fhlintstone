// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;

public class TopLevelClass_addNestedClass_2_SBTest {

    @Test
    public void testAddNestedClass() throws Exception {
        // given
        TopLevelClass target = newTopLevelClass();
        assertNotNull("the class under test must have been created", target);

        INestedClass firstNestedClass = Mockito.mock(INestedClass.class);
        INestedClass secondNestedClass = Mockito.mock(INestedClass.class);

        // when
        target.addNestedClass(firstNestedClass);
        target.addNestedClass(secondNestedClass);

        // then
        List<INestedClass> storedNestedClasses = readNestedClassList(target);

        assertThat("both nested classes have to be stored", storedNestedClasses, notNullValue());
        assertThat("exactly two nested classes have to be stored", storedNestedClasses, hasSize(2));
        assertThat("the first added nested class is kept unchanged",
                storedNestedClasses.get(0), sameInstance(firstNestedClass));
        assertThat("the second added nested class is kept unchanged",
                storedNestedClasses.get(1), sameInstance(secondNestedClass));
        assertThat("the nested classes are stored in insertion order",
                storedNestedClasses, contains(firstNestedClass, secondNestedClass));

        // adding a nested class must not touch the nested class itself
        Mockito.verifyNoMoreInteractions(firstNestedClass, secondNestedClass);
    }

    /**
     * Creates an instance of {@link TopLevelClass} without depending on a concrete constructor signature.
     */
    private static TopLevelClass newTopLevelClass() throws Exception {
        Constructor<?>[] constructors = TopLevelClass.class.getDeclaredConstructors();
        Constructor<?> smallestConstructor = constructors[0];
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterTypes().length < smallestConstructor.getParameterTypes().length) {
                smallestConstructor = constructor;
            }
        }

        smallestConstructor.setAccessible(true);
        Class<?>[] parameterTypes = smallestConstructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValueFor(parameterTypes[i]);
        }

        return (TopLevelClass) smallestConstructor.newInstance(arguments);
    }

    private static Object defaultValueFor(Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return "";
            }
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf('\u0000');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0.0f);
        }
        return Double.valueOf(0.0d);
    }

    /**
     * Reads the internal list of nested classes, because the production code stores them in a private field.
     */
    @SuppressWarnings("unchecked")
    private static List<INestedClass> readNestedClassList(TopLevelClass target) throws Exception {
        Class<?> currentType = target.getClass();
        while (currentType != null) {
            try {
                Field field = currentType.getDeclaredField("nestedClassList");
                field.setAccessible(true);
                Object value = field.get(target);
                return (List<INestedClass>) value;
            } catch (NoSuchFieldException ignored) {
                currentType = currentType.getSuperclass();
            }
        }
        throw new AssertionError("no field 'nestedClassList' found in " + target.getClass().getName());
    }
}
