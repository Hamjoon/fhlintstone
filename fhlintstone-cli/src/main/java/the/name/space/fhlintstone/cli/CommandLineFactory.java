package the.name.space.fhlintstone.cli;

import org.eclipse.sisu.space.SpaceModule;
import org.eclipse.sisu.space.URLClassSpace;
import org.eclipse.sisu.wire.WireModule;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.inject.ConfigurationException;
import com.google.inject.Guice;
import com.google.inject.Injector;

import picocli.CommandLine;
import picocli.CommandLine.IFactory;

/**
 * Factory to create objects via dependency injection.
 */
public class CommandLineFactory implements IFactory {

	final XLogger logger = XLoggerFactory.getXLogger(CommandLineFactory.class);

	private final Injector injector;

	/**
	 * Default constructor.
	 */
	public CommandLineFactory() {
		this.injector = Guice.createInjector(
				new WireModule(
						new SpaceModule(
								new URLClassSpace(getClass().getClassLoader()), SpaceModule.GLOBAL_INDEX, true)));
	}

	@Override
	public <K> K create(Class<K> aClass) throws Exception {
		try {
			return this.injector.getInstance(aClass);
		} catch (final ConfigurationException ex) {
			return CommandLine.defaultFactory().create(aClass);
		}
	}

}
