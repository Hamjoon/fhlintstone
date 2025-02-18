package the.name.space.fhlintstone.accessors.valueset;

import java.util.Objects;

import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;

/**
 * Implementation of {@link IConceptSetFilterComponentAccessor} for FHIR version
 * R4B. i.e. wrapping {@link ConceptSetFilterComponent}.
 */
public final class ConceptSetFilterComponentAccessorR4B implements IConceptSetFilterComponentAccessor {

	private final ConceptSetFilterComponent component;

	/**
	 * Creates a new wrapper
	 *
	 * @param component the {@link ConceptSetFilterComponent} to wrap
	 */
	public ConceptSetFilterComponentAccessorR4B(ConceptSetFilterComponent component) {
		super();
		this.component = component;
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
		final ConceptSetFilterComponentAccessorR4B other = (ConceptSetFilterComponentAccessorR4B) obj;
		return Objects.equals(this.component, other.component);
	}
}
