// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.List;

import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
// @Override
//     public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
//         return this.codeSystem.getConcept().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptDefinitionComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class CodeSystemAccessorR4_getConcept_4_SBTest {

    @Test
    public void testGetConcept() {
        // given: a code system holding two concept definition components
        CodeSystem codeSystem = new CodeSystem();

        ConceptDefinitionComponent firstComponent = new ConceptDefinitionComponent();
        firstComponent.setCode("A");
        firstComponent.setDisplay("First concept");

        ConceptDefinitionComponent secondComponent = new ConceptDefinitionComponent();
        secondComponent.setCode("B");
        secondComponent.setDisplay("Second concept");

        codeSystem.addConcept(firstComponent);
        codeSystem.addConcept(secondComponent);

        // given: a mocked accessor cache handing out mocked component accessors
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.doAnswer(invocation -> {
            Object component = invocation.getArgument(0);
            if (component == firstComponent) {
                return firstAccessor;
            }
            if (component == secondComponent) {
                return secondAccessor;
            }
            return null;
        }).when(cache).getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));

        CodeSystemAccessorR4 accessor = newAccessor(cache, codeSystem);

        // when: the concept accessors are requested
        List<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // then: every concept component is mapped to exactly one accessor, in order
        assertNotNull("getConcept() must not return null", concepts);
        assertThat(concepts, Matchers.hasSize(2));
        assertThat(concepts.get(0), Matchers.sameInstance(firstAccessor));
        assertThat(concepts.get(1), Matchers.sameInstance(secondAccessor));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    /**
     * Builds the accessor under test independently of the parameter order of its constructor.
     */
    private static CodeSystemAccessorR4 newAccessor(IAccessorCache cache, CodeSystem codeSystem) {
        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            boolean cacheFirst = parameterTypes[0] == IAccessorCache.class
                    && parameterTypes[1] == CodeSystem.class;
            boolean resourceFirst = parameterTypes[0] == CodeSystem.class
                    && parameterTypes[1] == IAccessorCache.class;
            if (cacheFirst || resourceFirst) {
                Object[] arguments = cacheFirst
                        ? new Object[] { cache, codeSystem }
                        : new Object[] { codeSystem, cache };
                try {
                    constructor.setAccessible(true);
                    return (CodeSystemAccessorR4) constructor.newInstance(arguments);
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError("Could not instantiate CodeSystemAccessorR4", e);
                }
            }
        }
        throw new AssertionError("No usable constructor found for CodeSystemAccessorR4");
    }
}
