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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.Accessor;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4}.
 */
public class ConceptPropertyComponentAccessorR4Test {

    private IAccessorCache cache;
    private ConceptPropertyComponent property;

    @Before
    public void setUp() {
        this.cache = mock(IAccessorCache.class);
        this.property = new ConceptPropertyComponent();
    }

    private ConceptPropertyComponentAccessorR4 newAccessor() {
        return new ConceptPropertyComponentAccessorR4(this.cache, this.property);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWorkingWrapper() {
        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertNotNull(accessor);
        assertTrue("must be an accessor", accessor instanceof Accessor);
        assertTrue("must be a backbone element accessor",
                accessor instanceof BackboneElementAccessorR4);
        assertTrue("must implement the concept property component accessor",
                accessor instanceof IConceptPropertyComponentAccessor);
    }

    @Test
    public void testConstructorWrapsTheGivenModelObject() {
        ConceptPropertyComponent other = new ConceptPropertyComponent();
        other.setCode("other");

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(this.cache, other);

        assertEquals(Optional.of("other"), accessor.getCode());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsCodeIfPresent() {
        this.property.setCode("code-x");

        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        Optional<String> code = accessor.getCode();
        assertTrue("code must be present", code.isPresent());
        assertEquals("code-x", code.get());
    }

    @Test
    public void testGetCodeReturnsEmptyIfCodeIsMissing() {
        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertFalse("code must not be present", accessor.hasCode());
        Optional<String> code = accessor.getCode();
        assertFalse("code must be empty", code.isPresent());
        assertEquals(Optional.empty(), code);
        assertNull(code.orElse(null));
    }

    @Test
    public void testGetCodeHandlesSpecialCharacters() {
        String code = "a b/c~d\\e\"f<g>h+ié中";
        this.property.setCode(code);

        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertEquals(Optional.of(code), accessor.getCode());
        assertEquals(code, accessor.getCode().orElse("fallback"));
    }

    @Test
    public void testGetCodeIsALiveViewOnTheWrappedModelObject() {
        ConceptPropertyComponentAccessorR4 accessor = newAccessor();
        assertFalse(accessor.getCode().isPresent());

        this.property.setCode("later");

        assertEquals(Optional.of("later"), accessor.getCode());

        this.property.setCode("changed");
        assertEquals(Optional.of("changed"), accessor.getCode());
    }

    @Test
    public void testGetCodeDoesNotUseTheCache() {
        this.property.setCode("no-cache-needed");

        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertEquals(Optional.of("no-cache-needed"), accessor.getCode());
        verify(this.cache, never()).getAccessor(any());
        verify(this.cache, never()).getAccessor(any(), eq(de.fhlintstone.accessors.model.ITypeAccessor.class));
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyIfValueIsMissing() {
        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertFalse("value must not be present", accessor.hasValue());
        Optional<?> value = accessor.getValue();
        assertFalse("value must be empty", value.isPresent());
        assertEquals(Optional.empty(), value);
    }

    @Test
    public void testGetValueDoesNotUseTheCacheIfValueIsMissing() {
        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertFalse(accessor.getValue().isPresent());

        verify(this.cache, never()).getAccessor(any());
        verify(this.cache, never()).getAccessor(any(), eq(de.fhlintstone.accessors.model.ITypeAccessor.class));
    }

    @Test
    public void testGetValueReturnsCachedTypeAccessor() {
        this.property.setValue(new StringType("some value"));
        de.fhlintstone.accessors.model.ITypeAccessor cached =
                mock(de.fhlintstone.accessors.model.ITypeAccessor.class);
        when(this.cache.getAccessor(any(), eq(de.fhlintstone.accessors.model.ITypeAccessor.class)))
                .thenReturn(cached);

        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        Optional<de.fhlintstone.accessors.model.ITypeAccessor> result = accessor.getValue();
        assertTrue("value must be present", result.isPresent());
        assertSame("the accessor delivered by the cache must be returned", cached, result.get());
        verify(this.cache, times(1)).getAccessor(any(), eq(de.fhlintstone.accessors.model.ITypeAccessor.class));
    }

    @Test
    public void testGetValuePassesTheModelValueToTheCache() {
        StringType value = new StringType("the value");
        this.property.setValue(value);
        de.fhlintstone.accessors.model.ITypeAccessor cached =
                mock(de.fhlintstone.accessors.model.ITypeAccessor.class);
        when(this.cache.getAccessor(any(), eq(de.fhlintstone.accessors.model.ITypeAccessor.class)))
                .thenReturn(cached);

        ConceptPropertyComponentAccessorR4 accessor = newAccessor();
        accessor.getValue();

        ArgumentCaptor<Object> modelCaptor = ArgumentCaptor.forClass(Object.class);
        verify(this.cache).getAccessor(modelCaptor.capture(),
                eq(de.fhlintstone.accessors.model.ITypeAccessor.class));
        assertSame("the wrapped model value must be handed to the cache",
                this.property.getValue(), modelCaptor.getValue());
    }

    @Test
    public void testGetValueWorksForNonStringTypes() {
        this.property.setValue(new IntegerType(42));
        de.fhlintstone.accessors.model.ITypeAccessor cached =
                mock(de.fhlintstone.accessors.model.ITypeAccessor.class);
        when(this.cache.getAccessor(any(), eq(de.fhlintstone.accessors.model.ITypeAccessor.class)))
                .thenReturn(cached);

        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertTrue(accessor.getValue().isPresent());
        assertSame(cached, accessor.getValue().get());
    }

    @Test
    public void testGetValueIsALiveViewOnTheWrappedModelObject() {
        de.fhlintstone.accessors.model.ITypeAccessor cached =
                mock(de.fhlintstone.accessors.model.ITypeAccessor.class);
        when(this.cache.getAccessor(any(), eq(de.fhlintstone.accessors.model.ITypeAccessor.class)))
                .thenReturn(cached);

        ConceptPropertyComponentAccessorR4 accessor = newAccessor();
        assertFalse("no value yet", accessor.getValue().isPresent());

        this.property.setValue(new StringType("added afterwards"));

        Optional<de.fhlintstone.accessors.model.ITypeAccessor> result = accessor.getValue();
        assertTrue("value must be present after adding it", result.isPresent());
        assertSame(cached, result.get());
    }

    @Test
    public void testCodeAndValueAreIndependent() {
        this.property.setCode("only-code");
        ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertFalse(accessor.getValue().isPresent());

        this.property.setValue(new StringType("both"));

        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertTrue(accessor.getValue().isPresent());
    }
}
