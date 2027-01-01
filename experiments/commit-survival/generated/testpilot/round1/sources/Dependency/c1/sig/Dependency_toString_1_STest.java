package de.fhlintstone.fhir.dependencies;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.MatcherAssert.assertThat;

public class Dependency_toString_1_STest {

    @Test
    public void testToString() throws Exception {
        // Build a representative instance so that the real toString() implementation is exercised.
        Dependency dependency = newDependency();

        String result = dependency.toString();

        // toString() must always deliver a usable, non-null description ...
        assertNotNull("Dependency.toString() must never return null", result);
        assertThat("Dependency.toString() must describe the instance", result, not(equalTo("")));

        // ... and it must be deterministic for an unmodified instance.
        assertEquals("Dependency.toString() must be stable for an unchanged instance",
                result, dependency.toString());
    }

    /**
     * Creates a Dependency instance reflectively so that the test does not depend on a
     * particular constructor signature (no-arg constructor is preferred when available).
     */
    private static Dependency newDependency() throws Exception {
        Constructor<?>[] constructors = Dependency.class.getDeclaredConstructors();
        if (constructors.length == 0) {
            throw new AssertionError("Dependency does not declare any constructor");
        }

        Constructor<?> preferred = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterTypes().length == 0) {
                preferred = candidate;
                break;
            }
        }

        // Try the preferred constructor first, then every remaining one.
        Constructor<?>[] ordered = new Constructor<?>[constructors.length];
        ordered[0] = preferred;
        int index = 1;
        for (Constructor<?> candidate : constructors) {
            if (candidate != preferred) {
                ordered[index++] = candidate;
            }
        }

        AssertionError failure = null;
        for (Constructor<?> constructor : ordered) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = sampleValue(parameterTypes[i]);
                }
                return (Dependency) constructor.newInstance(arguments);
            } catch (InvocationTargetException e) {
                failure = new AssertionError("Could not instantiate Dependency via " + constructor,
                        e.getTargetException());
            } catch (ReflectiveOperationException | RuntimeException e) {
                failure = new AssertionError("Could not instantiate Dependency via " + constructor, e);
            }
        }
        throw failure;
    }

    /** Provides a harmless sample value for the given parameter type. */
    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return "dependency";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }
}
