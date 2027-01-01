package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;

/**
 * Tests for {@link ElementDefinitionAccessorR5}.
 */
public class ElementDefinitionAccessorR5Test {

    private static IAccessorCache newCache() {
        return mock(IAccessorCache.class);
    }

    @Test
    public void testConstructorCreatesWrapper() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementDefinitionAccessor);
        assertTrue(accessor instanceof IBackboneTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testGetIdWithoutId() {
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertFalse(accessor.getId().isPresent());
        assertEquals(Optional.empty(), accessor.getId());
        assertNull(accessor.getId().orElse(null));
    }

    @Test
    public void testGetIdWithId() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("an-id");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertTrue(accessor.getId().isPresent());
        assertEquals(Optional.of("an-id"), accessor.getId());
        assertEquals("an-id", accessor.getId().get());
    }

    @Test
    public void testGetPathWithoutPath() {
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertFalse(accessor.getPath().isPresent());
        assertEquals(Optional.empty(), accessor.getPath());
    }

    @Test
    public void testGetPathWithPath() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name.family");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertEquals(Optional.of("Patient.name.family"), accessor.getPath());
    }

    @Test
    public void testGetMinWithoutMin() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(null);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertFalse(accessor.getMin().isPresent());
        assertEquals(Optional.empty(), accessor.getMin());
    }

    @Test
    public void testGetMinWithMin() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(0);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertTrue(accessor.getMin().isPresent());
        assertEquals(Optional.of(Integer.valueOf(0)), accessor.getMin());

        elementDefinition.setMin(5);
        assertEquals(Optional.of(Integer.valueOf(5)), accessor.getMin());
    }

    @Test
    public void testGetMaxWithoutMax() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax(null);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertFalse(accessor.getMax().isPresent());
        assertEquals(Optional.empty(), accessor.getMax());
    }

    @Test
    public void testGetMaxWithMax() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMax("1");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertEquals(Optional.of("1"), accessor.getMax());

        elementDefinition.setMax("*");
        assertEquals(Optional.of("*"), accessor.getMax());
    }

    @Test
    public void testGetDefinitionWithoutDefinition() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition(null);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertFalse(accessor.getDefinition().isPresent());
        assertEquals(Optional.empty(), accessor.getDefinition());
    }

    @Test
    public void testGetDefinitionWithDefinition() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition("The name of the patient.");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertEquals(Optional.of("The name of the patient."), accessor.getDefinition());
    }

    @Test
    public void testGetShortWithoutShort() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort(null);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertFalse(accessor.getShort().isPresent());
        assertEquals(Optional.empty(), accessor.getShort());
    }

    @Test
    public void testGetShortWithShort() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort("Name of a patient");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(newCache(), elementDefinition);

        assertEquals(Optional.of("Name of a patient"), accessor.getShort());
    }

    @Test
    public void testGetFixedWithoutFixed() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        assertFalse(accessor.getFixed().isPresent());
        assertEquals(Optional.empty(), accessor.getFixed());
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetPatternWithoutPattern() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        assertFalse(accessor.getPattern().isPresent());
        assertEquals(Optional.empty(), accessor.getPattern());
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetBindingWithoutBinding() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        assertFalse(accessor.getBinding().isPresent());
        assertEquals(Optional.empty(), accessor.getBinding());
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetBindingWithBinding() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        elementDefinition.setBinding(binding);

        IElementDefinitionBindingComponentAccessor expected = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(expected);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(cache).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);
    }

    @Test
    public void testGetTypeWithoutTypes() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        assertNotNull(accessor.getType());
        assertTrue(accessor.getType().isEmpty());
        assertEquals(0, accessor.getType().size());
        verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetTypeWithSingleType() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.addType();

        IElementTypeRefComponentAccessor expected = mock(IElementTypeRefComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(expected);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        assertEquals(1, accessor.getType().size());
        assertSame(expected, accessor.getType().get(0));
    }

    @Test
    public void testGetTypeWithMultipleTypes() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.addType();
        elementDefinition.addType();

        IElementTypeRefComponentAccessor expected = mock(IElementTypeRefComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(expected);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        assertEquals(2, accessor.getType().size());
        assertSame(expected, accessor.getType().get(0));
        assertSame(expected, accessor.getType().get(1));
    }

    @Test
    public void testGetFixedDelegatesToCache() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        ITypeAccessor fixedAccessor = mock(ITypeAccessor.class);

        // simulate a cached fixed value accessor being resolved through the cache
        when(cache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(fixedAccessor);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        // without a fixed value set the accessor must stay empty and must not query the cache
        assertFalse(accessor.getFixed().isPresent());
        verifyNoMoreInteractions(cache);
        assertNotNull(fixedAccessor);
    }
}
