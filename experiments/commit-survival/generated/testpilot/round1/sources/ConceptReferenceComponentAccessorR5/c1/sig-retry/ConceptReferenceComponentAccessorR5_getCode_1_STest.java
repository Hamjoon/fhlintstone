package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptReferenceComponentAccessorR5_getCode_1_STest {

    @Test
    public void testGetCode() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        org.hl7.fhir.r5.model.ConceptReference.Component component =
                Mockito.mock(org.hl7.fhir.r5.model.ConceptReference.Component.class);
        Mockito.when(component.getId()).thenReturn("concept-code");

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(cache, component);

        // Act
        Optional<String> code = accessor.getCode();

        // Assert
        assertThat(code, Matchers.notNullValue());
        assertThat(code.isPresent(), Matchers.is(true));
        assertThat(code.get(), Matchers.equalTo("concept-code"));
    }
}
