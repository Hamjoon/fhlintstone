package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit 4 tests for {@link ValueSetAccessorR5}.
 *
 * <p>The tests instantiate real {@link ValueSet} resources of the HL7 FHIR R5 model and wrap
 * them in a small, hand written {@link IAccessorCache} implementation (no mocking of library
 * types is used).</p>
 */
public class ValueSetAccessorR5Test {

    private static final String NAME = "Local Blood Group Value Set";
    private static final String URL = "http://example.org/fhir/ValueSet/local-blood-group";
    private static final String DESCRIPTION = "A locally defined blood group value set";

    private RecordingAccessorCache cache;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ValueSet emptyValueSet() {
        return new ValueSet();
    }

    private static ValueSet fullyPopulatedValueSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName(NAME);
        valueSet.setUrl(URL);
        valueSet.setDescription(DESCRIPTION);
        return valueSet;
    }

    private static ValueSet valueSetWithCompose() {
        ValueSet valueSet = fullyPopulatedValueSet();
        valueSet.setCompose(new ValueSet.ValueSetComposeComponent());
        return valueSet;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenValueSet() {
        ValueSet valueSet = fullyPopulatedValueSet();

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IValueSetAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof MetadataResourceAccessorR5);
        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void constructorCreatesIndependentAccessorsForDistinctValueSets() {
        ValueSet firstValueSet = fullyPopulatedValueSet();
        ValueSet secondValueSet = fullyPopulatedValueSet();

        ValueSetAccessorR5 first = new ValueSetAccessorR5(cache, firstValueSet);
        ValueSetAccessorR5 second = new ValueSetAccessorR5(cache, secondValueSet);

        assertNotSame(first, second);
        assertEquals(first.getName(), second.getName());
    }

    @Test
    public void constructorExposesInheritedResourceId() {
        ValueSet valueSet = fullyPopulatedValueSet();
        valueSet.setId("blood-group-vs");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of("blood-group-vs"), accessor.getId());
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsEmptyWhenNameIsNotSet() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, emptyValueSet());

        Optional<String> name = accessor.getName();

        assertNotNull(name);
        assertFalse(name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void getNameReturnsTheSetName() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, fullyPopulatedValueSet());

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(NAME, accessor.getName().get());
    }

    @Test
    public void getNamePreservesWhitespaceOnlyNames() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName("   \t ");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of("   \t "), accessor.getName());
    }

    @Test
    public void getNamePreservesUnicodeMarkupAndSpecialCharacters() {
        String name = "Blutgruppe „Ö“ – ✓ 日本語\n<b>tag</b> & \"quotes\" %s %n";
        ValueSet valueSet = new ValueSet();
        valueSet.setName(name);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of(name), accessor.getName());
    }

    @Test
    public void getNameIsIdempotent() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, fullyPopulatedValueSet());

        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(Optional.of(NAME), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsEmptyWhenUrlIsNotSet() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, emptyValueSet());

        Optional<String> url = accessor.getUrl();

        assertNotNull(url);
        assertFalse(url.isPresent());
        assertEquals(Optional.empty(), url);
    }

    @Test
    public void getUrlReturnsTheSetUrl() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, fullyPopulatedValueSet());

        assertEquals(Optional.of(URL), accessor.getUrl());
    }

    @Test
    public void getUrlKeepsQueryParametersAndFragments() {
        String url = "http://example.org/fhir/ValueSet/local?version=1.0&_format=json#selecting";
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(url);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of(url), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsEmptyWhenDescriptionIsNotSet() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, emptyValueSet());

        Optional<String> description = accessor.getDescription();

        assertNotNull(description);
        assertFalse(description.isPresent());
        assertEquals(Optional.empty(), description);
    }

    @Test
    public void getDescriptionReturnsTheSetDescription() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, fullyPopulatedValueSet());

        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void getDescriptionReturnsVeryLongTextUnchanged() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            builder.append("lorem ipsum dolor sit amet ");
        }
        String longDescription = builder.toString();

        ValueSet valueSet = new ValueSet();
        valueSet.setDescription(longDescription);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of(longDescription), accessor.getDescription());
        assertEquals(longDescription.length(), accessor.getDescription().get().length());
    }

    // ------------------------------------------------------------------
    // combinations / independence of the fields
    // ------------------------------------------------------------------

    @Test
    public void allAccessorsAreEmptyForAnEmptyValueSet() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, emptyValueSet());

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getCompose());
    }

    @Test
    public void accessorsReportEachFieldIndependently() {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(URL);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertFalse(accessor.getName().isPresent());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void nameAndDescriptionCanBeSetWithoutUrl() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName(NAME);
        valueSet.setDescription(DESCRIPTION);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // live wrapper semantics
    // ------------------------------------------------------------------

    @Test
    public void changesAppliedToTheWrappedValueSetAreVisible() {
        ValueSet valueSet = new ValueSet();
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());

        valueSet.setName("Renamed");
        valueSet.setUrl("http://example.org/fhir/ValueSet/renamed");
        valueSet.setDescription("Updated description");

        assertEquals(Optional.of("Renamed"), accessor.getName());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/renamed"), accessor.getUrl());
        assertEquals(Optional.of("Updated description"), accessor.getDescription());
    }

    @Test
    public void clearingAValueTurnsTheAccessorsBackToEmpty() {
        ValueSet valueSet = fullyPopulatedValueSet();
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());

        valueSet.setName(null);
        valueSet.setUrl(null);
        valueSet.setDescription(null);

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void getComposeReturnsEmptyWhenComposeIsAbsent() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, fullyPopulatedValueSet());
        cache.reset();

        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        assertNotNull(compose);
        assertFalse(compose.isPresent());
        assertEquals(Optional.empty(), compose);
        assertEquals("getCompose() must not consult the cache when no compose element exists",
                0, cache.getTotalCallCount());
    }

    @Test
    public void getComposeDelegatesToTheCacheForAnExistingCompose() {
        ValueSet valueSet = valueSetWithCompose();
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        // ignore anything the constructor may have triggered on the cache
        cache.reset();

        NullPointerException thrown = null;
        try {
            accessor.getCompose();
        } catch (NullPointerException e) {
            thrown = e;
        }

        // the stub cache returns null for unknown model objects and the accessor wraps the
        // result with Optional.of(..), which rejects null values
        assertNotNull("Expected a missing cache entry to surface as a NullPointerException", thrown);
        assertSame(valueSet.getCompose(), cache.getLastModelObject());
        assertEquals(IValueSetComposeComponentAccessor.class, cache.getLastAccessorType());
        assertEquals(1, cache.getTypedAccessorCallCount());
    }

    @Test
    public void getComposeStaysEmptyWhenTheComposeElementIsRemovedAgain() {
        ValueSet valueSet = valueSetWithCompose();
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);
        cache.reset();

        valueSet.setCompose(null);

        assertEquals(Optional.empty(), accessor.getCompose());
        assertEquals(0, cache.getTotalCallCount());
        assertNull(valueSet.getCompose());
    }

    // ------------------------------------------------------------------
    // cache interaction of the scalar accessors
    // ------------------------------------------------------------------

    @Test
    public void scalarAccessorsNeverConsultTheCache() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSetWithCompose());
        cache.reset();

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();

        assertEquals(0, cache.getTotalCallCount());
    }

    // ------------------------------------------------------------------
    // object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndHashCodeIsStable() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, fullyPopulatedValueSet());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void accessorsWrappingTheSameCacheAndResourceAreEqual() {
        ValueSet valueSet = fullyPopulatedValueSet();

        ValueSetAccessorR5 first = new ValueSetAccessorR5(cache, valueSet);
        ValueSetAccessorR5 second = new ValueSetAccessorR5(cache, valueSet);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void accessorIsNotEqualToNullNorToAForeignObject() {
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, fullyPopulatedValueSet());

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(NAME));
    }

    @Test
    public void accessorsWithDifferentCacheAndDifferentResourceAreNotEqual() {
        ValueSet firstValueSet = fullyPopulatedValueSet();

        ValueSet secondValueSet = new ValueSet();
        secondValueSet.setName("Other value set");
        secondValueSet.setUrl("http://example.org/fhir/ValueSet/other");

        ValueSetAccessorR5 first = new ValueSetAccessorR5(cache, firstValueSet);
        ValueSetAccessorR5 second =
                new ValueSetAccessorR5(new RecordingAccessorCache(), secondValueSet);

        assertFalse(first.equals(second));
    }

    // ------------------------------------------------------------------
    // test support: minimal, hand written cache implementation
    // ------------------------------------------------------------------

    /**
     * Records every cache interaction and always answers with {@code null}, i.e. models a cache
     * that knows nothing about the model objects handed to it.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private Object lastModelObject;
        private Class<?> lastAccessorType;
        private int typedCallCount;
        private int untypedCallCount;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.lastModelObject = modelObject;
            this.untypedCallCount++;
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastModelObject = modelObject;
            this.lastAccessorType = accessorType;
            this.typedCallCount++;
            return null;
        }

        Object getLastModelObject() {
            return lastModelObject;
        }

        Class<?> getLastAccessorType() {
            return lastAccessorType;
        }

        int getTypedAccessorCallCount() {
            return typedCallCount;
        }

        int getUntypedAccessorCallCount() {
            return untypedCallCount;
        }

        int getTotalCallCount() {
            return typedCallCount + untypedCallCount;
        }

        void reset() {
            lastModelObject = null;
            lastAccessorType = null;
            typedCallCount = 0;
            untypedCallCount = 0;
        }
    }
}
