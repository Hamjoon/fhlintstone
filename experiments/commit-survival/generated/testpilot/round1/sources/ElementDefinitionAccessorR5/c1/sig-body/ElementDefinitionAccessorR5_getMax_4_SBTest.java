// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getMax()
// @Override
//     public Optional<String> getMax() {
//         if (this.elementDefinition.hasMax()) {
//             return Optional.of(this.elementDefinition.getMax());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getMax_4_SBTest {

    @Test
    public void testGetMax() throws Exception {
        // --- case 1: the wrapped element definition carries a max value ---
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax("0..*");

        ElementDefinitionAccessorR5 accessor = newAccessor(elementDefinition);

        Optional<String> max = accessor.getMax();
        assertNotNull("getMax() must never return null", max);
        assertTrue("getMax() must be present when the element definition has a max", max.isPresent());
        assertEquals("0..*", max.get());
        assertEquals(Optional.of("0..*"), max);

        // --- case 2: the wrapped element definition has no max value ---
        ElementDefinition elementDefinitionWithoutMax = new ElementDefinition();
        assertFalse(elementDefinitionWithoutMax.hasMax());

        Optional<String> maxWithoutValue = newAccessor(elementDefinitionWithoutMax).getMax();
        assertNotNull("getMax() must never return null", maxWithoutValue);
        assertFalse("getMax() must be empty when the element definition has no max", maxWithoutValue.isPresent());
        assertEquals(Optional.empty(), maxWithoutValue);
    }

    /**
     * Builds the accessor for the given element definition, supplying a mocked
     * {@link IAccessorCache} whenever the constructor asks for one.
     */
    private static ElementDefinitionAccessorR5 newAccessor(ElementDefinition elementDefinition) throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            if (constructor != null && constructor.getParameterCount() <= candidate.getParameterCount()) {
                continue;
            }
            if (!acceptsElementDefinition(candidate.getParameterTypes())) {
                continue;
            }
            constructor = candidate;
        }
        assertNotNull("ElementDefinitionAccessorR5 must provide a constructor taking an ElementDefinition", constructor);

        constructor.setAccessible(true);
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (isCompatible(parameterTypes[i], ElementDefinition.class)) {
                arguments[i] = elementDefinition;
            } else if (isCompatible(parameterTypes[i], IAccessorCache.class)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            }
        }
        return (ElementDefinitionAccessorR5) constructor.newInstance(arguments);
    }

    private static boolean acceptsElementDefinition(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (isCompatible(parameterType, ElementDefinition.class)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCompatible(Class<?> parameterType, Class<?> argumentType) {
        return parameterType.isAssignableFrom(argumentType) || argumentType.isAssignableFrom(parameterType);
    }
}
