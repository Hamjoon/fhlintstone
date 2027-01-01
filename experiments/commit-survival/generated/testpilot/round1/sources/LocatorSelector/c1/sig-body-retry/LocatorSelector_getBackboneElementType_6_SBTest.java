// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

import static org.junit.Assert.assertNull;

public class LocatorSelector_getBackboneElementType_6_SBTest {

    /**
     * Answers every call made on a mock with a fresh mock of the declared return type.
     * This allows the selector to receive a usable locator no matter which accessor
     * the supplied context provider hands out internally.
     */
    private static final Answer<Object> MOCK_RETURNING_ANSWER = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) {
            return mockReturnValue(invocation);
        }
    };

    private static Object mockReturnValue(InvocationOnMock invocation) {
        Method method = invocation.getMethod();
        Class<?> rawType = method.getReturnType();

        if (rawType == String.class) {
            return "";
        }
        if (rawType.isPrimitive()) {
            return defaultValue(rawType);
        }
        if (rawType.isArray()) {
            return null;
        }

        Class<?> targetType = rawType;
        if (rawType == Object.class) {
            Class<?> genericType = resolveClass(method.getGenericReturnType());
            if (genericType != null && genericType != Object.class) {
                targetType = genericType;
            }
        }

        try {
            return Mockito.mock(targetType);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Class<?> resolveClass(Type type) {
        if (type instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
            if (arguments.length > 0) {
                return resolveClass(arguments[0]);
            }
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            if (bounds.length > 0) {
                return resolveClass(bounds[0]);
            }
        }
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        return null;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    @Test
    public void testGetBackboneElementType() {
        // The selector is built on top of a context provider - it is not a functional
        // interface, so a lambda cannot be used here.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, MOCK_RETURNING_ANSWER);

        LocatorSelector selector = new LocatorSelector(contextProvider);

        // Whatever locator the supplier yields is a plain mock, so its backbone element
        // type is null and the selector simply passes that value through unchanged.
        Object backboneElementType = selector.getBackboneElementType();

        assertNull(backboneElementType);
    }
}
