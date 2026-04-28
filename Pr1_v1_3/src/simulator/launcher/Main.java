package simulator.launcher;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.json.JSONObject;
import org.json.JSONTokener;

import simulator.control.Controller;
import simulator.factories.Builder;
import simulator.factories.BuilderBasedFactory;
import simulator.factories.DefaultRegionBuilder;
import simulator.factories.DynamicSupplyRegionBuilder;
import simulator.factories.Factory;
import simulator.factories.SelectClosestBuilder;
import simulator.factories.SelectFirstBuilder;
import simulator.factories.SelectYoungestBuilder;
import simulator.factories.SheepBuilder;
import simulator.factories.WolfBuilder;
import simulator.misc.Utils;
import simulator.model.Animal;
import simulator.model.Region;
import simulator.model.SelectionStrategy;
import simulator.model.Simulator;
import simulator.view.MainWindow;

public class Main {

	private enum ExecMode {
		BATCH("batch", "Batch mode"), GUI("gui", "Graphical User Interface mode");

		private String tag;
		private String desc;

		private ExecMode(String modeTag, String modeDesc) {
			tag = modeTag;
			desc = modeDesc;
		}

		public String getTag() {
			return tag;
		}

		public String getDesc() {
			return desc;
		}
	}

	private final static Double DEFAULT_TIME = 10.0;
	private final static Double DEFAULT_DELTA_TIME = 0.03;

	private static Double time = null;
	private static String inFile = null;
	public static Double deltaTime = null;
	private static String outFile = null;
	private static boolean simpleViewer = false;

	private static ExecMode mode;
	private static ExecMode defaultMode = ExecMode.GUI;

	public static Factory<Animal> animalsFactory;
	public static Factory<Region> regionsFactory;

	private static void parseArgs(String[] args) {

		Options cmdLineOptions = buildOptions();

		CommandLineParser parser = new DefaultParser();
		try {
			CommandLine line = parser.parse(cmdLineOptions, args);
			parseHelpOption(line, cmdLineOptions);
			parseExecutionModeOption(line);
			parseInFileOption(line);
			parseTimeOption(line);
			parseDeltaTimeOption(line);
			parseOutFileOption(line);
			parseSimpleViewerOption(line);


			String[] remaining = line.getArgs();
			if (remaining.length > 0) {
				String error = "Illegal arguments:";
				for (String o : remaining)
					error += (" " + o);
				throw new ParseException(error);
			}

		} catch (ParseException e) {
			System.err.println(e.getLocalizedMessage());
			System.exit(1);
		}
	}

	private static Options buildOptions() {
		Options cmdLineOptions = new Options();

		// delta time
		cmdLineOptions.addOption(Option.builder("dt").longOpt("delta-time").hasArg()
				.desc("A double representing actual time, in seconds, per simulation step. Default value: "
						+ DEFAULT_DELTA_TIME + ".")
				.build());

		// help
		cmdLineOptions.addOption(Option.builder("h").longOpt("help").desc("Print this message.").build());

		// input file
		cmdLineOptions.addOption(Option.builder("i").longOpt("input").hasArg().desc("A configuration file.").build());

		// mode
		String modeValues = "";
		for (ExecMode m : ExecMode.values()) {
			if (modeValues.length() > 0) {
				modeValues = modeValues + ", ";
			}
			modeValues = modeValues + "'" + m.getTag() + "' (" + m.getDesc() + ")";
		}

		cmdLineOptions.addOption(Option.builder("m").longOpt("mode").hasArg().desc(
				"Execution Mode. Possible values: " + modeValues + ". Default value: '" + defaultMode.getTag() + "'.")
				.build());

		// output file
		cmdLineOptions.addOption(Option.builder("o").longOpt("output").hasArg()
				.desc("A file where output is written (only for BATCH mode).").build());

		// simple viewer
		cmdLineOptions.addOption(
				Option.builder("sv").longOpt("simple-viewer").desc("Show the viewer window in console mode.").build());

		// steps
		cmdLineOptions.addOption(Option.builder("t").longOpt("time").hasArg()
				.desc("A real number representing the total simulation time in seconds. Default value: " + DEFAULT_TIME
						+ ". (only for BATCH mode).")
				.build());

		return cmdLineOptions;
	}

	private static void parseHelpOption(CommandLine line, Options cmdLineOptions) {
		if (line.hasOption("h")) {
			HelpFormatter formatter = new HelpFormatter();
			formatter.printHelp(Main.class.getCanonicalName(), cmdLineOptions, true);
			System.exit(0);
		}
	}

	private static void parseInFileOption(CommandLine line) throws ParseException {
		inFile = line.getOptionValue("i");
		if (mode == ExecMode.BATCH && inFile == null) {
			throw new ParseException("In batch mode an input configuration file is required");
		}
	}

	private static void parseTimeOption(CommandLine line) throws ParseException {
		String t = line.getOptionValue("t", DEFAULT_TIME.toString());
		try {
			if (mode == ExecMode.BATCH && t == null) 
				time = DEFAULT_TIME;
			else {
				time = Double.parseDouble(t);
				assert (time >= 0);
			}			
		} catch (Exception e) {
			throw new ParseException("Invalid value for time: " + t);
		}
	}

	private static void parseSimpleViewerOption(CommandLine line) {
		simpleViewer = line.hasOption("sv");
	}

	private static void parseOutFileOption(CommandLine line) throws ParseException {
		outFile = line.getOptionValue("o");
		if (mode == ExecMode.BATCH && outFile == null) {
			throw new ParseException("In batch mode an output configuration file is required");
		}

	}

	private static void parseDeltaTimeOption(CommandLine line) throws ParseException {
		String dt = line.getOptionValue("dt", DEFAULT_DELTA_TIME.toString());
		try {
			if (mode == ExecMode.BATCH && dt == null) 
				deltaTime = DEFAULT_DELTA_TIME;
			else {
				deltaTime = Double.parseDouble(dt);
				assert (deltaTime > 0);
			}
			
			
		} catch (Exception e) {
			throw new ParseException("Invalid value for delta time: " + dt);
		}

	}

	private static void parseExecutionModeOption(CommandLine line) throws ParseException {
		String mod = line.getOptionValue("m", defaultMode.getTag());
		for (ExecMode m : ExecMode.values()) {
			if (mod.equals(m.getTag())) {
				mode = m;
				break;
			}
		}
		if (mode == null) {
			mode = defaultMode;
		}
	}

	private static void initFactories() {
		List<Builder<SelectionStrategy>> selectionStrategyBuilders = new ArrayList<>();
		selectionStrategyBuilders.add(new SelectFirstBuilder());
		selectionStrategyBuilders.add(new SelectClosestBuilder());
		selectionStrategyBuilders.add(new SelectYoungestBuilder());
		Factory<SelectionStrategy> selectionStrategyFactory = new BuilderBasedFactory<SelectionStrategy>(
				selectionStrategyBuilders);

		List<Builder<Animal>> animalsBuilders = new ArrayList<>();
		animalsBuilders.add(new SheepBuilder(selectionStrategyFactory));
		animalsBuilders.add(new WolfBuilder(selectionStrategyFactory));
		animalsFactory = new BuilderBasedFactory<Animal>(animalsBuilders);

		List<Builder<Region>> regionsBuilders = new ArrayList<>();
		regionsBuilders.add(new DefaultRegionBuilder());
		regionsBuilders.add(new DynamicSupplyRegionBuilder());
		regionsFactory = new BuilderBasedFactory<Region>(regionsBuilders);
	}

	private static JSONObject loadJSONFile(InputStream in) {
		return new JSONObject(new JSONTokener(in));
	}

	private static void startBatchMode() throws Exception {
		InputStream is = new FileInputStream(new File(inFile));
		JSONObject conf = loadJSONFile(is);

		int width = conf.getInt("width");
		int height = conf.getInt("height");
		int cols = conf.getInt("cols");
		int rows = conf.getInt("rows");

		Simulator sim = new Simulator(cols, rows, width, height, animalsFactory, regionsFactory);
		Controller con = new Controller(sim);
		con.loadData(conf);

		OutputStream os = outFile != null ? new FileOutputStream(new File(outFile)) : System.out;

		con.run(time, deltaTime, simpleViewer, os);

		if (os != System.out)
			os.close();
	}

	private static void startGUIMode() throws Exception {
		Simulator sim;
		Controller con;

		if (inFile != null) {
			InputStream is = new FileInputStream(new File(inFile));
			JSONObject conf = loadJSONFile(is);
			sim = new Simulator(conf.getInt("cols"), conf.getInt("rows"), conf.getInt("width"), conf.getInt("height"),
					animalsFactory, regionsFactory);
			con = new Controller(sim);
			con.loadData(conf);
		} else {
			// valores por defecto
			sim = new Simulator(20, 15, 800, 600, animalsFactory, regionsFactory);
			con = new Controller(sim);
		}

		SwingUtilities.invokeAndWait(() -> new MainWindow(con));
	}

	private static void start(String[] args) throws Exception {
		initFactories();
		parseArgs(args);
		switch (mode) {
		case BATCH:
			startBatchMode();
			break;
		case GUI:
			startGUIMode();
			break;
		}
	}

	public static void main(String[] args) {
		Utils.RAND.setSeed(2147483647l);
		try {
			start(args);
		} catch (Exception e) {
			System.err.println("Something went wrong ...");
			System.err.println();
			e.printStackTrace();
		}
	}
}
