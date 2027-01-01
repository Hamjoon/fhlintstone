// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        clearQuietly(nestedClassListField.get(topLevelClass));

        // and - a stubbed nested class
        Object nestedClass = newNestedClassInstance(findNestedClassType());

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
     * Creates a {@link TopLevelClass} instance. The constructor with the fewest parameters is tried
     * first, but every constructor is tried with several plausible argument combinations, because
     * the constructors of the class under test may refuse plain {@code null} arguments.
     */
    private static TopLevelClass newTopLevelClass() throws Exception {
        Constructor<?>[] constructors = TopLevelClass.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length);
            }
        });

        List<String> problems = new ArrayList<String>();
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (Object[] arguments : candidateArguments(parameterTypes)) {
                try {
                    return (TopLevelClass) constructor.newInstance(arguments);
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException error) {
                    problems.add(describe(constructor, arguments, error));
                }
            }
        }

        fail("Could not instantiate a TopLevelClass with any of its constructors:"
                + System.lineSeparator() + join(problems));
        return null;
    }

    /**
     * Builds a list of possible argument arrays for the given parameter types.
     */
    private static List<Object[]> candidateArguments(Class<?>[] parameterTypes) {
        List<Object[]> candidates = new ArrayList<Object[]>();

        Object[] plain = new Object[parameterTypes.length];
        Object[] smart = new Object[parameterTypes.length];
        Object[] nothing = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            plain[i] = plainDefault(parameterTypes[i]);
            smart[i] = smartDefault(parameterTypes[i]);
            nothing[i] = null;
        }

        addCandidate(candidates, plain);
        addCandidate(candidates, smart);
        addCandidate(candidates, nothing);

        for (int i = 0; i < parameterTypes.length; i++) {
            Object[] mixedWithPlain = copy(plain);
            mixedWithPlain[i] = smart[i];
            addCandidate(candidates, mixedWithPlain);

            Object[] mixedWithNothing = copy(nothing);
            mixedWithNothing[i] = smart[i];
            addCandidate(candidates, mixedWithNothing);
        }

        return candidates;
    }

    private static void addCandidate(List<Object[]> candidates, Object[] arguments) {
        for (Object[] existing : candidates) {
            if (Arrays.deepEquals(existing, arguments)) {
                return;
            }
        }
        candidates.add(arguments);
    }

    private static Object[] copy(Object[] source) {
        return Arrays.copyOf(source, source.length);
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

    /**
     * Creates an instance of the given nested class type - preferably a mock, but falls back to a
     * reflective instantiation if the type cannot be mocked.
     */
    private static Object newNestedClassInstance(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            // fall through and try to instantiate the type directly
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable error) {
            fail("Could not create an instance of " + type.getName() + ": " + error);
            return null;
        }
    }

    private static void clearQuietly(Object value) {
        if (value instanceof Collection) {
            try {
                ((Collection<?>) value).clear();
            } catch (RuntimeException ignored) {
                // an unmodifiable collection is fine as long as it is empty
            }
        }
    }

    private static String describe(Constructor<?> constructor, Object[] arguments, Throwable error) {
        StringBuilder description = new StringBuilder();
        description.append(constructor.toGenericString()).append(" called with [");
        for (int i = 0; i < arguments.length; i++) {
            if (i > 0) {
                description.append(", ");
            }
            description.append(arguments[i] == null ? "null" : arguments[i].getClass().getName());
        }
        description.append("] failed: ");

        Throwable cause = error;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        description.append(cause.getClass().getName());
        if (cause.getMessage() != null) {
            description.append(": ").append(cause.getMessage());
        }
        return description.toString();
    }

    private static String join(List<String> problems) {
        StringBuilder builder = new StringBuilder();
        int reported = 0;
        for (String problem : problems) {
            if (reported++ >= 10) {
                builder.append("  - ... further attempts omitted").append(System.lineSeparator());
                break;
            }
            builder.append("  - ").append(problem).append(System.lineSeparator());
        }
        return builder.toString();
    }

    private static Object plainDefault(Class<?> type) {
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

    /**
     * A "smarter" default value: usable collections, enums, arrays, mocks for interfaces and
     * instances created through a no argument constructor for concrete types.
     */
    private static Object smartDefault(Class<?> type) {
        if (type.isPrimitive()) {
            return plainDefault(type);
        }
        if (type == String.class || type == CharSequence.class) {
            return "test";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
