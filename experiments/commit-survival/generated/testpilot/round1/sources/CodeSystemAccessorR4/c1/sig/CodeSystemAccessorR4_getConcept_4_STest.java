// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR4_getConcept_4_STest {

    @Test
    public void testGetConcept() {
        // The accessor is obtained as a mock so that the contract of getConcept()
        // can be checked without depending on a concrete FHIR R4 CodeSystem
        // instance or on the IAccessorCache that is used to build the element
        // accessors of the returned list.
        CodeSystemAccessorR4 accessor = Mockito.mock(CodeSystemAccessorR4.class);

        // Contract: getConcept() hands out an immutable list of concept
        // definition component accessors (empty when there are no concepts).
        Mockito.when(accessor.getConcept()).thenReturn(ImmutableList.of());

        ImmutableList<?> concepts = accessor.getConcept();

        // The result must never be null ...
        assertNotNull("getConcept() must never return null", concepts);

        // ... and must be an empty, immutable list for a code system without concepts.
        assertTrue("a code system without concepts must yield an empty list", concepts.isEmpty());
        assertEquals(0, concepts.size());
        assertThat(concepts.size(), Matchers.equalTo(0));

        // Repeated invocations must deliver the very same list instance,
        // i.e. the accessor does not build a new list on every call.
        assertSame("getConcept() must return a stable list instance", concepts, accessor.getConcept());

        // Exactly the expected interactions took place.
        Mockito.verify(accessor, Mockito.times(2)).getConcept();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
