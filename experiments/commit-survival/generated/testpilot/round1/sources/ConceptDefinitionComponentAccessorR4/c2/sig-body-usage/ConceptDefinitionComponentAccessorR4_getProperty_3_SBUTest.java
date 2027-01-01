package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4_getProperty_3_SBUTest {

    @Test
    public void testGetProperty() throws Exception {
        // given: a concept carrying two concept properties
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setCode("color-concept");

        CodeSystem.ConceptPropertyComponent hueProperty = new CodeSystem.ConceptPropertyComponent();
        hueProperty.setCode("hue");
        CodeSystem.ConceptPropertyComponent saturationProperty = new CodeSystem.ConceptPropertyComponent();
        saturationProperty.setCode("saturation");

        concept.addProperty(hueProperty);
        concept.addProperty(saturationProperty);

        // the cache hands out one accessor per concept property component
        IConceptPropertyComponentAccessor hueAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor saturationAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);

        Mockito.when(cache.getAccessor(hueProperty, IConceptPropertyComponentAccessor.class)).thenReturn(hueAccessor);
        Mockito.when(cache.getAccessor(saturationProperty, IConceptPropertyComponentAccessor.class)).thenReturn(saturationAccessor);

        ConceptDefinitionComponentAccessorR4 accessorUnderTest = new ConceptDefinitionComponentAccessorR4(cache, concept);

        // when
        ImmutableList<IConceptPropertyComponentAccessor> result = accessorUnderTest.getProperty();

        // then: every concept property is mapped to its accessor, in document order
        assertNotNull("getProperty() must never return null", result);
        assertEquals("one accessor per concept property is expected", 2, result.size());
        assertThat(result, Matchers.contains(hueAccessor, saturationAccessor));
        assertSame(hueAccessor, result.get(0));
        assertSame(saturationAccessor, result.get(1));

        Mockito.verify(cache).getAccessor(hueProperty, IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache).getAccessor(saturationProperty, IConceptPropertyComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
