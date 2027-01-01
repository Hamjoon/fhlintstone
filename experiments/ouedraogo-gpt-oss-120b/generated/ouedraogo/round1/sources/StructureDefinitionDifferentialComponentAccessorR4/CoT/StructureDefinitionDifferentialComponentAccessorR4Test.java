package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link StructureDefinitionDifferentialComponentAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of {@code getElement()}</li>
 *   <li>the case where the wrapped differential component has no elements</li>
 *   <li>edge‑cases such as a {@code null} differential component passed to the constructor</li>
 *   <li>immutability of the returned {@link ImmutableList}</li>
 * </ul>
 */
public class StructureDefinitionDifferentialComponentAccessorR4Test {

    /* ----------------------------------------------------------------------
     * Helper classes – very small concrete implementations that satisfy the
     * library interfaces without pulling in the whole FHIR accessor hierarchy.
     * ---------------------------------------------------------------------- */

    /**
     * Minimal {@link IAccessorCache} implementation used by the tests.
     * It creates a {@link SimpleElementDefinitionAccessor} for every
     * {@link ElementDefinition} it receives.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject instanceof ElementDefinition && accessorType == IElementDefinitionAccessor.class) {
                return (T) new SimpleElementDefinitionAccessor((ElementDefinition) modelObject);
            }
            // For any other request we return null – the accessor under test never
            // asks for anything else.
            return null;
        }
    }

    /**
     * Very small concrete implementation of {@link IElementDefinitionAccessor}.
     * All optional‑returning methods deliver {@code Optional.empty()}, and the
     * list‑returning methods deliver empty immutable lists.
     *
     * The only purpose of this class is to make the test compile and to give
     * the accessor a non‑null object to wrap.
     */
    private static class SimpleElementDefinitionAccessor implements IElementDefinitionAccessor {

        private final ElementDefinition wrapped;

        SimpleElementDefinitionAccessor(ElementDefinition wrapped) {
            this.wrapped = wrapped;
        }

        /* ----- IAccessor (no methods) ------------------------------------ */

        /* ----- IBaseAccessor --------------------------------------------- */
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        /* ----- IElementDefinitionAccessor -------------------------------- */
        @Override
        public Optional<String> getId() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getPath() {
            return Optional.empty();
        }

        @Override
        public Optional<Integer> getMin() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getMax() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getDefinition() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getShort() {
            return Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getFixed() {
            return Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getPattern() {
            return Optional.empty();
        }

        @Override
        public Optional<IElementDefinitionBindingComponentAccessor> getBinding() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return ImmutableList.of();
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Public method extraction (for documentation purposes)
     * ---------------------------------------------------------------------- */
    // The class under test exposes only two public members:
    //  - public StructureDefinitionDifferentialComponentAccessorR4(IAccessorCache, StructureDefinitionDifferentialComponent)
    //  - public ImmutableList<IElementDefinitionAccessor> getElement()

    /* ----------------------------------------------------------------------
     * 2.  Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void getElement_returnsWrappedAccessors_whenElementsExist() {
        // arrange – a differential component containing a single element definition
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        ElementDefinition elementDef = new ElementDefinition();
        elementDef.setPath("Patient.name");
        diff.addElement(elementDef);               // adds the element to the internal list

        IAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diff);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert – list contains exactly one accessor and the accessor wraps the
        // same ElementDefinition instance we added.
        assertThat(result, hasSize(1));
        IElementDefinitionAccessor wrappedAccessor = result.get(0);
        assertTrue(wrappedAccessor instanceof SimpleElementDefinitionAccessor);
        // the SimpleElementDefinitionAccessor stores the original ElementDefinition;
        // we verify that it is the same instance.
        SimpleElementDefinitionAccessor simple = (SimpleElementDefinitionAccessor) wrappedAccessor;
        assertSame(elementDef, simple.wrapped);
    }

    @Test
    public void getElement_returnsEmptyImmutableList_whenNoElementsPresent() {
        // arrange – a differential component with no element definitions
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        IAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diff);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert – the list is empty and immutable
        assertThat(result, is(empty()));
        // Guava's ImmutableList throws UnsupportedOperationException on mutation attempts
        assertThrows(UnsupportedOperationException.class, () -> result.add(null));
    }

    /* ----------------------------------------------------------------------
     * 3.  Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_throwsNullPointerException_whenCacheIsNull() {
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        assertThrows(NullPointerException.class,
                () -> new StructureDefinitionDifferentialComponentAccessorR4(null, diff));
    }

    @Test
    public void constructor_throwsNullPointerException_whenDifferentialComponentIsNull() {
        IAccessorCache cache = new SimpleAccessorCache();
        assertThrows(NullPointerException.class,
                () -> new StructureDefinitionDifferentialComponentAccessorR4(cache, null));
    }

    @Test
    public void getElement_handlesDifferentialComponentWithoutHasElementFlag() {
        // In HAPI‑FHIR a freshly created StructureDefinitionDifferentialComponent
        // returns false for hasElement() even if its internal list is null.
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        // do NOT call addElement – we want the "no elements" branch.
        IAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diff);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // The method must return an empty immutable list rather than null.
        assertThat(result, is(empty()));
    }

    /* ----------------------------------------------------------------------
     * Utility – JUnit 4 does not have assertThrows until JUnit 4.13;
     * we provide a small wrapper for compatibility with older versions.
     * ---------------------------------------------------------------------- */
    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable executable) {
        try {
            executable.run();
            fail("Expected exception of type " + expectedType.getName() + " but none was thrown.");
        } catch (Throwable actual) {
            if (!expectedType.isInstance(actual)) {
                String msg = String.format("Expected exception of type %s but got %s",
                        expectedType.getName(), actual.getClass().getName());
                fail(msg);
            }
            // exception type matches – test passes
        }
    }
}
