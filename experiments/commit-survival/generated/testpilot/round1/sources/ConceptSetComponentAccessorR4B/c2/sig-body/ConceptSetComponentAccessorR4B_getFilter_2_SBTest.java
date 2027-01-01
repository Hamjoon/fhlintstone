// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<IConceptSetFilterComponentAccessor> getFilter()
public class ConceptSetComponentAccessorR4B_getFilter_2_SBTest {

    @Test
    public void testGetFilter() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // ---------- the model object wrapped by the accessor ----------
        Class<?> componentType = typeOfField(ConceptSetComponentAccessorR4B.class, "component");
        assertNotNull("ConceptSetComponentAccessorR4B has to keep the wrapped component.", componentType);

        Object component = Mockito.mock(componentType);
        Method componentGetFilter = componentType.getMethod("getFilter");
        Class<?> filterComponentType =
                firstClassTypeArgument(componentGetFilter.getGenericReturnType(), componentGetFilter.getReturnType());

        Object filterOne = Mockito.mock(filterComponentType);
        Object filterTwo = Mockito.mock(filterComponentType);

        List<Object> filters = new ArrayList<Object>();
        filters.add(filterOne);
        filters.add(filterTwo);

        Mockito.when(componentGetFilter.invoke(component)).thenReturn(filters);

        // ---------- the accessors handed out by the cache ----------
        Method getFilter = ConceptSetComponentAccessorR4B.class.getMethod("getFilter");
        Class<?> filterAccessorType =
                firstClassTypeArgument(getFilter.getGenericReturnType(), getFilter.getReturnType());

        Object mappedFilterOne = Mockito.mock(filterAccessorType);
        Object mappedFilterTwo = Mockito.mock(filterAccessorType);

        Method getAccessor = findMethod(IAccessorCache.class, "getAccessor", 2);
        assertNotNull("IAccessorCache needs a two argument getAccessor(..) method.", getAccessor);

        getAccessor.invoke(cache, filterOne, filterAccessorType);
        Mockito.when(getAccessor.invoke(cache, filterOne, filterAccessorType)).thenReturn(mappedFilterOne);
        getAccessor.invoke(cache, filterTwo, filterAccessorType);
        Mockito.when(getAccessor.invoke(cache, filterTwo, filterAccessorType)).thenReturn(mappedFilterTwo);

        // ---------- exercise ----------
        ConceptSetComponentAccessorR4B accessor = newAccessor(component, cache);
        assertNotNull(accessor);

        List<?> result = accessor.getFilter();

        assertThat(result, Matchers.notNullValue());
        assertEquals("Every filter component has to be mapped.", 2, result.size());
        assertSame("The first filter component has to be resolved through the cache.",
                mappedFilterOne, result.get(0));
        assertSame("The second filter component has to be resolved through the cache.",
                mappedFilterTwo, result.get(1));
    }

    /** Creates the accessor - either through its constructor or as a partial mock. */
    private static ConceptSetComponentAccessorR4B newAccessor(Object component, IAccessorCache cache)
            throws Exception {
        for (Constructor<?> constructor : ConceptSetComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            constructor.setAccessible(true);
            if (parameterTypes[0].isInstance(component) && IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                return (ConceptSetComponentAccessorR4B) constructor.newInstance(component, cache);
            }
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[0])
                    && parameterTypes[1].isInstance(component)) {
                return (ConceptSetComponentAccessorR4B) constructor.newInstance(cache, component);
            }
        }

        ConceptSetComponentAccessorR4B accessor = Mockito.mock(ConceptSetComponentAccessorR4B.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
        setFieldValue(accessor, "component", component);
        if (!setFieldValueOfType(accessor, IAccessorCache.class, cache)) {
            Method getCache = findMethod(ConceptSetComponentAccessorR4B.class, "getCache", 0);
            if (getCache != null) {
                getCache.setAccessible(true);
                try {
                    Mockito.when(getCache.invoke(accessor)).thenReturn(cache);
                } catch (RuntimeException ignored) {
                    // the cache is provided by the injected field
                }
            }
        }
        return accessor;
    }

    private static Class<?> typeOfField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name).getType();
            } catch (NoSuchFieldException ignored) {
                // look in the super class
            }
        }
        return null;
    }

    private static boolean setFieldValue(Object target, String name, Object value) throws Exception {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return true;
            } catch (NoSuchFieldException ignored) {
                // look in the super class
            }
        }
        return false;
    }

    private static boolean setFieldValueOfType(Object target, Class<?> fieldType, Object value) throws Exception {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && fieldType.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(target, value);
                    return true;
                }
            }
        }
        return false;
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) {
                    return method;
                }
            }
        }
        return null;
    }

    private static Class<?> firstClassTypeArgument(Type type, Class<?> fallback) {
        if (type instanceof ParameterizedType) {
            for (Type argument : ((ParameterizedType) type).getActualTypeArguments()) {
                if (argument instanceof Class) {
                    return (Class<?>) argument;
                }
            }
        }
        return fallback;
    }
}
