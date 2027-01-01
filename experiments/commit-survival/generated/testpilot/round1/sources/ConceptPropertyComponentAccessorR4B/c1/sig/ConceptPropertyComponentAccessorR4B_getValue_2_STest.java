// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ConceptPropertyComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B
// public Optional<ITypeAccessor> getValue()
public class ConceptPropertyComponentAccessorR4B_getValue_2_STest {

    @Test
    public void testGetValue() {
        // a ConceptPropertyComponent that carries no value[x] at all
        ConceptPropertyComponent component = Mockito.mock(ConceptPropertyComponent.class);
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(component, accessorCache);

        Optional<?> value = accessor.getValue();

        // getValue() must never return null, it signals "nothing bound" with an empty Optional
        assertNotNull("getValue() must always return an Optional", value);
        assertFalse("getValue() must be empty while no value[x] is set", value.isPresent());
        assertEquals(Optional.empty(), value);

        // the accessor reads the value[x] slot of the wrapped component
        Mockito.verify(component, Mockito.atLeastOnce()).getValue();
        Mockito.verifyNoMoreInteractions(accessorCache);
    }
}
