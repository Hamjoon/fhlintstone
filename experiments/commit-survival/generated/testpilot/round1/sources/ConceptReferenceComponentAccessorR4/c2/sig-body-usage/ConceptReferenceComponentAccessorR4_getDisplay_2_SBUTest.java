// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBUTest {

    private static final String DATA_ABSENT_REASON_SYSTEM =
            "http://terminology.hl7.org/CodeSystem/data-absent-reason";

    @Test
    public void testGetDisplay() throws Exception {
        // --- case 1: the wrapped component provides a display -------------------
        CodeableConcept withDisplay = new CodeableConcept();
        withDisplay.addCoding(new Coding(DATA_ABSENT_REASON_SYSTEM, "asked-declined", "Asked But Declined"));

        ConceptReferenceComponentAccessorR4 accessor = newAccessor(withDisplay);
        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must be present when the component has a display", display.isPresent());
        assertEquals("Asked But Declined", display.get());

        // --- case 2: the wrapped component provides no display ------------------
        CodeableConcept withoutDisplay = new CodeableConcept();
        withoutDisplay.addCoding(new Coding(DATA_ABSENT_REASON_SYSTEM, "not-asked", null));

        ConceptReferenceComponentAccessorR4 emptyAccessor = newAccessor(withoutDisplay);
        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("getDisplay() must be empty when the component has no display", emptyDisplay.isPresent());
    }

    /**
     * Builds the accessor under test, tolerating the different possible
     * constructor signatures (with or without an {@link IAccessorCache}).
     */
    private static ConceptReferenceComponentAccessorR4 newAccessor(CodeableConcept component) throws Exception {
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(component.getClass())) {
                    arguments[i] = component;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (ConceptReferenceComponentAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("Could not instantiate ConceptReferenceComponentAccessorR4");
    }
}
