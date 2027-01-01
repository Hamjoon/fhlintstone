package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Optional;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_STest {

    @Test
    public void testGetDisplay() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptReferenceComponentAccessorR4 accessor = new ConceptReferenceComponentAccessorR4(cache);

        Optional<String> display = accessor.getDisplay();

        assertThat(display, Matchers.notNullValue());
    }
}
