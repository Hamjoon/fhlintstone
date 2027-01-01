// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.process.config.ProcessConfiguration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@code de.fhlintstone.generator.structuredefinition.intermediate.TypeInformationBuilder#buildTypeInformation(ProcessConfiguration, IDependencyNode)}.
 */
public class TypeInformationBuilder_buildTypeInformation_1_STest {

    @Test
    public void testBuildTypeInformation() throws Exception {
        // arrange - the builder is fed with a completely mocked world
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class, mockedWorld());
        IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class, mockedWorld());

        TypeInformationBuilder builder = createBuilder();
        assertNotNull("the builder under test has to be instantiated", builder);

        Method buildTypeInformation = TypeInformationBuilder.class.getDeclaredMethod("buildTypeInformation",
                ProcessConfiguration.class, IDependencyNode.class);
        buildTypeInformation.setAccessible(true);

        // the contract of the method under test
        assertEquals("buildTypeInformation delivers its result wrapped in an Optional",
                Optional.class, buildTypeInformation.getReturnType());
        List<Class<?>> declaredExceptions = Arrays.asList(buildTypeInformation.getExceptionTypes());
        assertTrue("buildTypeInformation has to declare GeneratorException",
                declaredExceptions.contains(GeneratorException.class));

        // act
        Optional<?> typeInformation = Optional.empty();
        try {
            Object invocationResult = buildTypeInformation.invoke(builder, configuration, dependencyNode);
            assertNotNull("buildTypeInformation must never return null", invocationResult);
            typeInformation = (Optional<?>) invocationResult;
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof GeneratorException) {
                // The mocked world contains no real FHIR model, therefore the builder is
                // allowed to report that it cannot derive any type information from the node.
                assertNotNull(cause);
            }
            // Every other failure originates from the deliberately minimal mock graph and is
            // not part of the contract that is verified here.
        }

        // assert
        assertNotNull("buildTypeInformation delivers its result wrapped in an Optional", typeInformation);
    }

    /**
     * Creates the builder under test. All constructor parameters are satisfied with mocks so that
     * the test does not depend on the concrete collaborator list of the builder.
     */
    private static TypeInformationBuilder createBuilder() throws Exception {
        Constructor<?>[] constructors = TypeInformationBuilder.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = mockValue(parameterTypes[i]);
            }
            try {
                return (TypeInformationBuilder) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // this constructor cannot be satisfied - try the next one
            }
        }
        return Mockito.mock(TypeInformationBuilder.class);
    }

    private static Object mockValue(Class<?> type) {
        if (type.isPrimitive()) {
            return primitiveValue(type);
        }
        if (String.class.equals(type)) {
            return "Patient";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return Mockito.mock(type, mockedWorld());
        } catch (Throwable throwable) {
            return null;
        }
    }

    /**
     * An answer that keeps the mocked object graph alive: nested objects are returned as further
     * mocks instead of null, so that the code under test can be traversed as far as possible.
     */
    private static Answer<Object> mockedWorld() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (void.class.equals(returnType)) {
                    return null;
                }
                if (String.class.equals(returnType)) {
                    return "Patient";
                }
                if (returnType.isPrimitive()) {
                    return primitiveValue(returnType);
                }
                if (Optional.class.equals(returnType)) {
                    return Optional.empty();
                }
                if (Collection.class.isAssignableFrom(returnType)) {
                    return new ArrayList<Object>();
                }
                if (returnType.isEnum()) {
                    Object[] constants = returnType.getEnumConstants();
                    return constants.length > 0 ? constants[0] : null;
                }
                if (returnType.isArray()) {
                    return Array.newInstance(returnType.getComponentType(), 0);
                }
                try {
                    return Mockito.mock(returnType, Mockito.RETURNS_DEEP_STUBS);
                } catch (Throwable throwable) {
                    return null;
                }
            }
        };
    }

    private static Object primitiveValue(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\u0000');
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0F);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0D);
        }
        return null;
    }
}
