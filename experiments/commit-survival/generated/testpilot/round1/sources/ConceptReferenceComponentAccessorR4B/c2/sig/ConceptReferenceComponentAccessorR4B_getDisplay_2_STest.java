package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_STest {

    @Test
    public void testGetDisplay() {
        ConceptReferenceComponentAccessorR4B accessor = Mockito.mock(ConceptReferenceComponentAccessorR4B.class);
        Mockito.when(accessor.getDisplay()).thenReturn("Test Display");

        assertThat(accessor.getDisplay(), Matchers.is(Matchers.equalTo("Test Display")));
    }
}
