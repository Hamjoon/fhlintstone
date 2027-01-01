// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getMax()
// @Override
//     public Optional<String> getMax() {
//         if (this.elementDefinition.hasMax()) {
//             return Optional.of(this.elementDefinition.getMax());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getMax_4_SBTest {

    @Test
    public void testGetMax() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the underlying element does have a "max" value ---
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasMax()).thenReturn(true);
        Mockito.when(elementDefinition.getMax()).thenReturn("22");

        ElementDefinitionAccessorR4B accessor = newAccessor(elementDefinition, cache);

        // Only invoke getMax() once so that the verification below matches the
        // exact number of interactions with the mocked element definition.
        Optional<String> max = accessor.getMax();

        assertTrue("getMax() should return a value when the element has a max", max.isPresent());
        assertEquals("22", max.get());
        assertThat(max, Matchers.is(Optional.of("22")));

        Mockito.verify(elementDefinition, Mockito.times(1)).hasMax();
        Mockito.verify(elementDefinition, Mockito.times(1)).getMax();
        Mockito.verifyNoMoreInteractions(elementDefinition);

        // --- case 2: the underlying element has no "max" value ---
        ElementDefinition emptyDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(emptyDefinition.hasMax()).thenReturn(false);

        ElementDefinition emptyAccessor = newAccessor(emptyDefinition, cache);

        Optional<String> emptyMax = emptyAccessor.getMax();

        assertFalse("getMax() should be empty when the element has no max", emptyMax.isPresent());
        assertThat(emptyMax, Matchers.is(Optional.<String>empty()));
        Mockito.verify(emptyDefinition, Mockito.times(1)).hasMax();
        Mockito.verify(emptyDefinition, Mockito.never()).getMax();
    }

    /**
     * Builds an accessor for the given (mocked) element definition. The concrete
     * constructor signature is resolved reflectively so that the test does not
     * depend on the exact parameter list of the accessor.
     */
    private static ElementDefinitionAccessorR4B newAccessor(ElementDefinition elementDefinition, IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            boolean takesElementDefinition = false;
            for (Class<?> parameterType : parameterTypes) {
                if (parameterType.isInstance(elementDefinition)) {
                    takesElementDefinition = true;
                    break;
                }
            }
            if (!takesElementDefinition) {
                continue;
            }

            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(elementDefinition)) {
                    arguments[i] = elementDefinition;
                } else if (parameterTypes[i].isAssignableFrom(IAccessorCache.class)) {
                    arguments[i] = cache;
                }
            }

            try {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }
        return newAccessorWithInjectedField(elementDefinition);
    }

    private static ElementDefinitionAccessorR4B newAccessorWithInjectedField(ElementDefinition elementDefinition) throws Exception {
        ElementDefinitionAccessorR4B accessor =
                Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        Class<?> type = ElementDefinitionAccessorR4B.class;
        while (type != null) {
            try {
                Field field = type.getDeclaredField("elementDefinition");
                field.setAccessible(true);
                field.set(accessor, elementDefinition);
                return accessor;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new IllegalStateException("Could not create an ElementDefinitionAccessorR4B");
    }
}
