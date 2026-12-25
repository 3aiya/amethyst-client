package com.amethystclient.macro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The saved macros, as config/amethystclient/macros.json. */
public final class MacroStore {
	public static final int MAX_MACROS = 64;

	private static final Logger LOGGER = LoggerFactory.getLogger("AmethystClient/Macros");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("amethystclient").resolve("macros.json");

	private static List<Macro> macros;

	private static final class Data {
		List<Macro> macros = new ArrayList<>();
	}

	private MacroStore() {
	}

	/** The live list; edit it, then call {@link #save()}. */
	public static List<Macro> all() {
		if (macros == null) {
			macros = load();
		}
		return macros;
	}

	private static List<Macro> load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				Data data = GSON.fromJson(reader, Data.class);
				if (data != null && data.macros != null) {
					List<Macro> list = new ArrayList<>(data.macros);
					list.removeIf(macro -> macro == null);
					for (Macro macro : list) {
						if (macro.name == null) {
							macro.name = "";
						}
						if (macro.text == null) {
							macro.text = "";
						}
					}
					return list;
				}
			} catch (IOException | RuntimeException e) {
				LOGGER.warn("Couldn't read {}, starting with no macros", FILE, e);
			}
		}
		return new ArrayList<>();
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Data data = new Data();
			data.macros = all();
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(data, writer);
			}
		} catch (IOException e) {
			LOGGER.warn("Couldn't save {}", FILE, e);
		}
	}
}
