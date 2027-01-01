package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BaseAccessorR4Test {

    /** --------------------------------------------------------------------
     *  Helper stub for IAccessorCache – returns a very small IPropertyAccessor
     *  implementation for any Base object it receives.
     *  -------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the tests – return null to satisfy the contract.
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IPropertyAccessor.class) {
                return (T) new SimplePropertyAccessor((Base) modelObject);
            }
            return null;
        }
    }

    /** --------------------------------------------------------------------
     *  Very small IPropertyAccessor implementation – only the methods required
     *  for the tests are given sensible dummy values.
     *  -------------------------------------------------------------------- */
    private static class SimplePropertyAccessor implements IPropertyAccessor {
        private final Base wrapped;

        SimplePropertyAccessor(Base wrapped) {
            this.wrapped = wrapped;
        }

        @Override public String getName() { return wrapped.getClass().getSimpleName(); }
        @Override public String getTypeCode() { return wrapped.fhirType(); }
        @Override public String getDefinition() { return "stub definition"; }
        @Override public int getMinCardinality() { return 0; }
        @Override public int getMaxCardinality() { return 1; }
        @Override public ImmutableList<IBaseAccessor> getValues() { return ImmutableList.of(); }
        @Override public boolean hasValues() { return false; }
        @Override public boolean isList() { return false; }
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods (extracted from BaseAccessorR4)
     *
     *      - BaseAccessorR4(IAccessorCache cache, Base base)          // constructor
     *      - String toString()
     *      - ImmutableList<IPropertyAccessor> children()
     *      - Optional<IPropertyAccessor> getChildByName(String name)
     *  -------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  Basic test for toString() – it should delegate to the wrapped Base.
     *  -------------------------------------------------------------------- */
    @Test
    public void testToStringDelegatesToBase() {
        BooleanType base = new BooleanType(true);
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), base);
        assertEquals(base.toString(), accessor.toString());
    }

    /** --------------------------------------------------------------------
     *  children() when the wrapped Base has no children – expect empty list.
     *  -------------------------------------------------------------------- */
    @Test
    public void testChildrenEmpty() {
        BooleanType base = new BooleanType(false);               // BooleanType has no children
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), base);
        ImmutableList<IPropertyAccessor> children = accessor.children();
        assertNotNull(children);
        assertTrue(children.isEmpty());
    }

    /** --------------------------------------------------------------------
     *  children() with a Base that does have a child (Extension → value).
     *  The cache converts each child Base into a SimplePropertyAccessor.
     *  -------------------------------------------------------------------- */
    @Test
    public void testChildrenNonEmpty() {
        // Extension("url", value) has a single child: the value (StringType)
        Extension base = new Extension("http://example.org", new StringType("hello"));
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), base);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, is(not(empty())));
        assertEquals(1, children.size());

        IPropertyAccessor childAccessor = children.get(0);
        // The stub accessor reports the wrapped class name as its "name"
        assertEquals(StringType.class.getSimpleName(), childAccessor.getName());
    }

    /** --------------------------------------------------------------------
     *  getChildByName() – name that does not exist should return Optional.empty().
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetChildByNameNotFound() {
        BooleanType base = new BooleanType(true);
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), base);
        Optional<IPropertyAccessor> result = accessor.getChildByName("nonexistent");
        assertFalse(result.isPresent());
    }

    /** --------------------------------------------------------------------
     *  getChildByName() – existing child (Extension → "value") returns a wrapper.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetChildByNameFound() {
        Extension base = new Extension("http://example.org", new StringType("world"));
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), base);

        Optional<IPropertyAccessor> result = accessor.getChildByName("value");
        assertTrue("Expected child named 'value' to be present", result.isPresent());

        IPropertyAccessor child = result.get();
        assertEquals(StringType.class.getSimpleName(), child.getName());
    }

    /** --------------------------------------------------------------------
     *  Edge case – passing null as the child name should result in a
     *  NullPointerException (the underlying Base implementation throws it).
     *  -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetChildByNameNullNameThrowsException() {
        BooleanType base = new BooleanType(true);
        BaseAccessorR4 accessor = new BaseAccessorR4(new SimpleAccessorCache(), base);
        accessor.getChildByName(null);   // should propagate NPE
    }

    /** --------------------------------------------------------------------
     *  Edge case – constructing the accessor with a null Base and then
     *  invoking a method should throw NullPointerException.
     *  -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullBaseCausesNPEOnToString() {
        new BaseAccessorR4(new SimpleAccessorCache(), null).toString();
    }

    /** --------------------------------------------------------------------
     *  Edge case – constructing the accessor with a null cache is allowed
     *  (the constructor does not check). Subsequent calls that need the cache
     *  will throw NPE. Verify that children() fails with NPE when cache is null.
     *  -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testNullCacheLeadsToNPEOnChildren() {
        BooleanType base = new BooleanType(true);
        BaseAccessorR4 accessor = new BaseAccessorR4(null, base);
        accessor.children();   // cache is null → NPE inside getCache()
    }
}
