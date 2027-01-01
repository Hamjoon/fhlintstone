// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests {@link ConceptPropertyComponentAccessorR4#getValue()}.
 *
 * <p>The accessor is instantiated reflectively, because the exact order of the
 * constructor parameters (cache / wrapped model element) is not needed here - the
 * important part is that the accessor is backed by a mocked accessor cache and by a
 * (non null) model element which currently does not carry any value.</p>
 */
public class ConceptPropertyComponentAccessorR4_getValue_2_STest {

    /**
     * A cache mock that never answers {@code null} for methods returning an
     * {@link Optional} and otherwise falls back to Mockito's default answers.
     */
    private static IAccessorCache createCache() {
        return Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                if (Optional.class.equals(invocation.getMethod().getReturnType())) {
                    return Optional.empty();
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    private static int countPrimitiveParameters(final Constructor<?> constructor) {
        int count = 0;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isPrimitive()) {
                count++;
            }
        }
        return count;
    }

    private static Object createArgument(final Class<?> parameterType, final IAccessorCache cache) {
        if (parameterType.isInstance(cache)) {
            return cache;
        }
        if (parameterType.isPrimitive()) {
            if (boolean.class.equals(parameterType)) {
                return Boolean.FALSE;
            }
            if (byte.class.equals(parameterType)) {
                return Byte.valueOf((byte) 0);
            }
            if (short.class.equals(parameterType)) {
                return Short.valueOf((short) 0);
            }
            if (character_type(parameterType)) {
                return Character.valueOf('\0');
            }
            if (int.class.equals(parameterType)) {
                return Integer.valueOf(0);
            }
            if (long.class.equals(parameterType)) {
                return Long.valueOf(0L);
            }
            if (float.class.equals(parameterType)) {
                return Float.valueOf(0f);
            }
            return Double.valueOf(0d);
        }

        // prefer a freshly created, empty model element ...
        try {
            Constructor<?> noArgConstructor = parameterType.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            return noArgConstructor.newInstance();
        } catch (final Exception ignored) {
            // ... and fall back to a mock if there is no usable no-arg constructor
        }
        try {
            return Mockito.mock(parameterType);
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private static boolean character_type(final Class<?> parameterType) {
        return char.class.equals(parameterType);
    }

    private static ConceptPropertyComponentAccessorR4 createAccessor(final IAccessorCache cache) {
        Constructor<?>[] constructors = ConceptPropertyComponentAccessorR4.class.getDeclaredConstructors();
        List<Constructor<?>> candidates = new ArrayList<>(Arrays.asList(constructors));
        candidates.sort(Comparator.comparingInt(
                new java.util.function.ToIntFunction<Constructor<?>>() {
                    @Override
                    public int applyAsInt(final Constructor<?> constructor) {
                        return countPrimitiveParameters(constructor);
                    }
                }));

        RuntimeException lastFailure = null;
        for (Constructor<?> constructor : candidates) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i], cache);
            }
            try {
                constructor.setAccessible(true);
                return (ConceptPropertyComponentAccessorR4) constructor.newInstance(arguments);
            } catch (final Exception | LinkageError failure) {
                lastFailure = new RuntimeException(
                        "could not instantiate ConceptPropertyComponentAccessorR4 via "
                                + constructor.toGenericString(), failure);
            }
        }
        throw lastFailure != null ? lastFailure
                : new IllegalStateException("no usable constructor found");
    }

    @Test
    public void testGetValue() {
        // given: an accessor that is backed by a mocked accessor cache and that
        // currently has no value available
        IAccessorCache cache = createCache();
        ConceptPropertyComponentAccessorR4 accessor = createAccessor(cache);

        // when
        Optional<?> value = accessor.getValue();

        // then: getValue() always answers with an Optional (never with null) and,
        // because no value is set, it reports the absence of a value
        assertThat(value, Matchers.notNullValue());
        assertThat(value.isPresent(), Matchers.is(false));
    }
}
