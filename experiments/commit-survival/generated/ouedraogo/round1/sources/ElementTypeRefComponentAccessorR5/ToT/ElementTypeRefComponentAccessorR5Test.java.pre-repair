package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ElementTypeRefComponentAccessorR5}.
 *
 * <p>Fixtures are built from real FHIR R5 model objects only. The library’s
 * {@code IAccessorCache} is an interface that must not be mocked or
 * re-implemented, therefore {@code null} is handed to the constructor; none of
 * the code paths exercised below dereference the cache:
 *
 * <ul>
 *   <li>{@code getCode()} only reads the wrapped {@link ElementDefinition.TypeRefComponent};</li>
 *   <li>{@code getProfile()} short-circuits to {@link ImmutableList#of()} while the wrapped
 *       element declares no profile.</li>
 * </ul>
 */
public class ElementTypeRefComponentAccessorR5Test {

    private static final String PATIENT = "Patient";
    private static final String OBSERVATION = "Observation";

    private ElementDefinition.TypeRefComponent typeRefComponent;
    private ElementTypeRefComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.typeRefComponent = new ElementDefinition.TypeRefComponent();
        this.accessor = new ElementTypeRefComponentAccessorR5(null, this.typeRefComponent);
    }

    // ------------------------------------------------------------------
    // Construction / type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorProducesUsableAccessorWithExpectedHierarchy() {
        assertNotNull(this.accessor);

        assertTrue(this.accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);
        assertTrue(this.accessor instanceof ElementAccessorR5);
        assertTrue(this.accessor instanceof Accessor);
    }

    @Test
    public void testAccessorIsUsableThroughItsOwnInterface() {
        IElementTypeRefComponentAccessor asInterface = this.accessor;
        this.typeRefComponent.setCode(PATIENT);

        assertEquals(Optional.of(PATIENT), asInterface.getCode());
        assertTrue("no profile declared -> empty list", asInterface.getProfile().isEmpty());
    }

    @Test
    public void testAccessorsWrapIndependentComponents() {
        ElementDefinition.TypeRefComponent otherComponent = new ElementDefinition.TypeRefComponent();
        ElementTypeRefComponentAccessorR5 otherAccessor =
                new ElementTypeRefComponentAccessorR5(null, otherComponent);

        otherComponent.setCode(OBSERVATION);

        assertEquals(Optional.of(OBSERVATION), otherAccessor.getCode());
        assertFalse("the untouched component stays untouched", this.accessor.getCode().isPresent());
        assertTrue(otherAccessor.getProfile().isEmpty());
        assertTrue(this.accessor.getProfile().isEmpty());
    }

    @Test
    public void testTwoAccessorsWrappingTheSameComponentAgree() {
        ElementTypeRefComponentAccessorR5 sibling =
                new ElementTypeRefComponentAccessorR5(null, this.typeRefComponent);

        this.typeRefComponent.setCode(PATIENT);

        assertEquals(this.accessor.getCode(), sibling.getCode());
        assertEquals(this.accessor.getProfile(), sibling.getProfile());
    }

    // ------------------------------------------------------------------
    // getCode() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueWhenCodeIsPresent() {
        this.typeRefComponent.setCode(PATIENT);

        Optional<String> code = this.accessor.getCode();

        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(PATIENT, code.get());
    }

    @Test
    public void testGetCodeAlwaysReflectsCurrentStateOfWrappedComponent() {
        assertFalse("precondition: nothing set yet", this.accessor.getCode().isPresent());

        this.typeRefComponent.setCode(PATIENT);
        assertEquals(Optional.of(PATIENT), this.accessor.getCode());

        this.typeRefComponent.setCode(OBSERVATION);
        assertEquals("the wrapper is a live view of the wrapped element",
                Optional.of(OBSERVATION), this.accessor.getCode());
    }

    // ------------------------------------------------------------------
    // getCode() - edge / boundary cases
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsEmptyOptionalWhenCodeIsAbsent() {
        assertFalse("precondition: the wrapped element carries no code",
                this.typeRefComponent.hasCode());

        Optional<String> code = this.accessor.getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
        assertTrue(code.isEmpty());
    }

    @Test
    public void testGetCodeIsRepeatableAndSideEffectFree() {
        this.typeRefComponent.setCode(PATIENT);

        Optional<String> first = this.accessor.getCode();
        Optional<String> second = this.accessor.getCode();

        assertEquals(first, second);
        assertEquals(Optional.of(PATIENT), first);

        // the accessor must not consume or alter the wrapped element
        assertTrue(this.typeRefComponent.hasCode());
        assertEquals(PATIENT, this.typeRefComponent.getCode());
    }

    @Test
    public void testGetCodeDoesNotAlterAComponentWithoutCode() {
        this.accessor.getCode();
        this.accessor.getCode();

        assertFalse(this.typeRefComponent.hasCode());
        assertTrue(this.accessor.getCode().isEmpty());
    }

    // ------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------

    @Test
    public void testGetProfileReturnsEmptyListWhenNoProfilesAreDeclared() {
        assertFalse("precondition: the wrapped element declares no profile",
                this.typeRefComponent.hasProfile());

        ImmutableList<ICanonicalTypeAccessor> profiles = this.accessor.getProfile();

        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
        assertEquals(0, profiles.size());
    }

    @Test
    public void testGetProfileAlwaysReturnsAnImmutableList() {
        ImmutableList<ICanonicalTypeAccessor> profiles = this.accessor.getProfile();

        assertNotNull(profiles);
        assertThat(profiles, instanceOf(ImmutableList.class));
    }

    @Test
    public void testGetProfileIsRepeatableAndConsistent() {
        ImmutableList<ICanonicalTypeAccessor> first = this.accessor.getProfile();
        ImmutableList<ICanonicalTypeAccessor> second = this.accessor.getProfile();

        assertEquals(first, second);
        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());
    }

    @Test
    public void testGetProfileDoesNotAlterWrappedComponent() {
        this.accessor.getProfile();
        this.accessor.getProfile();

        assertFalse(this.typeRefComponent.hasProfile());
        assertTrue(this.accessor.getProfile().isEmpty());
    }

    // ------------------------------------------------------------------
    // Equality contract contributed by @EqualsAndHashCode(callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeFollowTheBasicContract() {
        ElementTypeRefComponentAccessorR5 same = this.accessor;

        assertEquals(same, same);
        assertEquals(same.hashCode(), same.hashCode());
        assertNotEquals(new Object(), same);
        assertNotEquals(null, same);
    }
}
