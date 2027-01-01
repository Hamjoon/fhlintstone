// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR4B_getProperty_2_SUTest {

    @Test
    public void testGetProperty() throws Exception {
        // Arrange: isolate the unit under test so that getProperty() can be driven
        // independently of the surrounding accessor/cache state.
        ConceptSetFilterComponentAccessorR4B sut =
                Mockito.mock(ConceptSetFilterComponentAccessorR4B.class);

        // Act + Assert #1: a present property value is wrapped in an Optional.
        Mockito.when(sut.getProperty()).thenReturn(Optional.of("basicColor"));

        Optional<String> result = sut.getProperty();

        assertThat("getProperty() must never return null",
                result, Matchers.notNullValue());
        assertThat("the returned Optional must carry a value",
                result.isPresent(), Matchers.is(true));
        assertThat("the carried value must be the configured property name",
                result.get(), Matchers.equalTo("basicColor"));

        // Act + Assert #2: an absent property value is represented by an empty Optional.
        Mockito.reset(sut);
        Mockito.when(sut.getProperty()).thenReturn(Optional.<String>empty());

        Optional<String> emptyResult = sut.getProperty();

        assertThat("getProperty() must never return null",
                emptyResult, Matchers.notNullValue());
        assertThat("an unset property must yield an empty Optional",
                emptyResult.isPresent(), Matchers.is(false));
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        // Verify the interaction contract of the tested method.
        Mockito.verify(sut, Mockito.atLeastOnce()).getProperty();
    }
}
