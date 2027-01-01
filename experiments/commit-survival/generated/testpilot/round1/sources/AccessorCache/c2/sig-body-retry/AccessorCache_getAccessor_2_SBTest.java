package de.fhlintstone.accessors;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public class AccessorCache_getAccessor_2_SBTest {

    @Test
    public void testGetAccessor() throws Exception {
        final Object modelObject = new Object();
        final IAccessor cachedAccessor = Mockito.mock(IAccessor.class);

        final AccessorCache underTest = newAccessorCache();
        installCacheSupplier(underTest, cachedAccessor);

        final IAccessor accessor = underTest.getAccessor(modelObject, IAccessor.class);

        assertThat(accessor, Matchers.sameInstance(cachedAccessor));
    }

    /**
     * Creates the cache under test without depending on its constructor signature.
     * <p>
     * An abstract cache (or any cache whose no-arg constructor cannot be used) cannot be
     * instantiated reflectively - {@link Constructor#newInstance()} would fail with an
     * {@link InstantiationException}. In that case a mock that delegates to the real
     * methods is used instead, so the behaviour under test stays the same.
     */
    private static AccessorCache newAccessorCache() throws Exception {
        if (!Modifier.isAbstract(AccessorCache.class.getModifiers())) {
            try {
                final Constructor<AccessorCache> constructor = AccessorCache.class.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (final ReflectiveOperationException ignored) {
                // no usable no-arg constructor -> fall back to the mock below
            }
        }
        return Mockito.mock(AccessorCache.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * Replaces the cache supplier so that the lookup hands out the given accessor.
     */
    private static void installCacheSupplier(final AccessorCache underTest, final Object accessor) throws Exception {
        final Field cacheSupplierField = findField(underTest.getClass(), "cacheSupplier");
        cacheSupplierField.setAccessible(true);

        final Class<?> supplierType = rawType(cacheSupplierField.getGenericType());
        final Object cacheSupplier = Mockito.mock(supplierType);

        final Method supplierMethod = findNoArgMethod(supplierType);
        Mockito.when(supplierMethod.invoke(cacheSupplier)).thenReturn(accessor);

        cacheSupplierField.set(underTest, cacheSupplier);
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null && !Object.class.equals(current); current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * Prefers a method called "get", falls back to the first declared no-arg method.
     */
    private static Method findNoArgMethod(final Class<?> type) {
        Method fallback = null;
        for (final Method method : type.getMethods()) {
            if (method.getParameterCount() != 0 || Object.class.equals(method.getDeclaringClass())) {
                continue;
            }
            if ("get".equals(method.getName())) {
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("No supplier method found on " + type);
    }

    private static Class<?> rawType(final Type type) {
        if (type instanceof ParameterizedType) {
            return (Class<?>) ((ParameterizedType) type).getRawType();
        }
        return (Class<?>) type;
    }
}
