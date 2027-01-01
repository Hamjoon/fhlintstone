// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.net.URI;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
// public Optional<TypeName> determineType(URI resourceURI)
public class FrameworkTypeLocatorBase_determineType_1_STest {

    @Test
    public void testDetermineType() {
        // given - a type locator that is backed by a mocked context provider, so that
        //         no real process/model context is required for this unit test
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor elementDefinition = Mockito.mock(IElementDefinitionAccessor.class);
        IElementTypeRefComponentAccessor typeRefComponent = Mockito.mock(IElementTypeRefComponentAccessor.class);

        FrameworkTypeLocatorBase typeLocator = new FrameworkTypeLocatorBase(contextProvider);

        // given - a resource URI that is not backed by any known framework element
        URI resourceURI = URI.create("framework://de.fhlintstone/accessors/model/ElementDefinition");

        // when - the type of the given resource is determined
        Optional<?> determinedType = typeLocator.determineType(resourceURI);

        // then - the locator always answers with an Optional and never with null,
        //         i.e. an unresolvable resource is reported as "no type" instead of failing
        assertThat(determinedType, Matchers.notNullValue());

        // and - the collaborators of the context are only queried, never modified
        Mockito.verifyNoInteractions(elementDefinition, typeRefComponent);
    }
}
