package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Narrative;
import org.hl7.fhir.r5.model.Patient;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link BaseAccessorR5}.
 *
 * <p>The accessor cache is provided by a hand written test double, because library
 * abstractions must neither be mocked nor subclassed for these tests.</p>
 */
public class BaseAccessorR5Test {

  private RecordingAccessorCache cache;

  @Before
  public void setUp() {
    this.cache = new RecordingAccessorCache();
  }

  // ------------------------------------------------------------------ constructor

  @Test
  public void constructorExposesTheWrappedBaseThroughAllItsInterfaces() {
    final Patient patient = new Patient();

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, patient);

    assertThat(accessor, is(notNullValue()));
    assertThat(accessor, instanceOf(BaseAccessorR5.class));
    assertThat(accessor, instanceOf(IBaseAccessor.class));
    assertThat(accessor, instanceOf(Accessor.class));
    assertThat(accessor, instanceOf(IAccessor.class));
  }

  // -------------------------------------------------------------------- toString

  @Test
  public void toStringReturnsTheRepresentationOfTheWrappedBase() {
    final Patient patient = new Patient();
    patient.addName().setFamily("Smith");

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, patient);

    assertThat(accessor.toString(), is(notNullValue()));
    assertThat(accessor.toString(), is(patient.toString()));
  }

  @Test
  public void toStringWorksForEveryKindOfFhirBase() {
    final Narrative narrative = new Narrative();

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, narrative);

    assertThat(accessor.toString(), is(narrative.toString()));
  }

  // -------------------------------------------------------------------- children

  @Test
  public void childrenWrapsEveryChildOfTheWrappedBase() {
    final Patient patient = new Patient();
    patient.addName().setFamily("Smith");

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, patient);

    final ImmutableList<IPropertyAccessor> children = accessor.children();

    assertThat(children, is(notNullValue()));
    // nothing may be added to or dropped from the child list
    assertThat(children, hasSize(patient.children().size()));
    // exactly one cache lookup per FHIR child
    assertThat(this.cache.callCount(), is(children.size()));
    for (final Object requested : this.cache.requestedObjects()) {
      assertThat(requested, instanceOf(Base.class));
    }
    // the returned accessors are the ones the cache handed out, in order
    for (int i = 0; i < children.size(); i++) {
      assertThat(children.get(i), is(sameInstance(this.cache.handedOutAt(i))));
    }
  }

  @Test
  public void childrenOfABaseWithoutChildrenIsEmpty() {
    final Patient patient = new Patient();

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, patient);

    final ImmutableList<IPropertyAccessor> children = accessor.children();

    assertThat(children, is(notNullValue()));
    assertThat(children, hasSize(0));
    assertThat(this.cache.callCount(), is(0));
  }

  @Test
  public void childrenReturnsAnImmutableList() {
    final Patient patient = new Patient();
    patient.addName().setFamily("Smith");

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, patient);

    final ImmutableList<IPropertyAccessor> children = accessor.children();

    try {
      children.add(new StubPropertyAccessor("extra"));
      fail("Expected the returned child list to be immutable");
    } catch (final UnsupportedOperationException expected) {
      // Guava's ImmutableList rejects modifications
    }
  }

  // --------------------------------------------------------------- getChildByName

  @Test
  public void getChildByNameWrapsTheMatchingChild() {
    final Patient patient = new Patient();
    patient.addName().setFamily("Smith");

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, patient);

    final Optional<IPropertyAccessor> result = accessor.getChildByName("name");

    assertTrue("An existing FHIR child must be wrapped", result.isPresent());
    assertThat(result.get(), is(sameInstance(this.cache.lastHandedOut())));
    assertThat(this.cache.callCount(), is(1));
    assertThat(this.cache.requestedObjects().get(0),
        is(sameInstance(patient.getChildByName("name"))));
  }

  @Test
  public void getChildByNameReturnsEmptyWhenThereIsNoSuchChild() {
    final Patient patient = new Patient();
    patient.addName().setFamily("Smith");

    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, patient);

    final Optional<IPropertyAccessor> result = accessor.getChildByName("thereIsNoSuchChild");

    assertFalse("An unknown child must not be wrapped", result.isPresent());
    assertThat(this.cache.callCount(), is(0));
  }

  // ------------------------------------------------------------------ error paths

  @Test
  public void toStringFailsWhenTheWrappedBaseIsMissing() {
    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, null);

    try {
      accessor.toString();
      fail("Expected a NullPointerException");
    } catch (final NullPointerException expected) {
      // the wrapper does not guard against a missing base
    }
  }

  @Test
  public void childrenFailsWhenTheWrappedBaseIsMissing() {
    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, null);

    try {
      accessor.children();
      fail("Expected a NullPointerException");
    } catch (final NullPointerException expected) {
      // the wrapper does not guard against a missing base
    }
  }

  @Test
  public void getChildByNameFailsWhenTheWrappedBaseIsMissing() {
    final BaseAccessorR5 accessor = new BaseAccessorR5(this.cache, null);

    try {
      accessor.getChildByName("name");
      fail("Expected a NullPointerException");
    } catch (final NullPointerException expected) {
      // the wrapper does not guard against a missing base
    }
  }

  // --------------------------------------------------------------- test doubles

  /**
   * Hand written {@link IAccessorCache} that records every lookup and hands out an
   * identifiable {@link IPropertyAccessor} for each requested model object.
   */
  private static final class RecordingAccessorCache implements IAccessorCache {

    private final List<Object> requestedObjects = new ArrayList<>();
    private final List<IAccessor> handedOut = new ArrayList<>();

    @Override
    public IAccessor getAccessor(final Object modelObject) {
      final StubPropertyAccessor accessor =
          new StubPropertyAccessor("child-" + this.requestedObjects.size());
      this.requestedObjects.add(modelObject);
      this.handedOut.add(accessor);
      return accessor;
    }

    @Override
    public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
      final T accessor = accessorType.cast(new StubPropertyAccessor("child-" + this.requestedObjects.size()));
      this.requestedObjects.add(modelObject);
      this.handedOut.add(accessor);
      return accessor;
    }

    private List<Object> requestedObjects() {
      return this.requestedObjects;
    }

    private int callCount() {
      return this.requestedObjects.size();
    }

    private IAccessor handedOutAt(final int index) {
      return this.handedOut.get(index);
    }

    private IAccessor lastHandedOut() {
      return this.handedOut.get(this.handedOut.size() - 1);
    }
  }

  /** Minimal {@link IPropertyAccessor} used as the value handed out by the cache. */
  private static final class StubPropertyAccessor implements IPropertyAccessor {

    private final String name;

    private StubPropertyAccessor(final String name) {
      this.name = name;
    }

    @Override
    public String getName() {
      return this.name;
    }

    @Override
    public String getTypeCode() {
      return "http://hl7.org/fhir/StructureDefinition/Patient";
    }

    @Override
    public String getDefinition() {
      return "";
    }

    @Override
    public int getMinCardinality() {
      return 0;
    }

    @Override
    public int getMaxCardinality() {
      return 1;
    }

    @Override
    public ImmutableList<IBaseAccessor> getValues() {
      return ImmutableList.of();
    }

    @Override
    public boolean hasValues() {
      return false;
    }

    @Override
    public boolean isList() {
      return false;
    }
  }
}
