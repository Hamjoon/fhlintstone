package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ConceptPropertyComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptPropertyComponentAccessorR4B_getCode_1_STest {

    @Test
    public void testGetCode() {
        // given: a concept property component carrying a code
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode("code-1");

        // the accessor only needs the cache for lazy navigation, so a stub is sufficient here
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(component, cache);

        // when / then: the code of the wrapped component is exposed as an Optional
        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("the code must be present", code.isPresent());
        assertEquals("code-1", code.get());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of("code-1")));
    }
}
