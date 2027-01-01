/*
 * Tests for {@link ValueSetAccessorR4}.
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 tests for {@link ValueSetAccessorR4}.
 */
public class ValueSetAccessorR4Test {

    private static final String NAME = "Local Test ValueSet";
    private static final String URL = "http://example.org/fhir/ValueSet/test-valueset";
    private static final String DESCRIPTION = "A value set used for unit testing purposes";
    private static final String RESOURCE_ID = "test-valueset";

    /** Mock cache used to satisfy the accessor cache contract. */
    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ValueSet newValueSet() {
        return new ValueSet();
    }

    private static ValueSet newFullValueSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setId(RESOURCE_ID);
        valueSet.setName(NAME);
        valueSet.setUrl(URL);
        valueSet.setDescription(DESCRIPTION);
        return valueSet;
    }

    private static ValueSetAccessorR4 newAccessor(ValueSet valueSet) {
        return new ValueSetAccessorR4(Mockito.mock(IAccessorCache.class), valueSet);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWithEmptyValueSetCreatesAccessor() {
        ValueSet valueSet = newValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);
        assertNotNull(accessor);
    }

    @Test
    public void constructorWrapsTheGivenValueSetSoGettersReflectIt() {
        ValueSet valueSet = newFullValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void constructorKeepsIdOfWrappedResource() {
        ValueSet valueSet = newFullValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertThat(accessor.getId(), Matchers.is(Matchers.<String>equalTo(Optional.of(RESOURCE_ID))));
    }

    @Test
    public void constructorWithoutIdYieldsEmptyId() {
        ValueSet valueSet = newValueSet();
        valueSet.setName(NAME);
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertFalse(accessor.getId().isPresent());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsWrappedNameWhenPresent() {
        ValueSet valueSet = newValueSet();
        valueSet.setName(NAME);
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals(NAME, name.get());
    }

    @Test
    public void getNameReturnsEmptyWhenNameIsNotSet() {
        ValueSet valueSet = newValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertThat(accessor.getName(), Matchers.is(Matchers.<String>empty()));
        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void getNameReflectsLaterChangesOfTheWrappedValueSet() {
        ValueSet valueSet = newValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);
        assertFalse(accessor.getName().isPresent());

        valueSet.setName("Later Name");

        assertEquals(Optional.of("Later Name"), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsWrappedUrlWhenPresent() {
        ValueSet valueSet = newValueSet();
        valueSet.setUrl(URL);
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals(URL, url.get());
    }

    @Test
    public void getUrlReturnsEmptyWhenUrlIsNotSet() {
        ValueSet valueSet = newValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void getUrlReturnsRelativeUrlUnchanged() {
        ValueSet valueSet = newValueSet();
        valueSet.setUrl("ValueSet/relative-only");
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertEquals(Optional.of("ValueSet/relative-only"), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsWrappedDescriptionWhenPresent() {
        ValueSet valueSet = newValueSet();
        valueSet.setDescription(DESCRIPTION);
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        Optional<String> description = accessor.getDescription();
        assertTrue(description.isPresent());
        assertEquals(DESCRIPTION, description.get());
    }

    @Test
    public void getDescriptionReturnsEmptyWhenDescriptionIsNotSet() {
        ValueSet valueSet = newValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void allMetadataFieldsAreIndependentOfEachOther() {
        ValueSet valueSet = newValueSet();
        valueSet.setName(NAME);

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertFalse(accessor.getUrl().isPresent());
        assertFalse(accessor.getDescription().isPresent());
        assertFalse(accessor.getCompose().isPresent());
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void getComposeReturnsEmptyWhenComposeIsNotSet() {
        ValueSet valueSet = newFullValueSet();
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertThat(accessor.getCompose(), Matchers.is(Matchers.<IValueSetComposeComponentAccessor>empty()));
        assertFalse(accessor.getCompose().isPresent());
    }

    @Test
    public void getComposeDelegatesToCacheWhenComposeIsSet() {
        ValueSet valueSet = newFullValueSet();
        ValueSet.ComposeComponent compose = valueSet.addCompose();
        assertNotNull(compose);

        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class)))
                .thenReturn(composeAccessor);

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertTrue(result.isPresent());
        assertSame(composeAccessor, result.get());

        Mockito.verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void getComposeIsAbsentBeforeComposeIsAddedAndPresentAfterwards() {
        ValueSet valueSet = newValueSet();
        valueSet.setName(NAME);
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        assertFalse(accessor.getCompose().isPresent());

        valueSet.addCompose();

        assertTrue(accessor.getCompose().isPresent());
    }

    @Test
    public void getComposeUsesTheLiveComposeElementOfTheWrappedValueSet() {
        ValueSet valueSet = newFullValueSet();
        ValueSet.ComposeComponent compose = valueSet.addCompose();

        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class)))
                .thenReturn(composeAccessor);

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        // the very same compose element instance is handed over to the cache
        assertSame(compose, valueSet.getCompose());
        assertEquals(Optional.of(composeAccessor), accessor.getCompose());
    }

    // ------------------------------------------------------------------
    // equals() / hashCode() (lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexive() {
        ValueSetAccessorR4 accessor = newAccessor(newFullValueSet());
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void twoAccessorsOnTheSameCacheAndSameModelAreEqual() {
        ValueSet valueSet = newFullValueSet();
        ValueSetAccessorR4 first = new ValueSetAccessorR4(cache, valueSet);
        ValueSetAccessorR4 second = new ValueSetAccessorR4(cache, valueSet);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void accessorsWrappingDifferentModelsAreNotEqual() {
        ValueSet firstModel = newFullValueSet();
        firstModel.setName("First");
        ValueSet secondModel = newFullValueSet();
        secondModel.setName("Second");

        ValueSetAccessorR4 first = new ValueSetAccessorR4(cache, firstModel);
        ValueSetAccessorR4 second = new ValueSetAccessorR4(cache, secondModel);

        assertNotEquals(first, second);
    }

    @Test
    public void accessorIsNotEqualToNullNorToAForeignObject() {
        ValueSetAccessorR4 accessor = newAccessor(newFullValueSet());

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "some other type");
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
    }

    @Test
    public void equalAccessorsProduceEqualReadResults() {
        ValueSet valueSet = newFullValueSet();
        ValueSetAccessorR4 first = new ValueSetAccessorR4(cache, valueSet);
        ValueSetAccessorR4 second = new ValueSetAccessorR4(cache, valueSet);

        assertEquals(first.getName(), second.getName());
        assertEquals(first.getUrl(), second.getUrl());
        assertEquals(first.getDescription(), second.getDescription());
        assertEquals(first.getCompose(), second.getCompose());
        assertEquals(first.getId(), second.getId());
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringReturnsSomething() {
        ValueSetAccessorR4 accessor = newAccessor(newFullValueSet());
        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // sanity check on the wrapped model type
    // ------------------------------------------------------------------

    @Test
    public void accessorImplementsIValueSetAccessor() {
        ValueSetAccessorR4 accessor = newAccessor(newFullValueSet());
        assertThat(accessor, Matchers.instanceOf(IValueSetAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IMetadataResourceAccessor.class));
    }
}
