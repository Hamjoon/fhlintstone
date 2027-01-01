// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests {@link ConceptSetComponentAccessorR4#getFilter()}.
 *
 * <p>The concrete model class that is wrapped by the accessor is resolved reflectively from the
 * accessor itself, so this test does not depend on the (currently unavailable) concrete model
 * class name.</p>
 */
public class ConceptSetComponentAccessorR4_getFilter_2_SBTest {

    private static final String GET_FILTER = "getFilter";
    private static final String GET_ACCESSOR = "getAccessor";

    @Test
    public void testGetFilter() throws Exception {
        // the wrapped component type is derived from the accessor under test
        Class<?> componentClass = resolveComponentClass();
        Class<?> filterComponentClass = resolveFilterComponentClass(componentClass);
        assertNotNull("the wrapped component must provide a getFilter() method", filterComponentClass);

        final Object firstFilter = Mockito.mock(filterComponentClass);
        final Object secondFilter = Mockito.mock(filterComponentClass);
        final List<Object> filterComponents = Arrays.asList(firstFilter, secondFilter);

        final AtomicInteger getFilterCalls = new AtomicInteger();

        // given a wrapped component that provides two filter components
        Object component = Mockito.mock(componentClass, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if (GET_FILTER.equals(invocation.getMethod().getName())) {
                    getFilterCalls.incrementAndGet();
                    return filterComponents;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        // given the accessors the cache hands out for those filter components
        final IConceptSetFilterComponentAccessor firstAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor secondAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);

        final List<Object> requestedComponents = new ArrayList<Object>();

        IAccessorCache cache = Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if (GET_ACCESSOR.equals(invocation.getMethod().getName())
                        && invocation.getArguments().length > 0) {
                    Object requested = invocation.getArguments()[0];
                    requestedComponents.add(requested);
                    if (requested == firstFilter) {
                        return firstAccessor;
                    }
                    if (requested == secondFilter) {
                        return secondAccessor;
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        ConceptSetComponentAccessorR4 accessor = createAccessor(component, cache);

        // when
        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        // then every filter component is mapped to its accessor, in the original order
        assertNotNull("getFilter() must not return null", result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertSame("the first filter must be mapped to its own accessor", firstAccessor, result.get(0));
        assertSame("the second filter must be mapped to its own accessor", secondAccessor, result.get(1));

        assertEquals("getFilter() must be delegated to the wrapped component exactly once",
                1, getFilterCalls.get());
        assertTrue("the first filter component must be looked up in the cache",
                containsIdentity(requestedComponents, firstFilter));
        assertTrue("the second filter component must be looked up in the cache",
                containsIdentity(requestedComponents, secondFilter));
    }

    /**
     * Resolves the type of the component that is wrapped by the accessor by looking at the
     * constructor parameters of the accessor (and its super classes).
     */
    private static Class<?> resolveComponentClass() {
        for (Class<?> type = ConceptSetComponentAccessorR4.class;
                type != null && type != Object.class; type = type.getSuperclass()) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                for (Class<?> parameter : constructor.getParameterTypes()) {
                    if (isWrappedComponent(parameter)) {
                        return parameter;
                    }
                }
            }
        }
        throw new IllegalStateException("Could not determine the wrapped component type of "
                + ConceptSetComponentAccessorR4.class.getName());
    }

    private static boolean isWrappedComponent(Class<?> type) {
        return !type.isPrimitive()
                && !type.isArray()
                && !IAccessorCache.class.isAssignableFrom(type)
                && !CharSequence.class.isAssignableFrom(type)
                && !Number.class.isAssignableFrom(type)
                && !Boolean.class.isAssignableFrom(type)
                && !Collection.class.isAssignableFrom(type)
                && !Map.class.isAssignableFrom(type)
                && !type.isEnum();
    }

    /**
     * Resolves the element type of {@code getFilter()} of the given component class.
     */
    private static Class<?> resolveFilterComponentClass(Class<?> componentClass) {
        for (Method method : componentClass.getMethods()) {
            if (!GET_FILTER.equals(method.getName()) || method.getParameterTypes().length != 0) {
                continue;
            }
            Type genericReturnType = method.getGenericReturnType();
            if (genericReturnType instanceof ParameterizedType) {
                Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
                if (typeArguments.length > 0) {
                    Class<?> elementType = erase(typeArguments[0]);
                    if (elementType != null && !Collection.class.isAssignableFrom(elementType)) {
                        return elementType;
                    }
                }
            }
            Class<?> rawReturnType = method.getReturnType();
            if (!Collection.class.isAssignableFrom(rawReturnType)) {
                return rawReturnType;
            }
        }
        // fallback: use the parameter of a corresponding add-method (e.g. addFilter(...))
        for (Method method : componentClass.getMethods()) {
            if (method.getParameterTypes().length == 1
                    && method.getName().startsWith("add")
                    && method.getName().toLowerCase().endsWith("filter")) {
                return method.getParameterTypes()[0];
            }
        }
        return null;
    }

    private static Class<?> erase(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return (Class<?>) ((ParameterizedType) type).getRawType();
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            return bounds.length > 0 ? erase(bounds[0]) : null;
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? erase(upperBounds[0]) : null;
        }
        if (type instanceof GenericArrayType) {
            return null;
        }
        return null;
    }

    /**
     * Creates the accessor with the given component and cache, no matter which constructor the
     * accessor (or one of its super classes) declares.
     */
    private static ConceptSetComponentAccessorR4 createAccessor(Object component, IAccessorCache cache)
            throws Exception {
        for (Class<?> type = ConceptSetComponentAccessorR4.class;
                type != null && type != Object.class; type = type.getSuperclass()) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                Object[] arguments = argumentsFor(constructor.getParameterTypes(), component, cache);
                if (arguments == null || !usesCache(arguments, cache)) {
                    continue;
                }
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("Could not instantiate " + ConceptSetComponentAccessorR4.class.getName());
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes, Object component, IAccessorCache cache) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else if (parameterTypes[i].isInstance(component)) {
                arguments[i] = component;
            } else {
                return null;
            }
        }
        return arguments;
    }

    private static boolean usesCache(Object[] arguments, IAccessorCache cache) {
        for (Object argument : arguments) {
            if (argument == cache) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsIdentity(List<?> list, Object element) {
        for (Object candidate : list) {
            if (candidate == element) {
                return true;
            }
        }
        return false;
    }
}
