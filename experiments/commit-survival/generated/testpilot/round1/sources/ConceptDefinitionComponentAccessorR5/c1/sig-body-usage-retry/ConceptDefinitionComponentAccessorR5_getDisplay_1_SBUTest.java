// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SBUTest {

    /**
     * Tests {@link ConceptDefinitionComponentAccessorR5#getDisplay()}.
     *
     * <p>The accessor simply forwards the question "does the wrapped
     * {@code ConceptDefinitionComponent} carry a display?" to the FHIR model object:
     * <ul>
     *   <li>{@code concept.hasDisplay() == true}  -> {@code Optional.of(concept.getDisplay())}</li>
     *   <li>{@code concept.hasDisplay() == false} -> {@code Optional.empty()}</li>
     * </ul>
     * The wrapped component is supplied as a Mockito mock so that only the two model
     * methods used by the accessor ({@code hasDisplay()} / {@code getDisplay()}) are relied upon.
     *
     * <p>Note: in HAPI FHIR R5 the concept definition component is a nested class of
     * {@code ValueSet}, therefore its fully qualified name is
     * {@code org.hl7.fhir.r5.model.ValueSet.ConceptDefinitionComponent}.
     */
    @Test
    public void testGetDisplay() throws Exception {
        // Instance of the accessor whose state is filled in below (real method execution).
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // The accessor keeps the wrapped FHIR component in its "concept" field.
        Field conceptField = findField(ConceptDefinitionComponentAccessorR5.class, "concept");
        conceptField.setAccessible(true);

        ValueSet.ConceptDefinitionComponent concept =
                Mockito.mock(ValueSet.ConceptDefinitionComponent.class);

        // --- Case 1: the component provides a display -> Optional containing that display ---
        Mockito.when(concept.hasDisplay()).thenReturn(true);
        Mockito.when(concept.getDisplay()).thenReturn("Blue (#0000FFFF)");
        conceptField.set(accessor, concept);

        Optional<String> display = accessor.getDisplay();

        assertThat("getDisplay() must never return null", display, Matchers.notNullValue());
        assertTrue("a component with a display must yield a present Optional", display.isPresent());
        assertEquals("Blue (#0000FFFF)", display.get());
        Mockito.verify(concept, Mockito.atLeastOnce()).getDisplay();

        // --- Case 2: the component provides no display -> empty Optional ---
        Mockito.reset(concept);
        Mockito.when(concept.hasDisplay()).thenReturn(false);
        Mockito.when(concept.getDisplay()).thenReturn(null);
        conceptField.set(accessor, concept);

        Optional<String> noDisplay = accessor.getDisplay();

        assertThat("getDisplay() must never return null", noDisplay, Matchers.notNullValue());
        assertFalse("a component without a display must yield an empty Optional", noDisplay.isPresent());
    }

    /**
     * Locates a declared field (searching the whole class hierarchy) by name.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in " + type.getName());
    }
}
