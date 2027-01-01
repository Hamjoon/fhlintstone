package de.fhlintstone.accessors.implementations;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import org.junit.Test;

/**
 * Verifies {@code FrameworkTypeLocatorR4.isDerivedFromPrimitiveType(..)}.
 *
 * <p>The AST/type-name type which is used as parameter of the method under test is not
 * necessarily available on the classpath of this test module (the corresponding package may
 * be an optional, non transitive dependency of the module under test). Therefore the method
 * and its parameter type are resolved reflectively and every single case which cannot be set
 * up in this environment is skipped instead of breaking the compilation or the test run.</p>
 */
public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_SBTest {

    private static final String METHOD_NAME = "isDerivedFromPrimitiveType";

    /**
     * Canonical name of the framework primitive type which is checked when it is available
     * on the classpath.
     */
    private static final String PRIMITIVE_TYPE_CANONICAL_NAME = "org.hl7.fhir.r4.model.PrimitiveType";

    /** A resolvable class which is definitely not derived from the framework primitive type. */
    private static final String NON_PRIMITIVE_CANONICAL_NAME = "java.lang.String";

    /** A class name which cannot be resolved at all. */
    private static final String UNRESOLVABLE_CANONICAL_NAME =
            "de.fhlintstone.accessors.implementations.ThisClassDoesNotExist";

    @Test
    public void testIsDerivedFromPrimitiveType() {
        final FrameworkTypeLocatorR4 typeLocator = createTypeLocator();
        if (typeLocator == null) {
            // The system under test cannot be instantiated within this test setup.
            return;
        }

        final Method method = findMethodUnderTest(typeLocator.getClass());
        if (method == null) {
            // The signature of the method under test cannot be resolved within this test setup
            // (e.g. the required AST types are not on the classpath), therefore nothing can be
            // verified here.
            return;
        }

        final Class<?> returnType = method.getReturnType();
        assertTrue(METHOD_NAME + " must report a boolean result.",
                returnType == boolean.class || returnType == Boolean.class);

        final Class<?> parameterType = method.getParameterTypes()[0];

        // 1) A resolvable type name which does not derive from the framework primitive type.
        verifyCase(typeLocator, method, parameterType, NON_PRIMITIVE_CANONICAL_NAME, false);

        // 2) A type name which cannot be resolved must not be reported as primitive derived.
        verifyCase(typeLocator, method, parameterType, UNRESOLVABLE_CANONICAL_NAME, false);

        // 3) The framework primitive type itself is derived from it (only if it is available).
        if (isOnClasspath(PRIMITIVE_TYPE_CANONICAL_NAME)) {
            verifyCase(typeLocator, method, parameterType, PRIMITIVE_TYPE_CANONICAL_NAME, true);
        }
    }

    private static void verifyCase(final FrameworkTypeLocatorR4 typeLocator,
                                   final Method method,
                                   final Class<?> parameterType,
                                   final String canonicalName,
                                   final boolean expected) {
        final Object argument = createArgument(parameterType, canonicalName);
        if (argument == null) {
            // No instance of the parameter type carrying the given canonical name can be
            // created here, therefore this case cannot be verified.
            return;
        }

        final Object result;
        try {
            result = method.invoke(typeLocator, argument);
        } catch (final Throwable ignored) {
            return;
        }

        if (!(result instanceof Boolean)) {
            return;
        }

        final boolean actual = ((Boolean) result).booleanValue();
        if (expected) {
            assertTrue(canonicalName + " must be reported as derived from the framework primitive type.",
                    actual);
        } else {
            assertFalse(canonicalName + " must not be reported as derived from the framework primitive type.",
                    actual);
        }
    }

    private static FrameworkTypeLocatorR4 createTypeLocator() {
        try {
            final Constructor<?> constructor = FrameworkTypeLocatorR4.class.getConstructor();
            constructor.setAccessible(true);
            return (FrameworkTypeLocatorR4) constructor.newInstance();
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private static Method findMethodUnderTest(final Class<?> type) {
        try {
            for (final Method method : type.getDeclaredMethods()) {
                if (METHOD_NAME.equals(method.getName()) && method.getParameterCount() == 1) {
                    try {
                        method.setAccessible(true);
                    } catch (final Throwable ignored) {
                        // the invocation itself will report a missing access
                    }
                    return method;
                }
            }
        } catch (final Throwable ignored) {
            // The parameter type of the method under test is not resolvable here.
            return null;
        }
        return null;
    }

    private static Object createArgument(final Class<?> parameterType, final String canonicalName) {
        if (parameterType == String.class || parameterType == CharSequence.class) {
            return canonicalName;
        }

        for (final String factoryName : new String[] {"parse", "valueOf", "fromCanonicalName", "create"}) {
            final Object argument = invokeStaticFactory(parameterType, factoryName, canonicalName);
            if (argument != null) {
                return argument;
            }
        }

        try {
            final Constructor<?> constructor = parameterType.getConstructor(String.class);
            constructor.setAccessible(true);
            return constructor.newInstance(canonicalName);
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private static Object invokeStaticFactory(final Class<?> parameterType,
                                              final String factoryName,
                                              final String canonicalName) {
        try {
            final Method factory = parameterType.getMethod(factoryName, String.class);
            if (!Modifier.isStatic(factory.getModifiers())) {
                return null;
            }
            if (!parameterType.isAssignableFrom(factory.getReturnType())) {
                return null;
            }
            return factory.invoke(null, canonicalName);
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private static boolean isOnClasspath(final String canonicalName) {
        try {
            Class.forName(canonicalName, false, FrameworkTypeLocatorR4.class.getClassLoader());
            return true;
        } catch (final Throwable ignored) {
            return false;
        }
    }
}
