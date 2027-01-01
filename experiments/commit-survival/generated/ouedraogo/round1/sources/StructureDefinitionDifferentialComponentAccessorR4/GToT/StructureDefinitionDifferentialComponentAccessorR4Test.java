/*
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR4}.
 *
 * Real HAPI FHIR R4 model objects are used throughout; only the infrastructure
 * collaborator {@link IAccessorCache} (for which the library offers no public
 * concrete implementation in the given API) is replaced by a test double.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StructureDefinitionDifferentialComponentAccessorR4Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------ //
    // Helpers                                                            //
    // ------------------------------------------------------------------ //

    private static ElementDefinition createElement(final String path) {
        final ElementDefinition element = new ElementDefinition();
        element.setPath(path);
        return element;
    }

    private static StructureDefinitionDifferentialComponent createDifferential(
            final ElementDefinition... elements) {
        final StructureDefinitionDifferentialComponent differential =
                new StructureDefinitionDifferentialComponent();
        for (final ElementDefinition element : elements) {
            differential.addElement(element);
        }
        return differential;
    }

    /** Stubs the cache so that {@code element} resolves to a fresh accessor. */
    private IElementDefinitionAccessor stubAccessorFor(final ElementDefinition element) {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(accessor);
        return accessor;
    }

    // ------------------------------------------------------------------ //
    // Constructor                                                        //
    // ------------------------------------------------------------------ //

    @Test
    public void testConstructorWrapsComponentAndImplementsAllInterfaces() {
        final StructureDefinitionDifferentialComponent differential = createDifferential();

        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, differential);

        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR4);
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void testEqualityContractIsReflexiveAndRejectsForeignTypes() {
        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, createDifferential());

        // Lombok generates "if (o == this) return true;" before chaining to super.equals(...)
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }

    // ------------------------------------------------------------------ //
    // getElement() -- happy path                                         //
    // ------------------------------------------------------------------ //

    @Test
    public void testGetElementMapsEveryWrappedElementThroughTheCacheInOrder() {
        final ElementDefinition name = createElement("Patient.name");
        final ElementDefinition gender = createElement("Patient.gender");
        final ElementDefinition birthDate = createElement("Patient.birthDate");
        final StructureDefinitionDifferentialComponent differential = createDifferential(name, gender, birthDate);

        final IElementDefinitionAccessor nameAccessor = stubAccessorFor(name);
        final IElementDefinitionAccessor genderAccessor = stubAccessorFor(gender);
        final IElementDefinitionAccessor birthDateAccessor = stubAccessorFor(birthDate);

        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, differential);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertEquals(3, elements.size());
        assertSame(nameAccessor, elements.get(0));
        assertSame(genderAccessor, elements.get(1));
        assertSame(birthDateAccessor, elements.get(2));

        // exactly one lookup per element, always with the differential element definition token
        Mockito.verify(this.cache).getAccessor(name, IElementDefinitionAccessor.class);
        Mockito.verify(this.cache).getAccessor(gender, IElementDefinitionAccessor.class);
        Mockito.verify(this.cache).getAccessor(birthDate, IElementDefinitionAccessor.class);
    }

    @Test
    public void testGetElementReturnsEmptyImmutableListWhenComponentHasNoElements() {
        final StructureDefinitionDifferentialComponent differential = createDifferential();
        assertFalse(differential.hasElement());

        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, differential);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());

        try {
            elements.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("The returned list must be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetElementReturnsImmutableListForPopulatedComponent() {
        final ElementDefinition element = createElement("Observation.code");
        stubAccessorFor(element);

        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, createDifferential(element));

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertEquals(1, elements.size());
        try {
            elements.set(0, Mockito.mock(IElementDefinitionAccessor.class));
            fail("The returned list must be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------ //
    // getElement() -- behavioural edge cases                             //
    // ------------------------------------------------------------------ //

    @Test
    public void testGetElementIsRepeatableAndStable() {
        final ElementDefinition element = createElement("Task.status");
        final IElementDefinitionAccessor elementAccessor = stubAccessorFor(element);

        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, createDifferential(element));

        final ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();

        assertEquals(first, second);
        assertSame(elementAccessor, first.get(0));
        assertSame(elementAccessor, second.get(0));
    }

    @Test
    public void testTwoAccessorsWrappingTheSameComponentProduceEquivalentResults() {
        final ElementDefinition element = createElement("Group.member");
        stubAccessorFor(element);
        final StructureDefinitionDifferentialComponent differential = createDifferential(element);

        final StructureDefinitionDifferentialComponentAccessorR4 first =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, differential);
        final StructureDefinitionDifferentialComponentAccessorR4 second =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, differential);

        assertEquals(first.getElement(), second.getElement());
        assertEquals(second.getElement(), first.getElement());
    }

    @Test
    public void testGetElementReflectsElementsAddedOrRemovedAfterConstruction() {
        final StructureDefinitionDifferentialComponent differential = createDifferential();
        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(this.cache, differential);

        assertTrue(accessor.getElement().isEmpty());

        final ElementDefinition added = createElement("Encounter.reasonCode");
        final IElementDefinitionAccessor addedAccessor = stubAccessorFor(added);
        differential.addElement(added);

        final ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        assertEquals(1, elements.size());
        assertSame(addedAccessor, elements.get(0));

        differential.getElement().remove(added);
        assertTrue(accessor.getElement().isEmpty());
    }

    // ------------------------------------------------------------------ //
    // Error scenarios                                                    //
    // ------------------------------------------------------------------ //

    @Test
    public void testNullDifferentialComponentFailsWithNullPointerException() {
        try {
            final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                    new StructureDefinitionDifferentialComponentAccessorR4(this.cache, null);
            accessor.getElement();
            fail("Expected a NullPointerException for a null differential component.");
        } catch (final NullPointerException expected) {
            // expected: raised either by the super constructor chain or by getElement()
        }
    }

    @Test
    public void testNullCacheFailsWhenElementsHaveToBeResolved() {
        final StructureDefinitionDifferentialComponent differential = createDifferential(createElement("Patient.name"));

        try {
            final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                    new StructureDefinitionDifferentialComponentAccessorR4(null, differential);
            accessor.getElement();
            fail("Expected a NullPointerException because no cache is available to resolve elements.");
        } catch (final NullPointerException expected) {
            // expected: the cache is dereferenced while mapping the wrapped elements
        }
    }
}
