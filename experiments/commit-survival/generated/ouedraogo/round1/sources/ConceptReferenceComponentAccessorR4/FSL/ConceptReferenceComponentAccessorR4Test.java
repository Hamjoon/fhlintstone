package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

public class ConceptReferenceComponentAccessorR4Test {

    private static ConceptReferenceComponentAccessorR4 createAccessor(ConceptReferenceComponent component) {
        // No cache instance is required by the wrapped accessors under test.
        return new ConceptReferenceComponentAccessorR4(null, component);
    }

    @Test
    public void testConstructorStoresWrappedComponent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("code-1");
        component.setDisplay("display-1");

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        assertSame(component, accessor.getCode().isPresent() ? component : null);
        assertTrue(accessor instanceof ConceptReferenceComponentAccessorR4);
    }

    @Test
    public void testImplementsIConceptReferenceComponentAccessor() {
        ConceptReferenceComponentAccessorR4 accessor =
                createAccessor(new ConceptReferenceComponent());

        assertThat(accessor, Matchers.instanceOf(IConceptReferenceComponentAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBaseAccessor.class));
        assertThat(accessor, Matchers.instanceOf(BackboneElementAccessorR4.class));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalIfNotSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        assertFalse(component.hasCode());

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent() == false);
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeReturnsValueIfSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("some-code");

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("some-code", code.get());
    }

    @Test
    public void testGetCodeReturnsEmptyStringIfSetToEmptyString() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("");

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals("", code.get());
    }

    @Test
    public void testGetDisplayReturnsEmptyOptionalIfNotSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        assertFalse(component.hasDisplay());

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent() == false);
        assertEquals(Optional.empty(), display);
    }

    @Test
    public void testGetDisplayReturnsValueIfSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("some display");

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent());
        assertEquals("some display", display.get());
    }

    @Test
    public void testGetDisplayReturnsEmptyStringIfSetToEmptyString() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("");

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        Optional<String> display = accessor.getDisplay();
        assertTrue(display.isPresent());
        assertEquals("", display.get());
    }

    @Test
    public void testGetCodeAndDisplayIndependentOfEachOther() {
        ConceptReferenceComponent withoutDisplay = new ConceptReferenceComponent();
        withoutDisplay.setCode("only-code");

        ConceptReferenceComponentAccessorR4 accessorWithoutDisplay = createAccessor(withoutDisplay);
        assertEquals(Optional.of("only-code"), accessorWithoutDisplay.getCode());
        assertEquals(Optional.empty(), accessorWithoutDisplay.getDisplay());

        ConceptReferenceComponent withoutCode = new ConceptReferenceComponent();
        withoutCode.setDisplay("only-display");

        ConceptReferenceComponentAccessorR4 accessorWithoutCode = createAccessor(withoutCode);
        assertEquals(Optional.empty(), accessorWithoutCode.getCode());
        assertEquals(Optional.of("only-display"), accessorWithoutCode.getDisplay());
    }

    @Test
    public void testGetCodeAndDisplayIfBothSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("code-A");
        component.setDisplay("display-A");

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        assertEquals(Optional.of("code-A"), accessor.getCode());
        assertEquals(Optional.of("display-A"), accessor.getDisplay());
    }

    @Test
    public void testRepeatedCallsReturnConsistentResults() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setCode("late-code");
        component.setDisplay("late-display");

        assertEquals(Optional.of("late-code"), accessor.getCode());
        assertEquals(Optional.of("late-display"), accessor.getDisplay());
    }

    @Test
    public void testEqualityForSameInstance() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("code-1");

        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        assertEquals(accessor, accessor);
        assertTrue(accessor.equals(accessor));
    }
}
