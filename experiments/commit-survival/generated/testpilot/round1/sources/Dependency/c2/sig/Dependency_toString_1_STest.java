// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Constructor;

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
     * constructor signature: the no arg constructor is preferred, otherwise the
     * constructor with the fewest parameters is used and filled with sample values.
     */
    private static Dependency newDependency() throws Exception {
        try {
            Constructor<?> constructor = Dependency.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (Dependency) constructor.newInstance();
        } catch (NoSuchMethodException e) {
            Constructor<?> constructor = shortestConstructor();
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }
            return (Dependency) constructor.newInstance(arguments);
        }
    }

    private static Constructor<?> shortestConstructor() {
        Constructor<?> shortest = null;
        Constructor<?>[] constructors = Dependency.class.getDeclaredConstructors();
        for (Constructor<?> candidate : constructors) {
            if (shortest == null
                    || candidate.getParameterTypes().length < shortest.getParameterTypes().length) {
                shortest = candidate;
            }
        }
        return shortest;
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
        return null;
    }
}
