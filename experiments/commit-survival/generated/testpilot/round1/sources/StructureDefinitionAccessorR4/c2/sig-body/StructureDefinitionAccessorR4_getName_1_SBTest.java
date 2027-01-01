// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import org.mockito.Mockito;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getName()
public class StructureDefinitionAccessorR4_getName_1_SBTest {

    @Test
    public void testGetName() throws Exception {
        // --- case 1: the StructureDefinition does have a name -------------------
        StructureDefinition named = Mockito.mock(StructureDefinition.class);
        Mockito.when(named.hasName()).thenReturn(true);
        Mockito.when(named.getName()).thenReturn("Patient StructureDefinition");

        StructureDefinitionAccessorR4 accessorNamed = newAccessor(named);
        Optional<String> name = accessorNamed.getName();

        assertNotNull("getName() must never return null", name);
        assertTrue("getName() should return a present Optional when a name exists", name.isPresent());
        assertThat(name.get(), Matchers.is("Patient StructureDefinition"));

        // --- case 2: the StructureDefinition has no name ------------------------
        StructureDefinition unnamed = Mockito.mock(StructureDefinition.class);
        Mockito.when(unnamed.hasName()).thenReturn(false);

        StructureDefinitionAccessorR4 accessorUnnamed = newAccessor(unnamed);
        Optional<String> emptyName = accessorUnnamed.getName();

        assertNotNull("getName() must never return null", emptyName);
        assertFalse("getName() should return an empty Optional when no name exists", emptyName.isPresent());
        assertThat(emptyName, Matchers.is(Optional.empty()));
    }

    /**
     * Creates an accessor holding the given StructureDefinition. First a matching
     * constructor is used, otherwise the accessor is created without invoking a
     * constructor and the field is injected reflectively.
     */
    private static StructureDefinitionAccessorR4 newAccessor(StructureDefinition structureDefinition) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(structureDefinition)) {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR4) constructor.newInstance(structureDefinition);
            }
        }

        StructureDefinitionAccessorR4 accessor =
                Mockito.mock(StructureDefinitionAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        setField(accessor, "structureDefinition", structureDefinition);
        return accessor;
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
