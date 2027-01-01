package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link ConceptDefinitionComponentAccessorR5}.
 *
 * Tested (declared) members:
 * <ul>
 *   <li>{@code ConceptDefinitionComponentAccessorR5(IAccessorCache, ConceptDefinitionComponent)}</li>
 *   <li>{@code Optional<String> getDisplay()}</li>
 *   <li>{@code Optional<String> getCode()}</li>
 *   <li>{@code ImmutableList<IConceptPropertyComponentAccessor> getProperty()}</li>
 *   <li>{@code ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()}</li>
 * </ul>
 *
 * Only real objects of the library are constructed; the collaborator {@link IAccessorCache}
 * (and the accessors it hands out) are test doubles because they are pure collaborators of
 * the class under test.
 */
public class ConceptDefinitionComponentAccessorR5Test {

    private IAccessorCache cache;
    private ConceptDefinitionComponent concept;
    private ConceptDefinitionComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.concept = new ConceptDefinitionComponent();
        this.accessor = new ConceptDefinitionComponentAccessorR5(this.cache, this.concept);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ConceptDefinitionComponentAccessorR5 accessorFor(ConceptDefinitionComponent model) {
        return new ConceptDefinitionComponentAccessorR5(cache, model);
    }

    private ConceptDefinitionComponent newConcept(String code, String display) {
        ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.setCode(code);
        component.setDisplay(display);
        return component;
    }

    // ==================================================================
    // 1. constructor / general wiring
    // ==================================================================

    @Test
    public void testConstructorCreatesWorkingWrapper() {
        ConceptDefinitionComponent model = newConcept("code-a", "Display A");
        ConceptDefinitionComponentAccessorR5 subject = new ConceptDefinitionComponentAccessorR5(cache, model);

        assertNotNull(subject);
        assertEquals(Optional.of("code-a"), subject.getCode());
        assertEquals(Optional.of("Display A"), subject.getDisplay());
        assertTrue(subject.getProperty().isEmpty());
        assertTrue(subject.getChildConcept().isEmpty());
    }

    @Test
    public void testAccessorImplementsAllDeclaredTypes() {
        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR5);
        assertTrue(accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testResultsDoNotDependOnTheUsedCacheInstance() {
        ConceptDefinitionComponent model = newConcept("c", "d");
        ConceptDefinitionComponentAccessorR5 other =
                new ConceptDefinitionComponentAccessorR5(Mockito.mock(IAccessorCache.class), model);

        assertEquals(Optional.of("c"), other.getCode());
        assertEquals(Optional.of("d"), other.getDisplay());
        assertTrue(other.getProperty().isEmpty());
        assertTrue(other.getChildConcept().isEmpty());
    }

    // ==================================================================
    // 2. getDisplay()
    // ==================================================================

    @Test
    public void testGetDisplayReturnsWrappedValueWhenPresent() {
        concept.setDisplay("Test concept display");

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("Test concept display", display.get());
        assertEquals(Optional.of("Test concept display"), display);
    }

    @Test
    public void testGetDisplayReturnsEmptyWhenDisplayIsNotSet() {
        assertFalse(concept.hasDisplay());

        Optional<String> display = accessor.getDisplay();

        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    @Test
    public void testGetDisplayIsEmptyWhenDisplayIsSetToEmptyOrNull() {
        concept.setDisplay("");
        assertEquals(Optional.empty(), accessor.getDisplay());

        concept.setDisplay("something");
        assertEquals(Optional.of("something"), accessor.getDisplay());

        concept.setDisplay((String) null);
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayFollowsLiveChangesOfTheWrappedConcept() {
        assertEquals(Optional.empty(), accessor.getDisplay());

        concept.setDisplay("late display");
        assertEquals(Optional.of("late display"), accessor.getDisplay());

        concept.setDisplay("another display");
        assertEquals(Optional.of("another display"), accessor.getDisplay());

        concept.setDisplay((String) null);
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayPassesSpecialCharactersUnchanged() {
        String special = "  Über • 日本語 \t\t \"quoted\" \\ slash / newline\nvalue  ";
        concept.setDisplay(special);

        assertEquals(Optional.of(special), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayHandlesVeryLongValue() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            builder.append('x');
        }
        String longValue = builder.toString();
        concept.setDisplay(longValue);

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals(longValue, display.get());
        assertEquals(longValue.length(), display.get().length());
    }

    // ==================================================================
    // 3. getCode()
    // ==================================================================

    @Test
    public void testGetCodeReturnsWrappedValueWhenPresent() {
        concept.setCode("test-code");

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals("test-code", code.get());
        assertEquals(Optional.of("test-code"), code);
    }

    @Test
    public void testGetCodeReturnsEmptyWhenCodeIsNotSet() {
        assertFalse(concept.hasCode());

        Optional<String> code = accessor.getCode();

        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeIsEmptyWhenCodeIsSetToEmptyOrNull() {
        concept.setCode("");
        assertEquals(Optional.empty(), accessor.getCode());

        concept.setCode("real-code");
        assertEquals(Optional.of("real-code"), accessor.getCode());

        concept.setCode((String) null);
        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void testGetCodeFollowsLiveChangesOfTheWrappedConcept() {
        assertEquals(Optional.empty(), accessor.getCode());

        concept.setCode("first");
        assertEquals(Optional.of("first"), accessor.getCode());

        concept.setCode("second");
        assertEquals(Optional.of("second"), accessor.getCode());
    }

    @Test
    public void testGetCodeKeepsSpacesAndSymbols() {
        concept.setCode("code with spaces-and_symbols.1");

        assertEquals(Optional.of("code with spaces-and_symbols.1"), accessor.getCode());
    }

    // ==================================================================
    // 4. getProperty()
    // ==================================================================

    @Test
    public void testGetPropertyReturnsEmptyListWhenNoPropertiesAreDefined() {
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertTrue(properties.isEmpty());
        assertEquals(0, properties.size());
    }

    @Test
    public void testGetPropertyWrapsEveryPropertyUsingTheCache() {
        ConceptPropertyComponent first = new ConceptPropertyComponent();
        ConceptPropertyComponent second = new ConceptPropertyComponent();
        concept.addProperty(first);
        concept.addProperty(second);

        IConceptPropertyComponentAccessor firstAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(first, IConceptPropertyComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IConceptPropertyComponentAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));

        Mockito.verify(cache).getAccessor(first, IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache).getAccessor(second, IConceptPropertyComponentAccessor.class);
    }

    @Test
    public void testGetPropertyPreservesOrderAndSizeForManyProperties() {
        int count = 25;
        ConceptPropertyComponent[] properties = new ConceptPropertyComponent[count];
        IConceptPropertyComponentAccessor[] expected = new IConceptPropertyComponentAccessor[count];

        for (int i = 0; i < count; i++) {
            properties[i] = new ConceptPropertyComponent();
            expected[i] = Mockito.mock(IConceptPropertyComponentAccessor.class);
            Mockito.when(cache.getAccessor(properties[i], IConceptPropertyComponentAccessor.class))
                    .thenReturn(expected[i]);
            concept.addProperty(properties[i]);
        }

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        assertEquals(count, result.size());
        for (int i = 0; i < count; i++) {
            assertSame(expected[i], result.get(i));
        }
        Mockito.verify(cache, Mockito.times(count))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class));
    }

    @Test
    public void testGetPropertyResultIsImmutable() {
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        try {
            properties.add(Mockito.mock(IConceptPropertyComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for a mutating call on the returned list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }

        try {
            properties.set(0, Mockito.mock(IConceptPropertyComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for a mutating call on the returned list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetPropertyThrowsNullPointerExceptionWhenCacheDeliversNoAccessor() {
        concept.addProperty(new ConceptPropertyComponent());
        // the mock cache is deliberately NOT stubbed -> getAccessor(...) returns null

        try {
            accessor.getProperty();
            fail("Expected a NullPointerException because ImmutableList cannot hold null accessors");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testRepeatedGetPropertyCallsAreConsistent() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        concept.addProperty(property);
        IConceptPropertyComponentAccessor propertyAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class)).thenReturn(propertyAccessor);

        ImmutableList<IConceptPropertyComponentAccessor> first = accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> second = accessor.getProperty();

        assertEquals(first, second);
        assertEquals(first.size(), second.size());
        assertEquals(1, second.size());
    }

    // ==================================================================
    // 5. getChildConcept()
    // ==================================================================

    @Test
    public void testGetChildConceptReturnsEmptyListWhenNoChildConceptsExist() {
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        assertEquals(0, children.size());
    }

    @Test
    public void testGetChildConceptWrapsEveryChildConceptUsingTheCache() {
        ConceptDefinitionComponent childA = newConcept("child-a", "Child A");
        ConceptDefinitionComponent childB = newConcept("child-b", null);
        concept.addConcept(childA);
        concept.addConcept(childB);

        ConceptDefinitionComponentAccessorR5 wrapperA = accessorFor(childA);
        ConceptDefinitionComponentAccessorR5 wrapperB = accessorFor(childB);
        Mockito.when(cache.getAccessor(childA, IConceptDefinitionComponentAccessor.class)).thenReturn(wrapperA);
        Mockito.when(cache.getAccessor(childB, IConceptDefinitionComponentAccessor.class)).thenReturn(wrapperB);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(2, children.size());
        assertSame(wrapperA, children.get(0));
        assertSame(wrapperB, children.get(1));
        assertEquals(Optional.of("child-a"), children.get(0).getCode());
        assertEquals(Optional.of("Child A"), children.get(0).getDisplay());
        assertEquals(Optional.empty(), children.get(1).getDisplay());

        Mockito.verify(cache).getAccessor(childA, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(childB, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void testGetChildConceptSupportsNestedChildConcepts() {
        ConceptDefinitionComponent child = newConcept("child", "Child");
        ConceptDefinitionComponent grandChild = newConcept("grand-child", "Grand Child");
        child.addConcept(grandChild);
        concept.addConcept(child);

        ConceptDefinitionComponentAccessorR5 childAccessor = accessorFor(child);
        ConceptDefinitionComponentAccessorR5 grandChildAccessor = accessorFor(grandChild);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        Mockito.when(cache.getAccessor(grandChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(grandChildAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(1, children.size());
        assertSame(childAccessor, children.get(0));

        ImmutableList<IConceptDefinitionComponentAccessor> grandchildren = children.get(0).getChildConcept();
        assertEquals(1, grandchildren.size());
        assertSame(grandChildAccessor, grandchildren.get(0));
        assertEquals(Optional.of("grand-child"), grandchildren.get(0).getCode());
    }

    @Test
    public void testGetChildConceptReflectsRemovalOfChildConcepts() {
        ConceptDefinitionComponent child = newConcept("child", "Child");
        concept.addConcept(child);
        ConceptDefinitionComponentAccessorR5 childAccessor = accessorFor(child);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);

        assertEquals(1, accessor.getChildConcept().size());

        concept.getConcept().remove(child);

        assertTrue(accessor.getChildConcept().isEmpty());
    }

    @Test
    public void testGetChildConceptResultIsImmutable() {
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        try {
            children.add(accessor);
            fail("Expected an UnsupportedOperationException for a mutating call on the returned list");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetChildConceptThrowsNullPointerExceptionWhenCacheDeliversNoAccessor() {
        concept.addConcept(newConcept("orphan", "Orphan"));
        // the mock cache is deliberately NOT stubbed -> getAccessor(...) returns null

        try {
            accessor.getChildConcept();
            fail("Expected a NullPointerException because ImmutableList cannot hold null accessors");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testRepeatedGetChildConceptCallsAreConsistent() {
        ConceptDefinitionComponent child = newConcept("child", "Child");
        concept.addConcept(child);
        ConceptDefinitionComponentAccessorR5 childAccessor = accessorFor(child);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);

        ImmutableList<IConceptDefinitionComponentAccessor> first = accessor.getChildConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> second = accessor.getChildConcept();

        assertEquals(first, second);
        assertEquals(1, second.size());
    }

    // ==================================================================
    // 6. independence of wrappers
    // ==================================================================

    @Test
    public void testAccessorsWrappingDifferentConceptsAreIndependent() {
        ConceptDefinitionComponent other = newConcept("other-code", "Other display");
        ConceptDefinitionComponentAccessorR5 otherAccessor = accessorFor(other);
        assertNotSame(accessor, otherAccessor);

        concept.setCode("my-code");
        concept.setDisplay("My display");
        other.setCode("their-code");
        other.setDisplay("Their display");

        assertEquals(Optional.of("my-code"), accessor.getCode());
        assertEquals(Optional.of("My display"), accessor.getDisplay());
        assertEquals(Optional.of("their-code"), otherAccessor.getCode());
        assertEquals(Optional.of("Their display"), otherAccessor.getDisplay());
    }

    @Test
    public void testChildConceptAccessorsAreIndependentFromParentAccessor() {
        ConceptDefinitionComponent child = newConcept("child-code", "Child display");
        concept.addConcept(child);
        ConceptDefinitionComponentAccessorR5 childAccessor = accessorFor(child);
        Mockito.when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);

        assertEquals(Optional.empty(), childAccessor.getDisplay() == null ? Optional.empty() : childAccessor.getDisplay());

        child.setCode("changed-child-code");
        assertEquals(Optional.of("changed-child-code"), childAccessor.getCode());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    // ==================================================================
    // 7. equals / hashCode basics (Lombok @EqualsAndHashCode(callSuper = true))
    // ==================================================================

    @Test
    public void testEqualsIsReflexiveAndTypeSafe() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("ConceptDefinitionComponentAccessorR5"));
    }

    @Test
    public void testHashCodeIsStableAcrossInvocations() {
        int first = accessor.hashCode();
        int second = accessor.hashCode();

        assertEquals(first, second);
    }
}
