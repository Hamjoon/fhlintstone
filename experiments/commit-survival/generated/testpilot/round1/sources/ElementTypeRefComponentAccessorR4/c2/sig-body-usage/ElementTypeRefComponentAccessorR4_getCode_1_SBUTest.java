// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit test for {@link ElementTypeRefComponentAccessorR4#getCode()}.
 *
 * <p>The wrapped type ref component is not part of the accessor's public API, therefore the
 * collaborator is created generically (via reflection on the accessor's constructor) and stubbed
 * with Mockito. This keeps the test independent of the concrete component type while still
 * exercising both branches of {@code getCode()}.</p>
 */
public class ElementTypeRefComponentAccessorR4_getCode_1_SBUTest {

    private static final String CODE = "urn:fhlintstone:accessors:model:test-code";

    @Test
    public void testGetCode() throws Exception {
        final Constructor<?> constructor = findConstructorUnderTest();
        assertNotNull("ElementTypeRefComponentAccessorR4 does not expose a usable constructor.", constructor);
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        final List<Object> components = new ArrayList<Object>();
        final List<Method> hasCodeMethods = new ArrayList<Method>();
        final List<Method> getCodeMethods = new ArrayList<Method>();

        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> parameterType = parameterTypes[i];
            if (parameterType.isPrimitive()
                    || parameterType.isEnum()
                    || String.class.equals(parameterType)
                    || Modifier.isFinal(parameterType.getModifiers())) {
                arguments[i] = defaultValue(parameterType);
                continue;
            }
            final Object argument = mock(parameterType);
            arguments[i] = argument;
            if (hasNoArgMethod(parameterType, "hasCode") && hasNoArgMethod(parameterType, "getCode")) {
                components.add(argument);
                hasCodeMethods.add(parameterType.getMethod("hasCode"));
                getCodeMethods.add(parameterType.getMethod("getCode"));
            }
        }

        assertFalse("Could not determine the wrapped type ref component.", components.isEmpty());

        // given - the wrapped component provides a code
        for (int i = 0; i < components.size(); i++) {
            when((Boolean) hasCodeMethods.get(i).invoke(components.get(i))).thenReturn(Boolean.TRUE);
            when((Object) getCodeMethods.get(i).invoke(components.get(i))).thenReturn(CODE);
        }

        final ElementTypeRefComponentAccessorR4 accessor =
                (ElementTypeRefComponentAccessorR4) constructor.newInstance(arguments);

        // when / then - the code of the wrapped component is returned
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));

        // given - the wrapped component provides no code
        for (int i = 0; i < components.size(); i++) {
            when((Boolean) hasCodeMethods.get(i).invoke(components.get(i))).thenReturn(Boolean.FALSE);
        }

        // when / then - an empty optional is returned
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Picks the constructor that receives the wrapped type ref component, falling back to the
     * constructor with the most parameters.
     */
    private static Constructor<?> findConstructorUnderTest() {
        Constructor<?> widest = null;
        for (final Constructor<?> constructor : ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors()) {
            if (widest == null || constructor.getParameterCount() > widest.getParameterCount()) {
                widest = constructor;
            }
            for (final Class<?> parameterType : constructor.getParameterTypes()) {
                if (!parameterType.isPrimitive()
                        && !Modifier.isFinal(parameterType.getModifiers())
                        && hasNoArgMethod(parameterType, "hasCode")
                        && hasNoArgMethod(parameterType, "getCode")) {
                    return constructor;
                }
            }
        }
        return widest;
    }

    private static boolean hasNoArgMethod(final Class<?> type, final String name) {
        for (final Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }

    private static Object defaultValue(final Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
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
        return null;
    }
}
