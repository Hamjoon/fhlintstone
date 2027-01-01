// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.IdentityHashMap;
import java.util.Map;

import de.fhlintstone.accessors.IAccessorCache;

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

        // given: a mocked cache handing out a mocked accessor for every requested component
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final Map<Object, Object> accessorsByComponent = new IdentityHashMap<Object, Object>();

        Mockito.doAnswer(new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Object[] arguments = invocation.getArguments();
                Object component = arguments[0];
                Class<?> accessorType = (Class<?>) arguments[1];

                Object accessor = accessorsByComponent.get(component);
                if (accessor == null) {
                    accessor = Mockito.mock(accessorType);
                    accessorsByComponent.put(component, accessor);
                }
                return accessor;
            }
        }).when(cache).getAccessor(Mockito.any(), Mockito.any());

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        // when: the concepts are requested through the accessor
        ImmutableList<?> result = accessor.getConcept();

        // then: every concept component is mapped to its cached accessor, in order
        assertNotNull("The returned concept list must not be null", result);
        assertThat(result, Matchers.hasSize(2));
        assertSame("First component must be resolved through the cache",
                accessorsByComponent.get(firstComponent), result.get(0));
        assertSame("Second component must be resolved through the cache",
                accessorsByComponent.get(secondComponent), result.get(1));

        // and: an empty code system yields an empty (but never null) result
        CodeSystem emptyCodeSystem = new CodeSystem();
        CodeSystemAccessorR4B emptyAccessor = new CodeSystemAccessorR4B(cache, emptyCodeSystem);

        ImmutableList<?> emptyResult = emptyAccessor.getConcept();
        assertNotNull("The returned concept list must not be null", emptyResult);
        assertThat(emptyResult, Matchers.empty());
    }
}
