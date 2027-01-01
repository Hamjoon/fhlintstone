// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.Optional;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public ImmutableCollection<IMappedType> determineModelTypes(
//             IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper)
//             throws TypeLocatorException
public class FrameworkTypeLocatorBase_determineModelTypes_5_STest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // FrameworkTypeLocatorBase is an abstract base class, therefore a partial mock is
        // created which delegates the call to the real implementation of determineModelTypes(..).
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // A plain element definition accessor: every collection returning accessor method
        // (e.g. the type reference components) answers with an empty collection by default,
        // so the element definition carries no type reference at all.
        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        // The preferred type mapper does not know any type, i.e. every requested URI would
        // stay unmapped. Since the element has no type reference component, the mapper is
        // never consulted and no model type can be determined.
        int numberOfModelTypes =
                locator.determineModelTypes(element, uri -> Optional.empty()).size();

        assertThat("An element definition without type references has no model types.",
                numberOfModelTypes, Matchers.is(0));
    }
}
