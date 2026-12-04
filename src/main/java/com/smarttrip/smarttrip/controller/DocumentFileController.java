package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.CreateEventDocumentRequest;
import com.smarttrip.smarttrip.dto.response.EventDocumentResponse;
import com.smarttrip.smarttrip.service.DocumentFileService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/schools/{schoolId}")
public class DocumentFileController {
    private final DocumentFileService service;
    public DocumentFileController(DocumentFileService service){this.service=service;}
    @PostMapping(value="/events/{eventId}/documents",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EventDocumentResponse upload(@PathVariable("schoolId") Long schoolId,
            @PathVariable("eventId") Long eventId,
            @Valid @RequestPart("metadata") CreateEventDocumentRequest request,
            @RequestPart("file") MultipartFile file){
        return service.upload(schoolId,eventId,request,file);
    }
    @GetMapping("/documents/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable("schoolId") Long schoolId,@PathVariable("id") Long id){
        var d=service.download(schoolId,id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(d.name(),StandardCharsets.UTF_8).build().toString())
            .header("X-Content-Type-Options","nosniff").cacheControl(CacheControl.noStore()).body(d.bytes());
    }
}
