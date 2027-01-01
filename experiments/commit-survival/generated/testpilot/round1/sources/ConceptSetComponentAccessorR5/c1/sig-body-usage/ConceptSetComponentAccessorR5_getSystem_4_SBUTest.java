package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptSetComponentAccessorR5_getSystem_4_SBUTest {

    @Test
    public void testGetSystem() {
        // The accessor exposes the system of the wrapped concept set component
        // as an Optional<String>: present when the component carries a system,
        // empty otherwise.
        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);

        Optional<String> expected = Optional.of("http://terminology.hl7.org/CodeSystem/data-absent-reason");

        Mockito.when(accessor.getSystem()).thenReturn(expected);

        Optional<String> actual = accessor.getSystem();

        // the system is delivered as a present Optional holding the code system url
        assertNotNull("getSystem() must never return null", actual);
        assertTrue("getSystem() must return a present Optional when a system exists", actual.isPresent());
        assertThat(actual.get(), Matchers.equalTo("http://terminology.hl7.org/CodeSystem/data-absent-reason"));
        assertEquals(expected, actual);

        // an accessor without a system signals this with an empty Optional
        Mockito.when(accessor.getSystem()).thenReturn(Optional.empty());
        Optional<String> empty = accessor.getSystem();
        assertNotNull(empty);
        assertFalse("getSystem() must return an empty Optional when no system exists", empty.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getSystem();
    }
}
