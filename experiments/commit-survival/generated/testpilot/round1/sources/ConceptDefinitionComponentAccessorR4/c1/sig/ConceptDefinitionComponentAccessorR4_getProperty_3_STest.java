// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR4_getProperty_3_STest {

    @Test
    public void testGetProperty() {
        // Arrange: a ConceptDefinitionComponentAccessorR4 whose property components are known.
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);

        IConceptPropertyComponentAccessor firstProperty =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondProperty =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        List<IConceptPropertyComponentAccessor> expectedProperties =
                Arrays.asList(firstProperty, secondProperty);

        Mockito.when(accessor.getProperty())
                .thenReturn(com.google.common.collect.ImmutableList.copyOf(expectedProperties));

        // Act
        List<IConceptPropertyComponentAccessor> actualProperties = accessor.getProperty();

        // Assert
        assertNotNull("getProperty() must never return null", actualProperties);
        assertThat(actualProperties, Matchers.hasSize(2));
        assertThat(actualProperties, Matchers.contains(firstProperty, secondProperty));
        assertSame("first property accessor must be passed through unchanged",
                firstProperty, actualProperties.get(0));
        assertSame("second property accessor must be passed through unchanged",
                secondProperty, actualProperties.get(1));

        Mockito.verify(accessor, Mockito.times(1)).getProperty();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
