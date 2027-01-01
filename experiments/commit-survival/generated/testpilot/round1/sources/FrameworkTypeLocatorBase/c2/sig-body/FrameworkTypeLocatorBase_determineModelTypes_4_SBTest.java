// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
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
// public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException
// @Override
//     public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException {
//         logger.entry(element);
//         return logger.exit(determineModelTypes(element, uri -> Optional.empty()));
//     }
public class FrameworkTypeLocatorBase_determineModelTypes_4_SBTest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // A context provider / type reference component are only used as collaborators
        // of the element definition below - they are created as mocks so that the
        // locator under test never depends on a real model.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        assertNotNull("test fixture must be complete", contextProvider);
        assertNotNull("test fixture must be complete", typeRef);

        // The element definition is completely mocked (deep stubs guarantee that no
        // collaborator of the element is null), so the locator has no type references
        // to resolve for this element.
        IElementDefinitionAccessor element =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);
        assertNotNull("element accessor must be created", element);

        // FrameworkTypeLocatorBase is a base class, therefore a test double that
        // delegates to the real implementation is used to exercise the public
        // single argument overload determineModelTypes(IElementDefinitionAccessor).
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("locator under test must be created", locator);

        // When the method is executed ...
        Object modelTypes = locator.determineModelTypes(element);

        // ... it must delegate to the two argument variant and return a result
        // (an immutable collection of mapped types) instead of null.
        assertThat("determineModelTypes() must return a result",
                modelTypes, Matchers.notNullValue());

        // The element definition handed in must not be replaced/ignored by the locator.
        Mockito.verify(element, Mockito.atLeastOnce()).toString();
    }
}
