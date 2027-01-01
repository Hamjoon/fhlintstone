package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

public class ValueSetAccessorR5_getCompose_4_SBTest {

    @Test
    public void testGetCompose() throws Exception {
        // given
        IValueSetComposeComponentAccessor expectedComposeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Mockito.doReturn(expectedComposeAccessor).when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));

        Class<?> valueSetType = findValueSetType();
        Object valueSet = Mockito.mock(valueSetType);
        ValueSetAccessorR5 valueSetAccessor = createValueSetAccessor(valueSet, cache);

        Method hasCompose = findNoArgMethod(valueSetType, "hasCompose");
        Method getCompose = findNoArgMethod(valueSetType, "getCompose");
        assertNotNull("the value set type must provide a getCompose() method", getCompose);

        // when / then : the value set carries no compose element -> Optional.empty()
        stubValue(hasCompose, valueSet, Boolean.FALSE);
        stubValue(getCompose, valueSet, null);

        Optional<IValueSetComposeComponentAccessor> composeResult = valueSetAccessor.getCompose();

        assertNotNull("getCompose() must never return null", composeResult);
        assertFalse("getCompose() must be empty when the value set has no compose element",
                composeResult.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));

        // when / then : the value set carries a compose element -> accessor taken from the cache
        Object compose = Mockito.mock(getCompose.getReturnType());
        stubValue(hasCompose, valueSet, Boolean.TRUE);
        stubValue(getCompose, valueSet, compose);

        composeResult = valueSetAccessor.getCompose();

        assertNotNull("getCompose() must never return null", composeResult);
        assertTrue("getCompose() must be present when the value set has a compose element",
                composeResult.isPresent());
        assertThat("the accessor delivered by the cache must be returned",
                composeResult.get(), Matchers.sameInstance(expectedComposeAccessor));
        Mockito.verify(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    /**
     * Stubs a no-argument method of a mock without requiring its compile time type.
     */
    private static void stubValue(Method method, Object mock, Object value) throws Exception {
        if (method == null) {
            return;
        }
        Mockito.doReturn(value).when(mock);
        method.invoke(mock);
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    /**
     * Determines the type of the value set the accessor is built upon.
     */
    private static Class<?> findValueSetType() {
        Class<?> fallback = null;
        for (Constructor<?> constructor : ValueSetAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                return parameterTypes[0];
            }
            if (fallback == null) {
                fallback = parameterTypes[0];
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("ValueSetAccessorR5 does not expose a usable constructor");
    }

    private static ValueSetAccessorR5 createValueSetAccessor(Object valueSet, IAccessorCache cache)
            throws Exception {
        for (Constructor<?> constructor : ValueSetAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(valueSet)
                    && IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                constructor.setAccessible(true);
                return (ValueSetAccessorR5) constructor.newInstance(valueSet, cache);
            }
        }
        throw new IllegalStateException("ValueSetAccessorR5 does not accept a value set and a cache");
    }
}
