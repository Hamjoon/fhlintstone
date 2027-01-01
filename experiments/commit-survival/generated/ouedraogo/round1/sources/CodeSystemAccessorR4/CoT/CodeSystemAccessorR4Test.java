package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link CodeSystemAccessorR4}.
 */
public class CodeSystemAccessorR4Test {

  private static final String NAME = "TestCodeSystem";
  private static final String URL = "http://example.org/CodeSystem/test";
  private static final String DESCRIPTION = "A code system used for testing";

  private TestAccessorCache cache;
  private CodeSystem codeSystem;
  private CodeSystemAccessorR4 accessor;

  @Before
  public void setUp() {
    cache = new TestAccessorCache();
    codeSystem = new CodeSystem();
    accessor = new CodeSystemAccessorR4(cache, codeSystem);
  }

  // ------------------------------------------------------------------ constructor

  @Test
  public void constructorCreatesAccessorForTheGivenCodeSystem() {
    assertNotNull(accessor);
    assertTrue(accessor instanceof ICodeSystemAccessor);
    assertTrue(accessor instanceof IMetadataResourceAccessor);
    assertTrue(accessor instanceof MetadataResourceAccessorR4);
  }

  @Test
  public void constructorWrapsTheVerySameCodeSystemInstance() {
    // no defensive copy: changes on the wrapped model have to be visible
    CodeSystem cs = new CodeSystem();
    CodeSystemAccessorR4 a = new CodeSystemAccessorR4(cache, cs);

    cs.setName("SetLater");

    assertEquals(Optional.of("SetLater"), a.getName());
  }

  // -------------------------------------------------------------------- getName()

  @Test
  public void getNameReturnsNameWhenItIsSet() {
    codeSystem.setName(NAME);

    Optional<String> result = accessor.getName();

    assertTrue(result.isPresent());
    assertEquals(NAME, result.get());
  }

  @Test
  public void getNameReturnsEmptyOptionalWhenNameIsNotSet() {
    assertFalse(codeSystem.hasName());

    Optional<String> result = accessor.getName();

    assertFalse(result.isPresent());
    assertEquals(Optional.empty(), result);
  }

  @Test
  public void getNameReturnsEmptyOptionalWhenNameIsResetToNull() {
    codeSystem.setName(NAME);
    codeSystem.setName(null);

    assertEquals(Optional.empty(), accessor.getName());
  }

  @Test
  public void getNameReturnsValueConsistingOnlyOfWhitespace() {
    codeSystem.setName(" ");

    Optional<String> result = accessor.getName();

    assertTrue(result.isPresent());
    assertEquals(" ", result.get());
  }

  @Test
  public void getNameMirrorsModelSemanticsForEmptyName() {
    codeSystem.setName("");

    Optional<String> result = accessor.getName();

    // whatever HAPI's hasName() does with an empty string, the accessor must mirror it
    if (result.isPresent()) {
      assertEquals("", result.get());
    } else {
      assertFalse(codeSystem.hasName());
    }
  }

  // -------------------------------------------------------------------- getUrl()

  @Test
  public void getUrlReturnsUrlWhenItIsSet() {
    codeSystem.setUrl(URL);

    Optional<String> result = accessor.getUrl();

    assertTrue(result.isPresent());
    assertEquals(URL, result.get());
  }

  @Test
  public void getUrlReturnsEmptyOptionalWhenUrlIsNotSet() {
    assertFalse(codeSystem.hasUrl());

    Optional<String> result = accessor.getUrl();

    assertFalse(result.isPresent());
    assertEquals(Optional.empty(), result);
  }

  @Test
  public void getUrlIsIndependentOfNameAndDescription() {
    codeSystem.setName(NAME);
    codeSystem.setDescription(DESCRIPTION);
    assertFalse(codeSystem.hasUrl());

    assertFalse(accessor.getUrl().isPresent());
  }

  @Test
  public void getUrlReturnsEmptyOptionalWhenUrlIsResetToNull() {
    codeSystem.setUrl(URL);
    codeSystem.setUrl(null);

    assertEquals(Optional.empty(), accessor.getUrl());
  }

  // ------------------------------------------------------------- getDescription()

  @Test
  public void getDescriptionReturnsDescriptionWhenItIsSet() {
    codeSystem.setDescription(DESCRIPTION);

    Optional<String> result = accessor.getDescription();

    assertTrue(result.isPresent());
    assertEquals(DESCRIPTION, result.get());
  }

  @Test
  public void getDescriptionReturnsEmptyOptionalWhenDescriptionIsNotSet() {
    assertFalse(codeSystem.hasDescription());

    Optional<String> result = accessor.getDescription();

    assertFalse(result.isPresent());
    assertEquals(Optional.empty(), result);
  }

  @Test
  public void getDescriptionIsIndependentOfNameAndUrl() {
    codeSystem.setName(NAME);
    codeSystem.setUrl(URL);
    assertFalse(codeSystem.hasDescription());

    assertFalse(accessor.getDescription().isPresent());
  }

  @Test
  public void allPropertiesAreReportedIndependentlyWhenAllAreSet() {
    codeSystem.setName(NAME);
    codeSystem.setUrl(URL);
    codeSystem.setDescription(DESCRIPTION);

    assertEquals(Optional.of(NAME), accessor.getName());
    assertEquals(Optional.of(URL), accessor.getUrl());
    assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
  }

  @Test
  public void propertyAccessorsDoNotUseTheCache() {
    codeSystem.setName(NAME);
    codeSystem.setUrl(URL);
    codeSystem.setDescription(DESCRIPTION);

    accessor.getName();
    accessor.getUrl();
    accessor.getDescription();
    accessor.getConcept();

    assertEquals(0, cache.getTypedRequestCount());
    assertEquals(0, cache.getPlainRequestCount());
  }

  // ----------------------------------------------------------------- getConcept()

  @Test
  public void getConceptReturnsEmptyListWhenCodeSystemHasNoConcepts() {
    ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

    assertNotNull(concepts);
    assertTrue(concepts.isEmpty());
    assertEquals(0, concepts.size());
  }

  @Test
  public void getConceptDoesNotUseTheCacheWhenCodeSystemHasNoConcepts() {
    accessor.getConcept();

    assertEquals(0, cache.getTypedRequestCount());
    assertEquals(0, cache.getPlainRequestCount());
  }

  @Test
  public void getConceptReturnsOneAccessorPerConcept() {
    codeSystem.addConcept().setCode("c1").setDisplay("Concept 1");
    codeSystem.addConcept().setCode("c2").setDisplay("Concept 2");

    ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

    assertEquals(2, concepts.size());
    for (IConceptDefinitionComponentAccessor concept : concepts) {
      assertNotNull(concept);
    }
    assertEquals(2, cache.getTypedRequestCount());
  }

  @Test
  public void getConceptAsksCacheForConceptDefinitionComponentAccessors() {
    codeSystem.addConcept().setCode("c1");
    codeSystem.addConcept().setCode("c2");

    accessor.getConcept();

    assertEquals(
        Arrays.asList(IConceptDefinitionComponentAccessor.class, IConceptDefinitionComponentAccessor.class),
        cache.getRequestedTypes());
  }

  @Test
  public void getConceptPassesModelComponentsToTheCacheInOrder() {
    CodeSystem.ConceptDefinitionComponent first = codeSystem.addConcept().setCode("first");
    CodeSystem.ConceptDefinitionComponent second = codeSystem.addConcept().setCode("second");

    accessor.getConcept();

    List<Object> requests = cache.getTypedRequests();
    assertEquals(2, requests.size());
    assertSame(first, requests.get(0));
    assertSame(second, requests.get(1));
  }

  @Test
  public void getConceptReturnsTheAccessorsProvidedByTheCache() {
    codeSystem.addConcept().setCode("c1");

    ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

    assertEquals(1, concepts.size());
    assertSame(cache.getCreatedAccessors().get(0), concepts.get(0));
  }

  @Test
  public void getConceptReflectsConceptsAddedAfterConstruction() {
    assertEquals(0, accessor.getConcept().size());

    codeSystem.addConcept().setCode("late");

    ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
    assertEquals(1, concepts.size());
    assertNotNull(concepts.get(0));
  }

  @Test
  public void getConceptRecomputesOnEveryCall() {
    codeSystem.addConcept().setCode("c1");

    ImmutableList<IConceptDefinitionComponentAccessor> first = accessor.getConcept();
    ImmutableList<IConceptDefinitionComponentAccessor> second = accessor.getConcept();

    assertEquals(1, first.size());
    assertEquals(1, second.size());
    assertEquals(2, cache.getTypedRequestCount());
  }

  @Test(expected = UnsupportedOperationException.class)
  public void getConceptResultIsImmutable() {
    codeSystem.addConcept().setCode("c1");

    accessor.getConcept().add(Mockito.mock(IConceptDefinitionComponentAccessor.class));
  }

  // ------------------------------------------------- inherited behaviour (smoke)

  @Test
  public void inheritedGetIdReturnsIdOfTheWrappedCodeSystem() {
    codeSystem.setId("code-system-id");

    Optional<String> id = accessor.getId();

    assertTrue(id.isPresent());
    assertEquals("code-system-id", id.get());
  }

  @Test
  public void inheritedToStringDoesNotThrow() {
    assertNotNull(String.valueOf(accessor));
  }

  @Test
  public void equalsIsReflexiveAndRejectsForeignObjects() {
    assertEquals(accessor, accessor);
    assertNotEquals(accessor, null);
    assertNotEquals(accessor, new Object());
    assertNotEquals(accessor, "not an accessor");
  }

  // ------------------------------------------------------------------- test cache

  /**
   * Minimal hand written {@link IAccessorCache} implementation. It records every request and
   * answers typed requests with a mock of the requested accessor type, because
   * {@link IConceptDefinitionComponentAccessor} extends interfaces that are not part of the class
   * under test.
   */
  private static class TestAccessorCache implements IAccessorCache {

    private final List<Object> typedRequests = new ArrayList<>();
    private final List<Class<?>> requestedTypes = new ArrayList<>();
    private final List<IAccessor> createdAccessors = new ArrayList<>();
    private final List<Object> plainRequests = new ArrayList<>();

    @Override
    public IAccessor getAccessor(Object modelObject) {
      plainRequests.add(modelObject);
      return null;
    }

    @Override
    public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
      typedRequests.add(modelObject);
      requestedTypes.add(accessorType);
      T created = Mockito.mock(accessorType);
      createdAccessors.add(created);
      return created;
    }

    List<Object> getTypedRequests() {
      return typedRequests;
    }

    List<Class<?>> getRequestedTypes() {
      return requestedTypes;
    }

    List<IAccessor> getCreatedAccessors() {
      return createdAccessors;
    }

    int getTypedRequestCount() {
      return typedRequests.size();
    }

    int getPlainRequestCount() {
      return plainRequests.size();
    }
  }
}
