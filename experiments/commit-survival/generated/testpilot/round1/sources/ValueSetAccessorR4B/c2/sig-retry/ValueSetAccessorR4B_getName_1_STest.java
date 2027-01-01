// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getName()
public class ValueSetAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() throws Exception {
        // given
        final String expectedName = "Test ValueSet Name";
        final ValueSet valueSet = new ValueSet();
        valueSet.setName(expectedName);

        // The accessor requires an IAccessorCache plus an R4B ValueSet.
        // Build the arguments generically so the exact cache type/package is not needed.
        final Constructor<?> targetConstructor = findConstructor(valueSet);
        assertNotNull("ValueSetAccessorR4B(ValueSet) constructor not found", targetConstructor);

        final Object cache = Mockito.mock(targetConstructor.getParameterTypes()[0]);
        final ValueSetAccessorR4B accessor =
                (ValueSetAccessorR4B) targetConstructor.newInstance(cache, valueSet);

        // when
        final Optional<String> actualName = accessor.getName();

        // then
        assertThat(actualName.isPresent(), Matchers.is(true));
        assertThat(actualName.get(), Matchers.equalTo(expectedName));
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(expectedName)));
    }

    private Constructor<?> findConstructor(final ValueSet valueSet) {
        for (final Constructor<?> candidate : ValueSetAccessorR4B.class.getConstructors()) {
            final Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2
                    && ValueSet.class.isAssignableFrom(parameterTypes[1])) {
                return candidate;
            }
        }
        return null;
    }
}
