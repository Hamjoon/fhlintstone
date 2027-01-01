// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;
import java.util.function.Supplier;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getMax()
public class ElementDefinitionAccessorR5_getMax_4_STest {

    @Test
    public void testGetMax() {
        // given - an element definition carrying a cardinality string
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax("0..*");

        // the accessor cache is only a collaborator: evaluate supplied values directly
        final Answer<Object> cacheAnswer = new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) {
                for (final Object argument : invocation.getArguments()) {
                    if (argument instanceof Supplier) {
                        return ((Supplier<?>) argument).get();
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, cacheAnswer);

        // the constructor expects the cache first and the model second
        final ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(cache, elementDefinition);

        // when
        final Optional<String> max = accessor.getMax();

        // then - the configured maximum is exposed as a present Optional
        assertNotNull("getMax() must never return null", max);
        assertThat(max, Matchers.equalTo(Optional.of("0..*")));
        assertThat(max.isPresent(), Matchers.is(true));
        assertThat(max.get(), Matchers.is("0..*"));

        // and the result is stable on repeated calls
        assertThat(accessor.getMax(), Matchers.equalTo(max));
    }
}
