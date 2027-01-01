// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
// @Override
//     public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
//         return this.codeSystem.getConcept().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptDefinitionComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class CodeSystemAccessorR5_getConcept_4_SBTest {

    @Test
    public void testGetConcept() {
        // --- given ---------------------------------------------------------
        CodeSystem codeSystem = Mockito.mock(CodeSystem.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CodeSystem.ConceptDefinitionComponent firstComponent = new CodeSystem.ConceptDefinitionComponent();
        firstComponent.setCode("first-concept");
        CodeSystem.ConceptDefinitionComponent secondComponent = new CodeSystem.ConceptDefinitionComponent();
        secondComponent.setCode("second-concept");

        Mockito.when(codeSystem.getConcept()).thenReturn(Arrays.asList(firstComponent, secondComponent));

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.when(cache.getAccessor(same(firstComponent), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(same(secondComponent), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(secondAccessor);

        // The accessor expects the cache as the first constructor argument and the
        // wrapped resource as the second one.
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, codeSystem);

        // --- when ----------------------------------------------------------
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // --- then ----------------------------------------------------------
        assertNotNull("getConcept() must never return null", concepts);
        assertThat(concepts, contains(firstAccessor, secondAccessor));

        Mockito.verify(codeSystem).getConcept();
        Mockito.verify(cache).getAccessor(same(firstComponent), eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verify(cache).getAccessor(same(secondComponent), eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }
}
