// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@code de.fhlintstone.generator.structuredefinition.code.ClassData#addFixedValueRule(IFixedValueRule)}.
 */
public class ClassData_addFixedValueRule_4_SDTest {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testAddFixedValueRule() throws Exception {
        // --- arrange -------------------------------------------------------
        Method addFixedValueRule = findAddFixedValueRuleMethod();
        Class<?> ruleType = addFixedValueRule.getParameterTypes()[0];

        ClassData classData = createClassData();
        Object rule = Mockito.mock(ruleType);

        // --- act -----------------------------------------------------------
        addFixedValueRule.invoke(classData, rule);

        // --- assert --------------------------------------------------------
        Collection<?> foundRules = findStoredRules(classData, rule);

        assertNotNull("ClassData did not store the added fixed value rule", foundRules);

        // Give the collection a concrete element type so that the generic
        // inference of MatcherAssert.assertThat / Matchers.hasItem succeeds.
        Collection<Object> fixedValueRules = (Collection<Object>) (Collection) foundRules;

        assertThat(fixedValueRules, Matchers.hasItem(rule));
        assertEquals("exactly one fixed value rule should have been added", 1, fixedValueRules.size());
    }

    /** Locates {@code ClassData#addFixedValueRule(IFixedValueRule)} by reflection. */
    private static Method findAddFixedValueRuleMethod() {
        for (Method method : ClassData.class.getMethods()) {
            if ("addFixedValueRule".equals(method.getName()) && method.getParameterCount() == 1) {
                return method;
            }
        }
        fail("ClassData#addFixedValueRule(IFixedValueRule) could not be found");
        return null;
    }

    /** Creates a ClassData instance without depending on a concrete constructor signature. */
    private static ClassData createClassData() throws Exception {
        Constructor<?>[] constructors = ClassData.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;

            for (int i = 0; i < parameterTypes.length && resolvable; i++) {
                Object argument = defaultValue(parameterTypes[i]);
                if (argument == null) {
                    try {
                        argument = Mockito.mock(parameterTypes[i]);
                    } catch (Throwable notMockable) {
                        resolvable = false;
                    }
                }
                arguments[i] = argument;
            }

            if (!resolvable) {
                continue;
            }

            try {
                return (ClassData) constructor.newInstance(arguments);
            } catch (Throwable instantiationException) {
                // try the next candidate constructor
            }
        }

        fail("A ClassData instance could not be created");
        return null;
    }

    /** Default values for primitive parameters, {@code null} for everything else. */
    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return type == String.class ? "" : null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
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
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    /** Looks up the collection of the given instance that contains the added rule. */
    private static Collection<?> findStoredRules(ClassData classData, Object rule) throws Exception {
        for (Method method : ClassData.class.getMethods()) {
            if (method.getParameterCount() != 0
                    || Modifier.isStatic(method.getModifiers())
                    || !Collection.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            Object value = invokeQuietly(method, classData);
            if (value instanceof Collection && ((Collection<?>) value).contains(rule)) {
                return (Collection<?>) value;
            }
        }

        for (Class<?> type = classData.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Collection.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                field.setAccessible(true);
                Object value = field.get(classData);
                if (value instanceof Collection && ((Collection<?>) value).contains(rule)) {
                    return (Collection<?>) value;
                }
            }
        }

        return null;
    }

    private static Object invokeQuietly(Method method, Object target) {
        try {
            method.setAccessible(true);
            return method.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
