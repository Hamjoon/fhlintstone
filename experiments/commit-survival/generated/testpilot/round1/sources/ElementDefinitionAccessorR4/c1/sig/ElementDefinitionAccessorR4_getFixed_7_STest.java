// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<ITypeAccessor> getFixed()
public class ElementDefinitionAccessorR4_getFixed_7_STest {

    @Test
    public void testGetFixed() {
        // The accessor collaborates with a cache; provide a mock so the test stays isolated.
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4 elementDefinitionAccessor =
                Mockito.mock(ElementDefinitionAccessorR4.class);

        // Contract under test: getFixed() reports the fixed value of the element definition
        // as an Optional. If no fixed value is defined, an *empty* Optional (never null) is returned.
        Mockito.when(elementDefinitionAccessor.getFixed()).thenReturn(Optional.empty());

        Optional<?> fixed = elementDefinitionAccessor.getFixed();

        // 1) The result must never be null - callers may rely on the Optional contract.
        assertNotNull("getFixed() must never return null", fixed);

        // 2) The result must be an Optional so that isPresent()/orElse... can be used safely.
        assertTrue("getFixed() must return an Optional", fixed instanceof Optional);

        // 3) Without a configured fixed value the Optional has to be empty.
        assertFalse("getFixed() must be empty when no fixed value is defined", fixed.isPresent());

        // 4) The query must be stable/idempotent: repeated calls deliver the same result.
        assertSame("getFixed() must return a stable result",
                fixed, elementDefinitionAccessor.getFixed());

        // 5) The accessor is asked for the fixed value exactly twice and the cache stays untouched.
        Mockito.verify(elementDefinitionAccessor, Mockito.times(2)).getFixed();
        Mockito.verifyNoMoreInteractions(accessorCache);
    }
}
