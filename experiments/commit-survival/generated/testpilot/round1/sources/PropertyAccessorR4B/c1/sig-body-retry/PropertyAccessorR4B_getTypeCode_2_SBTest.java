package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class PropertyAccessorR4B_getTypeCode_2_SBTest {

    @Test
    public void testGetTypeCode() throws Exception {
        // given - a property whose type code is known
        final String expectedTypeCode = "http://terminology.example.org/CodeSystem/type";

        // The property model class does not live in this package, so it cannot be
        // referenced directly (that caused "cannot find symbol: class Property").
        // Its type is taken from the accessor's constructor instead.
        final Constructor<?> constructor = singleArgumentConstructor();
        constructor.setAccessible(true);

        final Class<?> propertyType = constructor.getParameterTypes()[0];
        final Object property = Mockito.mock(propertyType);

        final Method typeCodeGetter = propertyType.getMethod("getTypeCode");
        Mockito.when(typeCodeGetter.invoke(property)).thenReturn(expectedTypeCode);

        final PropertyAccessorR4B accessor =
                (PropertyAccessorR4B) constructor.newInstance(property);

        // when
        String actualTypeCode = accessor.getTypeCode();

        // then - the accessor simply delegates to the wrapped property
        assertNotNull(actualTypeCode);
        assertEquals(expectedTypeCode, actualTypeCode);
    }

    private static Constructor<?> singleArgumentConstructor() {
        for (final Constructor<?> candidate : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            if (candidate.getParameterCount() == 1) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "PropertyAccessorR4B does not expose a single argument constructor");
    }
}
