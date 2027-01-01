// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

/**
 * Tests {@link TypeInformation#addAttribute(ITypeAttribute)}.
 */
public class TypeInformation_addAttribute_4_SBDTest {

    @Test
    public void testAddAttribute() throws Exception {
        TypeInformation typeInformation = new TypeInformation();

        ITypeAttribute firstAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute secondAttribute = Mockito.mock(ITypeAttribute.class);

        // precondition: nothing has been added yet
        List<ITypeAttribute> attributesBefore = readAttributeList(typeInformation);
        assertTrue("no attribute should be registered before calling addAttribute",
                attributesBefore.isEmpty());

        // exercise
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);

        // the added attributes must be stored, in insertion order and without copying
        List<ITypeAttribute> attributesAfter = readAttributeList(typeInformation);
        assertThat("both attributes should have been added", attributesAfter, hasSize(2));
        assertSame("the first added attribute must be kept unchanged",
                firstAttribute, attributesAfter.get(0));
        assertSame("the second added attribute must be kept unchanged",
                secondAttribute, attributesAfter.get(1));
        assertThat(attributesAfter.get(0), sameInstance(firstAttribute));
        assertThat(attributesAfter.get(1), sameInstance(secondAttribute));
    }

    /**
     * Reads the internal attribute list of the given type information.
     *
     * @param typeInformation the type information to inspect
     * @return a snapshot of the currently registered attributes
     * @throws Exception if the internal state cannot be inspected
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeAttribute> readAttributeList(TypeInformation typeInformation) throws Exception {
        Field attributeListField = TypeInformation.class.getDeclaredField("attributeList");
        attributeListField.setAccessible(true);
        Object value = attributeListField.get(typeInformation);
        assertNotNull("the attribute list must be initialised", value);
        return new ArrayList<ITypeAttribute>((List<ITypeAttribute>) value);
    }
}
