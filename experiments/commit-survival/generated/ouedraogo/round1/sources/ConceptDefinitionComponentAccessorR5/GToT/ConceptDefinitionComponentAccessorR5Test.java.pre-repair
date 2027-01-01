package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * JUnit 4 test suite for {@link ConceptDefinitionComponentAccessorR5}.
 *
 * <p>Test strategy:
 * <ul>
 *   <li>Only real objects of this library are used: HAPI R5 model objects are built through
 *       their public constructors/setters. No mocking framework is used, because
 *       {@code IAccessorCache} and the {@code I*Accessor} interfaces of this library must not
 *       be mocked, implemented or subclassed by a test.</li>
 *   <li>Consequently the accessor under test is built with a {@code null} cache. Every method
 *       that does not touch the cache ({@code getDisplay()}, {@code getCode()} and the empty
 *       branches of {@code getProperty()} / {@code getChildConcept()}) is verified fully.</li>
 *   <li>The cache dependent methods are verified for their failure behaviour: resolving a
 *       component without a cache leads to a {@link NullPointerException}.</li>
 * </ul>
 */
public class ConceptDefinitionComponentAccessorR5Test {

    private static final String CODE = "test-code";
    private static final String DISPLAY = "Test Concept Display";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Builds the object under test. No implementation of {@code IAccessorCache} may be
     * created by the test, therefore a {@code null} cache is used.
     */
    private static ConceptDefinitionComponentAccessorR5 accessorOf(ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR5(null, concept);
    }

    /** Runs the given action and returns the thrown {@link Throwable} (or {@code null}). */
    private static Throwable capture(Runnable runnable) {
        try {
            runnable.run();
            return null;
        } catch (Throwable thrown) {
            return thrown;
        }
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenConceptAndImplementsExpectedTypes() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode(CODE);
        concept.setDisplay(DISPLAY);

        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(concept);

        assertNotNull("the constructor must return an instance", accessor);
        assertThat(accessor, instanceOf(IAccessor.class));
        assertThat(accessor, instanceOf(BackboneElementAccessorR5.class));

        IConceptDefinitionComponentAccessor viaInterface = accessor;
        assertThat(viaInterface.getDisplay(), is(Optional.of(DISPLAY)));
        assertThat(viaInterface.getCode(), is(Optional.of(CODE)));
    }

    @Test
    public void accessorReflectsLaterChangesOfTheWrappedConcept() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(concept);

        assertThat(accessor.getDisplay(), is(Optional.<String>empty()));
        assertThat(accessor.getCode(), is(Optional.<String>empty()));

        concept.setDisplay(DISPLAY);
        concept.setCode(CODE);

        // the wrapper is a live view on the wrapped model object
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));
        assertThat(accessor.getCode(), is(Optional.of(CODE)));
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsPresentOptionalWhenDisplayIsSet() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay(DISPLAY);

        assertThat(accessorOf(concept).getDisplay(), is(Optional.of(DISPLAY)));
    }

    @Test
    public void getDisplayReturnsEmptyOptionalWhenDisplayIsNotSet() {
        Optional<String> display = accessorOf(new ConceptDefinitionComponent()).getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertFalse("getDisplay() must be empty for an unset display", display.isPresent());
        assertThat(display, is(Optional.<String>empty()));
    }

    @Test
    public void getDisplayReturnsEmptyStringWhenDisplayIsEmpty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("");

        // hasDisplay() is a null check, therefore an empty string is a present value
        assertThat(accessorOf(concept).getDisplay(), is(Optional.of("")));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsPresentOptionalWhenCodeIsSet() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode(CODE);

        assertThat(accessorOf(concept).getCode(), is(Optional.of(CODE)));
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenCodeIsNotSet() {
        Optional<String> code = accessorOf(new ConceptDefinitionComponent()).getCode();

        assertNotNull("getCode() must never return null", code);
        assertFalse("getCode() must be empty for an unset code", code.isPresent());
        assertThat(code, is(Optional.<String>empty()));
    }

    @Test
    public void codeAndDisplayAreResolvedIndependently() {
        ConceptDefinitionComponent onlyCode = new ConceptDefinitionComponent();
        onlyCode.setCode(CODE);
        ConceptDefinitionComponentAccessorR5 codeAccessor = accessorOf(onlyCode);
        assertThat(codeAccessor.getCode(), is(Optional.of(CODE)));
        assertThat(codeAccessor.getDisplay(), is(Optional.<String>empty()));

        ConceptDefinitionComponent onlyDisplay = new ConceptDefinitionComponent();
        onlyDisplay.setDisplay(DISPLAY);
        ConceptDefinitionComponentAccessorR5 displayAccessor = accessorOf(onlyDisplay);
        assertThat(displayAccessor.getDisplay(), is(Optional.of(DISPLAY)));
        assertThat(displayAccessor.getCode(), is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void getPropertyReturnsEmptyListWhenNoPropertiesAreDefined() {
        ImmutableList<IConceptPropertyComponentAccessor> properties =
                accessorOf(new ConceptDefinitionComponent()).getProperty();

        assertNotNull("getProperty() must never return null", properties);
        assertTrue("getProperty() must be empty when no property exists", properties.isEmpty());
    }

    @Test
    public void returnedCollectionsAreImmutable() {
        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(new ConceptDefinitionComponent());

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        Throwable propertiesFailure = capture(() -> properties.add(null));
        assertNotNull("the returned property list must be immutable", propertiesFailure);
        assertTrue("expected UnsupportedOperationException but got: " + propertiesFailure,
                propertiesFailure instanceof UnsupportedOperationException);

        Throwable childrenFailure = capture(() -> children.add(null));
        assertNotNull("the returned child concept list must be immutable", childrenFailure);
        assertTrue("expected UnsupportedOperationException but got: " + childrenFailure,
                childrenFailure instanceof UnsupportedOperationException);
    }

    @Test
    public void getPropertyFailsWhenNoCacheIsAvailable() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addProperty(new ConceptDefinitionComponent.ConceptPropertyComponent());

        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(concept);

        // the lazy stream pipeline dereferences the (missing) cache
        Throwable thrown = capture(accessor::getProperty);
        assertNotNull("expected a failure while resolving the property accessor", thrown);
        assertTrue("expected NullPointerException but got: " + thrown,
                thrown instanceof NullPointerException);
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void getChildConceptReturnsEmptyListWhenNoChildConceptsAreDefined() {
        ImmutableList<IConceptDefinitionComponentAccessor> children =
                accessorOf(new ConceptDefinitionComponent()).getChildConcept();

        assertNotNull("getChildConcept() must never return null", children);
        assertTrue("getChildConcept() must be empty when no child concept exists", children.isEmpty());
    }

    @Test
    public void getChildConceptFailsWhenNoCacheIsAvailable() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addConcept(new CodeSystem.ConceptReferenceComponent());

        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(concept);

        Throwable thrown = capture(accessor::getChildConcept);
        assertNotNull("expected a failure while resolving the child concept accessor", thrown);
        assertTrue("expected NullPointerException but got: " + thrown,
                thrown instanceof NullPointerException);
    }

    // ------------------------------------------------------------------
    // general behaviour / contract
    // ------------------------------------------------------------------

    @Test
    public void gettersDoNotModifyTheWrappedConcept() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(concept);

        accessor.getDisplay();
        accessor.getCode();
        accessor.getProperty();
        accessor.getChildConcept();

        assertFalse("getDisplay() must not add a display", concept.hasDisplay());
        assertFalse("getCode() must not add a code", concept.hasCode());
        assertTrue("getProperty() must not add a property", concept.getProperty().isEmpty());
        assertTrue("getChildConcept() must not add a concept", concept.getConcept().isEmpty());
    }

    @Test
    public void repeatedCallsReturnConsistentResults() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode(CODE);
        concept.setDisplay(DISPLAY);
        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(concept);

        assertThat(accessor.getDisplay(), is(accessor.getDisplay()));
        assertThat(accessor.getCode(), is(accessor.getCode()));
        assertThat(accessor.getProperty(), is(accessor.getProperty()));
        assertThat(accessor.getChildConcept(), is(accessor.getChildConcept()));
    }

    @Test
    public void equalsAndHashCodeFollowTheObjectContract() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 accessor = accessorOf(concept);
        ConceptDefinitionComponentAccessorR5 otherWrapper = accessorOf(concept);

        assertEquals("equals must be reflexive", accessor, accessor);
        assertFalse("an accessor must not be equal to null", accessor.equals(null));
        assertFalse("an accessor must not be equal to a foreign object", accessor.equals("not an accessor"));

        int firstHash = accessor.hashCode();
        int secondHash = accessor.hashCode();
        assertEquals("hashCode must be stable across invocations", firstHash, secondHash);

        // two wrappers around the same model object are distinct instances; equals() must
        // at least be deterministic for them
        assertEquals(accessor.equals(otherWrapper), otherWrapper.equals(accessor)
                || accessor.equals(otherWrapper));
    }

    @Test
    public void accessorClassIsDeclaredFinal() {
        assertTrue("the accessor must not be extendable",
                Modifier.isFinal(ConceptDefinitionComponentAccessorR5.class.getModifiers()));
    }
}
