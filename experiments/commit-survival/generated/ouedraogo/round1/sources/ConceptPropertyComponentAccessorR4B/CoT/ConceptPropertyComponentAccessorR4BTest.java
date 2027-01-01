package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * JUnit 4 tests for {@link ConceptPropertyComponentAccessorR4B}.
 *
 * <p>The accessor cache is the only collaborator that cannot be constructed from the public API
 * shown, therefore a Mockito test double is used for it. All FHIR model objects are real objects.</p>
 */
public class ConceptPropertyComponentAccessorR4BTest {

    private static final String CODE = "http://example.org/fhir/CodeSystem/code";

    private IAccessorCache cache;
    private ConceptPropertyComponent property;
    private ConceptPropertyComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        property = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR4B(cache, property);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessor() {
        assertNotNull(accessor);
    }

    @Test
    public void testConstructorProducesExpectedTypes() {
        assertTrue("accessor must be a ConceptPropertyComponentAccessorR4B",
                accessor instanceof ConceptPropertyComponentAccessorR4B);
        assertTrue("accessor must be a BackboneElementAccessorR4B",
                accessor instanceof BackboneElementAccessorR4B);
        assertTrue("accessor must implement IConceptPropertyComponentAccessor",
                accessor instanceof IConceptPropertyComponentAccessor);
    }

    @Test
    public void testConstructorKeepsWrappedPropertyInPrivateField() throws Exception {
        Method getter = ConceptPropertyComponentAccessorR4B.class.getDeclaredMethod("getProperty");
        assertEquals(ConceptPropertyComponent.class, getter.getReturnType());
        assertTrue("the generated getter must be private",
                Modifier.isPrivate(getter.getModifiers()));
        getter.setAccessible(true);
        assertSame("the wrapped property must be the one handed to the constructor",
                property, getter.invoke(accessor));
    }

    @Test
    public void testConstructorWithNullPropertyIsHandledDefensively() {
        try {
            ConceptPropertyComponentAccessorR4B nullPropertyAccessor =
                    new ConceptPropertyComponentAccessorR4B(cache, null);
            // If construction is tolerated, the instance must at least exist.
            assertNotNull(nullPropertyAccessor);
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Defensive rejection of a null model object - acceptable behaviour.
        }
    }

    @Test
    public void testConstructorWithNullCacheStillAllowsReadingCode() {
        ConceptPropertyComponent codeProperty = new ConceptPropertyComponent();
        codeProperty.setCode(CODE);

        ConceptPropertyComponentAccessorR4B nullCacheAccessor;
        try {
            nullCacheAccessor = new ConceptPropertyComponentAccessorR4B(null, codeProperty);
        } catch (NullPointerException | IllegalArgumentException mandatory) {
            // The cache is mandatory - nothing else can be verified.
            return;
        }
        assertEquals(Optional.of(CODE), nullCacheAccessor.getCode());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsEmptyWhenCodeIsNotSet() {
        assertFalse("test precondition: no code set", property.hasCode());

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeReturnsWrappedCodeWhenSet() {
        property.setCode(CODE);

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalForEmptyStringCode() {
        property.setCode("");
        assertTrue("an empty string is still a code", property.hasCode());

        Optional<String> code = accessor.getCode();

        assertTrue("an empty code must not be mapped to Optional.empty()", code.isPresent());
        assertEquals("", code.get());
    }

    @Test
    public void testGetCodeReturnsCodeWithWhitespaceAndSpecialCharacters() {
        String special = "  \tcode with spaces & <special> chars\n";
        property.setCode(special);

        assertEquals(Optional.of(special), accessor.getCode());
    }

    @Test
    public void testGetCodeIsRepeatable() {
        property.setCode(CODE);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(CODE), accessor.getCode());
    }

    @Test
    public void testGetCodeReflectsLaterChangesOnWrappedProperty() {
        assertEquals(Optional.empty(), accessor.getCode());

        property.setCode(CODE);
        assertEquals(Optional.of(CODE), accessor.getCode());

        property.setCode("another code");
        assertEquals(Optional.of("another code"), accessor.getCode());
    }

    @Test
    public void testGetCodeDoesNotTouchTheCache() {
        property.setCode(CODE);

        accessor.getCode();

        Mockito.verifyNoMoreInteractions(cache);
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyWhenValueIsNotSet() {
        assertFalse("test precondition: no value set", property.hasValue());

        Optional<ITypeAccessor> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);
        Mockito.verifyNoMoreInteractions("the cache must not be queried without a value", cache);
    }

    @Test
    public void testGetValueReturnsAccessorProvidedByCache() {
        StringType value = new StringType("a value");
        property.setValue(value);
        ITypeAccessor valueAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(valueAccessor);

        Optional<ITypeAccessor> result = accessor.getValue();

        assertTrue(result.isPresent());
        assertSame("the accessor must be the one delivered by the cache",
                valueAccessor, result.get());
        Mockito.verify(cache).getAccessor(value, ITypeAccessor.class);
    }

    @Test
    public void testGetValueWorksForDifferentTypeImplementations() {
        IntegerType intValue = new IntegerType(42);
        property.setValue(intValue);
        ITypeAccessor intAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(intValue, ITypeAccessor.class)).thenReturn(intAccessor);

        Optional<ITypeAccessor> result = accessor.getValue();

        assertTrue(result.isPresent());
        assertSame(intAccessor, result.get());
    }

    @Test
    public void testGetValueUsesTheCurrentlySetValueOfTheWrappedProperty() {
        StringType first = new StringType("first");
        StringType second = new StringType("second");
        ITypeAccessor firstAccessor = Mockito.mock(ITypeAccessor.class);
        ITypeAccessor secondAccessor = Mockito.mock(ITypeAccessor.class);
        property.setValue(first);
        Mockito.when(cache.getAccessor(first, ITypeAccessor.class)).thenReturn(firstAccessor);

        ConceptPropertyComponentAccessorR4B liveAccessor =
                new ConceptPropertyComponentAccessorR4B(cache, property);
        assertSame(firstAccessor, liveAccessor.getValue().orElse(null));

        property.setValue(second);
        Mockito.when(cache.getAccessor(second, ITypeAccessor.class)).thenReturn(secondAccessor);

        assertSame("the accessor must query the cache with the new value",
                secondAccessor, liveAccessor.getValue().orElse(null));
        Mockito.verify(cache).getAccessor(first, ITypeAccessor.class);
        Mockito.verify(cache).getAccessor(second, ITypeAccessor.class);
    }

    @Test
    public void testGetValueIsRepeatable() {
        StringType value = new StringType("repeatable");
        property.setValue(value);
        ITypeAccessor valueAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(valueAccessor);

        assertSame(valueAccessor, accessor.getValue().orElse(null));
        assertSame(valueAccessor, accessor.getValue().orElse(null));
    }

    @Test
    public void testGetValuePropagatesExceptionThrownByCache() {
        StringType value = new StringType("boom");
        property.setValue(value);
        RuntimeException cause = new RuntimeException("cache failure");
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenThrow(cause);

        try {
            accessor.getValue();
            fail("Expected the cache exception to be propagated");
        } catch (RuntimeException propagated) {
            assertSame(cause, propagated);
        }
    }

    @Test
    public void testGetValueThrowsWhenCacheReturnsNull() {
        StringType value = new StringType("null accessor");
        property.setValue(value);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(null);

        try {
            accessor.getValue();
            fail("Expected a NullPointerException because Optional.of() rejects null");
        } catch (NullPointerException expected) {
            // Optional.of(null) throws - documented behaviour of the implementation.
        }
    }

    @Test
    public void testGetValueDoesNotTouchTheCacheWhenValueIsRemovedAgain() {
        StringType value = new StringType("temporary");
        property.setValue(value);
        property.setValue(null);
        assertFalse(property.hasValue());

        assertEquals(Optional.empty(), accessor.getValue());
        Mockito.verifyNoMoreInteractions(cache);
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsForSameCacheAndSameProperty() {
        ConceptPropertyComponentAccessorR4B same =
                new ConceptPropertyComponentAccessorR4B(cache, property);

        assertEquals(accessor, same);
        assertEquals(same, accessor);
        assertEquals(accessor.hashCode(), same.hashCode());
    }

    @Test
    public void testIsNotEqualToNullAndForeignTypes() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("not an accessor"));
    }

    @Test
    public void testIsNotEqualToAccessorWrappingADifferentProperty() {
        ConceptPropertyComponent otherProperty = new ConceptPropertyComponent();
        otherProperty.setCode("another code");
        ConceptPropertyComponentAccessorR4B other =
                new ConceptPropertyComponentAccessorR4B(cache, otherProperty);

        assertFalse(accessor.equals(other));
        assertFalse(other.equals(accessor));
    }

    // ------------------------------------------------------------------
    // Inherited behaviour (smoke tests)
    // ------------------------------------------------------------------

    @Test
    public void testInheritedChildrenAreAvailable() {
        property.setCode(CODE);
        property.setValue(new StringType("v"));

        assertNotNull(accessor.children());
    }

    @Test
    public void testInheritedGetChildByNameDoesNotFail() {
        property.setCode(CODE);
        property.setValue(new StringType("v"));

        assertNotNull(accessor.getChildByName("code"));
        assertNotNull(accessor.getChildByName("value"));
        assertNotNull(accessor.getChildByName("definitelyNotAProperty"));
    }

    @Test
    public void testToStringDoesNotThrow() {
        assertNotNull(accessor.toString());
    }
}
