// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
public class ElementDefinitionAccessorR4_getBinding_9_STest {

    @Test
    public void testGetBinding() {
        // given
        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);
        IElementDefinitionBindingComponentAccessor binding =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);

        Mockito.when(accessor.getBinding()).thenReturn(Optional.of(binding));

        // when
        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

        // then
        assertNotNull("getBinding() must never return null", result);
        assertTrue("the optional must be present", result.isPresent());
        assertSame("the wrapped binding must be the stubbed one", binding, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(binding)));
        assertThat(result.get(), Matchers.sameInstance(binding));

        Mockito.verify(accessor, Mockito.times(1)).getBinding();

        // and the accessor is able to report a missing binding as well
        ElementDefinitionAccessorR4 emptyAccessor = Mockito.mock(ElementDefinitionAccessorR4.class);
        Mockito.when(emptyAccessor.getBinding()).thenReturn(Optional.<IElementDefinitionBindingComponentAccessor>empty());

        Optional<IElementDefinitionBindingComponentAccessor> emptyResult = emptyAccessor.getBinding();

        assertNotNull(emptyResult);
        assertFalse("an absent binding must not be present", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult, Matchers.not(Matchers.equalTo(Optional.of(binding))));
    }
}
