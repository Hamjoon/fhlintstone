package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MappedTypeTest {

    /* -----------------------------------------------------------------
     *  Builder default values – everything should be empty.
     * ----------------------------------------------------------------- */
    @Test
    public void testBuilderDefaultsAreEmpty() {
        MappedType mt = MappedType.builder().build();

        assertThat(mt.getProfile(), is(Optional.empty()));
        assertThat(mt.getProfileURI(), is(Optional.empty()));
        assertThat(mt.getTypeCode(), is(Optional.empty()));
        assertThat(mt.getTypeCodeURI(), is(Optional.empty()));
        assertThat(mt.getPreferredType(), is(Optional.empty()));
        assertThat(mt.getFrameworkType(), is(Optional.empty()));
        assertThat(mt.getType(), is(Optional.empty()));
    }

    /* -----------------------------------------------------------------
     *  Individual field setters – verify that each optional is populated
     *  when the corresponding “with” method is used.
     * ----------------------------------------------------------------- */
    @Test
    public void testProfileIsSetCorrectly() {
        MappedType mt = MappedType.builder()
                .withProfile(Optional.of("http://example.org/Profile"))
                .build();

        assertThat(mt.getProfile(), is(Optional.of("http://example.org/Profile")));
        // other fields remain empty
        assertThat(mt.getProfileURI(), is(Optional.empty()));
    }

    @Test
    public void testProfileURIIsSetCorrectly() throws Exception {
        URI uri = new URI("urn:uuid:1234");
        MappedType mt = MappedType.builder()
                .withProfileURI(Optional.of(uri))
                .build();

        assertThat(mt.getProfileURI(), is(Optional.of(uri)));
        assertThat(mt.getProfile(), is(Optional.empty()));
    }

    @Test
    public void testTypeCodeIsSetCorrectly() {
        MappedType mt = MappedType.builder()
                .withTypeCode(Optional.of("my-type-code"))
                .build();

        assertThat(mt.getTypeCode(), is(Optional.of("my-type-code")));
        assertThat(mt.getTypeCodeURI(), is(Optional.empty()));
    }

    @Test
    public void testTypeCodeURIIsSetCorrectly() throws Exception {
        URI uri = new URI("urn:uuid:5678");
        MappedType mt = MappedType.builder()
                .withTypeCodeURI(Optional.of(uri))
                .build();

        assertThat(mt.getTypeCodeURI(), is(Optional.of(uri)));
        assertThat(mt.getTypeCode(), is(Optional.empty()));
    }

    @Test
    public void testPreferredTypeIsSetCorrectly() {
        TypeName tn = TypeName.get(String.class);
        MappedType mt = MappedType.builder()
                .withPreferredType(Optional.of(tn))
                .build();

        assertThat(mt.getPreferredType(), is(Optional.of(tn)));
        assertThat(mt.getFrameworkType(), is(Optional.empty()));
    }

    @Test
    public void testFrameworkTypeIsSetCorrectly() {
        TypeName tn = TypeName.get(Integer.class);
        MappedType mt = MappedType.builder()
                .withFrameworkType(Optional.of(tn))
                .build();

        assertThat(mt.getFrameworkType(), is(Optional.of(tn)));
        assertThat(mt.getPreferredType(), is(Optional.empty()));
    }

    /* -----------------------------------------------------------------
     *  getType() logic – preferred overrides framework, otherwise framework,
     *  otherwise empty.
     * ----------------------------------------------------------------- */
    @Test
    public void testGetTypeReturnsPreferredWhenBothPresent() {
        TypeName preferred = TypeName.get(String.class);
        TypeName framework = TypeName.get(Integer.class);
        MappedType mt = MappedType.builder()
                .withPreferredType(Optional.of(preferred))
                .withFrameworkType(Optional.of(framework))
                .build();

        assertThat(mt.getType(), is(Optional.of(preferred)));
    }

    @Test
    public void testGetTypeReturnsFrameworkWhenPreferredAbsent() {
        TypeName framework = TypeName.get(Double.class);
        MappedType mt = MappedType.builder()
                .withFrameworkType(Optional.of(framework))
                .build();

        assertThat(mt.getPreferredType(), is(Optional.empty()));
        assertThat(mt.getType(), is(Optional.of(framework)));
    }

    @Test
    public void testGetTypeReturnsEmptyWhenNeitherPresent() {
        MappedType mt = MappedType.builder().build();

        assertThat(mt.getPreferredType(), is(Optional.empty()));
        assertThat(mt.getFrameworkType(), is(Optional.empty()));
        assertThat(mt.getType(), is(Optional.empty()));
    }

    /* -----------------------------------------------------------------
     *  Combination test – ensure that unrelated fields do not interfere
     *  with getType() outcome.
     * ----------------------------------------------------------------- */
    @Test
    public void testMixedFieldsDoNotAffectGetType() throws Exception {
        TypeName framework = TypeName.get(Long.class);
        MappedType mt = MappedType.builder()
                .withProfile(Optional.of("profile"))
                .withProfileURI(Optional.of(new URI("urn:profile")))
                .withTypeCode(Optional.of("code"))
                .withTypeCodeURI(Optional.of(new URI("urn:code")))
                .withFrameworkType(Optional.of(framework))
                .build();

        // Preferred is empty → framework should be returned
        assertThat(mt.getPreferredType(), is(Optional.empty()));
        assertThat(mt.getType(), is(Optional.of(framework)));
    }

    /* -----------------------------------------------------------------
     *  Defensive test – passing null to a builder “with” method should
     *  result in a NullPointerException (builder generated by Lombok does
     *  not accept null for Optional parameters). This verifies that the
     *  class fails fast rather than silently storing null.
     * ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testBuilderRejectsNullOptional() {
        // Lombok's generated builder will call Objects.requireNonNull on the argument.
        MappedType.builder().withProfile(null).build();
    }
}
