package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR5_isRequired_1_SBTest {

    @Test
    public void testIsRequired() throws Exception {
        // The binding component of an ElementDefinition is not reachable under a stable type name in
        // every version of the FHIR R5 model that may be on the class path (neither the nested type
        // nor a convenience "addBinding()" method is guaranteed to exist).  The component is
        // therefore created from the signature of the accessor which is under test.
        Constructor<?> accessorConstructor = singleArgumentConstructor();
        Class<?> componentClass = accessorConstructor.getParameterTypes()[0];

        Object bindingComponent = componentClass.getDeclaredConstructor().newInstance();
        Object accessor = accessorConstructor.newInstance(bindingComponent);

        Method hasStrength = componentClass.getMethod("hasStrength");
        Method setStrength = singleArgumentMethod(componentClass, "setStrength");
        Method isRequired = ElementDefinitionBindingComponentAccessorR5.class.getMethod("isRequired");

        // No strength present -> Optional.empty()
        assertFalse((Boolean) hasStrength.invoke(bindingComponent));
        assertThat(isRequired(isRequired, accessor), Matchers.equalTo(Optional.<Boolean>empty()));

        // Strength REQUIRED -> Optional.of(true)
        setStrength(setStrength, bindingComponent, Enumerations.BindingStrength.REQUIRED);
        assertTrue((Boolean) hasStrength.invoke(bindingComponent));
        assertThat(isRequired(isRequired, accessor), Matchers.equalTo(Optional.of(Boolean.TRUE)));

        // Any other strength -> Optional.of(false)
        setStrength(setStrength, bindingComponent, Enumerations.BindingStrength.EXAMPLE);
        assertThat(isRequired(isRequired, accessor), Matchers.equalTo(Optional.of(Boolean.FALSE)));

        setStrength(setStrength, bindingComponent, Enumerations.BindingStrength.PREFERRED);
        assertThat(isRequired(isRequired, accessor), Matchers.equalTo(Optional.of(Boolean.FALSE)));

        setStrength(setStrength, bindingComponent, Enumerations.BindingStrength.EXTENSIBLE);
        assertThat(isRequired(isRequired, accessor), Matchers.equalTo(Optional.of(Boolean.FALSE)));
    }

    private static Constructor<?> singleArgumentConstructor() {
        for (Constructor<?> constructor : ElementDefinitionBindingComponentAccessorR5.class.getConstructors()) {
            if (constructor.getParameterCount() == 1) {
                return constructor;
            }
        }
        throw new AssertionError("ElementDefinitionBindingComponentAccessorR5 has no single argument constructor");
    }

    private static Method singleArgumentMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 1) {
                return method;
            }
        }
        throw new AssertionError("no method " + name + "(...) on " + type.getName());
    }

    private static void setStrength(Method setter, Object target, Enumerations.BindingStrength strength)
            throws Exception {
        setter.invoke(target, adapt(strength, setter.getParameterTypes()[0]));
    }

    private static Object adapt(Enumerations.BindingStrength strength, Class<?> targetType) {
        if (targetType.isInstance(strength)) {
            return strength;
        }
        if (targetType.isEnum()) {
            return Enum.valueOf(targetType.asSubclass(Enum.class), strength.name());
        }
        return strength.name();
    }

    @SuppressWarnings("unchecked")
    private static Optional<Boolean> isRequired(Method method, Object target) throws Exception {
        return (Optional<Boolean>) method.invoke(target);
    }
}
