// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Optional;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4B_getSnapshot_6_STest {

    @Test
    public void testGetSnapshot() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StructureDefinitionAccessorR4B accessor = newAccessor(cache);

        final Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        // getSnapshot() is part of the accessor contract and must never yield null,
        // no matter whether a snapshot component is available or not.
        assertThat("getSnapshot() must always return an Optional", snapshot, Matchers.notNullValue());

        if (snapshot.isPresent()) {
            assertThat("a present snapshot must carry an accessor instance",
                    snapshot.get(), Matchers.notNullValue());
        }
    }

    /**
     * Builds the accessor under test, feeding the mocked cache into its constructor and
     * supplying harmless stand-ins for any further collaborators it may require.
     */
    private static StructureDefinitionAccessorR4B newAccessor(final IAccessorCache cache) {
        final Constructor<?>[] constructors = StructureDefinitionAccessorR4B.class.getDeclaredConstructors();

        for (final boolean cacheDriven : new boolean[] { true, false }) {
            for (final Constructor<?> constructor : constructors) {
                if (cacheDriven && !usesCache(constructor)) {
                    continue;
                }
                final Object[] arguments = argumentsFor(constructor, cache);
                if (arguments == null) {
                    continue;
                }
                try {
                    constructor.setAccessible(true);
                    return (StructureDefinitionAccessorR4B) constructor.newInstance(arguments);
                } catch (ReflectiveOperationException | LinkageError ignored) {
                    // fall through and try the next candidate constructor
                }
            }
        }
        throw new AssertionError("Unable to instantiate " + StructureDefinitionAccessorR4B.class.getName());
    }

    private static boolean usesCache(final Constructor<?> constructor) {
        return Arrays.stream(constructor.getParameterTypes()).anyMatch(IAccessorCache.class::equals);
    }

    private static Object[] argumentsFor(final Constructor<?> constructor, final IAccessorCache cache) {
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> parameterType = parameterTypes[i];

            if (IAccessorCache.class.equals(parameterType)) {
                arguments[i] = cache;
            } else if (parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else if (String.class.equals(parameterType)) {
                arguments[i] = "";
            } else if (parameterType.isPrimitive()) {
                return null;
            } else {
                final Constructor<?> defaultConstructor = noArgConstructorOf(parameterType);
                if (defaultConstructor == null) {
                    return null;
                }
                try {
                    defaultConstructor.setAccessible(true);
                    arguments[i] = defaultConstructor.newInstance();
                } catch (ReflectiveOperationException e) {
                    return null;
                }
            }
        }
        return arguments;
    }

    private static Constructor<?> noArgConstructorOf(final Class<?> type) {
        try {
            return type.getDeclaredConstructor();
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}
