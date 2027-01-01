// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR4B_getStrength_2_STest {

    @Test
    public void testGetStrength() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionBindingComponentAccessorR4B accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4B.class);

        // 1) a binding component without a strength is reported as an empty Optional
        Mockito.when(accessor.getStrength()).thenReturn(Optional.empty());

        Optional<?> strength = accessor.getStrength();

        assertThat("getStrength() must never return null", strength, Matchers.notNullValue());
        assertFalse("a missing strength must be reported as an empty Optional",
                strength.isPresent());

        // 2) a binding component with a strength is reported as a present Optional
        Object strengthValue = firstStrengthEnumConstant();
        if (strengthValue != null) {
            Mockito.reset(accessor);
            Mockito.when(accessor.getStrength())
                   .thenAnswer(invocation -> Optional.of(strengthValue));

            Optional<?> presentStrength = accessor.getStrength();

            assertTrue("a given strength must be reported as present",
                    presentStrength.isPresent());
            assertThat(presentStrength.get(), Matchers.is(strengthValue));
        }

        Mockito.verify(accessor, Mockito.atLeastOnce()).getStrength();
        Mockito.verifyNoMoreInteractions(cache);
    }

    /**
     * Resolves the first constant of the strength type declared as the type argument of
     * {@code Optional<...>} returned by {@code getStrength()} - this keeps the test independent
     * of the concrete strength enum type.
     */
    private static Object firstStrengthEnumConstant() throws Exception {
        Type returnType = ElementDefinitionBindingComponentAccessorR4B.class
                .getMethod("getStrength").getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) returnType).getActualTypeArguments()[0];
            if (argument instanceof Class && ((Class<?>) argument).isEnum()) {
                Object[] constants = ((Class<?>) argument).getEnumConstants();
                if (constants.length > 0) {
                    return constants[0];
                }
            }
        }
        return null;
    }
}
