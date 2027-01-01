// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getUrl()
public class ValueSetAccessorR4_getUrl_2_STest {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/example-codes";

    @Test
    public void testGetUrl() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl(VALUE_SET_URL);

        final ValueSetAccessorR4 accessor = newAccessor(valueSet);

        final Optional<String> url = accessor.getUrl();

        assertNotNull("getUrl() must never return null", url);
        assertTrue("getUrl() must be present when the value set carries a url", url.isPresent());
        assertEquals(VALUE_SET_URL, url.get());

        // repeated calls must deliver the very same result
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(VALUE_SET_URL)));
    }

    /**
     * Builds the accessor for the given value set, supplying whatever
     * constructor dependencies (e.g. the {@link IAccessorCache}) are needed.
     */
    private static ValueSetAccessorR4 newAccessor(final ValueSet valueSet) throws Exception {
        for (final Constructor<?> constructor : ValueSetAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(valueSet)) {
                    arguments[i] = valueSet;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (ValueSetAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("Unable to instantiate " + ValueSetAccessorR4.class.getName());
    }
}
