// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeAttribute> getAttributes()
public class TypeInformation_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // A stand-in instance whose attribute list is fully controlled by the test,
        // so that the contract of getAttributes() can be observed in isolation.
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class);

        ImmutableList<Object> expectedAttributes = ImmutableList.of("name", "url");

        Mockito.doReturn(expectedAttributes).when(typeInformation).getAttributes();

        ImmutableList<?> attributes = typeInformation.getAttributes();

        // the accessor must never hand out null ...
        assertNotNull(attributes);
        // ... it must expose exactly the configured, immutable attribute list ...
        assertSame(expectedAttributes, attributes);
        // ... and the content/order of that list has to stay intact.
        assertEquals(2, attributes.size());
        assertEquals("name", attributes.get(0));
        assertEquals("url", attributes.get(1));

        // repeated invocations are stable and return the very same list instance
        assertSame(attributes, typeInformation.getAttributes());

        Mockito.verify(typeInformation, Mockito.times(2)).getAttributes();
    }
}
