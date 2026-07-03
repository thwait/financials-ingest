package com.thwait.financials.ingest;

import com.thwait.financials.ingest.service.CsvIngestService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

@SpringBootApplication
@RequiredArgsConstructor
public class IngestApplication implements CommandLineRunner {

	private final CsvIngestService csvIngestService;

	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "false");
		SpringApplication.run(IngestApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Select Chase CSV to ingest");
		chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));

		int result = chooser.showOpenDialog(null);
		if (result != JFileChooser.APPROVE_OPTION) {
			System.out.println("No file selected, exiting.");
			return;
		}

		File selected = chooser.getSelectedFile();
		String accountSource = determineAccountSource(selected.getName());
		csvIngestService.ingest(selected, accountSource);
	}

	private String determineAccountSource(String filename) {
		String lower = filename.toLowerCase();

		if (lower.contains("chase9102")) return "chase_freedom_unlimited";
		if (lower.contains("chase5564")) return "chase_prime_visa";

		throw new IllegalArgumentException("Could not determine account source from filename: " + filename);
	}
}
