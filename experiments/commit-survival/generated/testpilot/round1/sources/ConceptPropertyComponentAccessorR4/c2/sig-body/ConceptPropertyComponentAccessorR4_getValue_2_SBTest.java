// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<ITypeAccessor> getValue()
// @Override
//     public Optional<ITypeAccessor> getValue() {
//         if (this.property.hasValue()) {
//             return Optional.of(getCache().getAccessor(this.property.getValue(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptPropertyComponentAccessorR4_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // given a concept property component that does not carry any value ...
        org.hl7.fhir.r4.model.ConceptPropertyComponent property =
                new org.hl7.fhir.r4.model.ConceptPropertyComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(property, cache);

        assertThat(property.hasValue(), Matchers.is(false));

        // ... getValue() has to signal that there is no value ...
        assertThat(accessor.getValue().isPresent(), Matchers.is(false));

        // ... and it must not resolve anything in the cache
        Mockito.verifyNoMoreInteractions(cache);

        // given the very same component now carries a value ...
        org.hl7.fhir.r4.model.Coding coding = new org.hl7.fhir.r4.model.Coding();
        property.setValue(coding);

        // ... the cache hands out the accessor belonging to that value
        Mockito.doAnswer(new org.mockito.stubbing.Answer<Object>() {
            @Override
            public Object answer(org.mockito.invocation.InvocationOnMock invocation) {
                return Mockito.mock((Class<?>) invocation.getArguments()[1]);
            }
        }).when(cache).getAccessor(Mockito.any(), Mockito.any());

        // when/then getValue() returns exactly the accessor of the current value
        Object resolved = accessor.getValue().get();
        assertThat(resolved, Matchers.notNullValue());
        assertThat(accessor.getValue().get(), Matchers.sameInstance(resolved));
    }
}
