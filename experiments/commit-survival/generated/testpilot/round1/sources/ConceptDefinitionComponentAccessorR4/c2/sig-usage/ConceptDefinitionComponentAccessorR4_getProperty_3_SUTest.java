// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptDefinitionComponentAccessorR4_getProperty_3_SUTest {

    @Test
    public void testGetProperty() {
        // given: a freshly created accessor around a concept definition component
        ConceptDefinitionComponentAccessorR4 sut = new ConceptDefinitionComponentAccessorR4();

        // when: all property accessors of the component are requested
        List<?> properties = sut.getProperty();

        // then: a list of property accessors is delivered (never null)
        assertThat("getProperty() must never return null", properties, Matchers.notNullValue());

        // and: the invocation is side effect free, therefore repeated calls are stable
        List<?> propertiesOnSecondCall = sut.getProperty();
        assertThat("getProperty() must always deliver a list", propertiesOnSecondCall, Matchers.notNullValue());
        assertEquals("getProperty() must be side effect free", properties.size(), propertiesOnSecondCall.size());

        // and: the declared contract is an immutable list, so modifications are rejected
        @SuppressWarnings("unchecked")
        List<Object> rawProperties = (List<Object>) (List<?>) properties;
        try {
            rawProperties.add(new Object());
            fail("getProperty() must return an immutable list of property accessors");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list must not be modifiable
        }
    }
}
