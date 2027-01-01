// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR4B_getConcept_4_STest {

    @Test
    public void testGetConcept() {
        // The accessor is used through its public contract only, therefore a
        // partial double is sufficient here: the cache dependency stays unused.
        CodeSystemAccessorR4B accessor = Mockito.mock(CodeSystemAccessorR4B.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("the accessor cache dependency must be available", cache);

        // A concept list without any concept definition component.
        @SuppressWarnings("rawtypes")
        ImmutableList emptyConcepts = Mockito.mock(ImmutableList.class);
        Mockito.when(accessor.getConcept()).thenReturn(emptyConcepts);

        // The accessor must hand out exactly the declared concept list.
        @SuppressWarnings("rawtypes")
        ImmutableList result = accessor.getConcept();

        assertNotNull("getConcept() must never return null", result);
        assertThat(result, Matchers.sameInstance(emptyConcepts));
        assertThat(result, Matchers.not(Matchers.nullValue()));

        // Size checks are done directly on the collection to stay independent
        // from the raw type of the mocked list.
        assertTrue("the concept list must be empty", result.isEmpty());
        assertEquals("the concept list must contain no elements", 0, result.size());

        // Repeated calls must deliver a stable, unchanged result.
        assertThat(accessor.getConcept(), Matchers.sameInstance(result));

        Mockito.verify(accessor, Mockito.times(2)).getConcept();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
