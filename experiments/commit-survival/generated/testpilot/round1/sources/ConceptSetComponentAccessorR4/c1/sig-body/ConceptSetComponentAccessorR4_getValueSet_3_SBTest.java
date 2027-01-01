package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        List<Object> valueSet = new ArrayList<>();
        valueSet.add(new Object());
        Mockito.when(getValueSet.invoke(component)).thenReturn(valueSet);

        ConceptSetComponentAccessorR4 accessor = newAccessor(component, cache);
        assertNotNull("the accessor under test was not created", accessor);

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
        for (Constructor<?> constructor : ConceptSetComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            boolean takesCache = false;
            for (Class<?> parameterType : parameterTypes) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    takesCache = true;
                    break;
                }
            }
            if (!takesCache) {
                continue;
            }
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = IAccessorCache.class.isAssignableFrom(parameterTypes[i]) ? cache : component;
            }
            constructor.setAccessible(true);
            return (ConceptSetComponentAccessorR4) constructor.newInstance(arguments);
        }
        throw new AssertionError("ConceptSetComponentAccessorR4 exposes no (component, cache) constructor");
    }
}
