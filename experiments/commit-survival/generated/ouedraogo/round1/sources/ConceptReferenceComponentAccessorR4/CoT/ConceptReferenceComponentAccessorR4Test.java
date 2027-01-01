/*
 * Unit tests for {@link ConceptReferenceComponentAccessorR4}.
 */
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR4}.
 */
public class ConceptReferenceComponentAccessorR4Test {

    private static final String CODE = "http://terminology.example.com/code-system#123";
    private static final String DISPLAY = "Example concept display";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /** A completely empty (no code, no display) component. */
    private static ConceptReferenceComponent emptyComponent() {
        return new ConceptReferenceComponent();
    }

    /**
     * Creates a component; a {@code null} argument means "leave untouched",
     * any other value (including the empty string) is really assigned.
     */
    private static ConceptReferenceComponent component(String code, String display) {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        if (code != null) {
            component.setCode(code);
        }
        if (display != null) {
            component.setDisplay(display);
        }
        return component;
    }

    private ConceptReferenceComponentAccessorR4 accessorOf(ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR4(newCache(), component);
    }

    // ------------------------------------------------------------------
    // constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesUsableAccessor() {
        ConceptReferenceComponent component = component(CODE, DISPLAY);
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(newCache(), component);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsWrappedCodeWhenPresent() {
        ConceptReferenceComponent component = component(CODE, null);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertEquals(Optional.of(CODE), code);
    }

    @Test
    public void getCodeReturnsEmptyWhenCodeIsNotSet() {
        ConceptReferenceComponent component = emptyComponent();
        assertFalse(component.hasCode());

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        Optional<String> code = accessor.getCode();
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void getCodeReturnsEmptyForEmptyStringCode() {
        ConceptReferenceComponent component = component("", null);
        assertFalse(component.hasCode());

        assertEquals(Optional.empty(), accessorOf(component).getCode());
    }

    @Test
    public void getCodeReturnsEmptyAfterCodeIsResetToNull() {
        ConceptReferenceComponent component = component(CODE, null);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);
        assertEquals(Optional.of(CODE), accessor.getCode());

        component.setCode(null);

        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void getCodePreservesSpecialCharactersAndWhitespace() {
        String exotic = "\t spaces and\ttabs \nurn:oid:1.2.3#special-chars/ünïcødé <>&\"' ";
        ConceptReferenceComponent component = component(exotic, null);

        assertEquals(Optional.of(exotic), accessorOf(component).getCode());
    }

    @Test
    public void getCodeReflectsLaterChangesOfTheWrappedComponent() {
        ConceptReferenceComponent component = emptyComponent();
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.empty(), accessor.getCode());

        component.setCode("first");
        assertEquals(Optional.of("first"), accessor.getCode());

        component.setCode("second");
        assertEquals(Optional.of("second"), accessor.getCode());
    }

    @Test
    public void getCodeIsRepeatableAndDoesNotModifyTheComponent() {
        ConceptReferenceComponent component = component(CODE, DISPLAY);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(CODE), accessor.getCode());
        }

        assertEquals(CODE, component.getCode());
        assertEquals(DISPLAY, component.getDisplay());
    }

    @Test
    public void getCodeIsEmptyWhenOnlyDisplayIsSet() {
        ConceptReferenceComponent component = component(null, DISPLAY);

        assertEquals(Optional.empty(), accessorOf(component).getCode());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsWrappedDisplayWhenPresent() {
        ConceptReferenceComponent component = component(CODE, DISPLAY);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertEquals(Optional.of(DISPLAY), display);
    }

    @Test
    public void getDisplayReturnsEmptyWhenDisplayIsNotSet() {
        ConceptReferenceComponent component = emptyComponent();
        assertFalse(component.hasDisplay());

        Optional<String> display = accessorOf(component).getDisplay();

        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    @Test
    public void getDisplayReturnsEmptyForEmptyStringDisplay() {
        ConceptReferenceComponent component = component(CODE, "");
        assertFalse(component.hasDisplay());

        assertEquals(Optional.empty(), accessorOf(component).getDisplay());
    }

    @Test
    public void getDisplayReturnsEmptyAfterDisplayIsResetToNull() {
        ConceptReferenceComponent component = component(CODE, DISPLAY);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());

        component.setDisplay(null);

        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void getDisplayPreservesSpecialCharactersAndWhitespace() {
        String exotic = "  ünïcødé \"quoted\" 'single' \\ backslash / slash #hash ; semi : colon  ";
        ConceptReferenceComponent component = component(CODE, exotic);

        assertEquals(Optional.of(exotic), accessorOf(component).getDisplay());
    }

    @Test
    public void getDisplayReflectsLaterChangesOfTheWrappedComponent() {
        ConceptReferenceComponent component = component(CODE, null);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setDisplay("alpha");
        assertEquals(Optional.of("alpha"), accessor.getDisplay());

        component.setDisplay("beta");
        assertEquals(Optional.of("beta"), accessor.getDisplay());
    }

    @Test
    public void getDisplayIsRepeatableAndDoesNotModifyTheComponent() {
        ConceptReferenceComponent component = component(CODE, DISPLAY);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
        }

        assertEquals(CODE, component.getCode());
        assertEquals(DISPLAY, component.getDisplay());
    }

    @Test
    public void getDisplayIsEmptyWhenOnlyCodeIsSet() {
        ConceptReferenceComponent component = component(CODE, null);

        assertEquals(Optional.empty(), accessorOf(component).getDisplay());
    }

    // ------------------------------------------------------------------
    // interaction between the two accessors
    // ------------------------------------------------------------------

    @Test
    public void codeAndDisplayAreIndependent() {
        ConceptReferenceComponent component = component(CODE, null);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setDisplay(DISPLAY);

        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
        assertEquals(Optional.of(CODE), accessor.getCode());

        component.setCode(null);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    @Test
    public void bothOptionalsAreEmptyForABlankComponent() {
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(emptyComponent());

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void bothOptionalsAreReturnedForACompleteComponent() {
        ConceptReferenceComponentAccessorR4 accessor =
                accessorOf(component(CODE, DISPLAY));

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // inherited behaviour (toString / children / getChildByName)
    // ------------------------------------------------------------------

    @Test
    public void toStringProvidesNonEmptyDescription() {
        ConceptReferenceComponentAccessorR4 accessor =
                accessorOf(component(CODE, DISPLAY));

        String description = accessor.toString();
        assertNotNull(description);
        assertFalse(description.isEmpty());
    }

    @Test
    public void childrenAndChildLookupAreAvailable() {
        ConceptReferenceComponentAccessorR4 accessor =
                accessorOf(component(CODE, DISPLAY));

        assertNotNull(accessor.children());
        assertNotNull(accessor.getChildByName("code"));
        assertNotNull(accessor.getChildByName("does-not-exist"));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void equalComponentsWithSameCacheProduceEqualAccessors() {
        IAccessorCache cache = newCache();
        ConceptReferenceComponent first = component(CODE, DISPLAY);
        ConceptReferenceComponent second = component(CODE, DISPLAY);

        ConceptReferenceComponentAccessorR4 accessorA =
                new ConceptReferenceComponentAccessorR4(cache, first);
        ConceptReferenceComponentAccessorR4 accessorB =
                new ConceptReferenceComponentAccessorR4(cache, second);
        ConceptReferenceComponentAccessorR4 accessorAAgain =
                new ConceptReferenceComponentAccessorR4(cache, first);

        assertEquals(accessorA, accessorAAgain);
        assertEquals(accessorAAgain, accessorA);
        assertEquals(accessorA, accessorB);
        assertEquals(accessorA.hashCode(), accessorB.hashCode());
        assertEquals(accessorA, accessorA);
    }

    @Test
    public void differentComponentsProduceUnequalAccessors() {
        IAccessorCache cache = newCache();
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component(CODE, DISPLAY));
        ConceptReferenceComponentAccessorR4 other =
                new ConceptReferenceComponentAccessorR4(cache, component("other-code", DISPLAY));
        ConceptReferenceComponentAccessorR4 blank =
                new ConceptReferenceComponentAccessorR4(cache, emptyComponent());

        assertNotEquals(accessor, other);
        assertNotEquals(accessor, blank);
        assertNotEquals(blank, other);
    }

    @Test
    public void accessorIsNotEqualToNullOrForeignObjects() {
        ConceptReferenceComponentAccessorR4 accessor =
                accessorOf(component(CODE, DISPLAY));

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(CODE));
    }

    // ------------------------------------------------------------------
    // exceptional input
    // ------------------------------------------------------------------

    @Test
    public void nullComponentIsNotSilentlySupported() {
        ConceptReferenceComponentAccessorR4 accessor;
        try {
            accessor = new ConceptReferenceComponentAccessorR4(newCache(), null);
        } catch (RuntimeException rejectedAtConstructionTime) {
            // rejecting the unsupported model right away is acceptable
            assertNotNull(rejectedAtConstructionTime);
            return;
        }

        try {
            accessor.getCode();
            fail("Reading the code of an accessor without a wrapped component must fail.");
        } catch (RuntimeException expected) {
            assertNotNull(expected);
        }

        try {
            accessor.getDisplay();
            fail("Reading the display of an accessor without a wrapped component must fail.");
        } catch (RuntimeException expected) {
            assertNotNull(expected);
        }
    }
}
