// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getType()
// @Override
//     public Optional<String> getType() {
//         if (this.structureDefinition.hasType()) {
//             return Optional.of(this.structureDefinition.getType());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getType_4_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Create an instance of the accessor without invoking its constructor and
        // let every call be delegated to the real implementation.
        StructureDefinitionAccessorR5 accessor =
                Mockito.mock(StructureDefinitionAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // The accessor delegates to the wrapped structure definition model.
        Field modelField = findField(StructureDefinitionAccessorR5.class, "structureDefinition");
        modelField.setAccessible(true);

        Class<?> modelType = modelField.getType();
        Object model = Mockito.mock(modelType);
        modelField.set(accessor, model);

        Method hasType = modelType.getMethod("hasType");
        Method getType = modelType.getMethod("getType");

        // --- case 1: the wrapped model does have a type -------------------------
        Mockito.when(hasType.invoke(model)).thenReturn(Boolean.TRUE);
        Mockito.when(getType.invoke(model)).thenReturn("Patient");

        Optional<String> type = accessor.getType();

        assertTrue("getType() should return a value when the model has a type", type.isPresent());
        assertEquals("Patient", type.get());

        // --- case 2: the wrapped model has no type ------------------------------
        Mockito.reset(model);
        Mockito.when(hasType.invoke(model)).thenReturn(Boolean.FALSE);

        assertFalse("getType() should be empty when the model has no type",
                accessor.getType().isPresent());
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next super class
            }
        }
        throw new NoSuchFieldException(name);
    }
}
