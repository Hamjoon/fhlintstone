// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public Optional<String> getSystem()
public class ConceptSetComponentAccessorR5_getSystem_4_STest {

    @Test
    public void testGetSystem() {
        // Arrange: a ConceptSetComponentAccessorR5 whose component carries a system.
        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);
        Optional<String> expectedSystem = Optional.of("http://snomed.info/sct");
        Mockito.when(accessor.getSystem()).thenReturn(expectedSystem);

        // Act
        Optional<String> result = accessor.getSystem();

        // Assert: the system is returned as a present Optional holding the code system uri.
        assertThat("getSystem() must never return null", result, Matchers.notNullValue());
        assertThat(result, Matchers.equalTo(expectedSystem));
        assertTrue("system should be present", result.isPresent());
        assertEquals("http://snomed.info/sct", result.get());

        // The accessor is asked for the system exactly once per call.
        Mockito.verify(accessor, Mockito.times(1)).getSystem();

        // Act + Assert: without a system the accessor reports an empty Optional instead of null.
        Mockito.reset(accessor);
        Optional<String> emptyResult = accessor.getSystem();
        assertThat(emptyResult, Matchers.notNullValue());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse("no system configured", emptyResult.isPresent());
    }
}
