// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4B_getName_1_SBTest {

    @Test
    public void testGetName() {
        // --- case 1: the StructureDefinition carries a name -------------------
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("MyTestStructureDefinition");

        StructureDefinitionAccessorR4B accessor = newAccessor(structureDefinition);

        Optional<String> name = accessor.getName();

        assertNotNull("getName() must never return null", name);
        assertTrue("getName() must return a value if the StructureDefinition has a name", name.isPresent());
        assertEquals("MyTestStructureDefinition", name.get());

        // --- case 2: the StructureDefinition has no name ----------------------
        StructureDefinition structureDefinitionWithoutName = new StructureDefinition();

        StructureDefinitionAccessorR4B accessorWithoutName = newAccessor(structureDefinitionWithoutName);

        Optional<String> noName = accessorWithoutName.getName();

        assertNotNull("getName() must never return null", noName);
        assertFalse("getName() must return an empty Optional if the StructureDefinition has no name",
                noName.isPresent());
    }

    /**
     * Builds the accessor under test. Beside the {@link StructureDefinition} the accessor may
     * require further collaborators (e.g. an {@link IAccessorCache}); those are supplied as mocks.
     */
    private static StructureDefinitionAccessorR4B newAccessor(StructureDefinition structureDefinition) {
        for (Constructor<?> constructor : StructureDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean containsStructureDefinition = false;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(structureDefinition.getClass())) {
                    arguments[i] = structureDefinition;
                    containsStructureDefinition = true;
                } else {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
            }

            if (containsStructureDefinition) {
                try {
                    constructor.setAccessible(true);
                    return (StructureDefinitionAccessorR4B) constructor.newInstance(arguments);
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError("Unable to instantiate StructureDefinitionAccessorR4B", e);
                }
            }
        }
        throw new AssertionError("StructureDefinitionAccessorR4B provides no constructor taking a StructureDefinition");
    }
}
