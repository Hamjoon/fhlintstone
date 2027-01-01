package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getUrl()
public class CodeSystemAccessorR5_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // The accessor needs the accessor cache for resolving related resources.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The constructor requires the underlying FHIR resource as well.
        CodeSystem codeSystem = new CodeSystem();

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache, codeSystem);

        // getUrl() must never return null - it always delivers an Optional
        // that either carries the canonical URL of the code system or is empty.
        assertThat(accessor.getUrl(), Matchers.notNullValue());

        // Calling it repeatedly must deliver a stable result (no side effects).
        assertThat(accessor.getUrl(), Matchers.equalTo(accessor.getUrl()));
    }
}
