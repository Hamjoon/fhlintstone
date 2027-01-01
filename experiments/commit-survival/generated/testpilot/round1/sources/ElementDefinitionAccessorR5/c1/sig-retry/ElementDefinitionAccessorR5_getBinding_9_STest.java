// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
public class ElementDefinitionAccessorR5_getBinding_9_STest {

    /**
     * Builds a mock for the accessor cache (or any other collaborator the accessor
     * constructor demands). Every object-returning method answers with a non-null
     * mock so that wrapped children never collapse into an empty Optional.
     */
    private static Object createCollaboratorMock(final Class<?> type) {
        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType.isPrimitive()) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
                if (returnType.equals(invocation.getMethod().getDeclaringClass())) {
                    return invocation.getMock();
                }
                try {
                    return Mockito.mock(returnType);
                } catch (Throwable t) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
            }
        };
        return Mockito.mock(type, answer);
    }

    /**
     * The accessor requires an {@code IAccessorCache} next to the wrapped model,
     * therefore the constructor is resolved reflectively and filled with mocks.
     */
    private static ElementDefinitionAccessorR5 createAccessor(ElementDefinition model) {
        List<String> attempts = new ArrayList<String>();
        for (Constructor<?> ctor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length < 2 || !ElementDefinition.class.isAssignableFrom(params[params.length - 1])) {
                continue;
            }
            ctor.setAccessible(true);

            Object[] args = new Object[params.length];
            boolean usable = true;
            for (int i = 0; i < params.length - 1; i++) {
                if (params[i].isPrimitive()) {
                    usable = false;
                    break;
                }
                args[i] = createCollaboratorMock(params[i]);
            }
            if (!usable) {
                continue;
            }
            args[params.length - 1] = model;

            try {
                return (ElementDefinitionAccessorR5) ctor.newInstance(args);
            } catch (ReflectiveOperationException e) {
                Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                attempts.add(ctor.toString() + " -> " + cause);
            }
        }
        throw new AssertionError("Could not instantiate ElementDefinitionAccessorR5. Attempts: " + attempts);
    }

    /**
     * Creates a binding component of whatever type the R5 model declares, without
     * hard-coding the (inner) class name of the component.
     */
    private static Object createBindingComponent() throws Exception {
        Class<?> bindingType = ElementDefinition.class.getMethod("getBinding").getReturnType();
        try {
            Object component = bindingType.getDeclaredConstructor().newInstance();
            try {
                Method setValueUri = bindingType.getMethod("setValueUri", String.class);
                setValueUri.invoke(component, "http://example.org/fhir/ValueSet/example");
            } catch (ReflectiveOperationException ignored) {
                // setting the value is optional for this test
            }
            return component;
        } catch (ReflectiveOperationException e) {
            return Mockito.mock(bindingType);
        }
    }

    @Test
    public void testGetBinding() throws Exception {
        // The accessor delegates to the wrapped R5 model object, so the model is stubbed.
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        ElementDefinitionAccessorR5 accessor = createAccessor(elementDefinition);

        // --- Case 1: the model carries no binding component -------------------
        Mockito.when(elementDefinition.getBinding()).thenReturn(null);

        Optional<?> bindingWithoutComponent = accessor.getBinding();
        assertNotNull("getBinding() must never return null, but an empty Optional", bindingWithoutComponent);
        assertThat("a missing binding must be reported as an empty Optional",
                bindingWithoutComponent.isPresent(), is(false));
        assertFalse(accessor.getBinding().isPresent());

        // --- Case 2: the model carries a binding component --------------------
        Object bindingComponent = createBindingComponent();
        Mockito.doReturn(bindingComponent).when(elementDefinition).getBinding();

        Optional<?> bindingWithComponent = accessor.getBinding();
        assertNotNull("getBinding() must never return null, but an Optional", bindingWithComponent);
        assertTrue("an existing binding must be reported as a present Optional",
                bindingWithComponent.isPresent());
        assertThat("the present Optional must carry the binding accessor",
                bindingWithComponent.get(), notNullValue());

        // --- Case 3: the result is stable for repeated invocations ------------
        assertTrue("repeated calls must stay consistent", accessor.getBinding().isPresent());
        assertThat("repeated calls must stay consistent", accessor.getBinding().isPresent(), is(true));
        assertThat(accessor.getBinding(), Matchers.not(Matchers.<Object>nullValue()));

        Mockito.verify(elementDefinition, Mockito.atLeastOnce()).getBinding();
    }
}
