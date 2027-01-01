// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addAttribute(ITypeAttribute attribute)
public class TypeInformation_addAttribute_4_STest {

    @Test
    public void testAddAttribute() {
        ITypeAttribute firstAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute secondAttribute = Mockito.mock(ITypeAttribute.class);

        TypeInformation typeInformation = new TypeInformation();

        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);

        assertThat(typeInformation.getAttributes(),
                Matchers.hasItems(firstAttribute, secondAttribute));
    }
}
