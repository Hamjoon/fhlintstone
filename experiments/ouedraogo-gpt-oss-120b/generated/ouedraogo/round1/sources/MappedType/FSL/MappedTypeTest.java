package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class MappedTypeTest {

    @Test
    public void testBuilderDefaultsAreEmpty() {
        MappedType mt = MappedType.builder().build();

        assertFalse(mt.getProfile().isPresent());
        assertFalse(mt.getProfileURI().isPresent());
        assertFalse(mt.getTypeCode().isPresent());
        assertFalse(mt.getTypeCodeURI().isPresent());
        assertFalse(mt.getPreferredType().isPresent());
        assertFalse(mt.getFrameworkType().isPresent());
        assertFalse(mt.getType().isPresent());
    }

    @Test
    public void testProfileAndProfileURISetViaBuilder() {
        Optional<String> profile = Optional.of("myProfile");
        Optional<URI> profileUri = Optional.of(URI.create("http://example.com/profile"));

        MappedType mt = MappedType.builder()
                .withProfile(profile)
                .withProfileURI(profileUri)
                .build();

        assertEquals(profile, mt.getProfile());
        assertEquals(profileUri, mt.getProfileURI());
    }

    @Test
    public void testTypeCodeAndTypeCodeURISetViaBuilder() {
        Optional<String> typeCode = Optional.of("myCode");
        Optional<URI> typeCodeUri = Optional.of(URI.create("http://example.com/typecode"));

        MappedType mt = MappedType.builder()
                .withTypeCode(typeCode)
                .withTypeCodeURI(typeCodeUri)
                .build();

        assertEquals(typeCode, mt.getTypeCode());
        assertEquals(typeCodeUri, mt.getTypeCodeURI());
    }

    @Test
    public void testPreferredTypeOnly() {
        TypeName preferred = TypeName.get(String.class);

        MappedType mt = MappedType.builder()
                .withPreferredType(Optional.of(preferred))
                .build();

        assertTrue(mt.getPreferredType().isPresent());
        assertEquals(preferred, mt.getPreferredType().get());

        // framework type is empty
        assertFalse(mt.getFrameworkType().isPresent());

        // getType() must return the preferred type
        Optional<TypeName> type = mt.getType();
        assertTrue(type.isPresent());
        assertSame(preferred, type.get());
    }

    @Test
    public void testFrameworkTypeOnly() {
        TypeName framework = TypeName.get(Integer.class);

        MappedType mt = MappedType.builder()
                .withFrameworkType(Optional.of(framework))
                .build();

        assertFalse(mt.getPreferredType().isPresent());
        assertTrue(mt.getFrameworkType().isPresent());
        assertEquals(framework, mt.getFrameworkType().get());

        // getType() must return the framework type because preferred is absent
        Optional<TypeName> type = mt.getType();
        assertTrue(type.isPresent());
        assertSame(framework, type.get());
    }

    @Test
    public void testPreferredOverridesFramework() {
        TypeName preferred = TypeName.get(String.class);
        TypeName framework = TypeName.get(Integer.class);

        MappedType mt = MappedType.builder()
                .withPreferredType(Optional.of(preferred))
                .withFrameworkType(Optional.of(framework))
                .build();

        // both optionals are present
        assertTrue(mt.getPreferredType().isPresent());
        assertTrue(mt.getFrameworkType().isPresent());

        // getType() must return the preferred type, not the framework type
        Optional<TypeName> type = mt.getType();
        assertTrue(type.isPresent());
        assertSame(preferred, type.get());
        assertNotSame(framework, type.get());
    }

    @Test
    public void testGetTypeWhenBothAbsent() {
        MappedType mt = MappedType.builder().build();

        assertFalse(mt.getPreferredType().isPresent());
        assertFalse(mt.getFrameworkType().isPresent());
        assertFalse(mt.getType().isPresent());
    }

    @Test
    public void testBuilderAllowsPartialPopulation() {
        // Only set profile and preferred type; leave everything else default
        TypeName preferred = TypeName.get(Double.class);
        Optional<String> profile = Optional.of("partialProfile");

        MappedType mt = MappedType.builder()
                .withProfile(profile)
                .withPreferredType(Optional.of(preferred))
                .build();

        assertEquals(profile, mt.getProfile());
        assertTrue(mt.getPreferredType().isPresent());
        assertEquals(preferred, mt.getPreferredType().get());

        // The rest should be empty
        assertFalse(mt.getProfileURI().isPresent());
        assertFalse(mt.getTypeCode().isPresent());
        assertFalse(mt.getTypeCodeURI().isPresent());
        assertFalse(mt.getFrameworkType().isPresent());
    }

    @Test
    public void testEqualityAndHashCodeGeneratedByLombok() {
        MappedType a = MappedType.builder()
                .withProfile(Optional.of("p"))
                .withPreferredType(Optional.of(TypeName.get(String.class)))
                .build();

        MappedType b = MappedType.builder()
                .withProfile(Optional.of("p"))
                .withPreferredType(Optional.of(TypeName.get(String.class)))
                .build();

        MappedType c = MappedType.builder()
                .withProfile(Optional.of("different"))
                .build();

        // a and b have identical state → should be equal and have same hash code
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // c differs → not equal
        assertNotEquals(a, c);
    }
}
