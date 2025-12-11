package org.example.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.entity.User;
import org.example.model.ColumnDefinition;
import org.example.model.UserData;
import org.example.service.DataService;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/users")
public class UserController {

    @Autowired private UserService userService;
    @Autowired private DataService dataService;

    @GetMapping("login/{id}")
    public ResponseEntity<?> loginUser(@PathVariable Long id) {
        Optional<User> user = userService.findById(id);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid User id!");
        }
        return ResponseEntity.ok(user.get());
    }

    @GetMapping("/get/all-users")
    public ResponseEntity<List<User>> getAllUsers(){
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/name")
    public ResponseEntity<?> getByUsername(@RequestParam String username){
        return userService.getByUsername(username);
    }

    @PostMapping("/add/new")
    public ResponseEntity<?> createNewUser(@RequestBody UserData data){
        if(data==null||data.getUsername()==null||data.getPassword()==null){
            return ResponseEntity.badRequest().body("Username and Password are required.");
        }
        return userService.saveUserData(data);
    }

    @PutMapping("/update/user/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserData data){
        return userService.updateUser(id,data);
    }

    @DeleteMapping("/delete/user/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id){
        if(id==null) {
            return ResponseEntity.badRequest().body("Invalid ID.");
        }
        return userService.deleteUserById(id);
    }

    @GetMapping("/paged")
    public Page<User> getUsers(@RequestParam int page,
                               @RequestParam int size){
        Pageable pageable = PageRequest.of(page, size);
        return userService.getUsers(pageable);
    }

    @GetMapping("/mapping")
    public Map<String, UserData> getUsersAsMap(){
        return userService.getUserAsMap();
    }

    @PostMapping("/import-csv/v1")
    public SseEmitter importUser(@RequestParam MultipartFile file) throws IOException {
        SseEmitter emitter = new SseEmitter();
        if(file.getOriginalFilename()!=null && !file.getOriginalFilename().toLowerCase().endsWith(".csv")){
            emitter.completeWithError(new IllegalArgumentException("Only .csv is accepted"));
            return emitter;
        }
        File uploadFile = dataService.getFile(file);
        userService.importUser(uploadFile, emitter);
        return emitter;
    }

    @PostMapping("/get/columnDefinitions/v1")
    public HashMap<String, Object> getUsersByFilter(
            @RequestBody List<ColumnDefinition> columnDefinitions,
            @RequestParam int pageNumber,
            @RequestParam int pageSize,
            @RequestParam boolean isView,
            HttpServletRequest request){
        return userService.getUsersByFilter(columnDefinitions, pageNumber, pageSize, isView, request);
    }

}

