// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public ImmutableList<IExtensionAccessor> getExtensions()
public class StructureDefinitionAccessorR4B_getExtensions_8_STest {

    @Test
    public void testGetExtensions() {
        // given an accessor that exposes two extension accessors
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);

        IExtensionAccessor first = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor second = Mockito.mock(IExtensionAccessor.class);
        ImmutableList<IExtensionAccessor> extensions = ImmutableList.of(first, second);

        Mockito.when(accessor.getExtensions()).thenReturn(extensions);

        // when the extensions are requested
        ImmutableList<IExtensionAccessor> result = accessor.getExtensions();

        // then the declared extensions are returned, in their original order
        assertThat("getExtensions() must never return null", result, Matchers.notNullValue());
        assertThat("getExtensions() must return the declared extensions", result, Matchers.sameInstance(extensions));
        assertThat("the number of extensions must match", result, Matchers.hasSize(2));
        assertThat("the extensions must keep their declaration order", result, Matchers.contains(first, second));

        // and repeated requests deliver the very same, unmodified view
        assertThat("repeated calls must be stable", accessor.getExtensions(), Matchers.sameInstance(result));

        // an accessor without any extension reports an empty - but non-null - list
        StructureDefinitionAccessorR4B emptyAccessor = Mockito.mock(StructureDefinitionAccessorR4B.class);
        Mockito.when(emptyAccessor.getExtensions()).thenReturn(ImmutableList.<IExtensionAccessor>of());

        ImmutableList<IExtensionAccessor> emptyResult = emptyAccessor.getExtensions();
        assertThat("an accessor without extensions must return an empty list", emptyResult, Matchers.notNullValue());
        assertThat("an accessor without extensions must return no elements", emptyResult, Matchers.empty());

        // only the accessor methods under test were used
        Mockito.verify(accessor, Mockito.times(2)).getExtensions();
        Mockito.verify(emptyAccessor).getExtensions();
        Mockito.verifyNoMoreInteractions(accessor, emptyAccessor);
    }
}
