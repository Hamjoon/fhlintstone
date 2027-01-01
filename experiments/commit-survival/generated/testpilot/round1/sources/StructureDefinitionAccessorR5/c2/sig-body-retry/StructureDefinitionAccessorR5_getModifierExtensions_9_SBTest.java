package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;

public class StructureDefinitionAccessorR5_getModifierExtensions_9_SBTest {

    /**
     * Creates a cache mock that answers every "getAccessor(element, accessorType)" call with a new mock of
     * the requested accessor type and remembers which accessor was created for which element.
     * This way the test does not depend on the concrete accessor interface used for extensions.
     */
    private IAccessorCache newCacheRecordingAccessors(final Map<Object, Object> accessorsByElement) {
        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Object[] arguments = invocation.getArguments();
                if (arguments.length >= 2 && arguments[1] instanceof Class) {
                    Object accessor = Mockito.mock((Class<?>) arguments[1]);
                    if (arguments[0] != null) {
                        accessorsByElement.put(arguments[0], accessor);
                    }
                    return accessor;
                }
                if ("toString".equals(invocation.getMethod().getName())) {
                    return "IAccessorCache mock";
                }
                return null;
            }
        };
        return Mockito.mock(IAccessorCache.class, answer);
    }

    @Test
    public void testGetModifierExtensions() {
        // given
        Extension firstModifier = new Extension("http://example.org/fhir/StructureDefinition/first-modifier");
        Extension secondModifier = new Extension("http://example.org/fhir/StructureDefinition/second-modifier");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("StructureDefinition/modifier-extension-test");
        structureDefinition.addModifierExtension(firstModifier);
        structureDefinition.addModifierExtension(secondModifier);

        Map<Object, Object> accessorsByElement = new HashMap<Object, Object>();
        IAccessorCache cache = newCacheRecordingAccessors(accessorsByElement);

        StructureDefinitionAccessorR5 accessorUnderTest =
                new StructureDefinitionAccessorR5(structureDefinition, cache);

        // when
        Object result = accessorUnderTest.getModifierExtensions();

        // then
        assertNotNull("The list of modifier extensions must never be null", result);
        List<Object> modifierExtensions = new ArrayList<Object>((Collection<? extends Object>) result);

        assertThat("Every modifier extension has to be mapped to an accessor", modifierExtensions, hasSize(2));
        assertThat("Every modifier extension has to be mapped to an accessor",
                modifierExtensions, everyItem(notNullValue()));
        assertThat("The accessors have to be returned in the order of the modifier extensions",
                modifierExtensions,
                contains(accessorsByElement.get(firstModifier), accessorsByElement.get(secondModifier)));
        assertThat("Every modifier extension gets its own accessor",
                modifierExtensions.get(0), not(sameInstance(modifierExtensions.get(1))));

        // and a structure definition without any modifier extensions results in an empty list
        StructureDefinition withoutModifiers = new StructureDefinition();
        withoutModifiers.setId("StructureDefinition/no-modifier-extension");

        StructureDefinitionAccessorR5 emptyAccessorUnderTest =
                new StructureDefinitionAccessorR5(withoutModifiers, cache);

        List<Object> emptyModifierExtensions =
                new ArrayList<Object>((Collection<? extends Object>) emptyAccessorUnderTest.getModifierExtensions());

        assertThat("A structure definition without any modifier extensions results in an empty list",
                emptyModifierExtensions, empty());
    }
}
