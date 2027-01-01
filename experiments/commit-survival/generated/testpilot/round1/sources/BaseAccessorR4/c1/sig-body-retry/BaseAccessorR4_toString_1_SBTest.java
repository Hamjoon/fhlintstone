package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertNotNull;

public class BaseAccessorR4_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        // BaseAccessorR4's constructor requires an IAccessorCache in addition to the
        // wrapped accessor, so the instance is created reflectively. This keeps the
        // test independent of the exact constructor signature while still exercising
        // the real object.
        final Object[] created = createAccessorUnderTest();
        assertNotNull("BaseAccessorR4 could not be instantiated", created[0]);

        @SuppressWarnings("rawtypes")
        final BaseAccessorR4 accessor = (BaseAccessorR4) created[0];

        // The wrapped ("base") accessor whose toString() must be delegated to.
        final Accessor base = (Accessor) created[1];
        assertNotNull("Could not determine the wrapped base accessor", base);

        Mockito.when(base.toString()).thenReturn("mocked-base-accessor");

        // toString() simply forwards to the base accessor.
        assertThat(accessor.toString(), equalTo("mocked-base-accessor"));
        assertThat(accessor.toString(), is(base.toString()));

        // Repeated calls keep delegating to the same base accessor.
        assertThat(accessor.toString(), is(not(nullValue())));
        Mockito.verify(base, Mockito.atLeastOnce()).toString();
    }

    /**
     * Creates a {@code BaseAccessorR4} instance and determines the accessor it wraps.
     *
     * @return an array holding the created accessor at index 0 and the wrapped base
     *         accessor (as {@link Accessor}) at index 1
     */
    private static Object[] createAccessorUnderTest() throws Exception {
        final Accessor candidate = Mockito.mock(Accessor.class);

        final Constructor<?> constructor = selectConstructor(candidate);
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        Accessor wrapped = null;

        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> type = parameterTypes[i];
            if (type.isAssignableFrom(candidate.getClass())) {
                // this parameter takes the wrapped accessor
                arguments[i] = candidate;
                wrapped = candidate;
            } else if (Accessor.class.isAssignableFrom(type)) {
                final Object mock = mockOrNull(type);
                arguments[i] = mock;
                if (wrapped == null && mock instanceof Accessor) {
                    wrapped = (Accessor) mock;
                }
            } else {
                // e.g. the required IAccessorCache
                arguments[i] = mockOrNull(type);
            }
        }

        final Object instance;
        try {
            instance = constructor.newInstance(arguments);
        } catch (InvocationTargetException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new IllegalStateException("BaseAccessorR4 could not be instantiated", cause);
        }

        return new Object[] { instance, wrapped };
    }

    private static Constructor<?> selectConstructor(final Accessor candidate) {
        Constructor<?> fallback = null;
        for (Constructor<?> constructor : BaseAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 0) {
                continue;
            }
            for (Class<?> parameter : parameters) {
                if (parameter.isAssignableFrom(candidate.getClass())) {
                    return constructor;
                }
            }
            if (fallback == null || parameters.length > fallback.getParameterTypes().length) {
                fallback = constructor;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("BaseAccessorR4 exposes no usable constructor");
        }
        return fallback;
    }

    private static Object mockOrNull(final Class<?> type) {
        try {
            if (!type.isPrimitive()
                    && (type.isInterface() || !Modifier.isFinal(type.getModifiers()))) {
                return Mockito.mock(type);
            }
            return type.getDeclaredConstructor().newInstance();
        } catch (Throwable t) {
            return null;
        }
    }
}
