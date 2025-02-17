package the.name.space.fhlintstone.accessors.valueset;

import org.hl7.fhir.r4.model.CanonicalType;

/**
 * Implementation of {@link ICanonicalTypeAccessor} for FHIR version R4. i.e.
 * wrapping {@link CanonicalType}.
 */
public class CanonicalTypeAccessorR4 extends ICanonicalTypeAccessor {

	private final CanonicalType type;

	/**
	 * Creates a new wrapper.
	 *
	 * @param type the {@link CanonicalType} to wrap
	 */
	public CanonicalTypeAccessorR4(CanonicalType type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return this.type.toString();
	}
}
