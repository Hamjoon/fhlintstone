package the.name.space.fhlintstone.accessors.codesystem;

import java.util.Objects;
import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;

/**
 * Implementation of {@link IConceptDefinitionComponentAccessor} for FHIR
 * version R4B. i.e. wrapping {@link ConceptDefinitionComponent}.
 */
public final class ConceptDefinitionComponentAccessorR4B implements IConceptDefinitionComponentAccessor {

	private final ConceptDefinitionComponent concept;

	/**
	 * Creates a new wrapper.
	 *
	 * @param concept the concept to wrap
	 */
	public ConceptDefinitionComponentAccessorR4B(ConceptDefinitionComponent concept) {
		this.concept = concept;
	}

	@Override
	public Optional<String> getDisplay() {
		if (this.concept.hasDisplay()) {
			return Optional.of(this.concept.getDisplay());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getCode() {
		if (this.concept.hasCode()) {
			return Optional.of(this.concept.getCode());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public String toString() {
		return this.concept.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.concept);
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
		final ConceptDefinitionComponentAccessorR4B other = (ConceptDefinitionComponentAccessorR4B) obj;
		return Objects.equals(this.concept, other.concept);
	}
}
