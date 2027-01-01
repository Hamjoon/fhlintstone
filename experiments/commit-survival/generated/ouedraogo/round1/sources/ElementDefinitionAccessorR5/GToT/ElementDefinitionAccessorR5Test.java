package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR5;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ElementDefinitionAccessorR5}.
 *
 * <p>The tests only use real HAPI R5 model objects and the public constructors of the accessor.
 * The library ships no concrete {@link IAccessorCache}, so a small hand written recording
 * implementation is used instead of mocking a library interface.</p>
 */
public class ElementDefinitionAccessorR5Test {

    private static final String ID = "StructureDefinition.patient-profile.name.family";
    private static final String PATH = "Patient.name.family";
    private static final String DEFINITION = "The family name of a patient, as recorded in the source system.";
    private static final String SHORT = "Family Name";

    private RecordingAccessorCache cache;
    private ElementDefinition elementDefinition;
    private ElementDefinitionAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = new RecordingAccessorCache();
        this.elementDefinition = new ElementDefinition();
        this.accessor = new ElementDefinitionAccessorR5(this.cache, this.elementDefinition);
    }

    // ------------------------------------------------------------------
    // constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorProducesAnElementDefinitionAccessor() {
        assertNotNull(this.accessor);
        assertTrue("the accessor must honour the R5 element definition contract",
                this.accessor instanceof IElementDefinitionAccessor);
        assertTrue("the accessor must reuse the shared backbone type implementation",
                this.accessor instanceof BackboneTypeAccessorR5);
        assertTrue("the accessor must be usable wherever a type accessor is required",
                this.accessor instanceof ITypeAccessor);
    }

    @Test
    public void testEachWrapperReadsItsOwnElementDefinition() {
        ElementDefinition other = new ElementDefinition();
        other.setPath("Observation.value");
        ElementDefinitionAccessorR5 otherAccessor = new ElementDefinitionAccessorR5(this.cache, other);

        this.elementDefinition.setPath(PATH);

        assertEquals(Optional.of(PATH), this.accessor.getPath());
        assertEquals(Optional.of("Observation.value"), otherAccessor.getPath());
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsTheConfiguredId() {
        this.elementDefinition.setId(ID);

        assertEquals(Optional.of(ID), this.accessor.getId());
    }

    @Test
    public void testGetIdIsIndependentOfTheOtherProperties() {
        this.elementDefinition.setPath(PATH);
        this.elementDefinition.setMin(1);
        this.elementDefinition.setMax("*");

        assertFalse(this.accessor.getId().isPresent());
    }

    // ------------------------------------------------------------------
    // getPath()
    // ------------------------------------------------------------------

    @Test
    public void testGetPathReturnsTheConfiguredPath() {
        this.elementDefinition.setPath(PATH);

        assertEquals(Optional.of(PATH), this.accessor.getPath());
    }

    @Test
    public void testGetPathForwardsTheRawPathIncludingBrackets() {
        String path = "Patient.name[0].family";
        this.elementDefinition.setPath(path);

        assertEquals(Optional.of(path), this.accessor.getPath());
    }

    // ------------------------------------------------------------------
    // getMin()
    // ------------------------------------------------------------------

    @Test
    public void testGetMinReturnsTheConfiguredMinimum() {
        this.elementDefinition.setMin(3);

        assertEquals(Optional.of(Integer.valueOf(3)), this.accessor.getMin());
    }

    /**
     * Boundary case: {@code 0} is a perfectly legal minimum. The accessor must only mirror the
     * presence flag reported by the wrapped model, whatever representation HAPI uses internally.
     */
    @Test
    public void testGetMinMirrorsThePresenceFlagOfTheWrappedModel() {
        this.elementDefinition.setMin(0);

        Optional<Integer> min = this.accessor.getMin();

        assertEquals(Boolean.valueOf(this.elementDefinition.hasMin()), Boolean.valueOf(min.isPresent()));
        if (min.isPresent()) {
            assertEquals(Integer.valueOf(0), min.get());
        }
    }

    // ------------------------------------------------------------------
    // getMax()
    // ------------------------------------------------------------------

    @Test
    public void testGetMaxReturnsTheConfiguredMaximum() {
        this.elementDefinition.setMax("*");

        assertEquals(Optional.of("*"), this.accessor.getMax());
    }

    @Test
    public void testGetMaxSupportsAllCardinalityBounds() {
        this.elementDefinition.setMax("1");
        assertEquals(Optional.of("1"), this.accessor.getMax());

        this.elementDefinition.setMax("0");
        assertEquals(Optional.of("0"), this.accessor.getMax());
    }

    // ------------------------------------------------------------------
    // getDefinition() / getShort()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsTheConfiguredDefinition() {
        this.elementDefinition.setDefinition(DEFINITION);

        assertEquals(Optional.of(DEFINITION), this.accessor.getDefinition());
    }

    @Test
    public void testGetDefinitionForwardsLongTextsWithSpecialCharacters() {
        String definition = "A \"quoted\" definition with\nline breaks,\ttabs and umlauts: äöüß – plus ☃.";
        this.elementDefinition.setDefinition(definition);

        assertEquals(Optional.of(definition), this.accessor.getDefinition());
    }

    @Test
    public void testGetShortReturnsTheConfiguredShortDescription() {
        this.elementDefinition.setShort(SHORT);

        assertEquals(Optional.of(SHORT), this.accessor.getShort());
    }

    @Test
    public void testShortAndDefinitionAreReportedIndependently() {
        this.elementDefinition.setShort(SHORT);
        this.elementDefinition.setDefinition(DEFINITION);

        assertEquals(Optional.of(SHORT), this.accessor.getShort());
        assertEquals(Optional.of(DEFINITION), this.accessor.getDefinition());
    }

    // ------------------------------------------------------------------
    // getFixed()
    // ------------------------------------------------------------------

    @Test
    public void testGetFixedIsEmptyWhenNoFixedValueIsDefined() {
        assertFalse(this.accessor.getFixed().isPresent());
        assertThat("an absent fixed value must never hit the cache",
                this.cache.requestedModelObjects(), Matchers.empty());
    }

    @Test
    public void testGetFixedResolvesTheFixedValueThroughTheCache() {
        ITypeAccessor resolved = new ElementDefinitionAccessorR5(this.cache, new ElementDefinition());
        this.cache.respondWith(ITypeAccessor.class, resolved);

        this.elementDefinition.setFixedString("locked");

        Optional<ITypeAccessor> fixed = this.accessor.getFixed();

        assertTrue("a defined fixed value must be wrapped", fixed.isPresent());
        assertSame("the accessor returned by the cache must be passed through unchanged",
                resolved, fixed.get());
        assertThat("the model's own fixed value must be handed to the cache",
                this.cache.requestedModelObjects(), Matchers.hasItem(this.elementDefinition.getFixed()));
    }

    // ------------------------------------------------------------------
    // getPattern()
    // ------------------------------------------------------------------

    /**
     * The populated branch mirrors {@link #testGetFixedResolvesTheFixedValueThroughTheCache};
     * only the absent branch is driven here because the {@code pattern[x]} choice type setter
     * differs between HAPI releases while {@code fixed[x]} is stable.
     */
    @Test
    public void testGetPatternIsEmptyWhenNoPatternIsDefined() {
        assertFalse(this.accessor.getPattern().isPresent());
        assertThat("an absent pattern must never hit the cache",
                this.cache.requestedModelObjects(), Matchers.empty());
    }

    // ------------------------------------------------------------------
    // getBinding()
    // ------------------------------------------------------------------

    @Test
    public void testGetBindingIsEmptyWhenNoBindingIsDefined() {
        assertFalse(this.accessor.getBinding().isPresent());
        assertThat("an absent binding must never hit the cache",
                this.cache.requestedModelObjects(), Matchers.empty());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeIsEmptyWhenNoTypesAreDeclared() {
        ImmutableList<IElementTypeRefComponentAccessor> types = this.accessor.getType();

        assertNotNull(types);
        assertThat(types, Matchers.empty());
    }

    /**
     * Every type component has to be offered to the cache. With a cache that cannot resolve
     * {@link IElementTypeRefComponentAccessor} the immutable list collector fails fast with a
     * {@link NullPointerException} instead of hiding the unresolved component.
     */
    @Test
    public void testGetTypeForwardsEveryTypeComponentToTheCache() {
        ElementDefinition.TypeRefComponent first = this.elementDefinition.addType();
        ElementDefinition.TypeRefComponent second = this.elementDefinition.addType();

        try {
            this.accessor.getType();
            fail("an unresolved type component must not be silently swallowed");
        } catch (NullPointerException expected) {
            // the cache returned null and ImmutableList rejects null elements
        }

        assertThat(this.cache.requestedModelObjects(), Matchers.hasItems(first, second));
    }

    @Test
    public void testGetTypeReturnsAnImmutableSnapshot() {
        ImmutableList<IElementTypeRefComponentAccessor> first = this.accessor.getType();
        ImmutableList<IElementTypeRefComponentAccessor> second = this.accessor.getType();

        assertEquals(first, second);
        try {
            first.add(null);
            fail("the returned list must be immutable");
        } catch (UnsupportedOperationException | NullPointerException expected) {
            // either exception proves the snapshot cannot be modified
        }
    }

    // ------------------------------------------------------------------
    // cross cutting behaviour
    // ------------------------------------------------------------------

    @Test
    public void testEverythingIsEmptyForAFreshElementDefinition() {
        assertFalse(this.accessor.getId().isPresent());
        assertFalse(this.accessor.getPath().isPresent());
        assertFalse(this.accessor.getMin().isPresent());
        assertFalse(this.accessor.getMax().isPresent());
        assertFalse(this.accessor.getDefinition().isPresent());
        assertFalse(this.accessor.getShort().isPresent());
        assertFalse(this.accessor.getFixed().isPresent());
        assertFalse(this.accessor.getPattern().isPresent());
        assertFalse(this.accessor.getBinding().isPresent());
        assertThat(this.accessor.getType(), Matchers.empty());
        assertThat(this.cache.requestedModelObjects(), Matchers.empty());
    }

    @Test
    public void testRepeatedCallsAreStable() {
        this.elementDefinition.setPath(PATH);
        this.elementDefinition.setMax("*");

        assertEquals(this.accessor.getPath(), this.accessor.getPath());
        assertEquals(this.accessor.getMax(), this.accessor.getMax());
        assertEquals(this.accessor.getType(), this.accessor.getType());
    }

    @Test
    public void testReadingNeverChangesTheWrappedElementDefinition() {
        this.elementDefinition.setPath(PATH);
        this.elementDefinition.setShort(SHORT);

        this.accessor.getId();
        this.accessor.getPath();
        this.accessor.getMin();
        this.accessor.getMax();
        this.accessor.getDefinition();
        this.accessor.getShort();
        this.accessor.getFixed();
        this.accessor.getPattern();
        this.accessor.getBinding();
        this.accessor.getType();

        assertEquals(Optional.of(PATH), this.accessor.getPath());
        assertEquals(Optional.of(SHORT), this.accessor.getShort());
        assertFalse(this.accessor.getId().isPresent());
        assertFalse(this.accessor.getFixed().isPresent());
        assertFalse(this.accessor.getPattern().isPresent());
        assertFalse(this.accessor.getBinding().isPresent());
        assertThat(this.accessor.getType(), Matchers.empty());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Minimal, hand written {@link IAccessorCache}. It records every model object it is asked
     * about and only answers with responders that were registered explicitly, so the tests can
     * verify the delegation performed by {@link ElementDefinitionAccessorR5}.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final Map<Class<?>, IAccessor> responders = new HashMap<>();

        void respondWith(Class<?> accessorType, IAccessor accessor) {
            this.responders.put(accessorType, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.requestedModelObjects.add(modelObject);
            return this.responders.get(Object.class);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.requestedModelObjects.add(modelObject);
            IAccessor candidate = this.responders.get(accessorType);
            return accessorType.isInstance(candidate) ? accessorType.cast(candidate) : null;
        }

        List<Object> requestedModelObjects() {
            return Collections.unmodifiableList(this.requestedModelObjects);
        }
    }
}
