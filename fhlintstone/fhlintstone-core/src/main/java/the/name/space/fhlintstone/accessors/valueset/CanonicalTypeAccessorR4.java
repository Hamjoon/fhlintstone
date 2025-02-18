package the.name.space.fhlintstone.accessors.valueset;

import java.util.Objects;

import org.hl7.fhir.r4.model.CanonicalType;

/**
 * Implementation of {@link ICanonicalTypeAccessor} for FHIR version R4. i.e.
 * wrapping {@link CanonicalType}.
 */
public final class CanonicalTypeAccessorR4 extends ICanonicalTypeAccessor {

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

	@Override
	public int hashCode() {
		return Objects.hash(this.type);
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
		final CanonicalTypeAccessorR4 other = (CanonicalTypeAccessorR4) obj;
		return Objects.equals(this.type, other.type);
	}
}
