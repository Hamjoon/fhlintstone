// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR4_getProperty_2_STest {

    @Test
    public void testGetProperty() throws Exception {
        // given a concept set filter component carrying a property
        final Object component = newComponent();
        setProperty(component, newProperty());

        final ConceptSetFilterComponentAccessorR4 accessor = newAccessor(component);

        // when the property is requested
        final Optional<String> result = accessor.getProperty();

        // then a value is delivered instead of an empty optional
        assertTrue("getProperty() must return a value if a property is set", result.isPresent());
        assertNotNull("getProperty() must not return null content", result.get());
        assertFalse("getProperty() must not return an empty string", result.get().isEmpty());
        assertThat(result.get(), Matchers.oneOf("property-text", "property-code", "property-display"));

        // and no value is delivered if no property is set at all
        final ConceptSetFilterComponentAccessorR4 emptyAccessor = newAccessor(newComponent());

        assertThat(emptyAccessor.getProperty(), Matchers.equalTo(Optional.<String>empty()));
    }

    private static CodeableConcept newProperty() {
        final CodeableConcept property = new CodeableConcept();
        property.setText("property-text");
        property.addCoding(new Coding()
                .setSystem("http://terminology.hl7.org/CodeSystem/test-system")
                .setCode("property-code")
                .setDisplay("property-display"));
        return property;
    }

    /**
     * Creates a fresh instance of the component type the accessor is built upon.
     * The concrete type is taken from the accessor's own constructor, so the test
     * does not depend on a (non existing) model class name.
     */
    private static Object newComponent() throws Exception {
        final Constructor<?> constructor = componentType().getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static void setProperty(final Object component, final CodeableConcept property) throws Exception {
        final Method setter = findPropertySetter(component.getClass(), property);
        assertNotNull("the component must offer a way to set the property", setter);
        setter.setAccessible(true);
        setter.invoke(component, property);
    }

    private static Method findPropertySetter(final Class<?> componentType, final CodeableConcept property) {
        for (final Method method : componentType.getMethods()) {
            if (!"setProperty".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            if (method.getParameterTypes()[0].isAssignableFrom(property.getClass())) {
                return method;
            }
        }
        return null;
    }

    private static ConceptSetFilterComponentAccessorR4 newAccessor(final Object component) throws Exception {
        final Constructor<?> constructor = accessorConstructor();
        constructor.setAccessible(true);
        return (ConceptSetFilterComponentAccessorR4) constructor
                .newInstance(component, Mockito.mock(IAccessorCache.class));
    }

    private static Constructor<?> accessorConstructor() {
        for (Class<?> current = ConceptSetFilterComponentAccessorR4.class;
                current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Constructor<?> constructor : current.getDeclaredConstructors()) {
                final Class<?>[] parameters = constructor.getParameterTypes();
                if (parameters.length == 2 && IAccessorCache.class.isAssignableFrom(parameters[1])) {
                    return constructor;
                }
            }
        }
        throw new IllegalStateException(
                "ConceptSetFilterComponentAccessorR4 has no (component, IAccessorCache) constructor");
    }

    private static Class<?> componentType() {
        return accessorConstructor().getParameterTypes()[0];
    }
}
