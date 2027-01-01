package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 tests for {@link ValueSetComposeComponentAccessorR5}.
 *
 * <p>The library exposes {@link IAccessorCache} and {@link IConceptSetComponentAccessor} only as
 * interfaces and provides no concrete implementation in the tested API surface, therefore small
 * hand written test doubles are used instead of mocking framework proxies.</p>
 */
public class ValueSetComposeComponentAccessorR5Test {

    private RecordingAccessorCache cache;
    private ValueSet.ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = new RecordingAccessorCache();
        this.composeComponent = newComposeComponent(0, 0);
        this.accessor = new ValueSetComposeComponentAccessorR5(this.cache, this.composeComponent);
    }

    // ---------------------------------------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenComposeComponent() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(1, 2);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        assertNotNull(underTest);
        assertTrue(underTest instanceof IValueSetComposeComponentAccessor);
        assertTrue(underTest instanceof IBackboneElementAccessor);
        assertEquals(1, underTest.getInclude().size());
        assertEquals(2, underTest.getExclude().size());
    }

    @Test
    public void changesToTheWrappedComponentAreVisibleThroughTheAccessor() {
        ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        assertTrue(underTest.getInclude().isEmpty());
        assertTrue(underTest.getExclude().isEmpty());

        component.addInclude();
        component.addInclude();
        component.addExclude();

        assertThat(underTest.getInclude(), hasSize(2));
        assertThat(underTest.getExclude(), hasSize(1));
    }

    @Test
    public void twoAccessorsOnTheSameComponentShareTheSameState() {
        ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();
        ValueSetComposeComponentAccessorR5 first =
                new ValueSetComposeComponentAccessorR5(this.cache, component);
        ValueSetComposeComponentAccessorR5 second =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        component.addExclude();

        assertEquals(1, first.getExclude().size());
        assertEquals(1, second.getExclude().size());
        assertEquals(first.getExclude(), second.getExclude());
    }

    // ---------------------------------------------------------------------------------------------
    // getInclude()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getIncludeIsEmptyIfNoIncludeIsDefined() {
        ImmutableList<IConceptSetComponentAccessor> include = this.accessor.getInclude();

        assertNotNull(include);
        assertTrue(include.isEmpty());
        assertTrue("no child must be resolved eagerly", this.cache.requestedModelObjects().isEmpty());
    }

    @Test
    public void getIncludeMapsEveryIncludeToAnAccessorInDocumentOrder() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(3, 0);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        ImmutableList<IConceptSetComponentAccessor> include = underTest.getInclude();

        assertThat(include, hasSize(3));
        List<Object> requested = this.cache.requestedModelObjects();
        assertThat(requested, hasSize(3));
        for (int i = 0; i < component.getInclude().size(); i++) {
            assertSame("the cache must receive the original include child",
                    component.getInclude().get(i), requested.get(i));
        }
        for (IConceptSetComponentAccessor conceptSetComponentAccessor : include) {
            assertNotNull(conceptSetComponentAccessor);
            assertSame(this.cache.result(), conceptSetComponentAccessor);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // getExclude()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getExcludeIsEmptyIfNoExcludeIsDefined() {
        ImmutableList<IConceptSetComponentAccessor> exclude = this.accessor.getExclude();

        assertNotNull(exclude);
        assertTrue(exclude.isEmpty());
        assertTrue(this.cache.requestedModelObjects().isEmpty());
    }

    @Test
    public void getExcludeMapsEveryExcludeToAnAccessorInDocumentOrder() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(0, 2);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        ImmutableList<IConceptSetComponentAccessor> exclude = underTest.getExclude();

        assertThat(exclude, hasSize(2));
        List<Object> requested = this.cache.requestedModelObjects();
        assertThat(requested, hasSize(2));
        for (int i = 0; i < component.getExclude().size(); i++) {
            assertSame(component.getExclude().get(i), requested.get(i));
            assertSame(this.cache.result(), exclude.get(i));
        }
    }

    @Test
    public void includeAndExcludeAreResolvedIndependently() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(2, 1);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        ImmutableList<IConceptSetComponentAccessor> exclude = underTest.getExclude();
        assertThat(exclude, hasSize(1));

        List<Object> afterExclude = this.cache.requestedModelObjects();
        assertSame(component.getExclude().get(0), afterExclude.get(0));
        assertFalse("resolving the exclude must not resolve any include",
                containsIdentity(afterExclude, component.getInclude().get(0)));

        ImmutableList<IConceptSetComponentAccessor> include = underTest.getInclude();
        assertThat(include, hasSize(2));

        List<Object> afterBoth = this.cache.requestedModelObjects();
        assertThat(afterBoth, hasSize(3));
        assertSame(component.getInclude().get(0), afterBoth.get(1));
        assertSame(component.getInclude().get(1), afterBoth.get(2));
    }

    // ---------------------------------------------------------------------------------------------
    // Result list contracts / edge cases
    // ---------------------------------------------------------------------------------------------

    @Test
    public void returnedListsAreImmutable() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(1, 1);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        ImmutableList<IConceptSetComponentAccessor> include = underTest.getInclude();
        ImmutableList<IConceptSetComponentAccessor> exclude = underTest.getExclude();

        try {
            include.add(new StubConceptSetComponentAccessor());
            fail("getInclude() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // documented behaviour of ImmutableList
        }

        try {
            exclude.remove(0);
            fail("getExclude() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // documented behaviour of ImmutableList
        }

        assertThat(include, hasSize(1));
        assertThat(exclude, hasSize(1));
    }

    @Test
    public void repeatedCallsReturnEquivalentButFreshLists() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(2, 2);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        ImmutableList<IConceptSetComponentAccessor> first = underTest.getInclude();
        ImmutableList<IConceptSetComponentAccessor> second = underTest.getInclude();

        assertEquals(first, second);
        assertNotSame(first, second);
    }

    // ---------------------------------------------------------------------------------------------
    // Error scenarios
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getIncludePropagatesFailuresOfTheCache() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(1, 0);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);
        IllegalStateException boom = new IllegalStateException("the cache is broken");
        this.cache.failWith(boom);

        try {
            underTest.getInclude();
            fail("a cache failure must not be swallowed");
        } catch (IllegalStateException expected) {
            assertSame(boom, expected);
        }
    }

    @Test
    public void getExcludePropagatesFailuresOfTheCache() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(0, 1);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);
        IllegalArgumentException boom = new IllegalArgumentException("unknown model object");
        this.cache.failWith(boom);

        try {
            underTest.getExclude();
            fail("a cache failure must not be swallowed");
        } catch (IllegalArgumentException expected) {
            assertSame(boom, expected);
        }
    }

    @Test
    public void getIncludeFailsIfTheCacheCannotDeliverAnAccessor() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(1, 1);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);
        this.cache.returnNull();

        try {
            underTest.getInclude();
            fail("ImmutableList does not accept null elements");
        } catch (NullPointerException expected) {
            // ImmutableList.toImmutableList() rejects null accessors
        }

        assertEquals(1, this.cache.requestedModelObjects().size());
    }

    @Test
    public void getExcludeFailsIfTheCacheCannotDeliverAnAccessor() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(0, 1);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);
        this.cache.returnNull();

        try {
            underTest.getExclude();
            fail("ImmutableList does not accept null elements");
        } catch (NullPointerException expected) {
            // ImmutableList.toImmutableList() rejects null accessors
        }

        assertEquals(1, this.cache.requestedModelObjects().size());
    }

    // ---------------------------------------------------------------------------------------------
    // equals / hashCode (generated by @EqualsAndHashCode(callSuper = true))
    // ---------------------------------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndRejectsForeignObjects() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(1, 1);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        assertEquals(underTest, underTest);
        assertFalse(underTest.equals(null));
        assertFalse(underTest.equals(new Object()));
        assertFalse(underTest.equals("a completely different type"));
        assertEquals(underTest.hashCode(), underTest.hashCode());
    }

    @Test
    public void accessorsWrappingDifferentComponentsAreNotEqual() {
        ValueSetComposeComponentAccessorR5 first =
                new ValueSetComposeComponentAccessorR5(this.cache, newComposeComponent(1, 0));
        ValueSetComposeComponentAccessorR5 second =
                new ValueSetComposeComponentAccessorR5(this.cache, newComposeComponent(1, 0));

        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
    }

    // ---------------------------------------------------------------------------------------------
    // Inherited backbone element behaviour
    // ---------------------------------------------------------------------------------------------

    @Test
    public void inheritedBackboneElementBehaviourStillWorks() {
        ValueSet.ValueSetComposeComponent component = newComposeComponent(1, 1);
        ValueSetComposeComponentAccessorR5 underTest =
                new ValueSetComposeComponentAccessorR5(this.cache, component);

        assertNotNull(underTest.children());

        Optional<IPropertyAccessor> unknown = underTest.getChildByName("this-property-does-not-exist");
        assertNotNull(unknown);
        assertFalse(unknown.isPresent());

        assertNotNull(underTest.toString());
    }

    // ---------------------------------------------------------------------------------------------
    // Fixtures / helpers / test doubles
    // ---------------------------------------------------------------------------------------------

    private static ValueSet.ValueSetComposeComponent newComposeComponent(int includeCount, int excludeCount) {
        ValueSet.ValueSetComposeComponent component = new ValueSet.ValueSetComposeComponent();
        for (int i = 0; i < includeCount; i++) {
            component.addInclude();
        }
        for (int i = 0; i < excludeCount; i++) {
            component.addExclude();
        }
        return component;
    }

    private static boolean containsIdentity(List<?> haystack, Object needle) {
        for (Object candidate : haystack) {
            if (candidate == needle) {
                return true;
            }
        }
        return false;
    }

    /**
     * Records every model object the accessor asks the cache for and hands out a fixed stub accessor.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<Object>();
        private IConceptSetComponentAccessor result = new StubConceptSetComponentAccessor();
        private RuntimeException failure;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.requestedModelObjects.add(modelObject);
            if (this.failure != null) {
                throw this.failure;
            }
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.requestedModelObjects.add(modelObject);
            if (this.failure != null) {
                throw this.failure;
            }
            return accessorType.cast(this.result);
        }

        List<Object> requestedModelObjects() {
            return new ArrayList<Object>(this.requestedModelObjects);
        }

        IConceptSetComponentAccessor result() {
            return this.result;
        }

        void returnNull() {
            this.result = null;
        }

        void failWith(RuntimeException failure) {
            this.failure = failure;
        }
    }

    /** Minimal stand in for the accessor the cache hands back for a concept set component. */
    private static final class StubConceptSetComponentAccessor implements IConceptSetComponentAccessor {

        @Override
        public Optional<String> getSystem() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
            return ImmutableList.of();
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
}
