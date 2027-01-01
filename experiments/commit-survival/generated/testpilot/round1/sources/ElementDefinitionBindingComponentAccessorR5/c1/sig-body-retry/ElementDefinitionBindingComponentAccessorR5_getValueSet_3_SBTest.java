// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hl7.fhir.r5.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<String> getValueSet()
// @Override
//     public Optional<String> getValueSet() {
//         if (this.bindingComponent.hasValueSet()) {
//             return Optional.of(this.bindingComponent.getValueSet());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR5_getValueSet_3_SBTest {

    private static final String VALUE_SET_URL = "http://fhlintstone.de/fhir/ValueSet/example";

    /**
     * The FHIR "binding" backbone element is not always reachable as
     * {@code ElementDefinition.BindingComponent} (the nested class name differs between the
     * HAPI FHIR releases on the class path), therefore the required type is resolved
     * dynamically from the accessor under test instead of being referenced literally.
     */
    private static Class<?> bindingComponentType() {
        for (Constructor<?> constructor : ElementDefinitionBindingComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && carriesValueSet(parameterTypes[0])) {
                return parameterTypes[0];
            }
        }
        for (Method method : ElementDefinition.class.getMethods()) {
            if ("getBinding".equals(method.getName()) && carriesValueSet(method.getReturnType())) {
                return method.getReturnType();
            }
        }
        throw new AssertionError("Unable to determine the FHIR binding component type.");
    }

    private static boolean carriesValueSet(Class<?> type) {
        if (type == null || type.isPrimitive() || type.equals(Object.class)) {
            return false;
        }
        try {
            type.getMethod("getValueSet");
            type.getMethod("hasValueSet");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Object newBindingComponent() throws Exception {
        Class<?> type = bindingComponentType();
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static ElementDefinitionBindingComponentAccessorR5 accessorFor(Object bindingComponent) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionBindingComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(bindingComponent)) {
                constructor.setAccessible(true);
                return (ElementDefinitionBindingComponentAccessorR5) constructor.newInstance(bindingComponent);
            }
        }
        throw new AssertionError("No suitable constructor for the binding component found.");
    }

    private static void setValueSet(Object bindingComponent, String url) throws Exception {
        Method setter = bindingComponent.getClass().getMethod("setValueSet", String.class);
        setter.setAccessible(true);
        setter.invoke(bindingComponent, url);
    }

    private static boolean hasValueSet(Object bindingComponent) throws Exception {
        Method getter = bindingComponent.getClass().getMethod("hasValueSet");
        getter.setAccessible(true);
        return (Boolean) getter.invoke(bindingComponent);
    }

    @Test
    public void testGetValueSet() throws Exception {
        // --- case 1: the binding component does carry a value set -------------------
        Object bindingComponent = newBindingComponent();
        setValueSet(bindingComponent, VALUE_SET_URL);

        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(bindingComponent);

        Optional<String> valueSet = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null.", valueSet);
        assertTrue("Expected the value set to be present.", valueSet.isPresent());
        assertThat(valueSet.get(), Matchers.equalTo(VALUE_SET_URL));
        assertThat(valueSet, Matchers.equalTo(Optional.of(VALUE_SET_URL)));

        // --- case 2: the binding component has no value set -------------------------
        Object emptyBindingComponent = newBindingComponent();
        assertFalse("Precondition: no value set must be set.", hasValueSet(emptyBindingComponent));

        ElementDefinitionBindingComponentAccessorR5 emptyAccessor = accessorFor(emptyBindingComponent);

        Optional<String> emptyValueSet = emptyAccessor.getValueSet();

        assertNotNull("getValueSet() must never return null.", emptyValueSet);
        assertFalse("Expected an empty optional when no value set is set.", emptyValueSet.isPresent());
        assertThat(emptyValueSet, Matchers.equalTo(Optional.empty()));
    }
}
