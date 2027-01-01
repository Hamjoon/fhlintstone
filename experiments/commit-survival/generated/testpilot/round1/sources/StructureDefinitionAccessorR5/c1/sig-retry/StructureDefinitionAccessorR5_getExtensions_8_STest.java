// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;

import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link StructureDefinitionAccessorR5#getExtensions()}.
 */
public class StructureDefinitionAccessorR5_getExtensions_8_STest {

    @Test
    public void testGetExtensions() {
        // given a structure definition that carries exactly one extension
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://example.org/StructureDefinition/test");
        structureDefinition.setName("TestStructureDefinition");
        structureDefinition.setTitle("Test Structure Definition");
        structureDefinition.setKind(StructureDefinition.StructureDefinitionKind.RESOURCE);
        structureDefinition.setType("Patient");
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        Extension extension = new Extension();
        extension.setUrl("http://example.org/StructureDefinition/test#my-extension");
        structureDefinition.addExtension(extension);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class, Mockito.RETURNS_DEEP_STUBS);

        // when the extensions are read from the accessor
        StructureDefinitionAccessorR5 accessor = newAccessor(structureDefinition, cache);
        List<?> extensions = accessor.getExtensions();

        // then the extension of the underlying structure definition is exposed
        assertNotNull("getExtensions() must never return null", extensions);
        assertThat("the single extension of the structure definition must be exposed",
                extensions, Matchers.hasSize(1));
    }

    /**
     * Builds the accessor for the given structure definition. The most specific
     * (i.e. parameter rich) constructor is used first, so that the accessor is
     * fully initialised with the tested structure definition and the mocked
     * accessor cache.
     */
    private static StructureDefinitionAccessorR5 newAccessor(StructureDefinition structureDefinition,
            IAccessorCache cache) {
        final Object[] candidates = new Object[] { structureDefinition, cache };
        Constructor<?>[] constructors = StructureDefinitionAccessorR5.class.getDeclaredConstructors();
        Arrays.sort(constructors, (a, b) -> Integer.compare(b.getParameterCount(), a.getParameterCount()));

        for (boolean fillGapsWithMocks : new boolean[] { false, true }) {
            for (Constructor<?> constructor : constructors) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean usable = true;
                for (int i = 0; usable && i < parameterTypes.length; i++) {
                    Object argument = null;
                    for (Object candidate : candidates) {
                        if (candidate != null && parameterTypes[i].isInstance(candidate)) {
                            argument = candidate;
                            break;
                        }
                    }
                    if (argument == null && fillGapsWithMocks && !parameterTypes[i].isPrimitive()) {
                        try {
                            argument = Mockito.mock(parameterTypes[i]);
                        } catch (Throwable ignored) {
                            usable = false;
                        }
                    }
                    if (argument == null) {
                        usable = false;
                    }
                    arguments[i] = argument;
                }
                if (!usable) {
                    continue;
                }
                try {
                    constructor.setAccessible(true);
                    return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next candidate constructor
                }
            }
        }
        throw new AssertionError("Could not create a StructureDefinitionAccessorR5 instance");
    }
}
