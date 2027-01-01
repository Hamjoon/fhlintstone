// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptSetComponentAccessorR4_getSystem_4_SUTest {

    @Test
    public void testGetSystem() {
        // given
        final String expectedSystem = "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";

        ConceptSetComponentAccessorR4 accessor = Mockito.mock(ConceptSetComponentAccessorR4.class);
        Mockito.when(accessor.getSystem()).thenReturn(Optional.of(expectedSystem));

        // when
        Optional<String> system = accessor.getSystem();

        // then
        assertThat("getSystem() must return a non-null Optional", system, Matchers.notNullValue());
        assertThat("the returned Optional must hold a value", system.isPresent(), Matchers.is(true));
        assertEquals(expectedSystem, system.get());

        Mockito.verify(accessor, Mockito.times(1)).getSystem();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
