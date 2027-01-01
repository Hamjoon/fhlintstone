package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TypeInformation_addNestedType_6_SDTest {

    @Test
    public void testAddNestedType() {
        // given
        TypeInformation typeInformation = new TypeInformation();
        ITypeInformation nestedType = Mockito.mock(ITypeInformation.class);

        // when
        typeInformation.addNestedType(nestedType);

        // then
        assertThat(typeInformation.getNestedTypes(), Matchers.hasItem(nestedType));
        assertEquals(1, typeInformation.getNestedTypes().size());
        assertSame(nestedType, typeInformation.getNestedTypes().get(0));
    }
}
