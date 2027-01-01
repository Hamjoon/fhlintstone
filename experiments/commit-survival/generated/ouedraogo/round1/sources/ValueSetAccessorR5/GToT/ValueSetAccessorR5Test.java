package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR5;
import de.fhlintstone.accessors.model.DomainResourceAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive JUnit 4 test suite for {@link ValueSetAccessorR5}.
 *
 * <p>Covers: the casting constructor, the four {@link IValueSetAccessor} accessors
 * (happy path + absence + blank values), the cache-delegation contract of
 * {@code getCompose()}, cache failure propagation, null-input behaviour, value-object
 * semantics and reachability of the inherited accessor API.</p>
 *
 * <p>The suite deliberately avoids Mockito: {@link IAccessorCache} is realised by a tiny
 * hand written recording test double declared at the bottom of this class, and all FHIR
 * model objects are constructed with their public constructors.</p>
 */
public class ValueSetAccessorR5Test {

    private static final String DISPLAY_NAME = "Local laboratory value set";
    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/local-lab-codes";
    private static final String DESCRIPTION = "Codes accepted by the local laboratory information system.";
    private static final String RESOURCE_ID = "local-lab-codes";

    private RecordingAccessorCache cache;
    private ValueSet valueSet;
    private ValueSetAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        valueSet = new ValueSet();
        accessor = new ValueSetAccessorR5(cache, valueSet);
    }

    // ------------------------------------------------------------------
    // Constructor / general wiring
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenValueSetWithoutCopyingIt() {
        assertEquals(Optional.empty(), accessor.getName());

        // Mutating the wrapped model after construction must be visible => wrapper, not copy.
        valueSet.setName(DISPLAY_NAME);
        assertEquals(Optional.of(DISPLAY_NAME), accessor.getName());
    }

    @Test
    public void accessorIsPartOfTheExpectedTypeHierarchy() {
        assertTrue(accessor instanceof IValueSetAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);

        assertTrue(accessor instanceof ResourceAccessorR5);
        assertTrue(accessor instanceof DomainResourceAccessorR5);
        assertTrue(accessor instanceof CanonicalResourceAccessorR5);
        assertTrue(accessor instanceof MetadataResourceAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsEmptyOptionalWhenValueSetHasNoName() {
        assertFalse(valueSet.hasName());

        Optional<String> name = accessor.getName();

        assertNotNull("getName() must never return null", name);
        assertFalse(name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void getNameReturnsTheWrappedNameWhenPresent() {
        valueSet.setName(DISPLAY_NAME);
        assertTrue(valueSet.hasName());

        assertEquals(Optional.of(DISPLAY_NAME), accessor.getName());
    }

    @Test
    public void getNameMirrorsHapiPresenceSemanticsForAnEmptyName() {
        valueSet.setName("");

        boolean hapiReportsPresence = valueSet.hasName();
        Optional<String> name = accessor.getName();

        assertEquals("accessor must delegate presence to ValueSet#hasName()",
                hapiReportsPresence, name.isPresent());
        if (hapiReportsPresence) {
            assertEquals("", name.get());
        }
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsEmptyOptionalWhenValueSetHasNoUrl() {
        assertFalse(valueSet.hasUrl());

        Optional<String> url = accessor.getUrl();

        assertNotNull("getUrl() must never return null", url);
        assertFalse(url.isPresent());
        assertEquals(Optional.empty(), url);
    }

    @Test
    public void getUrlReturnsTheWrappedUrlWhenPresent() {
        valueSet.setUrl(VALUE_SET_URL);
        assertTrue(valueSet.hasUrl());

        assertEquals(Optional.of(VALUE_SET_URL), accessor.getUrl());
    }

    @Test
    public void getUrlMirrorsHapiPresenceSemanticsForAnEmptyUrl() {
        valueSet.setUrl("");

        boolean hapiReportsPresence = valueSet.hasUrl();
        Optional<String> url = accessor.getUrl();

        assertEquals(hapiReportsPresence, url.isPresent());
        if (hapiReportsPresence) {
            assertEquals("", url.get());
        }
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsEmptyOptionalWhenValueSetHasNoDescription() {
        assertFalse(valueSet.hasDescription());

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertFalse(description.isPresent());
        assertEquals(Optional.empty(), description);
    }

    @Test
    public void getDescriptionReturnsTheWrappedDescriptionWhenPresent() {
        valueSet.setDescription(DESCRIPTION);
        assertTrue(valueSet.hasDescription());

        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void getDescriptionMirrorsHapiPresenceSemanticsForABlankDescription() {
        valueSet.setDescription("   ");

        boolean hapiReportsPresence = valueSet.hasDescription();
        Optional<String> description = accessor.getDescription();

        assertEquals(hapiReportsPresence, description.isPresent());
        if (hapiReportsPresence) {
            assertEquals("   ", description.get());
        }
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void getComposeReturnsEmptyOptionalWhenValueSetHasNoCompose() {
        assertFalse(valueSet.hasCompose());

        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        assertNotNull("getCompose() must never return null", compose);
        assertFalse(compose.isPresent());
        assertEquals(Optional.empty(), compose);
    }

    @Test
    public void getComposeDoesNotTouchTheCacheWhileNoComposeExists() {
        int lookupsBefore = cache.lookupCount;

        assertEquals(Optional.empty(), accessor.getCompose());

        assertEquals("absence must be answered without a cache lookup",
                lookupsBefore, cache.lookupCount);
    }

    @Test
    public void getComposeLooksUpTheComposeComponentInTheCache() {
        ValueSet.ComposeComponent composeComponent = new ValueSet.ComposeComponent();
        valueSet.setCompose(composeComponent);

        int lookupsBefore = cache.lookupCount;

        // The recording cache holds no real compose accessor, therefore the lookup returns
        // nothing and Optional.of(...) rejects it - asserted in the dedicated test below.
        Throwable thrown = catchThrowable(new ThrowingRunnable() {
            @Override
            public void run() {
                accessor.getCompose();
            }
        });
        assertTrue("expected a NullPointerException, got " + thrown,
                thrown instanceof NullPointerException);

        assertSame("the exact compose element must be handed to the cache",
                composeComponent, cache.lastModelObject);
        assertSame("the compose accessor type must be requested",
                IValueSetComposeComponentAccessor.class, cache.lastAccessorType);
        assertEquals("exactly one typed lookup must be performed",
                lookupsBefore + 1, cache.lookupCount);
    }

    @Test
    public void getComposeThrowsNullPointerWhenCacheCannotResolveAnAccessor() {
        valueSet.setCompose(new ValueSet.ComposeComponent());

        Throwable thrown = catchThrowable(new ThrowingRunnable() {
            @Override
            public void run() {
                accessor.getCompose();
            }
        });

        assertNotNull("an unresolved cache entry must fail loudly", thrown);
        assertTrue("expected NullPointerException but got " + thrown,
                thrown instanceof NullPointerException);
    }

    @Test
    public void getComposePropagatesFailuresRaisedByTheCache() {
        IllegalStateException cacheExplosion = new IllegalStateException("cache exploded");
        cache.failureToSend = cacheExplosion;
        valueSet.setCompose(new ValueSet.ComposeComponent());

        Throwable thrown = catchThrowable(new ThrowingRunnable() {
            @Override
            public void run() {
                accessor.getCompose();
            }
        });

        assertSame("cache failures must be propagated untouched, never swallowed",
                cacheExplosion, thrown);
    }

    // ------------------------------------------------------------------
    // Interaction rules between the accessors and the cache
    // ------------------------------------------------------------------

    @Test
    public void scalarAccessorsNeverQueryTheCache() {
        valueSet.setName(DISPLAY_NAME);
        valueSet.setUrl(VALUE_SET_URL);
        valueSet.setDescription(DESCRIPTION);

        int lookupsBefore = cache.lookupCount;

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();

        assertEquals("scalar metadata must be read straight from the wrapped ValueSet",
                lookupsBefore, cache.lookupCount);
    }

    @Test
    public void accessorsAreIndependentFromEachOther() {
        ValueSet otherValueSet = new ValueSet();
        otherValueSet.setName("Other value set");
        ValueSetAccessorR5 otherAccessor = new ValueSetAccessorR5(cache, otherValueSet);

        valueSet.setName(DISPLAY_NAME);

        assertEquals(Optional.of(DISPLAY_NAME), accessor.getName());
        assertEquals(Optional.of("Other value set"), otherAccessor.getName());
        assertEquals(Optional.empty(),
                new ValueSetAccessorR5(cache, new ValueSet()).getUrl());
    }

    // ------------------------------------------------------------------
    // Error scenarios around the constructor
    // ------------------------------------------------------------------

    @Test
    public void nullValueSetIsRejectedEagerlyOrFailsLoudlyOnFirstUse() {
        final ValueSetAccessorR5 candidate;
        try {
            candidate = new ValueSetAccessorR5(cache, null);
        } catch (RuntimeException rejectedEagerly) {
            return; // a guard clause in the constructor is an acceptable contract
        }

        Throwable thrown = catchThrowable(new ThrowingRunnable() {
            @Override
            public void run() {
                candidate.getName();
            }
        });
        assertTrue("using a null-wrapping accessor must blow up, got " + thrown,
                thrown instanceof NullPointerException);
    }

    @Test
    public void metadataAccessorsStillWorkWithoutACache() {
        ValueSet uncached = new ValueSet();
        uncached.setName(DISPLAY_NAME);
        uncached.setUrl(VALUE_SET_URL);
        uncached.setDescription(DESCRIPTION);

        final ValueSetAccessorR5 candidate;
        try {
            candidate = new ValueSetAccessorR5(null, uncached);
        } catch (RuntimeException cacheMandatory) {
            return; // the constructor may legitimately require a cache
        }

        assertEquals(Optional.of(DISPLAY_NAME), candidate.getName());
        assertEquals(Optional.of(VALUE_SET_URL), candidate.getUrl());
        assertEquals(Optional.of(DESCRIPTION), candidate.getDescription());
    }

    // ------------------------------------------------------------------
    // Value-object semantics and inherited API
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveStableAndTypeSafe() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(null, accessor);
        assertNotEquals(accessor, DISPLAY_NAME);
    }

    @Test
    public void equalsDistinguishesAccessorsWrappingDifferentValueSets() {
        ValueSet populated = new ValueSet();
        populated.setId(RESOURCE_ID);
        populated.setName(DISPLAY_NAME);
        populated.setUrl(VALUE_SET_URL);
        populated.setDescription(DESCRIPTION);

        ValueSetAccessorR5 populatedAccessor = new ValueSetAccessorR5(cache, populated);

        assertNotEquals(accessor, populatedAccessor);
        assertNotEquals(populatedAccessor, accessor);
    }

    @Test
    public void inheritedResourceAccessorsStayAvailable() {
        valueSet.setId(RESOURCE_ID);

        assertNotNull("getId() must remain usable", accessor.getId());
        assertNotNull("toString() must remain usable", accessor.toString());
    }

    // ------------------------------------------------------------------
    // Fixtures / helpers
    // ------------------------------------------------------------------

    /** Tiny hook so lambdas / anonymous classes may throw checked exceptions. */
    private interface ThrowingRunnable {
        void run() throws Throwable;
    }

    /**
     * Executes {@code runnable} and returns the thrown {@link Throwable},
     * or {@code null} when nothing was thrown.
     */
    private static Throwable catchThrowable(ThrowingRunnable runnable) {
        try {
            runnable.run();
            return null;
        } catch (Throwable thrown) {
            return thrown;
        }
    }

    /**
     * Minimal, dependency free test double for {@link IAccessorCache}: records the last
     * lookup and can be told to fail. It intentionally resolves nothing, which lets the
     * suite assert both the delegation contract of {@code getCompose()} and the resulting
     * failure mode.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private Object lastModelObject;
        private Class<?> lastAccessorType;
        private int lookupCount;
        private RuntimeException failureToSend;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.lastModelObject = modelObject;
            this.lastAccessorType = null;
            this.lookupCount++;
            if (failureToSend != null) {
                throw failureToSend;
            }
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastModelObject = modelObject;
            this.lastAccessorType = accessorType;
            this.lookupCount++;
            if (failureToSend != null) {
                throw failureToSend;
            }
            return null;
        }
    }
}
