package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import org.junit.Test;
import org.mockito.stubbing.Answer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class BaseAccessorR5_getChildByName_3_SBTest {

    @Test
    public void testGetChildByName() throws Throwable {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final IPropertyAccessor cachedChild = mock(IPropertyAccessor.class);

        // Partial mock: the real implementation of getChildByName(String) is executed,
        // only the surrounding infrastructure (the accessor cache) is replaced.
        // getCache() is protected in a super class of another package, therefore it cannot be
        // stubbed with doReturn(...).when(accessor).getCache() from here. Instead the cache is
        // served by a custom default answer (a reflective field injection is added below as well).
        final Answer<Object> realMethodsWithCache = invocation -> {
            final Method method = invocation.getMethod();
            if (isCacheProvider(method)) {
                return cache;
            }
            if (Object.class.equals(method.getDeclaringClass())) {
                return RETURNS_DEFAULTS.answer(invocation);
            }
            return CALLS_REAL_METHODS.answer(invocation);
        };
        final BaseAccessorR5 accessor = mock(BaseAccessorR5.class, realMethodsWithCache);

        // The underlying model is reached through the "base" field of the accessor.
        final Field baseField = findField(BaseAccessorR5.class, field -> "base".equals(field.getName()));
        assertNotNull("BaseAccessorR5 is expected to keep the underlying model in a 'base' field", baseField);
        baseField.setAccessible(true);

        final Class<?> baseType = baseField.getType();
        final Method getChildByName = findMethod(baseType, "getChildByName", String.class);
        assertNotNull("the base model is expected to provide getChildByName(String)", getChildByName);
        getChildByName.setAccessible(true);

        final Object rawChild = mock(getChildByName.getReturnType());

        final AtomicReference<Object> childToReturn = new AtomicReference<>(rawChild);
        final Object base = mock(baseType, invocation -> "getChildByName".equals(invocation.getMethod().getName())
                ? childToReturn.get()
                : RETURNS_DEFAULTS.answer(invocation));
        baseField.set(accessor, base);

        // Fallback in case getCache() simply reads a field instead of being overridable.
        final Field cacheField = findField(BaseAccessorR5.class,
                field -> IAccessorCache.class.isAssignableFrom(field.getType()));
        if (cacheField != null) {
            cacheField.setAccessible(true);
            cacheField.set(accessor, cache);
        }

        when(cache.getAccessor(any(), any())).thenReturn(cachedChild);

        // 1) the requested child exists -> the cached accessor is wrapped into an Optional
        final Optional<IPropertyAccessor> found = accessor.getChildByName("child");
        assertThat(found.isPresent(), is(true));
        assertThat(found.get(), is(sameInstance(cachedChild)));
        verify(cache).getAccessor(any(), eq(IPropertyAccessor.class));

        // 2) the requested child does not exist -> Optional#empty is returned
        childToReturn.set(null);
        final Optional<IPropertyAccessor> missing = accessor.getChildByName("unknown-child");
        assertThat(missing.isPresent(), is(false));
    }

    private static boolean isCacheProvider(final Method method) {
        return "getCache".equals(method.getName())
                && method.getParameterCount() == 0
                && IAccessorCache.class.isAssignableFrom(method.getReturnType());
    }

    private static Method findMethod(final Class<?> type, final String name, final Class<?>... parameterTypes) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name, parameterTypes);
            } catch (final NoSuchMethodException ignored) {
                // look further up the hierarchy
            }
        }
        return null;
    }

    private static Field findField(final Class<?> type, final Predicate<Field> filter) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (filter.test(field)) {
                    return field;
                }
            }
        }
        return null;
    }
}
