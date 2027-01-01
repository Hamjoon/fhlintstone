// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        // --- arrange -------------------------------------------------------------
        CodeSystem.ConceptDefinitionComponent firstComponent =
                new CodeSystem.ConceptDefinitionComponent();
        firstComponent.setCode("first-concept");

        CodeSystem.ConceptDefinitionComponent secondComponent =
                new CodeSystem.ConceptDefinitionComponent();
        secondComponent.setCode("second-concept");

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(firstComponent);
        codeSystem.addConcept(secondComponent);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstComponent, IConceptDefinitionComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondComponent, IConceptDefinitionComponentAccessor.class))
                .thenReturn(secondAccessor);

        // The constructor of CodeSystemAccessorR4B takes the cache first and the
        // wrapped resource second: CodeSystemAccessorR4B(IAccessorCache, CodeSystem).
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        // --- act -----------------------------------------------------------------
        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();

        // --- assert --------------------------------------------------------------
        assertNotNull("getConcept() must never return null", result);
        assertThat("every concept component must be mapped to an accessor",
                result, Matchers.hasSize(2));
        assertSame("first component must be resolved through the cache",
                firstAccessor, result.get(0));
        assertSame("second component must be resolved through the cache",
                secondAccessor, result.get(1));

        Mockito.verify(cache).getAccessor(firstComponent, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondComponent, IConceptDefinitionComponentAccessor.class);
    }
}
