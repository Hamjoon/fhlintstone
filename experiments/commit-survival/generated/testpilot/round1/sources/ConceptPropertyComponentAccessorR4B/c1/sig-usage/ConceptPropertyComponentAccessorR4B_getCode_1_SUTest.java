// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4B#getCode()}.
 */
public class ConceptPropertyComponentAccessorR4B_getCode_1_SUTest {

    private static final String CODE = "http://example.org/fhir/CodeSystem/example#example-code";

    @Test
    public void testGetCode() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // given: a concept property component that carries a code
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode(CODE);

        final ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(component, cache);

        // when: the code is read through the accessor
        final Optional<String> code = accessor.getCode();

        // then: the configured code is returned wrapped in an optional
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when a code is set", code.isPresent());
        assertThat(code.get(), Matchers.equalTo(CODE));

        // and: a component without any code results in an empty optional
        final ConceptPropertyComponent emptyComponent = new ConceptPropertyComponent();
        final ConceptPropertyComponentAccessorR4B emptyAccessor =
                new ConceptPropertyComponentAccessorR4B(emptyComponent, cache);

        final Optional<String> emptyCode = emptyAccessor.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty when no code is set", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.<String>empty()));
    }
}
