package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ValueSetAccessorR4B}.
 */
public class ValueSetAccessorR4BTest {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        // the cache is only used as a collaborator, therefore a plain mock is enough here
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    private ValueSetAccessorR4B newAccessor(final ValueSet valueSet) {
        return new ValueSetAccessorR4B(this.cache, valueSet);
    }

    // ------------------------------------------------------------------
    // constructor / wiring
    // ------------------------------------------------------------------

    @Test
    public void testConstructorStoresWrappedValueSetAndTypes() throws Exception {
        final ValueSet valueSet = new ValueSet();

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertNotNull(accessor);
        assertTrue("must implement IValueSetAccessor", accessor instanceof IValueSetAccessor);
        assertTrue("must extend CanonicalResourceAccessorR4B",
                accessor instanceof CanonicalResourceAccessorR4B);

        final Field field = ValueSetAccessorR4B.class.getDeclaredField("valueSet");
        field.setAccessible(true);
        assertSame("the wrapped ValueSet must be kept", valueSet, field.get(accessor));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameIsEmptyIfNameIsNotSet() {
        final ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertFalse(accessor.getName().isPresent());
        assertThat(accessor.getName(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetNameReturnsNameIfSet() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("LocalValueSetName");

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertTrue(accessor.getName().isPresent());
        assertThat(accessor.getName().get(), is("LocalValueSetName"));
        // repeated calls must deliver the same result
        assertThat(accessor.getName(), is(Optional.of("LocalValueSetName")));
    }

    @Test
    public void testGetNameReturnsEmptyStringIfNameIsEmptyString() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("");

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertTrue(accessor.getName().isPresent());
        assertThat(accessor.getName(), is(Optional.of("")));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlIsEmptyIfUrlIsNotSet() {
        final ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertFalse(accessor.getUrl().isPresent());
        assertThat(accessor.getUrl(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetUrlReturnsUrlIfSet() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/fhir/ValueSet/my-valueset");

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertTrue(accessor.getUrl().isPresent());
        assertThat(accessor.getUrl().get(), is("http://example.org/fhir/ValueSet/my-valueset"));
    }

    @Test
    public void testGetUrlReturnsEmptyStringIfUrlIsEmptyString() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("");

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertThat(accessor.getUrl(), is(Optional.of("")));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionIsEmptyIfDescriptionIsNotSet() {
        final ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertFalse(accessor.getDescription().isPresent());
        assertThat(accessor.getDescription(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetDescriptionReturnsDescriptionIfSet() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setDescription("A short description of the value set");

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertTrue(accessor.getDescription().isPresent());
        assertThat(accessor.getDescription().get(), is("A short description of the value set"));
    }

    @Test
    public void testGetDescriptionReturnsEmptyStringIfDescriptionIsEmptyString() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setDescription("");

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertThat(accessor.getDescription(), is(Optional.of("")));
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeIsEmptyIfComposeIsNotSet() {
        final ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertFalse(accessor.getCompose().isPresent());
        assertThat(accessor.getCompose(), is(Optional.<IValueSetComposeComponentAccessor>empty()));

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(Object.class), Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    @Test
    public void testGetComposeReturnsCachedAccessorIfComposeIsSet() {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ConceptSetComponent compose = new ValueSet.ConceptSetComponent();
        valueSet.setCompose(compose);

        final IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same((Object) compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(expected);

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertThat(result, is(notNullValue()));
        assertTrue(result.isPresent());
        assertSame("the accessor of the compose element must come from the cache", expected, result.get());

        Mockito.verify(this.cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void testGetComposeWithPopulatedComposeElement() {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ConceptSetComponent compose = new ValueSet.ConceptSetComponent();
        compose.addInclude();
        valueSet.setCompose(compose);
        valueSet.setName("PopulatedValueSet");

        final IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(Object.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(expected);

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertTrue(accessor.getCompose().isPresent());
        assertEquals(1, valueSet.getCompose().getInclude().size());
        // the optional name/url/description must be independent of the compose
        assertThat(accessor.getName(), is(Optional.of("PopulatedValueSet")));
        assertThat(accessor.getUrl(), is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // combination of all properties
    // ------------------------------------------------------------------

    @Test
    public void testAllPropertiesAreIndependentOfEachOther() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("name-only");

        final ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertThat(accessor.getName(), is(Optional.of("name-only")));
        assertThat(accessor.getUrl(), is(Optional.<String>empty()));
        assertThat(accessor.getDescription(), is(Optional.<String>empty()));
        assertThat(accessor.getCompose(), is(Optional.<IValueSetComposeComponentAccessor>empty()));
    }

    @Test
    public void testTwoAccessorsOnDifferentValueSetsDoNotShareState() {
        final ValueSet first = new ValueSet();
        first.setName("first");
        first.setUrl("http://example.org/first");

        final ValueSet second = new ValueSet();
        second.setDescription("second");

        final ValueSetAccessorR4B firstAccessor = newAccessor(first);
        final ValueSetAccessorR4B secondAccessor = newAccessor(second);

        assertThat(firstAccessor.getName(), is(Optional.of("first")));
        assertThat(firstAccessor.getUrl(), is(Optional.of("http://example.org/first")));
        assertThat(firstAccessor.getDescription(), is(Optional.<String>empty()));

        assertThat(secondAccessor.getName(), is(Optional.<String>empty()));
        assertThat(secondAccessor.getUrl(), is(Optional.<String>empty()));
        assertThat(secondAccessor.getDescription(), is(Optional.of("second")));
    }
}
