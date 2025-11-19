package com.employee.controller;
 
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
 
/**
 * Controller to handle API requests for Central Office operations.
 */
@RestController
@RequestMapping("/api/co")
// IMPORTANT: Adjust this URL to match your React app's URL
@CrossOrigin(origins = "http://localhost:3000") 
public class CentralOfficeController {
}