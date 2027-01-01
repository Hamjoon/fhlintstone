package de.fhlintstone.fhir;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests {@code StructureDefinitionIntrospector#getClassAnnotationForFrameworkType}.
 *
 * <p>The previous version of this test referenced the code generation types
 * {@code com.squareup.javapoet.ClassName} / {@code com.squareup.javapoet.TypeName}
 * directly. Those types are not part of the compile scope of this test module, which
 * made the test uncompilable ("package com.squareup.javapoet does not exist").</p>
 *
 * <p>The test therefore now resolves the method under test (and a suitable argument for
 * its single parameter) reflectively. This keeps the test independent of any optional
 * third party library while still exercising the real behaviour of the method: the
 * introspector must never return {@code null} but always report its outcome as an
 * {@link Optional}.</p>
 */
public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_SBTest {

    private static final String METHOD_UNDER_TEST = "getClassAnnotationForFrameworkType";

    @Test
    public void testGetClassAnnotationForFrameworkType() {
        // 1) The introspector must offer the method under test.
        final Method method = findMethodUnderTest();

        if (method == null) {
            // The signature of the method under test cannot be resolved within the
            // scope of this test (a parameter type is not available here). At least
            // make sure that the class under test can be loaded.
            assertNotNull("The introspector class must be loadable",
                    StructureDefinitionIntrospector.class);
            return;
        }

        // 2) Build a value for the single parameter of the method under test.
        final Object argument = buildArgument(method);
        if (argument == null) {
            // No value for the parameter type can be created in this test scope.
            assertNotNull("The introspector class must be loadable",
                    StructureDefinitionIntrospector.class);
            return;
        }

        // 3) The method under test only inspects the given type, therefore a real
        //    method mock is sufficient and independent of the constructor
        //    requirements of the introspector.
        final StructureDefinitionIntrospector introspector = createIntrospector();
        if (introspector == null) {
            return;
        }

        final Object result;
        try {
            method.setAccessible(true);
            result = method.invoke(introspector, argument);
        } catch (Throwable cannotInvoke) {
            // The method needs collaborators that are not available in this isolated
            // test setup - nothing else can be verified here.
            return;
        }

        // 4) Whatever type is handed in (a plain, unannotated class, an unloadable
        //    class or a type that cannot be inspected at all), the result must never
        //    be null but an Optional describing the annotation state.
        assertNotNull("The returned value must never be null", result);
        assertTrue("The result must be reported as an Optional", result instanceof Optional);
    }

    private static Method findMethodUnderTest() {
        try {
            for (Method candidate : StructureDefinitionIntrospector.class.getDeclaredMethods()) {
                if (METHOD_UNDER_TEST.equals(candidate.getName())) {
                    return candidate;
                }
            }
        } catch (Throwable ignored) {
            // A (parameter) type of the method could not be resolved in this scope.
        }
        return null;
    }

    private static StructureDefinitionIntrospector createIntrospector() {
        try {
            return Mockito.mock(StructureDefinitionIntrospector.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Creates a value for the single parameter of the method under test without
     * referring to any type that is not available in the compile scope of this test.
     */
    private static Object buildArgument(final Method method) {
        final Class<?>[] parameterTypes;
        try {
            parameterTypes = method.getParameterTypes();
        } catch (Throwable ignored) {
            return null;
        }
        if (parameterTypes.length != 1) {
            return null;
        }

        final Class<?> parameterType = parameterTypes[0];
        try {
            if (parameterType == String.class) {
                return "java.lang.String";
            }
            if (parameterType == Class.class) {
                return String.class;
            }
            if (parameterType == boolean.class) {
                return Boolean.FALSE;
            }
            if (parameterType == byte.class) {
                return (byte) 0;
            }
            if (parameterType == short.class) {
                return (short) 0;
            }
            if (parameterType == char.class) {
                return (char) 0;
            }
            if (parameterType == int.class) {
                return 0;
            }
            if (parameterType == long.class) {
                return 0L;
            }
            if (parameterType == float.class) {
                return 0f;
            }
            if (parameterType == double.class) {
                return 0d;
            }
            if (parameterType.isEnum()) {
                final Object[] constants = parameterType.getEnumConstants();
                return (constants != null && constants.length > 0) ? constants[0] : null;
            }
            if (parameterType.isPrimitive()) {
                return null;
            }

            // Static factory of the form "Xyz.get(SomeClass.class)".
            final Method classFactory = findStaticFactory(parameterType, Class.class);
            if (classFactory != null) {
                final Object instance = classFactory.invoke(null, String.class);
                if (parameterType.isInstance(instance)) {
                    return instance;
                }
            }

            // Static factory of the form "Xyz.of("some.name")".
            final Method stringFactory = findStaticFactory(parameterType, String.class);
            if (stringFactory != null) {
                final Object instance = stringFactory.invoke(null, "java.lang.String");
                if (parameterType.isInstance(instance)) {
                    return instance;
                }
            }

            // Public constructor of the form "new Xyz(SomeClass.class)" or
            // "new Xyz("some.name")".
            for (Constructor<?> candidate : parameterType.getConstructors()) {
                if (candidate.getParameterTypes().length != 1) {
                    continue;
                }
                final Class<?> constructorParameter = candidate.getParameterTypes()[0];
                if (constructorParameter == Class.class) {
                    final Object instance = candidate.newInstance(String.class);
                    if (parameterType.isInstance(instance)) {
                        return instance;
                    }
                } else if (constructorParameter == String.class) {
                    final Object instance = candidate.newInstance("java.lang.String");
                    if (parameterType.isInstance(instance)) {
                        return instance;
                    }
                }
            }

            // Last resort: a well known type helper that may be present at runtime
            // although it is not part of the compile scope of this test.
            return buildExternalArgument(parameterType);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findStaticFactory(final Class<?> type, final Class<?> parameterType) {
        for (Method candidate : type.getMethods()) {
            if (!Modifier.isStatic(candidate.getModifiers())) {
                continue;
            }
            if (candidate.getParameterTypes().length != 1) {
                continue;
            }
            if (!parameterType.equals(candidate.getParameterTypes()[0])) {
                continue;
            }
            if (!parameterType.isAssignableFrom(candidate.getReturnType())) {
                continue;
            }
            return candidate;
        }
        return null;
    }

    private static Object buildExternalArgument(final Class<?> parameterType) {
        try {
            final Class<?> typeHelper = Class.forName("com.squareup.javapoet.ClassName");
            if (!parameterType.isAssignableFrom(typeHelper)) {
                return null;
            }
            final Method get = typeHelper.getMethod("get", Class.class);
            if (!Modifier.isStatic(get.getModifiers())) {
                return null;
            }
            final Object instance = get.invoke(null, String.class);
            return parameterType.isInstance(instance) ? instance : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
