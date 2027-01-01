// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5
public class PrimitiveTypeAccessorR5_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws Exception {
        // given - a primitive type accessor holding a string type
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // the concrete string type is only reachable through the accessor's constructor,
        // therefore it is resolved (and mocked) via its declared parameter type
        final Constructor<?> constructor = findStringTypeConstructor();
        final Class<?> stringTypeClass = constructor.getParameterTypes()[1];

        final Object stringType = Mockito.mock(stringTypeClass);
        final Method getValue = findNoArgMethod(stringTypeClass, "getValue");
        getValue.setAccessible(true);
        Mockito.when(getValue.invoke(stringType)).thenReturn("fh-lintstone");

        final PrimitiveTypeAccessorR5 primitiveTypeAccessor =
                (PrimitiveTypeAccessorR5) constructor.newInstance(accessorCache, stringType);

        // when
        final Optional<StringifiedValue> stringifiedValue = primitiveTypeAccessor.getStringifiedValue();

        // then - the string type is converted into a stringified value
        assertTrue("a stringified value is expected for a supported primitive type",
                stringifiedValue.isPresent());

        final StringifiedValue value = stringifiedValue.get();
        assertThat(value.getDatatype(), Matchers.is(PrimitiveDatatype.STRING));
        assertThat(value.getValue(), Matchers.is("fh-lintstone"));
        assertThat(value.getSetterMethod(), Matchers.is("setValue"));
    }

    /**
     * Resolves the constructor of {@link PrimitiveTypeAccessorR5} that accepts the accessor
     * cache and the (string) type, preferring the one whose type parameter provides a
     * no-arg {@code getValue()} method.
     */
    private static Constructor<?> findStringTypeConstructor() {
        Constructor<?> fallback = null;
        for (final Constructor<?> candidate : PrimitiveTypeAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length != 2
                    || IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                continue;
            }
            if (findNoArgMethod(parameterTypes[1], "getValue") != null) {
                candidate.setAccessible(true);
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback != null) {
            fallback.setAccessible(true);
            return fallback;
        }
        throw new IllegalStateException(
                "no constructor of PrimitiveTypeAccessorR5 accepting a type was found");
    }

    private static Method findNoArgMethod(final Class<?> type, final String name) {
        if (type == null) {
            return null;
        }
        for (final Method method : type.getMethods()) {
            if (name.equals(method.getName()) && method.getParameterCount() == 0) {
                return method;
            }
        }
        return null;
    }
}
