// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.hl7.fhir.r4.model.Base;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FrameworkTypeLocatorR4_getBaseType_6_SBTest {

    /**
     * Creates an instance of the class under test. If a no-argument constructor is available it is used,
     * otherwise a stub is created that delegates to the real implementation (the tested method does not
     * rely on any injected state).
     */
    @SuppressWarnings("unchecked")
    private static FrameworkTypeLocatorR4 createLocator() throws Exception {
        try {
            Constructor<FrameworkTypeLocatorR4> ctor =
                    (Constructor<FrameworkTypeLocatorR4>) FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (NoSuchMethodException noDefaultCtor) {
            return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    @Test
    public void testGetBaseType() throws Exception {
        FrameworkTypeLocatorR4 locator = createLocator();

        TypeName baseType = locator.getBaseType();

        // the locator must return a type name at all
        assertThat(baseType, is(notNullValue()));

        // the returned type name is a plain class type (not a parameterized or primitive type)
        assertThat(baseType, is(instanceOf(ClassName.class)));
        assertTrue(baseType.isClass());

        // it refers to the framework base type org.hl7.fhir.r4.model.Base
        assertThat(baseType, is(equalTo(TypeName.get(Base.class))));

        ClassName className = (ClassName) baseType;
        assertEquals("org.hl7.fhir.r4.model.Base", className.canonicalName());
        assertEquals("Base", className.simpleName());
    }
}
