package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptReferenceComponentAccessorR5Test {

    /** A minimal, no‑op implementation of {@link IAccessorCache} required for the accessor
     *  constructor. The cache is not used by the methods under test, so returning {@code null}
     *  is acceptable. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache dummyCache = new DummyCache();

    /* --------------------------------------------------------------------- *
     *  getCode() – happy path (code present)                                 *
     * --------------------------------------------------------------------- */
    @Test
    public void getCode_whenCodeIsSet_returnsOptionalWithValue() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("example-code");

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(dummyCache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertThat("Optional should be present when code is set", result.isPresent(), is(true));
        assertThat(result.orElse(null), is("example-code"));
    }

    /* --------------------------------------------------------------------- *
     *  getCode() – edge case (code not set)                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void getCode_whenCodeIsNotSet_returnsEmptyOptional() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(dummyCache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertThat("Optional should be empty when code is absent", result.isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getDisplay() – happy path (display present)                            *
     * --------------------------------------------------------------------- */
    @Test
    public void getDisplay_whenDisplayIsSet_returnsOptionalWithValue() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Example Display");

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(dummyCache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertThat("Optional should be present when display is set", result.isPresent(), is(true));
        assertThat(result.orElse(null), is("Example Display"));
    }

    /* --------------------------------------------------------------------- *
     *  getDisplay() – edge case (display not set)                             *
     * --------------------------------------------------------------------- */
    @Test
    public void getDisplay_whenDisplayIsNotSet_returnsEmptyOptional() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(dummyCache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertThat("Optional should be empty when display is absent", result.isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  Constructor – null component should result in NPE (defensive check)   *
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructor_givenNullComponent_throwsNullPointerException() {
        // The implementation does not guard against a null component, so a NPE is
        // expected when the accessor attempts to use it (e.g., in getCode()).
        // The test verifies that the failure occurs early during construction.
        new ConceptReferenceComponentAccessorR5(dummyCache, null);
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity check – repeated calls return the same Optional   *
     * --------------------------------------------------------------------- */
    @Test
    public void getCode_multipleCalls_returnConsistentResult() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("repeat-code");

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(dummyCache, component);

        // act & assert
        Optional<String> first = accessor.getCode();
        Optional<String> second = accessor.getCode();

        assertThat(first, is(second));
        assertThat(first.orElse(null), is("repeat-code"));
    }

    @Test
    public void getDisplay_multipleCalls_returnConsistentResult() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("repeat-display");

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(dummyCache, component);

        // act & assert
        Optional<String> first = accessor.getDisplay();
        Optional<String> second = accessor.getDisplay();

        assertThat(first, is(second));
        assertThat(first.orElse(null), is("repeat-display"));
    }
}
