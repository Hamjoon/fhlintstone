package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
// @Override
//     public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
//         return this.component.getValueSet().stream()
//                 .map(filter -> getCache().getAccessor(filter, ICanonicalTypeAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR4_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() throws Exception {
        // the cache is the only source of the accessors that getValueSet() collects
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ICanonicalTypeAccessor cachedValueSet = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(cachedValueSet);

        // the wrapped component contributes exactly one raw value set element
        Class<?> componentType = componentType();
        Object component = Mockito.mock(componentType);

        Method getValueSet = componentType.getMethod("getValueSet");

        // IMPORTANT: the element has to be a real CanonicalType. The accessor's lambda
        // declares its parameter as CanonicalType, therefore the JVM casts every element
        // of the component's value set - a plain Object leads to a ClassCastException.
        List<CanonicalType> valueSet = new ArrayList<>();
        valueSet.add(new CanonicalType());

        // stub the component's value set: doReturn(...).when(mock) arms the stubbing and
        // the following (reflective) invocation closes it.
        Mockito.doReturn(valueSet).when(component);
        getValueSet.invoke(component);
        assertSame("the component's value set could not be stubbed",
                valueSet, getValueSet.invoke(component));

        ConceptSetComponentAccessorR4 accessor = newAccessor(component, cache);
        assertNotNull("the accessor under test was not created", accessor);
        injectComponent(accessor, component);

        // every element of the component's value set has to be handed to the cache
        // and the resulting accessors have to be collected in order
        assertThat(accessor.getValueSet(), Matchers.contains(cachedValueSet));
    }

    /**
     * Resolves the type of the wrapped component (the {@code component} field of the accessor).
     */
    private static Class<?> componentType() {
        for (Class<?> type = ConceptSetComponentAccessorR4.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if ("component".equals(field.getName()) && !field.getType().isPrimitive()) {
                    try {
                        field.getType().getMethod("getValueSet");
                        return field.getType();
                    } catch (NoSuchMethodException ignored) {
                        // not the component, keep looking
                    }
                }
            }
        }
        throw new AssertionError("ConceptSetComponentAccessorR4 exposes no 'component' field");
    }

    /**
     * Builds the accessor through the constructor that receives the accessor cache.
     */
    private static ConceptSetComponentAccessorR4 newAccessor(Object component, IAccessorCache cache)
            throws Exception {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : ConceptSetComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            boolean takesCache = false;
            boolean compatible = true;
            for (Class<?> parameterType : parameterTypes) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    takesCache = true;
                } else if (!parameterType.isInstance(component)) {
                    compatible = false;
                }
            }
            if (!takesCache) {
                continue;
            }
            if (candidate == null) {
                candidate = constructor;
            }
            if (compatible) {
                return instantiate(constructor, component, cache);
            }
        }
        if (candidate != null) {
            return instantiate(candidate, component, cache);
        }
        throw new AssertionError("ConceptSetComponentAccessorR4 exposes no (component, cache) constructor");
    }

    private static ConceptSetComponentAccessorR4 instantiate(Constructor<?> constructor,
                                                             Object component,
                                                             IAccessorCache cache) throws Exception {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = IAccessorCache.class.isAssignableFrom(parameterTypes[i]) ? cache : component;
        }
        constructor.setAccessible(true);
        return (ConceptSetComponentAccessorR4) constructor.newInstance(arguments);
    }

    /**
     * Makes sure the accessor really wraps the mocked component, no matter which
     * constructor signature the class provides.
     */
    private static void injectComponent(ConceptSetComponentAccessorR4 accessor, Object component) {
        for (Class<?> type = ConceptSetComponentAccessorR4.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("component");
                field.setAccessible(true);
                if (field.get(accessor) == null) {
                    field.set(accessor, component);
                }
                return;
            } catch (NoSuchFieldException ignored) {
                // keep looking in the super classes
            } catch (ReflectiveOperationException ignored) {
                // field is not writable - the constructor has to provide it
                return;
            }
        }
    }
}
