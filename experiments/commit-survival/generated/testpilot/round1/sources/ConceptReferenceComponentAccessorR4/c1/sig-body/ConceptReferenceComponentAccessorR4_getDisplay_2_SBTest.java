// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.hl7.fhir.r4.model.ConceptReference;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBTest {

    @Test
    public void testGetDisplay() throws Exception {
        ConceptReference.ConceptReferenceComponent component = new ConceptReference.ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        // A component without a display must lead to an empty optional.
        assertFalse(component.hasDisplay());
        Optional<String> displayWithoutText = accessor.getDisplay();
        assertFalse("Expected an empty optional when no display is set.", displayWithoutText.isPresent());

        // A component with a display must return exactly that display.
        component.setDisplay("Example display");
        assertTrue(component.hasDisplay());
        Optional<String> display = accessor.getDisplay();
        assertTrue("Expected a present optional when a display is set.", display.isPresent());
        assertEquals("Example display", display.get());
    }

    /**
     * Instantiates the accessor under test. The instantiation happens reflectively so that the
     * test does not depend on the exact constructor signature (component only or component
     * together with an {@link IAccessorCache}); missing collaborators are replaced by mocks.
     */
    private static ConceptReferenceComponentAccessorR4 createAccessor(
            final ConceptReference.ConceptReferenceComponent component) throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            if (candidate.getParameterCount() > 0 && candidate.getParameterTypes()[0].isInstance(component)) {
                constructor = candidate;
                break;
            }
        }
        if (constructor == null) {
            throw new IllegalStateException("No suitable constructor found for ConceptReferenceComponentAccessorR4");
        }

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = parameterTypes[i].isInstance(component) ? component : Mockito.mock(parameterTypes[i]);
        }

        constructor.setAccessible(true);
        return (ConceptReferenceComponentAccessorR4) constructor.newInstance(arguments);
    }
}
