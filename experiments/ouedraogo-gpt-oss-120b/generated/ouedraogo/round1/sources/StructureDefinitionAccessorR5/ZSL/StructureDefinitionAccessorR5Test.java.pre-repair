package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionAccessorR5Test {

    /** Simple cache that returns a dynamic‑proxy implementing the requested accessor type. */
    private static class DummyAccessorCache implements IAccessorCache {
        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return a proxy that does nothing (all methods return null / default values)
            return (T) Proxy.newProxyInstance(
                    accessorType.getClassLoader(),
                    new Class[]{accessorType},
                    (proxy, method, args) -> {
                        // For methods returning Optional, return Optional.empty()
                        if (method.getReturnType().equals(Optional.class)) {
                            return Optional.empty();
                        }
                        // For methods returning ImmutableList, return ImmutableList.of()
                        if (method.getReturnType().equals(ImmutableList.class)) {
                            return ImmutableList.of();
                        }
                        // For primitive return types, return zero/false
                        if (method.getReturnType().isPrimitive()) {
                            if (method.getReturnType().equals(boolean.class)) {
                                return false;
                            }
                            return 0;
                        }
                        // Otherwise return null
                        return null;
                    });
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in the class under test
            return null;
        }
    }

    private IAccessorCache cache;
    private StructureDefinition sd;
    private StructureDefinitionAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = new DummyAccessorCache();
        sd = new StructureDefinition();
        accessor = new StructureDefinitionAccessorR5(cache, sd);
    }

    /* ----------------------------------------------------------------------
     *  Simple scalar fields
     * ---------------------------------------------------------------------- */

    @Test
    public void getName_present() {
        sd.setName("TestName");
        Optional<String> result = accessor.getName();
        assertThat(result, is(Optional.of("TestName")));
    }

    @Test
    public void getName_absent() {
        Optional<String> result = accessor.getName();
        assertThat(result.isPresent(), is(false));
    }

    @Test
    public void getUrl_present() {
        sd.setUrl("http://example.org/StructureDefinition");
        Optional<String> result = accessor.getUrl();
        assertThat(result, is(Optional.of("http://example.org/StructureDefinition")));
    }

    @Test
    public void getUrl_absent() {
        Optional<String> result = accessor.getUrl();
        assertThat(result.isPresent(), is(false));
    }

    @Test
    public void getDescription_present() {
        sd.setDescription("A description");
        Optional<String> result = accessor.getDescription();
        assertThat(result, is(Optional.of("A description")));
    }

    @Test
    public void getDescription_absent() {
        Optional<String> result = accessor.getDescription();
        assertThat(result.isPresent(), is(false));
    }

    @Test
    public void getType_present() {
        sd.setType("Observation");
        Optional<String> result = accessor.getType();
        assertThat(result, is(Optional.of("Observation")));
    }

    @Test
    public void getType_absent() {
        Optional<String> result = accessor.getType();
        assertThat(result.isPresent(), is(false));
    }

    @Test
    public void getBaseDefinition_present() {
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Base");
        Optional<String> result = accessor.getBaseDefinition();
        assertThat(result, is(Optional.of("http://hl7.org/fhir/StructureDefinition/Base")));
    }

    @Test
    public void getBaseDefinition_absent() {
        Optional<String> result = accessor.getBaseDefinition();
        assertThat(result.isPresent(), is(false));
    }

    /* ----------------------------------------------------------------------
     *  Snapshot & Differential components
     * ---------------------------------------------------------------------- */

    @Test
    public void getSnapshot_present() {
        // Attach a real snapshot component (it can be empty)
        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        assertThat(result.isPresent(), is(true));
        // The accessor returned should be a proxy created by our DummyAccessorCache
        assertThat(Proxy.isProxyClass(result.get().getClass()), is(true));
    }

    @Test
    public void getSnapshot_absent() {
        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        assertThat(result.isPresent(), is(false));
    }

    @Test
    public void getDifferential_present() {
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        assertThat(result.isPresent(), is(true));
        assertThat(Proxy.isProxyClass(result.get().getClass()), is(true));
    }

    @Test
    public void getDifferential_absent() {
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        assertThat(result.isPresent(), is(false));
    }

    /* ----------------------------------------------------------------------
     *  Extensions handling
     * ---------------------------------------------------------------------- */

    @Test
    public void getExtensions_multiple() {
        Extension ext1 = new Extension();
        ext1.setUrl("http://example.org/ext1");
        ext1.setValue(new org.hl7.fhir.r5.model.StringType("value1"));

        Extension ext2 = new Extension();
        ext2.setUrl("http://example.org/ext2");
        ext2.setValue(new org.hl7.fhir.r5.model.IntegerType(42));

        sd.addExtension(ext1);
        sd.addExtension(ext2);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions, hasSize(2));
        // Both entries must be proxies generated by the cache
        extensions.forEach(e -> assertThat(Proxy.isProxyClass(e.getClass()), is(true)));
    }

    @Test
    public void getModifierExtensions_multiple() {
        Extension mod1 = new Extension();
        mod1.setUrl("http://example.org/mod1");
        mod1.setValue(new org.hl7.fhir.r5.model.BooleanType(true));

        Extension mod2 = new Extension();
        mod2.setUrl("http://example.org/mod2");
        mod2.setValue(new org.hl7.fhir.r5.model.StringType("mod"));

        sd.addModifierExtension(mod1);
        sd.addModifierExtension(mod2);

        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertThat(mods, hasSize(2));
        mods.forEach(m -> assertThat(Proxy.isProxyClass(m.getClass()), is(true)));
    }

    @Test
    public void getExtensions_empty() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions, hasSize(0));
    }

    @Test
    public void getModifierExtensions_empty() {
        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertThat(mods, hasSize(0));
    }
}
