
package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link StructureDefinitionAccessorR5}.
 *
 * The tests cover:
 *   • all public methods,
 *   • normal (“happy‑path”) behaviour,
 *   • edge‑cases where the wrapped {@link StructureDefinition} does not contain a value,
 *   • constructor argument validation,
 *   • handling of extensions / modifier‑extensions,
 *   • snapshot and differential components when present or absent.
 *
 * No external mocking framework is used – a tiny {@link TestAccessorCache}
 * implementation creates dynamic proxies for any accessor interface that the
 * class under test requires.
 */
public class StructureDefinitionAccessorR5Test {

    /* --------------------------------------------------------------------- *
     *  Helper – a very small AccessorCache that returns a dynamic proxy for *
     *  any requested accessor interface. The proxy does nothing except       *
     *  return {@code null} (or an empty {@link ImmutableList}) for methods   *
     *  returning that type. This is sufficient because the tests only verify *
     *  that the Optional is present, not the behaviour of the returned       *
     *  accessor itself.                                                    *
     * --------------------------------------------------------------------- */
    private static class TestAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return (T) Proxy.newProxyInstance(
                    accessorType.getClassLoader(),
                    new Class[]{accessorType},
                    new DefaultInvocationHandler());
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            throw new UnsupportedOperationException("Not needed");
        }

        /** InvocationHandler that returns sensible defaults. */
        private static class DefaultInvocationHandler implements InvocationHandler {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                Class<?> ret = method.getReturnType();

                // Return empty Optional for Optional‑returning methods.
                if (Optional.class.isAssignableFrom(ret)) {
                    return Optional.empty();
                }

                // Return empty ImmutableList for ImmutableList‑returning methods.
                if (ImmutableList.class.isAssignableFrom(ret)) {
                    return ImmutableList.of();
                }

                // For primitive returns, use the default value (0 / false).
                if (ret.isPrimitive()) {
                    if (ret == boolean.class) return false;
                    if (ret == byte.class) return (byte) 0;
                    if (ret == short.class) return (short) 0;
                    if (ret == int.class) return 0;
                    if (ret == long.class) return 0L;
                    if (ret == float.class) return 0f;
                    if (ret == double.class) return 0d;
                    if (ret == char.class) return '\0';
                }

                // For everything else return null (the Optional.of(..) in the
                // accessor class will never be called with this null because we
                // only use the presence of the Optional, not the value itself).
                return null;
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Factory methods to build StructureDefinition instances in the various *
     *  states required by the tests.                                         *
     * --------------------------------------------------------------------- */
    private StructureDefinition fullStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();

        sd.setName("TestName");
        sd.setUrl("http://example.org/StructureDefinition/Test");
        sd.setDescription("A test structure definition");
        sd.setType("TestType");
        sd.setBaseDefinition("http://example.org/BaseDefinition");

        // snapshot component
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);

        // differential component
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);

        // an ordinary extension
        Extension ext = new Extension();
        ext.setUrl("http://example.org/ext");
        ext.setValue(new StringType("value"));
        sd.addExtension(ext);

        // a modifier extension
        Extension modExt = new Extension();
        modExt.setUrl("http://example.org/modext");
        modExt.setValue(new StringType("modvalue"));
        sd.addModifierExtension(modExt);

        return sd;
    }

    private StructureDefinition emptyStructureDefinition() {
        // No fields set – all getters should return Optional.empty()
        return new StructureDefinition();
    }

    /* --------------------------------------------------------------------- *
     *  Constructor validation                                                *
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructor_nullCache_throwsNPE() {
        new StructureDefinitionAccessorR5(null, new StructureDefinition());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullStructureDefinition_throwsNPE() {
        new StructureDefinitionAccessorR5(new TestAccessorCache(), null);
    }

    /* --------------------------------------------------------------------- *
     *  getName()                                                             *
     * --------------------------------------------------------------------- */
    @Test
    public void getName_present_returnsValue() {
        StructureDefinition sd = fullStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        Optional<String> name = accessor.getName();
        assertThat(name.isPresent(), is(true));
        assertThat(name.get(), is("TestName"));
    }

    @Test
    public void getName_absent_returnsEmpty() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getName().isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getUrl()                                                              *
     * --------------------------------------------------------------------- */
    @Test
    public void getUrl_present_returnsValue() {
        StructureDefinition sd = fullStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        Optional<String> url = accessor.getUrl();
        assertThat(url, is(Optional.of("http://example.org/StructureDefinition/Test")));
    }

    @Test
    public void getUrl_absent_returnsEmpty() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getUrl().isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getDescription()                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void getDescription_present_returnsValue() {
        StructureDefinition sd = fullStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getDescription(),
                is(Optional.of("A test structure definition")));
    }

    @Test
    public void getDescription_absent_returnsEmpty() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getDescription().isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getType()                                                             *
     * --------------------------------------------------------------------- */
    @Test
    public void getType_present_returnsValue() {
        StructureDefinition sd = fullStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getType(), is(Optional.of("TestType")));
    }

    @Test
    public void getType_absent_returnsEmpty() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getType().isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getBaseDefinition()                                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void getBaseDefinition_present_returnsValue() {
        StructureDefinition sd = fullStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getBaseDefinition(),
                is(Optional.of("http://example.org/BaseDefinition")));
    }

    @Test
    public void getBaseDefinition_absent_returnsEmpty() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getBaseDefinition().isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getSnapshot()                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void getSnapshot_present_returnsOptionalAccessor() {
        StructureDefinition sd = fullStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = accessor.getSnapshot();
        assertThat(opt.isPresent(), is(true));
        // The accessor itself is a proxy – we only verify that it is non‑null.
        assertThat(opt.get(), notNullValue());
    }

    @Test
    public void getSnapshot_absent_returnsEmpty() {
        StructureDefinition sd = emptyStructureDefinition(); // no snapshot set
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getSnapshot().isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getDifferential()                                                     *
     * --------------------------------------------------------------------- */
    @Test
    public void getDifferential_present_returnsOptionalAccessor() {
        StructureDefinition sd = fullStructureDefinition();
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = accessor.getDifferential();
        assertThat(opt.isPresent(), is(true));
        assertThat(opt.get(), notNullValue());
    }

    @Test
    public void getDifferential_absent_returnsEmpty() {
        StructureDefinition sd = emptyStructureDefinition(); // no differential set
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        assertThat(accessor.getDifferential().isPresent(), is(false));
    }

    /* --------------------------------------------------------------------- *
     *  getExtensions()                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void getExtensions_whenNone_returnEmptyList() {
        StructureDefinition sd = emptyStructureDefinition(); // no extensions
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions, is(ImmutableList.of()));
    }

    @Test
    public void getExtensions_whenPresent_returnListWithProxies() {
        StructureDefinition sd = fullStructureDefinition(); // one extension added
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions.size(), is(1));
        assertThat(extensions.get(0), notNullValue());
    }

    /* --------------------------------------------------------------------- *
     *  getModifierExtensions()                                               *
     * --------------------------------------------------------------------- */
    @Test
    public void getModifierExtensions_whenNone_returnEmptyList() {
        StructureDefinition sd = emptyStructureDefinition(); // no modifier extensions
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertThat(mods, is(ImmutableList.of()));
    }

    @Test
    public void getModifierExtensions_whenPresent_returnListWithProxies() {
        StructureDefinition sd = fullStructureDefinition(); // one modifier extension added
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(new TestAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertThat(mods.size(), is(1));
        assertThat(mods.get(0), notNullValue());
    }
}

