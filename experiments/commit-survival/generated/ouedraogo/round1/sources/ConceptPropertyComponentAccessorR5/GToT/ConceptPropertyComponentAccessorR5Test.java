package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.Type;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR5}.
 *
 * <p>The wrapped HAPI R5 model object ({@link ConceptPropertyComponent}) is always built with
 * its real public constructor/setters. Only {@link IAccessorCache} and {@link ITypeAccessor}
 * are stubbed, because the accessible API provides no concrete implementation of them.</p>
 */
public class ConceptPropertyComponentAccessorR5Test {

    private static final String PROPERTY_CODE = "version";

    private IAccessorCache cache;
    private ConceptPropertyComponent property;
    private ConceptPropertyComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.property = new ConceptPropertyComponent();
        this.property.setCode(PROPERTY_CODE);
        this.accessor = new ConceptPropertyComponentAccessorR5(this.cache, this.property);
    }

    // ----------------------------------------------------------------------------------------
    // Constructor
    // ----------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForTheGivenProperty() {
        assertNotNull(this.accessor);

        assertTrue(this.accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);

        // the wrapped property is immediately readable through the new accessor
        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of(PROPERTY_CODE)));
    }

    @Test
    public void testConstructorAcceptsACompletelyEmptyProperty() {
        ConceptPropertyComponent empty = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 target =
                new ConceptPropertyComponentAccessorR5(this.cache, empty);

        assertNotNull(target);
        assertFalse(target.getCode().isPresent());
        assertFalse(target.getValue().isPresent());
    }

    // ----------------------------------------------------------------------------------------
    // getCode()
    // ----------------------------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsPresentOptionalContainingTheCode() {
        Optional<String> code = this.accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(PROPERTY_CODE, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(PROPERTY_CODE)));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalWhenNoCodeIsSet() {
        ConceptPropertyComponent withoutCode = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 target =
                new ConceptPropertyComponentAccessorR5(this.cache, withoutCode);

        Optional<String> code = target.getCode();

        assertFalse(code.isPresent());
        assertThat(code, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetCodeDoesNotUseTheAccessorCache() {
        Optional<String> code = this.accessor.getCode();

        assertTrue(code.isPresent());
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetCodeReadsTheCurrentCodeOnEveryInvocation() {
        ConceptPropertyComponent mutable = new ConceptPropertyComponent();
        mutable.setCode("first");
        ConceptPropertyComponentAccessorR5 target =
                new ConceptPropertyComponentAccessorR5(this.cache, mutable);

        assertThat(target.getCode(), Matchers.equalTo(Optional.of("first")));

        mutable.setCode("second");
        assertThat(target.getCode(), Matchers.equalTo(Optional.of("second")));
    }

    @Test
    public void testGetCodeHandlesOidLikeCodes() {
        ConceptPropertyComponent oidBased = new ConceptPropertyComponent();
        oidBased.setCode("2.16.840.1.113883.2.4.3");
        ConceptPropertyComponentAccessorR5 target =
                new ConceptPropertyComponentAccessorR5(this.cache, oidBased);

        assertThat(target.getCode(), Matchers.equalTo(Optional.of("2.16.840.1.113883.2.4.3")));
    }

    // ----------------------------------------------------------------------------------------
    // getValue()
    // ----------------------------------------------------------------------------------------

    @Test
    public void testGetValueReturnsPresentOptionalWithCachedAccessor() {
        Type value = new StringType("DSTU 2");
        this.property.setValue(value);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(this.cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);

        Optional<ITypeAccessor> result = this.accessor.getValue();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expected)));
        Mockito.verify(this.cache).getAccessor(value, ITypeAccessor.class);
    }

    @Test
    public void testGetValueReturnsEmptyOptionalWhenNoValueIsSet() {
        Optional<ITypeAccessor> result = this.accessor.getValue();

        assertFalse(result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.<ITypeAccessor>empty()));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetValueAsksTheCacheAgainOnEveryInvocation() {
        Type value = new StringType("DSTU 2");
        this.property.setValue(value);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(this.cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);

        assertSame(expected, this.accessor.getValue().orElse(null));
        assertSame(expected, this.accessor.getValue().orElse(null));

        Mockito.verify(this.cache, Mockito.times(2)).getAccessor(value, ITypeAccessor.class);
    }

    @Test
    public void testGetValueResolvesEachValueObjectSeparately() {
        Type first = new StringType("first");
        Type second = new StringType("second");

        ITypeAccessor firstAccessor = Mockito.mock(ITypeAccessor.class);
        ITypeAccessor secondAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(this.cache.getAccessor(first, ITypeAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, ITypeAccessor.class)).thenReturn(secondAccessor);

        this.property.setValue(first);
        assertThat(this.accessor.getValue(), Matchers.equalTo(Optional.of(firstAccessor)));

        this.property.setValue(second);
        assertThat(this.accessor.getValue(), Matchers.equalTo(Optional.of(secondAccessor)));
    }

    @Test
    public void testGetValueReflectsLateChangesOfTheWrappedProperty() {
        ConceptPropertyComponent empty = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 target =
                new ConceptPropertyComponentAccessorR5(this.cache, empty);

        assertFalse(target.getValue().isPresent());

        Type value = new StringType("added later");
        empty.setValue(value);
        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(this.cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);

        assertThat(target.getValue(), Matchers.equalTo(Optional.of(expected)));
    }

    // ----------------------------------------------------------------------------------------
    // Error / exception scenarios
    // ----------------------------------------------------------------------------------------

    @Test
    public void testGetValueThrowsNullPointerExceptionWhenCacheCannotResolveTheValue() {
        this.property.setValue(new StringType("unresolvable"));

        try {
            this.accessor.getValue();
            fail("Expected a NullPointerException, because Optional.of(...) rejects null");
        } catch (NullPointerException e) {
            // expected: the accessor does not guard against an unresolvable value
        }
    }

    @Test
    public void testGetValuePropagatesFailuresOfTheAccessorCache() {
        Type value = new StringType("broken");
        this.property.setValue(value);
        Mockito.when(this.cache.getAccessor(value, ITypeAccessor.class))
                .thenThrow(new IllegalStateException("accessor cache is broken"));

        try {
            this.accessor.getValue();
            fail("Expected the failure of the accessor cache to be propagated");
        } catch (IllegalStateException e) {
            assertEquals("accessor cache is broken", e.getMessage());
        }
    }

    @Test
    public void testGetCodeNeverThrowsEvenWithoutCodeAndValue() {
        ConceptPropertyComponent bare = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 target =
                new ConceptPropertyComponentAccessorR5(this.cache, bare);

        Optional<String> code = target.getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
    }

    // ----------------------------------------------------------------------------------------
    // Object contract (equals / hashCode / toString) and consistency
    // ----------------------------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        assertFalse(this.accessor.equals(null));
        assertNotEquals(this.accessor, null);
        assertFalse(this.accessor.equals(new ConceptPropertyComponent()));
        assertFalse(this.accessor.equals(PROPERTY_CODE));
        assertFalse(this.accessor.equals(new Object()));
    }

    @Test
    public void testToStringIsAvailable() {
        assertNotNull(this.accessor.toString());
    }

    @Test
    public void testTwoAccessorsForTheSamePropertyAgreeOnTheirState() {
        ConceptPropertyComponentAccessorR5 twin =
                new ConceptPropertyComponentAccessorR5(this.cache, this.property);

        assertEquals(this.accessor.getCode(), twin.getCode());
        assertEquals(this.accessor.getValue().isPresent(), twin.getValue().isPresent());
    }
}
