// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConceptSetComponentAccessorR5_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() throws Exception {
        // A cache that hands out a mock for whichever accessor type it is asked for.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                for (Object argument : invocation.getArguments()) {
                    if (argument instanceof Class) {
                        return Mockito.mock((Class<?>) argument);
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        // The accessor wraps a component and resolves its members through a cache.
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ConceptSetComponentAccessorR5.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() > constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull("ConceptSetComponentAccessorR5 declares no constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        int componentIndex = -1;
        int preferredIndex = -1;
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = cache;
            } else if (!parameterType.isPrimitive()) {
                arguments[i] = Mockito.mock(parameterType);
                if (componentIndex < 0) {
                    componentIndex = i;
                }
                if (findGetValueSet(parameterType) != null) {
                    preferredIndex = i;
                }
            }
        }
        if (preferredIndex >= 0) {
            componentIndex = preferredIndex;
        }
        assertTrue("Could not determine the wrapped component", componentIndex >= 0);

        // The wrapped component reports two members of its value set.
        List<Object> valueSet = new ArrayList<Object>(Arrays.asList(new Object(), new Object()));
        Method getValueSet = findGetValueSet(parameterTypes[componentIndex]);
        assertNotNull("The wrapped component does not provide getValueSet()", getValueSet);
        Mockito.when(getValueSet.invoke(arguments[componentIndex])).thenReturn(valueSet);

        ConceptSetComponentAccessorR5 accessor =
                (ConceptSetComponentAccessorR5) constructor.newInstance(arguments);

        // getValueSet() exposes one cached accessor per member of the component's value set.
        Object valueSets = accessor.getValueSet();
        assertNotNull("getValueSet() must not return null", valueSets);
        assertTrue("getValueSet() must return a list", valueSets instanceof List);

        List<?> result = (List<?>) valueSets;
        assertEquals(2, result.size());
        for (Object element : result) {
            assertNotNull("Every value set member must be mapped", element);
            assertTrue("Expected a cached accessor", Mockito.mockingDetails(element).isMock());
        }
    }

    private static Method findGetValueSet(Class<?> type) {
        try {
            return type.getMethod("getValueSet");
        } catch (NoSuchMethodException e) {
            try {
                Method method = type.getDeclaredMethod("getValueSet");
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                return null;
            }
        }
    }
}
