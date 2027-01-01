// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.mockito.Answers;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests {@code de.fhlintstone.generator.structuredefinition.code.ClassData#addFixedValueRule}.
 */
public class ClassData_addFixedValueRule_4_SDTest {

    private static final String ADD_METHOD_NAME = "addFixedValueRule";

    /** Safety limits for the (reflective) object graph inspection below. */
    private static final int MAX_DEPTH = 5;
    private static final int MAX_NODES = 20000;

    @Test
    public void testAddFixedValueRule() throws Exception {
        ClassData classData = newClassData();
        assertNotNull("A ClassData instance is required for this test.", classData);

        Method addFixedValueRule = findAddFixedValueRuleMethod();
        Object rule = newRule(addFixedValueRule.getParameterTypes()[0]);

        assertFalse("The rule must not be part of the class data before it is added.",
                containsRule(classData, rule));

        invokeAddFixedValueRule(addFixedValueRule, classData, rule);

        assertTrue("addFixedValueRule(..) has to register the given fixed value rule.",
                containsRule(classData, rule));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static Method findAddFixedValueRuleMethod() throws Exception {
        Method fallback = null;
        for (Method method : ClassData.class.getMethods()) {
            if (method.isSynthetic()) {
                continue;
            }
            if (ADD_METHOD_NAME.equals(method.getName()) && method.getParameterTypes().length == 1) {
                method.setAccessible(true);
                if (!Modifier.isStatic(method.getModifiers())) {
                    return method;
                }
                if (fallback == null) {
                    fallback = method;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new NoSuchMethodException("ClassData#" + ADD_METHOD_NAME + "(..) not found");
    }

    /**
     * Invokes the method and unwraps reflective exceptions so that the original
     * problem becomes visible instead of hiding behind an InvocationTargetException.
     */
    private static void invokeAddFixedValueRule(Method method, ClassData classData, Object rule)
            throws Exception {
        try {
            method.invoke(classData, rule);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw e;
        }
    }

    /** Creates a rule instance of the parameter type of {@code addFixedValueRule}. */
    private static Object newRule(Class<?> ruleType) {
        if (!ruleType.isInterface()) {
            try {
                Constructor<?> constructor = ruleType.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Exception ignored) {
                // fall back to a mock below
            }
        }
        return Mockito.mock(ruleType);
    }

    /** Creates a ClassData instance using the constructor with the fewest parameters. */
    private static ClassData newClassData() {
        Constructor<?>[] constructors = ClassData.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                ClassData instance =
                        (ClassData) constructor.newInstance(defaultArguments(constructor.getParameterTypes()));
                // Make sure all containers used by the real implementation exist, even if the
                // constructor did not initialise them (default arguments may be incomplete).
                initializeContainers(instance);
                return instance;
            } catch (Exception ignored) {
                // try the next constructor
            }
        }

        // Last resort: create the instance without running a constructor and
        // initialise the containers so that the real method can be executed.
        ClassData instance = Mockito.mock(ClassData.class,
                Mockito.withSettings().defaultAnswer(Answers.CALLS_REAL_METHODS));
        initializeContainers(instance);
        return instance;
    }

    private static Object[] defaultArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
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
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        return null;
    }

    private static void initializeContainers(ClassData instance) {
        for (Field field : fieldsOf(instance.getClass())) {
            int modifiers = field.getModifiers();
            if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                continue;
            }
            Class<?> type = field.getType();
            Object replacement = null;
            if (Collection.class.isAssignableFrom(type)) {
                replacement = new ArrayList<Object>();
            } else if (Map.class.isAssignableFrom(type)) {
                replacement = new HashMap<Object, Object>();
            }
            if (replacement != null) {
                try {
                    field.setAccessible(true);
                    Object current = field.get(instance);
                    if (current == null) {
                        field.set(instance, replacement);
                    }
                } catch (Exception ignored) {
                    // ignore unreadable fields
                }
            }
        }
    }

    /** Checks whether the given object is (indirectly) held by the class data. */
    private static boolean containsRule(ClassData classData, Object rule) {
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        return search(classData, rule, visited, 0, new int[]{MAX_NODES});
    }

    private static boolean search(Object node, Object rule, Set<Object> visited, int depth, int[] budget) {
        if (node == null || depth > MAX_DEPTH || budget[0]-- <= 0) {
            return false;
        }
        if (node == rule) {
            return true;
        }
        if (!visited.add(node) || isMock(node)) {
            return false;
        }

        try {
            if (node instanceof Collection) {
                for (Object element : (Collection<?>) node) {
                    if (search(element, rule, visited, depth + 1, budget)) {
                        return true;
                    }
                }
            } else if (node instanceof Map) {
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) node).entrySet()) {
                    if (search(entry.getValue(), rule, visited, depth + 1, budget)) {
                        return true;
                    }
                }
            } else if (node.getClass().isArray()) {
                int length = Array.getLength(node);
                for (int i = 0; i < length; i++) {
                    if (search(Array.get(node, i), rule, visited, depth + 1, budget)) {
                        return true;
                    }
                }
            } else if (shouldInspectFields(node.getClass())) {
                for (Field field : fieldsOf(node.getClass())) {
                    try {
                        field.setAccessible(true);
                        if (search(field.get(node), rule, visited, depth + 1, budget)) {
                            return true;
                        }
                    } catch (IllegalArgumentException e) {
                        // not a field of this instance - ignore
                    } catch (IllegalAccessException e) {
                        // cannot read the field - ignore
                    } catch (RuntimeException e) {
                        // ignore lazily initialised or broken properties
                    }
                }
            }
        } catch (RuntimeException e) {
            return false;
        }
        return false;
    }

    private static List<Field> fieldsOf(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
        }
        return fields;
    }

    private static boolean shouldInspectFields(Class<?> type) {
        if (type.isPrimitive() || type.isArray()) {
            return false;
        }
        if (Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type)) {
            return false;
        }
        String name = type.getName();
        return !name.startsWith("java.") && !name.startsWith("javax.")
                && !name.startsWith("sun.") && !name.startsWith("jdk.");
    }

    private static boolean isMock(Object node) {
        try {
            return Mockito.mockingDetails(node).isMock();
        } catch (RuntimeException e) {
            return false;
        }
    }
}
