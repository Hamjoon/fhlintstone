// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.hl7.fhir.r4b.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<Integer> getMin()
public class ElementDefinitionAccessorR4B_getMin_3_STest {

    @Test
    public void testGetMin() {
        // given a FHIR element definition that declares a minimum cardinality of 3
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(3);

        // the accessor is built on top of the element definition and the accessor cache
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(elementDefinition, accessorCache);

        // when the minimum is requested
        Optional<Integer> min = accessor.getMin();

        // then the declared minimum is returned wrapped in an Optional
        assertThat(min, Matchers.notNullValue());
        assertThat(min.isPresent(), Matchers.is(true));
        assertThat(min.get(), Matchers.is(3));
        assertThat(min, Matchers.equalTo(Optional.of(3)));
    }
}
