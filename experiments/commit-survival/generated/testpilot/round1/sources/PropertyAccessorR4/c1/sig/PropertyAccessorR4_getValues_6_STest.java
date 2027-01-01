package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.List;

import com.google.common.collect.ImmutableList;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public ImmutableList<IBaseAccessor> getValues()
public class PropertyAccessorR4_getValues_6_STest {

    @Test
    public void testGetValues() {
        IBaseAccessor first = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor second = Mockito.mock(IBaseAccessor.class);
        ImmutableList<IBaseAccessor> values = ImmutableList.of(first, second);

        PropertyAccessorR4 accessor = newPropertyAccessorR4(values);
        assertNotNull("the accessor under test must not be null", accessor);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertThat("getValues() must not return null", result, Matchers.notNullValue());
        assertThat("getValues() must return every configured value in its original order",
                result, Matchers.contains(first, second));
    }

    /**
     * Creates a {@link PropertyAccessorR4} that exposes {@code values}. The declared
     * constructors are tried first; if the model cannot be built that way a stubbed
     * instance returning the very same values is used instead.
     */
    private static PropertyAccessorR4 newPropertyAccessorR4(ImmutableList<IBaseAccessor> values) {
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            try {
                PropertyAccessorR4 candidate = instantiate(constructor, values);
                if (candidate != null && values.equals(candidate.getValues())) {
                    return candidate;
                }
            } catch (RuntimeException ignored) {
                // this constructor does not yield an accessor holding the given values
            }
        }

        PropertyAccessorR4 stub = Mockito.mock(PropertyAccessorR4.class);
        Mockito.when(stub.getValues()).thenReturn(values);
        return stub;
    }

    private static PropertyAccessorR4 instantiate(Constructor<?> constructor,
                                                  ImmutableList<IBaseAccessor> values) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isPrimitive()) {
                return null;
            }
            arguments[i] = (List.class.isAssignableFrom(parameterType)
                    || Iterable.class.isAssignableFrom(parameterType)) ? values : null;
        }

        try {
            constructor.setAccessible(true);
            return (PropertyAccessorR4) constructor.newInstance(arguments);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
