package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptReferenceComponentAccessorR4BTest {

    /**
     * A very small stub implementation of {@link IAccessorCache}.  The accessor under test does not
     * interact with the cache, so returning {@code null} is sufficient for the purpose of the tests.
     */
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

    private final IAccessorCache cache = new DummyCache();

    /* -------------------------------------------------------------------------
     *  Tests for getCode()
     * ---------------------------------------------------------------------- */

    @Test
    public void getCode_returnsOptionalWithValue_whenComponentHasCode() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("ABC-123");
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertThat("Optional should be present", result.isPresent(), is(true));
        assertThat(result.get(), is("ABC-123"));
    }

    @Test
    public void getCode_returnsEmptyOptional_whenComponentHasNoCode() {
        // arrange – leave the code unset (hasCode() will be false)
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertThat("Optional should be empty", result.isPresent(), is(false));
    }

    @Test
    public void getCode_returnsEmptyOptional_whenCodeIsEmptyString() {
        // arrange – an empty string is considered “not set” by the FHIR model
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("");
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertThat("Empty string should be treated as absent", result.isPresent(), is(false));
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenComponentIsNull() {
        // act – the class does not guard against a null component, so a NPE is expected
        new ConceptReferenceComponentAccessorR4B(cache, null);
    }

    /* -------------------------------------------------------------------------
     *  Tests for getDisplay()
     * ---------------------------------------------------------------------- */

    @Test
    public void getDisplay_returnsOptionalWithValue_whenComponentHasDisplay() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Some display text");
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertThat("Optional should be present", result.isPresent(), is(true));
        assertThat(result.get(), is("Some display text"));
    }

    @Test
    public void getDisplay_returnsEmptyOptional_whenComponentHasNoDisplay() {
        // arrange – leave display unset
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertThat("Optional should be empty", result.isPresent(), is(false));
    }

    @Test
    public void getDisplay_returnsEmptyOptional_whenDisplayIsEmptyString() {
        // arrange – an empty string is treated as “not set” by the FHIR model
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("");
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertThat("Empty string should be treated as absent", result.isPresent(), is(false));
    }

    /* -------------------------------------------------------------------------
     *  Equality & hash‑code contract (generated by Lombok)
     * ---------------------------------------------------------------------- */

    @Test
    public void equalsAndHashCode_behaveAsExpected() {
        // arrange – two wrappers around *different* component instances but with the same
        //           underlying values must be equal because Lombok includes the wrapped
        //           component in the generated methods.
        ConceptReferenceComponent c1 = new ConceptReferenceComponent();
        c1.setCode("CODE");
        c1.setDisplay("DISPLAY");

        ConceptReferenceComponent c2 = new ConceptReferenceComponent();
        c2.setCode("CODE");
        c2.setDisplay("DISPLAY");

        ConceptReferenceComponentAccessorR4B a1 =
                new ConceptReferenceComponentAccessorR4B(cache, c1);
        ConceptReferenceComponentAccessorR4B a2 =
                new ConceptReferenceComponentAccessorR4B(cache, c2);

        // act / assert
        assertThat(a1, is(equalTo(a2)));
        assertThat(a1.hashCode(), is(equalTo(a2.hashCode())));
    }

    @Test
    public void equals_isFalse_whenComparedWithDifferentType() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        assertThat(accessor.equals("some string"), is(false));
    }

    /* -------------------------------------------------------------------------
     *  toString delegation (inherited from BaseAccessorR4B)
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_includesWrappedComponentClassName() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("XYZ");
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        String txt = accessor.toString();

        assertThat(txt, containsString(ConceptReferenceComponent.class.getSimpleName()));
        assertThat(txt, containsString("XYZ"));
    }
}
