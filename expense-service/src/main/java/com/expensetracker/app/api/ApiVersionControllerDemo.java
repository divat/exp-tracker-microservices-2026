package com.expensetracker.app.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
//@RequestMapping("/api/v1/version")
@RequestMapping("/api/version")
public class ApiVersionControllerDemo {

    //URI based versioning
    //Need to maintain two controllers for each version
    @GetMapping("/{versionId}")
    public ResponseEntity<String> testV1Endpoint(@PathVariable String versionId) {
        return ResponseEntity.ok("Api response from version using URI based versioning " +versionId);
    }

    //Query param based versioning
    @GetMapping(value = "/{versionId}", params = "version=1")
    public ResponseEntity<String> testQueryParamVersion(@PathVariable String versionId) {
        return ResponseEntity.ok("Api response from version using param based versioning " +versionId);
    }

    //Query param based versioning
    @GetMapping(value = "/{versionId}", params = "version=2")
    public ResponseEntity<String> testQueryParamVersion2(@PathVariable String versionId) {
        return ResponseEntity.ok("Api response from version using param based versioning " +versionId);
    }

    //Headers based versioning
    @GetMapping(value = "/{versionId}", headers = "X-API-Version=1")
    public ResponseEntity<String> testQueryHeaderVersion(@PathVariable String versionId) {
        return ResponseEntity.ok("Api response from version using header based versioning " +versionId);
    }

}
