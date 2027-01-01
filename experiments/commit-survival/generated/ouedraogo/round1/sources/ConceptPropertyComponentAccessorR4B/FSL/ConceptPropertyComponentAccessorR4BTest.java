package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4B}.
 */
public class ConceptPropertyComponentAccessorR4BTest {

    private IAccessorCache cache;
    private ConceptPropertyComponent property;
    private ConceptPropertyComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = mock(IAccessorCache.class);
        property = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR4B(cache, property);
    }

    @Test
    public void testConstructorCreatesWrapperForGivenProperty() {
        assertNotNull(accessor);
        assertTrue("accessor must be an IConceptPropertyComponentAccessor",
                accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue("accessor must be an IBackboneElementAccessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("accessor must be an IElementAccessor",
                accessor instanceof IElementAccessor);
        assertTrue("accessor must be an IBaseAccessor",
                accessor instanceof IBaseAccessor);
        assertTrue("accessor must be a BackboneElementAccessorR4B",
                accessor instanceof BackboneElementAccessorR4B);
    }

    @Test
    public void testGetCodeWithoutCode() {
        Optional<String> code = accessor.getCode();
        assertNotNull(code);
        assertFalse("code must not be present for an empty property", code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeWithCode() {
        property.setCode("status");

        Optional<String> code = accessor.getCode();
        assertTrue("code must be present", code.isPresent());
        assertEquals("status", code.get());
    }

    @Test
    public void testGetCodeWithEmptyCode() {
        property.setCode("");

        Optional<String> code = accessor.getCode();
        assertTrue("an empty code string is still a code", code.isPresent());
        assertEquals("", code.get());
    }

    @Test
    public void testGetCodeReflectsChangesOfWrappedProperty() {
        property.setCode("first");
        assertEquals("first", accessor.getCode().orElse(null));

        property.setCode("second");
        assertEquals("second", accessor.getCode().orElse(null));

        property.setCode(null);
        assertFalse("after clearing the code no code must be reported",
                accessor.getCode().isPresent());
    }

    @Test
    public void testGetValueWithoutValue() {
        Optional<ITypeAccessor> value = accessor.getValue();
        assertNotNull(value);
        assertFalse("value must not be present for an empty property", value.isPresent());
        assertEquals(Optional.empty(), value);

        // the cache must not be consulted if there is no value
        verify(cache, never()).getAccessor(any(), any());
    }

    @Test
    public void testGetValueIsIndependentFromCode() {
        property.setCode("value");

        Optional<ITypeAccessor> value = accessor.getValue();
        assertFalse("setting only a code must not create a value", value.isPresent());
        assertEquals(Optional.empty(), value);

        // and vice versa the code accessor still works
        assertEquals("value", accessor.getCode().orElse(null));
    }

    @Test
    public void testToStringIsAvailable() {
        property.setCode("code");
        assertNotNull(String.valueOf(accessor));
    }

    @Test
    public void testEqualityOnSameCacheAndSameProperty() {
        ConceptPropertyComponentAccessorR4B same =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        assertEquals(accessor, same);
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), same.hashCode());
    }

    @Test
    public void testInequalityOnDifferentProperty() {
        ConceptPropertyComponent otherProperty = new ConceptPropertyComponent();
        otherProperty.setCode("other");
        ConceptPropertyComponentAccessorR4B other =
                new ConceptPropertyComponentAccessorR4B(cache, otherProperty);

        assertNotEquals(accessor, other);
        assertNotEquals(other, accessor);
    }

    @Test
    public void testInequalityOnDifferentCache() {
        IAccessorCache otherCache = mock(IAccessorCache.class);
        ConceptPropertyComponentAccessorR4B other =
                new ConceptPropertyComponentAccessorR4B(otherCache, property);

        assertNotEquals(accessor, other);
    }
}
