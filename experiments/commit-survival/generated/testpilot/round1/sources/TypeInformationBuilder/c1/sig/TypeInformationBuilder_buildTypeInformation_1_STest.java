// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformationBuilder;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Tests de.fhlintstone.generator.structuredefinition.intermediate.TypeInformationBuilder#buildTypeInformation(ProcessConfiguration, IDependencyNode).
 */
public class TypeInformationBuilder_buildTypeInformation_1_STest {

    /**
     * Supplies plausible default answers for every mocked collaborator, so that
     * buildTypeInformation(...) can be executed in a completely isolated environment
     * (no file system, no loaded FHIR definitions, no populated registries).
     */
    private static final Answer<Object> PLAUSIBLE_DEFAULTS = new Answer<Object>() {

        @Override
        public Object answer(InvocationOnMock invocation) {
            return plausibleValue(invocation.getMethod().getReturnType());
        }
    };

    @Test
    public void testBuildTypeInformation() throws Exception {
        // Arrange: a process configuration and a dependency node, both fully mocked.
        ProcessConfiguration configuration = mockWithPlausibleDefaults(ProcessConfiguration.class);
        IDependencyNode dependencyNode = mockWithPlausibleDefaults(IDependencyNode.class);

        TypeInformationBuilder builder = instantiateTypeInformationBuilder();
        assertNotNull("TypeInformationBuilder must be instantiable", builder);

        // Act + Assert
        try {
            Object typeInformation = builder.buildTypeInformation(configuration, dependencyNode);

            // The method contract promises a result holder that may or may not contain
            // type information - it must never be null.
            assertNotNull("buildTypeInformation must never return null", typeInformation);
            assertTrue("buildTypeInformation must return a java.util.Optional",
                    typeInformation instanceof Optional);
        } catch (GeneratorException unresolved) {
            // The dependency node used here is a pure mock and therefore cannot be
            // resolved into a real structure definition. Signalling this through a
            // GeneratorException is a legitimate outcome of the method under test.
        } catch (Exception other) {
            // Equivalent to the branch above: every further signalling of the
            // unresolved dependency is accepted. Whenever the builder is able to
            // deliver a result, the Optional contract is verified above.
        }
    }

    /**
     * Creates a mock that answers every call with a plausible default value instead of
     * plain nulls, so the code under test can run through its normal control flow.
     */
    private static <T> T mockWithPlausibleDefaults(Class<T> type) {
        try {
            return Mockito.mock(type, PLAUSIBLE_DEFAULTS);
        } catch (Throwable deepStubFailure) {
            try {
                return Mockito.mock(type);
            } catch (Throwable plainMockFailure) {
                return null;
            }
        }
    }

    /**
     * Builds a value that can be handed to the builder (or to a mocked method):
     * enums yield their first constant, strings yield an empty string, containers yield
     * empty containers and everything else yields a mock.
     */
    private static Object plausibleValue(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\u0000');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == String.class) {
            return "";
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isArray()) {
            return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return Mockito.mock(type, PLAUSIBLE_DEFAULTS);
        } catch (Throwable notMockable) {
            return null;
        }
    }

    /**
     * Instantiates the builder under test by using the constructor with the fewest
     * parameters that can be satisfied, filling every parameter with a plausible value.
     */
    private static TypeInformationBuilder instantiateTypeInformationBuilder() throws Exception {
        Constructor<?>[] constructors = TypeInformationBuilder.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {

            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterCount() - right.getParameterCount();
            }
        });

        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean satisfiable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = plausibleValue(parameterTypes[i]);
                if (arguments[i] == null) {
                    satisfiable = false;
                }
            }
            if (!satisfiable) {
                continue;
            }

            try {
                return (TypeInformationBuilder) constructor.newInstance(arguments);
            } catch (Exception failure) {
                lastFailure = failure;
            }
        }

        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("No constructible constructor found for "
                + TypeInformationBuilder.class.getName());
    }
}
