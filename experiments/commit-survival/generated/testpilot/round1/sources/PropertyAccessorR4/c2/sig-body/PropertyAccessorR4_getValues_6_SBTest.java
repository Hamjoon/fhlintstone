// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertNotNull;

public class PropertyAccessorR4_getValues_6_SBTest {

    @Test
    public void testGetValues() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IBaseAccessor firstValue = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor secondValue = Mockito.mock(IBaseAccessor.class);

        // The cache serves the accessors of the two model values, one after the other.
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IBaseAccessor.class)))
                .thenReturn(firstValue, secondValue);

        // The model object wrapped by the accessor reports exactly two values.
        Answer<Object> modelAnswer = invocation ->
                "getValues".equals(invocation.getMethod().getName())
                        ? sampleValues(invocation.getMethod().getReturnType())
                        : Mockito.RETURNS_DEFAULTS.answer(invocation);

        Constructor<?> constructor = accessorConstructor();
        assertNotNull("PropertyAccessorR4 has no constructor usable for this test", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Class<?> modelType = null;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else {
                modelType = parameterTypes[i];
                arguments[i] = Mockito.mock(parameterTypes[i], modelAnswer);
            }
        }
        assertNotNull("PropertyAccessorR4 does not wrap a model object", modelType);

        PropertyAccessorR4 accessor = (PropertyAccessorR4) constructor.newInstance(arguments);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat("every model value is mapped onto an accessor", values, contains(firstValue, secondValue));
    }

    /**
     * @return the constructor of {@link PropertyAccessorR4} which receives the accessor cache.
     */
    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : PropertyAccessorR4.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    return candidate;
                }
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    /**
     * @return two sample values fitting the given return type of the model's {@code getValues()}.
     */
    private static Object sampleValues(Class<?> returnType) {
        if (returnType.isArray()) {
            Object array = Array.newInstance(returnType.getComponentType(), 2);
            Array.set(array, 0, "first");
            Array.set(array, 1, "second");
            return array;
        }
        if (ImmutableList.class.isAssignableFrom(returnType)) {
            return ImmutableList.of("first", "second");
        }
        if (Set.class.isAssignableFrom(returnType)) {
            return new LinkedHashSet<Object>(Arrays.asList("first", "second"));
        }
        return new ArrayList<Object>(Arrays.asList("first", "second"));
    }
}
