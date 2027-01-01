// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
public class StructureDefinitionAccessorR4B_getModifierExtensions_9_STest {

    private static final String MODIFIER_EXTENSION_URL =
            "http://example.org/StructureDefinition/example-modifier";

    private static final String PLAIN_EXTENSION_URL =
            "http://example.org/StructureDefinition/example-plain";

    @Test
    public void testGetModifierExtensions() {
        // given - a StructureDefinition carrying one extension flagged as modifier
        //         and one ordinary (non modifier) extension
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("example-modifier");
        structureDefinition.setName("ExampleModifier");
        structureDefinition.setUrl("http://example.org/StructureDefinition/example-modifier");
        structureDefinition.setType("Patient");

        Extension modifierExtension = new Extension();
        modifierExtension.setUrl(MODIFIER_EXTENSION_URL);
        modifierExtension.setValue(new BooleanType(true));
        modifierExtension.setModifier(new BooleanType(true));
        structureDefinition.addExtension(modifierExtension);

        Extension plainExtension = new Extension();
        plainExtension.setUrl(PLAIN_EXTENSION_URL);
        plainExtension.setValue(new BooleanType(false));
        structureDefinition.addExtension(plainExtension);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(cache, structureDefinition);

        // when
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        // then - the result is never null and contains the modifier extension only
        assertNotNull("getModifierExtensions() must never return null", modifierExtensions);
        assertThat("only extensions flagged as modifier are returned",
                modifierExtensions, Matchers.hasSize(1));
        assertThat("the returned element accessor must not be null",
                modifierExtensions.get(0), Matchers.notNullValue());
    }
}
