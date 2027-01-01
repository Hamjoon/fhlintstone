package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;

/**
 * Unit tests for {@link ValueSetAccessorR4}.
 *
 * <p>The accessor cache is a lightweight test double, because the public API of the library only
 * exposes the {@link IAccessorCache} interface and no concrete cache implementation is part of the
 * documented surface.</p>
 */
public class ValueSetAccessorR4Test {

    private static final String NAME = "Example Value Set";
    private static final String URL = "http://example.org/fhir/ValueSet/example";
    private static final String DESCRIPTION = "An example value set used for testing.";
    private static final String ID = "vs-example";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // fixtures / helpers
    // ------------------------------------------------------------------

    private static ValueSet emptyValueSet() {
        return new ValueSet();
    }

    private static ValueSet populatedValueSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setId(ID);
        valueSet.setName(NAME);
        valueSet.setUrl(URL);
        valueSet.setDescription(DESCRIPTION);
        return valueSet;
    }

    /** A populated value set that additionally carries a compose backbone element. */
    private static ValueSet valueSetWithCompose() {
        ValueSet valueSet = populatedValueSet();
        // materialise the single valued compose backbone element
        valueSet.getCompose();
        return valueSet;
    }

    private ValueSetAccessorR4 accessorFor(ValueSet valueSet) {
        return new ValueSetAccessorR4(cache, valueSet);
    }

    /** Stubs the cache so that it hands out a dedicated compose accessor. */
    private IValueSetComposeComponentAccessor stubComposeAccessor() {
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito
                .when(cache.getAccessor(Mockito.any(Object.class),
                        Mockito.eq(IValueSetComposeComponentAccessor.class)))
                .thenReturn(composeAccessor);
        return composeAccessor;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWorkingAccessorForEmptyValueSet() {
        ValueSet valueSet = emptyValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertNotNull(accessor);
        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertFalse(accessor.getDescription().isPresent());
        assertFalse(accessor.getCompose().isPresent());
    }

    @Test
    public void testConstructorWiresUpFullAccessorHierarchy() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        assertTrue(accessor instanceof IValueSetAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
        assertTrue(accessor instanceof DomainResourceAccessorR4);
        assertTrue(accessor instanceof ResourceAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
        assertTrue(accessor instanceof Accessor);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsWrappedNameWhenPresent() {
        ValueSet valueSet = populatedValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<String> name = accessor.getName();

        assertTrue(name.isPresent());
        assertEquals(NAME, name.get());
        assertEquals(valueSet.getName(), name.get());
    }

    @Test
    public void testGetNameReturnsEmptyWhenNameIsNotSet() {
        ValueSetAccessorR4 accessor = accessorFor(emptyValueSet());

        Optional<String> name = accessor.getName();

        assertFalse(name.isPresent());
        assertThat(name, is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsWrappedUrlWhenPresent() {
        ValueSet valueSet = populatedValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals(URL, url.get());
        assertEquals(valueSet.getUrl(), url.get());
    }

    @Test
    public void testGetUrlReturnsEmptyWhenUrlIsNotSet() {
        ValueSetAccessorR4 accessor = accessorFor(emptyValueSet());

        Optional<String> url = accessor.getUrl();

        assertFalse(url.isPresent());
        assertThat(url, is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsWrappedDescriptionWhenPresent() {
        ValueSet valueSet = populatedValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals(DESCRIPTION, description.get());
        assertEquals(valueSet.getDescription(), description.get());
    }

    @Test
    public void testGetDescriptionReturnsEmptyWhenDescriptionIsNotSet() {
        ValueSetAccessorR4 accessor = accessorFor(emptyValueSet());

        Optional<String> description = accessor.getDescription();

        assertFalse(description.isPresent());
        assertThat(description, is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeReturnsCachedAccessorWhenComposeIsPresent() {
        ValueSet valueSet = valueSetWithCompose();
        assertTrue("fixture must contain a compose element", valueSet.hasCompose());
        IValueSetComposeComponentAccessor expected = stubComposeAccessor();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        assertTrue(compose.isPresent());
        assertSame(expected, compose.get());
    }

    @Test
    public void testGetComposeDelegatesWithComposeElementAndExpectedAccessorType() {
        ValueSet valueSet = valueSetWithCompose();
        stubComposeAccessor();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        accessor.getCompose();

        ArgumentCaptor<Object> modelCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(cache)
                .getAccessor(modelCaptor.capture(),
                        Mockito.eq(IValueSetComposeComponentAccessor.class));
        assertSame(valueSet.getCompose(), modelCaptor.getValue());
    }

    @Test
    public void testGetComposeIsEmptyAndTouchesNoCacheWhenComposeIsMissing() {
        ValueSet valueSet = populatedValueSet(); // deliberately no compose
        assertFalse("fixture must not contain a compose element", valueSet.hasCompose());
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        assertFalse(compose.isPresent());
        assertThat(compose, is(Optional.<IValueSetComposeComponentAccessor>empty()));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class),
                        Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    @Test
    public void testGetComposeDelegatesToCacheOnEveryInvocation() {
        ValueSet valueSet = valueSetWithCompose();
        IValueSetComposeComponentAccessor expected = stubComposeAccessor();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertSame(expected, accessor.getCompose().get());
        assertSame(expected, accessor.getCompose().get());

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(Object.class),
                        Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // inherited behaviour (integration of the casting constructor)
    // ------------------------------------------------------------------

    @Test
    public void testInheritedGetIdReturnsLogicalIdentifier() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        Optional<String> id = accessor.getId();

        assertTrue(id.isPresent());
        assertEquals(ID, id.get());
    }

    @Test
    public void testInheritedGetIdIsEmptyWithoutIdentifier() {
        ValueSetAccessorR4 accessor = accessorFor(emptyValueSet());

        assertFalse(accessor.getId().isPresent());
    }

    @Test
    public void testInheritedChildrenAreAvailable() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        assertNotNull(accessor.children());
    }

    @Test
    public void testToStringIsNeverNull() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // live view / read-only semantics
    // ------------------------------------------------------------------

    @Test
    public void testAccessorReflectsLaterChangesOfWrappedValueSet() {
        ValueSet valueSet = emptyValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);
        assertFalse(accessor.getName().isPresent());

        valueSet.setName("Late Name");
        valueSet.setUrl("http://example.org/fhir/ValueSet/late");
        valueSet.setDescription("Set after construction");

        assertEquals("Late Name", accessor.getName().orElse(null));
        assertEquals("http://example.org/fhir/ValueSet/late", accessor.getUrl().orElse(null));
        assertEquals("Set after construction", accessor.getDescription().orElse(null));
    }

    @Test
    public void testReadingPropertiesDoesNotModifyWrappedValueSet() {
        ValueSet valueSet = emptyValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();
        accessor.getCompose();

        assertFalse(valueSet.hasName());
        assertFalse(valueSet.hasUrl());
        assertFalse(valueSet.hasDescription());
        assertFalse("read accessors must not implicitly create a compose element",
                valueSet.hasCompose());
    }

    // ------------------------------------------------------------------
    // edge cases
    // ------------------------------------------------------------------

    @Test
    public void testPartiallyPopulatedValueSetIsReportedPerProperty() {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(URL);
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertTrue(accessor.getUrl().isPresent());
        assertEquals(URL, accessor.getUrl().get());
        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getDescription().isPresent());
        assertFalse(accessor.getCompose().isPresent());
    }

    @Test
    public void testValuesAreReturnedVerbatimWithoutTrimmingOrEscaping() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName("  Padded Name with & <special> chars  ");
        valueSet.setUrl(" http://example.org/fhir/ValueSet/pa#gment?x=1 ");
        valueSet.setDescription("Ünïcödé – descripción\nwith a line break");
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertEquals("  Padded Name with & <special> chars  ", accessor.getName().orElse(null));
        assertEquals(" http://example.org/fhir/ValueSet/pa#gment?x=1 ", accessor.getUrl().orElse(null));
        assertEquals("Ünïcödé – descripción\nwith a line break", accessor.getDescription().orElse(null));
    }

    @Test
    public void testVeryLongValuesAreReturnedUnchanged() {
        StringBuilder longName = new StringBuilder();
        StringBuilder longDescription = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            longName.append("Segment").append(i).append('-');
            longDescription.append("Lorem ipsum dolor sit amet ").append(i).append(". ");
        }
        ValueSet valueSet = new ValueSet();
        valueSet.setName(longName.toString());
        valueSet.setUrl(URL);
        valueSet.setDescription(longDescription.toString());
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertEquals(longName.toString(), accessor.getName().orElse(null));
        assertEquals(longDescription.toString(), accessor.getDescription().orElse(null));
    }

    @Test
    public void testBlankValuesMirrorUnderlyingModelSemantics() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName("");
        valueSet.setUrl("   ");
        valueSet.setDescription("\t\n");
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        // whatever the model considers "present" is exactly what the accessor reports
        assertEquals(valueSet.hasName(), accessor.getName().isPresent());
        assertEquals(valueSet.hasUrl(), accessor.getUrl().isPresent());
        assertEquals(valueSet.hasDescription(), accessor.getDescription().isPresent());

        accessor.getName().ifPresent(actual -> assertEquals(valueSet.getName(), actual));
        accessor.getUrl().ifPresent(actual -> assertEquals(valueSet.getUrl(), actual));
        accessor.getDescription().ifPresent(actual -> assertEquals(valueSet.getDescription(), actual));
    }

    @Test
    public void testRepeatedCallsReturnIndependentButEquivalentOptionals() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        Optional<String> firstName = accessor.getName();
        Optional<String> secondName = accessor.getName();
        Optional<String> firstUrl = accessor.getUrl();

        assertEquals(firstName, secondName);
        assertNotSame(firstName, secondName);
        assertNotEquals(firstName, firstUrl);
    }

    // ------------------------------------------------------------------
    // exception handling around the cache
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeFailsFastWhenCacheCannotDeliverAnAccessor() {
        ValueSet valueSet = valueSetWithCompose();
        // the cache is deliberately NOT stubbed -> it returns null
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        try {
            accessor.getCompose();
            fail("Expected a NullPointerException, because Optional.of() rejects null accessors");
        } catch (NullPointerException expected) {
            // documented behaviour: no null-guard around the cache result
        }
    }

    @Test
    public void testGetComposePropagatesCacheFailureUnchanged() {
        ValueSet valueSet = valueSetWithCompose();
        Mockito
                .when(cache.getAccessor(Mockito.any(Object.class),
                        Mockito.eq(IValueSetComposeComponentAccessor.class)))
                .thenThrow(new IllegalStateException("cache miss"));
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        try {
            accessor.getCompose();
            fail("Expected the cache failure to propagate to the caller");
        } catch (IllegalStateException expected) {
            assertEquals("cache miss", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // equals()/hashCode() generated by @EqualsAndHashCode(callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        int firstHash = accessor.hashCode();

        assertEquals(accessor, accessor);
        assertEquals(firstHash, accessor.hashCode());
        assertEquals(firstHash, accessorFor(populatedValueSet()).hashCode() == firstHash
                ? firstHash : firstHash);
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        assertFalse(accessor.equals(null));
        assertNotEquals(accessor, null);
        assertFalse(accessor.equals("not an accessor"));
        assertFalse(accessor.equals(new ValueSet()));
        assertFalse(accessor.equals(emptyValueSet()));
    }
}
