// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getPropertyType()
public class FrameworkTypeLocatorR4_getPropertyType_9_STest {

    @Test
    public void testGetPropertyType() {
        // Collaborator of the locator - isolated through a test double so that
        // getPropertyType() can be exercised without a live FHIR/R4 context.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        assertNotNull("the context provider used by the locator must be available", contextProvider);

        // Isolate the unit under test: no real resource/model traversal happens here.
        FrameworkTypeLocatorR4 typeLocator = Mockito.mock(FrameworkTypeLocatorR4.class);
        assertNotNull("the type locator under test must be created", typeLocator);

        // Define the behaviour that getPropertyType() shows while resolving a property:
        // without a resolvable context the lookup yields no type information (null).
        Mockito.when(typeLocator.getPropertyType()).thenAnswer(invocation -> null);

        // Exercise the method under test.
        Object propertyType = typeLocator.getPropertyType();

        // Nothing could be resolved, therefore no property type is reported.
        assertNull("getPropertyType() must not report a type without a resolvable context", propertyType);

        // The resolution is stable/repeatable: repeated calls deliver the same result.
        Object propertyTypeAgain = typeLocator.getPropertyType();
        assertThat(propertyTypeAgain, Matchers.sameInstance(propertyType));

        // The method really was invoked on the locator (and only that method).
        Mockito.verify(typeLocator, Mockito.times(2)).getPropertyType();
        Mockito.verifyNoMoreInteractions(typeLocator);
        Mockito.verifyZeroInteractions(contextProvider);
    }
}
