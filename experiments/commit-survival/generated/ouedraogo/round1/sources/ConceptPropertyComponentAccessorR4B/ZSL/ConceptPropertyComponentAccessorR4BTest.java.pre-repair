/*
 *
 * Fhlintstone FHIR implementation generator - unit tests
 *
 * Tests for de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B
 *
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.Type;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 tests for {@link ConceptPropertyComponentAccessorR4B}.
 */
public class ConceptPropertyComponentAccessorR4BTest {

    private static final String TEST_CODE = "http://example.org/code-system#code-a";

    // ----------------------------------------------------------------------------------------
    // helper methods
    // ----------------------------------------------------------------------------------------

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ConceptPropertyComponent newProperty() {
        return new ConceptPropertyComponent();
    }

    private static ConceptPropertyComponentAccessorR4B newAccessor(final IAccessorCache cache,
            final ConceptPropertyComponent property) {
        return new ConceptPropertyComponentAccessorR4B(cache, property);
    }

    // ----------------------------------------------------------------------------------------
    // construction / type hierarchy
    // ----------------------------------------------------------------------------------------

    @Test
    public void testConstructorWrapsTheGivenProperty() throws Exception {
        final IAccessorCache cache = newCache();
        final ConceptPropertyComponent property = newProperty();

        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(cache, property);

        assertNotNull(accessor);

        // the wrapped property is held in a private (lombok) getter
        final Method getter = ConceptPropertyComponentAccessorR4B.class.getDeclaredMethod("getProperty");
        assertEquals(ConceptPropertyComponent.class, getter.getReturnType());
        assertTrue(Modifier.isPrivate(getter.getModifiers()));
        getter.setAccessible(true);
        assertSame(property, getter.invoke(accessor));
    }

    @Test
    public void testAccessorIsPartOfTheExpectedTypeHierarchy() {
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), newProperty());

        assertTrue(accessor instanceof ConceptPropertyComponentAccessorR4B);
        assertTrue(accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testAccessorClassIsFinal() {
        assertTrue(Modifier.isFinal(ConceptPropertyComponentAccessorR4B.class.getModifiers()));
    }

    // ----------------------------------------------------------------------------------------
    // getCode()
    // ----------------------------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsCodeIfPresent() {
        final ConceptPropertyComponent property = newProperty();
        property.setCode(TEST_CODE);

        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), property);

        final Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals(TEST_CODE, code.get());
        assertThat(code, Matchers.is(Optional.of(TEST_CODE)));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalIfCodeIsMissing() {
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), newProperty());

        final Optional<String> code = accessor.getCode();
        assertFalse(code.isPresent());
        assertThat(code, Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void testGetCodeAllowsAnEmptyCodeString() {
        final ConceptPropertyComponent property = newProperty();
        property.setCode("");

        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), property);

        assertThat(accessor.getCode(), Matchers.is(Optional.of("")));
    }

    @Test
    public void testGetCodeHandlesSpecialCharactersInCode() {
        final String exoticCode = "urn:oid:1.2.360:-/ äöü #%;+=";
        final ConceptPropertyComponent property = newProperty();
        property.setCode(exoticCode);

        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), property);

        assertThat(accessor.getCode(), Matchers.is(Optional.of(exoticCode)));
    }

    @Test
    public void testGetCodeReflectsChangesAppliedAfterConstruction() {
        final ConceptPropertyComponent property = newProperty();
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), property);

        assertThat(accessor.getCode(), Matchers.is(Optional.<String>empty()));

        property.setCode(TEST_CODE);
        assertThat(accessor.getCode(), Matchers.is(Optional.of(TEST_CODE)));

        property.setCode(null);
        assertThat(accessor.getCode(), Matchers.is(Optional.<String>empty()));
    }

    // ----------------------------------------------------------------------------------------
    // getValue()
    // ----------------------------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyOptionalIfValueIsMissing() {
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), newProperty());

        final Optional<ITypeAccessor> value = accessor.getValue();
        assertFalse(value.isPresent());
        assertThat(value, Matchers.is(Optional.<ITypeAccessor>empty()));
    }

    @Test
    public void testGetValueReturnsTheAccessorProvidedByTheCache() {
        final IAccessorCache cache = newCache();
        final Type value = new Type();
        final ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);

        final ConceptPropertyComponent property = newProperty();
        property.setValue(value);
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(cache, property);

        final Optional<ITypeAccessor> result = accessor.getValue();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());

        Mockito.verify(cache).getAccessor(value, ITypeAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetValueDelegatesToTheCacheOnEveryCall() {
        final IAccessorCache cache = newCache();
        final Type value = new Type();
        final ITypeAccessor first = Mockito.mock(ITypeAccessor.class);
        final ITypeAccessor second = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(first, second);

        final ConceptPropertyComponent property = newProperty();
        property.setValue(value);
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(cache, property);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(first)));
        assertThat(accessor.getValue(), Matchers.is(Optional.of(second)));

        Mockito.verify(cache, Mockito.times(2)).getAccessor(value, ITypeAccessor.class);
    }

    @Test
    public void testGetValueIsIndependentOfTheCode() {
        final IAccessorCache cache = newCache();
        final Type value = new Type();
        final ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);

        final ConceptPropertyComponent property = newProperty();
        property.setCode(TEST_CODE);
        property.setValue(value);
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(cache, property);

        assertThat(accessor.getCode(), Matchers.is(Optional.of(TEST_CODE)));
        assertThat(accessor.getValue(), Matchers.is(Optional.of(expected)));
    }

    @Test
    public void testGetValuePropagatesNullsReturnedByTheCache() {
        // a cache that is not stubbed returns null for unknown model objects
        final IAccessorCache cache = newCache();
        final Type value = new Type();

        final ConceptPropertyComponent property = newProperty();
        property.setValue(value);
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(cache, property);

        try {
            accessor.getValue();
            fail("Expected a NullPointerException because the cache returned no accessor.");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    // ----------------------------------------------------------------------------------------
    // equals() / hashCode() / toString()
    // ----------------------------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), newProperty());

        assertEquals(accessor, accessor);
        assertThat(accessor, Matchers.equalTo(accessor));
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), newProperty());

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, TEST_CODE);
        assertThat(accessor, Matchers.not(Matchers.nullValue()));
    }

    @Test
    public void testEqualsDistinguishesDifferentWrappedProperties() {
        final IAccessorCache cache = newCache();

        final ConceptPropertyComponent first = newProperty();
        first.setCode(TEST_CODE);
        final ConceptPropertyComponent second = newProperty();
        second.setCode("other-code");

        final ConceptPropertyComponentAccessorR4B firstAccessor = newAccessor(cache, first);
        final ConceptPropertyComponentAccessorR4B secondAccessor = newAccessor(cache, second);

        assertNotEquals(firstAccessor, secondAccessor);
        assertNotEquals(secondAccessor, firstAccessor);
    }

    @Test
    public void testHashCodeIsStable() {
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), newProperty());

        final int firstHash = accessor.hashCode();
        final int secondHash = accessor.hashCode();

        assertEquals(firstHash, secondHash);
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testToStringProducesARepresentation() {
        final ConceptPropertyComponent property = newProperty();
        property.setCode(TEST_CODE);
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newCache(), property);

        assertNotNull(accessor.toString());
    }
}
