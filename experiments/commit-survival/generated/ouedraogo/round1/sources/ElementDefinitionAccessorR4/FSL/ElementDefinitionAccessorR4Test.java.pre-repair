package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;

/**
 * Tests for {@link ElementDefinitionAccessorR4}.
 */
public class ElementDefinitionAccessorR4Test {

    private IAccessorCache cache;

    private ElementDefinition elementDefinition;

    private ElementDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.elementDefinition = new ElementDefinition();
        this.accessor = new ElementDefinitionAccessorR4(this.cache, this.elementDefinition);
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdWithoutId() {
        assertEquals(Optional.empty(), this.accessor.getId());
    }

    @Test
    public void testGetIdWithId() {
        this.elementDefinition.setId("some-id");
        assertEquals(Optional.of("some-id"), this.accessor.getId());
    }

    // ------------------------------------------------------------------
    // getPath()
    // ------------------------------------------------------------------

    @Test
    public void testGetPathWithoutPath() {
        assertEquals(Optional.empty(), this.accessor.getPath());
    }

    @Test
    public void testGetPathWithPath() {
        this.elementDefinition.setPath("Patient.name");
        assertEquals(Optional.of("Patient.name"), this.accessor.getPath());
    }

    // ------------------------------------------------------------------
    // getMin()
    // ------------------------------------------------------------------

    @Test
    public void testGetMinWithoutMin() {
        assertEquals(Optional.empty(), this.accessor.getMin());
    }

    @Test
    public void testGetMinWithMin() {
        this.elementDefinition.setMin(1);
        assertEquals(Optional.of(Integer.valueOf(1)), this.accessor.getMin());
    }

    // ------------------------------------------------------------------
    // getMax()
    // ------------------------------------------------------------------

    @Test
    public void testGetMaxWithoutMax() {
        assertEquals(Optional.empty(), this.accessor.getMax());
    }

    @Test
    public void testGetMaxWithMax() {
        this.elementDefinition.setMax("*");
        assertEquals(Optional.of("*"), this.accessor.getMax());
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionWithoutDefinition() {
        assertEquals(Optional.empty(), this.accessor.getDefinition());
    }

    @Test
    public void testGetDefinitionWithDefinition() {
        this.elementDefinition.setDefinition("The name of a patient.");
        assertEquals(Optional.of("The name of a patient."), this.accessor.getDefinition());
    }

    // ------------------------------------------------------------------
    // getShort()
    // ------------------------------------------------------------------

    @Test
    public void testGetShortWithoutShort() {
        assertEquals(Optional.empty(), this.accessor.getShort());
    }

    @Test
    public void testGetShortWithShort() {
        this.elementDefinition.setShort("Patient's name");
        assertEquals(Optional.of("Patient's name"), this.accessor.getShort());
    }

    // ------------------------------------------------------------------
    // getFixed()
    // ------------------------------------------------------------------

    @Test
    public void testGetFixedWithoutFixed() {
        assertEquals(Optional.empty(), this.accessor.getFixed());
    }

    @Test
    public void testGetFixedWithFixed() {
        final ElementDefinition definition = Mockito.mock(ElementDefinition.class);
        Mockito.when(definition.hasFixed()).thenReturn(Boolean.TRUE);

        final ITypeAccessor typeAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(typeAccessor);

        final ElementDefinitionAccessorR4 wrapper = new ElementDefinitionAccessorR4(this.cache, definition);

        assertEquals(Optional.of(typeAccessor), wrapper.getFixed());
        assertNotNull(wrapper.getFixed().get());
    }

    // ------------------------------------------------------------------
    // getPattern()
    // ------------------------------------------------------------------

    @Test
    public void testGetPatternWithoutPattern() {
        assertEquals(Optional.empty(), this.accessor.getPattern());
    }

    @Test
    public void testGetPatternWithPattern() {
        final ElementDefinition definition = Mockito.mock(ElementDefinition.class);
        Mockito.when(definition.hasPattern()).thenReturn(Boolean.TRUE);

        final ITypeAccessor typeAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(typeAccessor);

        final ElementDefinitionAccessorR4 wrapper = new ElementDefinitionAccessorR4(this.cache, definition);

        assertEquals(Optional.of(typeAccessor), wrapper.getPattern());
    }

    // ------------------------------------------------------------------
    // getBinding()
    // ------------------------------------------------------------------

    @Test
    public void testGetBindingWithoutBinding() {
        assertEquals(Optional.empty(), this.accessor.getBinding());
    }

    @Test
    public void testGetBindingWithBinding() {
        final ElementDefinition definition = Mockito.mock(ElementDefinition.class);
        Mockito.when(definition.hasBinding()).thenReturn(Boolean.TRUE);

        final IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(bindingAccessor);

        final ElementDefinitionAccessorR4 wrapper = new ElementDefinitionAccessorR4(this.cache, definition);

        assertEquals(Optional.of(bindingAccessor), wrapper.getBinding());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeWithoutTypes() {
        final ImmutableList<IElementTypeRefComponentAccessor> types = this.accessor.getType();
        assertNotNull(types);
        assertTrue(types.isEmpty());
    }

    @Test
    public void testGetTypeWithTypes() {
        final ElementDefinition definition = new ElementDefinition();
        definition.addType();
        definition.addType();

        final IElementTypeRefComponentAccessor firstComponentAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        final IElementTypeRefComponentAccessor secondComponentAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(this.cache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(firstComponentAccessor, secondComponentAccessor);

        final ElementDefinitionAccessorR4 wrapper = new ElementDefinitionAccessorR4(this.cache, definition);

        assertEquals(ImmutableList.of(firstComponentAccessor, secondComponentAccessor), wrapper.getType());
    }

    // ------------------------------------------------------------------
    // general behaviour
    // ------------------------------------------------------------------

    @Test
    public void testRepeatedCallsReturnSameResult() {
        this.elementDefinition.setPath("Group.name");
        assertEquals(Optional.of("Group.name"), this.accessor.getPath());
        assertEquals(Optional.of("Group.name"), this.accessor.getPath());

        assertEquals(Optional.empty(), this.accessor.getId());
        assertEquals(Optional.empty(), this.accessor.getMin());
        assertEquals(Optional.empty(), this.accessor.getMax());
        assertEquals(Optional.empty(), this.accessor.getDefinition());
        assertEquals(Optional.empty(), this.accessor.getShort());
        assertEquals(Optional.empty(), this.accessor.getFixed());
        assertEquals(Optional.empty(), this.accessor.getPattern());
        assertEquals(Optional.empty(), this.accessor.getBinding());
        assertTrue(this.accessor.getType().isEmpty());
    }
}
