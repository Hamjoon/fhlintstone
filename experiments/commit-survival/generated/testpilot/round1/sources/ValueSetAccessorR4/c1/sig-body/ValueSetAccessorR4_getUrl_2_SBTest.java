// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.valueSet.hasUrl()) {
//             return Optional.of(this.valueSet.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR4_getUrl_2_SBTest {

    @Test
    public void testGetUrl() throws Exception {
        final ValueSet valueSet = new ValueSet();
        final ValueSetAccessorR4 accessor = createAccessor(valueSet);

        // Case 1: the underlying ValueSet carries no url -> Optional.empty()
        assertFalse("Precondition: the ValueSet must not have a url.", valueSet.hasUrl());
        assertThat("getUrl() must return an empty Optional when the ValueSet has no url.",
                accessor.getUrl(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse(accessor.getUrl().isPresent());

        // Case 2: the underlying ValueSet carries a url -> Optional.of(url)
        final String url = "http://example.org/fhir/ValueSet/test-value-set";
        valueSet.setUrl(url);

        assertTrue("Precondition: the ValueSet must have a url now.", valueSet.hasUrl());
        assertThat("getUrl() must return the url of the wrapped ValueSet.",
                accessor.getUrl(), Matchers.equalTo(Optional.of(url)));
        assertTrue(accessor.getUrl().isPresent());
        assertEquals(url, accessor.getUrl().get());
    }

    /**
     * Creates the accessor under test. The constructor of {@code ValueSetAccessorR4} is resolved
     * reflectively so that the test does not depend on optional collaborator parameters
     * (e.g. an {@link IAccessorCache}); missing collaborators are replaced by mocks.
     */
    private static ValueSetAccessorR4 createAccessor(final ValueSet valueSet) throws Exception {
        final Constructor<?>[] constructors = ValueSetAccessorR4.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean acceptsValueSet = false;
            boolean resolvable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(valueSet.getClass())) {
                    arguments[i] = valueSet;
                    acceptsValueSet = true;
                } else if (parameterTypes[i].isInterface()
                        || (!parameterTypes[i].isPrimitive()
                            && !Modifier.isFinal(parameterTypes[i].getModifiers()))) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    resolvable = false;
                    break;
                }
            }

            if (resolvable && acceptsValueSet) {
                return (ValueSetAccessorR4) constructor.newInstance(arguments);
            }
        }

        throw new IllegalStateException("Unable to create an instance of ValueSetAccessorR4.");
    }
}
