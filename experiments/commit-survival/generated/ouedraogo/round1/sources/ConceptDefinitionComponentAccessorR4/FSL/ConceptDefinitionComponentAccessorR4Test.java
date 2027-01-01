package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR4}.
 */
public class ConceptDefinitionComponentAccessorR4Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        // The cache is only used to look up accessors for wrapped child elements.
        cache = Mockito.mock(IAccessorCache.class);
    }

    private static ConceptDefinitionComponent newConcept() {
        return new ConceptDefinitionComponent();
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessor() {
        ConceptDefinitionComponent concept = newConcept();
        concept.setCode("code-a");
        concept.setDisplay("Display A");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR4);
        assertTrue(accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testConstructorUsesWrappedConcept() {
        ConceptDefinitionComponent concept = newConcept();
        concept.setCode("observation-code");
        concept.setDisplay("Observation");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertEquals(Optional.of("observation-code"), accessor.getCode());
        assertEquals(Optional.of("Observation"), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsValueIfPresent() {
        ConceptDefinitionComponent concept = newConcept();
        concept.setDisplay("Foo Bar");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent());
        assertEquals("Foo Bar", display.get());
    }

    @Test
    public void testGetDisplayReturnsEmptyIfNotSet() {
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, newConcept());

        Optional<String> display = accessor.getDisplay();
        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    @Test
    public void testGetDisplayIsIndependentOfCode() {
        ConceptDefinitionComponent concept = newConcept();
        concept.setCode("only-code");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertFalse(accessor.getDisplay().isPresent());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueIfPresent() {
        ConceptDefinitionComponent concept = newConcept();
        concept.setCode("abc-123");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("abc-123", code.get());
    }

    @Test
    public void testGetCodeReturnsEmptyIfNotSet() {
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, newConcept());

        Optional<String> code = accessor.getCode();
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyIsEmptyByDefault() {
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, newConcept());

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertTrue(properties.isEmpty());
        assertEquals(0, properties.size());
        assertEquals(ImmutableList.of(), properties);
    }

    @Test
    public void testGetPropertyWrapsEveryPropertyComponent() {
        ConceptDefinitionComponent concept = newConcept();
        concept.addProperty();
        concept.addProperty();
        concept.addProperty();

        IConceptPropertyComponentAccessor first = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor second = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor third = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(first, second, third);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertEquals(3, properties.size());
        assertSame(first, properties.get(0));
        assertSame(second, properties.get(1));
        assertSame(third, properties.get(2));

        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(any(), eq(IConceptPropertyComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetPropertyUsesCorrectAccessorType() {
        ConceptDefinitionComponent concept = newConcept();
        concept.addProperty();

        IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(propertyAccessor);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertEquals(1, properties.size());
        assertSame(propertyAccessor, properties.get(0));
        // no lookup with the "wrong" accessor type happened
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(any(), eq(IConceptPropertyComponentAccessor.class));
    }

    @Test
    public void testGetPropertyReturnsImmutableList() {
        ConceptDefinitionComponent concept = newConcept();
        concept.addProperty();

        IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(propertyAccessor);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();
        try {
            properties.add(propertyAccessor);
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
        assertEquals(1, properties.size());
    }

    @Test
    public void testGetPropertyIsStableAcrossInvocations() {
        ConceptDefinitionComponent concept = newConcept();
        concept.addProperty();
        concept.addProperty();

        IConceptPropertyComponentAccessor first = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor second = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(first, second);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> once = accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> twice = accessor.getProperty();

        assertEquals(once, twice);
        assertEquals(2, once.size());
        assertEquals(2, twice.size());
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetChildConceptIsEmptyByDefault() {
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, newConcept());

        ImmutableList<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        assertNotNull(childConcepts);
        assertTrue(childConcepts.isEmpty());
        assertEquals(ImmutableList.of(), childConcepts);
    }

    @Test
    public void testGetChildConceptWrapsEveryNestedConcept() {
        ConceptDefinitionComponent concept = newConcept();
        concept.addConcept();
        concept.addConcept();

        IConceptDefinitionComponentAccessor first = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor second = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(first, second);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        assertEquals(2, childConcepts.size());
        assertSame(first, childConcepts.get(0));
        assertSame(second, childConcepts.get(1));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetChildConceptReturnsImmutableList() {
        ConceptDefinitionComponent concept = newConcept();
        concept.addConcept();

        IConceptDefinitionComponentAccessor child =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(child);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();
        try {
            childConcepts.add(child);
            fail("Expected an UnsupportedOperationException for an immutable list.");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
        assertEquals(1, childConcepts.size());
    }

    @Test
    public void testPropertiesAndChildConceptsAreHandledIndependently() {
        ConceptDefinitionComponent concept = newConcept();
        concept.setCode("parent");
        concept.setDisplay("Parent");
        concept.addProperty();
        concept.addConcept();

        IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(any(), eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(propertyAccessor);
        Mockito.when(cache.getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class)))
                .thenReturn(childAccessor);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertEquals(Optional.of("parent"), accessor.getCode());
        assertEquals(Optional.of("Parent"), accessor.getDisplay());

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();
        ImmutableList<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        assertEquals(1, properties.size());
        assertEquals(1, childConcepts.size());
        assertSame(propertyAccessor, properties.get(0));
        assertSame(childAccessor, childConcepts.get(0));

        // the property lookup must not have been served by the concept lookup and vice versa
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(any(), eq(IConceptPropertyComponentAccessor.class));
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated by lombok, calling super)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndNullSafe() {
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, newConcept());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }

    @Test
    public void testTwoAccessorsForDifferentConceptsAreNotEqual() {
        ConceptDefinitionComponent firstConcept = newConcept();
        firstConcept.setCode("first");
        ConceptDefinitionComponent secondConcept = newConcept();
        secondConcept.setCode("second");

        ConceptDefinitionComponentAccessorR4 first =
                new ConceptDefinitionComponentAccessorR4(cache, firstConcept);
        ConceptDefinitionComponentAccessorR4 second =
                new ConceptDefinitionComponentAccessorR4(cache, secondConcept);

        assertNotEquals(first, second);
    }
}
