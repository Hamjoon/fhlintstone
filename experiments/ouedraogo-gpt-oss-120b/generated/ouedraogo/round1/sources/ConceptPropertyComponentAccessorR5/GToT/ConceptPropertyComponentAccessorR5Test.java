package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptPropertyComponentAccessorR5Test {

    /**
     * Minimal implementation of {@link ITypeAccessor}.  It simply extends
     * {@link ElementAccessorR5} (which already implements {@link IElementAccessor})
     * and does not add any behaviour – it is only needed so that the cache can
     * return a concrete accessor instance.
     */
    private static class SimpleTypeAccessor extends ElementAccessorR5 implements ITypeAccessor {
        SimpleTypeAccessor(IAccessorCache cache, StringType element) {
            super(cache, element);
        }
    }

    /**
     * Very small {@link IAccessorCache} implementation used only for the tests.
     * It returns a {@link SimpleTypeAccessor} for any model object that is a
     * {@link StringType}.  For all other objects it throws {@link IllegalArgumentException}
     * – this makes a test failure obvious if the class under test asks for an
     * unexpected accessor type.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new UnsupportedOperationException("Not used in these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class && modelObject instanceof StringType) {
                return (T) new SimpleTypeAccessor(this, (StringType) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor request: " + accessorType);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Normal behaviour – code present                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetCodeWhenPresent() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("myCode");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // act
        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // assert
        Optional<String> result = accessor.getCode();
        assertTrue("Code should be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  Edge case – code absent                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetCodeWhenAbsent() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no code set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // act
        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // assert
        Optional<String> result = accessor.getCode();
        assertFalse("Code should be absent", result.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Normal behaviour – value present (StringType)                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValueWhenPresent() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        StringType value = new StringType("sample text");
        property.setValue(value);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // act
        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // assert
        Optional<ITypeAccessor> optAccessor = accessor.getValue();
        assertTrue("Value accessor should be present", optAccessor.isPresent());

        ITypeAccessor typeAccessor = optAccessor.get();
        // The accessor we receive must be an instance of SimpleTypeAccessor
        assertThat(typeAccessor, instanceOf(SimpleTypeAccessor.class));

        // Verify that the wrapped model object is the same StringType we gave
        // (the SimpleTypeAccessor stores it as the second argument of its super‑constructor)
        // Since there is no getter, we rely on the fact that no exception was thrown
        // and that the cache returned the accessor we expected.
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Edge case – value absent                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValueWhenAbsent() {
        // arrange
        ConceptPropertyComponent property = new ConceptPropertyComponent(); // no value set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // act
        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(cache, property);

        // assert
        Optional<ITypeAccessor> opt = accessor.getValue();
        assertFalse("Value accessor should be absent", opt.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  Constructor null‑cache → NPE                                        */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullCache() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("code");
        // Passing null cache – the super‑constructor will attempt to use it and
        // should throw NPE (the exact point is not defined, but the test expects it)
        new ConceptPropertyComponentAccessorR5(null, property);
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  Constructor null‑property → NPE                                     */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullProperty() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        // Passing null property – the super‑constructor receives a null BackboneElement
        new ConceptPropertyComponentAccessorR5(cache, null);
    }
}
