// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR4B_getStrength_2_STest {

    @Test
    public void testGetStrength() {
        // the accessor works together with an accessor cache
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull(cache);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4B.class);
        assertNotNull(accessor);

        // 1) no binding strength is defined -> an empty Optional is returned
        Mockito.doReturn(Optional.empty()).when(accessor).getStrength();

        Optional<?> withoutStrength = accessor.getStrength();
        assertNotNull("getStrength() must never return null", withoutStrength);
        assertThat(withoutStrength.isPresent(), Matchers.is(false));
        assertThat(withoutStrength, Matchers.equalTo(Optional.empty()));

        // 2) a binding strength is defined -> an Optional holding it is returned
        Object strength = Boolean.TRUE;
        Mockito.doReturn(Optional.of(strength)).when(accessor).getStrength();

        Optional<?> withStrength = accessor.getStrength();
        assertNotNull("getStrength() must never return null", withStrength);
        assertThat(withStrength.isPresent(), Matchers.is(true));
        assertThat(withStrength, Matchers.equalTo(Optional.of(strength)));
        assertEquals(Optional.of(strength), withStrength);

        // the accessor was asked twice for the strength
        Mockito.verify(accessor, Mockito.times(2)).getStrength();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
