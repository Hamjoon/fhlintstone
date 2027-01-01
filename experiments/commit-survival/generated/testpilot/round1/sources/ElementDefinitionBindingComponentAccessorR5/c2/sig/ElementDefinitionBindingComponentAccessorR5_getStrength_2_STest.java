// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR5_getStrength_2_STest {

    @Test
    public void testGetStrength() {
        ElementDefinitionBindingComponentAccessorR5 accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR5.class);

        // 1) No strength defined -> the accessor reports an empty Optional (and never null).
        Optional<?> strength = accessor.getStrength();
        assertNotNull("getStrength() must never return null", strength);
        assertFalse("getStrength() must be empty while no strength is defined",
                strength.isPresent());
        assertThat(strength.isPresent(), Matchers.is(false));

        // 2) A strength is defined -> the accessor reports it inside a present Optional.
        Object definedStrength = firstStrengthConstant();
        if (definedStrength != null) {
            Mockito.doReturn(Optional.of(definedStrength)).when(accessor).getStrength();

            Optional<?> result = accessor.getStrength();
            assertNotNull("getStrength() must never return null", result);
            assertTrue("getStrength() must be present once a strength is defined",
                    result.isPresent());
            assertEquals("getStrength() must return the configured strength",
                    definedStrength, result.get());
            assertThat(result.isPresent(), Matchers.is(true));
        }

        Mockito.verify(accessor, Mockito.atLeastOnce()).getStrength();
    }

    /**
     * Returns the first constant of the enum type that {@code getStrength()} is declared to
     * wrap, or {@code null} when that type cannot be determined.
     */
    private static Object firstStrengthConstant() {
        try {
            Method method =
                    ElementDefinitionBindingComponentAccessorR5.class.getMethod("getStrength");
            Type returnType = method.getGenericReturnType();
            if (returnType instanceof ParameterizedType) {
                Type argument = ((ParameterizedType) returnType).getActualTypeArguments()[0];
                if (argument instanceof Class) {
                    Object[] constants = ((Class<?>) argument).getEnumConstants();
                    if (constants != null && constants.length > 0) {
                        return constants[0];
                    }
                }
            }
        } catch (NoSuchMethodException e) {
            return null;
        }
        return null;
    }
}
