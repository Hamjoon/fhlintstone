// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link ConceptDefinitionComponentAccessorR4B#getCode()}.
 *
 * <p>The accessor simply forwards the code of the wrapped concept definition component:
 * a present code leads to {@code Optional.of(code)}, a missing code leads to
 * {@code Optional.empty()}.</p>
 */
public class ConceptDefinitionComponentAccessorR4B_getCode_2_SBUTest {

    private static final String CODE = "urn:oid:1.2.276.0.76#11222-8";

    @Test
    public void testGetCode() throws Exception {
        final Class<?> componentType = resolveWrappedComponentType();

        // --- case 1: the wrapped component carries a code --------------------
        final Object codedComponent = newComponent(componentType, CODE);
        assertTrue("precondition: the component must report a code",
                (Boolean) findMethod(componentType, "hasCode").invoke(codedComponent));

        final ConceptDefinitionComponentAccessorR4B codedAccessor = newAccessor(codedComponent);
        final Optional<String> codedResult = readCode(codedAccessor);
        assertNotNull("getCode() must never return null", codedResult);
        assertTrue("getCode() must return a present value", codedResult.isPresent());
        assertEquals(CODE, codedResult.get());

        // --- case 2: the wrapped component carries no code -------------------
        final Object uncodedComponent = newComponent(componentType, null);
        assertFalse("precondition: the component must not report a code",
                (Boolean) findMethod(componentType, "hasCode").invoke(uncodedComponent));

        final ConceptDefinitionComponentAccessorR4B uncodedAccessor = newAccessor(uncodedComponent);
        final Optional<String> uncodedResult = readCode(uncodedAccessor);
        assertNotNull("getCode() must never return null", uncodedResult);
        assertFalse("getCode() must return an empty value", uncodedResult.isPresent());
    }

    /** Resolves the field holding the wrapped concept definition component ({@code this.concept}). */
    private static Field resolveConceptField() throws NoSuchFieldException {
        for (Class<?> type = ConceptDefinitionComponentAccessorR4B.class;
                type != null && type != Object.class;
                type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField("concept");
                if (Modifier.isStatic(field.getModifiers())) {
                    // not an instance reference to the wrapped component
                    continue;
                }
                field.setAccessible(true);
                return field;
            } catch (final NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException(
                "Could not resolve the wrapped component of " + ConceptDefinitionComponentAccessorR4B.class.getName());
    }

    /** Resolves the type of the wrapped concept definition component ({@code this.concept}). */
    private static Class<?> resolveWrappedComponentType() throws NoSuchFieldException {
        return resolveConceptField().getType();
    }

    /** Creates a wrapped component whose code is set to the given value. */
    private static Object newComponent(final Class<?> componentType, final String code) throws Exception {
        final Object component = instantiateComponent(componentType);
        final Method setCode = findMethod(componentType, "setCode", String.class);
        setCode.invoke(component, code);
        return component;
    }

    private static Object instantiateComponent(final Class<?> componentType) throws Exception {
        try {
            final Constructor<?> constructor = componentType.getConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException primaryFailure) {
            // fall back to a declared (possibly non-public) no-argument constructor
            final Constructor<?> constructor = componentType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        }
    }

    /**
     * Creates the accessor under test.
     *
     * <p>The constructor is chosen independently of the position of the wrapped component: every
     * parameter that can hold the component receives it, all remaining parameters are filled with
     * harmless placeholders (mocks, empty collections, zero values). Afterwards the component is
     * bound to the {@code concept} field, so the accessor definitely refers to the tested
     * component - no matter how the constructor is declared.</p>
     */
    private static ConceptDefinitionComponentAccessorR4B newAccessor(final Object component) throws Exception {
        final Field conceptField = resolveConceptField();
        final List<Constructor<?>> constructors = new ArrayList<>(
                Arrays.asList(ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()));
        constructors.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length);
            }
        });

        final List<String> failures = new ArrayList<>();
        for (final Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                final Object[] arguments = buildArguments(constructor.getParameterTypes(), component);
                final ConceptDefinitionComponentAccessorR4B accessor =
                        (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(arguments);
                bindComponent(accessor, conceptField, component);
                return accessor;
            } catch (final Throwable throwable) {
                failures.add(describe(constructor) + " -> " + throwable);
            }
        }

        // last resort: create the instance without running any constructor logic
        try {
            final ConceptDefinitionComponentAccessorR4B accessor = allocateWithoutConstructor();
            bindComponent(accessor, conceptField, component);
            return accessor;
        } catch (final Throwable throwable) {
            failures.add("allocation without constructor -> " + throwable);
        }

        throw new IllegalStateException("No usable constructor found in "
                + ConceptDefinitionComponentAccessorR4B.class.getName() + "; tried: " + failures);
    }

    private static Object[] buildArguments(final Class<?>[] parameterTypes, final Object component) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            arguments[index] = argumentFor(parameterTypes[index], component);
        }
        return arguments;
    }

    private static Object argumentFor(final Class<?> parameterType, final Object component) {
        if (parameterType.isPrimitive()) {
            return zeroOf(parameterType);
        }
        if (parameterType.isAssignableFrom(component.getClass())) {
            return component;
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (String.class.equals(parameterType)) {
            return "";
        }
        if (Optional.class.equals(parameterType)) {
            return Optional.empty();
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (List.class.isAssignableFrom(parameterType)) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(parameterType)) {
            return new HashSet<>();
        }
        if (Map.class.isAssignableFrom(parameterType)) {
            return new HashMap<>();
        }
        return mockOrZero(parameterType);
    }

    private static void bindComponent(final Object accessor, final Field conceptField, final Object component) {
        try {
            conceptField.set(accessor, component);
        } catch (final Throwable ignored) {
            // the constructor already received the component - nothing else we can do here
        }
    }

    private static ConceptDefinitionComponentAccessorR4B allocateWithoutConstructor() throws Exception {
        final sun.reflect.ReflectionFactory factory = sun.reflect.ReflectionFactory.getReflectionFactory();
        final Constructor<?> objectConstructor = Object.class.getDeclaredConstructor();
        final Constructor<?> serializationConstructor = factory.newConstructorForSerialization(
                ConceptDefinitionComponentAccessorR4B.class, objectConstructor);
        serializationConstructor.setAccessible(true);
        return (ConceptDefinitionComponentAccessorR4B) serializationConstructor.newInstance();
    }

    private static Object zeroOf(final Class<?> parameterType) {
        if (boolean.class.equals(parameterType)) {
            return Boolean.FALSE;
        }
        if (char.class.equals(parameterType)) {
            return (char) 0;
        }
        if (byte.class.equals(parameterType)) {
            return (byte) 0;
        }
        if (short.class.equals(parameterType)) {
            return (short) 0;
        }
        if (int.class.equals(parameterType)) {
            return 0;
        }
        if (long.class.equals(parameterType)) {
            return 0L;
        }
        if (float.class.equals(parameterType)) {
            return 0f;
        }
        if (double.class.equals(parameterType)) {
            return 0d;
        }
        return null;
    }

    private static Object mockOrZero(final Class<?> parameterType) {
        try {
            return Mockito.mock(parameterType);
        } catch (final Throwable throwable) {
            return null;
        }
    }

    private static String describe(final Constructor<?> constructor) {
        return constructor.toGenericString();
    }

    /** Looks up a method, walking up the class hierarchy if necessary. */
    private static Method findMethod(final Class<?> type, final String name, final Class<?>... parameterTypes)
            throws NoSuchMethodException {
        try {
            final Method method = type.getMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (final NoSuchMethodException ignored) {
            // search the hierarchy (including non-public declarations)
        }
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                final Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (final NoSuchMethodException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchMethodException(name + " not found on " + type.getName());
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> readCode(final ConceptDefinitionComponentAccessorR4B accessor) throws Exception {
        final Method getCode = findMethod(ConceptDefinitionComponentAccessorR4B.class, "getCode");
        final Object result = getCode.invoke(accessor);
        assertTrue("getCode() must return an Optional", result instanceof Optional);
        return (Optional<String>) result;
    }
}
