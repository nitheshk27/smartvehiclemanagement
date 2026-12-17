package com.vehicle.controller;

import com.vehicle.dto.OopDemoResponse;
import com.vehicle.service.OopDemo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/oop-demo")
public class OopDemoController {

    private final OopDemo oopDemo;

    public OopDemoController(OopDemo oopDemo) {
        this.oopDemo = oopDemo;
    }

    @GetMapping
    public ResponseEntity<OopDemoResponse> runDemo() {
        return ResponseEntity.ok(oopDemo.runAllDemonstrations());
    }
}
