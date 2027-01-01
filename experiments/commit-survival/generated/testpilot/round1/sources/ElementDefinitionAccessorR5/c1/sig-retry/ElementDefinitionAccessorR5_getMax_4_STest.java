// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getMax()
public class ElementDefinitionAccessorR5_getMax_4_STest {

    /**
     * Builds an accessor instance. The production class expects an
     * {@code IAccessorCache} plus the {@link ElementDefinition}, so the cache is
     * created dynamically (as a mock) to stay independent of its exact type/package.
     */
    private static ElementDefinitionAccessorR5 createAccessor(ElementDefinition elementDefinition) throws Exception {
        Constructor<?> constructor = findSuitableConstructor();
        Object cache = Mockito.mock(constructor.getParameterTypes()[0]);
        return (ElementDefinitionAccessorR5) constructor.newInstance(cache, elementDefinition);
    }

    private static Constructor<?> findSuitableConstructor() {
        Constructor<?>[] constructors = ElementDefinitionAccessorR5.class.getDeclaredConstructors();

        Constructor<?> fallback = null;
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            constructor.setAccessible(true);
            if (ElementDefinition.class.isAssignableFrom(parameterTypes[1])) {
                return constructor;
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }

        if (fallback != null) {
            return fallback;
        }

        fail("ElementDefinitionAccessorR5 does not expose a constructor accepting a cache and an ElementDefinition");
        return null;
    }

    @Test
    public void testGetMax() throws Exception {
        // given an element definition that declares a maximum cardinality
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.getMax()).thenReturn("1");

        ElementDefinitionAccessorR5 accessor = createAccessor(elementDefinition);

        // when the maximum is requested
        Optional<String> max = accessor.getMax();

        // then it is delivered as a present Optional carrying the declared value
        assertNotNull("getMax() must never return null", max);
        assertTrue("getMax() must be present when a maximum is defined", max.isPresent());
        assertEquals("1", max.get());
        assertThat(max, Matchers.equalTo(Optional.of("1")));

        // and an element definition without a maximum results in an empty Optional
        ElementDefinition withoutMax = Mockito.mock(ElementDefinition.class);
        Mockito.when(withoutMax.getMax()).thenReturn(null);

        Optional<String> emptyMax = createAccessor(withoutMax).getMax();

        assertNotNull("getMax() must never return null", emptyMax);
        assertFalse("getMax() must be empty when no maximum is defined", emptyMax.isPresent());
        assertEquals(Optional.empty(), emptyMax);
    }
}
