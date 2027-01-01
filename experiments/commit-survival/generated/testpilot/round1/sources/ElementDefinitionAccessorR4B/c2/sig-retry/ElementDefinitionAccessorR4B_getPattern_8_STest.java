// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<ITypeAccessor> getPattern()
public class ElementDefinitionAccessorR4B_getPattern_8_STest {

    @Test
    public void testGetPattern() {
        // given: an element definition that carries no pattern[x] value
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name.family");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // the accessor is created with the cache first and the model element second
        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(accessorCache, elementDefinition);

        // when: the pattern is requested
        Optional<?> pattern = accessor.getPattern();

        // then: a (non null) Optional is returned ...
        assertNotNull("getPattern() must never return null", pattern);
        assertThat(pattern, Matchers.notNullValue());
        assertThat(pattern, Matchers.instanceOf(Optional.class));

        // ... which is empty as long as the element does not define a pattern[x]
        assertFalse("an element without pattern[x] must result in an empty Optional",
                pattern.isPresent());
    }
}
