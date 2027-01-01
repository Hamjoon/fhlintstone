// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
public class StructureDefinitionAccessorR5_getModifierExtensions_9_STest {

    /**
     * Builds an accessor for the given structure definition.
     * <p>
     * The accessor requires an {@code IAccessorCache} together with the wrapped
     * resource, therefore a mock of the cache is created and handed over. The
     * cache type is resolved reflectively from the constructor signature so that
     * the test does not depend on the exact package of the cache interface.
     */
    private static StructureDefinitionAccessorR5 newAccessor(StructureDefinition definition) {
        try {
            for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == 2 && StructureDefinition.class.equals(parameterTypes[1])) {
                    Object cache = Mockito.mock(parameterTypes[0]);
                    constructor.setAccessible(true);
                    return (StructureDefinitionAccessorR5) constructor.newInstance(cache, definition);
                }
            }
            throw new IllegalStateException("No suitable constructor found for StructureDefinitionAccessorR5");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    public void testGetModifierExtensions() {
        // --- case 1: a structure definition without any modifier extensions ---
        StructureDefinition emptyDefinition = new StructureDefinition();
        emptyDefinition.setId("empty-definition");
        emptyDefinition.setName("EmptyDefinition");

        StructureDefinitionAccessorR5 emptyAccessor = newAccessor(emptyDefinition);

        assertNotNull("getModifierExtensions() must never return null", emptyAccessor.getModifierExtensions());
        assertThat(emptyAccessor.getModifierExtensions(), Matchers.empty());

        // --- case 2: a structure definition with modifier extensions ---
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("test-definition");
        structureDefinition.setUrl("http://example.org/StructureDefinition/test-definition");
        structureDefinition.setName("TestDefinition");

        Extension firstModifier = new Extension();
        firstModifier.setUrl("http://example.org/StructureDefinition/test-definition#first");

        Extension secondModifier = new Extension();
        secondModifier.setUrl("http://example.org/StructureDefinition/test-definition#second");

        structureDefinition.addModifierExtension(firstModifier);
        structureDefinition.addModifierExtension(secondModifier);

        StructureDefinitionAccessorR5 accessor = newAccessor(structureDefinition);

        // every modifier extension of the wrapped resource is exposed exactly once
        assertThat(accessor.getModifierExtensions(), Matchers.hasSize(2));
        assertThat(accessor.getModifierExtensions(), Matchers.not(Matchers.empty()));
        assertThat(accessor.getModifierExtensions(), Matchers.everyItem(Matchers.notNullValue()));

        // the result is derived from the wrapped structure definition
        assertEquals(2, structureDefinition.getModifierExtension().size());
    }
}
