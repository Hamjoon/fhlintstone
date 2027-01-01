package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MappedTypeTest {

    @Test
    public void testDefaultValues() {
        MappedType mt = MappedType.builder().build();

        assertEquals(Optional.empty(), mt.getProfile());
        assertEquals(Optional.empty(), mt.getProfileURI());
        assertEquals(Optional.empty(), mt.getTypeCode());
        assertEquals(Optional.empty(), mt.getTypeCodeURI());
        assertEquals(Optional.empty(), mt.getPreferredType());
        assertEquals(Optional.empty(), mt.getFrameworkType());

        // getType should also be empty when both preferred and framework are empty
        assertEquals(Optional.empty(), mt.getType());
    }

    @Test
    public void testBuilderSetsAllFields() {
        URI profileUri = URI.create("http://example.org/profile");
        URI typeCodeUri = URI.create("http://example.org/typecode");
        TypeName preferred = TypeName.get(String.class);
        TypeName framework = TypeName.get(Integer.class);

        MappedType mt = MappedType.builder()
                .withProfile("myProfile")
                .withProfileURI(profileUri)
                .withTypeCode("myCode")
                .withTypeCodeURI(typeCodeUri)
                .withPreferredType(preferred)
                .withFrameworkType(framework)
                .build();

        assertEquals(Optional.of("myProfile"), mt.getProfile());
        assertEquals(Optional.of(profileUri), mt.getProfileURI());
        assertEquals(Optional.of("myCode"), mt.getTypeCode());
        assertEquals(Optional.of(typeCodeUri), mt.getTypeCodeURI());
        assertEquals(Optional.of(preferred), mt.getPreferredType());
        assertEquals(Optional.of(framework), mt.getFrameworkType());

        // preferred type takes precedence
        assertEquals(Optional.of(preferred), mt.getType());
    }

    @Test
    public void testGetTypePrefersPreferredWhenPresent() {
        TypeName preferred = TypeName.get(Double.class);
        TypeName framework = TypeName.get(Long.class);

        MappedType mt = MappedType.builder()
                .withPreferredType(preferred)
                .withFrameworkType(framework)
                .build();

        // preferred is present, should be returned
        assertEquals(Optional.of(preferred), mt.getType());
    }

    @Test
    public void testGetTypeFallsBackToFrameworkWhenPreferredAbsent() {
        TypeName framework = TypeName.get(Long.class);

        MappedType mt = MappedType.builder()
                .withFrameworkType(framework)
                .build();

        // preferred absent, framework present
        assertEquals(Optional.of(framework), mt.getType());
    }

    @Test
    public void testGetTypeEmptyWhenBothAbsent() {
        MappedType mt = MappedType.builder().build();

        assertFalse(mt.getPreferredType().isPresent());
        assertFalse(mt.getFrameworkType().isPresent());
        assertEquals(Optional.empty(), mt.getType());
    }

    @Test
    public void testOptionalFieldsAreIndependent() {
        // Build with only profile and typeCode set
        MappedType mt = MappedType.builder()
                .withProfile("onlyProfile")
                .withTypeCode("onlyCode")
                .build();

        assertEquals(Optional.of("onlyProfile"), mt.getProfile());
        assertEquals(Optional.empty(), mt.getProfileURI());

        assertEquals(Optional.of("onlyCode"), mt.getTypeCode());
        assertEquals(Optional.empty(), mt.getTypeCodeURI());

        assertEquals(Optional.empty(), mt.getPreferredType());
        assertEquals(Optional.empty(), mt.getFrameworkType());
        assertEquals(Optional.empty(), mt.getType());
    }

    @Test
    public void testEqualityAndHashCodeGeneratedByLombok() {
        MappedType a = MappedType.builder()
                .withProfile("p")
                .withProfileURI(URI.create("http://example.org/p"))
                .withTypeCode("c")
                .withTypeCodeURI(URI.create("http://example.org/c"))
                .withPreferredType(TypeName.get(String.class))
                .withFrameworkType(TypeName.get(Integer.class))
                .build();

        MappedType b = MappedType.builder()
                .withProfile("p")
                .withProfileURI(URI.create("http://example.org/p"))
                .withTypeCode("c")
                .withTypeCodeURI(URI.create("http://example.org/c"))
                .withPreferredType(TypeName.get(String.class))
                .withFrameworkType(TypeName.get(Integer.class))
                .build();

        // Objects built with same data should be equal and have same hash code
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Changing a field makes them unequal
        MappedType c = MappedType.builder()
                .withProfile("different")
                .withProfileURI(URI.create("http://example.org/p"))
                .withTypeCode("c")
                .withTypeCodeURI(URI.create("http://example.org/c"))
                .withPreferredType(TypeName.get(String.class))
                .withFrameworkType(TypeName.get(Integer.class))
                .build();

        assertNotEquals(a, c);
    }
}
