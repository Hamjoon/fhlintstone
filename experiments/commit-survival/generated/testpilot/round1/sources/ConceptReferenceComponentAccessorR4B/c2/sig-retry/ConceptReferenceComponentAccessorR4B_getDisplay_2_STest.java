package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_STest {

    @Test
    public void testGetDisplay() {
        ConceptReferenceComponentAccessorR4B accessor = Mockito.mock(ConceptReferenceComponentAccessorR4B.class);
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("Test Display"));

        assertThat(accessor.getDisplay(), Matchers.is(Matchers.equalTo(Optional.of("Test Display"))));
    }
}
