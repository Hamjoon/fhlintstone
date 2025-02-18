package the.name.space.fhlintstone.accessors.valueset;

import java.util.Objects;
import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;

/**
 * Implementation of {@link IConceptReferenceComponentAccessor} for FHIR version
 * R4B. i.e. wrapping {@link ConceptReferenceComponent}.
 */
public final class ConceptReferenceComponentAccessorR4B implements IConceptReferenceComponentAccessor {

	private final ConceptReferenceComponent component;

	/**
	 * Creates a new wrapper.
	 *
	 * @param component the {@link ConceptReferenceComponent} to wrap
	 */
	public ConceptReferenceComponentAccessorR4B(ConceptReferenceComponent component) {
		super();
		this.component = component;
	}

	@Override
	public Optional<String> getCode() {
		if (this.component.hasCode()) {
			return Optional.of(this.component.getCode());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getDisplay() {
		if (this.component.hasDisplay()) {
			return Optional.of(this.component.getDisplay());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public String toString() {
		return this.component.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.component);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final ConceptReferenceComponentAccessorR4B other = (ConceptReferenceComponentAccessorR4B) obj;
		return Objects.equals(this.component, other.component);
	}
}
