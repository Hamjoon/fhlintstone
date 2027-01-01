// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<BindingStrength> getStrength()
// @Override
//     public Optional<BindingStrength> getStrength() {
//         if (this.bindingComponent.hasStrength()) {
//             switch (this.bindingComponent.getStrength()) {
//                 case EXAMPLE:
//                     return Optional.of(BindingStrength.EXAMPLE);
//                 case EXTENSIBLE:
//                     return Optional.of(BindingStrength.EXTENSIBLE);
//                 case PREFERRED:
//                     return Optional.of(BindingStrength.PREFERRED);
//                 case REQUIRED:
//                     return Optional.of(BindingStrength.REQUIRED);
//                 default:
//                     return Optional.empty();
//             }
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR4B_getStrength_2_SBTest {

    /**
     * The binding component of an {@link ElementDefinition} is the HAPI type
     * {@code ElementDefinition.ElementDefinitionBindingComponent}; the FHIR value of
     * {@code binding.strength} is exposed by {@code getStrength()} as an enum constant.
     * The enum constant is resolved through the method's return type so that the test does
     * not depend on the exact package/nesting of that enum type.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object hapiPreferredStrength() throws Exception {
        Method getter = ElementDefinition.ElementDefinitionBindingComponent.class.getMethod("getStrength");
        Class<?> strengthType = getter.getReturnType();
        assertTrue("getStrength() has to return an enum type", strengthType.isEnum());
        return Enum.valueOf((Class) strengthType, "PREFERRED");
    }

    @Test
    public void testGetStrength() throws Exception {
        IAccessorCache cache = mock(IAccessorCache.class);

        // binding component with a strength element -> mapped strength is returned
        ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                mock(ElementDefinition.ElementDefinitionBindingComponent.class);
        when(bindingComponent.hasStrength()).thenReturn(true);
        doReturn(hapiPreferredStrength()).when(bindingComponent).getStrength();

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, bindingComponent);

        Optional<BindingStrength> strength = accessor.getStrength();

        assertTrue("a binding strength should be present", strength.isPresent());
        assertEquals(BindingStrength.PREFERRED, strength.get());

        // binding component without a strength element -> empty optional
        ElementDefinition.ElementDefinitionBindingComponent emptyComponent =
                mock(ElementDefinition.ElementDefinitionBindingComponent.class);
        when(emptyComponent.hasStrength()).thenReturn(false);

        Optional<BindingStrength> emptyStrength =
                new ElementDefinitionBindingComponentAccessorR4B(cache, emptyComponent).getStrength();

        assertFalse("no binding strength should be returned", emptyStrength.isPresent());
    }
}
