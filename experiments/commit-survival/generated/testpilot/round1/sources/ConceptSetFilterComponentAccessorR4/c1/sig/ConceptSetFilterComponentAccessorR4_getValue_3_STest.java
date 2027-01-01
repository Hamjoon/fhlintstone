// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getValue()
public class ConceptSetFilterComponentAccessorR4_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        // The accessor is driven by an accessor cache plus the wrapped FHIR R4 component.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Resolve the constructor that receives the cache (falling back to the first declared one).
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ConceptSetFilterComponentAccessorR4.class.getDeclaredConstructors()) {
            if (constructor == null) {
                constructor = candidate;
            }
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    constructor = candidate;
                    break;
                }
            }
        }
        assertNotNull("ConceptSetFilterComponentAccessorR4 does not expose a constructor", constructor);
        constructor.setAccessible(true);

        // Build the constructor arguments: the mocked cache for the cache parameter,
        // a mocked (non null) collaborator for every other reference parameter.
        final Object[] arguments = new Object[constructor.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            final Class<?> parameterType = constructor.getParameterTypes()[i];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = cache;
            } else if (!parameterType.isPrimitive() && !Modifier.isFinal(parameterType.getModifiers())) {
                arguments[i] = Mockito.mock(parameterType);
            } else {
                arguments[i] = null;
            }
        }

        final ConceptSetFilterComponentAccessorR4 accessor =
                (ConceptSetFilterComponentAccessorR4) constructor.newInstance(arguments);

        // Nothing was configured on the wrapped component, so no value can be resolved.
        final Optional<String> value = accessor.getValue();

        assertThat(value, Matchers.equalTo(Optional.<String>empty()));
    }
}
