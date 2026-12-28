package kz.tomes;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/** config/ancienttomes.properties */
public final class Config {
	/** На сколько уровней можно превысить обычный максимум (0 = нельзя). */
	public static int maxOverLevel = 3;
	/** Стоимость в уровнях опыта, когда результат выше обычного максимума. */
	public static int overLevelCost = 30;
	/** Стоимость, когда результат не выше обычного максимума. */
	public static int normalCost = 10;

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("ancienttomes.properties");
		Properties p = new Properties();

		try {
			if (Files.exists(path)) {
				try (Reader r = Files.newBufferedReader(path)) {
					p.load(r);
				}
			}

			maxOverLevel = read(p, "maxOverLevel", maxOverLevel, 0, 100);
			overLevelCost = read(p, "overLevelCost", overLevelCost, 1, 1000);
			normalCost = read(p, "normalCost", normalCost, 1, 1000);

			try (Writer w = Files.newBufferedWriter(path)) {
				p.store(w, "Ancient Tomes");
			}
		} catch (IOException e) {
			AncientTomes.LOGGER.warn("Cannot read or write {}", path, e);
		}
	}

	private static int read(Properties p, String key, int def, int min, int max) {
		int value = def;

		try {
			value = Integer.parseInt(p.getProperty(key, Integer.toString(def)).trim());
		} catch (NumberFormatException e) {
			AncientTomes.LOGGER.warn("Bad number for {}, using {}", key, def);
		}

		value = Math.max(min, Math.min(max, value));
		p.setProperty(key, Integer.toString(value));
		return value;
	}
}
