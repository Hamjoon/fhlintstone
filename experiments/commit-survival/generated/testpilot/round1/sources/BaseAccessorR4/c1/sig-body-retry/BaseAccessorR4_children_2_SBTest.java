package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

public class BaseAccessorR4_children_2_SBTest {

    /**
     * The type of the accessor that is wrapped/delegated to by {@code BaseAccessorR4},
     * i.e. the constructor parameter that provides the delegated {@code children()}.
     */
    private static Class<?> baseType() {
        for (Constructor<?> constructor : BaseAccessorR4.class.getDeclaredConstructors()) {
            for (Class<?> parameter : constructor.getParameterTypes()) {
                if (!IAccessorCache.class.isAssignableFrom(parameter)
                        && childrenMethod(parameter) != null) {
                    return parameter;
                }
            }
        }
        throw new IllegalStateException("BaseAccessorR4 does not wrap a base accessor exposing children()");
    }

    /** Looks up the (possibly inherited) no-arg {@code children()} method of the given type. */
    private static Method childrenMethod(Class<?> type) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getMethod("children");
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException | RuntimeException ignored) {
                // keep looking in the next super type
            }
        }
        return null;
    }

    /** Creates the tested accessor with the given cache and the mocked base accessor. */
    private static BaseAccessorR4 newAccessor(IAccessorCache cache, Object base) throws Exception {
        for (Constructor<?> constructor : BaseAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            Object[] arguments = new Object[parameters.length];
            boolean hasCache = false;
            boolean hasBase = false;
            boolean usable = true;
            for (int i = 0; i < parameters.length; i++) {
                if (IAccessorCache.class.isAssignableFrom(parameters[i])) {
                    arguments[i] = cache;
                    hasCache = true;
                } else if (parameters[i].isInstance(base)) {
                    arguments[i] = base;
                    hasBase = true;
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable && hasCache && hasBase) {
                constructor.setAccessible(true);
                return (BaseAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("could not instantiate BaseAccessorR4");
    }

    @Test
    public void testChildren() throws Exception {
        // --- mocks -----------------------------------------------------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Class<?> baseClass = baseType();
        Method children = childrenMethod(baseClass);
        Object base = Mockito.mock(baseClass);

        Accessor firstBaseChild = Mockito.mock(Accessor.class);
        Accessor secondBaseChild = Mockito.mock(Accessor.class);

        IPropertyAccessor firstChild = Mockito.mock(IPropertyAccessor.class);
        IPropertyAccessor secondChild = Mockito.mock(IPropertyAccessor.class);

        // the wrapped/base accessor reports two children
        Mockito.doReturn(Arrays.asList(firstBaseChild, secondBaseChild)).when(base);
        children.invoke(base);

        // the cache resolves every base child to an IPropertyAccessor
        Mockito.when(cache.getAccessor(firstBaseChild, IPropertyAccessor.class)).thenReturn(firstChild);
        Mockito.when(cache.getAccessor(secondBaseChild, IPropertyAccessor.class)).thenReturn(secondChild);

        BaseAccessorR4 accessor = newAccessor(cache, base);

        // --- exercise --------------------------------------------------------------
        assertThat(accessor.children(), Matchers.contains(firstChild, secondChild));

        // --- behaviour -------------------------------------------------------------
        // the children of the base accessor are asked for exactly once ...
        children.invoke(Mockito.verify(base));
        // ... and every one of them is resolved through the cache, in order.
        Mockito.verify(cache).getAccessor(firstBaseChild, IPropertyAccessor.class);
        Mockito.verify(cache).getAccessor(secondBaseChild, IPropertyAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // a base accessor without children results in an empty list of children
        Mockito.doReturn(Collections.emptyList()).when(base);
        children.invoke(base);
        assertThat(accessor.children(), Matchers.<IPropertyAccessor>empty());
    }
}
