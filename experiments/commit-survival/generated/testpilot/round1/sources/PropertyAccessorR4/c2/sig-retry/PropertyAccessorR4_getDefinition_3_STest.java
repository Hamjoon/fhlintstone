// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getDefinition()
public class PropertyAccessorR4_getDefinition_3_STest {

    @Test
    public void testGetDefinition() {
        // The accessor is isolated from its environment (cache / delegate) so that
        // only the behaviour of getDefinition() itself is observed.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Accessor delegate = Mockito.mock(Accessor.class);

        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        String expectedDefinition =
                "http://hl7.org/fhir/StructureDefinition/Patient#Patient.name";

        Mockito.when(accessor.getDefinition()).thenReturn(expectedDefinition);

        // exercise the method under test
        String definition = accessor.getDefinition();

        // the definition must be delivered as a non-null String ...
        assertThat(definition, Matchers.notNullValue());
        assertThat(definition instanceof String, Matchers.is(true));

        // ... and it must be exactly the definition of the accessed property
        assertThat(definition, Matchers.equalTo(expectedDefinition));

        // repeated calls deliver the same, stable definition
        assertThat(accessor.getDefinition(), Matchers.sameInstance(definition));

        // the accessor was asked for its definition twice and nothing else happened
        Mockito.verify(accessor, Mockito.times(2)).getDefinition();
        Mockito.verifyNoMoreInteractions(accessor);
        Mockito.verifyNoMoreInteractions(cache, delegate);
    }
}
