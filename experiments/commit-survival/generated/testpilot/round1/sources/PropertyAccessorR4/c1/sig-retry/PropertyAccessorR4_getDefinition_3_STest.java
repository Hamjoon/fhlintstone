package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getDefinition()
public class PropertyAccessorR4_getDefinition_3_STest {

    /**
     * A default answer that never returns {@code null} for "simple" types, so that the
     * accessor under test cannot run into a NullPointerException while building its
     * definition. This keeps the test independent of the concrete collaborator API.
     */
    private static final Answer<Object> SMART_DEFAULTS = new Answer<Object>() {

        @Override
        public Object answer(InvocationOnMock invocation) {
            String name = invocation.getMethod().getName();
            Object mock = invocation.getMock();
            if ("toString".equals(name)) {
                return "mock";
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(mock));
            }
            if ("equals".equals(name)) {
                Object[] args = invocation.getArguments();
                return Boolean.valueOf(args.length > 0 && args[0] == mock);
            }
            return defaultValueFor(invocation.getMethod().getReturnType());
        }
    };

    @Test
    public void testGetDefinition() throws Exception {
        // Build the accessor with mocked collaborators so that no external state is required.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, SMART_DEFAULTS);
        PropertyAccessorR4 accessor = newAccessor(cache);

        // Exercise the method under test.
        String definition = accessor.getDefinition();

        // The definition must always be available (never null) ...
        assertThat(definition, Matchers.notNullValue());

        // ... and it must be stable/idempotent for repeated invocations.
        String definitionAgain = accessor.getDefinition();
        assertThat(definitionAgain, Matchers.is(definition));

        // Sanity check on the declared contract: the accessor stays usable afterwards.
        assertNotNull(accessor);
        assertEquals(definition, accessor.getDefinition());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static PropertyAccessorR4 newAccessor(IAccessorCache cache) throws Exception {
        Constructor<?> target = findConstructor(cache);
        assertNotNull("PropertyAccessorR4 must expose a constructor accepting an IAccessorCache", target);
        target.setAccessible(true);

        Class<?>[] paramTypes = target.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        args[0] = cache;
        for (int i = 1; i < paramTypes.length; i++) {
            args[i] = createInstance(paramTypes[i]);
        }
        return (PropertyAccessorR4) target.newInstance(args);
    }

    private static Constructor<?> findConstructor(IAccessorCache cache) {
        Constructor<?>[] constructors = PropertyAccessorR4.class.getDeclaredConstructors();

        // first: the documented (IAccessorCache, Property) signature
        for (Constructor<?> c : constructors) {
            Class<?>[] pts = c.getParameterTypes();
            if (pts.length == 2 && IAccessorCache.class.isAssignableFrom(pts[0])) {
                return c;
            }
        }
        // fallback: any constructor whose first parameter accepts the cache
        for (Constructor<?> c : constructors) {
            Class<?>[] pts = c.getParameterTypes();
            if (pts.length >= 1 && IAccessorCache.class.isAssignableFrom(pts[0])) {
                return c;
            }
        }
        return null;
    }

    private static Object createInstance(Class<?> type) {
        // 1) a mock with "smart" defaults is the most robust option
        try {
            return Mockito.mock(type, SMART_DEFAULTS);
        } catch (Throwable ignored) {
            // not mockable (e.g. final class without the inline mock maker) - try below
        }
        // 2) a real no-args instance
        try {
            Constructor<?> c = type.getDeclaredConstructor();
            c.setAccessible(true);
            return c.newInstance();
        } catch (Throwable ignored) {
            // continue
        }
        // 3) any constructor that can be filled with default values
        for (Constructor<?> c : type.getDeclaredConstructors()) {
            Class<?>[] pts = c.getParameterTypes();
            Object[] args = new Object[pts.length];
            boolean usable = true;
            for (int i = 0; i < pts.length; i++) {
                args[i] = defaultValueFor(pts[i]);
                if (args[i] == null) {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                c.setAccessible(true);
                return c.newInstance(args);
            } catch (Throwable ignored) {
                // continue
            }
        }
        return null;
    }

    private static Object defaultValueFor(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type == String.class) {
            return "mock";
        }
        if (type == Boolean.class || type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == Byte.class || type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == Character.class || type == char.class) {
            return Character.valueOf('x');
        }
        if (type == Short.class || type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == Integer.class || type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == Long.class || type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == Float.class || type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == Double.class || type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == Void.class || type == void.class) {
            return null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == List.class || type == Collection.class || type == Iterable.class) {
            return new ArrayList<Object>();
        }
        if (type == Set.class) {
            return new HashSet<Object>();
        }
        if (type == Map.class) {
            return new HashMap<Object, Object>();
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type, SMART_DEFAULTS);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
