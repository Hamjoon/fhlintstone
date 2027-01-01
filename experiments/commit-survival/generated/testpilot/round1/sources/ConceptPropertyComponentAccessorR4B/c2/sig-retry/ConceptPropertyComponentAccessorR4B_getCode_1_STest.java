package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptPropertyComponentAccessorR4B_getCode_1_STest {

    @Test
    public void testGetCode() throws Exception {
        // given: a concept property component carrying a code
        // the accessor only needs the cache for lazy navigation, so a stub is sufficient here
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final ConceptPropertyComponentAccessorR4B accessor = createAccessor(cache);

        // when / then: the code of the wrapped component is exposed as an Optional
        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("the code must be present", code.isPresent());
        assertEquals("code-1", code.get());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of("code-1")));
    }

    /**
     * Builds the accessor together with a freshly created model instance whose "code" is set to
     * "code-1".
     * <p>
     * The concrete model type is taken from the constructor signature of the accessor itself, so
     * this test does not depend on a concrete model class being resolvable in this package (the
     * previous import of {@code org.hl7.fhir.r4b.model.ConceptPropertyComponent} could not be
     * resolved and made the test uncompilable).
     */
    private static ConceptPropertyComponentAccessorR4B createAccessor(final IAccessorCache cache)
            throws Exception {
        for (final Constructor<?> constructor : ConceptPropertyComponentAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2 || !IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                continue;
            }

            final Constructor<?> modelConstructor = parameterTypes[0].getDeclaredConstructor();
            modelConstructor.setAccessible(true);
            final Object model = modelConstructor.newInstance();

            final Method codeSetter = findCodeSetter(parameterTypes[0]);
            if (codeSetter != null) {
                codeSetter.invoke(model, "code-1");
            }

            return (ConceptPropertyComponentAccessorR4B) constructor.newInstance(model, cache);
        }

        throw new AssertionError("no constructor accepting a model and an IAccessorCache was found");
    }

    private static Method findCodeSetter(final Class<?> type) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                final Method method = current.getDeclaredMethod("setCode", String.class);
                method.setAccessible(true);
                return method;
            } catch (final NoSuchMethodException e) {
                // continue with the next level of the hierarchy
            }
        }
        return null;
    }
}
