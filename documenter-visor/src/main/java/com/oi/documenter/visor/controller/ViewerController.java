package com.oi.documenter.visor.controller;


import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oi.documenter.visor.dto.ViewerDataDTO;
import com.oi.documenter.visor.service.DocumentService;

@RestController
@RequestMapping("/viewer")
public class ViewerController {

	private DocumentService documentService;
	
	public ViewerController(DocumentService documentService) {
		this.documentService = documentService;
	}

	@GetMapping("/{data}")
    public ResponseEntity<InputStreamResource> getDocument(@PathVariable String data) {
		ViewerDataDTO dataView = documentService.getViewerData(data, false);
		if(dataView != null) {
			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-Disposition", "inline; filename=" + dataView.getName());
			return ResponseEntity.ok()
								 .headers(headers)
								 .contentType(MediaType.APPLICATION_PDF)
								 .body( new InputStreamResource( dataView.getData() ) );
		}else {
			return ResponseEntity.notFound().build();
		}
    }

	@GetMapping("/health")
    public ResponseEntity<String> getString() {
		return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body("Ok");
	}
	
}
