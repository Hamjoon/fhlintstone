package the.name.space.fhlintstone.accessors.valueset;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;

/**
 * Implementation of {@link IConceptReferenceComponentAccessor} for FHIR version
 * R5. i.e. wrapping {@link ConceptReferenceComponent}.
 */
public class ConceptReferenceComponentAccessorR5 implements IConceptReferenceComponentAccessor {

	private final ConceptReferenceComponent component;

	/**
	 * Creates a new wrapper.
	 *
	 * @param component the {@link ConceptReferenceComponent} to wrap
	 */
	public ConceptReferenceComponentAccessorR5(ConceptReferenceComponent component) {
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
}
