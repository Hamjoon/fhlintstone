package de.fhlintstone.accessors.model;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests {@code getCode()} of the accessor for a FHIR concept definition component.
 * <p>
 * The concrete FHIR model class is resolved at runtime (in R5 the component classes were
 * renamed, e.g. {@code ConceptDefinition} instead of {@code ConceptDefinitionComponent}),
 * therefore the whole interaction happens reflectively and stays compilable regardless of
 * the exact model class and constructor signature used by the accessor.
 */
public class ConceptDefinitionComponentAccessorR5_getCode_2_SBUTest {

    private static final String[] CANDIDATE_MODEL_CLASSES = {
            "org.hl7.fhir.r5.model.ConceptDefinition",
            "org.hl7.fhir.r5.model.ConceptDefinitionComponent",
            "org.hl7.fhir.r4.model.ConceptDefinition",
            "org.hl7.fhir.r4.model.ConceptDefinitionComponent",
            "org.hl7.fhir.dstu3.model.ConceptDefinition",
            "org.hl7.fhir.dstu3.model.ConceptDefinitionComponent"
    };

    @Test
    public void testGetCode() throws Exception {
        // given a concept definition component that carries a code ...
        final Class<?> componentClass = resolveComponentClass();

        final Object componentWithCode = newEmptyComponent(componentClass);
        setCode(componentWithCode, "89762-0");

        // ... and one that does not carry any code
        final Object componentWithoutCode = newEmptyComponent(componentClass);

        final Object accessorWithCode = newAccessor(componentClass, componentWithCode);
        final Object accessorWithoutCode = newAccessor(componentClass, componentWithoutCode);

        // when the code is present, it is returned wrapped in an Optional
        final Optional<String> codeWithCode = getCode(accessorWithCode);
        assertTrue("The code should be present", codeWithCode.isPresent());
        assertEquals("89762-0", codeWithCode.get());
        assertThat(codeWithCode, Matchers.equalTo(Optional.<String>of("89762-0")));

        // when no code is present, an empty Optional is returned
        final Optional<String> codeWithoutCode = getCode(accessorWithoutCode);
        assertFalse("The code should not be present", codeWithoutCode.isPresent());
        assertThat(codeWithoutCode, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Determines the FHIR model class the accessor is working on.
     */
    private static Class<?> resolveComponentClass() {
        final List<Class<?>> candidates = new ArrayList<Class<?>>();

        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            for (final Class<?> parameterType : constructor.getParameterTypes()) {
                if (isFhirModel(parameterType)) {
                    candidates.add(parameterType);
                }
            }
        }

        for (final Class<?> candidate : candidates) {
            if (candidate.getSimpleName().contains("ConceptDefinition")) {
                return candidate;
            }
        }

        for (final String name : CANDIDATE_MODEL_CLASSES) {
            try {
                final Class<?> loaded = Class.forName(name);
                if (isFhirModel(loaded)) {
                    return loaded;
                }
            } catch (final ClassNotFoundException ignored) {
                // try the next candidate
            }
        }

        if (!candidates.isEmpty()) {
            return candidates.get(0);
        }

        throw new IllegalStateException("Unable to determine the FHIR model class used by the accessor.");
    }

    private static boolean isFhirModel(final Class<?> type) {
        if (type == null || type.isPrimitive() || type.isArray() || type.isInterface()) {
            return false;
        }
        if (Modifier.isAbstract(type.getModifiers())) {
            return false;
        }
        final String name = type.getName();
        return name.startsWith("org.hl7.fhir") || name.startsWith("ca.uhn.fhir");
    }

    /**
     * Creates the accessor under test for the given FHIR component, independent of the
     * concrete constructor signature (with or without additional arguments).
     */
    private static Object newAccessor(final Class<?> componentClass, final Object component) throws Exception {
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();

            int index = -1;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(component)) {
                    index = i;
                    break;
                }
            }
            if (index < 0) {
                continue;
            }

            constructor.setAccessible(true);
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = (i == index) ? component : mockArgument(parameterTypes[i]);
            }
            return constructor.newInstance(arguments);
        }

        throw new IllegalStateException("No constructor of the accessor accepting a "
                + componentClass.getName() + " was found.");
    }

    private static Object mockArgument(final Class<?> type) {
        if (type.isPrimitive()) {
            return defaultValue(type);
        }
        if (Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (final Throwable throwable) {
            return null;
        }
    }

    private static Object defaultValue(final Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        return null;
    }

    private static Object newEmptyComponent(final Class<?> componentClass) throws Exception {
        final Constructor<?> constructor = componentClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static void setCode(final Object component, final String code) throws Exception {
        for (final Method method : component.getClass().getMethods()) {
            if (!"setCode".equals(method.getName()) || method.isSynthetic()) {
                continue;
            }
            final Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length != 1) {
                continue;
            }
            method.setAccessible(true);

            if (String.class.equals(parameterTypes[0])) {
                method.invoke(component, code);
                return;
            }

            if (isFhirModel(parameterTypes[0])) {
                final Object value = newEmptyComponent(parameterTypes[0]);
                final Method innerSetter = findMethod(parameterTypes[0], "setCode", String.class);
                if (innerSetter != null) {
                    innerSetter.invoke(value, code);
                }
                method.invoke(component, value);
                return;
            }
        }

        throw new IllegalStateException("No suitable setCode method found on "
                + component.getClass().getName() + ".");
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> getCode(final Object accessor) throws Exception {
        final Method method = findMethod(accessor.getClass(), "getCode");
        if (method == null) {
            throw new IllegalStateException("No getCode() method found on "
                    + accessor.getClass().getName() + ".");
        }
        final Object result = method.invoke(accessor);

        if (result instanceof Optional) {
            return (Optional<String>) (Optional<?>) result;
        }
        if (result == null) {
            return Optional.empty();
        }
        if (result instanceof String) {
            return Optional.of((String) result);
        }
        return Optional.of(String.valueOf(result));
    }

    private static Method findMethod(final Class<?> type, final String name, final Class<?>... parameterTypes) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                final Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (final NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
