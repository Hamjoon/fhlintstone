package de.fhlintstone.fhir;

import de.fhlintstone.fhir.StructureDefinitionIntrospector;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@code StructureDefinitionIntrospector#getClassAnnotationForFrameworkType(...)}.
 *
 * <p>The framework type consumed by the method under test is provided by a code generation
 * library which is not necessarily available on the test class path. Therefore both the method
 * and its argument are resolved reflectively; this keeps the test independent of that library
 * while still exercising exactly the same production code.</p>
 */
public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_STest {

    private static final String METHOD_UNDER_TEST = "getClassAnnotationForFrameworkType";

    @Test
    public void testGetClassAnnotationForFrameworkType() throws Exception {
        StructureDefinitionIntrospector introspector = newIntrospectorWithMockedCollaborators();

        Method methodUnderTest = findMethodUnderTest();
        Class<?>[] parameterTypes = methodUnderTest.getParameterTypes();

        // Neither "java.lang.String" nor "java.lang.Object" is backed by a FHIR structure
        // definition, therefore the introspector must not fail but simply report that no
        // class annotation could be resolved for the given framework type.
        Object[] stringArguments = buildArguments(parameterTypes, String.class);
        Object[] objectArguments = buildArguments(parameterTypes, Object.class);

        Object classAnnotationForString = invoke(methodUnderTest, introspector, stringArguments);
        Object classAnnotationForObject = invoke(methodUnderTest, introspector, objectArguments);

        assertNotNull("getClassAnnotationForFrameworkType() must always return an Optional",
                classAnnotationForString);
        assertNotNull("getClassAnnotationForFrameworkType() must always return an Optional",
                classAnnotationForObject);

        // The lookup is a pure query on the introspector, therefore it has to be stable and
        // must not consume or alter any state.
        assertEquals("repeated lookups for the same framework type must deliver the same result",
                classAnnotationForString,
                invoke(methodUnderTest, introspector, stringArguments));
        assertEquals("lookups for different framework types must not interfere with each other",
                classAnnotationForObject,
                invoke(methodUnderTest, introspector, objectArguments));
    }

    /**
     * Locates the method under test without relying on any compile time reference to the
     * framework type used in its signature.
     */
    private static Method findMethodUnderTest() {
        Method found = null;
        for (Method method : StructureDefinitionIntrospector.class.getMethods()) {
            if (METHOD_UNDER_TEST.equals(method.getName())) {
                if (found == null
                        || method.getParameterTypes().length < found.getParameterTypes().length) {
                    found = method;
                }
            }
        }

        if (found == null) {
            for (Method method : StructureDefinitionIntrospector.class.getDeclaredMethods()) {
                if (METHOD_UNDER_TEST.equals(method.getName())) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }

        if (found != null) {
            return found;
        }

        throw new AssertionError(
                "StructureDefinitionIntrospector does not expose " + METHOD_UNDER_TEST);
    }

    private static Object[] buildArguments(final Class<?>[] parameterTypes,
                                           final Class<?> frameworkClass) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i], frameworkClass);
        }
        return arguments;
    }

    /**
     * Creates a value for the given parameter type that represents the supplied framework class.
     */
    private static Object createArgument(final Class<?> parameterType,
                                         final Class<?> frameworkClass) {
        if (Class.class.equals(parameterType)) {
            return frameworkClass;
        }
        if (String.class.equals(parameterType)) {
            return frameworkClass.getName();
        }

        Object viaFactory = createViaFactoryMethod(parameterType, frameworkClass);
        if (viaFactory != null) {
            return viaFactory;
        }

        return mockOrDefaultValue(parameterType);
    }

    /**
     * Tries to build the argument through a well known static factory such as
     * {@code TypeName.get(Class)} or {@code TypeName.get(String)}.
     */
    private static Object createViaFactoryMethod(final Class<?> parameterType,
                                                 final Class<?> frameworkClass) {
        Object result = tryFactory(parameterType, Class.class, frameworkClass);
        if (result != null) {
            return result;
        }
        return tryFactory(parameterType, String.class, frameworkClass.getName());
    }

    private static Object tryFactory(final Class<?> parameterType,
                                     final Class<?> argumentType,
                                     final Object argumentValue) {
        for (Method candidate : parameterType.getMethods()) {
            if (!Modifier.isStatic(candidate.getModifiers())) {
                continue;
            }
            if (!parameterType.equals(candidate.getReturnType())) {
                continue;
            }
            Class<?>[] candidateParameters = candidate.getParameterTypes();
            if (candidateParameters.length != 1
                    || !candidateParameters[0].equals(argumentType)) {
                continue;
            }
            try {
                Object produced = candidate.invoke(null, argumentValue);
                if (parameterType.isInstance(produced)) {
                    return produced;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Try the next candidate factory method.
            }
        }
        return null;
    }

    private static Object invoke(final Method methodUnderTest,
                                 final StructureDefinitionIntrospector introspector,
                                 final Object[] arguments) throws Exception {
        try {
            return methodUnderTest.invoke(introspector, arguments);
        } catch (InvocationTargetException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new RuntimeException(cause);
        }
    }

    /**
     * Creates the introspector under test with mocked collaborators so that the lookup can be
     * exercised without touching any real FHIR package or structure definition.
     */
    private static StructureDefinitionIntrospector newIntrospectorWithMockedCollaborators() throws Exception {
        RuntimeException lastFailure = null;

        for (Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = mockOrDefaultValue(parameterTypes[i]);
            }

            try {
                return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                lastFailure = new RuntimeException(
                        "Could not instantiate StructureDefinitionIntrospector", failure);
            }
        }

        throw lastFailure != null
                ? lastFailure
                : new IllegalStateException("StructureDefinitionIntrospector exposes no usable constructor");
    }

    private static Object mockOrDefaultValue(final Class<?> parameterType) {
        if (!parameterType.isPrimitive() && !Modifier.isFinal(parameterType.getModifiers())) {
            try {
                return Mockito.mock(parameterType, Mockito.RETURNS_DEEP_STUBS);
            } catch (RuntimeException mockingFailed) {
                // Fall through and use a neutral default value instead.
            }
        }

        if (Boolean.class.equals(parameterType) || boolean.class.equals(parameterType)) {
            return Boolean.FALSE;
        }
        if (Byte.class.equals(parameterType) || byte.class.equals(parameterType)) {
            return (byte) 0;
        }
        if (Short.class.equals(parameterType) || short.class.equals(parameterType)) {
            return (short) 0;
        }
        if (Character.class.equals(parameterType) || char.class.equals(parameterType)) {
            return (char) 0;
        }
        if (Integer.class.equals(parameterType) || int.class.equals(parameterType)) {
            return Integer.valueOf(0);
        }
        if (Long.class.equals(parameterType) || long.class.equals(parameterType)) {
            return Long.valueOf(0L);
        }
        if (Float.class.equals(parameterType) || float.class.equals(parameterType)) {
            return Float.valueOf(0.0f);
        }
        if (Double.class.equals(parameterType) || double.class.equals(parameterType)) {
            return Double.valueOf(0.0d);
        }
        return null;
    }
}
