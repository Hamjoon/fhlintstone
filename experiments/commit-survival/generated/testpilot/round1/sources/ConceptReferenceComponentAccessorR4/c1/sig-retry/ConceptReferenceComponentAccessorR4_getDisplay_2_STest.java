package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_STest {

    @Test
    public void testGetDisplay() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Find the (IAccessorCache, <component>) constructor of the accessor.
        Constructor<?> target = null;
        for (Constructor<?> candidate : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && parameterTypes[0].isAssignableFrom(IAccessorCache.class)) {
                target = candidate;
                break;
            }
        }

        assertNotNull("No constructor taking (IAccessorCache, ...) found", target);
        target.setAccessible(true);

        // Provide the required second argument as a mock of the expected component type.
        Class<?> componentType = target.getParameterTypes()[1];
        Object component = Mockito.mock(componentType);

        ConceptReferenceComponentAccessorR4 accessor =
                (ConceptReferenceComponentAccessorR4) target.newInstance(cache, component);

        Optional<String> display = accessor.getDisplay();

        assertThat(display, Matchers.notNullValue());
    }
}
