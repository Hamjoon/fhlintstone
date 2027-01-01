// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.List;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r5.model.ValueSet;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR5_getExclude_2_SBTest {

    /**
     * The wrapped FHIR type is resolved reflectively on purpose: the exact nested type name of the
     * wrapped "compose component" (and of its exclude elements) is not needed here, only the fact
     * that the accessor delegates to {@code composeComponent.getExclude()} and resolves every
     * element through the accessor cache.
     */
    @Test
    public void testGetExclude() throws Exception {
        // given - the (composeComponent, cache) constructor of the accessor under test
        Constructor<?> constructor = null;
        int cacheIndex = -1;
        for (Constructor<?> candidate : ValueSetComposeComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            if (IAccessorCache.class.equals(parameterTypes[0])) {
                constructor = candidate;
                cacheIndex = 0;
                break;
            }
            if (IAccessorCache.class.equals(parameterTypes[1])) {
                constructor = candidate;
                cacheIndex = 1;
                break;
            }
        }
        assertNotNull("the accessor must provide a (composeComponent, cache) constructor", constructor);
        constructor.setAccessible(true);

        Class<?> componentType = constructor.getParameterTypes(1 - cacheIndex);
        Object composeComponent = Mockito.mock(componentType);

        // the two exclude elements held by the wrapped compose component
        Method getExclude = componentType.getMethod("getExclude");
        Class<?> excludeElementType = (Class<?>) ((ParameterizedType) getExclude.getGenericReturnType())
                .getActualTypeArguments()[0];

        Object firstFilter = Mockito.mock(excludeElementType);
        Object secondFilter = Mockito.mock(excludeElementType);

        Mockito.when(getExclude.invoke(composeComponent)).thenReturn(Arrays.asList(firstFilter, secondFilter));

        // the accessors the cache hands out for the single exclude elements
        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        Object[] arguments = new Object[2];
        arguments[cacheIndex] = cache;
        arguments[1 - cacheIndex] = composeComponent;

        ValueSetComposeComponentAccessorR5 accessor =
                (ValueSetComposeComponentAccessorR5) constructor.newInstance(arguments);

        // when
        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        // then - every exclude element is resolved through the cache, in original order
        assertNotNull("getExclude() must never return null", exclude);
        assertEquals(2, exclude.size());
        assertThat(exclude, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }
}
