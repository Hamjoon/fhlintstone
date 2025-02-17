package the.name.space.fhlintstone.accessors.codesystem;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;

/**
 * Implementation of {@link IConceptDefinitionComponentAccessor} for FHIR
 * version R4B. i.e. wrapping {@link ConceptDefinitionComponent}.
 */
public class ConceptDefinitionComponentAccessorR4B implements IConceptDefinitionComponentAccessor {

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
}
