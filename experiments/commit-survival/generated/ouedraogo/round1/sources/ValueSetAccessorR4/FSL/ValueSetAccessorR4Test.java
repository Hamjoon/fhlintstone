package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ValueSetAccessorR4}.
 */
public class ValueSetAccessorR4Test {

    /**
     * A cache is required by the casting constructor; it is only handed out again
     * by {@link ValueSetAccessorR4#getCompose()}, therefore a stub is sufficient here.
     */
    private final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

    private ValueSetAccessorR4 newAccessor(final ValueSet valueSet) {
        return new ValueSetAccessorR4(cache, valueSet);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameIfPresent() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("SomeValueSetName");

        final Optional<String> name = newAccessor(valueSet).getName();

        assertTrue(name.isPresent());
        assertThat(name.get(), equalTo("SomeValueSetName"));
    }

    @Test
    public void testGetNameIfEmpty() {
        final ValueSet valueSet = new ValueSet();

        final Optional<String> name = newAccessor(valueSet).getName();

        assertFalse(name.isPresent());
        assertThat(name, equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetNameWithEmptyStringValue() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("");

        final Optional<String> name = newAccessor(valueSet).getName();

        assertTrue(name.isPresent());
        assertThat(name.get(), equalTo(""));
    }

    @Test
    public void testGetNameIsStableAcrossInvocations() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("StableName");

        final ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertThat(accessor.getName(), equalTo(accessor.getName()));
        assertThat(accessor.getName(), equalTo(Optional.of("StableName")));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlIfPresent() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/fhir/ValueSet/example");

        final Optional<String> url = newAccessor(valueSet).getUrl();

        assertTrue(url.isPresent());
        assertThat(url.get(), equalTo("http://example.org/fhir/ValueSet/example"));
    }

    @Test
    public void testGetUrlIfEmpty() {
        final ValueSet valueSet = new ValueSet();

        final Optional<String> url = newAccessor(valueSet).getUrl();

        assertFalse(url.isPresent());
        assertThat(url, equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetUrlWithEmptyStringValue() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("");

        final Optional<String> url = newAccessor(valueSet).getUrl();

        assertTrue(url.isPresent());
        assertThat(url.get(), equalTo(""));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionIfPresent() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setDescription("A short description");

        final Optional<String> description = newAccessor(valueSet).getDescription();

        assertTrue(description.isPresent());
        assertThat(description.get(), equalTo("A short description"));
    }

    @Test
    public void testGetDescriptionIfEmpty() {
        final ValueSet valueSet = new ValueSet();

        final Optional<String> description = newAccessor(valueSet).getDescription();

        assertFalse(description.isPresent());
        assertThat(description, equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetDescriptionWithEmptyStringValue() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setDescription("");

        final Optional<String> description = newAccessor(valueSet).getDescription();

        assertTrue(description.isPresent());
        assertThat(description.get(), equalTo(""));
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeIfPresent() {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();
        compose.addInclude();
        compose.addExclude();
        valueSet.setCompose(compose);

        final IValueSetComposeComponentAccessor expectedAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class)))
                .thenReturn(expectedAccessor);

        final Optional<IValueSetComposeComponentAccessor> result = newAccessor(valueSet).getCompose();

        assertTrue(result.isPresent());
        assertSame(expectedAccessor, result.get());
        Mockito.verify(cache).getAccessor(Mockito.same(compose),
                Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    @Test
    public void testGetComposeIfPresentButEmpty() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setCompose(new ValueSet.ComposeComponent());

        final IValueSetComposeComponentAccessor expectedAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ComposeComponent.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class)))
                .thenReturn(expectedAccessor);

        final Optional<IValueSetComposeComponentAccessor> result = newAccessor(valueSet).getCompose();

        assertTrue(result.isPresent());
        assertThat(result.get(), sameInstance(expectedAccessor));
    }

    @Test
    public void testGetComposeIfEmpty() {
        final ValueSet valueSet = new ValueSet();

        final Optional<IValueSetComposeComponentAccessor> result = newAccessor(valueSet).getCompose();

        assertFalse(result.isPresent());
        assertThat(result, equalTo(Optional.<IValueSetComposeComponentAccessor>empty()));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IValueSetComposeComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // general / inherited behaviour
    // ------------------------------------------------------------------

    @Test
    public void testAccessorWrapsGivenValueSet() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("WrappedValueSet");

        final ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(ValueSetAccessorR4.class));
        assertThat(accessor, instanceOf(IValueSetAccessor.class));
        assertThat(accessor, instanceOf(MetadataResourceAccessorR4.class));
        assertThat(accessor.getId(), not(sameInstance(Optional.of("does-not-matter"))));
    }

    @Test
    public void testTwoAccessorsForDifferentValueSetsAreNotTheSame() {
        final ValueSet first = new ValueSet();
        first.setName("First");
        final ValueSet second = new ValueSet();
        second.setName("Second");

        final ValueSetAccessorR4 firstAccessor = newAccessor(first);
        final ValueSetAccessorR4 secondAccessor = newAccessor(second);

        assertNotNull(firstAccessor);
        assertNotNull(secondAccessor);
        assertThat(firstAccessor, not(sameInstance(secondAccessor)));
        assertThat(firstAccessor.getName(), equalTo(Optional.of("First")));
        assertThat(secondAccessor.getName(), equalTo(Optional.of("Second")));
    }

    @Test
    public void testToStringIsAvailable() {
        final ValueSetAccessorR4 accessor = newAccessor(new ValueSet());

        assertThat(accessor.toString(), notNullValue());
    }

    @Test
    public void testAllOptionalAccessorsOnFullyPopulatedValueSet() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("FullValueSet");
        valueSet.setUrl("http://example.org/fhir/ValueSet/full");
        valueSet.setDescription("Full description");
        valueSet.setCompose(new ValueSet.ComposeComponent());

        final IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ValueSet.ComposeComponent.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class)))
                .thenReturn(composeAccessor);

        final ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertThat(accessor.getName(), equalTo(Optional.of("FullValueSet")));
        assertThat(accessor.getUrl(), equalTo(Optional.of("http://example.org/fhir/ValueSet/full")));
        assertThat(accessor.getDescription(), equalTo(Optional.of("Full description")));
        assertThat(accessor.getCompose(), equalTo(Optional.of(composeAccessor)));
    }
}
