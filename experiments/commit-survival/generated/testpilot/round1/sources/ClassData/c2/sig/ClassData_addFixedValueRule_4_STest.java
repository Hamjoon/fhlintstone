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
import java.util.Collection;
import java.util.Map;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addFixedValueRule(IFixedValueRule rule)
public class ClassData_addFixedValueRule_4_STest {

    @Test
    public void testAddFixedValueRule() throws Exception {
        // Locate ClassData#addFixedValueRule(...) independently of the concrete rule type.
        Method addFixedValueRule = findMethod(ClassData.class, "addFixedValueRule", 1);
        assertNotNull("ClassData#addFixedValueRule(..) could not be located", addFixedValueRule);
        addFixedValueRule.setAccessible(true);

        Class<?> ruleType = addFixedValueRule.getParameterTypes()[0];
        Object rule = createInstance(ruleType);
        assertNotNull("Could not create an instance of the rule parameter type " + ruleType, rule);

        ClassData classData = newClassData();
        assertNotNull(classData);

        // Nothing may be stored before the call.
        assertFalse("A rule must not be registered before addFixedValueRule is called",
                holdsReference(classData, rule, 0));

        // Exercise the method under test.
        addFixedValueRule.invoke(classData, rule);

        // The very same rule instance has to be kept by the ClassData instance.
        assertTrue("addFixedValueRule did not register the given rule",
                holdsReference(classData, rule, 0));
    }

    // ------------------------------------------------------------------ helpers

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        if (type == null) {
            return null;
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) {
                return method;
            }
        }
        for (Class<?> iface : type.getInterfaces()) {
            Method method = findMethod(iface, name, parameterCount);
            if (method != null) {
                return method;
            }
        }
        return findMethod(type.getSuperclass(), name, parameterCount);
    }

    private static ClassData newClassData() throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> constructor : ClassData.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                chosen = constructor;
                break;
            }
        }
        if (chosen == null) {
            for (Constructor<?> constructor : ClassData.class.getDeclaredConstructors()) {
                if (chosen == null || constructor.getParameterCount() < chosen.getParameterCount()) {
                    chosen = constructor;
                }
            }
        }
        if (chosen == null) {
            return null;
        }
        chosen.setAccessible(true);
        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createInstance(parameterTypes[i]);
        }
        return (ClassData) chosen.newInstance(arguments);
    }

    private static Object createInstance(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == char.class || type == Character.class) {
            return (char) 0;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == String.class) {
            return "";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        try {
            Object mock = Mockito.mock(type);
            if (mock != null) {
                return mock;
            }
        } catch (Throwable ignored) {
            // fall through to the plain instantiation below
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Checks (breadth limited) whether the given object graph keeps a reference to {@code target}.
     */
    private static boolean holdsReference(Object root, Object target, int depth) {
        if (root == null || depth > 5) {
            return false;
        }
        if (root == target) {
            return true;
        }
        if (isPlainValue(root)) {
            return false;
        }
        if (root instanceof Collection) {
            for (Object element : (Collection<?>) root) {
                if (holdsReference(element, target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (root instanceof Map) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) root).entrySet()) {
                if (holdsReference(entry.getKey(), target, depth + 1)
                        || holdsReference(entry.getValue(), target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (root.getClass().isArray()) {
            int length = Array.getLength(root);
            for (int i = 0; i < length; i++) {
                if (holdsReference(Array.get(root, i), target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        for (Class<?> current = root.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                } catch (Throwable ignored) {
                    // keep going, the read below may still work
                }
                Object value;
                try {
                    value = field.get(root);
                } catch (Throwable ignored) {
                    continue;
                }
                if (holdsReference(value, target, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isPlainValue(Object value) {
        Class<?> type = value.getClass();
        return type.isPrimitive()
                || type.isEnum()
                || CharSequence.class.isAssignableFrom(type)
                || Number.class.isAssignableFrom(type)
                || Boolean.class.equals(type)
                || Character.class.equals(type)
                || Class.class.equals(type);
    }
}
