package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class BaseAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Simple in‑memory cache used only for the tests.  It creates a very small
     *  {@link IPropertyAccessor} implementation that simply wraps the supplied
     *  {@link Base} instance.
     *  --------------------------------------------------------------------- **/
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by BaseAccessorR4B – return null to keep the contract simple.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IPropertyAccessor.class) {
                return (T) new DummyPropertyAccessor((Base) modelObject);
            }
            return null;
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal {@link IPropertyAccessor} implementation required for the tests.
     *  It exposes just enough behaviour to verify that {@link BaseAccessorR4B}
     *  forwards the underlying {@link Base} objects correctly.
     *  --------------------------------------------------------------------- **/
    private static class DummyPropertyAccessor implements IPropertyAccessor {

        private final Base base;

        DummyPropertyAccessor(Base base) {
            this.base = base;
        }

        @Override
        public String getName() {
            // Use the concrete class name as a deterministic identifier.
            return base.getClass().getSimpleName();
        }

        @Override
        public String getTypeCode() {
            // Most FHIR model objects implement fhirType().
            try {
                return (String) Base.class.getMethod("fhirType").invoke(base);
            } catch (Exception e) {
                // Fallback – not relevant for the tests.
                return "unknown";
            }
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
            return 0;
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
     *  1️⃣  toString() – the accessor must delegate to the wrapped Base object.
     *  --------------------------------------------------------------------- **/
    @Test
    public void toString_returnsBaseToString() {
        // Arrange – a simple primitive FHIR type whose toString() is well known.
        StringType base = new StringType("hello world");
        IAccessorCache cache = new SimpleAccessorCache();

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act & Assert
        assertEquals("BaseAccessorR4B.toString() should equal Base.toString()", base.toString(), accessor.toString());
    }

    /** -----------------------------------------------------------------------
     *  2️⃣  children() – when the wrapped Base has children, each child must be
     *      transformed into an {@link IPropertyAccessor} by the cache.
     *  --------------------------------------------------------------------- **/
    @Test
    public void children_returnsWrappedAccessorsForAllChildren() {
        // Arrange – an Extension with two children (url and value).
        Extension base = new Extension();
        base.setUrl("http://example.org/fhir");
        base.setValue(new StringType("some value"));

        IAccessorCache cache = new SimpleAccessorCache();
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act
        ImmutableList<IPropertyAccessor> children = accessor.children();

        // Assert – the size must match the underlying Base's children size.
        assertThat("Number of children must be identical", children, hasSize(base.children().size()));

        // Every returned element must be a DummyPropertyAccessor wrapping the original child.
        for (IPropertyAccessor childAccessor : children) {
            assertThat(childAccessor, instanceOf(DummyPropertyAccessor.class));
            // The name we defined in DummyPropertyAccessor is the simple class name.
            Base originalChild = (Base) childAccessor.getName().equals("StringType")
                    ? base.getValue()
                    : base; // the "url" child is represented by the Extension itself in this model.
            // Verify that the accessor's name reflects the concrete class of the wrapped Base.
            assertEquals(originalChild.getClass().getSimpleName(), childAccessor.getName());
        }
    }

    /** -----------------------------------------------------------------------
     *  3️⃣  getChildByName(String) – verifies both the *found* and *not‑found*
     *      branches.
     *  --------------------------------------------------------------------- **/
    @Test
    public void getChildByName_findsExistingChild_andReturnsEmptyForMissing() {
        // Arrange – the same Extension used in the previous test.
        Extension base = new Extension();
        base.setUrl("http://example.org/fhir");
        base.setValue(new StringType("some value"));

        IAccessorCache cache = new SimpleAccessorCache();
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act – request an existing child.
        Optional<IPropertyAccessor> urlOpt = accessor.getChildByName("url");
        // Act – request a non‑existing child.
        Optional<IPropertyAccessor> missingOpt = accessor.getChildByName("doesNotExist");

        // Assert – the existing child is present and wrapped correctly.
        assertTrue("Existing child 'url' should be present", urlOpt.isPresent());
        IPropertyAccessor urlAccessor = urlOpt.get();
        assertThat(urlAccessor, instanceOf(DummyPropertyAccessor.class));
        assertEquals("StringType", urlAccessor.getName()); // the value is a StringType

        // Assert – the missing child yields an empty Optional.
        assertFalse("Non‑existing child should produce empty Optional", missingOpt.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  4️⃣  children() on a Base with no children – edge case, should return an
     *      empty immutable list (never null).
     *  --------------------------------------------------------------------- **/
    @Test
    public void children_onBaseWithoutChildren_returnsEmptyList() {
        // Arrange – a primitive type that has no children.
        StringType base = new StringType("solo");
        IAccessorCache cache = new SimpleAccessorCache();
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act
        ImmutableList<IPropertyAccessor> children = accessor.children();

        // Assert
        assertNotNull("children() must never return null", children);
        assertTrue("children() should be empty for a leaf Base", children.isEmpty());
    }
}
