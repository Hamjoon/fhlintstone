package de.fhlintstone.accessors.implementations;

import java.net.URI;
import java.util.Locale;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class LocatorSelector_makeAbsoluteStructureDefinitionReference_14_SBTest {

    private static final String TEST_REFERENCE = "StructureDefinition/test-profile";
    private static final String TEST_BASE_URL = "http://example.org/fhir";
    private static final String TEST_FHIR_VERSION = "4.0.1";

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        // The selector resolves the locator that has to be used from the given context.
        // Therefore the context is mocked in a very generic way: every requested context
        // value that looks like a FHIR version delivers a supported version, every other
        // context value that looks like a base/url delivers a base url.
        Answer<Object> contextAnswer = invocation -> {
            String methodName = invocation.getMethod().getName();
            if ("toString".equals(methodName)) {
                return "IContextProviderMock";
            }
            Object[] arguments = invocation.getArguments();
            String key = (arguments.length > 0 && arguments[0] != null)
                    ? arguments[0].toString().toLowerCase(Locale.ROOT)
                    : "";
            if (key.contains("version")) {
                return TEST_FHIR_VERSION;
            }
            if (key.contains("url") || key.contains("base") || key.contains("host")
                    || key.contains("server") || key.contains("endpoint") || key.contains("path")) {
                return TEST_BASE_URL;
            }
            return null;
        };

        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, contextAnswer);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        URI absoluteReference = locatorSelector.makeAbsoluteStructureDefinitionReference(TEST_REFERENCE);

        // The selector must not build the reference itself, it has to hand the call over
        // to the locator it selected, which delivers a usable (non null) URI.
        assertNotNull("LocatorSelector did not delegate the reference creation to a locator.",
                absoluteReference);

        // The handed over reference must stay recognizable in the resulting absolute reference.
        assertThat(absoluteReference.toString(), Matchers.containsString("test-profile"));

        // The delegation is stable, a repeated call delivers the same result.
        assertThat(locatorSelector.makeAbsoluteStructureDefinitionReference(TEST_REFERENCE),
                Matchers.equalTo(absoluteReference));
    }
}
