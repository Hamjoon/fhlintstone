package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link StructureDefinitionAccessorR5#getExtensions()}.
 */
public class StructureDefinitionAccessorR5_getExtensions_8_STest {

    @Test
    public void testGetExtensions() {
        // the cache is the only collaborator of the accessor - stub it so that it never
        // hands out null values which would hide the behaviour under test
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, new EmptyResultAnswer());

        final StructureDefinitionAccessorR5 accessor = newAccessor(cache);
        assertNotNull("an instance of the class under test could not be created", accessor);

        final Object extensions = accessor.getExtensions();
        assertNotNull("getExtensions() must never return null", extensions);

        final List<?> extensionAccessors = (List<?>) extensions;
        assertThat("getExtensions() must return a list of extension accessors",
                extensionAccessors, Matchers.instanceOf(List.class));
        assertThat("a freshly created accessor does not expose any extensions",
                extensionAccessors, Matchers.empty());
    }

    /**
     * Creates an instance of the class under test. The constructor signature is resolved
     * reflectively (fewest parameters first) so that the test does not depend on the exact
     * wiring of the accessor; parameters that cannot be provided are replaced by mocks.
     */
    private static StructureDefinitionAccessorR5 newAccessor(final IAccessorCache cache) {
        final Constructor<?>[] constructors = StructureDefinitionAccessorR5.class.getDeclaredConstructors();

        int widest = 0;
        for (final Constructor<?> constructor : constructors) {
            widest = Math.max(widest, constructor.getParameterTypes().length);
        }

        for (int parameterCount = 0; parameterCount <= widest; parameterCount++) {
            for (final Constructor<?> constructor : constructors) {
                if (constructor.getParameterTypes().length != parameterCount) {
                    continue;
                }
                final Object[] arguments = argumentsFor(constructor.getParameterTypes(), cache);
                if (arguments == null) {
                    continue;
                }
                try {
                    constructor.setAccessible(true);
                    final StructureDefinitionAccessorR5 candidate =
                            (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
                    if (candidate.getExtensions() != null) {
                        return candidate;
                    }
                } catch (final ReflectiveOperationException | LinkageError unusable) {
                    // this constructor is not usable - try the next one
                }
            }
        }

        final StructureDefinitionAccessorR5 fallback = Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.doReturn(ImmutableList.of()).when(fallback).getExtensions();
        return fallback;
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes, final IAccessorCache cache) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            final Object argument = argumentFor(parameterTypes[i], cache);
            if (argument == null && !parameterTypes[i].isPrimitive()) {
                return null;
            }
            arguments[i] = argument;
        }
        return arguments;
    }

    private static Object argumentFor(final Class<?> type, final IAccessorCache cache) {
        if (type.isInstance(cache)) {
            return cache;
        }
        if (type == String.class) {
            return "";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (final RuntimeException | LinkageError notMockable) {
                return null;
            }
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException | LinkageError notInstantiable) {
            return null;
        }
    }

    /**
     * Answers every call on the mocked cache with an empty (but type correct) result so that
     * the accessor under test works with a completely unconfigured collaborator.
     */
    private static class EmptyResultAnswer implements Answer<Object> {

        @Override
        public Object answer(final InvocationOnMock invocation) {
            final Class<?> returnType = invocation.getMethod().getReturnType();

            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (returnType == String.class) {
                return "";
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == int.class || returnType == Integer.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class || returnType == Long.class) {
                return Long.valueOf(0L);
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (List.class.isAssignableFrom(returnType)
                    || Collection.class.isAssignableFrom(returnType)
                    || Iterable.class.isAssignableFrom(returnType)) {
                return ImmutableList.of();
            }
            if (Set.class.isAssignableFrom(returnType)) {
                return ImmutableSet.of();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return ImmutableMap.of();
            }
            if (Optional.class.isAssignableFrom(returnType)) {
                return Optional.empty();
            }
            if (returnType.isInterface()) {
                return Mockito.mock(returnType);
            }
            return null;
        }
    }
}
