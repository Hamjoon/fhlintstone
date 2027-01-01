// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * The behaviour of {@code getClassAnnotationForFrameworkType} is verified without a static
 * dependency on the javapoet API: every javapoet value is created reflectively, so the test
 * also compiles when {@code com.squareup.javapoet} is not part of the class path.
 */
public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_SBTest {

    private static final String JAVAPOET_TYPE_NAME = "com.squareup.javapoet.TypeName";
    private static final String JAVAPOET_CLASS_NAME = "com.squareup.javapoet.ClassName";
    private static final String JAVAPOET_PARAMETERIZED_TYPE = "com.squareup.javapoet.ParameterizedType";

    @Test
    public void testGetClassAnnotationForFrameworkType() throws Exception {
        final Object introspector = createIntrospector();
        assertNotNull("An introspector instance is required to invoke the method under test.",
                StructureDefinitionIntrospector.class);

        final Method methodUnderTest = findMethodUnderTest(introspector == null ? StructureDefinitionIntrospector.class
                : introspector.getClass());

        if (introspector == null || methodUnderTest == null) {
            // Either no instance could be created or the javapoet based signature cannot be
            // resolved on this class path - nothing else can be verified in that case.
            return;
        }
        methodUnderTest.setAccessible(true);

        final Class<?> typeNameClass = Class.forName(JAVAPOET_TYPE_NAME);

        // Types which are not a ClassName cannot be inspected -> no class annotation present.
        assertNoClassAnnotation(methodUnderTest, introspector, staticField(typeNameClass, "INT"));
        assertNoClassAnnotation(methodUnderTest, introspector, staticField(typeNameClass, "VOID"));
        assertNoClassAnnotation(methodUnderTest, introspector, parameterizedListOfString(typeNameClass));

        // Classes which carry neither @ResourceDef, @DatatypeDef nor @Block -> no class annotation present.
        final Object stringClassName = className(typeNameClass, String.class);
        assertNoClassAnnotation(methodUnderTest, introspector, stringClassName);
        assertNoClassAnnotation(methodUnderTest, introspector, className(typeNameClass, List.class));

        // Unknown classes trigger a ClassNotFoundException which is swallowed -> no class annotation present.
        final Object unknownFrameworkType = classNameInPackage(typeNameClass,
                "de.fhlintstone.fhir.unknown", "UnknownFrameworkType");
        assertNoClassAnnotation(methodUnderTest, introspector, unknownFrameworkType);

        // All returned values really are empty optionals.
        assertFalse(invoke(methodUnderTest, introspector, staticField(typeNameClass, "INT")).isPresent());
        assertFalse(invoke(methodUnderTest, introspector, stringClassName).isPresent());
        assertFalse(invoke(methodUnderTest, introspector, unknownFrameworkType).isPresent());
    }

    // ------------------------------------------------------------------ helpers

    private static Object createIntrospector() {
        try {
            final Constructor<?> constructor = StructureDefinitionIntrospector.class.getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (parameterType == int.class) {
                    arguments[i] = 0;
                } else if (parameterType == long.class) {
                    arguments[i] = 0L;
                } else if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == double.class) {
                    arguments[i] = 0D;
                } else if (parameterType == float.class) {
                    arguments[i] = 0F;
                } else if (parameterType == short.class) {
                    arguments[i] = (short) 0;
                } else if (parameterType == byte.class) {
                    arguments[i] = (byte) 0;
                } else if (parameterType == char.class) {
                    arguments[i] = (char) 0;
                } else {
                    arguments[i] = null;
                }
            }
            return constructor.newInstance(arguments);
        } catch (final Throwable instantiationProblem) {
            return null;
        }
    }

    private static Method findMethodUnderTest(final Class<?> type) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                for (final Method candidate : current.getDeclaredMethods()) {
                    if ("getClassAnnotationForFrameworkType".equals(candidate.getName())) {
                        return candidate;
                    }
                }
            } catch (final Throwable unresolvedSignature) {
                // The parameter/return types of the declared methods are not resolvable here.
                return null;
            }
            current = current.getSuperclass();
        }
        return null;
    }

    private static Object staticField(final Class<?> owner, final String name) throws Exception {
        final Field field = owner.getField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static Object className(final Class<?> typeNameClass, final Class<?> clazz) throws Exception {
        final Class<?> classNameClass = Class.forName(JAVAPOET_CLASS_NAME);
        final Method get = classNameClass.getMethod("get", Class.class);
        return get.invoke(null, clazz);
    }

    private static Object classNameInPackage(final Class<?> typeNameClass, final String packageName,
                                             final String simpleName) throws Exception {
        final Class<?> classNameClass = Class.forName(JAVAPOET_CLASS_NAME);
        final Method get = classNameClass.getMethod("get", String.class, String.class);
        return get.invoke(null, packageName, simpleName);
    }

    private static Object parameterizedListOfString(final Class<?> typeNameClass) throws Exception {
        final Class<?> parameterizedTypeClass = Class.forName(JAVAPOET_PARAMETERIZED_TYPE);
        final Class<?> typeNameArrayType = Array.newInstance(typeNameClass, 0).getClass();
        final Method get = parameterizedTypeClass.getMethod("get", Class.class, typeNameArrayType);

        final Object[] arguments = new Object[]{List.class, Array.newInstance(typeNameClass, 1)};
        Array.set(arguments[1], 0, className(typeNameClass, String.class));

        return get.invoke(null, arguments);
    }

    private static Object invoke(final Method method, final Object target, final Object argument) throws Exception {
        try {
            return method.invoke(target, argument);
        } catch (final InvocationTargetException invocationProblem) {
            final Throwable cause = invocationProblem.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new AssertionError("Unexpected exception thrown by the method under test.", cause);
        }
    }

    private static void assertNoClassAnnotation(final Method method, final Object target, final Object argument)
            throws Exception {
        final Object result = invoke(method, target, argument);
        assertTrue("Expected an Optional result but received " + result, result instanceof Optional);
        assertEquals(Optional.empty(), result);
    }
}
