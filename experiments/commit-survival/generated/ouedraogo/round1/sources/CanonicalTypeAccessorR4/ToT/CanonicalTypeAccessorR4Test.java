package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.TypeAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import java.util.Optional;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

/**
 * Tests for {@link CanonicalTypeAccessorR4}.
 *
 * <p>The class under test is a thin wrapper: it stores an R4 {@link CanonicalType} and exposes
 * its value through {@link CanonicalTypeAccessorR4#getValue()} as an {@link Optional}.</p>
 *
 * <p>Note on the cache: the panel agreed that no concrete {@code IAccessorCache} implementation is
 * available from the public signatures, and mocking library interfaces is forbidden. The
 * constructor only forwards the cache to {@code super(...)}, which stores it, therefore {@code null}
 * is passed. This assumption is pinned down by
 * {@link #constructorAcceptsNullCacheAndStillExposesTheValue()}.</p>
 */
public class CanonicalTypeAccessorR4Test {

    /** A typical FHIR canonical URL. */
    private static final String CANONICAL = "http://example.com/fhir/StructureDefinition/patient";

    /**
     * Builds the object under test. The cache is not dereferenced by the constructor chain,
     * so {@code null} is acceptable here.
     */
    private static CanonicalTypeAccessorR4 accessorFor(final CanonicalType canonicalType) {
        return new CanonicalTypeAccessorR4(null, canonicalType);
    }

    // ------------------------------------------------------------------
    // getValue(): typical use case
    // ------------------------------------------------------------------

    /**
     * Typical use case: the wrapped {@link CanonicalType} carries a value, therefore
     * {@code getValue()} must return a present {@link Optional} holding exactly that value.
     */
    @Test
    public void getValueReturnsPresentOptionalWithWrappedValue() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL);
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalType);

        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null itself", value);
        assertThat(value.isPresent(), is(true));
        assertThat(value.get(), is(CANONICAL));
    }

    /**
     * A canonical reference with a fragment / version part must be returned verbatim,
     * i.e. the accessor must not split or drop the fragment.
     */
    @Test
    public void getValuePreservesCanonicalUrlWithFragment() {
        String canonical = "http://example.com/fhir/StructureDefinition/patient#2.1.0";
        CanonicalTypeAccessorR4 accessor = accessorFor(new CanonicalType(canonical));

        Optional<String> value = accessor.getValue();

        assertThat(value.isPresent(), is(true));
        assertThat(value.get(), is(canonical));
        assertThat(value.get(), containsString("#"));
    }

    /**
     * The accessor must not trim, normalise or otherwise "fix" the wrapped string.
     */
    @Test
    public void getValueDoesNotTrimOrNormaliseTheWrappedValue() {
        String canonical = "  http://example.com/fhir/ValueSet/yesno  ";
        CanonicalTypeAccessorR4 accessor = accessorFor(new CanonicalType(canonical));

        Optional<String> value = accessor.getValue();

        assertThat(value.isPresent(), is(true));
        assertThat(value.get(), is(canonical));
    }

    // ------------------------------------------------------------------
    // getValue(): the "no value" branch
    // ------------------------------------------------------------------

    /**
     * The wrapped type is empty, therefore the accessor must take the {@code else} branch and
     * return {@link Optional#empty()} instead of throwing.
     */
    @Test
    public void getValueReturnsEmptyOptionalWhenCanonicalTypeHasNoValue() {
        CanonicalType canonicalType = new CanonicalType();
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalType);

        assertThat(canonicalType.hasValue(), is(false));

        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null itself", value);
        assertThat(value.isPresent(), is(false));
        assertThat(value, is(Optional.empty()));
    }

    /**
     * Error scenario: a canonical type constructed from an explicit {@code null} behaves like an
     * unset value and must be reported as an empty {@link Optional} (no {@code NullPointerException}).
     */
    @Test
    public void getValueReturnsEmptyOptionalWhenWrappedValueIsNull() {
        CanonicalType canonicalType = new CanonicalType((String) null);
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalType);

        assertThat(canonicalType.hasValue(), is(false));
        assertThat(accessor.getValue(), is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getValue(): consistency between model and accessor
    // ------------------------------------------------------------------

    /**
     * For every input the accessor's presence flag must mirror {@link CanonicalType#hasValue()}
     * and the payload must mirror {@link CanonicalType#getValue()}. This keeps the test valid
     * regardless of how the underlying library classifies empty/blank strings.
     */
    @Test
    public void getValueAlwaysMirrorsHasValueOfTheWrappedType() {
        CanonicalType[] types = {
            new CanonicalType(),
            new CanonicalType((String) null),
            new CanonicalType(""),
            new CanonicalType("   "),
            new CanonicalType(CANONICAL),
            new CanonicalType("http://example.com/fhir/StructureDefinition/patient#2"),
            new CanonicalType("Patient?name=pete&active=true")
        };

        for (CanonicalType type : types) {
            CanonicalTypeAccessorR4 accessor = accessorFor(type);
            Optional<String> value = accessor.getValue();
            String context = "value=<" + type.getValue() + ">";

            assertNotNull(context, value);
            assertThat(context, value.isPresent(), is(type.hasValue()));

            if (type.hasValue()) {
                assertThat(context, value.get(), is(type.getValue()));
            }
        }
    }

    /**
     * The accessor is a pure view: repeated calls are stable and must not mutate the wrapped model.
     */
    @Test
    public void getValueIsRepeatableAndDoesNotMutateTheWrappedType() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL);
        CanonicalTypeAccessorR4 accessor = accessorFor(canonicalType);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();
        Optional<String> third = accessor.getValue();

        assertThat(first, is(second));
        assertThat(second, is(third));
        assertThat(third.get(), is(CANONICAL));

        // the wrapped model is untouched
        assertThat(canonicalType.hasValue(), is(true));
        assertThat(canonicalType.getValue(), is(CANONICAL));
    }

    /**
     * Each accessor wraps its own model object; values must not leak between instances.
     */
    @Test
    public void separateAccessorsWrapTheirOwnCanonicalType() {
        CanonicalType first = new CanonicalType("http://example.com/a");
        CanonicalType second = new CanonicalType("http://example.com/b");
        CanonicalType empty = new CanonicalType();

        assertThat(accessorFor(first).getValue().get(), is("http://example.com/a"));
        assertThat(accessorFor(second).getValue().get(), is("http://example.com/b"));
        assertThat(accessorFor(empty).getValue().isPresent(), is(false));

        // the same model wrapped twice yields the same value
        assertThat(accessorFor(first).getValue(), is(accessorFor(first).getValue()));
    }

    // ------------------------------------------------------------------
    // construction / contract
    // ------------------------------------------------------------------

    /**
     * The accessor must be usable through the {@link ICanonicalTypeAccessor} contract and must sit
     * in the documented inheritance chain.
     */
    @Test
    public void accessorImplementsTheFullAccessorHierarchy() {
        CanonicalTypeAccessorR4 accessor = accessorFor(new CanonicalType(CANONICAL));

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor instanceof Accessor, is(true));
        assertThat(accessor instanceof IAccessor, is(true));
        assertThat(accessor instanceof BaseAccessorR4, is(true));
        assertThat(accessor instanceof ElementAccessorR4, is(true));
        assertThat(accessor instanceof TypeAccessorR4, is(true));
        assertThat(accessor instanceof PrimitiveTypeAccessorR4, is(true));
        assertThat(accessor instanceof UriTypeAccessorR4, is(true));
        assertThat(accessor instanceof IBaseAccessor, is(true));
        assertThat(accessor instanceof IElementAccessor, is(true));
        assertThat(accessor instanceof ITypeAccessor, is(true));
        assertThat(accessor instanceof IPrimitiveTypeAccessor, is(true));
        assertThat(accessor instanceof IUriTypeAccessor, is(true));
        assertThat(accessor instanceof ICanonicalTypeAccessor, is(true));

        // and it is reachable through the interface only
        ICanonicalTypeAccessor asInterface = accessor;
        assertThat(asInterface.getValue().get(), is(CANONICAL));
    }

    /**
     * Pins down the assumption that the cache is only stored, not dereferenced, by the constructor
     * chain {@code CanonicalTypeAccessorR4 -> UriTypeAccessorR4 -> ... -> Accessor}.
     */
    @Test
    public void constructorAcceptsNullCacheAndStillExposesTheValue() {
        CanonicalType canonicalType = new CanonicalType(CANONICAL);

        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(null, canonicalType);

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, is(not((Object) null)));
        assertThat(accessor.getValue().get(), is(CANONICAL));
        assertThat(accessorFor(new CanonicalType()).getValue(), is(not(accessor.getValue())));
    }
}
