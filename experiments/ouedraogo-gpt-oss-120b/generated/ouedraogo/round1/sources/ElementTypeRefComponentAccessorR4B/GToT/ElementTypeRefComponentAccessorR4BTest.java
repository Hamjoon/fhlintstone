package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR4BTest {

    /** -----------------------------------------------------------------
     *  Helper classes used only by the tests
     *  -----------------------------------------------------------------
     */

    /** Minimal implementation of {@link ICanonicalTypeAccessor}. */
    private static class DummyCanonicalAccessor implements ICanonicalTypeAccessor {
        private final CanonicalType canonical;

        DummyCanonicalAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            // CanonicalType#getValue() may return null – wrap it safely.
            return Optional.ofNullable(canonical.getValue());
        }
    }

    /** Very small {@link IAccessorCache} implementation that only knows how to
     *  create {@link ICanonicalTypeAccessor} instances for {@link CanonicalType}
     *  objects. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not needed for the current tests.
            throw new UnsupportedOperationException("Not used in tests");
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class) {
                return (T) new DummyCanonicalAccessor((CanonicalType) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** -----------------------------------------------------------------
     *  Test cases for {@link ElementTypeRefComponentAccessorR4B#getCode()}
     *  -----------------------------------------------------------------
     */

    @Test
    public void getCode_returnsPresentValue_whenCodeIsSet() {
        // Arrange
        TypeRefComponent trc = new TypeRefComponent();
        trc.setCode("Patient");                     // code is present
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, trc);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Code should be present", result.isPresent());
        assertEquals("Patient", result.get());
    }

    @Test
    public void getCode_returnsEmpty_whenCodeIsNotSet() {
        // Arrange
        TypeRefComponent trc = new TypeRefComponent(); // no code set
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, trc);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Code should be empty", result.isPresent());
    }

    /** -----------------------------------------------------------------
     *  Test cases for {@link ElementTypeRefComponentAccessorR4B#getProfile()}
     *  -----------------------------------------------------------------
     */

    @Test
    public void getProfile_returnsEmptyList_whenNoProfileSet() {
        // Arrange
        TypeRefComponent trc = new TypeRefComponent(); // no profile entries
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, trc);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert
        assertNotNull(profiles);
        assertTrue("Profile list should be empty", profiles.isEmpty());
    }

    @Test
    public void getProfile_returnsAccessorsInCorrectOrder_andIsImmutable() {
        // Arrange
        CanonicalType p1 = new CanonicalType("http://example.org/profile1");
        CanonicalType p2 = new CanonicalType("http://example.org/profile2");

        TypeRefComponent trc = new TypeRefComponent();
        trc.addProfile(p1);
        trc.addProfile(p2);

        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, trc);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert – size & order
        assertEquals(2, profiles.size());
        assertEquals("http://example.org/profile1", profiles.get(0).getValue().orElse(null));
        assertEquals("http://example.org/profile2", profiles.get(1).getValue().orElse(null));

        // Assert – immutability
        try {
            profiles.add(new DummyCanonicalAccessor(new CanonicalType("http://example.org/illegal")));
            fail("ImmutableList should throw UnsupportedOperationException on modification");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /** -----------------------------------------------------------------
     *  Constructor validation tests
     *  -----------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        new ElementTypeRefComponentAccessorR4B(null, new TypeRefComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenComponentIsNull() {
        new ElementTypeRefComponentAccessorR4B(new SimpleAccessorCache(), null);
    }
}
