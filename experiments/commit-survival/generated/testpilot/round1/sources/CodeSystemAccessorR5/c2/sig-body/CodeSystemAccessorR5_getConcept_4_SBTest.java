// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hamcrest.Matchers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // given a code system that contains two concept definition components
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystem.ConceptDefinitionComponent firstComponent =
                new CodeSystem.ConceptDefinitionComponent().setCode("first").setDisplay("First concept");
        final CodeSystem.ConceptDefinitionComponent secondComponent =
                new CodeSystem.ConceptDefinitionComponent().setCode("second").setDisplay("Second concept");
        codeSystem.addConcept(firstComponent);
        codeSystem.addConcept(secondComponent);

        // the accessors that the cache hands out for the two components
        final IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.same(firstComponent),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(secondComponent),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(secondAccessor);

        final CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(codeSystem, cache);

        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // then every concept component is mapped to its cached accessor, in the original order
        assertNotNull(concepts);
        assertThat(concepts, Matchers.hasSize(2));
        assertSame(firstAccessor, concepts.get(0));
        assertSame(secondAccessor, concepts.get(1));
        assertThat(concepts, Matchers.contains(
                Matchers.sameInstance(firstAccessor),
                Matchers.sameInstance(secondAccessor)));

        // and the cache was asked exactly once per concept component
        Mockito.verify(cache, Mockito.times(2)).getAccessor(Mockito.any(),
                Mockito.eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(firstComponent),
                Mockito.eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(secondComponent),
                Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }
}
