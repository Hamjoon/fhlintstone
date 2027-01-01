package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

public class ElementDefinitionAccessorR4B_getPattern_8_SBTest {

    @Test
    public void testGetPattern() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Constructor<?> constructor = findConstructor();
        constructor.setAccessible(true);
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Class<?> elementDefinitionType = findElementDefinitionType(parameterTypes);
        assertNotNull("ElementDefinitionAccessorR4B has to be created for an element definition",
                elementDefinitionType);

        Method hasPattern = findMethod(elementDefinitionType, "hasPattern");
        Method modelGetPattern = findMethod(elementDefinitionType, "getPattern");
        Class<?> typeAccessorClass = findTypeAccessorClass();
        Method getAccessor = findGetAccessorMethod();

        // --- case 1: the element definition has no pattern -> Optional.empty()
        Object elementDefinition = Mockito.mock(elementDefinitionType);
        stub(elementDefinition, hasPattern, Boolean.FALSE);

        Object accessor = newAccessor(constructor, parameterTypes, elementDefinition, cache);
        Optional<?> pattern = getPattern(accessor);

        assertNotNull("getPattern() must never return null", pattern);
        assertThat("getPattern() must be empty if the element definition has no pattern",
                pattern.isPresent(), Matchers.is(false));

        // --- case 2: the element definition has a pattern -> accessor of the pattern
        Object elementDefinitionWithPattern = Mockito.mock(elementDefinitionType);
        Object patternValue = Mockito.mock(modelGetPattern.getReturnType());
        stub(elementDefinitionWithPattern, hasPattern, Boolean.TRUE);
        stub(elementDefinitionWithPattern, modelGetPattern, patternValue);

        Object typeAccessor = Mockito.mock(typeAccessorClass);
        Mockito.when(getAccessor.invoke(cache, patternValue, typeAccessorClass)).thenReturn(typeAccessor);

        Object accessorWithPattern =
                newAccessor(constructor, parameterTypes, elementDefinitionWithPattern, cache);
        Optional<?> patternOfAccessor = getPattern(accessorWithPattern);

        assertThat("getPattern() must be present if the element definition has a pattern",
                patternOfAccessor.isPresent(), Matchers.is(true));
        assertSame("getPattern() must return the accessor of the pattern",
                typeAccessor, patternOfAccessor.get());
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> best = null;
        for (Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (Class<?> parameterType : parameterTypes) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    return constructor;
                }
            }
            if (best == null || parameterTypes.length < best.getParameterTypes().length) {
                best = constructor;
            }
        }
        assertNotNull("ElementDefinitionAccessorR4B must provide a constructor", best);
        return best;
    }

    private static Class<?> findElementDefinitionType(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (!IAccessorCache.class.isAssignableFrom(parameterType)) {
                return parameterType;
            }
        }
        return null;
    }

    private static Object newAccessor(Constructor<?> constructor, Class<?>[] parameterTypes,
                                      Object elementDefinition, IAccessorCache cache) throws Exception {
        Object[] arguments = new Object[parameterTypes.length];
        boolean cacheParameter = false;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
                cacheParameter = true;
            } else {
                arguments[i] = elementDefinition;
            }
        }
        Object accessor = constructor.newInstance(arguments);
        if (!cacheParameter) {
            injectCache(accessor, cache);
        }
        return accessor;
    }

    private static void injectCache(Object accessor, IAccessorCache cache) {
        for (Class<?> type = accessor.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())
                        && !Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        field.set(accessor, cache);
                        return;
                    } catch (IllegalAccessException ignored) {
                        // try the next field
                    }
                }
            }
        }
    }

    private static Method findMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException ignored) {
            // fall through and look for a non public method
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == 0) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new AssertionError(type.getName() + "#" + name + "() not found");
    }

    private static void stub(Object mock, Method method, Object value) throws Exception {
        Mockito.doReturn(value).when(mock);
        method.invoke(mock);
    }

    private static Optional<?> getPattern(Object accessor) throws Exception {
        Object result = ElementDefinitionAccessorR4B.class.getMethod("getPattern").invoke(accessor);
        assertTrue("getPattern() must return an Optional", result instanceof Optional);
        return (Optional<?>) result;
    }

    private static Class<?> findTypeAccessorClass() throws Exception {
        Type returnType = ElementDefinitionAccessorR4B.class.getMethod("getPattern").getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type typeArgument = ((ParameterizedType) returnType).getActualTypeArguments()[0];
            if (typeArgument instanceof Class) {
                return (Class<?>) typeArgument;
            }
        }
        throw new AssertionError("Could not determine the type accessor returned by getPattern()");
    }

    private static Method findGetAccessorMethod() {
        for (Method method : IAccessorCache.class.getMethods()) {
            if ("getAccessor".equals(method.getName()) && method.getParameterTypes().length == 2) {
                return method;
            }
        }
        throw new AssertionError("IAccessorCache#getAccessor not found");
    }
}
