package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link ConceptDefinitionComponentAccessorR4}.
 */
public class ConceptDefinitionComponentAccessorR4Test {

    private static final String CODE = "195967001";
    private static final String DISPLAY = "Acute bronchitis (disorder)";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ConceptDefinitionComponentAccessorR4 accessorFor(CodeSystem.ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR4(cache, concept);
    }

    private CodeSystem.ConceptDefinitionComponent conceptWith(String code, String display) {
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        if (code != null) {
            concept.setCode(code);
        }
        if (display != null) {
            concept.setDisplay(display);
        }
        return concept;
    }

    private CodeSystem.ConceptDefinitionComponent.Property newProperty(String code) {
        return new CodeSystem.ConceptDefinitionComponent.Property()
                .setCode(code)
                .setValue(new CodeableConcept().setText("value of " + code));
    }

    // ------------------------------------------------------------------
    // constructor / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForWrappedConcept() {
        CodeSystem.ConceptDefinitionComponent concept = conceptWith(CODE, DISPLAY);

        ConceptDefinitionComponentAccessorR4 accessor = new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertNotNull(accessor);
        assertTrue("must implement IConceptDefinitionComponentAccessor",
                accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue("must implement IBackboneElementAccessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must implement IElementAccessor", accessor instanceof IElementAccessor);
        assertTrue("must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("must be an Accessor", accessor instanceof Accessor);
        assertTrue("must be a BackboneElementAccessorR4", accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void testConstructorWorksWithCompletelyEmptyConcept() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorFor(new CodeSystem.ConceptDefinitionComponent());

        assertFalse(accessor.getDisplay().isPresent());
        assertFalse(accessor.getCode().isPresent());
        assertTrue(accessor.getProperty().isEmpty());
        assertTrue(accessor.getChildConcept().isEmpty());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsValueWhenDisplayIsSet() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(conceptWith(CODE, DISPLAY));

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
    }

    @Test
    public void testGetDisplayReturnsEmptyWhenDisplayIsNotSet() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(conceptWith(CODE, null));

        Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertFalse(display.isPresent());
    }

    @Test
    public void testGetDisplayReturnsEmptyWhenDisplayIsSetToEmptyString() {
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setDisplay("");
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(concept);

        assertFalse("an empty display element must be reported as absent",
                accessor.getDisplay().isPresent());
    }

    @Test
    public void testGetDisplayReflectsRemovedDisplay() {
        CodeSystem.ConceptDefinitionComponent concept =
                new CodeSystem.ConceptDefinitionComponent().setDisplay(DISPLAY);
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(concept);

        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());

        concept.setDisplay(null);

        assertFalse(accessor.getDisplay().isPresent());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueWhenCodeIsSet() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(conceptWith(CODE, DISPLAY));

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
    }

    @Test
    public void testGetCodeReturnsEmptyWhenCodeIsNotSet() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(conceptWith(null, DISPLAY));

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
    }

    @Test
    public void testGetCodeReturnsEmptyWhenCodeIsSetToEmptyString() {
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setCode("");
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(concept);

        assertFalse("an empty code element must be reported as absent",
                accessor.getCode().isPresent());
    }

    @Test
    public void testGetCodeReflectsRemovedCode() {
        CodeSystem.ConceptDefinitionComponent concept =
                new CodeSystem.ConceptDefinitionComponent().setCode(CODE);
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(concept);

        assertEquals(Optional.of(CODE), accessor.getCode());

        concept.setCode(null);

        assertFalse(accessor.getCode().isPresent());
    }

    // ------------------------------------------------------------------
    // cache independence of the simple getters
    // ------------------------------------------------------------------

    @Test
    public void testDisplayAndCodeAreReadWithoutTouchingTheCache() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(conceptWith(CODE, DISPLAY));
        Mockito.reset(cache);

        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
        assertEquals(Optional.of(CODE), accessor.getCode());

        Mockito.verifyNoMoreInteractions(cache);
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyReturnsEmptyListWhenNoPropertiesAreDefined() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorFor(new CodeSystem.ConceptDefinitionComponent().setCode(CODE));
        Mockito.reset(cache);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertTrue(properties.isEmpty());
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetPropertyMapsSinglePropertyViaCache() {
        CodeSystem.ConceptDefinitionComponent.Property property = newProperty("definition");
        CodeSystem.ConceptDefinitionComponent concept =
                new CodeSystem.ConceptDefinitionComponent().addProperty(property);

        IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class))
                .thenReturn(propertyAccessor);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessorFor(concept).getProperty();

        assertThat(properties, contains(propertyAccessor));
        Mockito.verify(cache).getAccessor(property, IConceptPropertyComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetPropertyPreservesOrderOfMultipleProperties() {
        CodeSystem.ConceptDefinitionComponent.Property first = newProperty("first");
        CodeSystem.ConceptDefinitionComponent.Property second = newProperty("second");
        CodeSystem.ConceptDefinitionComponent.Property third = newProperty("third");
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent()
                .addProperty(first)
                .addProperty(second)
                .addProperty(third);

        IConceptPropertyComponentAccessor firstAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor thirdAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(first, IConceptPropertyComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IConceptPropertyComponentAccessor.class)).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(third, IConceptPropertyComponentAccessor.class)).thenReturn(thirdAccessor);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessorFor(concept).getProperty();

        assertThat(properties, contains(firstAccessor, secondAccessor, thirdAccessor));
        assertEquals(3, properties.size());
    }

    @Test
    public void testGetPropertyIsRepeatable() {
        CodeSystem.ConceptDefinitionComponent.Property property = newProperty("definition");
        CodeSystem.ConceptDefinitionComponent concept =
                new CodeSystem.ConceptDefinitionComponent().addProperty(property);

        IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class))
                .thenReturn(propertyAccessor);

        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(concept);

        ImmutableList<IConceptPropertyComponentAccessor> firstCall = accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> secondCall = accessor.getProperty();

        assertEquals(firstCall, secondCall);
        assertThat(secondCall, contains(propertyAccessor));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetPropertyReturnsImmutableList() {
        CodeSystem.ConceptDefinitionComponent.Property property = newProperty("definition");
        CodeSystem.ConceptDefinitionComponent concept =
                new CodeSystem.ConceptDefinitionComponent().addProperty(property);

        IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class))
                .thenReturn(propertyAccessor);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessorFor(concept).getProperty();

        properties.add(Mockito.mock(IConceptPropertyComponentAccessor.class));
    }

    @Test
    public void testGetPropertyThrowsWhenCacheCannotProvideAnAccessor() {
        CodeSystem.ConceptDefinitionComponent.Property property = newProperty("definition");
        CodeSystem.ConceptDefinitionComponent concept =
                new CodeSystem.ConceptDefinitionComponent().addProperty(property);
        // the cache is not stubbed -> it returns null

        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(concept);

        try {
            accessor.getProperty();
            fail("expected a NullPointerException because the cache returned no accessor");
        } catch (NullPointerException expected) {
            // expected: null cannot be collected into an ImmutableList
        }
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetChildConceptReturnsEmptyListWhenNoChildConceptsExist() {
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorFor(new CodeSystem.ConceptDefinitionComponent().setCode(CODE));
        Mockito.reset(cache);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetChildConceptMapsSingleNestedConceptViaCache() {
        CodeSystem.ConceptDefinitionComponent child = conceptWith("child-code", "Child concept");
        CodeSystem.ConceptDefinitionComponent parent =
                new CodeSystem.ConceptDefinitionComponent().addConcept(child);

        IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessorFor(parent).getChildConcept();

        assertThat(children, contains(childAccessor));
        Mockito.verify(cache).getAccessor(child, IConceptDefinitionComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetChildConceptPreservesOrderOfNestedConcepts() {
        CodeSystem.ConceptDefinitionComponent first = conceptWith("a", "First");
        CodeSystem.ConceptDefinitionComponent second = conceptWith("b", "Second");
        CodeSystem.ConceptDefinitionComponent third = conceptWith("c", "Third");
        CodeSystem.ConceptDefinitionComponent parent = new CodeSystem.ConceptDefinitionComponent()
                .setCode(CODE)
                .setDisplay(DISPLAY)
                .addConcept(first)
                .addConcept(second)
                .addConcept(third);

        IConceptDefinitionComponentAccessor firstAccessor = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor thirdAccessor = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(secondAccessor);
        Mockito.when(cache.getAccessor(third, IConceptDefinitionComponentAccessor.class)).thenReturn(thirdAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessorFor(parent).getChildConcept();

        assertThat(children, contains(firstAccessor, secondAccessor, thirdAccessor));
        assertEquals(3, children.size());
    }

    @Test
    public void testGetChildConceptIsRepeatable() {
        CodeSystem.ConceptDefinitionComponent child = conceptWith("child-code", "Child concept");
        CodeSystem.ConceptDefinitionComponent parent =
                new CodeSystem.ConceptDefinitionComponent().addConcept(child);

        IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);

        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(parent);

        ImmutableList<IConceptDefinitionComponentAccessor> firstCall = accessor.getChildConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> secondCall = accessor.getChildConcept();

        assertEquals(firstCall, secondCall);
        assertThat(secondCall, contains(childAccessor));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetChildConceptReturnsImmutableList() {
        CodeSystem.ConceptDefinitionComponent child = conceptWith("child-code", "Child concept");
        CodeSystem.ConceptDefinitionComponent parent =
                new CodeSystem.ConceptDefinitionComponent().addConcept(child);

        IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessorFor(parent).getChildConcept();

        children.add(Mockito.mock(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetChildConceptThrowsWhenCacheCannotProvideAnAccessor() {
        CodeSystem.ConceptDefinitionComponent child = conceptWith("child-code", "Child concept");
        CodeSystem.ConceptDefinitionComponent parent =
                new CodeSystem.ConceptDefinitionComponent().addConcept(child);
        // the cache is not stubbed -> it returns null

        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(parent);

        try {
            accessor.getChildConcept();
            fail("expected a NullPointerException because the cache returned no accessor");
        } catch (NullPointerException expected) {
            // expected: null cannot be collected into an ImmutableList
        }
    }

    @Test
    public void testChildConceptsAreWrappedIndependentlyOfTheirOwnAccessors() {
        CodeSystem.ConceptDefinitionComponent grandChild = conceptWith("grand-child", "Grand child");
        CodeSystem.ConceptDefinitionComponent child =
                new CodeSystem.ConceptDefinitionComponent().setCode("child").addConcept(grandChild);
        CodeSystem.ConceptDefinitionComponent parent =
                new CodeSystem.ConceptDefinitionComponent().setCode(CODE).addConcept(child);

        IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor grandChildAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);
        Mockito.when(cache.getAccessor(grandChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(grandChildAccessor);

        ConceptDefinitionComponentAccessorR4 parentAccessor = accessorFor(parent);
        ImmutableList<IConceptDefinitionComponentAccessor> children = parentAccessor.getChildConcept();

        assertEquals(1, children.size());
        assertSame(childAccessor, children.get(0));
        // the parent accessor does not touch the grand child
        Mockito.verify(cache, Mockito.never()).getAccessor(grandChild, IConceptDefinitionComponentAccessor.class);
    }

    private static void assertSame(Object expected, Object actual) {
        org.junit.Assert.assertSame(expected, actual);
    }

    // ------------------------------------------------------------------
    // inherited behaviour + object contract
    // ------------------------------------------------------------------

    @Test
    public void testInheritedBaseAccessorBehaviourIsUsable() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(conceptWith(CODE, DISPLAY));

        assertNotNull(accessor.children());
        Optional<IPropertyAccessor> displayChild = accessor.getChildByName("display");
        assertNotNull(displayChild);
        assertNotNull(accessor.toString());
    }

    @Test
    public void testEqualsAndHashCodeFollowTheObjectContract() {
        ConceptDefinitionComponentAccessorR4 accessor = accessorFor(conceptWith(CODE, DISPLAY));

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
    }
}
