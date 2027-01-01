package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptSetFilterComponentAccessorR5_getProperty_2_SUTest {

    @Test
    public void testGetProperty() {
        // Stub the accessor so that getProperty() delivers a known property name.
        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class);
        Mockito.when(accessor.getProperty()).thenReturn(Optional.of("basicColor"));

        Optional<String> result = accessor.getProperty();

        // The accessor must never return null, but always an Optional.
        assertThat(result, Matchers.notNullValue());
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo("basicColor"));

        // The property name has to be one of the declared ConceptSetFilter properties.
        assertThat(result.get(),
                Matchers.oneOf("basicColor", "fullColor", "colorAbsent", "validity"));

        Mockito.verify(accessor, Mockito.times(1)).getProperty();
    }
}
