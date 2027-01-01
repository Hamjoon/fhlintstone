package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

public class StructureDefinitionSnapshotComponentAccessorR4_getElement_1_SBTest {

    @Test
    public void testGetElement() throws Exception {
        // Instantiate the accessor without running its constructor and execute the real
        // implementation for every invoked method.
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                Mockito.mock(StructureDefinitionSnapshotComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        // Provide the wrapped snapshot component. The mock reports hasElement() == false
        // (Mockito's default answer for boolean), so the "else" branch of getElement()
        // is taken and an empty list must be returned.
        Field snapshotComponentField = findSnapshotComponentField();
        snapshotComponentField.setAccessible(true);
        Object snapshotComponent = Mockito.mock(snapshotComponentField.getType());
        snapshotComponentField.set(accessor, snapshotComponent);

        assertNotNull("getElement() must never return null", accessor.getElement());
        assertThat(accessor.getElement(), Matchers.empty());
        assertTrue("getElement() must be empty when the snapshot component has no elements",
                accessor.getElement().isEmpty());
    }

    private static Field findSnapshotComponentField() throws NoSuchFieldException {
        Class<?> type = StructureDefinitionSnapshotComponentAccessorR4.class;
        while (type != null) {
            try {
                return type.getDeclaredField("snapshotComponent");
            } catch (NoSuchFieldException notHere) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException("snapshotComponent");
    }
}
