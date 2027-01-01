package de.fhlintstone.accessors;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link AccessorCache#getAccessor(Object, Class)}.
 *
 * <p>{@code AccessorCache} is an abstract class, therefore it cannot be instantiated
 * with {@code new AccessorCache()} any more. The test now builds a runnable instance
 * with Mockito: every concrete method (among them {@code getAccessor(...)}) is executed
 * for real, only the abstract hooks that a concrete implementation has to supply are
 * answered with sensible default values. The instance state (e.g. the internal cache
 * map) is initialised afterwards, because Mockito creates instances without invoking
 * the constructor.</p>
 */
public class AccessorCache_getAccessor_2_STest {

    /**
     * Minimal accessor contract used by this test - every accessor of the
     * production code is bound to {@link IAccessor}.
     */
    public interface ModelAccessor extends IAccessor {
    }

    @Test
    public void testGetAccessor() {
        // given
        AccessorCache cache = concreteCache();
        Object modelObject = new Object();

        // when the accessor is requested the first time ...
        ModelAccessor accessor = cache.getAccessor(modelObject, ModelAccessor.class);

        // ... then it must be delivered ...
        assertThat(accessor, Matchers.notNullValue());

        // ... and a second request for the very same model object and accessor
        // type has to be served from the cache, i.e. the very same instance.
        ModelAccessor cachedAccessor = cache.getAccessor(modelObject, ModelAccessor.class);
        assertSame("getAccessor must cache its result per model object and accessor type",
                accessor, cachedAccessor);

        // requesting the accessor again does not create yet another instance
        assertSame(accessor, cache.getAccessor(modelObject, ModelAccessor.class));
    }

    // ------------------------------------------------------------------
    // helpers used to obtain a runnable (non abstract) AccessorCache
    // ------------------------------------------------------------------

    /**
     * Creates a runnable {@link AccessorCache}: concrete methods are called for real,
     * abstract methods deliver usable default values and the instance fields are
     * initialised (Mockito bypasses the constructor).
     */
    private static AccessorCache concreteCache() {
        AccessorCache cache = Mockito.mock(AccessorCache.class, new RealMethodAnswer());
        initialiseState(cache);
        return cache;
    }

    /**
     * Answer that delegates to the real implementation whenever possible.
     */
    private static final class RealMethodAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            Object target = invocation.getMock();

            if (method.getDeclaringClass() == Object.class) {
                return objectMethodResult(method.getName(), target, invocation.getArguments());
            }
            if (!Modifier.isAbstract(method.getModifiers())) {
                return invocation.callRealMethod();
            }
            return abstractMethodResult(method, invocation.getArguments());
        }
    }

    private static Object objectMethodResult(String name, Object target, Object[] arguments) {
        if ("equals".equals(name)) {
            Object other = (arguments.length > 0) ? arguments[0] : null;
            return Boolean.valueOf(target == null ? other == null : target.equals(other));
        }
        if ("hashCode".equals(name)) {
            return Integer.valueOf(System.identityHashCode(target));
        }
        if ("toString".equals(name)) {
            return "AccessorCache";
        }
        return null;
    }

    /**
     * Supplies a value for an abstract hook of the production code. If the hook is
     * responsible for creating an accessor, a mock of the requested accessor type is
     * returned, otherwise an empty value of the requested type.
     */
    private static Object abstractMethodResult(Method method, Object[] arguments) {
        Class<?> returnType = method.getReturnType();

        if (IAccessor.class.isAssignableFrom(returnType)) {
            Class<?> accessorType = requestedAccessorType(arguments);
            return Mockito.mock(accessorType != null ? accessorType : returnType);
        }
        return emptyValueFor(returnType);
    }

    private static Class<?> requestedAccessorType(Object[] arguments) {
        for (Object argument : arguments) {
            if (argument instanceof Class && IAccessor.class.isAssignableFrom((Class<?>) argument)) {
                return (Class<?>) argument;
            }
        }
        return null;
    }

    private static Object emptyValueFor(Class<?> type) {
        if (type.isPrimitive()) {
            if (type == boolean.class) return Boolean.FALSE;
            if (type == char.class) return Character.valueOf('\0');
            if (type == byte.class) return Byte.valueOf((byte) 0);
            if (type == short.class) return Short.valueOf((short) 0);
            if (type == int.class) return Integer.valueOf(0);
            if (type == long.class) return Long.valueOf(0L);
            if (type == float.class) return Float.valueOf(0f);
            if (type == double.class) return Double.valueOf(0d);
            return null;
        }
        if (Map.class.isAssignableFrom(type)) return new ConcurrentHashMap<Object, Object>();
        if (Set.class.isAssignableFrom(type)) return new HashSet<Object>();
        if (List.class.isAssignableFrom(type)) return new ArrayList<Object>();
        if (type.isArray()) return Array.newInstance(type.getComponentType(), 0);
        if (type.isEnum() && type.getEnumConstants().length > 0) return type.getEnumConstants()[0];
        return null;
    }

    /**
     * Mockito creates the instance without running the constructor, therefore all
     * instance fields of {@link AccessorCache} (and its super classes) are filled with
     * empty values so that the real implementation can be executed.
     */
    private static void initialiseState(Object target) {
        Class<?> type = AccessorCache.class;
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, emptyValueFor(field.getType()));
                    }
                } catch (RuntimeException ignored) {
                    // field cannot be initialised - leave it as it is
                } catch (IllegalAccessException ignored) {
                    // field cannot be initialised - leave it as it is
                }
            }
            type = type.getSuperclass();
        }
    }
}
