// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystemCodeStringType;
import org.hl7.fhir.r4.model.Concept;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
// @Override
//     public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
//         return this.concept.getProperty().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptPropertyComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptDefinitionComponentAccessorR4_getProperty_3_SBTest {

    @Test
    public void testGetProperty() {
        // --- build a concept holding two property components -------------------
        Concept concept = new Concept();

        Concept.PropertyComponent firstComponent = new Concept.PropertyComponent();
        firstComponent.setValue(new CodeSystemCodeStringType(
                "http://terminology.hl7.org/CodeSystem/v3-ActCode", "IS"));

        Concept.PropertyComponent secondComponent = new Concept.PropertyComponent();
        secondComponent.setValue(new CodeSystemCodeStringType(
                "http://terminology.hl7.org/CodeSystem/v3-ActCode", "NO"));

        concept.addProperty(firstComponent);
        concept.addProperty(secondComponent);

        // --- the cache hands out one shared property accessor ------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IConceptPropertyComponentAccessor cachedAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(),
                        Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(cachedAccessor);

        // --- accessor under test -----------------------------------------------
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.spy(new ConceptDefinitionComponentAccessorR4(concept));
        Mockito.doReturn(cache).when(accessor).getCache();

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        // --- every property component is mapped through the cache --------------
        assertNotNull("getProperty() must never return null", result);
        assertThat("one accessor per property component", result, Matchers.hasSize(2));
        assertThat(result.get(0), Matchers.sameInstance(cachedAccessor));
        assertThat(result.get(1), Matchers.sameInstance(cachedAccessor));

        // --- the cache is consulted once per component -------------------------
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class));

        // --- a concept without properties yields an empty list -----------------
        Concept emptyConcept = new Concept();
        ConceptDefinitionComponentAccessorR4 emptyAccessor =
                Mockito.spy(new ConceptDefinitionComponentAccessorR4(emptyConcept));
        Mockito.doReturn(cache).when(emptyAccessor).getCache();

        ImmutableList<IConceptPropertyComponentAccessor> emptyResult = emptyAccessor.getProperty();

        assertNotNull("getProperty() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.empty());
    }
}
