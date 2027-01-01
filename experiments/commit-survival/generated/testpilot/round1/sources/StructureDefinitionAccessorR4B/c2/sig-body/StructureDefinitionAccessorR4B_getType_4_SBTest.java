// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4B_getType_4_SBTest {

    private static final String TYPE_URL = "http://example.org/StructureDefinition/my-patient";

    @Test
    public void testGetType() throws Exception {
        // given a structure definition that carries a type element
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setType(TYPE_URL);
        assertTrue(structureDefinition.hasType());

        StructureDefinitionAccessorR4B accessor = newAccessor(structureDefinition);

        // when the type is requested
        Optional<String> type = accessor.getType();

        // then the configured type is returned wrapped in an Optional
        assertNotNull(type);
        assertTrue("expected the type to be present", type.isPresent());
        assertEquals(TYPE_URL, type.get());
        assertThat(accessor.getType(), Matchers.is(Matchers.optional(Matchers.equalTo(TYPE_URL))));

        // and a structure definition without a type yields an empty Optional
        StructureDefinition withoutType = new StructureDefinition();
        assertFalse(withoutType.hasType());

        Optional<String> emptyType = newAccessor(withoutType).getType();

        assertNotNull(emptyType);
        assertThat(emptyType, Matchers.is(Optional.<String>empty()));
        assertFalse(emptyType.isPresent());
    }

    /**
     * Builds the accessor around the given structure definition, independent of the
     * exact constructor signature (additional collaborators are mocked).
     */
    private static StructureDefinitionAccessorR4B newAccessor(final StructureDefinition structureDefinition) throws Exception {
        Constructor<?> constructor = findSuitableConstructor(structureDefinition);

        if (constructor != null) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(structureDefinition.getClass())) {
                    arguments[i] = structureDefinition;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    arguments[i] = null;
                }
            }
            return (StructureDefinitionAccessorR4B) constructor.newInstance(arguments);
        }

        // fallback: no-arg construction plus reflective injection of the resource
        Constructor<?> noArgConstructor = StructureDefinitionAccessorR4B.class.getDeclaredConstructor();
        noArgConstructor.setAccessible(true);
        StructureDefinitionAccessorR4B accessor = (StructureDefinitionAccessorR4B) noArgConstructor.newInstance();
        Field field = StructureDefinitionAccessorR4B.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(accessor, structureDefinition);
        return accessor;
    }

    private static Constructor<?> findSuitableConstructor(final StructureDefinition structureDefinition) {
        Constructor<?> best = null;
        for (Constructor<?> constructor : StructureDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            boolean acceptsStructureDefinition = false;
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (parameterType.isAssignableFrom(structureDefinition.getClass())) {
                    acceptsStructureDefinition = true;
                    break;
                }
            }
            if (acceptsStructureDefinition
                    && (best == null || constructor.getParameterCount() < best.getParameterCount())) {
                best = constructor;
            }
        }
        return best;
    }
}
