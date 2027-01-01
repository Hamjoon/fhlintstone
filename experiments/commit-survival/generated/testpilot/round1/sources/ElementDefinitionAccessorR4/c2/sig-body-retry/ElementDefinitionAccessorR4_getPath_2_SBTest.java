// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getPath()
// @Override
//     public Optional<String> getPath() {
//         if (this.elementDefinition.hasPath()) {
//             return Optional.of(this.elementDefinition.getPath());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getPath_2_SBTest {

    @Test
    public void testGetPath() {
        // --- case 1: the wrapped ElementDefinition does have a path ---
        IAccessorCache cacheWithPath = Mockito.mock(IAccessorCache.class);

        ElementDefinition withPath = Mockito.mock(ElementDefinition.class);
        Mockito.when(withPath.hasPath()).thenReturn(true);
        Mockito.when(withPath.getPath()).thenReturn("ClinicalImpression.protocol");

        ElementDefinitionAccessorR4 accessorWithPath = new ElementDefinitionAccessorR4(cacheWithPath, withPath);

        Optional<String> resultWithPath = accessorWithPath.getPath();

        assertNotNull("getPath() must never return null", resultWithPath);
        assertTrue("a present path must be wrapped in an Optional", resultWithPath.isPresent());
        assertEquals("the wrapped path value must be passed through unchanged",
                "ClinicalImpression.protocol", resultWithPath.get());

        // --- case 2: the wrapped ElementDefinition has no path ---
        IAccessorCache cacheWithoutPath = Mockito.mock(IAccessorCache.class);

        ElementDefinition withoutPath = Mockito.mock(ElementDefinition.class);
        Mockito.when(withoutPath.hasPath()).thenReturn(false);

        ElementDefinitionAccessorR4 accessorWithoutPath = new ElementDefinitionAccessorR4(cacheWithoutPath, withoutPath);

        Optional<String> resultWithoutPath = accessorWithoutPath.getPath();

        assertNotNull("getPath() must never return null", resultWithoutPath);
        assertFalse("an absent path must be reported as Optional.empty()", resultWithoutPath.isPresent());
        assertThat(resultWithoutPath, Matchers.is(Optional.empty()));
        Mockito.verify(withoutPath, Mockito.never()).getPath();
    }
}
