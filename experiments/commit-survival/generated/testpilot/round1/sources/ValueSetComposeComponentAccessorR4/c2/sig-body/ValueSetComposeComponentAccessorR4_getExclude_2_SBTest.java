// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ValueSet;

import java.lang.reflect.Constructor;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR4_getExclude_2_SBTest {

    @Test
    public void testGetExclude() throws Exception {
        // given: a cache which hands out a (mocked) accessor for every excluded component
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // given: a compose component holding two excluded concepts
        ValueSet valueSet = new ValueSet();
        ValueSet.Compose.ComposeComponent composeComponent = valueSet.getCompose();
        composeComponent.addExclude(newExclude("http://example.com/fhir/CodeSystem/excluded", "code-a"));
        composeComponent.addExclude(newExclude("http://example.com/fhir/CodeSystem/excluded", "code-b"));

        assertEquals(2, composeComponent.getExclude().size());

        IConceptSetComponentAccessor mappedAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(mappedAccessor);

        // given: the accessor under test, wired with the mocked cache and the compose component
        ValueSetComposeComponentAccessorR4 subject = instantiate(cache, composeComponent, valueSet);
        assertNotNull("Could not instantiate ValueSetComposeComponentAccessorR4", subject);

        // when: the excluded components are resolved
        ImmutableList<IConceptSetComponentAccessor> exclude = subject.getExclude();

        // then: every excluded component of the compose component is mapped to an accessor
        assertThat(exclude, Matchers.notNullValue());
        assertThat(exclude, Matchers.hasSize(2));
        assertThat(exclude, Matchers.everyItem(Matchers.sameInstance(mappedAccessor)));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    private static ValueSet.ValueSetComposeExclude newExclude(String system, String code) {
        Coding coding = new Coding();
        coding.setSystem(system);
        coding.setCode(code);

        CodeableConcept concept = new CodeableConcept();
        concept.addCoding(coding);

        ValueSet.ValueSetComposeExclude exclude = new ValueSet.ValueSetComposeExclude();
        exclude.addConcept(concept);
        return exclude;
    }

    private static ValueSetComposeComponentAccessorR4 instantiate(IAccessorCache cache,
                                                                 ValueSet.Compose.ComposeComponent composeComponent,
                                                                 ValueSet valueSet) throws Exception {
        for (Constructor<?> constructor : ValueSetComposeComponentAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue;
            }

            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    arguments[i] = cache;
                } else if (parameterType.isInstance(composeComponent)) {
                    arguments[i] = composeComponent;
                } else if (parameterType.isInstance(valueSet)) {
                    arguments[i] = valueSet;
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                return (ValueSetComposeComponentAccessorR4) constructor.newInstance(arguments);
            }
        }
        return null;
    }
}
