package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4Test {

    /**
     * A very small {@link IAccessorCache} implementation that **fails fast** if any accessor
     * lookup is attempted.  This is sufficient for the tests that verify the *absence* of
     * optional values (the code path does not touch the cache in those cases).
     */
    private static final IAccessorCache FAILING_CACHE = new IAccessorCache() {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new AssertionError("Cache should not be consulted for this test case");
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            throw new AssertionError("Cache should not be consulted for this test case");
        }
    };

    /**
     * Helper that creates a fresh {@link ElementDefinition} with **no** optional fields set.
     */
    private static ElementDefinition emptyElementDefinition() {
        return new ElementDefinition();
    }

    /**
     * Helper that creates an {@link ElementDefinition} with **all** scalar optional fields set.
     */
    private static ElementDefinition fullyPopulatedElementDefinition() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("elem-id");
        ed.setPath("Patient.name");
        ed.setMin(1);
        ed.setMax("1");
        ed.setDefinition("A human's name");
        ed.setShort("Name");
        // No fixed, pattern, binding or type – they are handled in separate tests.
        return ed;
    }

    /* --------------------------------------------------------------------- *
     *  Tests for scalar getters (id, path, min, max, definition, short)   *
     * --------------------------------------------------------------------- */

    @Test
    public void getId_present() {
        ElementDefinition ed = fullyPopulatedElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        Optional<String> id = accessor.getId();
        assertTrue("Id should be present", id.isPresent());
        assertEquals("elem-id", id.get());
    }

    @Test
    public void getId_absent() {
        ElementDefinition ed = emptyElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse("Id should be absent", accessor.getId().isPresent());
    }

    @Test
    public void getPath_present() {
        ElementDefinition ed = fullyPopulatedElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        Optional<String> path = accessor.getPath();
        assertTrue(path.isPresent());
        assertEquals("Patient.name", path.get());
    }

    @Test
    public void getPath_absent() {
        ElementDefinition ed = emptyElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getPath().isPresent());
    }

    @Test
    public void getMin_present() {
        ElementDefinition ed = fullyPopulatedElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        Optional<Integer> min = accessor.getMin();
        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(1), min.get());
    }

    @Test
    public void getMin_absent() {
        ElementDefinition ed = emptyElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getMin().isPresent());
    }

    @Test
    public void getMax_present() {
        ElementDefinition ed = fullyPopulatedElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        Optional<String> max = accessor.getMax();
        assertTrue(max.isPresent());
        assertEquals("1", max.get());
    }

    @Test
    public void getMax_absent() {
        ElementDefinition ed = emptyElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getMax().isPresent());
    }

    @Test
    public void getDefinition_present() {
        ElementDefinition ed = fullyPopulatedElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        Optional<String> def = accessor.getDefinition();
        assertTrue(def.isPresent());
        assertEquals("A human's name", def.get());
    }

    @Test
    public void getDefinition_absent() {
        ElementDefinition ed = emptyElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getDefinition().isPresent());
    }

    @Test
    public void getShort_present() {
        ElementDefinition ed = fullyPopulatedElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        Optional<String> shortDesc = accessor.getShort();
        assertTrue(shortDesc.isPresent());
        assertEquals("Name", shortDesc.get());
    }

    @Test
    public void getShort_absent() {
        ElementDefinition ed = emptyElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getShort().isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for optional complex getters when the underlying element is   *
     *  **not** set – these paths must *not* touch the cache.                *
     * --------------------------------------------------------------------- */

    @Test
    public void getFixed_absent() {
        ElementDefinition ed = emptyElementDefinition(); // no fixed value
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getFixed().isPresent());
    }

    @Test
    public void getPattern_absent() {
        ElementDefinition ed = emptyElementDefinition(); // no pattern value
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getPattern().isPresent());
    }

    @Test
    public void getBinding_absent() {
        ElementDefinition ed = emptyElementDefinition(); // no binding component
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertFalse(accessor.getBinding().isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getType – both empty and populated collections.            *
     * --------------------------------------------------------------------- */

    @Test
    public void getType_empty() {
        ElementDefinition ed = emptyElementDefinition(); // no type components
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertTrue("Type list should be empty", accessor.getType().isEmpty());
    }

    @Test
    public void getType_multipleElements() {
        // Build a definition with two type references (code = "string", "boolean").
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.TypeRefComponent t1 = ed.addType();
        t1.setCode("string");
        ElementDefinition.TypeRefComponent t2 = ed.addType();
        t2.setCode("boolean");

        // Provide a cache that returns *real* accessor instances for the type components.
        IAccessorCache cache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                // Not used in this test.
                throw new AssertionError("Unexpected call to getAccessor(Object)");
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (modelObject instanceof ElementDefinition.TypeRefComponent) {
                    // The concrete accessor class for a TypeRefComponent is not listed,
                    // but we can safely instantiate it via reflection using the naming convention.
                    // If the class does not exist, the test will fail, highlighting the missing
                    // implementation in the library.
                    try {
                        Class<?> clazz = Class.forName(
                                "de.fhlintstone.accessors.model.ElementDefinitionTypeRefComponentAccessorR4");
                        return (T) clazz
                                .getConstructor(IAccessorCache.class, ElementDefinition.TypeRefComponent.class)
                                .newInstance(this, (ElementDefinition.TypeRefComponent) modelObject);
                    } catch (Exception e) {
                        throw new RuntimeException("Unable to create accessor for TypeRefComponent", e);
                    }
                }
                throw new AssertionError("Unsupported model object: " + modelObject);
            }
        };

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        assertEquals("Expected two type accessors", 2, accessor.getType().size());

        // Verify that each accessor reports the correct code via its own getCode() method.
        // Because the concrete accessor type implements IElementTypeRefComponentAccessor,
        // we can safely cast.
        assertEquals("string", accessor.getType().get(0).getCode().orElse(null));
        assertEquals("boolean", accessor.getType().get(1).getCode().orElse(null));
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity test: constructor should store the wrapped element. *
     * --------------------------------------------------------------------- */

    @Test
    public void constructorStoresElementDefinition() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("test-id");
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);
        assertEquals("test-id", accessor.getId().orElse(null));
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case test: element definition with empty string values.           *
     * --------------------------------------------------------------------- */

    @Test
    public void emptyStringValuesAreTreatedAsPresent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("");
        ed.setPath("");
        ed.setDefinition("");
        ed.setShort("");

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(FAILING_CACHE, ed);

        // The FHIR model treats empty strings as 'set', so the accessor should return them.
        assertTrue(accessor.getId().isPresent());
        assertEquals("", accessor.getId().get());

        assertTrue(accessor.getPath().isPresent());
        assertEquals("", accessor.getPath().get());

        assertTrue(accessor.getDefinition().isPresent());
        assertEquals("", accessor.getDefinition().get());

        assertTrue(accessor.getShort().isPresent());
        assertEquals("", accessor.getShort().get());
    }

    /* --------------------------------------------------------------------- *
     *  Negative test: ensure that calling a method on a null ElementDefinition *
     *  throws a NullPointerException at construction time (defensive check). *
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullElementDefinition() {
        new ElementDefinitionAccessorR4(FAILING_CACHE, null);
    }

    /* --------------------------------------------------------------------- *
     *  Positive test for getFixed when a fixed value is present.            *
     *  This test provides a minimal cache that can return a valid          *
     *  ITypeAccessor implementation (TypeAccessorR4).                       *
     * --------------------------------------------------------------------- */

    @Test
    public void getFixed_present() {
        ElementDefinition ed = new ElementDefinition();
        StringType fixedValue = new StringType("fixed");
        ed.setFixed(fixedValue);

        // Cache that knows how to create a TypeAccessorR4 for any Type instance.
        IAccessorCache cache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                throw new AssertionError("Unexpected call to getAccessor(Object)");
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (modelObject instanceof StringType && accessorType == ITypeAccessor.class) {
                    return (T) new TypeAccessorR4(this, (StringType) modelObject);
                }
                throw new AssertionError("Unsupported accessor request: " + modelObject + ", " + accessorType);
            }
        };

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<ITypeAccessor> fixed = accessor.getFixed();
        assertTrue("Fixed accessor should be present", fixed.isPresent());

        // Verify that the underlying model object inside the accessor is the same fixed value.
        // TypeAccessorR4 does not expose the wrapped object, but we can check that the
        // accessor is an instance of TypeAccessorR4 which we constructed above.
        assertTrue(fixed.get() instanceof TypeAccessorR4);
    }

    /* --------------------------------------------------------------------- *
     *  Positive test for getPattern when a pattern value is present.        *
     *  Re‑uses the same cache logic as the fixed‑value test.               *
     * --------------------------------------------------------------------- */

    @Test
    public void getPattern_present() {
        ElementDefinition ed = new ElementDefinition();
        StringType patternValue = new StringType("pattern");
        ed.setPattern(patternValue);

        IAccessorCache cache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                throw new AssertionError("Unexpected call to getAccessor(Object)");
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (modelObject instanceof StringType && accessorType == ITypeAccessor.class) {
                    return (T) new TypeAccessorR4(this, (StringType) modelObject);
                }
                throw new AssertionError("Unsupported accessor request");
            }
        };

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<ITypeAccessor> pattern = accessor.getPattern();
        assertTrue(pattern.isPresent());
        assertTrue(pattern.get() instanceof TypeAccessorR4);
    }

    /* --------------------------------------------------------------------- *
     *  Positive test for getBinding when a binding component is present.   *
     *  The cache creates a minimal stub accessor that implements the        *
     *  required interface by delegating to the underlying binding object. *
     * --------------------------------------------------------------------- */

    @Test
    public void getBinding_present() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet");
        ed.setBinding(binding);

        // Minimal stub accessor that implements IElementDefinitionBindingComponentAccessor.
        class BindingAccessor extends Accessor implements IElementDefinitionBindingComponentAccessor {
            private final ElementDefinition.ElementDefinitionBindingComponent model;

            BindingAccessor(IAccessorCache cache,
                            ElementDefinition.ElementDefinitionBindingComponent model) {
                super(cache);
                this.model = model;
            }

            @Override
            public Optional<Boolean> isRequired() {
                return Optional.of(model.getStrength() == org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
            }

            @Override
            public Optional<BindingStrength> getStrength() {
                // Convert the HL7 enum to the library's BindingStrength enum.
                // Assume both have a matching name; otherwise this conversion would be part of the library.
                return Optional.of(BindingStrength.valueOf(model.getStrength().toCode().toUpperCase()));
            }

            @Override
            public Optional<String> getValueSet() {
                return Optional.ofNullable(model.getValueSet());
            }

            // The other methods required by IElementAccessor are inherited from Accessor;
            // they are not used in this test.
        }

        IAccessorCache cache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                throw new AssertionError("Unexpected call to getAccessor(Object)");
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (modelObject instanceof ElementDefinition.ElementDefinitionBindingComponent &&
                    accessorType == IElementDefinitionBindingComponentAccessor.class) {
                    return (T) new BindingAccessor(this,
                            (ElementDefinition.ElementDefinitionBindingComponent) modelObject);
                }
                throw new AssertionError("Unsupported accessor request");
            }
        };

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<IElementDefinitionBindingComponentAccessor> optBinding = accessor.getBinding();
        assertTrue(optBinding.isPresent());

        IElementDefinitionBindingComponentAccessor bindingAccessor = optBinding.get();
        assertEquals(Boolean.TRUE, bindingAccessor.isRequired().orElse(null));
        assertEquals(BindingStrength.REQUIRED, bindingAccessor.getStrength().orElse(null));
        assertEquals("http://example.org/ValueSet", bindingAccessor.getValueSet().orElse(null));
    }
}
