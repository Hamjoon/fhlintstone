// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

/**
 * Behaviour test for {@link ConceptPropertyComponentAccessorR5#getValue()}:
 * as long as the underlying property has a value, the accessor has to hand back
 * the accessor that the accessor cache delivers for that value.
 */
public class ConceptPropertyComponentAccessorR5_getValue_2_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // The cache hands out a distinguishable accessor for the value of the property ...
        Object cachedAccessor = newCachedAccessor();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, cacheAnswer(cachedAccessor));

        // ... and the accessor under test is wired up with that cache and a property that has a value.
        ConceptPropertyComponentAccessorR5 accessor = newAccessor(cache);

        Optional<?> value = accessor.getValue();

        assertTrue("getValue() has to return a value while the property has one", value.isPresent());
        Object actual = value.get();
        assertThat("getValue() has to return the accessor provided by the cache", actual,
                Matchers.sameInstance(cachedAccessor));
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Creates the object that the mocked cache will hand out. It is a mock of exactly the
     * type {@code getValue()} is expected to deliver, therefore the result can be compared
     * by identity.
     */
    private static Object newCachedAccessor() {
        try {
            Type returnType = ConceptPropertyComponentAccessorR5.class.getMethod("getValue").getGenericReturnType();
            if (returnType instanceof ParameterizedType) {
                Type typeArgument = ((ParameterizedType) returnType).getActualTypeArguments()[0];
                if (typeArgument instanceof Class) {
                    return mockOf((Class<?>) typeArgument, Mockito.RETURNS_DEFAULTS);
                }
            }
        } catch (ReflectiveOperationException e) {
            // getValue() is not reachable - a plain marker object is used instead
        }
        return new Object();
    }

    /**
     * Builds the accessor under test. The constructor is resolved reflectively so that this
     * test only depends on the behaviour of {@code getValue()} and not on the exact wiring
     * (element/cache) of the accessor.
     */
    private static ConceptPropertyComponentAccessorR5 newAccessor(IAccessorCache cache) {
        for (Constructor<?> constructor : ConceptPropertyComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue; // an accessor without a backing element cannot be tested
            }
            try {
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = isAccessorCache(parameterTypes[i])
                            ? cache
                            : mockOf(parameterTypes[i], propertyAnswer());
                }
                constructor.setAccessible(true);
                return (ConceptPropertyComponentAccessorR5) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException e) {
                // this constructor cannot be used - try the next one
            }
        }
        throw new AssertionError("No usable constructor found on " + ConceptPropertyComponentAccessorR5.class.getName());
    }

    /** Any lookup on the cache delivers the given accessor. */
    private static Answer<Object> cacheAnswer(final Object cachedAccessor) {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if ("getAccessor".equals(invocation.getMethod().getName())) {
                    return cachedAccessor;
                }
                return defaultAnswer(invocation);
            }
        };
    }

    /** The backing property reports that it has a value. */
    private static Answer<Object> propertyAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                String methodName = invocation.getMethod().getName();
                if ("hasValue".equals(methodName)) {
                    return Boolean.TRUE;
                }
                if ("getValue".equals(methodName)) {
                    // the content is irrelevant here - the accessor only forwards it to the cache
                    return null;
                }
                return defaultAnswer(invocation);
            }
        };
    }

    private static Object defaultAnswer(InvocationOnMock invocation) throws Throwable {
        Object mock = invocation.getMock();
        String methodName = invocation.getMethod().getName();
        if ("toString".equals(methodName)) {
            return "mock of " + mock.getClass().getName();
        }
        if ("hashCode".equals(methodName)) {
            return System.identityHashCode(mock);
        }
        if ("equals".equals(methodName)) {
            Object[] arguments = invocation.getArguments();
            return arguments.length == 1 && arguments[0] == mock;
        }
        return Mockito.RETURNS_DEFAULTS.answer(invocation);
    }

    private static Object mockOf(Class<?> type, Answer<Object> answer) throws ReflectiveOperationException {
        if (type.isPrimitive() || type.isArray() || type.isEnum() || type.isAnnotation()
                || Object.class.equals(type)) {
            throw new ReflectiveOperationException("Cannot mock " + type.getName());
        }
        try {
            return Mockito.mock(type, answer);
        } catch (RuntimeException e) {
            throw new ReflectiveOperationException("Cannot mock " + type.getName(), e);
        }
    }

    private static boolean isAccessorCache(Class<?> type) {
        return !Object.class.equals(type) && IAccessorCache.class.isAssignableFrom(type);
    }
}
