// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IConceptDefinitionComponentAccessor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
// @Override
//     public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
//         return this.codeSystem.getConcept().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptDefinitionComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class CodeSystemAccessorR4B_getConcept_4_SBTest {

    @Test
    public void testGetConcept() {
        // given: a code system holding two concept definition components
        CodeSystem codeSystem = new CodeSystem();

        CodeSystem.ConceptDefinitionComponent firstComponent = new CodeSystem.ConceptDefinitionComponent();
        firstComponent.setCode("first-concept");
        codeSystem.addConcept(firstComponent);

        CodeSystem.ConceptDefinitionComponent secondComponent = new CodeSystem.ConceptDefinitionComponent();
        secondComponent.setCode("second-concept");
        codeSystem.addConcept(secondComponent);

        // given: a mocked cache handing out mocked accessors for every component
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.doReturn(firstAccessor).when(cache)
                .getAccessor(Mockito.same(firstComponent),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class));
        Mockito.doReturn(secondAccessor).when(cache)
                .getAccessor(Mockito.same(secondComponent),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class));

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        // when: the concepts are requested through the accessor
        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();

        // then: every concept component is mapped to its cached accessor, in order
        assertNotNull("The returned concept list must not be null", result);
        assertThat(result, Matchers.hasSize(2));
        assertSame("First component must be resolved through the cache",
                firstAccessor, result.get(0));
        assertSame("Second component must be resolved through the cache",
                secondAccessor, result.get(1));

        // and: an empty code system yields an empty (but never null) result
        CodeSystem emptyCodeSystem = new CodeSystem();
        CodeSystemAccessorR4B emptyAccessor = new CodeSystemAccessorR4B(cache, emptyCodeSystem);
        assertThat(emptyAccessor.getConcept(), Matchers.empty());
    }
}
