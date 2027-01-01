// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR4_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The concrete type of the wrapped structure definition is resolved reflectively,
        // so the test does not depend on the (unknown) name/package of that type.
        Constructor<?> constructor = findRelevantConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();

        Object[] arguments = new Object[parameterTypes.length];
        Object structureDefinition = null;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = cache;
            } else {
                Object mock = mockOrNull(parameterType);
                if (structureDefinition == null && mock != null) {
                    structureDefinition = mock;
                }
                arguments[i] = mock;
            }
        }

        assertNotNull("Could not determine the type of the wrapped structure definition.",
                structureDefinition);

        StructureDefinitionAccessorR4 accessor =
                (StructureDefinitionAccessorR4) constructor.newInstance(arguments);

        // --- case 1: the structure definition carries no snapshot -------------------
        stubSnapshotSupport(structureDefinition, false);

        Optional<IStructureDefinitionSnapshotComponentAccessor> resultWithoutSnapshot =
                accessor.getSnapshot();

        assertNotNull("getSnapshot() must never return null", resultWithoutSnapshot);
        assertFalse("getSnapshot() must be empty without a snapshot",
                resultWithoutSnapshot.isPresent());
        assertThat(resultWithoutSnapshot,
                Matchers.equalTo(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty()));

        // --- case 2: the structure definition carries a snapshot --------------------
        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        stubSnapshotSupport(structureDefinition, true);

        Mockito.when(cache.getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(snapshotAccessor);

        Optional<IStructureDefinitionSnapshotComponentAccessor> resultWithSnapshot =
                accessor.getSnapshot();

        assertNotNull("getSnapshot() must never return null", resultWithSnapshot);
        assertTrue("getSnapshot() must be present when a snapshot exists",
                resultWithSnapshot.isPresent());
        assertThat(resultWithSnapshot.get(), Matchers.sameInstance(snapshotAccessor));

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    /**
     * Stubs every plausible "does a snapshot exist?" query of the wrapped structure
     * definition ({@code hasSnapshot()} and/or {@code getSnapshot()}) consistently.
     */
    private static void stubSnapshotSupport(Object structureDefinition, boolean withSnapshot)
            throws Exception {

        Method hasSnapshot = findPublicNoArgMethod(structureDefinition.getClass(), "hasSnapshot");
        if (hasSnapshot != null) {
            Class<?> returnType = hasSnapshot.getReturnType();
            if (boolean.class.equals(returnType) || Boolean.class.equals(returnType)) {
                Boolean current = (Boolean) hasSnapshot.invoke(structureDefinition);
                Mockito.when((current == null ? Boolean.FALSE : current).booleanValue())
                        .thenReturn(withSnapshot);
            }
        }

        Method getSnapshot = findPublicNoArgMethod(structureDefinition.getClass(), "getSnapshot");
        if (getSnapshot != null && !getSnapshot.getReturnType().isPrimitive()
                && !void.class.equals(getSnapshot.getReturnType())) {
            if (withSnapshot) {
                Object snapshotComponent;
                try {
                    snapshotComponent = Mockito.mock(getSnapshot.getReturnType());
                } catch (Throwable t) {
                    return; // cannot create a stand-in snapshot component
                }
                Mockito.when(getSnapshot.invoke(structureDefinition)).thenReturn(snapshotComponent);
            } else {
                Mockito.when(getSnapshot.invoke(structureDefinition)).thenReturn(null);
            }
        }
    }

    private static Constructor<?> findRelevantConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> constructor : StructureDefinitionAccessorR4.class.getDeclaredConstructors()) {
            int cacheParameters = 0;
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    cacheParameters++;
                }
            }
            if (cacheParameters == 1) {
                makeAccessible(constructor);
                return constructor;
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException(
                    "StructureDefinitionAccessorR4 does not provide a usable constructor.");
        }
        makeAccessible(fallback);
        return fallback;
    }

    private static void makeAccessible(Constructor<?> constructor) {
        try {
            constructor.setAccessible(true);
        } catch (RuntimeException ignored) {
            // keep going, the constructor is usually public anyway
        }
    }

    private static Method findPublicNoArgMethod(Class<?> type, String name) {
        try {
            Method method = type.getMethod(name);
            try {
                method.setAccessible(true);
            } catch (RuntimeException ignored) {
                // not essential
            }
            return method;
        } catch (NoSuchMethodException e) {
            return null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Object mockOrNull(Class<?> type) {
        if (type.isPrimitive() || type == String.class || type.isEnum()
                || Modifier.isFinal(type.getModifiers())) {
            return defaultValue(type);
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return defaultValue(type);
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return (byte) 0;
        }
        if (short.class.equals(type)) {
            return (short) 0;
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        return null;
    }
}
