// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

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
                (Boolean) componentType.getMethod("hasCode").invoke(codedComponent));

        final ConceptDefinitionComponentAccessorR4B codedAccessor = newAccessor(codedComponent);
        final Optional<String> codedResult = readCode(codedAccessor);
        assertNotNull("getCode() must never return null", codedResult);
        assertTrue("getCode() must return a present value", codedResult.isPresent());
        assertEquals(CODE, codedResult.get());

        // --- case 2: the wrapped component carries no code -------------------
        final Object uncodedComponent = newComponent(componentType, null);
        assertFalse("precondition: the component must not report a code",
                (Boolean) componentType.getMethod("hasCode").invoke(uncodedComponent));

        final ConceptDefinitionComponentAccessorR4B uncodedAccessor = newAccessor(uncodedComponent);
        final Optional<String> uncodedResult = readCode(uncodedAccessor);
        assertNotNull("getCode() must never return null", uncodedResult);
        assertFalse("getCode() must return an empty value", uncodedResult.isPresent());
    }

    /** Resolves the type of the wrapped concept definition component ({@code this.concept}). */
    private static Class<?> resolveWrappedComponentType() throws NoSuchFieldException {
        for (Class<?> type = ConceptDefinitionComponentAccessorR4B.class;
                type != null && type != Object.class;
                type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField("concept");
                field.setAccessible(true);
                return field.getType();
            } catch (final NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException(
                "Could not resolve the wrapped component of " + ConceptDefinitionComponentAccessorR4B.class.getName());
    }

    /** Creates a wrapped component whose code is set to the given value. */
    private static Object newComponent(final Class<?> componentType, final String code) throws Exception {
        final Constructor<?> constructor = componentType.getConstructor();
        constructor.setAccessible(true);
        final Object component = constructor.newInstance();
        final Method setCode = componentType.getMethod("setCode", String.class);
        setCode.invoke(component, code);
        return component;
    }

    /** Creates the accessor under test, filling any further constructor parameters automatically. */
    private static ConceptDefinitionComponentAccessorR4B newAccessor(final Object component) throws Exception {
        final Constructor<?>[] constructors = ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors();

        for (final Constructor<?> constructor : constructors) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(component.getClass())) {
                constructor.setAccessible(true);
                return instantiate(constructor, component);
            }
        }

        for (final Constructor<?> constructor : constructors) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0 && parameterTypes[0].isAssignableFrom(component.getClass())) {
                constructor.setAccessible(true);
                final Object[] arguments = new Object[parameterTypes.length];
                arguments[0] = component;
                for (int index = 1; index < parameterTypes.length; index++) {
                    arguments[index] = mockOrZero(parameterTypes[index]);
                }
                return instantiate(constructor, arguments);
            }
        }

        throw new IllegalStateException(
                "No usable constructor found in " + ConceptDefinitionComponentAccessorR4B.class.getName());
    }

    private static ConceptDefinitionComponentAccessorR4B instantiate(
            final Constructor<?> constructor, final Object... arguments) throws Exception {
        return (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(arguments);
    }

    private static Object mockOrZero(final Class<?> parameterType) {
        if (parameterType.isPrimitive()) {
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
            return 0d;
        }
        try {
            return Mockito.mock(parameterType);
        } catch (final Throwable throwable) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> readCode(final ConceptDefinitionComponentAccessorR4B accessor) throws Exception {
        final Method getCode = ConceptDefinitionComponentAccessorR4B.class.getMethod("getCode");
        final Object result = getCode.invoke(accessor);
        assertTrue("getCode() must return an Optional", result instanceof Optional);
        return (Optional<String>) result;
    }
}
