// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Collection;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// additional imports needed by this test
import org.hl7.fhir.r5.model.ValueSet;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
public class ValueSetComposeComponentAccessorR5_getInclude_1_STest {

    @Test
    public void testGetInclude() throws Exception {
        // Arrange: an R5 compose component carrying two "include" elements.
        // Note: in the HAPI FHIR R5 model the nested element classes are named
        // after their parent/child combination, i.e. ValueSet.ValueSetComposeComponent
        // (there is no ValueSet.Compose.Component).
        final ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();
        component.addInclude(new ValueSet.ConceptSetComponent());
        component.addInclude(new ValueSet.ConceptSetComponent());

        // Act
        final ValueSetComposeComponentAccessorR5 accessor = newAccessor(component);
        final Object include = accessor.getInclude();

        // Assert: every configured include element is exposed exactly once.
        assertThat(include, Matchers.notNullValue());
        assertThat(include, Matchers.instanceOf(Collection.class));
        assertThat(((Collection<?>) include).size(), Matchers.is(2));
    }

    /**
     * Builds the accessor for the given delegate. The accessor may either take the
     * wrapped model only or the wrapped model together with the accessor cache,
     * therefore the (single) suitable constructor is determined dynamically.
     */
    private static ValueSetComposeComponentAccessorR5 newAccessor(final Object delegate) throws Exception {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        for (final Constructor<?> constructor : ValueSetComposeComponentAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(delegate)) {
                    arguments[i] = delegate;
                } else if (parameterTypes[i].isAssignableFrom(cache.getClass())) {
                    arguments[i] = cache;
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (ValueSetComposeComponentAccessorR5) constructor.newInstance(arguments);
            }
        }

        throw new IllegalStateException("No suitable constructor found for "
                + ValueSetComposeComponentAccessorR5.class.getName());
    }
}
