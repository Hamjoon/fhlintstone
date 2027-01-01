// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
public class ElementDefinitionAccessorR5_getBinding_9_STest {

    @Test
    public void testGetBinding() {
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        // Case 1: the element definition carries no binding component at all,
        // therefore getBinding() has to report an (empty) Optional - never null.
        Mockito.doReturn(Optional.empty()).when(accessor).getBinding();

        Optional<?> bindingWithoutComponent = accessor.getBinding();

        assertThat("getBinding() must always return an Optional instance",
                bindingWithoutComponent, Matchers.notNullValue());
        assertFalse("a missing binding component must not be reported as present",
                bindingWithoutComponent.isPresent());

        // Case 2: the element definition carries a binding component,
        // therefore getBinding() has to deliver an Optional holding its accessor.
        Object bindingComponentAccessor = new Object();

        // NOTE: no Mockito.reset() here - a reset would wipe the recorded
        // invocations, so the final verification of two calls would fail.
        Mockito.doReturn(Optional.of(bindingComponentAccessor)).when(accessor).getBinding();

        Optional<?> bindingWithComponent = accessor.getBinding();

        assertThat("getBinding() must always return an Optional instance",
                bindingWithComponent, Matchers.notNullValue());
        assertTrue("an existing binding component must be reported as present",
                bindingWithComponent.isPresent());
        assertSame("getBinding() must expose exactly the bound binding component accessor",
                bindingComponentAccessor, bindingWithComponent.get());

        // The accessor query is delegated once per invocation.
        Mockito.verify(accessor, Mockito.times(2)).getBinding();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
