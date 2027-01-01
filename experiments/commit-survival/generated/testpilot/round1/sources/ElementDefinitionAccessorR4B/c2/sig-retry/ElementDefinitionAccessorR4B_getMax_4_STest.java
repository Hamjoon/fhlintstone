package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class ElementDefinitionAccessorR4B_getMax_4_STest {

    @Test
    public void testGetMax() {
        // given: an ElementDefinition that carries a cardinality value
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax("1");

        IAccessorCache cache = mock(IAccessorCache.class);

        // the accessor's constructor expects the cache first and the
        // element definition second
        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(cache, elementDefinition);

        // when
        Optional<String> max = accessor.getMax();

        // then
        assertNotNull("getMax() must never return null", max);
        assertTrue("getMax() must be present for an element with a max value", max.isPresent());
        assertThat(max.get(), equalTo("1"));
    }
}
