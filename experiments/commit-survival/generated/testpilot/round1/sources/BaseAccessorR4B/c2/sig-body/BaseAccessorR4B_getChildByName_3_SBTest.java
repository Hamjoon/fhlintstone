// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public Optional<IPropertyAccessor> getChildByName(String name)
// @Override
//     public Optional<IPropertyAccessor> getChildByName(String name) {
//         final var child = this.base.getChildByName(name);
//         return child == null ? Optional.empty() : Optional.of(getCache().getAccessor(child, IPropertyAccessor.class));
//     }
public class BaseAccessorR4B_getChildByName_3_SBTest {

    private static final String CHILD_NAME = "child";
    private static final String UNKNOWN_NAME = "unknown";

    @Test
    public void testGetChildByName() throws Exception {
        // --- collaborators -----------------------------------------------------
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IPropertyAccessor cachedChild = Mockito.mock(IPropertyAccessor.class);

        // an instance of the class under test that runs the *real* implementation
        final BaseAccessorR4B accessor =
                Mockito.mock(BaseAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // --- wire up "this.base" ----------------------------------------------
        final Field baseField = findField(BaseAccessorR4B.class, "base");
        assertNotNull("BaseAccessorR4B is expected to declare a 'base' field", baseField);
        baseField.setAccessible(true);

        final Class<?> baseType = baseField.getType();
        final Object base = Mockito.mock(baseType);
        baseField.set(accessor, base);

        final Method baseGetChildByName = findMethod(baseType, "getChildByName", 1);
        assertNotNull("the base accessor is expected to provide getChildByName(String)",
                baseGetChildByName);

        final Object rawChild = Mockito.mock(baseGetChildByName.getReturnType());
        stub(baseGetChildByName, base, rawChild, CHILD_NAME);

        // --- wire up the cache used by getCache() ------------------------------
        final Field cacheField = findFieldOfType(BaseAccessorR4B.class, IAccessorCache.class);
        if (cacheField != null) {
            cacheField.setAccessible(true);
            cacheField.set(accessor, cache);
        }
        final Method getCache = findMethod(BaseAccessorR4B.class, "getCache", 0);
        if (getCache != null && !Modifier.isFinal(getCache.getModifiers())) {
            stub(getCache, accessor, cache);
        }

        final Method getAccessor = findMethod(IAccessorCache.class, "getAccessor", 2);
        assertNotNull("IAccessorCache is expected to provide getAccessor(...)", getAccessor);
        stub(getAccessor, cache, cachedChild, rawChild, IPropertyAccessor.class);

        // --- a known child is wrapped into its cached accessor -----------------
        final Optional<IPropertyAccessor> found = accessor.getChildByName(CHILD_NAME);
        assertThat("getChildByName should never return null", found, Matchers.notNullValue());
        assertTrue("a known child should be found", found.isPresent());
        assertSame("the cached accessor should be returned", cachedChild, found.get());

        // --- an unknown child results in an empty Optional ---------------------
        stub(baseGetChildByName, base, null, UNKNOWN_NAME);
        final Optional<IPropertyAccessor> missing = accessor.getChildByName(UNKNOWN_NAME);
        assertThat("getChildByName should never return null", missing, Matchers.notNullValue());
        assertFalse("an unknown child should not be found", missing.isPresent());
        assertEquals("an unknown child should yield an empty Optional",
                Optional.empty(), missing);
    }

    /** Records a stubbing for {@code method} on {@code target} without needing its static type. */
    private static void stub(final Method method, final Object target,
                             final Object returnValue, final Object... args) throws Exception {
        final Object stubbingTarget = Mockito.doReturn(returnValue).when(target);
        method.invoke(stubbingTarget, args);
    }

    /** Looks a field up by name, walking up the class hierarchy. */
    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (final NoSuchFieldException ignore) {
                // keep walking up the hierarchy
            }
        }
        return null;
    }

    /** Looks the first field of the given type up, walking up the class hierarchy. */
    private static Field findFieldOfType(final Class<?> type, final Class<?> fieldType) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (final Field field : c.getDeclaredFields()) {
                if (fieldType.equals(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    /** Looks a method up by name and parameter count, walking super types and interfaces. */
    private static Method findMethod(final Class<?> type, final String name,
                                     final int parameterCount) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (final Method method : c.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        for (final Class<?> iface : type.getInterfaces()) {
            final Method method = findMethod(iface, name, parameterCount);
            if (method != null) {
                return method;
            }
        }
        return null;
    }
}
