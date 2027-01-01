package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BaseAccessorR5Test {

    /**
     * Very small in‑memory implementation of {@link IAccessorCache}. It returns:
     * <ul>
     *   <li>the object itself when it already implements {@link IAccessor}</li>
     *   <li>a {@link DummyPropertyAccessor} when the requested type is {@link IPropertyAccessor}</li>
     *   <li>otherwise {@code null}</li>
     * </ul>
     */
    private static class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return (modelObject instanceof IAccessor) ? (IAccessor) modelObject : null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.isInstance(modelObject)) {
                return accessorType.cast(modelObject);
            }
            if (IPropertyAccessor.class.equals(accessorType) && modelObject instanceof org.hl7.fhir.r5.model.Base) {
                return (T) new DummyPropertyAccessor((org.hl7.fhir.r5.model.Base) modelObject);
            }
            return null;
        }
    }

    /**
     * Minimal implementation of {@link IPropertyAccessor}. It only supplies the
     * information needed for the tests – namely a reference to the wrapped
     * {@link org.hl7.fhir.r5.model.Base} and simple, deterministic return values
     * for the other methods.
     */
    private static class DummyPropertyAccessor implements IPropertyAccessor {

        private final org.hl7.fhir.r5.model.Base wrapped;

        DummyPropertyAccessor(org.hl7.fhir.r5.model.Base wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String getName() {
            return wrapped.fhirType();
        }

        @Override
        public String getTypeCode() {
            return wrapped.fhirType();
        }

        @Override
        public String getDefinition() {
            return "";
        }

        @Override
        public int getMinCardinality() {
            return 0;
        }

        @Override
        public int getMaxCardinality() {
            return 1;
        }

        @Override
        public ImmutableList<IBaseAccessor> getValues() {
            return ImmutableList.of();
        }

        @Override
        public boolean hasValues() {
            return false;
        }

        @Override
        public boolean isList() {
            return false;
        }
    }

    /** Helper to create a cache used by every test. */
    private IAccessorCache cache() {
        return new TestAccessorCache();
    }

    /* --------------------------------------------------------------------- */
    /*  1. toString() – simple delegation test                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringDelegatesToBase() {
        StringType base = new StringType("hello world");
        BaseAccessorR5 accessor = new BaseAccessorR5(cache(), base);

        assertEquals("toString() should delegate to the wrapped Base",
                base.toString(),
                accessor.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  2. children() – empty list (Base without children)                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testChildrenEmptyWhenBaseHasNoChildren() {
        BooleanType base = new BooleanType(true); // primitive – no children
        BaseAccessorR5 accessor = new BaseAccessorR5(cache(), base);

        ImmutableList<IPropertyAccessor> children = accessor.children();
        assertNotNull("children() must never return null", children);
        assertTrue("Base with no children should return an empty list", children.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  3. children() – non‑empty list (Patient with a name)                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testChildrenNonEmpty() {
        Patient patient = new Patient();
        patient.addName().setFamily("Doe"); // adds a HumanName child

        BaseAccessorR5 accessor = new BaseAccessorR5(cache(), patient);
        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertNotNull(children);
        // Patient with a name has at least one child (the HumanName object)
        assertThat("Expected at least one child accessor", children.size(), greaterThanOrEqualTo(1));

        // Verify that each returned accessor really wraps a Base instance
        for (IPropertyAccessor childAcc : children) {
            assertNotNull("Child accessor must not be null", childAcc);
            // the dummy accessor we return from the cache always has a non‑null name
            assertThat(childAcc.getName(), not(isEmptyOrNullString()));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  4. getChildByName – existing child                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetChildByNameExisting() {
        Patient patient = new Patient();
        patient.addName().setFamily("Smith");

        BaseAccessorR5 accessor = new BaseAccessorR5(cache(), patient);
        Optional<IPropertyAccessor> opt = accessor.getChildByName("name");

        assertTrue("Existing child name should yield a present Optional", opt.isPresent());
        IPropertyAccessor childAcc = opt.get();
        assertNotNull("Returned accessor must not be null", childAcc);
        assertEquals("HumanName fhir type is \"HumanName\"", "HumanName", childAcc.getName());
    }

    /* --------------------------------------------------------------------- */
    /*  5. getChildByName – non‑existing child                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetChildByNameMissing() {
        Patient patient = new Patient(); // no children added
        BaseAccessorR5 accessor = new BaseAccessorR5(cache(), patient);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonexistent");
        assertFalse("Missing child name must yield an empty Optional", opt.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*  6. getChildByName – null argument (expect NPE)                       */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetChildByNameNullArgument() {
        Patient patient = new Patient();
        BaseAccessorR5 accessor = new BaseAccessorR5(cache(), patient);

        // According to the contract of Base#getChildByName, passing null throws NPE
        accessor.getChildByName(null);
    }

    /* --------------------------------------------------------------------- */
    /*  7. children() – cache returns null (simulating a mis‑behaving cache) */
    /* --------------------------------------------------------------------- */
    @Test
    public void testChildrenWhenCacheReturnsNull() {
        // A cache that deliberately returns null for IPropertyAccessor look‑ups
        IAccessorCache brokenCache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null; // simulate failure to create a property accessor
            }
        };

        Patient patient = new Patient();
        patient.addName().setFamily("Broken");

        BaseAccessorR5 accessor = new BaseAccessorR5(brokenCache, patient);
        ImmutableList<IPropertyAccessor> children = accessor.children();

        // The stream in BaseAccessorR5 will produce null entries; collect() will keep them.
        // Our expectation is that the resulting list contains the same number of elements
        // as the underlying Base children, but all entries are null.
        assertNotNull(children);
        assertEquals("Number of entries should match underlying children count",
                patient.children().size(),
                children.size());

        // Ensure that at least one entry is null, proving the cache was indeed ignored.
        assertTrue("At least one child accessor should be null when cache fails",
                children.stream().anyMatch(java.util.Objects::isNull));
    }
}
