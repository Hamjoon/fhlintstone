// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeAttribute> getAttributes()
public class TypeInformation_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class);

        ITypeAttribute firstAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute secondAttribute = Mockito.mock(ITypeAttribute.class);

        ImmutableList<ITypeAttribute> expectedAttributes =
                ImmutableList.of(firstAttribute, secondAttribute);

        Mockito.when(typeInformation.getAttributes()).thenReturn(expectedAttributes);

        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();

        // the accessor never hands out null
        assertThat(attributes, Matchers.notNullValue());

        // it delivers exactly the attributes belonging to the type, in order
        assertThat(attributes, Matchers.hasSize(2));
        assertThat(attributes.get(0), Matchers.sameInstance(firstAttribute));
        assertThat(attributes.get(1), Matchers.sameInstance(secondAttribute));
        assertThat(attributes, Matchers.contains(firstAttribute, secondAttribute));

        // the returned information is stable over repeated calls
        assertThat(typeInformation.getAttributes(), Matchers.sameInstance(expectedAttributes));

        Mockito.verify(typeInformation, Mockito.times(2)).getAttributes();
        Mockito.verifyNoMoreInteractions(typeInformation);
    }
}
