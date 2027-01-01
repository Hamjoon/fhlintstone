// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IExtensionAccessor;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR5_getModifierExtensions_9_SBTest {

    @Test
    public void testGetModifierExtensions() {
        // given
        Extension firstModifier = new Extension("http://example.org/fhir/StructureDefinition/first-modifier");
        Extension secondModifier = new Extension("http://example.org/fhir/StructureDefinition/second-modifier");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("StructureDefinition/modifier-extension-test");
        structureDefinition.addModifierExtension(firstModifier);
        structureDefinition.addModifierExtension(secondModifier);

        IExtensionAccessor firstModifierAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondModifierAccessor = Mockito.mock(IExtensionAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstModifier, IExtensionAccessor.class)).thenReturn(firstModifierAccessor);
        Mockito.when(cache.getAccessor(secondModifier, IExtensionAccessor.class)).thenReturn(secondModifierAccessor);

        StructureDefinitionAccessorR5 accessorUnderTest = new StructureDefinitionAccessorR5(structureDefinition, cache);

        // when
        ImmutableList<IExtensionAccessor> modifierExtensions = accessorUnderTest.getModifierExtensions();

        // then
        assertNotNull("The list of modifier extensions must never be null", modifierExtensions);
        assertEquals("Every modifier extension has to be mapped to an accessor", 2, modifierExtensions.size());
        assertThat("The accessors have to be returned in the order of the modifier extensions",
                modifierExtensions, Matchers.contains(firstModifierAccessor, secondModifierAccessor));

        Mockito.verify(cache).getAccessor(firstModifier, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(secondModifier, IExtensionAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // and a structure definition without any modifier extensions results in an empty list
        StructureDefinition withoutModifiers = new StructureDefinition();
        withoutModifiers.setId("StructureDefinition/no-modifier-extension");

        StructureDefinitionAccessorR5 emptyAccessorUnderTest = new StructureDefinitionAccessorR5(withoutModifiers, cache);

        assertThat(emptyAccessorUnderTest.getModifierExtensions(), Matchers.empty());
    }
}
