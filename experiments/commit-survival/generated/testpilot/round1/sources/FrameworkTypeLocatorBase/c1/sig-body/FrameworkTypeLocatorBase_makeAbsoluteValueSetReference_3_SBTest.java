// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.net.URI;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException
public class FrameworkTypeLocatorBase_makeAbsoluteValueSetReference_3_SBTest {

    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        FrameworkTypeLocatorBase typeLocator = newFrameworkTypeLocatorBase();
        assertNotNull("The type locator under test must not be null.", typeLocator);

        // 1) An already absolute reference must be returned unchanged.
        String absoluteReference = "http://hl7.org/fhir/ValueSet/2-16-840-1-113883-2-4-3-2-2";
        URI absoluteResult = typeLocator.makeAbsoluteValueSetReference(absoluteReference);
        assertNotNull("The result must never be null.", absoluteResult);
        assertTrue("An absolute reference must stay absolute.", absoluteResult.isAbsolute());
        assertEquals("An absolute reference must be returned unchanged.",
                URI.create(absoluteReference), absoluteResult);

        // 2) A relative reference must be prefixed with the value set prefix,
        //    therefore the result has to be absolute and contain the given reference.
        String relativeReference = "2.16.840.1.113883.2.4.3.2.2";
        URI relativeResult = typeLocator.makeAbsoluteValueSetReference(relativeReference);
        assertNotNull("The result must never be null.", relativeResult);
        assertFalse("The given reference alone is not absolute.",
                URI.create(relativeReference).isAbsolute());
        assertTrue("A relative reference must be turned into an absolute one.",
                relativeResult.isAbsolute());
        assertTrue("The given reference must be part of the resulting URI.",
                relativeResult.toString().endsWith(relativeReference));
        assertTrue("The value set prefix must have been prepended.",
                relativeResult.toString().length() > relativeReference.length());

        // 3) Applying the method again on an absolute result must be stable (idempotent).
        assertEquals("Converting an absolute reference twice must not change the result.",
                absoluteResult, typeLocator.makeAbsoluteValueSetReference(absoluteResult.toString()));
    }

    /**
     * Creates an instance whose real {@code makeAbsoluteValueSetReference} implementation is executed.
     * First every declared constructor is tried (dependencies are replaced by mocks), afterwards a
     * partially mocked instance is used as a fall back.
     */
    private static FrameworkTypeLocatorBase newFrameworkTypeLocatorBase() throws Exception {
        for (Constructor<?> constructor : FrameworkTypeLocatorBase.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                }
                try {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } catch (Throwable throwable) {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (FrameworkTypeLocatorBase) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);
    }
}
