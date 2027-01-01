// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<String> getBaseCastingMethod(TypeName targetType)
public class LocatorSelector_getBaseCastingMethod_13_STest {

    @Test
    public void testGetBaseCastingMethod() throws Throwable {
        // The selector needs the surrounding context (e.g. the FHIR version) to be able to
        // resolve the casting method for a given target type.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Resolve the method under test (and therefore its parameter type) by reflection, so that
        // the test does not depend on the concrete "TypeName" type being visible here.
        Method getBaseCastingMethod = resolveGetBaseCastingMethod();
        assertNotNull("LocatorSelector#getBaseCastingMethod(...) must exist", getBaseCastingMethod);
        getBaseCastingMethod.setAccessible(true);

        // A target type for which the base casting method should be resolved.
        Object targetType = createTargetType(getBaseCastingMethod.getParameterTypes()[0]);

        Object rawResult = getBaseCastingMethod.invoke(locatorSelector, targetType);

        // The contract of the method is to deliver an Optional, therefore it must never be null.
        assertThat("getBaseCastingMethod() must always return an Optional",
                rawResult, Matchers.notNullValue());
        assertTrue("getBaseCastingMethod() must return an Optional",
                rawResult instanceof Optional);

        Optional<?> baseCastingMethod = (Optional<?>) rawResult;

        // If a casting method is delivered, it has to be a usable (non empty) method name.
        if (baseCastingMethod.isPresent()) {
            Object method = baseCastingMethod.get();
            assertThat("a resolved casting method must be a String",
                    method, Matchers.instanceOf(String.class));
            assertThat("a resolved casting method must not be empty",
                    (String) method, Matchers.not(Matchers.isEmptyString()));
        }

        // The resolution must be stable for the very same target type.
        assertThat("getBaseCastingMethod() must deliver a stable result",
                getBaseCastingMethod.invoke(locatorSelector, targetType),
                Matchers.is(rawResult));
    }

    private static Method resolveGetBaseCastingMethod() {
        for (Method candidate : LocatorSelector.class.getMethods()) {
            if ("getBaseCastingMethod".equals(candidate.getName())
                    && candidate.getParameterCount() == 1) {
                return candidate;
            }
        }
        for (Method candidate : LocatorSelector.class.getDeclaredMethods()) {
            if ("getBaseCastingMethod".equals(candidate.getName())
                    && candidate.getParameterCount() == 1) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Creates a usable instance of the given target type without knowing its concrete class:
     * first a real instance is looked up (enum constant / static field), afterwards a mock,
     * a no arg constructor or a well known static factory is used.
     */
    private static Object createTargetType(Class<?> type) {
        if (type == null) {
            return null;
        }

        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }

        for (Field field : type.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && type.isAssignableFrom(field.getType())) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(null);
                    if (type.isInstance(value)) {
                        return value;
                    }
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }

        if (!type.isPrimitive()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                // e.g. final types without the inline mock maker - fall through
            }

            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Throwable ignored) {
                // fall through
            }

            for (String factory : new String[]{"valueOf", "valueOf", "get", "of", "create", "from"}) {
                try {
                    Method method = type.getMethod(factory, Class.class);
                    Object value = method.invoke(null, Object.class);
                    if (type.isInstance(value)) {
                        return value;
                    }
                } catch (Throwable ignored) {
                    // try the next factory
                }
            }
        }

        return defaultValue(type);
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == double.class) {
            return 0d;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == char.class) {
            return '\u0000';
        }
        return null;
    }
}
