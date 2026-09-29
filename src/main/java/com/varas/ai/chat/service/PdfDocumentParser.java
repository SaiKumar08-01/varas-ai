package com.varas.ai.chat.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.varas.ai.chat.dto.ParsedDocument;
import com.varas.ai.chat.dto.ParsedPage;
import com.varas.ai.common.exception.DocumentParsingException;

@Component
public class PdfDocumentParser implements DocumentParser {

	public String extractText(MultipartFile file) throws IOException {

		try (PDDocument document = Loader.loadPDF(file.getBytes())) {
			PDFTextStripper textStripper = new PDFTextStripper();
			return textStripper.getText(document);
		}
	}

	@Override
	public ParsedDocument parse(Path filePath) {

		try (PDDocument document = Loader.loadPDF(filePath.toFile())) {

			PDFTextStripper textStripper = new PDFTextStripper();

			List<ParsedPage> pages = new ArrayList<>();

			int totalPages = document.getNumberOfPages();

			for (int page = 1; page <= totalPages; page++) {

				textStripper.setStartPage(page);
				textStripper.setEndPage(page);

				String text = textStripper.getText(document);

				if (text == null) {
					text = "";
				}

				pages.add(new ParsedPage(page, text));
			}

			return new ParsedDocument(filePath.getFileName().toString(), "application/pdf", pages);

		} catch (IOException e) {

			throw new DocumentParsingException("Failed to parse PDF: " + filePath.getFileName(), e);
		}
	}

	@Override
	public boolean supports(String contentType) {
		return MediaType.APPLICATION_PDF_VALUE.equals(contentType);
	}

}
