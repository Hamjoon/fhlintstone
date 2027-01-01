// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.Optional;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public Optional<IPropertyAccessor> getChildByName(String name)
public class BaseAccessorR4B_getChildByName_3_SBTest {

    @Test
    public void testGetChildByName() throws Exception {
        final String knownName = "knownChild";
        final String unknownName = "unknownChild";

        // The type of the property accessors which are handed out by the cache.
        final Class<?> propertyAccessorType = propertyAccessorType();
        final Object propertyAccessor = Mockito.mock(propertyAccessorType);

        // The cache which is handed out by getCache() of the accessor under test.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                if ("getAccessor".equals(invocation.getMethod().getName())) {
                    return propertyAccessor;
                }
                return null;
            }
        });

        // The accessor under test: every method is executed for real, only getCache()
        // is replaced by the mocked cache above.
        final BaseAccessorR4B accessor = Mockito.mock(BaseAccessorR4B.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if ("getCache".equals(invocation.getMethod().getName())) {
                    return cache;
                }
                return invocation.callRealMethod();
            }
        });
        injectCache(accessor, cache);

        // The object which is wrapped by the accessor under test.
        final Field baseField = findField(BaseAccessorR4B.class, "base");
        assertNotNull("BaseAccessorR4B has no field named 'base'", baseField);
        baseField.setAccessible(true);

        final Class<?> baseType = baseField.getType();
        final Object child = Mockito.mock(returnType(baseType, "getChildByName"));
        final Object base = Mockito.mock(baseType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                final Object[] arguments = invocation.getArguments();
                if ("getChildByName".equals(invocation.getMethod().getName())
                        && arguments.length == 1 && knownName.equals(arguments[0])) {
                    return child;
                }
                return null;
            }
        });
        baseField.set(accessor, base);

        // A child which exists is wrapped into a property accessor.
        final Optional<?> result = accessor.getChildByName(knownName);
        assertThat(result.isPresent(), Matchers.is(true));
        assertSame(propertyAccessor, result.get());

        // A child which does not exist is reported as an empty optional.
        assertThat(accessor.getChildByName(unknownName), Matchers.equalTo(Optional.empty()));
    }

    /**
     * Makes sure that the accessor under test hands out the mocked cache, even if
     * getCache() cannot be intercepted by Mockito (private or final).
     */
    private static void injectCache(final Object accessor, final IAccessorCache cache) {
        for (Class<?> type = BaseAccessorR4B.class; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        && IAccessorCache.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        field.set(accessor, cache);
                    } catch (Exception ignored) {
                        // not injectable, the interception of getCache() is used instead
                    }
                }
            }
        }
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look further up the hierarchy
            }
        }
        return null;
    }

    private static Class<?> returnType(final Class<?> type, final String name) {
        try {
            return type.getMethod(name, String.class).getReturnType();
        } catch (NoSuchMethodException ignored) {
            // look further up the hierarchy
        }
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 1
                        && String.class.equals(method.getParameterTypes()[0])) {
                    return method.getReturnType();
                }
            }
        }
        throw new IllegalStateException("Cannot determine the return type of " + name + ".");
    }

    private static Class<?> propertyAccessorType() {
        for (Class<?> current = BaseAccessorR4B.class; current != null; current = current.getSuperclass()) {
            try {
                final Method method = current.getDeclaredMethod("getChildByName", String.class);
                if (method.getGenericReturnType() instanceof ParameterizedType) {
                    final Object argument = ((ParameterizedType) method.getGenericReturnType())
                            .getActualTypeArguments()[0];
                    if (argument instanceof Class) {
                        return (Class<?>) argument;
                    }
                }
            } catch (NoSuchMethodException ignored) {
                // look further up the hierarchy
            }
        }
        throw new IllegalStateException("Cannot determine the type of the property accessors.");
    }
}
