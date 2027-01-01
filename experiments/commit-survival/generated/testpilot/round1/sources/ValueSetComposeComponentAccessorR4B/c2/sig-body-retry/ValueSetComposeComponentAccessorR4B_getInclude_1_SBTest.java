// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Verifies that {@link ValueSetComposeComponentAccessorR4B#getInclude()} replaces every raw
 * "include" element of the wrapped compose component by the matching
 * {@link IConceptSetComponentAccessor} taken from the accessor cache.
 */
public class ValueSetComposeComponentAccessorR4B_getInclude_1_SBTest {

    @Test
    public void testGetInclude() throws Exception {
        // the accessor cache is the only collaborator getInclude() talks to
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // ------------------------------------------------------------------
        // 1) build the accessor under test out of a cache and a compose component
        // ------------------------------------------------------------------
        Constructor<?> constructor = null;
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : ValueSetComposeComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            boolean takesCache = false;
            boolean takesComponent = false;
            for (Class<?> parameterType : parameterTypes) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    takesCache = true;
                } else if (!parameterType.isPrimitive() && parameterType != Class.class) {
                    takesComponent = true;
                }
            }
            if (takesCache && takesComponent) {
                constructor = candidate;
                break;
            }
            if (fallback == null && !candidate.isSynthetic()) {
                fallback = candidate;
            }
        }
        if (constructor == null) {
            constructor = fallback;
        }
        assertNotNull("ValueSetComposeComponentAccessorR4B offers a usable constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Object composeComponent = null;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else if (parameterTypes[i].isPrimitive()) {
                arguments[i] = defaultValue(parameterTypes[i]);
            } else {
                arguments[i] = Mockito.mock(parameterTypes[i]);
                if (composeComponent == null) {
                    composeComponent = arguments[i];
                }
            }
        }
        Object accessor = constructor.newInstance(arguments);
        assertNotNull("the accessor under test", accessor);

        // make sure the accessor works with the cache we control
        injectCache(accessor, cache);

        // ------------------------------------------------------------------
        // 2) the wrapped compose component contributes exactly one raw include
        // ------------------------------------------------------------------
        assertNotNull("the wrapped compose component", composeComponent);
        Method componentGetInclude = null;
        for (Class<?> type = composeComponent.getClass();
             type != null && type != Object.class && componentGetInclude == null;
             type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if ("getInclude".equals(method.getName()) && method.getParameterCount() == 0) {
                    componentGetInclude = method;
                    break;
                }
            }
        }
        assertNotNull("the compose component provides getInclude()", componentGetInclude);
        componentGetInclude.setAccessible(true);

        Class<?> includeElementType = Object.class;
        Type declaredReturnType = componentGetInclude.getGenericReturnType();
        if (declaredReturnType instanceof ParameterizedType) {
            Type typeArgument = ((ParameterizedType) declaredReturnType).getActualTypeArguments()[0];
            if (typeArgument instanceof Class) {
                includeElementType = (Class<?>) typeArgument;
            }
        }
        Object rawInclude = Mockito.mock(includeElementType);
        Mockito.when(componentGetInclude.invoke(composeComponent))
                .thenReturn(Collections.singletonList(rawInclude));

        // ------------------------------------------------------------------
        // 3) the cache resolves that raw include to an accessor
        // ------------------------------------------------------------------
        Method getAccessor = null;
        for (Method method : IAccessorCache.class.getMethods()) {
            if ("getAccessor".equals(method.getName())
                    && method.getParameterCount() == 2
                    && Class.class.isAssignableFrom(method.getParameterTypes()[1])) {
                getAccessor = method;
                break;
            }
        }
        assertNotNull("IAccessorCache#getAccessor(element, type)", getAccessor);

        IConceptSetComponentAccessor mappedInclude = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(getAccessor.invoke(cache, rawInclude, IConceptSetComponentAccessor.class))
                .thenReturn(mappedInclude);

        // ------------------------------------------------------------------
        // 4) exercise the method under test
        // ------------------------------------------------------------------
        Method getInclude = ValueSetComposeComponentAccessorR4B.class.getMethod("getInclude");
        Object result = getInclude.invoke(accessor);

        assertThat("getInclude() returns a result", result, is(org.hamcrest.Matchers.notNullValue()));
        List<?> includes = (List<?>) result;
        assertThat("every include of the compose component is returned", includes.size(), is(1));
        assertSame("the raw include is replaced by its cached accessor", mappedInclude, includes.get(0));
    }

    /**
     * Reads/writes the cache field only after the field has been opened up, so that private
     * (and private final) fields inherited from super classes such as
     * {@code de.fhlintstone.accessors.Accessor} can be inspected without triggering an
     * {@link IllegalAccessException}.
     */
    private static void injectCache(Object accessor, IAccessorCache cache) {
        for (Class<?> type = accessor.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!IAccessorCache.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                } catch (RuntimeException ex) {
                    continue;
                }
                Object current;
                try {
                    current = field.get(accessor);
                } catch (IllegalAccessException | IllegalArgumentException ex) {
                    continue;
                }
                if (current != null) {
                    continue;
                }
                try {
                    field.set(accessor, cache);
                } catch (IllegalAccessException | IllegalArgumentException ex) {
                    if (!stripFinal(field)) {
                        continue;
                    }
                    try {
                        field.set(accessor, cache);
                    } catch (IllegalAccessException | IllegalArgumentException ignored) {
                        // last resort failed - keep going with the remaining fields
                    }
                }
            }
        }
    }

    private static boolean stripFinal(Field field) {
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            return true;
        } catch (NoSuchFieldException | IllegalAccessException | RuntimeException e) {
            return false;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        return null;
    }
}
