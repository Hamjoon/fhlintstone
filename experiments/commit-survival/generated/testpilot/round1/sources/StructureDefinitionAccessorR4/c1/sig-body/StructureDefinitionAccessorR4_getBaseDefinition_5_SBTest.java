// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getBaseDefinition_5_SBTest {

    private static final String BASE_DEFINITION = "StructureDefinition/my-base-definition";

    @Test
    public void testGetBaseDefinition() throws Exception {
        // given a structure definition that declares a base definition
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setBaseDefinition(BASE_DEFINITION);

        StructureDefinitionAccessorR4 accessor = newAccessor(structureDefinition);

        // then the base definition is wrapped into a present Optional
        assertTrue("getBaseDefinition() must be present when a base definition exists.",
                accessor.getBaseDefinition().isPresent());
        assertEquals(BASE_DEFINITION, accessor.getBaseDefinition().get());
        assertThat(accessor.getBaseDefinition(), Matchers.equalTo(Optional.of(BASE_DEFINITION)));

        // and given a structure definition without any base definition
        StructureDefinition withoutBaseDefinition = new StructureDefinition();
        StructureDefinitionAccessorR4 emptyAccessor = newAccessor(withoutBaseDefinition);

        // then an empty Optional is returned
        assertFalse("getBaseDefinition() must be empty when no base definition exists.",
                emptyAccessor.getBaseDefinition().isPresent());
        assertThat(emptyAccessor.getBaseDefinition(), Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates the accessor under test, passing the model object (and a mocked
     * {@link IAccessorCache} if the accessor requires one).
     */
    private static StructureDefinitionAccessorR4 newAccessor(StructureDefinition structureDefinition) throws Exception {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        for (Constructor<?> constructor : StructureDefinitionAccessorR4.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(structureDefinition)) {
                    arguments[i] = structureDefinition;
                } else if (parameterTypes[i].isInstance(accessorCache)) {
                    arguments[i] = accessorCache;
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable) {
                return (StructureDefinitionAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("No suitable constructor found in "
                + StructureDefinitionAccessorR4.class.getName());
    }
}
