package the.name.space.fhlintstone.demo;

/**
 * Demonstrates the usage of the implementations generated with Fhlintstone.
 */
public class FhlintstoneDemo {

	/**
	 * Program entry point.
	 *
	 * @param args command line arguments (not used)
	 */
	public static void main(String[] args) {

		final var color = NamedColors.ANTIQUE_WHITE;
		System.out.println(color.toCode());
		System.out.println(color.getDisplay());

	}

}
