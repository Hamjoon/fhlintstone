// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class DependencyResourceVisitorR4_visitElementDefinitionBase_2_SBTest {

    private static final String LOCATION = "StructureDefinition/patient.json#Patient.name";
    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    /**
     * Builds a mocked {@link ElementDefinition} whose binding component reports the given strength
     * ({@code null} simulates an unset strength) and the given value set ({@code null} simulates a
     * binding without any value set reference).
     *
     * <p>The concrete type of the binding component is resolved reflectively (via
     * {@code ElementDefinition#getBinding()}) so that this test does not depend on the model-version
     * specific name of the nested binding class.</p>
     */
    private static ElementDefinition elementDefinitionWithBinding(final BindingStrength strength, final String valueSet) {
        final Class<?> bindingType = bindingComponentType();
        final Object binding = Mockito.mock(bindingType, bindingAnswer(strength, valueSet));
        return Mockito.mock(ElementDefinition.class, elementDefinitionAnswer(binding));
    }

    private static Class<?> bindingComponentType() {
        try {
            return ElementDefinition.class.getMethod("getBinding").getReturnType();
        } catch (final NoSuchMethodException e) {
            throw new IllegalStateException("ElementDefinition#getBinding() is not available", e);
        }
    }

    private static Answer<Object> elementDefinitionAnswer(final Object binding) {
        return invocation -> {
            final String name = invocation.getMethod().getName();
            if ("getBinding".equals(name)) {
                return binding;
            }
            if ("hasBinding".equals(name)) {
                return Boolean.TRUE;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };
    }

    private static Answer<Object> bindingAnswer(final BindingStrength strength, final String valueSet) {
        return invocation -> {
            final Method method = invocation.getMethod();
            final String name = method.getName();
            if (name.startsWith("hasStrength")) {
                return strength != null;
            }
            if (name.startsWith("getStrength")) {
                return adaptStrength(method.getReturnType(), strength);
            }
            if (name.startsWith("hasValueSet") || name.startsWith("hasValue")) {
                return valueSet != null;
            }
            if (name.startsWith("getValueSet") || name.startsWith("getValue")) {
                return adaptValueSet(method.getReturnType(), valueSet);
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };
    }

    private static Object adaptStrength(final Class<?> targetType, final BindingStrength strength) {
        if (strength == null) {
            return null;
        }
        if (targetType.isInstance(strength)) {
            return strength;
        }
        if (targetType == String.class) {
            return strength.name();
        }
        if (targetType.isEnum()) {
            for (final Object constant : targetType.getEnumConstants()) {
                if (((Enum<?>) constant).name().equals(strength.name())) {
                    return constant;
                }
            }
        }
        return null;
    }

    private static Object adaptValueSet(final Class<?> targetType, final String valueSet) {
        if (valueSet == null) {
            return null;
        }
        if (targetType.isInstance(valueSet)) {
            return valueSet;
        }
        if (targetType == String.class || targetType == CharSequence.class || targetType == Object.class) {
            return valueSet;
        }
        try {
            final Constructor<?> constructor = targetType.getConstructor(String.class);
            return constructor.newInstance(valueSet);
        } catch (final Exception ignored) {
            // no suitable constructor, try the next strategy
        }
        try {
            return targetType.getMethod("valueOf", String.class).invoke(null, valueSet);
        } catch (final Exception ignored) {
            // no suitable factory method, fall back to a mock
        }
        final Answer<Object> mockAnswer = invocation -> {
            if (invocation.getMethod().getReturnType() == String.class) {
                return valueSet;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };
        try {
            return Mockito.mock(targetType, mockAnswer);
        } catch (final RuntimeException e) {
            return null;
        }
    }

    private static List<Invocation> recordedInvocations(final IDependencyCollector collector) {
        return new ArrayList<>(Mockito.mockingDetails(collector).getInvocations());
    }

    @Test
    public void testVisitElementDefinitionBase() throws DependencyException {
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // 1) a checked binding (required) with a value set is collected as BINDING_VALUE_SET dependency
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(BindingStrength.REQUIRED, VALUE_SET_URL), collector, LOCATION);

        final List<Invocation> invocations = recordedInvocations(collector);
        assertThat(invocations, Matchers.hasSize(1));
        final Invocation invocation = invocations.get(0);
        assertEquals("collect", invocation.getMethod().getName());
        assertEquals(VALUE_SET_URL, invocation.getArguments()[0]);
        assertEquals(IDependency.Origin.BINDING_VALUE_SET, invocation.getArguments()[1]);

        // 2) an example binding is ignored, even if it carries a value set
        final IDependencyCollector exampleCollector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(BindingStrength.EXAMPLE, VALUE_SET_URL), exampleCollector, LOCATION);
        assertThat(recordedInvocations(exampleCollector), Matchers.empty());

        // 3) a binding without a strength is ignored
        final IDependencyCollector unsetStrengthCollector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(null, VALUE_SET_URL), unsetStrengthCollector, LOCATION);
        assertThat(recordedInvocations(unsetStrengthCollector), Matchers.empty());

        // 4) a binding with a strength but without a value set cannot be resolved and is ignored
        final IDependencyCollector incompleteCollector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(BindingStrength.PREFERRED, null), incompleteCollector, LOCATION);
        assertThat(recordedInvocations(incompleteCollector), Matchers.empty());
    }
}
