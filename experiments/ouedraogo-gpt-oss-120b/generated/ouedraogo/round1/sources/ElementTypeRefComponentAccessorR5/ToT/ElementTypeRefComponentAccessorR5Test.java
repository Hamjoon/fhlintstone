package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ElementTypeRefComponentAccessorR5}.
 *
 * <p>Only the public API that is visible in the supplied source files is used.
 * No external mocking framework is employed – a tiny concrete {@link IAccessorCache}
 * implementation is provided inside the test class.</p>
 */
public class ElementTypeRefComponentAccessorR5Test {

    /** -----------------------------------------------------------------
     *  Minimal stub implementation of {@link ICanonicalTypeAccessor}.
     *  It simply wraps a {@link CanonicalType} and returns its string value.
     *  ----------------------------------------------------------------- */
    private static final class StubCanonicalAccessor implements ICanonicalTypeAccessor {

        private final CanonicalType canonical;

        StubCanonicalAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }

        /* The parent interface {@code IUriTypeAccessor} does not declare any
         * additional abstract methods in the material that has been provided.
         * If the real library adds methods later, they can be safely ignored
         * for the purpose of this test because the test never invokes them. */
    }

    /** -----------------------------------------------------------------
     *  Very small {@link IAccessorCache} implementation used by the tests.
     *  It knows how to create a {@link StubCanonicalAccessor} for a
     *  {@link CanonicalType} instance and returns {@code null} for any other
     *  request – the production code never asks the cache for anything else.
     *  ----------------------------------------------------------------- */
    private static final class SimpleCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class && modelObject instanceof CanonicalType) {
                return (T) new StubCanonicalAccessor((CanonicalType) modelObject);
            }
            // For any other combination we return null – the production code
            // never reaches this path in our tests.
            return null;
        }
    }

    /** -----------------------------------------------------------------
     *  Helper that creates a fully‑initialised accessor under test.
     *  ----------------------------------------------------------------- */
    private ElementTypeRefComponentAccessorR5 createAccessor(TypeRefComponent component) {
        return new ElementTypeRefComponentAccessorR5(new SimpleCache(), component);
    }

    /** -----------------------------------------------------------------
     *  1️⃣  {@code getCode()} – when the wrapped component *has* a code.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetCode_present() {
        // arrange
        TypeRefComponent component = new TypeRefComponent();
        component.setCode("Reference");                 // the code we expect
        ElementTypeRefComponentAccessorR5 accessor = createAccessor(component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Code should be present", result.isPresent());
        assertEquals("Reference", result.get());
    }

    /** -----------------------------------------------------------------
     *  2️⃣  {@code getCode()} – when the wrapped component *does not* have a code.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetCode_absent() {
        // arrange – a fresh component has no code by default
        TypeRefComponent component = new TypeRefComponent();
        ElementTypeRefComponentAccessorR5 accessor = createAccessor(component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Code should be absent", result.isPresent());
    }

    /** -----------------------------------------------------------------
     *  3️⃣  {@code getProfile()} – non‑empty profile list.
     *
     *  The {@code TypeRefComponent} contains two {@link CanonicalType}
     *  entries. The cache turns each of them into a {@link StubCanonicalAccessor}
     *  which is then returned inside an {@link ImmutableList}.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetProfile_present() {
        // arrange
        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(new CanonicalType("http://example.org/StructureDefinition/Foo"));
        component.addProfile(new CanonicalType("http://example.org/StructureDefinition/Bar"));
        ElementTypeRefComponentAccessorR5 accessor = createAccessor(component);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert
        assertEquals("Two profile accessors expected", 2, profiles.size());

        // verify that the accessors expose the correct string values
        assertEquals("http://example.org/StructureDefinition/Foo",
                     profiles.get(0).getValue().orElse(null));
        assertEquals("http://example.org/StructureDefinition/Bar",
                     profiles.get(1).getValue().orElse(null));
    }

    /** -----------------------------------------------------------------
     *  4️⃣  {@code getProfile()} – empty profile list.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetProfile_absent() {
        // arrange – a component without any profile entries
        TypeRefComponent component = new TypeRefComponent();
        ElementTypeRefComponentAccessorR5 accessor = createAccessor(component);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert
        assertTrue("Profile list must be empty", profiles.isEmpty());
    }
}
