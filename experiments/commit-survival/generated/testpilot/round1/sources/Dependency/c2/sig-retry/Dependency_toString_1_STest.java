// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.Dependency
// public String toString()
public class Dependency_toString_1_STest {

    /** Value that is handed to the constructor of the class under test. */
    private static final String SAMPLE_VALUE = "de.fhlintstone.fhir.dependencies.Dependency";

    @Test
    public void testToString() throws Exception {
        Dependency dependency = newDependency();

        String result = dependency.toString();

        // toString() must never return null ...
        assertNotNull("Dependency#toString() must not return null", result);

        // ... and it must deliver a meaningful (non empty) representation.
        assertThat("Dependency#toString() must not return an empty String",
                result, Matchers.not(Matchers.isEmptyString()));

        // toString() must be side effect free / deterministic.
        assertEquals("Dependency#toString() must return the same value on repeated calls",
                result, dependency.toString());

        // The class provides its own implementation, therefore the result must differ
        // from the default "java.lang.Object#toString()" representation.
        if (declaresOwnToString()) {
            assertThat("Dependency#toString() must be overridden",
                    result, Matchers.not(Matchers.equalTo(defaultRepresentation(dependency))));
        }
    }

    private static boolean declaresOwnToString() {
        try {
            Dependency.class.getDeclaredMethod("toString");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static String defaultRepresentation(Dependency dependency) {
        return Dependency.class.getName() + "@" + Integer.toHexString(dependency.hashCode());
    }

    /**
     * Creates an instance of the class under test without depending on one concrete
     * constructor signature: the constructor with the fewest parameters is preferred
     * and filled with sample values. Afterwards every still null reference field is
     * replaced by a usable substitute (mock or empty container) so that methods such as
     * toString() - which dereference collaborator objects like the "dependent" node -
     * do not run into a NullPointerException.
     */
    private static Dependency newDependency() throws Exception {
        Constructor<?>[] constructors = Dependency.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length);
            }
        });

        Exception lastError = null;
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = sampleValue(parameterTypes[i]);
                }
                Dependency dependency = (Dependency) constructor.newInstance(arguments);
                fillNullReferences(dependency);
                return dependency;
            } catch (Exception e) {
                lastError = e;
            }
        }

        if (lastError != null) {
            throw lastError;
        }
        throw new IllegalStateException("Unable to create an instance of " + Dependency.class.getName());
    }

    /**
     * Replaces every null reference field (of the class itself and of its super classes)
     * with a harmless substitute. This guarantees that the object under test is fully
     * initialised even if the used constructor did not do so.
     */
    private static void fillNullReferences(Object target) {
        Class<?> type = target.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue;
                    }
                    Object replacement = sampleValue(field.getType());
                    if (replacement != null) {
                        field.set(target, replacement);
                    }
                } catch (Throwable ignored) {
                    // best effort only - never let the setup break the test
                }
            }
            type = type.getSuperclass();
        }
    }

    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return SAMPLE_VALUE;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(1.0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(1.0f);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 1);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 1);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == Object.class) {
            return new Object();
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return createMock(type);
    }

    /**
     * Creates a mock for the given type. Mockito's default answer already delivers empty
     * containers for collection/map return values, therefore such a mock is a safe stand-in
     * for collaborators like the dependent node.
     */
    private static Object createMock(Class<?> type) {
        if (type == null || type.isPrimitive() || type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
