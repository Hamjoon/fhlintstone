// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Verifies the rendering of {@link Dependency#toString()}, i.e. that the string representation
 * is built from the URI of the dependent resource, the URI of the depended upon resource and
 * the origin of the dependency.
 */
public class Dependency_toString_1_SBTest {

    private static final String DEPENDENT_URI = "http://www.example.org/fhir/StructureDefinition/patient";
    private static final String DEPENDENCY_URI = "http://www.example.org/fhir/StructureDefinition/encounter";
    private static final String ORIGIN = "unit-test";

    @Test
    public void testToString() throws Exception {
        // The concrete collaborator types are resolved from the class under test, so that this
        // test only relies on the contract that Dependency#toString() documents.
        Class<?> resourceType = fieldType("dependent");

        Object dependent = Mockito.mock(resourceType);
        Object dependency = Mockito.mock(resourceType);

        stubResourceUri(resourceType, dependent, DEPENDENT_URI);
        stubResourceUri(resourceType, dependency, DEPENDENCY_URI);

        Object origin = sample(fieldType("origin"));
        Dependency cut = newDependency(resourceType, dependent, dependency, origin);
        assertNotNull("Dependency could not be instantiated", cut);

        String dependentUri = readResourceUri(resourceType, dependent);
        String dependencyUri = readResourceUri(resourceType, dependency);

        String actual = cut.toString();

        assertThat(actual, Matchers.startsWith("Dependency [dependent="));
        assertThat(actual, Matchers.containsString(", dependency=" + dependencyUri + ", origin="));
        assertThat(actual, Matchers.endsWith("]"));
        assertEquals("Dependency [dependent=" + dependentUri + ", dependency=" + dependencyUri
                + ", origin=" + origin + "]", actual);
    }

    private static Class<?> fieldType(String name) throws NoSuchFieldException {
        for (Class<?> type = Dependency.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField(name).getType();
            } catch (NoSuchFieldException e) {
                // continue with the super class
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Method resourceUriAccessor(Class<?> resourceType) {
        for (Class<?> type = resourceType; type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod("getResourceURI");
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException e) {
                // continue with the super class
            }
        }
        return null;
    }

    private static void stubResourceUri(Class<?> resourceType, Object resource, String uri) throws Exception {
        Method accessor = resourceUriAccessor(resourceType);
        if (accessor == null) {
            return;
        }
        Class<?> returnType = accessor.getReturnType();
        Object value = null;
        if (returnType == String.class) {
            value = uri;
        } else {
            try {
                value = returnType.getConstructor(String.class).newInstance(uri);
            } catch (ReflectiveOperationException e) {
                value = null;
            }
        }
        Mockito.when(accessor.invoke(resource)).thenReturn(value);
    }

    private static String readResourceUri(Class<?> resourceType, Object resource) throws Exception {
        Method accessor = resourceUriAccessor(resourceType);
        return accessor == null ? "null" : String.valueOf(accessor.invoke(resource));
    }

    private static Object sample(Class<?> type) {
        if (type == String.class) {
            return ORIGIN;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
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
            return Double.valueOf(0.0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('t');
        }
        try {
            return type.getConstructor(String.class).newInstance(ORIGIN);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static Dependency newDependency(Class<?> resourceType, Object dependent, Object dependency, Object origin) {
        Constructor<?>[] constructors = Dependency.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return right.getParameterTypes().length - left.getParameterTypes().length;
            }
        });

        for (int pass = 0; pass < 2; pass++) {
            for (Constructor<?> constructor : constructors) {
                Class<?>[] parameters = constructor.getParameterTypes();
                Object[] arguments = new Object[parameters.length];
                boolean usable = true;
                int resources = 0;

                for (int i = 0; i < parameters.length; i++) {
                    if (parameters[i].isAssignableFrom(resourceType)) {
                        arguments[i] = resources++ == 0 ? dependent : dependency;
                    } else {
                        arguments[i] = sample(parameters[i]);
                        if (arguments[i] == null && parameters[i].isPrimitive()) {
                            usable = false;
                        }
                    }
                }

                if (!usable || (pass == 0 && resources != 2)) {
                    continue;
                }

                try {
                    constructor.setAccessible(true);
                    return (Dependency) constructor.newInstance(arguments);
                } catch (ReflectiveOperationException e) {
                    // try the next constructor
                } catch (RuntimeException e) {
                    // try the next constructor
                }
            }
        }
        return null;
    }
}
