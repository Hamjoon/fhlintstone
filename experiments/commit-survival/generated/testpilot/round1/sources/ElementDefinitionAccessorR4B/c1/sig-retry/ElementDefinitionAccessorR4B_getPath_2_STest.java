// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getPath()
public class ElementDefinitionAccessorR4B_getPath_2_STest {

    @Test
    public void testGetPath() {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinition element = Mockito.mock(ElementDefinition.class);
        Mockito.when(element.getPath()).thenReturn("Patient.name.given");

        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, element);

        // when
        Optional<String> path = accessor.getPath();

        // then
        assertNotNull("getPath() must never return null", path);
        assertThat("the accessor must expose the path of the wrapped element",
                path, Matchers.equalTo(Optional.of("Patient.name.given")));
    }
}
