package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ValueSetAccessorR4}.
 *
 * <p>The suite covers
 * <ul>
 *   <li>the casting constructor and the resulting type hierarchy,</li>
 *   <li>every declared accessor ({@code getName}, {@code getUrl}, {@code getDescription},
 *       {@code getCompose}) in its “element present” and “element absent” flavour,</li>
 *   <li>data boundaries (explicitly empty primitives, unicode, very long texts, live changes of
 *       the wrapped model),</li>
 *   <li>the collaboration with the {@link IAccessorCache} performed by {@code getCompose()},</li>
 *   <li>error scenarios (null wrapped model, null answer of the cache).</li>
 * </ul>
 *
 * <p>No mocking framework is used: the cache collaborator is a small hand written recorder that
 * only implements the two methods declared by {@link IAccessorCache}.
 */
public class ValueSetAccessorR4Test {

    private static final String ID = "example-value-set";
    private static final String NAME = "Example Value Set";
    private static final String URL = "http://example.org/fhir/ValueSet/example";
    private static final String DESCRIPTION = "An example value set used for unit testing purposes.";

    private StubAccessorCache cache;

    @Before
    public void setUp() {
        cache = new StubAccessorCache();
    }

    // ------------------------------------------------------------------
    // helpers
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

    private ValueSetAccessorR4 newAccessor(ValueSet valueSet) {
        return new ValueSetAccessorR4(cache, valueSet);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesValueSetAccessorForGivenValueSet() {
        ValueSet valueSet = populatedValueSet();

        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertNotNull(accessor);
        assertTrue("accessor must implement IValueSetAccessor", accessor instanceof IValueSetAccessor);
        assertTrue("accessor must extend MetadataResourceAccessorR4",
                accessor instanceof MetadataResourceAccessorR4);
        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void constructorAcceptsValueSetWithoutAnyContent() {
        ValueSetAccessorR4 accessor = newAccessor(emptyValueSet());

        assertThat(accessor.getName(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(accessor.getCompose(),
                Matchers.equalTo(Optional.<IValueSetComposeComponentAccessor>empty()));
    }

    @Test
    public void repeatedCallsAreStableAndDoNotMutateState() {
        ValueSetAccessorR4 accessor = newAccessor(populatedValueSet());

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(NAME), accessor.getName());
            assertEquals(Optional.of(URL), accessor.getUrl());
            assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        }
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsPresentOptionalIfNameIsSet() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setName(NAME);
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertTrue(valueSet.hasName());
        assertTrue(accessor.getName().isPresent());
        assertEquals(NAME, accessor.getName().get());
    }

    @Test
    public void getNameReturnsEmptyOptionalIfNameIsNotSet() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setUrl(URL); // unrelated element must not leak into getName()
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertFalse(valueSet.hasName());
        assertThat(accessor.getName(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void getNameReportsExplicitlySetEmptyNameAsPresent() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setName("");
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        // HAPI keeps an (empty) element behind setName(""), hence hasName() is true and the
        // accessor must report a present - but empty - value. "empty" is not "absent".
        assertTrue(valueSet.hasName());
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("")));
    }

    @Test
    public void getNameKeepsSpecialCharactersAndUnicode() {
        String exotic = "Blutgruppe \"AB-Rh\" \u00e4\u00f6\u00fc\u00df \u20ac\n\t/ & <> %";
        ValueSet valueSet = emptyValueSet();
        valueSet.setName(exotic);

        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(exotic)));
    }

    @Test
    public void getNameTracksLaterChangesOfTheWrappedValueSet() {
        ValueSet valueSet = emptyValueSet();
        ValueSetAccessorR4 accessor = newAccessor(valueSet);
        assertThat(accessor.getName(), Matchers.equalTo(Optional.<String>empty()));

        valueSet.setName(NAME);
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(NAME)));

        valueSet.setName("Renamed");
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("Renamed")));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsPresentOptionalIfUrlIsSet() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setUrl(URL);
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertTrue(valueSet.hasUrl());
        assertTrue(accessor.getUrl().isPresent());
        assertEquals(URL, accessor.getUrl().get());
    }

    @Test
    public void getUrlReturnsEmptyOptionalIfUrlIsNotSet() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setName(NAME); // unrelated element must not leak into getUrl()
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertFalse(valueSet.hasUrl());
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void getUrlKeepsVersionedCanonicals() {
        String canonical = "http://example.org/fhir/ValueSet/example|2.1.0#/some/fragment?a=b&c=d";
        ValueSet valueSet = emptyValueSet();
        valueSet.setUrl(canonical);

        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(canonical)));
    }

    @Test
    public void getUrlTracksLaterChangesOfTheWrappedValueSet() {
        ValueSet valueSet = emptyValueSet();
        ValueSetAccessorR4 accessor = newAccessor(valueSet);
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.<String>empty()));

        valueSet.setUrl(URL);
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(URL)));

        valueSet.setUrl("http://example.org/fhir/ValueSet/other");
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of("http://example.org/fhir/ValueSet/other")));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsPresentOptionalIfDescriptionIsSet() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setDescription(DESCRIPTION);
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertTrue(valueSet.hasDescription());
        assertTrue(accessor.getDescription().isPresent());
        assertEquals(DESCRIPTION, accessor.getDescription().get());
    }

    @Test
    public void getDescriptionReturnsEmptyOptionalIfDescriptionIsNotSet() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setName(NAME);
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertFalse(valueSet.hasDescription());
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void getDescriptionHandlesVeryLongTexts() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            builder.append("lorem ipsum dolor sit amet ");
        }
        String longText = builder.toString();

        ValueSet valueSet = emptyValueSet();
        valueSet.setDescription(longText);
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertTrue(accessor.getDescription().isPresent());
        assertEquals(longText, accessor.getDescription().get());
    }

    @Test
    public void getDescriptionTracksLaterChangesOfTheWrappedValueSet() {
        ValueSet valueSet = emptyValueSet();
        ValueSetAccessorR4 accessor = newAccessor(valueSet);
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.<String>empty()));

        valueSet.setDescription(DESCRIPTION);
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.of(DESCRIPTION)));
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void getComposeReturnsEmptyOptionalIfComposeIsNotSet() {
        ValueSet valueSet = populatedValueSet();
        ValueSetAccessorR4 accessor = newAccessor(valueSet);
        int lookupsAfterConstruction = cache.lookupCount();

        assertFalse(valueSet.hasCompose());
        assertThat(accessor.getCompose(),
                Matchers.equalTo(Optional.<IValueSetComposeComponentAccessor>empty()));
        assertEquals("no cache lookup may happen without a compose element",
                lookupsAfterConstruction, cache.lookupCount());
    }

    @Test
    public void getComposeDelegatesLookupToCacheWhenComposeIsPresent() {
        ValueSet valueSet = populatedValueSet();
        ValueSet.Compose compose = new ValueSet.Compose();
        valueSet.setCompose(compose);

        ValueSetAccessorR4 accessor = newAccessor(valueSet);
        int lookupsAfterConstruction = cache.lookupCount();

        assertTrue(valueSet.hasCompose());

        try {
            accessor.getCompose();
            fail("the stub cache knows no compose accessor, therefore Optional.of(null) must fail");
        } catch (NullPointerException expected) {
            // Characterisation of the current implementation: a null answer of the cache is not
            // tolerated by Optional.of(...).
        }

        assertEquals("exactly one cache lookup may be performed",
                lookupsAfterConstruction + 1, cache.lookupCount());
        assertSame("the compose element itself must be handed to the cache",
                compose, cache.lastRequestedModelObject());
        assertSame("the compose component accessor type must be requested",
                IValueSetComposeComponentAccessor.class, cache.lastRequestedAccessorType());
    }

    // ------------------------------------------------------------------
    // error scenarios / inherited behaviour
    // ------------------------------------------------------------------

    @Test
    public void nullValueSetIsRejectedOrCausesFailureOnFirstAccess() {
        try {
            ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, null);
            try {
                accessor.getName();
                fail("accessing a null wrapped ValueSet must not succeed");
            } catch (NullPointerException expected) {
                // accepted: the accessor keeps the null model and fails on first dereference
            }
        } catch (RuntimeException rejected) {
            // accepted: the constructor refuses the null model right away
        }
    }

    @Test
    public void inheritedIdHandlingReflectsTheValueSetId() {
        ValueSet valueSet = emptyValueSet();
        valueSet.setId(ID);
        ValueSetAccessorR4 accessor = newAccessor(valueSet);

        assertEquals(Optional.of(ID), accessor.getId());

        ValueSetAccessorR4 withoutId = newAccessor(emptyValueSet());
        assertThat(withoutId.getId(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void inheritedBaseAccessorsRemainUsable() {
        ValueSetAccessorR4 accessor = newAccessor(populatedValueSet());

        assertNotNull(accessor.children());
        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // test doubles (hand written, no mocking framework)
    // ------------------------------------------------------------------

    /**
     * Records every cache lookup and answers {@code null} for all of them, which makes the
     * collaboration between {@link ValueSetAccessorR4} and the cache observable.
     */
    private static final class StubAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<Object>();
        private final List<Class<?>> requestedAccessorTypes = new ArrayList<Class<?>>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedModelObjects.add(modelObject);
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            requestedAccessorTypes.add(accessorType);
            return null;
        }

        int lookupCount() {
            return requestedModelObjects.size();
        }

        Object lastRequestedModelObject() {
            if (requestedModelObjects.isEmpty()) {
                return null;
            }
            return requestedModelObjects.get(requestedModelObjects.size() - 1);
        }

        Class<?> lastRequestedAccessorType() {
            if (requestedAccessorTypes.isEmpty()) {
                return null;
            }
            return requestedAccessorTypes.get(requestedAccessorTypes.size() - 1);
        }
    }
}
