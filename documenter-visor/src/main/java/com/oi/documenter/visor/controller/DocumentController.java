package com.oi.documenter.visor.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.oi.documenter.visor.dto.BranchReqDTO;
import com.oi.documenter.visor.dto.DocumentFindReqDTO;
import com.oi.documenter.visor.dto.FilterUserDTO;
import com.oi.documenter.visor.dto.UsersReqDTO;
import com.oi.documenter.visor.service.DocumentService;

@RestController
@RequestMapping("/document")
//@CrossOrigin(origins = "*")
//@CrossOrigin(
//			 //originPatterns = {"http://localhost:80"},
//			 origins = {"http://localhost:80"},
//			 methods = { RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
//			 allowedHeaders = {"Content-Type", "Authorization", "Access-Control-Allow-Origin"},
//			 allowCredentials = "true",
//			 maxAge = 3600)
public class DocumentController {
	
	private DocumentService documentService;

	public DocumentController(DocumentService documentService) {
		this.documentService = documentService;
	}

    @PostMapping("/filter")
    public ResponseEntity<?> getDocument(@RequestBody DocumentFindReqDTO req) {
    	return ResponseEntity.ok(documentService.findDocument(req));
    }

    @PostMapping("/branch-int")
    public ResponseEntity<?> getBranchInt(@RequestBody BranchReqDTO req) {
    	return ResponseEntity.ok(documentService.findBranchInt(req));
    }

    @PostMapping("/branch")
    public ResponseEntity<?> getBranch(@RequestBody BranchReqDTO req) {
    	return ResponseEntity.ok(documentService.findBranch(req));
    }    
    
    @PostMapping("/users")
    public ResponseEntity<?> getUsers(@RequestBody FilterUserDTO req) {
    	return ResponseEntity.ok(documentService.findUsers(req));
    }

    @PutMapping("/users")
    public ResponseEntity<?> updateUsers(@RequestBody UsersReqDTO req) {
    	return ResponseEntity.ok(documentService.updateUsers(req));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUsers(@PathVariable Long id) {
    	if(documentService.deleteUsers(id))
    		return ResponseEntity.noContent().build();   //204
    	else
    		return ResponseEntity.notFound().build();   //404
    }

}
