package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR5}.
 *
 * <p>The accessor cache ({@link IAccessorCache}) and the resolved element definition
 * accessors ({@link IElementDefinitionAccessor}) are collaborators of the library whose
 * concrete implementations are not part of the tested unit, therefore lightweight test
 * doubles are used for them; everything under test is built from real HPI/FHIR R5 model
 * objects.</p>
 */
public class StructureDefinitionDifferentialComponentAccessorR5Test {

    private IAccessorCache cache;

    /** Maps the very element instances (identity!) to the accessors the cache shall return. */
    private Map<ElementDefinition, IElementDefinitionAccessor> accessorsByElement;

    @Before
    public void setUp() {
        cache = mock(IAccessorCache.class);
        accessorsByElement = new IdentityHashMap<ElementDefinition, IElementDefinitionAccessor>();
        when(cache.getAccessor(any(), eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> {
                    Object modelObject = invocation.getArguments()[0];
                    return accessorsByElement.computeIfAbsent(
                            (ElementDefinition) modelObject,
                            key -> mock(IElementDefinitionAccessor.class));
                });
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private StructureDefinitionDifferentialComponentAccessorR5 newAccessor(
            StructureDefinitionDifferentialComponent component) {
        return new StructureDefinitionDifferentialComponentAccessorR5(cache, component);
    }

    private IElementDefinitionAccessor registerAccessorFor(ElementDefinition element) {
        IElementDefinitionAccessor accessor = mock(IElementDefinitionAccessor.class);
        accessorsByElement.put(element, accessor);
        return accessor;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsComponentAndExposesFullInterfaceHierarchy() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();

        StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        assertNotNull(accessor);
        assertTrue("must implement the dedicated differential component accessor",
                accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    @Test
    public void testConstructorRejectsNullCache() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        try {
            new StructureDefinitionDifferentialComponentAccessorR5(null, component);
            fail("Expected the accessor to reject a null cache");
        } catch (NullPointerException | IllegalArgumentException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testConstructorRejectsNullDifferentialComponent() {
        try {
            new StructureDefinitionDifferentialComponentAccessorR5(cache, null);
            fail("Expected the accessor to reject a null differential component");
        } catch (NullPointerException | IllegalArgumentException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // getElement() - happy paths
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListWhenComponentHasNoElements() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        assertFalse("freshly created component must report no elements", component.hasElement());

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor(component).getElement();

        assertThat(elements, is(notNullValue()));
        assertThat(elements, is(empty()));
        verify(cache, never()).getAccessor(any(), eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementMapsSingleElementViaCache() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition element = new ElementDefinition().setId("elem-1").setPath("Patient.name");
        component.addElement(element);
        IElementDefinitionAccessor expected = registerAccessorFor(element);

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor(component).getElement();

        assertThat(elements, hasSize(1));
        assertSame(expected, elements.get(0));
        verify(cache, times(1)).getAccessor(eq(element), eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementPreservesElementOrder() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition first = new ElementDefinition().setId("first").setPath("Patient.name");
        ElementDefinition second = new ElementDefinition().setId("second").setPath("Patient.gender");
        ElementDefinition third = new ElementDefinition().setId("third").setPath("Patient.birthDate");
        component.addElement(first).addElement(second).addElement(third);

        IElementDefinitionAccessor firstAccessor = registerAccessorFor(first);
        IElementDefinitionAccessor secondAccessor = registerAccessorFor(second);
        IElementDefinitionAccessor thirdAccessor = registerAccessorFor(third);

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor(component).getElement();

        assertThat(elements, hasSize(3));
        assertSame(firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));
        assertSame(thirdAccessor, elements.get(2));
    }

    @Test
    public void testGetElementResolvesAccessorForExactElementInstances() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition first = new ElementDefinition().setPath("Observation.code");
        ElementDefinition second = new ElementDefinition().setPath("Observation.value");
        component.addElement(first).addElement(second);
        registerAccessorFor(first);
        registerAccessorFor(second);

        newAccessor(component).getElement();

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(cache, times(2)).getAccessor(captor.capture(), eq(IElementDefinitionAccessor.class));
        List<Object> resolved = captor.getAllValues();
        assertEquals(2, resolved.size());
        assertSame("first cached object must be the first differential element", first, resolved.get(0));
        assertSame("second cached object must be the second differential element", second, resolved.get(1));
    }

    @Test
    public void testGetElementHandlesManyElements() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        List<ElementDefinition> created = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            ElementDefinition element = new ElementDefinition().setId("elem-" + i).setPath("Patient.field" + i);
            component.addElement(element);
            created.add(element);
            registerAccessorFor(element);
        }

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor(component).getElement();

        assertThat(elements, hasSize(created.size()));
        for (int i = 0; i < created.size(); i++) {
            assertNotNull("accessor #" + i + " must be resolved", elements.get(i));
        }
        verify(cache, times(created.size())).getAccessor(any(), eq(IElementDefinitionAccessor.class));
    }

    // ------------------------------------------------------------------
    // getElement() - edge cases
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsImmutableList() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition element = new ElementDefinition().setPath("Patient.id");
        component.addElement(element);
        registerAccessorFor(element);

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor(component).getElement();

        assertTrue("getElement() must return an ImmutableList", elements instanceof ImmutableList);
        try {
            elements.add(mock(IElementDefinitionAccessor.class));
            fail("Expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetElementIsRepeatableAndDoesNotMutateWrappedModel() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition element = new ElementDefinition().setPath("Patient.active");
        component.addElement(element);
        IElementDefinitionAccessor expected = registerAccessorFor(element);

        StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);
        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertThat(firstCall, hasSize(1));
        assertThat(secondCall, hasSize(1));
        assertSame(expected, firstCall.get(0));
        assertSame(expected, secondCall.get(0));
        assertEquals("wrapped model must not be changed by getElement()", 1, component.getElement().size());
        assertSame(element, component.getElement().get(0));
        verify(cache, times(2)).getAccessor(any(), eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementDoesNotDeDuplicateIdenticalElements() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        ElementDefinition firstCopy = new ElementDefinition().setId("dup").setPath("Patient.name");
        ElementDefinition secondCopy = new ElementDefinition().setId("dup").setPath("Patient.name");
        component.addElement(firstCopy).addElement(secondCopy);

        IElementDefinitionAccessor firstAccessor = registerAccessorFor(firstCopy);
        IElementDefinitionAccessor secondAccessor = registerAccessorFor(secondCopy);

        ImmutableList<IElementDefinitionAccessor> elements = newAccessor(component).getElement();

        assertThat(elements, hasSize(2));
        assertSame(firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));
    }

    @Test
    public void testGetElementReflectsElementsAddedAfterWrapperCreation() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        assertThat(accessor.getElement(), is(empty()));

        ElementDefinition added = new ElementDefinition().setPath("Patient.telecom");
        component.addElement(added);
        IElementDefinitionAccessor expected = registerAccessorFor(added);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, hasSize(1));
        assertSame(expected, elements.get(0));
    }

    @Test
    public void testGetElementFailsWhenCacheCannotResolveAnAccessor() {
        IAccessorCache unresolvingCache = mock(IAccessorCache.class);
        when(unresolvingCache.getAccessor(any(), eq(IElementDefinitionAccessor.class)))
                .thenReturn((IElementDefinitionAccessor) null);

        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        component.addElement(new ElementDefinition().setPath("Patient.name"));

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(unresolvingCache, component);

        try {
            accessor.getElement();
            fail("Expected a NullPointerException because an ImmutableList cannot hold null accessors");
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // Object contract (generated by @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR5 accessor = newAccessor(component);

        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testNotEqualToAccessorWrappingADifferentComponent() {
        StructureDefinitionDifferentialComponent withElement = new StructureDefinitionDifferentialComponent()
                .addElement(new ElementDefinition().setPath("Patient.name"));
        StructureDefinitionDifferentialComponent withoutElement = new StructureDefinitionDifferentialComponent();

        StructureDefinitionDifferentialComponentAccessorR5 withElementAccessor = newAccessor(withElement);
        StructureDefinitionDifferentialComponentAccessorR5 withoutElementAccessor = newAccessor(withoutElement);

        assertNotEquals(withElementAccessor, withoutElementAccessor);
        assertNotEquals(withoutElementAccessor, withElementAccessor);
        assertNotEquals(null, withElementAccessor);
    }

    @Test
    public void testToStringIsAvailable() {
        StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        component.addElement(new ElementDefinition().setPath("Patient.name"));

        assertNotNull(String.valueOf(newAccessor(component)));
        assertNotNull(newAccessor(component).toString());
    }
}
