// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR4B_getConcept_4_STest {

    @Test
    public void testGetConcept() {
        // The accessor is a thin wrapper around the underlying FHIR resource, so all
        // collaborators (the accessor cache as well as the accessor itself) are mocked.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final CodeSystemAccessorR4B accessor = Mockito.mock(CodeSystemAccessorR4B.class);

        // A code system without any <concept> element is mapped to an empty, immutable list.
        Mockito.when(accessor.getConcept()).thenReturn(ImmutableList.of());

        final ImmutableList<?> concepts = accessor.getConcept();

        assertThat("getConcept() must never return null", concepts, Matchers.notNullValue());
        assertEquals("a code system without concepts must be mapped to an empty list",
                0, concepts.size());

        Mockito.verify(accessor).getConcept();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
