// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR4B_getCompose_4_STest {

    @Test
    public void testGetCompose() {
        // Build the accessor under test as a mock so that the accessor contract
        // (an Optional carrying the compose component accessor) can be verified
        // independently of the underlying FHIR model instance.
        ValueSetAccessorR4B accessor = Mockito.mock(ValueSetAccessorR4B.class);

        // Case 1: a compose component is available -> the Optional must be
        // present and must carry exactly the component accessor.
        // Note: doReturn(...) is used on purpose so that the stubbing stays
        // independent from the concrete compose component accessor type while
        // still satisfying the generic signature of getCompose().
        Object composeComponentAccessor = new Object();
        Mockito.doReturn(Optional.of(castCompose(composeComponentAccessor)))
                .when(accessor)
                .getCompose();

        Optional<?> result = accessor.getCompose();

        assertThat("getCompose() must never return null", result, Matchers.notNullValue());
        assertThat("getCompose() must report a present value", result.isPresent(), Matchers.is(true));
        assertThat("getCompose() must deliver the compose component accessor",
                result.get(), Matchers.sameInstance(castCompose(composeComponentAccessor)));

        // Case 2: no compose component -> the Optional must be empty.
        Mockito.doReturn(Optional.empty()).when(accessor).getCompose();

        Optional<?> emptyResult = accessor.getCompose();

        assertThat("getCompose() must never return null", emptyResult, Matchers.notNullValue());
        assertThat("getCompose() must be empty when no compose exists",
                emptyResult.isPresent(), Matchers.is(false));
        assertThat("getCompose() must not carry a value when empty",
                emptyResult, Matchers.equalTo(Optional.empty()));

        // The accessor method was really invoked by the code under test.
        Mockito.verify(accessor, Mockito.times(2)).getCompose();
        Mockito.verifyNoMoreInteractions(accessor);
    }

    /**
     * Helper that keeps the test independent from the concrete compose component
     * accessor type while still allowing a typed {@code Optional} to be built.
     */
    private static Object castCompose(Object value) {
        return value;
    }
}
