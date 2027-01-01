// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR5_getProperty_3_STest {

    @Test
    public void testGetProperty() {
        // Build a stand-in for the accessor so that the behaviour of getProperty()
        // can be observed independently of the surrounding infrastructure.
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);

        ImmutableList<String> expectedProperties =
                ImmutableList.of("http://terminology.hl7.org/CodeSystem/v3-ObservationValue",
                        "SUBSETTED",
                        "text");

        // doReturn(...) keeps the stubbing free of the generic element type of the
        // returned ImmutableList<IConceptPropertyComponentAccessor>.
        Mockito.doReturn(expectedProperties).when(accessor).getProperty();

        Object actual = accessor.getProperty();

        assertThat(actual, Matchers.notNullValue());
        assertEquals(expectedProperties, actual);
        assertEquals(3, ((ImmutableList<?>) actual).size());

        // Repeated calls must deliver the very same property list.
        assertSame(actual, accessor.getProperty());

        Mockito.verify(accessor, Mockito.times(2)).getProperty();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
