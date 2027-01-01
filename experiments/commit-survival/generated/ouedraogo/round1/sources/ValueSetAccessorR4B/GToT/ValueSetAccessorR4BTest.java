/*
 * Unit tests for ValueSetAccessorR4B.
 *
 * Model objects (ValueSet, ValueSet.Compose) are always real instances; only the
 * IAccessorCache - for which the supplied API surface exposes no implementation -
 * and the accessor the cache hands back are test doubles.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ValueSetAccessorR4B}.
 */
public class ValueSetAccessorR4BTest {

    private static final String TEST_URL = "http://fhlintstone.example.org/fhir/ValueSet/example";
    private static final String TEST_NAME = "Example Value Set";
    private static final String TEST_DESCRIPTION = "A value set that is only used by unit tests.";

    private IAccessorCache cache;
    private ValueSet valueSet;
    private ValueSetAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        valueSet = new ValueSet();
        accessor = new ValueSetAccessorR4B(cache, valueSet);
    }

    /**
     * Makes the cache hand out a dedicated compose accessor for the given compose element.
     *
     * @return the accessor that {@link ValueSetAccessorR4B#getCompose()} should return
     */
    private IValueSetComposeComponentAccessor stubComposeLookup(final ValueSet.Compose compose) {
        final IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class))
                .thenReturn(composeAccessor);
        return composeAccessor;
    }

    // ------------------------------------------------------------------
    // Constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesAnIValueSetAccessorAroundTheGivenValueSet() {
        final ValueSet model = new ValueSet();
        final ValueSetAccessorR4B underTest = new ValueSetAccessorR4B(cache, model);

        assertNotNull(underTest);
        assertNotNull(underTest.toString());

        // type hierarchy of the accessor
        assertTrue(underTest instanceof IValueSetAccessor);
        assertTrue(underTest instanceof IMetadataResourceAccessor);
        assertTrue(underTest instanceof ICanonicalResourceAccessor);
        assertTrue(underTest instanceof IDomainResourceAccessor);
        assertTrue(underTest instanceof IResourceAccessor);
        assertTrue(underTest instanceof IBaseAccessor);
        assertTrue(underTest instanceof IAccessor);
        assertTrue(underTest instanceof CanonicalResourceAccessorR4B);
        assertTrue(underTest instanceof DomainResourceAccessorR4B);
        assertTrue(underTest instanceof ResourceAccessorR4B);
        assertTrue(underTest instanceof BaseAccessorR4B);
        assertTrue(underTest instanceof Accessor);
    }

    @Test
    public void aBareValueSetYieldsEmptyOptionalsForEveryAccessorMethod() {
        // nothing has been set on the wrapped ValueSet at all
        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertFalse(accessor.getDescription().isPresent());
        assertFalse(accessor.getCompose().isPresent());

        assertThat(accessor.getName(), is(Optional.empty()));
        assertThat(accessor.getUrl(), is(Optional.empty()));
        assertThat(accessor.getDescription(), is(Optional.empty()));
        assertThat(accessor.getCompose(), is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsTheNameOfTheWrappedValueSet() {
        valueSet.setName(TEST_NAME);

        assertEquals(Optional.of(TEST_NAME), accessor.getName());
        assertThat(accessor.getName(), is(Optional.of(TEST_NAME)));
    }

    @Test
    public void getNameIsEmptyWhenNoNameIsSet() {
        valueSet.setUrl(TEST_URL);
        valueSet.setDescription(TEST_DESCRIPTION);

        assertFalse(accessor.getName().isPresent());
        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void getNameReportsAnEmptyStringAsAPresentValue() {
        // HAPI's hasName() is a plain null check, so "" is a *present* value
        valueSet.setName("");

        assertTrue(accessor.getName().isPresent());
        assertEquals(Optional.of(""), accessor.getName());
        assertEquals("", accessor.getName().get());
    }

    @Test
    public void getNameKeepsWhitespaceAndUnicodeCharactersIntact() {
        final String tricky = "\tÜnïcödé\nName – 中文 \uD83D\uDE80 ";
        valueSet.setName(tricky);

        assertEquals(Optional.of(tricky), accessor.getName());
        assertTrue(accessor.getName().get().contains("\n"));
        assertTrue(accessor.getName().get().startsWith("\t"));
        assertTrue(accessor.getName().get().endsWith(" "));
    }

    @Test
    public void getNameFollowsLaterChangesOfTheWrappedValueSet() {
        assertFalse(accessor.getName().isPresent());

        valueSet.setName("Late Name");
        assertEquals(Optional.of("Late Name"), accessor.getName());

        valueSet.setName("Another Name");
        assertEquals(Optional.of("Another Name"), accessor.getName());

        valueSet.setName(null);
        assertFalse(accessor.getName().isPresent());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsTheUrlOfTheWrappedValueSet() {
        valueSet.setUrl(TEST_URL);

        assertEquals(Optional.of(TEST_URL), accessor.getUrl());
        assertThat(accessor.getUrl(), is(Optional.of(TEST_URL)));
    }

    @Test
    public void getUrlIsEmptyWhenNoUrlIsSet() {
        valueSet.setName(TEST_NAME);
        valueSet.setDescription(TEST_DESCRIPTION);

        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsTheDescriptionOfTheWrappedValueSet() {
        valueSet.setDescription(TEST_DESCRIPTION);

        assertEquals(Optional.of(TEST_DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void getDescriptionIsEmptyWhenNoDescriptionIsSet() {
        valueSet.setName(TEST_NAME);
        valueSet.setUrl(TEST_URL);

        assertFalse(accessor.getDescription().isPresent());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void nameUrlAndDescriptionAreResolvedIndependently() {
        valueSet.setDescription(TEST_DESCRIPTION);

        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.of(TEST_DESCRIPTION), accessor.getDescription());

        valueSet.setUrl(TEST_URL);
        assertFalse(accessor.getName().isPresent());
        assertEquals(Optional.of(TEST_URL), accessor.getUrl());
        assertEquals(Optional.of(TEST_DESCRIPTION), accessor.getDescription());
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void getComposeReturnsTheCachedAccessorWhenComposeIsSet() {
        final ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setCompose(compose);
        final IValueSetComposeComponentAccessor expected = stubComposeLookup(compose);

        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void getComposeIsEmptyWhenNoComposeIsSet() {
        valueSet.setName(TEST_NAME);
        valueSet.setUrl(TEST_URL);

        assertFalse(accessor.getCompose().isPresent());
        assertEquals(Optional.empty(), accessor.getCompose());
        Mockito.verifyZeroInteractions(cache);
    }

    @Test
    public void getComposeIsPresentEvenForAnEmptyComposeElement() {
        // a compose element without any include/exclude child is still "there"
        final ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setCompose(compose);
        final IValueSetComposeComponentAccessor expected = stubComposeLookup(compose);

        assertTrue(accessor.getCompose().isPresent());
        assertSame(expected, accessor.getCompose().get());
    }

    @Test
    public void getComposeResolvesTheCurrentComposeElementOnEveryCall() {
        final ValueSet.Compose firstCompose = new ValueSet.Compose();
        final ValueSet.Compose secondCompose = new ValueSet.Compose();
        final IValueSetComposeComponentAccessor first = stubComposeLookup(firstCompose);
        final IValueSetComposeComponentAccessor second = stubComposeLookup(secondCompose);

        valueSet.setCompose(firstCompose);
        assertSame(first, accessor.getCompose().get());

        valueSet.setCompose(secondCompose);
        assertSame(second, accessor.getCompose().get());

        Mockito.verify(cache).getAccessor(firstCompose, IValueSetComposeComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondCompose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void getComposeFailsFastWhenTheCacheCannotProvideAnAccessor() {
        final ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setCompose(compose);
        // the cache is intentionally not stubbed -> it returns null -> Optional.of(null) rejects it

        try {
            accessor.getCompose();
            fail("expected a NullPointerException when the cache cannot provide an accessor");
        } catch (final NullPointerException expected) {
            // documented current behaviour: the accessor wraps the cache result with Optional.of(...)
        }
    }

    // ------------------------------------------------------------------
    // Cross cutting behaviour
    // ------------------------------------------------------------------

    @Test
    public void gettersDoNotModifyTheWrappedValueSet() {
        final ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setName(TEST_NAME);
        valueSet.setCompose(compose);
        stubComposeLookup(compose);

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();
        accessor.getCompose();

        assertTrue(valueSet.hasName());
        assertEquals(TEST_NAME, valueSet.getName());
        assertFalse(valueSet.hasUrl());
        assertFalse(valueSet.hasDescription());
        assertTrue(valueSet.hasCompose());
        assertSame(compose, valueSet.getCompose());
    }

    @Test
    public void twoAccessorsOverDifferentValueSetsAreIndependent() {
        final ValueSet otherValueSet = new ValueSet();
        otherValueSet.setUrl(TEST_URL);
        final ValueSetAccessorR4B otherAccessor = new ValueSetAccessorR4B(cache, otherValueSet);

        valueSet.setName("Only First");
        assertEquals(Optional.of("Only First"), accessor.getName());
        assertFalse(otherAccessor.getName().isPresent());

        otherValueSet.setName("Only Second");
        assertEquals(Optional.of("Only First"), accessor.getName());
        assertEquals(Optional.of("Only Second"), otherAccessor.getName());
        assertEquals(Optional.of(TEST_URL), otherAccessor.getUrl());
    }

    @Test
    public void repeatedCallsReturnConsistentResults() {
        valueSet.setName(TEST_NAME);
        valueSet.setUrl(TEST_URL);
        valueSet.setDescription(TEST_DESCRIPTION);
        final ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setCompose(compose);
        final IValueSetComposeComponentAccessor expected = stubComposeLookup(compose);

        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(accessor.getUrl(), accessor.getUrl());
        assertEquals(accessor.getDescription(), accessor.getDescription());
        assertEquals(accessor.getCompose(), accessor.getCompose());

        assertSame(expected, accessor.getCompose().get());
        assertThat(accessor.getName(), is(not(Optional.empty())));
    }

    @Test
    public void equalsAndHashCodeAreAtLeastReflexive() {
        // NOTE: cross instance equality semantics depend on the inherited Lombok
        // @EqualsAndHashCode(callSuper = true) chain, which is outside the supplied
        // API surface, so only reflexive behaviour and hash stability are pinned down.
        assertEquals(accessor, accessor);

        final int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());

        valueSet.setName(TEST_NAME);
        assertEquals(accessor, accessor);
        assertEquals(firstHash, accessor.hashCode());
    }
}
