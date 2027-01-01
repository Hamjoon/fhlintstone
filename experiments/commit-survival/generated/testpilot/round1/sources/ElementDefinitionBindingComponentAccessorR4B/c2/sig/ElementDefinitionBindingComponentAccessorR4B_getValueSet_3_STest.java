// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<String> getValueSet()
public class ElementDefinitionBindingComponentAccessorR4B_getValueSet_3_STest {

    private static final String VALUE_SET_URL = "http://www.example.org/fhir/ValueSet/blood-pressure";

    @Test
    public void testGetValueSet() throws Exception {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // a binding component that carries a value set reference
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet(VALUE_SET_URL);

        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(cache, binding);

        final Optional<String> valueSet = accessor.getValueSet();
        assertThat("the value set must be present", valueSet.isPresent(), Matchers.is(true));
        assertThat(valueSet.get(), Matchers.equalTo(VALUE_SET_URL));

        // a binding component without any value set reference yields an empty result
        final ElementDefinition.BindingComponent emptyBinding = new ElementDefinition.BindingComponent();
        final Optional<String> emptyValueSet = newAccessor(cache, emptyBinding).getValueSet();
        assertThat("no value set must not be reported", emptyValueSet.isPresent(), Matchers.is(false));
    }

    /**
     * Builds the accessor for the given binding component, filling in every constructor
     * parameter that is either the binding component itself or the accessor cache.
     */
    private static ElementDefinitionBindingComponentAccessorR4B newAccessor(final IAccessorCache cache,
                                                                           final ElementDefinition.BindingComponent binding)
            throws Exception {
        for (final Constructor<?> constructor : ElementDefinitionBindingComponentAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue;
            }

            final Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            boolean hasBinding = false;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(binding)) {
                    arguments[i] = binding;
                    hasBinding = true;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                } else {
                    resolvable = false;
                    break;
                }
            }

            if (resolvable && hasBinding) {
                constructor.setAccessible(true);
                return (ElementDefinitionBindingComponentAccessorR4B) constructor.newInstance(arguments);
            }
        }

        throw new IllegalStateException("Unable to create an instance of "
                + ElementDefinitionBindingComponentAccessorR4B.class.getName());
    }
}
