package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class BaseAccessorR5Test {

    /**----------------------------------------------------------------------
     * Simple dummy implementation of {@link IPropertyAccessor}.  It merely
     * wraps a {@link Base} instance and returns deterministic values for the
     * methods required by the tests.
     * ----------------------------------------------------------------------*/
    private static class DummyPropertyAccessor implements IPropertyAccessor {
        private final Base model;

        DummyPropertyAccessor(Base model) {
            this.model = model;
        }

        @Override
        public String getName() {
            // Use the wrapped Base's {@code toString()} as a readable name.
            return model.toString();
        }

        @Override
        public String getTypeCode() {
            return "dummy";
        }

        @Override
        public String getDefinition() {
            return "dummy definition";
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

    /**----------------------------------------------------------------------
     * Very small {@link IAccessorCache} implementation that knows how to
     * produce a {@link DummyPropertyAccessor} for any {@link Base} object.
     * The generic {@code getAccessor(Object)} method is not used by the
     * code under test, so it simply returns {@code null}.
     * ----------------------------------------------------------------------*/
    private static class DummyCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not required for the current tests
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IPropertyAccessor.class && modelObject instanceof Base) {
                return (T) new DummyPropertyAccessor((Base) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor request");
        }
    }

    /**----------------------------------------------------------------------
     * Verify that {@code BaseAccessorR5.toString()} simply delegates to the
     * wrapped {@link Base}'s {@code toString()} implementation.
     * ----------------------------------------------------------------------*/
    @Test
    public void testToStringDelegatesToBase() {
        StringType base = new StringType("hello world");
        BaseAccessorR5 accessor = new BaseAccessorR5(new DummyCache(), base);

        assertEquals("toString() should delegate to the wrapped Base",
                base.toString(),
                accessor.toString());
    }

    /**----------------------------------------------------------------------
     * Verify that {@code children()} returns an {@link ImmutableList} whose
     * elements are the property‑accessors produced by the cache for each
     * child returned by {@link Base#children()}.
     * ----------------------------------------------------------------------*/
    @Test
    public void testChildrenMapping() {
        // An {@code Extension} always contains a single child – the value.
        Extension extension = new Extension("http://example.org", new StringType("value"));
        BaseAccessorR5 accessor = new BaseAccessorR5(new DummyCache(), extension);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // The Extension has exactly one child (the value element).
        assertEquals("Extension should expose exactly one child", 1, children.size());

        IPropertyAccessor childAccessor = children.get(0);
        // The dummy accessor uses the child's toString() as its name.
        assertEquals("Child accessor name must match the child's toString()",
                extension.children().get(0).toString(),
                childAccessor.getName());
    }

    /**----------------------------------------------------------------------
     * Verify {@code getChildByName(String)} when the requested child exists.
     * For an {@code Extension} the child name for the string value is
     * {@code "valueString"}.
     * ----------------------------------------------------------------------*/
    @Test
    public void testGetChildByNameFound() {
        Extension extension = new Extension("http://example.org", new StringType("value"));
        BaseAccessorR5 accessor = new BaseAccessorR5(new DummyCache(), extension);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("valueString");

        assertTrue("Expected child to be present", opt.isPresent());
        IPropertyAccessor childAccessor = opt.get();

        // The underlying Base child is the first (and only) element returned by children().
        Base expectedChild = extension.getChildByName("valueString");
        assertNotNull("Extension#getChildByName should return a non‑null Base for \"valueString\"", expectedChild);
        assertEquals("Accessor name must reflect the underlying Base's toString()",
                expectedChild.toString(),
                childAccessor.getName());
    }

    /**----------------------------------------------------------------------
     * Verify {@code getChildByName(String)} returns {@link Optional#empty()}
     * when the requested child does not exist.
     * ----------------------------------------------------------------------*/
    @Test
    public void testGetChildByNameNotFound() {
        Extension extension = new Extension("http://example.org", new StringType("value"));
        BaseAccessorR5 accessor = new BaseAccessorR5(new DummyCache(), extension);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonExistentChild");

        assertFalse("Expected empty Optional for a missing child", opt.isPresent());
    }

    /**----------------------------------------------------------------------
     * Ensure that {@code getChildByName(null)} does not throw and simply
     * returns {@link Optional#empty()}.  The underlying {@link Base}
     * implementation returns {@code null} for a {@code null} name, so the
     * accessor mirrors that behaviour.
     * ----------------------------------------------------------------------*/
    @Test
    public void testGetChildByNameWithNullArgument() {
        StringType base = new StringType("test");
        BaseAccessorR5 accessor = new BaseAccessorR5(new DummyCache(), base);

        Optional<IPropertyAccessor> opt = accessor.getChildByName(null);

        assertFalse("Null argument should result in empty Optional", opt.isPresent());
    }
}
