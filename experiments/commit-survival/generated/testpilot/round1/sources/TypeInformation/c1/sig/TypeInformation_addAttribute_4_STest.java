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
        // given
        TypeInformation typeInformation = new TypeInformation("Patient");
        ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);

        // the freshly created type information does not contain any attribute yet
        assertThat(typeInformation.getAttributes(), Matchers.<ITypeAttribute>empty());

        // when
        typeInformation.addAttribute(attribute);

        // then
        assertThat(typeInformation.getAttributes(), Matchers.hasSize(1));
        assertThat(typeInformation.getAttributes(), Matchers.hasItem(attribute));
        assertSame(attribute, typeInformation.getAttributes().get(0));
    }
}
