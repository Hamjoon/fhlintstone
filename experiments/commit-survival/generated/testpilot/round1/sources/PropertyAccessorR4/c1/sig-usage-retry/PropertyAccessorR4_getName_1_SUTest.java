// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.hl7.fhir.r4.model.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class PropertyAccessorR4_getName_1_SUTest {

    private static final String PROPERTY_NAME = "samplePropertyName";

    @Test
    public void testGetName() throws Exception {
        // A fully prepared collaborator: getName() on it always yields a usable identifier.
        Property property = Mockito.mock(Property.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.doReturn(PROPERTY_NAME).when(property).getName();

        // Build the SUT so that its internal state is really initialised
        // (a bare CALLS_REAL_METHODS mock leaves the backing property null -> NPE).
        PropertyAccessorR4 accessor = newSut(property);

        String name = accessor.getName();

        // getName() must deliver a usable identifier for this accessor ...
        assertThat(name, Matchers.notNullValue());

        // ... and it must be stable/deterministic for repeated invocations.
        assertThat(accessor.getName(), Matchers.equalTo(name));
        assertThat(accessor.getName(), Matchers.is(name));
    }

    /**
     * Creates the system under test without hard-coding a concrete constructor signature:
     * first a real instance is tried (any constructor that accepts the property),
     * otherwise a partial mock is used and the dependency is injected reflectively.
     */
    private static PropertyAccessorR4 newSut(Property property) throws Exception {
        for (Constructor<?> ctor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0].isInstance(property)) {
                ctor.setAccessible(true);
                return (PropertyAccessorR4) ctor.newInstance(property);
            }
        }

        PropertyAccessorR4 accessor =
                Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        injectProperty(accessor, property);
        return accessor;
    }

    private static void injectProperty(Object target, Property property) throws Exception {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getType().isInstance(property)) {
                    continue;
                }
                field.setAccessible(true);
                field.set(target, property);
                return;
            }
        }
        throw new IllegalStateException(
                "Could not provide a Property instance for " + target.getClass().getName());
    }
}
