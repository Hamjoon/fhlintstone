// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class StructureDefinitionAccessorR5_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // given a StructureDefinition that carries a name element
        StructureDefinition namedStructureDefinition = new StructureDefinition();
        namedStructureDefinition.setName("PatientResource");

        StructureDefinitionAccessorR5 namedAccessor = newAccessor(namedStructureDefinition);

        // when asking for the name
        Optional<String> result = namedAccessor.getName();

        // then the name is returned wrapped in an Optional
        assertNotNull(result);
        assertThat(result, Matchers.equalTo(Optional.of("PatientResource")));
        assertTrue(result.isPresent());
        assertEquals("PatientResource", result.get());

        // and a StructureDefinition without a name element yields an empty Optional
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();
        StructureDefinitionAccessorR5 unnamedAccessor = newAccessor(unnamedStructureDefinition);

        Optional<String> emptyResult = unnamedAccessor.getName();

        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertFalse(emptyResult.isPresent());
        assertNull(emptyResult.orElse(null));
    }

    /**
     * Creates an accessor around the given StructureDefinition, tolerating the different
     * possible constructor signatures of the accessor class.
     */
    private static StructureDefinitionAccessorR5 newAccessor(StructureDefinition structureDefinition) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0 && StructureDefinition.class.isAssignableFrom(parameterTypes[0])) {
                constructor.setAccessible(true);
                Object[] arguments = new Object[parameterTypes.length];
                arguments[0] = structureDefinition;
                for (int i = 1; i < parameterTypes.length; i++) {
                    if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                        arguments[i] = Mockito.mock(IAccessorCache.class);
                    }
                }
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            }
        }

        // fallback: default constructor plus reflective field injection
        Constructor<?> constructor = StructureDefinitionAccessorR5.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        StructureDefinitionAccessorR5 accessor = (StructureDefinitionAccessorR5) constructor.newInstance();
        for (Field field : StructureDefinitionAccessorR5.class.getDeclaredFields()) {
            if (StructureDefinition.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                field.set(accessor, structureDefinition);
                break;
            }
        }
        return accessor;
    }
}
