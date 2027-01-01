package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR4}.
 *
 * <p>No library abstraction is mocked with Mockito: the cache collaborator is replaced by a
 * hand written {@link IAccessorCache} implementation which creates <em>real</em> production
 * objects wherever the class under test delegates to it.</p>
 */
public class ConceptDefinitionComponentAccessorR4Test {

    private static final String CODE = "observation-code";
    private static final String DISPLAY = "Observation display";

    private RecordingCache cache;
    private ConceptDefinitionComponent concept;
    private ConceptDefinitionComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = new RecordingCache();
        this.concept = new ConceptDefinitionComponent();
        this.concept.setCode(CODE);
        this.concept.setDisplay(DISPLAY);
        this.accessor = new ConceptDefinitionComponentAccessorR4(this.cache, this.concept);
    }

    // ---------------------------------------------------------------- getDisplay()

    @Test
    public void getDisplayReturnsWrappedDisplayWhenItIsSet() {
        Optional<String> display = this.accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals(Optional.of(DISPLAY), display);
        assertEquals(DISPLAY, display.get());
        // reading a scalar never needs the cache
        assertTrue(this.cache.requested().isEmpty());
    }

    @Test
    public void getDisplayReturnsEmptyOptionalWhenDisplayIsNotSet() {
        ConceptDefinitionComponent bare = new ConceptDefinitionComponent();
        bare.setCode(CODE);
        ConceptDefinitionComponentAccessorR4 accessorWithoutDisplay =
                new ConceptDefinitionComponentAccessorR4(this.cache, bare);

        assertFalse(accessorWithoutDisplay.getDisplay().isPresent());
        assertEquals(Optional.empty(), accessorWithoutDisplay.getDisplay());
    }

    @Test
    public void getDisplayTreatsABlankDisplayAsAPresentValue() {
        ConceptDefinitionComponent blank = new ConceptDefinitionComponent();
        blank.setDisplay("");
        ConceptDefinitionComponentAccessorR4 accessorWithBlankDisplay =
                new ConceptDefinitionComponentAccessorR4(this.cache, blank);

        assertTrue(accessorWithBlankDisplay.getDisplay().isPresent());
        assertEquals(Optional.of(""), accessorWithBlankDisplay.getDisplay());
    }

    // ------------------------------------------------------------------ getCode()

    @Test
    public void getCodeReturnsWrappedCodeWhenItIsSet() {
        Optional<String> code = this.accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(Optional.of(CODE), code);
        assertTrue(this.cache.requested().isEmpty());
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenCodeIsNotSet() {
        ConceptDefinitionComponent bare = new ConceptDefinitionComponent();
        bare.setDisplay(DISPLAY);
        ConceptDefinitionComponentAccessorR4 accessorWithoutCode =
                new ConceptDefinitionComponentAccessorR4(this.cache, bare);

        assertFalse(accessorWithoutCode.getCode().isPresent());
        assertEquals(Optional.empty(), accessorWithoutCode.getCode());
    }

    @Test
    public void getCodeTreatsABlankCodeAsAPresentValue() {
        ConceptDefinitionComponent blank = new ConceptDefinitionComponent();
        blank.setCode("");
        ConceptDefinitionComponentAccessorR4 accessorWithBlankCode =
                new ConceptDefinitionComponentAccessorR4(this.cache, blank);

        assertTrue(accessorWithBlankCode.getCode().isPresent());
        assertEquals(Optional.of(""), accessorWithBlankCode.getCode());
    }

    // --------------------------------------------------------------- getProperty()

    @Test
    public void getPropertyReturnsEmptyListWhenNoPropertyIsDefined() {
        ImmutableList<IConceptPropertyComponentAccessor> properties = this.accessor.getProperty();

        assertThat(properties, hasSize(0));
        // nothing had to be looked up in the cache at all
        assertTrue(this.cache.requested().isEmpty());
    }

    @Test
    public void getPropertyWrapsEveryPropertyThroughTheCacheInDocumentOrder() {
        ConceptPropertyComponent first = this.concept.addProperty();
        first.setCode("first-property");
        ConceptPropertyComponent second = this.concept.addProperty();
        second.setCode("second-property");

        ImmutableList<IConceptPropertyComponentAccessor> properties = this.accessor.getProperty();

        assertThat(properties, hasSize(2));
        assertEquals(2, this.cache.requested().size());
        assertSame(first, this.cache.requested().get(0));
        assertSame(second, this.cache.requested().get(1));
        assertEquals(Optional.of("first-property"), properties.get(0).getCode());
        assertEquals(Optional.of("second-property"), properties.get(1).getCode());

        try {
            properties.add(null);
            fail("the returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getPropertyDoesNotMemoizeItsResult() {
        ConceptPropertyComponent property = this.concept.addProperty();
        property.setCode("only-property");

        ImmutableList<IConceptPropertyComponentAccessor> firstCall = this.accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> secondCall = this.accessor.getProperty();

        assertThat(firstCall, hasSize(1));
        assertThat(secondCall, hasSize(1));
        assertNotSame(firstCall, secondCall);
        // once per call - the accessor keeps no cache of its own
        assertEquals(2, this.cache.requested().size());
    }

    // ----------------------------------------------------------- getChildConcept()

    @Test
    public void getChildConceptReturnsEmptyListWhenNoChildConceptIsDefined() {
        ImmutableList<IConceptDefinitionComponentAccessor> children = this.accessor.getChildConcept();

        assertThat(children, hasSize(0));
        assertTrue(this.cache.requested().isEmpty());
    }

    @Test
    public void getChildConceptWrapsNestedConceptsIntoRealAccessorsRecursively() {
        ConceptDefinitionComponent child = this.concept.addConcept();
        child.setCode("child-code");
        child.setDisplay("Child display");
        ConceptDefinitionComponent grandChild = child.addConcept();
        grandChild.setCode("grand-child-code");

        ImmutableList<IConceptDefinitionComponentAccessor> children = this.accessor.getChildConcept();

        assertThat(children, hasSize(1));
        assertThat(children.get(0), instanceOf(ConceptDefinitionComponentAccessorR4.class));
        assertSame(child, this.cache.requested().get(0));

        ConceptDefinitionComponentAccessorR4 childAccessor =
                (ConceptDefinitionComponentAccessorR4) children.get(0);
        assertEquals(Optional.of("child-code"), childAccessor.getCode());
        assertEquals(Optional.of("Child display"), childAccessor.getDisplay());

        ImmutableList<IConceptDefinitionComponentAccessor> grandchildren =
                childAccessor.getChildConcept();
        assertThat(grandchildren, hasSize(1));
        assertEquals(Optional.of("grand-child-code"),
                ((ConceptDefinitionComponentAccessorR4) grandchildren.get(0)).getCode());

        // the nested accessor is managed by the very same cache instance
        assertEquals(2, this.cache.requested().size());

        try {
            children.add(null);
            fail("the returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ---------------------------------------------------- general accessor contract

    @Test
    public void accessorIsPartOfTheR4BackboneElementHierarchy() {
        assertThat(this.accessor, instanceOf(ConceptDefinitionComponentAccessorR4.class));
        assertThat(this.accessor, instanceOf(BackboneElementAccessorR4.class));
        assertThat(this.accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(this.accessor, instanceOf(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void accessorCallsDoNotModifyTheWrappedModel() {
        ConceptPropertyComponent property = this.concept.addProperty();
        property.setCode("property-code");
        ConceptDefinitionComponent child = this.concept.addConcept();
        child.setCode("child-code");

        this.accessor.getCode();
        this.accessor.getDisplay();
        this.accessor.getProperty();
        this.accessor.getChildConcept();

        assertEquals(CODE, this.concept.getCode());
        assertEquals(DISPLAY, this.concept.getDisplay());
        assertEquals(1, this.concept.getProperty().size());
        assertEquals(1, this.concept.getConcept().size());
    }

    @Test
    public void equalsIsReflexiveAndRejectsForeignObjects() {
        assertEquals(this.accessor, this.accessor);
        assertNotEquals(this.accessor, null);
        assertNotEquals(this.accessor, new Object());
        assertNotEquals(this.accessor, CODE);

        ConceptDefinitionComponent other = new ConceptDefinitionComponent();
        other.setCode("other-code");
        other.setDisplay("Other display");
        ConceptDefinitionComponentAccessorR4 otherAccessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, other);

        assertNotEquals(this.accessor, otherAccessor);
    }

    @Test
    public void hashCodeIsStableForAnUnmodifiedAccessor() {
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    @Test
    public void inheritedModelNavigationStaysAvailable() {
        ImmutableList<IPropertyAccessor> children = this.accessor.children();
        assertThat(children, notNullValue());
        assertNotNull(this.accessor.toString());
    }

    // ------------------------------------------------------------- error scenarios

    @Test
    public void getPropertyPropagatesFailuresRaisedByTheCache() {
        ConceptDefinitionComponent broken = new ConceptDefinitionComponent();
        ConceptPropertyComponent property = broken.addProperty();
        property.setCode("property-code");
        ConceptDefinitionComponentAccessorR4 accessorWithBrokenCache =
                new ConceptDefinitionComponentAccessorR4(new ExplodingCache(), broken);

        try {
            accessorWithBrokenCache.getProperty();
            fail("the failure raised by the cache must not be swallowed");
        } catch (IllegalStateException expected) {
            assertEquals("cannot wrap ConceptPropertyComponent", expected.getMessage());
        }
    }

    @Test
    public void getChildConceptPropagatesFailuresRaisedByTheCache() {
        ConceptDefinitionComponent broken = new ConceptDefinitionComponent();
        broken.addConcept();
        ConceptDefinitionComponentAccessorR4 accessorWithBrokenCache =
                new ConceptDefinitionComponentAccessorR4(new ExplodingCache(), broken);

        try {
            accessorWithBrokenCache.getChildConcept();
            fail("the failure raised by the cache must not be swallowed");
        } catch (IllegalStateException expected) {
            assertEquals("cannot wrap ConceptDefinitionComponent", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------ test fixtures

    /**
     * Hand written {@link IAccessorCache}. It creates the real production accessor for nested
     * concepts (so the recursion is genuinely executed) and a minimal stand‑in for property
     * components, whose concrete accessor is not part of the tested API. Every object it is
     * asked for is remembered so that delegation, ordering and cardinality can be verified.
     */
    private static class RecordingCache implements IAccessorCache {

        private final List<Object> requestedObjects = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.requestedObjects.add(modelObject);
            if (modelObject instanceof ConceptDefinitionComponent) {
                return new ConceptDefinitionComponentAccessorR4(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            throw new IllegalArgumentException("cannot wrap " + modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.requestedObjects.add(modelObject);
            if (modelObject instanceof ConceptDefinitionComponent
                    && IConceptDefinitionComponentAccessor.class.isAssignableFrom(accessorType)) {
                return accessorType.cast(new ConceptDefinitionComponentAccessorR4(this,
                        (ConceptDefinitionComponent) modelObject));
            }
            if (modelObject instanceof ConceptPropertyComponent
                    && IConceptPropertyComponentAccessor.class.isAssignableFrom(accessorType)) {
                return accessorType.cast(
                        new StubConceptPropertyAccessor((ConceptPropertyComponent) modelObject));
            }
            throw new IllegalArgumentException("cannot provide " + accessorType.getName());
        }

        private ImmutableList<Object> requested() {
            return ImmutableList.copyOf(this.requestedObjects);
        }
    }

    /** Minimal stand‑in for a wrapped {@link ConceptPropertyComponent}. */
    private static final class StubConceptPropertyAccessor implements IConceptPropertyComponentAccessor {

        private final ConceptPropertyComponent property;

        private StubConceptPropertyAccessor(ConceptPropertyComponent property) {
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            if (this.property.hasCode()) {
                return Optional.of(this.property.getCode());
            }
            return Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Cache that refuses every lookup - used for the error scenarios. */
    private static final class ExplodingCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new IllegalStateException("cannot wrap " + modelObject.getClass().getSimpleName());
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            throw new IllegalStateException("cannot wrap " + modelObject.getClass().getSimpleName());
        }
    }
}
