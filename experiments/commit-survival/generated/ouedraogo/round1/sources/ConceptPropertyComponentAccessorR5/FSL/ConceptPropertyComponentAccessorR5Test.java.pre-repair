package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR5}.
 */
public class ConceptPropertyComponentAccessorR5Test {

    /**
     * Creates a fresh cache mock. The cache is only an interface without any
     * publicly available implementation, therefore a test double is required to
     * be able to build an accessor at all.
     */
    private static IAccessorCache newCacheMock() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ConceptPropertyComponentAccessorR5 newAccessor(IAccessorCache cache,
                                                                 ConceptPropertyComponent property) {
        return new ConceptPropertyComponentAccessorR5(cache, property);
    }

    // ------------------------------------------------------------------
    // type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testIsInstanceOfExpectedTypes() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 accessor = newAccessor(newCacheMock(), property);

        assertThat(accessor, is(instanceOf(ConceptPropertyComponentAccessorR5.class)));
        assertThat(accessor, is(instanceOf(BackboneElementAccessorR5.class)));
        assertThat(accessor, is(instanceOf(ElementAccessorR5.class)));
        assertThat(accessor, is(instanceOf(BaseAccessorR5.class)));
        assertThat(accessor, is(instanceOf(IConceptPropertyComponentAccessor.class)));
        assertThat(accessor, is(instanceOf(IBackboneElementAccessor.class)));
        assertThat(accessor, is(instanceOf(IElementAccessor.class)));
        assertThat(accessor, is(instanceOf(de.fhlintstone.accessors.model.IBaseAccessor.class)));
        assertThat(accessor, is(instanceOf(de.fhlintstone.accessors.Accessor.class)));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsCodeIfPresent() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("unit");

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(newCacheMock(), property);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("unit", code.get());
    }

    @Test
    public void testGetCodeDoesNotTouchCache() {
        IAccessorCache cache = newCacheMock();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("interpretation");

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(cache, property);

        assertEquals(Optional.of("interpretation"), accessor.getCode());

        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.anyObject());
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetCodeIsEmptyIfNotSet() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(newCacheMock(), property);

        Optional<String> code = accessor.getCode();
        assertFalse("code should not be present", code.isPresent());
        assertThat(code, is(Optional.empty()));
    }

    @Test
    public void testGetCodeIsEmptyForEmptyString() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("");

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(newCacheMock(), property);

        assertFalse(accessor.getCode().isPresent());
    }

    @Test
    public void testGetCodeReflectsChangesOnWrappedModel() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 accessor = newAccessor(newCacheMock(), property);

        assertFalse(accessor.getCode().isPresent());

        property.setCode("value");
        assertEquals(Optional.of("value"), accessor.getCode());

        property.setCode("code");
        assertEquals(Optional.of("code"), accessor.getCode());
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueIsEmptyIfNotSet() {
        IAccessorCache cache = newCacheMock();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("value");

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(cache, property);

        Optional<ITypeAccessor> value = accessor.getValue();
        assertFalse("value should not be present", value.isPresent());
        assertThat(value, is(Optional.empty()));

        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.anyObject());
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetValueDelegatesToCache() {
        IAccessorCache cache = newCacheMock();
        ITypeAccessor typeAccessor = Mockito.mock(ITypeAccessor.class);

        CodeType value = new CodeType();
        value.setValue("mg");

        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("value");
        property.setValue(value);

        Mockito.when(cache.getAccessor(Mockito.same((Object) value), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(typeAccessor);

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(cache, property);

        Optional<ITypeAccessor> result = accessor.getValue();
        assertTrue(result.isPresent());
        assertSame(typeAccessor, result.get());
        assertThat(result, is(Optional.of(typeAccessor)));

        Mockito.verify(cache).getAccessor(Mockito.same((Object) value), Mockito.eq(ITypeAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetValuePassesCurrentModelValue() {
        IAccessorCache cache = newCacheMock();
        ITypeAccessor firstAccessor = Mockito.mock(ITypeAccessor.class);
        ITypeAccessor secondAccessor = Mockito.mock(ITypeAccessor.class);

        StringType firstValue = new StringType();
        firstValue.setValue("first");
        StringType secondValue = new StringType();
        secondValue.setValue("second");

        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("value");
        property.setValue(firstValue);

        Mockito.when(cache.getAccessor(Mockito.same((Object) firstValue), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same((Object) secondValue), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(secondAccessor);

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(cache, property);

        assertSame(firstAccessor, accessor.getValue().orElse(null));

        property.setValue(secondValue);
        assertSame(secondAccessor, accessor.getValue().orElse(null));

        Mockito.verify(cache).getAccessor(Mockito.same((Object) firstValue), Mockito.eq(ITypeAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same((Object) secondValue), Mockito.eq(ITypeAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetValueIsEmptyAfterValueRemoved() {
        IAccessorCache cache = newCacheMock();
        ITypeAccessor typeAccessor = Mockito.mock(ITypeAccessor.class);

        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("value");
        property.setValue(new StringType("present"));

        Mockito.when(cache.getAccessor(Mockito.anyObject(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(typeAccessor);

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(cache, property);
        assertTrue(accessor.getValue().isPresent());

        property.setValue(null);

        Optional<ITypeAccessor> value = accessor.getValue();
        assertFalse(value.isPresent());
        assertThat(value, is(Optional.empty()));
    }

    @Test
    public void testGetCodeAndGetValueAreIndependent() {
        IAccessorCache cache = newCacheMock();
        ITypeAccessor typeAccessor = Mockito.mock(ITypeAccessor.class);

        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("only-code");

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(cache, property);

        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertFalse(accessor.getValue().isPresent());

        property.setCode("only-code-and-value");
        property.setValue(new CodeType("x"));
        Mockito.when(cache.getAccessor(Mockito.anyObject(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(typeAccessor);

        assertEquals(Optional.of("only-code-and-value"), accessor.getCode());
        assertThat(accessor.getValue(), is(sameInstance(typeAccessor)));
    }

    // ------------------------------------------------------------------
    // object contract (lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualityBasics() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("unit");
        ConceptPropertyComponentAccessorR5 accessor = newAccessor(newCacheMock(), property);

        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNull("unknown object must not be considered equal",
                accessor.equals(new Object()));
        assertThat(accessor.equals(property), is(false));
    }
}
