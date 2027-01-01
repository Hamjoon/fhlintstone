package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4b.model.Base;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BaseAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  ---------------------------------------------------------------------*/

    /** Simple concrete {@link Base} that lets us control children and name lookup. */
    private static class TestBase extends Base {
        private final List<Base> children;
        private final Map<String, Base> nameMap;
        private final String stringRepresentation;

        TestBase(String stringRepresentation, List<Base> children, Map<String, Base> nameMap) {
            this.stringRepresentation = stringRepresentation;
            this.children = children != null ? children : Collections.emptyList();
            this.nameMap = nameMap != null ? nameMap : Collections.emptyMap();
        }

        @Override
        public List<Base> children() {
            return children;
        }

        @Override
        public Base getChildByName(String name) {
            return nameMap.get(name);
        }

        @Override
        public String toString() {
            return stringRepresentation;
        }
    }

    /** Minimal {@link IAccessorCache} implementation that creates a {@link SimplePropertyAccessor}
     *  for every request of type {@link IPropertyAccessor}. */
    private static class SimpleCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in these tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IPropertyAccessor.class) {
                return (T) new SimplePropertyAccessor((Base) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Very small {@link IPropertyAccessor} implementation that simply wraps a {@link Base}. */
    private static class SimplePropertyAccessor implements IPropertyAccessor {
        private final Base base;

        SimplePropertyAccessor(Base base) {
            this.base = base;
        }

        @Override
        public String getName() {
            return base.toString();
        }

        @Override
        public String getTypeCode() {
            return "test-type";
        }

        @Override
        public String getDefinition() {
            return "test-definition";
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

    /** -----------------------------------------------------------------------
     *  1.  Extracted public methods (including signatures)
     *  ---------------------------------------------------------------------*
     *  - BaseAccessorR4B(IAccessorCache cache, Base base)
     *  - String toString()
     *  - ImmutableList<IPropertyAccessor> children()
     *  - Optional<IPropertyAccessor> getChildByName(String name)
     */

    /** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testToString_returnsBaseToString() {
        String expected = "BaseRepresentation";
        TestBase base = new TestBase(expected, null, null);
        BaseAccessorR4B accessor = new BaseAccessorR4B(new SimpleCache(), base);

        assertEquals("toString() should delegate to the wrapped Base", expected, accessor.toString());
    }

    @Test
    public void testChildren_withMultipleChildren_returnsWrappedAccessors() {
        // arrange
        TestBase child1 = new TestBase("child1", null, null);
        TestBase child2 = new TestBase("child2", null, null);
        List<Base> childList = Arrays.asList(child1, child2);
        TestBase parent = new TestBase("parent", childList, null);
        SimpleCache cache = new SimpleCache();

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, parent);

        // act
        ImmutableList<IPropertyAccessor> result = accessor.children();

        // assert
        assertThat("children() should return an ImmutableList of the same size as the underlying Base children",
                result, hasSize(2));
        assertThat(result.get(0).getName(), is("child1"));
        assertThat(result.get(1).getName(), is("child2"));
    }

    @Test
    public void testChildren_withNoChildren_returnsEmptyList() {
        TestBase parent = new TestBase("emptyParent", Collections.emptyList(), null);
        BaseAccessorR4B accessor = new BaseAccessorR4B(new SimpleCache(), parent);

        ImmutableList<IPropertyAccessor> result = accessor.children();

        assertTrue("children() should be empty when the wrapped Base has no children", result.isEmpty());
    }

    @Test
    public void testGetChildByName_existingChild_returnsOptionalWithAccessor() {
        // arrange
        TestBase targetChild = new TestBase("target", null, null);
        Map<String, Base> map = new HashMap<>();
        map.put("myChild", targetChild);
        TestBase parent = new TestBase("parent", null, map);
        BaseAccessorR4B accessor = new BaseAccessorR4B(new SimpleCache(), parent);

        // act
        Optional<IPropertyAccessor> opt = accessor.getChildByName("myChild");

        // assert
        assertTrue("Optional should be present for an existing child name", opt.isPresent());
        assertEquals("Wrapped accessor should expose the child's toString as its name",
                "target", opt.get().getName());
    }

    @Test
    public void testGetChildByName_missingChild_returnsEmptyOptional() {
        TestBase parent = new TestBase("parent", null, Collections.emptyMap());
        BaseAccessorR4B accessor = new BaseAccessorR4B(new SimpleCache(), parent);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonexistent");

        assertFalse("Optional should be empty when child name does not exist", opt.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case & exception tests
     *  ---------------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNPE() {
        // The constructor does not guard against null, so a NPE is expected when
        // Accessor's super constructor tries to store the cache.
        new BaseAccessorR4B(null, new TestBase("base", null, null));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullBase_throwsNPE() {
        // Same reasoning as above – the field is final and used without checks.
        new BaseAccessorR4B(new SimpleCache(), null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetChildByName_nullArgument_throwsNPE() {
        TestBase parent = new TestBase("parent", null, Collections.emptyMap());
        BaseAccessorR4B accessor = new BaseAccessorR4B(new SimpleCache(), parent);

        accessor.getChildByName(null);
    }

    @Test
    public void testChildren_childReturnsNullFromCache_throwsIllegalArgumentException() {
        // Here we deliberately create a cache that returns null for a specific child.
        Base child = new TestBase("child", null, null);
        TestBase parent = new TestBase("parent", Collections.singletonList(child), null);

        IAccessorCache brokenCache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @SuppressWarnings("unchecked")
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                // Return null to simulate a failure in accessor creation
                return null;
            }
        };

        BaseAccessorR4B accessor = new BaseAccessorR4B(brokenCache, parent);
        try {
            accessor.children();
            fail("Expected IllegalArgumentException because cache returned null accessor");
        } catch (IllegalArgumentException | NullPointerException e) {
            // Accept either NPE (from Guava's toImmutableList) or explicit IllegalArgumentException
        }
    }
}
