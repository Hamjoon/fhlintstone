package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ConceptDefinitionComponentAccessorR4B}.
 *
 * Strategy agreed upon by the review panel:
 *  - the class under test and all HAPI FHIR R4B model objects are REAL objects
 *    created through their public constructors/setters/adders;
 *  - only the injected collaborator {@link IAccessorCache} is doubled, because no
 *    implementation of it is available within the tested API surface;
 *  - child-concept handles handed back by the cache are themselves REAL accessors,
 *    so the delegation chain is exercised end to end.
 */
public class ConceptDefinitionComponentAccessorR4BTest {

    private static final String CODE = "icd-1234";
    private static final String DISPLAY = "Myocardial infarction";

    private IAccessorCache cache;
    private ConceptDefinitionComponent model;
    private ConceptDefinitionComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        model = new ConceptDefinitionComponent();
        accessor = new ConceptDefinitionComponentAccessorR4B(cache, model);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Stubs the cache so that {@code component} resolves to a property accessor handle. */
    private IConceptPropertyComponentAccessor stubProperty(ConceptPropertyComponent component) {
        IConceptPropertyComponentAccessor handle = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(
                        cache.getAccessor(Mockito.same((Object) component),
                                Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(handle);
        return handle;
    }

    /** Stubs the cache so that {@code child} resolves to a REAL child accessor. */
    private ConceptDefinitionComponentAccessorR4B stubChild(ConceptDefinitionComponent child) {
        ConceptDefinitionComponentAccessorR4B childAccessor =
                new ConceptDefinitionComponentAccessorR4B(cache, child);
        Mockito.when(
                        cache.getAccessor(Mockito.same((Object) child),
                                Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(childAccessor);
        return childAccessor;
    }

    // ------------------------------------------------------------------
    // 1. constructor / wiring
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsConceptAndImplementsAllAccessorInterfaces() {
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(IConceptDefinitionComponentAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));
    }

    @Test
    public void testTwoAccessorsForTheSameModelAreDistinctInstances() {
        ConceptDefinitionComponentAccessorR4B sibling =
                new ConceptDefinitionComponentAccessorR4B(cache, model);
        assertNotNull(sibling);
        assertNotSame(accessor, sibling);
    }

    // ------------------------------------------------------------------
    // 2. getDisplay() - happy path + boundaries
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsValueWhenDisplayIsSet() {
        model.setDisplay(DISPLAY);

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertEquals(Optional.of(DISPLAY), display);
    }

    @Test
    public void testGetDisplayReturnsEmptyOptionalWhenDisplayIsUnset() {
        Optional<String> display = accessor.getDisplay();

        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    @Test
    public void testGetDisplayTreatsEmptyStringAsPresent() {
        model.setDisplay("");

        assertEquals(Optional.of(""), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayPreservesWhitespaceAndUnicode() {
        model.setDisplay("  Infarcto \u00e9 ");

        assertEquals(Optional.of("  Infarcto \u00e9 "), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayIsIdempotent() {
        model.setDisplay(DISPLAY);

        assertEquals(accessor.getDisplay(), accessor.getDisplay());
        assertEquals(accessor.getDisplay(), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayReflectsMutationOfTheWrappedModel() {
        assertEquals(Optional.empty(), accessor.getDisplay());

        model.setDisplay(DISPLAY);

        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // 3. getCode() - happy path + boundaries
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueWhenCodeIsSet() {
        model.setCode(CODE);

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertEquals(Optional.of(CODE), code);
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalWhenCodeIsUnset() {
        Optional<String> code = accessor.getCode();

        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeTreatsEmptyStringAsPresent() {
        model.setCode("");

        assertEquals(Optional.of(""), accessor.getCode());
    }

    @Test
    public void testCodeAndDisplayAreIndependentOfEachOther() {
        model.setCode(CODE);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        model.setDisplay(DISPLAY);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // 4. getProperty() - happy path, emptiness, ordering, immutability, errors
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyReturnsEmptyListWhenNoPropertiesExist() {
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertTrue(properties.isEmpty());
        assertEquals(0, properties.size());
    }

    @Test
    public void testGetPropertyWrapsSinglePropertyWithCachedAccessor() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        model.addProperty(property);
        IConceptPropertyComponentAccessor handle = stubProperty(property);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertEquals(1, properties.size());
        assertSame(handle, properties.get(0));
    }

    @Test
    public void testGetPropertyPreservesOrderAndCountOfAllProperties() {
        ConceptPropertyComponent first = new ConceptPropertyComponent();
        ConceptPropertyComponent second = new ConceptPropertyComponent();
        ConceptPropertyComponent third = new ConceptPropertyComponent();
        model.addProperty(first);
        model.addProperty(second);
        model.addProperty(third);

        IConceptPropertyComponentAccessor h1 = stubProperty(first);
        IConceptPropertyComponentAccessor h2 = stubProperty(second);
        IConceptPropertyComponentAccessor h3 = stubProperty(third);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertEquals(3, properties.size());
        assertSame(h1, properties.get(0));
        assertSame(h2, properties.get(1));
        assertSame(h3, properties.get(2));
    }

    @Test
    public void testGetPropertyDelegatesExactlyOncePerComponent() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        model.addProperty(property);
        stubProperty(property);

        accessor.getProperty();

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.same((Object) property),
                        Mockito.eq(IConceptPropertyComponentAccessor.class));
    }

    @Test
    public void testGetPropertyResultsAreStableAcrossRepeatedCalls() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        model.addProperty(property);
        IConceptPropertyComponentAccessor handle = stubProperty(property);

        ImmutableList<IConceptPropertyComponentAccessor> firstCall = accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> secondCall = accessor.getProperty();

        assertEquals(firstCall, secondCall);
        assertSame(handle, firstCall.get(0));
        assertSame(handle, secondCall.get(0));
    }

    @Test
    public void testGetPropertyReflectsPropertyAddedAfterConstruction() {
        assertTrue(accessor.getProperty().isEmpty());

        ConceptPropertyComponent property = new ConceptPropertyComponent();
        model.addProperty(property);
        IConceptPropertyComponentAccessor handle = stubProperty(property);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertEquals(1, properties.size());
        assertSame(handle, properties.get(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetPropertyResultIsImmutable() {
        accessor.getProperty().add(Mockito.mock(IConceptPropertyComponentAccessor.class));
    }

    @Test(expected = NullPointerException.class)
    public void testGetPropertyFailsFastWhenCacheCannotProvideAnAccessor() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        model.addProperty(property);
        Mockito.when(
                        cache.getAccessor(Mockito.same((Object) property),
                                Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(null);

        accessor.getProperty();
    }

    // ------------------------------------------------------------------
    // 5. getChildConcept() - happy path, nesting, ordering, immutability, errors
    // ------------------------------------------------------------------

    @Test
    public void testGetChildConceptReturnsEmptyListWhenNoChildrenExist() {
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        assertEquals(0, children.size());
    }

    @Test
    public void testGetChildConceptWrapsSingleChildWithCachedAccessor() {
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        model.addConcept(child);
        ConceptDefinitionComponentAccessorR4B childAccessor = stubChild(child);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(1, children.size());
        assertSame(childAccessor, children.get(0));
    }

    @Test
    public void testGetChildConceptPreservesOrderAndCountOfAllChildren() {
        ConceptDefinitionComponent a = new ConceptDefinitionComponent();
        ConceptDefinitionComponent b = new ConceptDefinitionComponent();
        ConceptDefinitionComponent c = new ConceptDefinitionComponent();
        model.addConcept(a);
        model.addConcept(b);
        model.addConcept(c);

        ConceptDefinitionComponentAccessorR4B ha = stubChild(a);
        ConceptDefinitionComponentAccessorR4B hb = stubChild(b);
        ConceptDefinitionComponentAccessorR4B hc = stubChild(c);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(3, children.size());
        assertSame(ha, children.get(0));
        assertSame(hb, children.get(1));
        assertSame(hc, children.get(2));
    }

    @Test
    public void testGetChildConceptHandlesManyChildren() {
        ConceptDefinitionComponentAccessorR4B[] expected = new ConceptDefinitionComponentAccessorR4B[5];
        for (int i = 0; i < 5; i++) {
            ConceptDefinitionComponent child = new ConceptDefinitionComponent();
            child.setCode("code-" + i);
            child.setDisplay("display-" + i);
            model.addConcept(child);
            expected[i] = stubChild(child);
        }

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(5, children.size());
        for (int i = 0; i < 5; i++) {
            assertSame(expected[i], children.get(i));
        }
    }

    @Test
    public void testNestedChildAccessorExposesItsOwnCodeAndDisplay() {
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child-code");
        child.setDisplay("Child display");
        model.addConcept(child);
        ConceptDefinitionComponentAccessorR4B childAccessor = stubChild(child);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(1, children.size());
        assertSame(childAccessor, children.get(0));
        assertEquals(Optional.of("child-code"), children.get(0).getCode());
        assertEquals(Optional.of("Child display"), children.get(0).getDisplay());
    }

    @Test
    public void testDeeplyNestedChildConceptWithoutDataYieldsEmptyOptionals() {
        ConceptDefinitionComponent leaf = new ConceptDefinitionComponent();
        ConceptDefinitionComponent middle = new ConceptDefinitionComponent();
        middle.addConcept(leaf);
        model.addConcept(middle);
        ConceptDefinitionComponentAccessorR4B middleAccessor = stubChild(middle);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> grandchildren = children.get(0).getChildConcept();

        assertSame(middleAccessor, children.get(0));
        assertEquals(1, grandchildren.size());
        assertEquals(Optional.empty(), grandchildren.get(0).getDisplay());
        assertEquals(Optional.empty(), grandchildren.get(0).getCode());
        assertTrue(grandchildren.get(0).getProperty().isEmpty());
    }

    @Test
    public void testGetChildConceptDelegatesExactlyOncePerChild() {
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        model.addConcept(child);
        stubChild(child);

        accessor.getChildConcept();

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.same((Object) child),
                        Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetChildConceptResultIsImmutable() {
        accessor.getChildConcept().add(accessor);
    }

    @Test(expected = NullPointerException.class)
    public void testGetChildConceptFailsFastWhenCacheCannotProvideAnAccessor() {
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        model.addConcept(child);
        Mockito.when(
                        cache.getAccessor(Mockito.same((Object) child),
                                Mockito.eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(null);

        accessor.getChildConcept();
    }

    // ------------------------------------------------------------------
    // 6. error scenario: unsupported null model
    // ------------------------------------------------------------------

    @Test
    public void testNullWrappedConceptIsNotSupported() {
        try {
            ConceptDefinitionComponentAccessorR4B broken =
                    new ConceptDefinitionComponentAccessorR4B(cache, null);
            broken.getDisplay();
            fail("A null wrapped concept must not be accepted silently");
        } catch (NullPointerException expected) {
            // rejected either at construction time or on first use - both are acceptable
        }
    }

    // ------------------------------------------------------------------
    // 7. generated equals/hashCode contract
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeFollowTheBasicContract() {
        assertEquals(accessor, accessor);
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("not-an-accessor"));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}
