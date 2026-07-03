package com.thwait.financials.ingest;

import com.thwait.financials.ingest.service.CsvIngestService;
import com.thwait.financials.ingest.config.AccountMappingProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.util.Map;
import java.util.prefs.Preferences;

@SpringBootApplication
@RequiredArgsConstructor
public class IngestApplication implements CommandLineRunner {

	private final CsvIngestService csvIngestService;
	private final AccountMappingProperties accountMappingProperties;
	private final Preferences prefs = Preferences.userNodeForPackage(IngestApplication.class);
	private static final String LAST_DIR_KEY = "lastIngestDir";

	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "false");
		SpringApplication.run(IngestApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Select Chase CSV to ingest");
		chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));

		String lastDir = prefs.get(LAST_DIR_KEY, System.getProperty("user.home"));
		chooser.setCurrentDirectory(new File(lastDir));

		int result = chooser.showOpenDialog(null);
		if (result != JFileChooser.APPROVE_OPTION) {
			System.out.println("No file selected, exiting.");
			return;
		}

		File selected = chooser.getSelectedFile();
		prefs.put(LAST_DIR_KEY, selected.getParent());

		String accountSource = determineAccountSource(selected.getName());
		csvIngestService.ingest(selected, accountSource);
	}

	private String determineAccountSource(String filename) {
		String lower = filename.toLowerCase();

		return accountMappingProperties.getMappings().entrySet().stream()
				.filter(entry -> lower.contains(entry.getKey().toLowerCase()))
				.map(Map.Entry::getValue)
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException(
						"Could not determine account source from filename: " + filename));
	}
}
