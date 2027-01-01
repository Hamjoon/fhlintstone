package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import java.util.Optional;

public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_STest {

    @Test
    public void testGetDisplay() {
        ConceptDefinitionComponent component = Mockito.mock(ConceptDefinitionComponent.class);
        Mockito.when(component.getDisplay()).thenReturn("Test Display");

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(component);

        Optional<String> result = accessor.getDisplay();

        assertThat(result, Matchers.is(Optional.of("Test Display")));
    }
}
