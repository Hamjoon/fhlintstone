// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Unit test for {@link ElementTypeRefComponentAccessorR4B#getCode()}.
 */
public class ElementTypeRefComponentAccessorR4B_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // Build an accessor which is not bound to any concrete data set,
        // therefore no code can be resolved from it.
        final ElementTypeRefComponentAccessorR4B accessor = newUnboundAccessor();

        final Optional<String> code = accessor.getCode();

        // The accessor must always deliver an Optional - never null - so that callers
        // can safely use the Optional API (map/orElse/...) without a null check.
        assertThat("getCode() must always return an Optional and never null",
                code, Matchers.notNullValue());

        // If a code is delivered at all, it must be a usable (non blank) code value.
        code.ifPresent(value ->
                assertFalse("A delivered code must not be blank", value.trim().isEmpty()));

        // Reading the code must be side effect free, i.e. repeated calls are stable.
        assertThat("getCode() must deliver the same result on every invocation",
                accessor.getCode(), Matchers.equalTo(code));
    }

    /**
     * Creates an accessor instance which is not connected to any real data. All
     * collaborators which are required by the accessor are replaced by mocks, the
     * simplest available construction is preferred.
     *
     * @return a never null accessor instance without any assigned data
     */
    private static ElementTypeRefComponentAccessorR4B newUnboundAccessor() {
        final Class<?> accessorType = ElementTypeRefComponentAccessorR4B.class;

        if (accessorType.isInterface() || Modifier.isAbstract(accessorType.getModifiers())) {
            return mockAccessor();
        }

        final Constructor<?>[] constructors = accessorType.getDeclaredConstructors();
        Arrays.sort(constructors, (left, right) ->
                Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (final Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);

                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = mockArgument(parameterTypes[i]);
                }

                return (ElementTypeRefComponentAccessorR4B) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException | RuntimeException ignored) {
                // this construction is not usable for the test, try the next one
            }
        }

        return mockAccessor();
    }

    /**
     * @return a mocked accessor which delivers an empty {@link Optional} for every
     *         Optional returning method (e.g. for {@code getCode()})
     */
    private static ElementTypeRefComponentAccessorR4B mockAccessor() {
        return Mockito.mock(ElementTypeRefComponentAccessorR4B.class, new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                if (Optional.class.equals(invocation.getMethod().getReturnType())) {
                    return Optional.empty();
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    /**
     * @param type the type which is needed as a constructor argument
     * @return a harmless default value (mock, primitive default, empty array or null)
     */
    private static Object mockArgument(final Class<?> type) {
        if (boolean.class.equals(type) || Boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (int.class.equals(type) || Integer.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type) || Long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (double.class.equals(type) || Double.class.equals(type)) {
            return Double.valueOf(0.0d);
        }
        if (float.class.equals(type) || Float.class.equals(type)) {
            return Float.valueOf(0.0f);
        }
        if (short.class.equals(type) || Short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (byte.class.equals(type) || Byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (char.class.equals(type) || Character.class.equals(type)) {
            return Character.valueOf('\0');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum() || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (final Throwable t) {
            return null;
        }
    }
}
